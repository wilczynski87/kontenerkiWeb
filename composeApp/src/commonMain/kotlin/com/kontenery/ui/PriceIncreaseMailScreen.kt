package com.kontenery.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kontenery.model.ClientOnList
import com.kontenery.model.ModalData
import com.kontenery.service.ParkingAppViewModel

@Composable
fun PriceIncreaseMailScreen(
    viewModel: ParkingAppViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsState()
    val form = state.priceIncrease
    var query by remember { mutableStateOf("") }
    val filteredClients = remember(query, state.clients) {
        state.clients.filter { it.name.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .widthIn(max = 720.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Mail o podwyżce", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Wybierz jednego klienta, podaj link do prognozowanej inflacji i procent podwyżki stawki netto. " +
                "Stawka na umowie zmieni się w chwili wysłania maila. W treści maila podwyżka obowiązuje od 1 stycznia bieżącego roku.",
            style = MaterialTheme.typography.bodyMedium,
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Szukaj klienta") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(8.dp)) {
                if (filteredClients.isEmpty()) {
                    Text("Brak klientów", modifier = Modifier.padding(8.dp))
                } else {
                    filteredClients.take(12).forEach { client ->
                        ClientPickRow(
                            client = client,
                            selected = form.clientId == client.id,
                            onClick = { viewModel.selectPriceIncreaseClient(client) },
                        )
                    }
                }
            }
        }

        form.clientName?.let {
            Text("Wybrany klient: $it", fontWeight = FontWeight.SemiBold)
        }

        OutlinedTextField(
            value = form.inflationUrl,
            onValueChange = viewModel::updatePriceIncreaseUrl,
            label = { Text("Link do strony o prognozowanej inflacji") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = form.percent,
            onValueChange = viewModel::updatePriceIncreasePercent,
            label = { Text("Procent podwyżki") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.previewPriceIncreaseMail() },
                enabled = form.canSubmit && !form.loading,
            ) {
                Text("Podgląd")
            }
            Button(
                onClick = {
                    viewModel.createConfirmationModal(
                        ModalData(
                            onDismissRequest = { viewModel.closeConfirmationModal() },
                            onConfirmation = { viewModel.sendPriceIncreaseMail() },
                            dialogTitle = "Wyślij mail o podwyżce",
                            dialogText = "Mail pójdzie do jednego klienta. Po udanej wysyłce stawki netto na jego aktywnych umowach zostaną zmienione od razu.",
                        ),
                    )
                },
                enabled = form.canSubmit && !form.loading,
            ) {
                Text("Wyślij mail")
            }
        }

        if (form.loading) {
            CircularProgressIndicator()
        }

        form.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        form.preview?.let { preview ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Podgląd", fontWeight = FontWeight.SemiBold)
                    Text("Powitanie: ${preview.greeting}")
                    Text("Odbiorca: ${preview.recipient}")
                    Text("Rok w treści: ${preview.year}")
                    preview.contracts.forEach { contract ->
                        Text("${contract.label}: ${contract.oldNet} zł → ${contract.newNet} zł netto")
                    }
                }
            }
        }

        form.result?.let { result ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Potwierdzenie", fontWeight = FontWeight.SemiBold)
                    Text(if (result.mailSent) "Mail został wysłany." else "Mail nie został wysłany.")
                    result.recipient?.let { Text("Odbiorca: $it") }
                    result.greeting?.let { Text("Powitanie: $it") }
                    val updated = result.contracts.filter { it.updated }
                    if (updated.isEmpty()) {
                        Text("Żadna umowa nie zmieniła stawki.")
                    } else {
                        Text("Umowy ze zmienioną stawką:")
                        updated.forEach { contract ->
                            Text("${contract.label}: ${contract.oldNet} zł → ${contract.newNet} zł netto")
                        }
                    }
                    if (result.errors.isNotEmpty()) {
                        Text("Niepowodzenia:", color = MaterialTheme.colorScheme.error)
                        result.errors.forEach { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ClientPickRow(
    client: ClientOnList,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = if (selected) "• ${client.name}" else client.name,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    )
}
