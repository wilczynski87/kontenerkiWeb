package com.kontenery.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kontenery.model.ModalData
import com.kontenery.model.enums.InvoiceType
import com.kontenery.model.enums.now
import com.kontenery.service.ParkingAppViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopUpBar(
    modifier: Modifier = Modifier,
    title: String,
    subheading: String? = null,
    canNavigateBack: Boolean,
    drawerClick: () -> Unit = {},
    navigateUp: () -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    modifier,
                    textAlign = TextAlign.Center,
                )
                if(subheading.isNullOrBlank().not())
                Text(subheading,
                    modifier,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        baselineShift = BaselineShift.Superscript,
                        fontSize = MaterialTheme.typography.bodySmall.fontSize
                    )
                )
            }
        },
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back icon",
                    modifier = Modifier.clickable {
                        navigateUp()
                    }.padding(8.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "no Icon",
                    modifier = Modifier
                        .padding(8.dp)
                        .alpha(0f)
                )
            }

        },
        actions = {
            Icon(
                imageVector = Icons.Filled.Menu,
                contentDescription = "Menu icon",
                modifier = Modifier.clickable {
                    drawerClick()
                }.padding(8.dp)
            )
        }
    )
}

@Composable
fun Drawer(
    viewModel: ParkingAppViewModel,
    scope: CoroutineScope,
    drawerState: DrawerState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val periodicAutoSendEnabled = viewModel.state.collectAsState().value.periodicAutoSendEnabled == true

    LaunchedEffect(drawerState.currentValue) {
        if (drawerState.isOpen) {
            viewModel.loadPeriodicAutoSendSetting()
        }
    }

    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet {
                NavigationDrawerItem(
                    label = { Text(text = "Klienci") },
                    selected = true,
                    onClick = {
                            toggleDrawer(scope, drawerState)
                            viewModel.getClientsList(0, 100)
                            viewModel.toClientList()
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Finanse") },
                    selected = false,
                    onClick = {
                        toggleDrawer(scope, drawerState)
                        viewModel.fetchListClientsFinance(toDate = LocalDate.now())
                        viewModel.toFinanceList()
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Dodaj klienta") },
                    selected = false,
                    onClick = {
                        toggleDrawer(scope, drawerState)
//                        viewModel.createNewClient()
                        viewModel.toClientData()
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Produkty") },
                    selected = false,
                    onClick = {
                        toggleDrawer(scope, drawerState)
                        viewModel.toProductsList()
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Dodaj produkt") },
                    selected = false,
                    onClick = {
                        toggleDrawer(scope, drawerState)
                        viewModel.toAddProduct()
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Wyślij faktury okresowe") },
                    selected = false,
                    onClick = {
                        val modal = ModalData(
                            onDismissRequest = { viewModel.closeConfirmationModal() },
                            onConfirmation = { viewModel.sendPeriodicInvoiceToAllClients() },
                            dialogTitle = "Wyślij faktury okresowe",
                            dialogText = "Czy na pewno chcesz wysłać faktury okresowe?"
                        )
                        viewModel.createConfirmationModal(modal)
                        println("sendPeriodicInvoiceToAllClients Wyślij faktury okresowe")
                        toggleDrawer(scope, drawerState)
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Auto-wysyłka 1. dnia miesiąca",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Switch(
                        checked = periodicAutoSendEnabled,
                        onCheckedChange = { viewModel.setPeriodicAutoSendEnabled(it) },
                    )
                }
                NavigationDrawerItem(
                    label = { Text(text = "Drukuj faktury") },
                    selected = false,
                    onClick = {
                        viewModel.printAllInvoices()
                        toggleDrawer(scope, drawerState)
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Wystaw Fakturę") },
                    selected = false,
                    onClick = {
                        toggleDrawer(scope, drawerState)
                        viewModel.createNewInvoice(InvoiceType.OTHER)
                        viewModel.toAddInvoice()
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Wgraj Płatności") },
                    selected = false,
                    onClick = {
                        toggleDrawer(scope, drawerState)
                        viewModel.toUploadPayments()
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Mail o podwyżce") },
                    selected = false,
                    onClick = {
                        toggleDrawer(scope, drawerState)
                        viewModel.toPriceIncreaseMail()
                    }
                )
                NavigationDrawerItem(
                    label = { Text(text = "Media") },
                    selected = false,
                    onClick = {
                        toggleDrawer(scope, drawerState)
                        viewModel.fetchSubmeters()
                        viewModel.toUtility()
                    }
                )
            }
        },
        modifier = modifier,
        drawerState = drawerState,
        gesturesEnabled = false,
        scrimColor = DrawerDefaults.scrimColor,
        content = content
    )
}

fun toggleDrawer(scope: CoroutineScope, drawerState: DrawerState) {
    scope.launch {
        if(drawerState.isOpen) {
            drawerState.close()
        } else {
            drawerState.open()
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun Preview() {
//    TopUpBar(
//        modifier = Modifier.fillMaxWidth(),
//        title = "dupa",
//        canNavigateBack = true,
//        navigateUp = {},
//        drawerClick = {},
////        actions = {}
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun PreviewDrawer() {
//    Drawer(
//        viewModel = ParkingAppViewModel(),
//        scope = rememberCoroutineScope(),
//        drawerState = DrawerState(DrawerValue.Open),
//        modifier = Modifier,
//        content = {},
//    )
//}
