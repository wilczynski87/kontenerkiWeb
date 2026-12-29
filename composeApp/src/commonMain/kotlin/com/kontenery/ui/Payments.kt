package com.kontenery.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kontenery.ledger.ClientLedger
import com.kontenery.ledger.LedgerBalanceTone
import com.kontenery.ledger.buildClientLedger
import com.kontenery.ledger.invoiceLedgerEvent
import com.kontenery.ledger.ledgerBalanceTone
import com.kontenery.ledger.openingCentsFromApiBalance
import com.kontenery.ledger.paymentLedgerEvent
import com.kontenery.ledger.toPolishAmount
import com.kontenery.model.Client
import com.kontenery.model.Payment
import com.kontenery.model.enums.CurrentScreen
import com.kontenery.model.enums.WindowWidthSizeClass
import com.kontenery.model.enums.now
import com.kontenery.model.invoice.Invoice
import com.kontenery.service.ParkingAppViewModel
import com.kontenery.util.formatLocalDate
import com.kontenery.util.lastSettlementMailDateLabel
import com.kontenery.util.settlementMailControlsVisible
import kotlinx.datetime.LocalDate

@Composable
fun PaymentsMenu(
    viewModel: ParkingAppViewModel,
    windowSize: WindowWidthSizeClass,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    val client: Client? = state.client
    val invoices: List<Invoice> = state.invoices
    val payments: List<Payment> = state.payments.filter { payment ->
        val ownerId = payment.fromClient?.id
        ownerId == null || ownerId == client?.id
    }

    val showSettlementMail = settlementMailControlsVisible()
    LaunchedEffect(client?.id, showSettlementMail) {
        if (showSettlementMail) {
            client?.id?.let { viewModel.loadSettlementMailStatus(it) }
        }
    }

    val financeYear: Int = state.financeYear ?: LocalDate.now().year
    val prevYearsBalance = state.prevYearsBalance
    val ledger = buildClientLedger(
        events = invoices.mapNotNull(::invoiceLedgerEvent) + payments.map(::paymentLedgerEvent),
        openingCents = openingCentsFromApiBalance(prevYearsBalance?.totalBalance),
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        // 🔹 HEADER
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Płatności dla:",
                    modifier = Modifier.padding(4.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium
                )
                ClientLinkName(viewModel, client)
            }
        }

        // 🔹 YEAR + PAYMENTS TABLE
        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column {
                    YearPager(
                        financeYear,
                        onYearChange = {
                            viewModel.changeFinanceYearPaymentsMenu(it)
                        }
                    )
                    LedgerBalanceLine(
                        label = if (financeYear == LocalDate.now().year) "Saldo" else "Saldo na koniec $financeYear",
                        cents = ledger.closingCents,
                    )
                    if (showSettlementMail) {
                        SettlementMailActions(
                            lastSentAt = state.lastSettlementMailSentAt,
                            sending = state.settlementMailSending,
                            enabled = client?.id != null,
                            onSend = {
                                client?.id?.let { viewModel.sendSettlementMail(it, financeYear) }
                            },
                        )
                    }
                    ClientLedgerTable(viewModel, ledger)
                }
            }
        }

        // 🔹 BUTTON
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        viewModel.newPaymentState(clientId = client?.id)
                        viewModel.toPaymentForm(false)
                        viewModel.setGoBack(
                            CurrentScreen.PAYMENT_MENU,
                            CurrentScreen.PAYMENT_FORM
                        )
                    }
                ) {
                    Text("Dodaj płatność")
                }
            }
        }

        // 🔹 DETAILS
        item {
            PaymentsDetails(viewModel)
        }

        item {
            Box(
                modifier = Modifier.fillMaxWidth() // daje poprawne constrainty
            ) {
                InvoicesTable(viewModel, windowSize)
            }
        }
    }
}


@Composable
fun SettlementMailActions(
    lastSentAt: String?,
    sending: Boolean,
    enabled: Boolean,
    onSend: () -> Unit,
) {
    var confirmVisible by remember { mutableStateOf(false) }

    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Button(
            onClick = { confirmVisible = true },
            enabled = enabled && !sending,
            modifier = Modifier.align(CenterVertically),
        ) {
            Text(if (sending) "Wysyłanie…" else "Wyślij rozliczenie")
        }
        Text(
            text = "Ostatnia wysyłka: ${lastSettlementMailDateLabel(lastSentAt)}",
            modifier = Modifier.align(CenterVertically),
            style = MaterialTheme.typography.bodyMedium,
        )
    }

    if (confirmVisible) {
        AlertDialog(
            onDismissRequest = { confirmVisible = false },
            title = { Text("Rozliczenie") },
            text = { Text("Czy utworzyć i wysłać mail z rozliczeniem do tego klienta?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmVisible = false
                        onSend()
                    }
                ) {
                    Text("Potwierdź")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmVisible = false }) {
                    Text("Zamknij")
                }
            },
        )
    }
}

