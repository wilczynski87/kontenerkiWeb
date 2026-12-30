package com.kontenery.ledger

import com.kontenery.model.Payment
import com.kontenery.model.PaymentMethod
import com.kontenery.model.invoice.Invoice
import com.kontenery.util.toDoublePl
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlin.math.abs
import kotlin.math.round

private val polishMonths = listOf(
    "styczeń",
    "luty",
    "marzec",
    "kwiecień",
    "maj",
    "czerwiec",
    "lipiec",
    "sierpień",
    "wrzesień",
    "październik",
    "listopad",
    "grudzień",
)

enum class LedgerKind {
    INVOICE,
    PAYMENT,
}

data class LedgerEvent(
    val date: LocalDate,
    val kind: LedgerKind,
    val description: String,
    /** Należność albo wpłata. Faktura odejmuje tę kwotę od salda, wpłata ją dodaje. */
    val amountCents: Long,
)

data class LedgerRow(
    val date: LocalDate,
    val description: String,
    val invoiceCents: Long?,
    val paymentCents: Long?,
    val balanceCents: Long,
)

data class LedgerMonth(
    val year: Int,
    val month: Int,
    val title: String,
    val invoiceSumCents: Long,
    val paymentSumCents: Long,
    /** Saldo po ostatniej operacji tego miesiąca. Narastające, nie zerowane. */
    val balanceCents: Long,
    val rows: List<LedgerRow>,
)

enum class LedgerBalanceTone {
    POSITIVE,
    NEGATIVE,
    NEUTRAL,
}

fun ledgerBalanceTone(cents: Long): LedgerBalanceTone = when {
    cents > 0L -> LedgerBalanceTone.POSITIVE
    cents < 0L -> LedgerBalanceTone.NEGATIVE
    else -> LedgerBalanceTone.NEUTRAL
}

data class ClientLedger(
    val openingCents: Long,
    val months: List<LedgerMonth>,
    val closingCents: Long,
)

/** Saldo API to wpłaty minus należności, tak samo jak księga. */
fun openingCentsFromApiBalance(totalBalance: Double?): Long =
    totalBalance?.toCents() ?: 0L

fun Double.toCents(): Long = round(this * 100.0).toLong()

fun Long.toPolishAmount(): String {
    val sign = if (this < 0) "-" else ""
    val whole = abs(this) / 100
    val fraction = (abs(this) % 100).toString().padStart(2, '0')
    val grouped = whole.toString()
        .reversed()
        .chunked(3)
        .joinToString(" ")
        .reversed()
    return "$sign$grouped,$fraction"
}

fun polishMonthTitle(year: Int, month: Int): String {
    val name = polishMonths.getOrElse(month - 1) { month.toString() }
    return "$name $year"
}

fun buildClientLedger(
    events: List<LedgerEvent>,
    openingCents: Long = 0L,
): ClientLedger {
    val ordered = events.sortedWith(
        compareBy<LedgerEvent> { it.date }
            .thenBy { if (it.kind == LedgerKind.INVOICE) 0 else 1 }
            .thenBy { it.description },
    )
    var balance = openingCents
    val rows = ordered.map { event ->
        val invoiceCents: Long?
        val paymentCents: Long?
        if (event.kind == LedgerKind.INVOICE) {
            invoiceCents = event.amountCents
            paymentCents = null
            balance -= event.amountCents
        } else {
            invoiceCents = null
            paymentCents = event.amountCents
            balance += event.amountCents
        }
        LedgerRow(
            date = event.date,
            description = event.description,
            invoiceCents = invoiceCents,
            paymentCents = paymentCents,
            balanceCents = balance,
        )
    }
    // Saldo liczone chronologicznie. Na ekranie nowszy miesiąc jest wyżej,
    // a wiersze w miesiącu zostają od najstarszego, żeby kolumna salda szła w dół.
    val months = rows
        .groupBy { it.date.year to it.date.month.number }
        .entries
        .sortedWith(
            compareByDescending<Map.Entry<Pair<Int, Int>, List<LedgerRow>>> { it.key.first }
                .thenByDescending { it.key.second },
        )
        .map { (key, monthRows) ->
            LedgerMonth(
                year = key.first,
                month = key.second,
                title = polishMonthTitle(key.first, key.second),
                invoiceSumCents = monthRows.sumOf { it.invoiceCents ?: 0L },
                paymentSumCents = monthRows.sumOf { it.paymentCents ?: 0L },
                balanceCents = monthRows.last().balanceCents,
                rows = monthRows,
            )
        }
    return ClientLedger(
        openingCents = openingCents,
        months = months,
        closingCents = balance,
    )
}

fun invoiceLedgerEvent(invoice: Invoice): LedgerEvent? {
    val date = invoice.invoiceDate ?: return null
    val amount = (invoice.priceWithVatSum ?: invoice.priceSum)?.toDoublePl() ?: return null
    return LedgerEvent(
        date = date,
        kind = LedgerKind.INVOICE,
        description = invoiceLedgerDescription(invoice.invoiceNumber),
        amountCents = amount.toCents(),
    )
}

fun paymentLedgerEvent(payment: Payment): LedgerEvent =
    LedgerEvent(
        date = payment.date,
        kind = LedgerKind.PAYMENT,
        description = paymentLedgerDescription(payment.method, payment.title),
        amountCents = payment.amount.toCents(),
    )

fun invoiceLedgerDescription(invoiceNumber: String?): String {
    val number = invoiceNumber?.trim().orEmpty()
    return if (number.isEmpty()) "faktura" else "faktura $number"
}

fun paymentLedgerDescription(method: String?, title: String?): String {
    val raw = method?.trim().orEmpty()
    if (raw.isNotEmpty()) {
        PaymentMethod.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
            ?.let { return it.polishName }
        PaymentMethod.fromName(raw.lowercase())?.let { return it.polishName }
        if (raw.equals("przelewy24", ignoreCase = true)) return "przelew"
        return raw.lowercase()
    }
    return title?.trim()?.takeIf { it.isNotEmpty() } ?: "wpłata"
}
