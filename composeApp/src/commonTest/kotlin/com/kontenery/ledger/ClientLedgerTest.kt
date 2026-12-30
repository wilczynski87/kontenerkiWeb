package com.kontenery.ledger

import com.kontenery.model.Payment
import com.kontenery.model.invoice.Invoice
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ClientLedgerTest {
    @Test
    fun polishAmountUsesSpaceAndComma() {
        assertEquals("1 568,25", 156825L.toPolishAmount())
        assertEquals("-1 568,25", (-156825L).toPolishAmount())
        assertEquals("0,00", 0L.toPolishAmount())
        assertEquals("12,50", 1250L.toPolishAmount())
    }

    @Test
    fun invoiceLowersBalanceAndPaymentRaisesIt() {
        val ledger = buildClientLedger(
            events = listOf(
                event(LocalDate(2025, 9, 5), LedgerKind.INVOICE, "faktura 5/9/2025", 156825),
                event(LocalDate(2025, 9, 20), LedgerKind.PAYMENT, "przelew", 50000),
                event(LocalDate(2025, 10, 2), LedgerKind.PAYMENT, "gotówka", 200000),
            ),
        )

        assertEquals(2, ledger.months.size)
        assertEquals("październik 2025", ledger.months[0].title)
        assertEquals(0L, ledger.months[0].invoiceSumCents)
        assertEquals(200000L, ledger.months[0].paymentSumCents)
        assertEquals("wrzesień 2025", ledger.months[1].title)
        assertEquals(156825L, ledger.months[1].invoiceSumCents)
        assertEquals(50000L, ledger.months[1].paymentSumCents)

        val october = ledger.months[0].rows.single()
        assertEquals(93175L, october.balanceCents)
        assertEquals(ledger.closingCents, october.balanceCents)
        assertEquals(93175L, ledger.months[0].balanceCents)
        assertEquals(LedgerBalanceTone.POSITIVE, ledgerBalanceTone(ledger.months[0].balanceCents))
        assertEquals("931,75", october.balanceCents.toPolishAmount())

        val september = ledger.months[1].rows
        assertEquals(-156825L, september[0].balanceCents)
        assertEquals(156825L, september[0].invoiceCents)
        assertNull(september[0].paymentCents)
        assertEquals(-106825L, september[1].balanceCents)
        assertNull(september[1].invoiceCents)
        assertEquals(50000L, september[1].paymentCents)
        assertEquals(-106825L, ledger.months[1].balanceCents)
        assertEquals(LedgerBalanceTone.NEGATIVE, ledgerBalanceTone(ledger.months[1].balanceCents))
    }

    @Test
    fun balanceContinuesFromOpeningAndDoesNotResetEachMonth() {
        val ledger = buildClientLedger(
            openingCents = openingCentsFromApiBalance(-600.0),
            events = listOf(
                event(LocalDate(2026, 1, 10), LedgerKind.INVOICE, "faktura 1/1/2026", 20000),
                event(LocalDate(2026, 2, 1), LedgerKind.PAYMENT, "przelew", 100000),
            ),
        )

        assertEquals(-60000L, ledger.openingCents)
        assertEquals("luty 2026", ledger.months[0].title)
        assertEquals(20000L, ledger.months[0].rows.single().balanceCents)
        assertEquals(20000L, ledger.months[0].balanceCents)
        assertEquals("styczeń 2026", ledger.months[1].title)
        assertEquals(-80000L, ledger.months[1].rows.single().balanceCents)
        assertEquals(-80000L, ledger.months[1].balanceCents)
        assertEquals(ledger.closingCents, 20000L)
        assertEquals(ledger.closingCents, ledger.months[0].rows.last().balanceCents)
    }

    @Test
    fun newerMonthIsShownFirstAndRowsInsideMonthStayOldestFirst() {
        val ledger = buildClientLedger(
            events = listOf(
                event(LocalDate(2026, 1, 5), LedgerKind.INVOICE, "faktura 1/1/2026", 10000),
                event(LocalDate(2026, 1, 20), LedgerKind.PAYMENT, "przelew", 4000),
                event(LocalDate(2026, 2, 3), LedgerKind.INVOICE, "faktura 1/2/2026", 10000),
                event(LocalDate(2026, 2, 10), LedgerKind.PAYMENT, "gotówka", 2000),
            ),
        )

        assertEquals(listOf("luty 2026", "styczeń 2026"), ledger.months.map { it.title })
        assertEquals(
            listOf("faktura 1/2/2026", "gotówka"),
            ledger.months[0].rows.map { it.description },
        )
        assertEquals(
            listOf("faktura 1/1/2026", "przelew"),
            ledger.months[1].rows.map { it.description },
        )
        assertEquals(-10000L, ledger.months[1].rows[0].balanceCents)
        assertEquals(-6000L, ledger.months[1].rows[1].balanceCents)
        assertEquals(-16000L, ledger.months[0].rows[0].balanceCents)
        assertEquals(-14000L, ledger.months[0].rows[1].balanceCents)
        assertEquals(-14000L, ledger.closingCents)
        assertEquals(ledger.months[0].balanceCents, ledger.closingCents)
    }

    @Test
    fun sameDayInvoiceIsAppliedBeforePayment() {
        val ledger = buildClientLedger(
            events = listOf(
                event(LocalDate(2026, 3, 1), LedgerKind.PAYMENT, "gotówka", 10000),
                event(LocalDate(2026, 3, 1), LedgerKind.INVOICE, "faktura 1/3/2026", 10000),
            ),
        )
        val rows = ledger.months.single().rows
        assertEquals("faktura 1/3/2026", rows[0].description)
        assertEquals(-10000L, rows[0].balanceCents)
        assertEquals("gotówka", rows[1].description)
        assertEquals(0L, rows[1].balanceCents)
        assertEquals(0L, ledger.months.single().balanceCents)
        assertEquals(LedgerBalanceTone.NEUTRAL, ledgerBalanceTone(ledger.months.single().balanceCents))
    }

    @Test
    fun negativeTransferLowersBalance() {
        val ledger = buildClientLedger(
            events = listOf(
                event(LocalDate(2026, 4, 1), LedgerKind.PAYMENT, "zaliczenie", -15000),
            ),
        )
        val row = ledger.months.single().rows.single()
        assertEquals(-15000L, row.paymentCents)
        assertNull(row.invoiceCents)
        assertEquals(-15000L, row.balanceCents)
        assertEquals(LedgerBalanceTone.NEGATIVE, ledgerBalanceTone(ledger.months.single().balanceCents))
    }

    @Test
    fun descriptionsComeFromInvoiceNumberAndPaymentMethod() {
        val invoice = invoiceLedgerEvent(
            Invoice(
                invoiceNumber = "5/9/2026",
                invoiceDate = LocalDate(2026, 9, 5),
                priceWithVatSum = "1568.25",
            ),
        )
        val transfer = paymentLedgerEvent(
            Payment(amount = 100.0, date = LocalDate(2026, 9, 6), method = "TRANSFER"),
        )
        val cash = paymentLedgerEvent(
            Payment(amount = 50.0, date = LocalDate(2026, 9, 7), method = "gotówka"),
        )
        val titled = paymentLedgerEvent(
            Payment(amount = 20.0, date = LocalDate(2026, 9, 8), title = "wpłata na miejscu"),
        )

        assertEquals("faktura 5/9/2026", invoice?.description)
        assertEquals(156825L, invoice?.amountCents)
        assertEquals("przelew", transfer.description)
        assertEquals("gotówka", cash.description)
        assertEquals("wpłata na miejscu", titled.description)
    }

    @Test
    fun invoiceWithoutDateOrAmountIsSkipped() {
        assertNull(invoiceLedgerEvent(Invoice(invoiceNumber = "1/1/2026")))
        assertNull(
            invoiceLedgerEvent(
                Invoice(invoiceDate = LocalDate(2026, 1, 1), priceSum = "nie-kwota"),
            ),
        )
    }

    private fun event(date: LocalDate, kind: LedgerKind, description: String, cents: Long) =
        LedgerEvent(date, kind, description, cents)
}