@Composable
fun LedgerBalanceLine(label: String, cents: Long) {
    val color = ledgerAmountColor(cents)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            text = cents.toPolishAmount(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

private val ledgerWeights = listOf(1.15f, 1.7f, 1.15f, 1.15f, 1.2f)

@Composable
fun ClientLedgerTable(
    viewModel: ParkingAppViewModel,
    ledger: ClientLedger,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LedgerHeader()
        if (ledger.months.isEmpty()) {
            Text(
                text = "Brak faktur i wpłat w tym roku.",
                modifier = Modifier.padding(4.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        ledger.months.forEach { month ->
            LedgerMonthHeader(viewModel, month)
            month.rows.forEach { row ->
                LedgerCells(
                    values = listOf(
                        formatLocalDate(row.date),
                        row.description,
                        row.invoiceCents?.toPolishAmount().orEmpty(),
                        row.paymentCents?.toPolishAmount().orEmpty(),
                        row.balanceCents.toPolishAmount(),
                    ),
                    saldoCents = row.balanceCents,
                    onClick = { viewModel.updateForDate(row.date) },
                )
                HorizontalDivider(thickness = 1.dp)
            }
        }
        HorizontalDivider(thickness = 1.dp)
        LedgerCells(
            values = listOf("", "Saldo", "", "", ledger.closingCents.toPolishAmount()),
            bold = true,
            saldoCents = ledger.closingCents,
        )
    }
}

@Composable
private fun LedgerHeader() {
    LedgerCells(
        values = listOf("Data", "Co", "Faktura", "Wpłata", "Saldo"),
        bold = true,
    )
}

@Composable
private fun LedgerMonthHeader(
    viewModel: ParkingAppViewModel,
    month: com.kontenery.ledger.LedgerMonth,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                viewModel.updateForDate(LocalDate(month.year, month.month, 1))
            }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val headerColor = ledgerAmountColor(month.balanceCents)
        Text(
            text = month.title,
            modifier = Modifier
                .weight(ledgerWeights[0] + ledgerWeights[1])
                .padding(4.dp),
            fontWeight = FontWeight.Bold,
            color = headerColor,
            style = MaterialTheme.typography.bodyLarge,
        )
        AmountCell(month.invoiceSumCents.toPolishAmount(), ledgerWeights[2], bold = true, color = headerColor)
        AmountCell(month.paymentSumCents.toPolishAmount(), ledgerWeights[3], bold = true, color = headerColor)
        AmountCell("", ledgerWeights[4], bold = true)
    }
}

@Composable
private fun ledgerAmountColor(cents: Long): Color = when (ledgerBalanceTone(cents)) {
    LedgerBalanceTone.POSITIVE -> Color(0xFF2E7D32)
    LedgerBalanceTone.NEGATIVE -> Color(0xFFC62828)
    LedgerBalanceTone.NEUTRAL -> MaterialTheme.colorScheme.onSurface
}

@Composable
private fun LedgerCells(
    values: List<String>,
    bold: Boolean = false,
    saldoCents: Long? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        values.forEachIndexed { index, value ->
            val alignEnd = index >= 2
            val color = if (index == 4 && saldoCents != null) {
                ledgerAmountColor(saldoCents)
            } else {
                MaterialTheme.colorScheme.onSurface
            }
            Text(
                text = value,
                modifier = Modifier
                    .weight(ledgerWeights.getOrElse(index) { 1f })
                    .padding(4.dp),
                textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                color = color,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun RowScope.AmountCell(
    text: String,
    weight: Float,
    bold: Boolean,
    color: Color = Color.Unspecified,
) {
    Text(
        text = text,
        modifier = Modifier
            .weight(weight)
            .padding(4.dp),
        textAlign = TextAlign.End,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        style = MaterialTheme.typography.bodyMedium,
    )
}


@Composable
fun ClientLinkName(
    viewModel: ParkingAppViewModel,
    client: Client?,
    modifier: Modifier = Modifier
) {
    TextButton(onClick = { viewModel.toClientData(client?.id) }
        , modifier = modifier
            .padding(end = 4.dp)
            .wrapContentSize()
        , contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
        , shape = RoundedCornerShape(25)
    ) {
        Text("${client?.getName()}",
            modifier = modifier
                .wrapContentSize(align = Alignment.Center)
            , textAlign = TextAlign.Center
            , style = MaterialTheme.typography.headlineMedium
        )
    }
}
