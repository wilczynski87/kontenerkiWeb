package com.kontenery.service

import com.kontenery.model.Client
import com.kontenery.model.ClientEvent
import com.kontenery.model.ClientOnList
import com.kontenery.model.ClientPersonalData
import kotlinx.datetime.LocalDate
import com.kontenery.model.enums.CurrentScreen
import com.kontenery.model.enums.InvoiceType
import com.kontenery.model.invoice.Position
import kotlinx.coroutines.CoroutineScope
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ParkingAppViewModelStateTest {
    @Test
    fun modalMethodsUpdateStateWithoutBackendInitialization() {
        val viewModel = testViewModel()

        viewModel.showConfirmModal(
            dialogTitle = "Potwierdź",
            dialogText = "Czy zapisać?",
            onConfirmation = {}
        )

        assertEquals("Potwierdź", viewModel.state.value.confirmModal?.dialogTitle)

        viewModel.closeConfirmationModal()

        assertEquals(null, viewModel.state.value.confirmModal)
    }

    @Test
    fun navigationMethodsDelegateToNavigationController() {
        val viewModel = testViewModel()

        viewModel.setGoBack(
            targetScreen = CurrentScreen.CLIENTS_LIST,
            triggerScreen = CurrentScreen.ADD_PRODUCT
        )
        viewModel.checkGoBack()
        assertFalse(viewModel.state.value.canGoBack)

        viewModel.toAddProduct()
        viewModel.checkGoBack()
        assertTrue(viewModel.state.value.canGoBack)

        viewModel.goBack()
        assertEquals(CurrentScreen.CLIENTS_LIST, viewModel.state.value.currentScreen)
        assertFalse(viewModel.state.value.canGoBack)
    }

    @Test
    fun invoiceDraftMethodsUpdateInvoiceAndPositionState() {
        val viewModel = testViewModel()

        viewModel.createNewInvoice(InvoiceType.OTHER)
        viewModel.calculatePosition(
            Position(
                productName = "Plac",
                unitPrice = "100",
                quantity = "2",
                vatRate = "8"
            )
        )
        viewModel.addProductToInvoice()

        val invoice = assertNotNull(viewModel.state.value.invoice)
        val position = assertNotNull(viewModel.state.value.position)
        assertEquals("200.00", position.price)
        assertEquals(InvoiceType.OTHER.name, invoice.type)
        assertEquals(1, invoice.products.size)
    }

    @Test
    fun settlementMailButtonAsksForConfirmationBeforeSend() {
        val viewModel = testViewModel(
            initialState = ParkingAppState(client = Client(id = 7, clientPrivate = ClientPersonalData(), isActive = true))
        )

        viewModel.confirmSendSettlementMail()
        assertEquals("Rozliczenie", viewModel.state.value.confirmModal?.dialogTitle)
        assertEquals(null, viewModel.state.value.lastSettlementMailSentAt)
        assertFalse(viewModel.state.value.settlementMailSending)
    }

    @Test
    fun refreshedClientListKeepsNewBalanceAndLastInvoice() {
        val stale = ClientOnList(
            id = 7,
            name = "Anna",
            paymentsOverdue = -100.0,
            contracts = listOf("plac"),
            active = true,
            invoice = true,
            lastBill = LocalDate(2026, 1, 1),
        )
        val fresh = stale.copy(
            paymentsOverdue = 50.0,
            lastBill = LocalDate(2026, 2, 1),
        )

        val merged = mergeClientList(listOf(stale), listOf(fresh))

        assertEquals(1, merged.size)
        assertEquals(50.0, merged.single().paymentsOverdue)
        assertEquals(LocalDate(2026, 2, 1), merged.single().lastBill)
    }

    @Test
    fun clientEventsUpdateClientStateThroughPublicViewModelMethod() {
        val viewModel = testViewModel(
            initialState = ParkingAppState(client = Client(clientPrivate = ClientPersonalData(), isActive = true))
        )

        viewModel.onClientEvent(ClientEvent.Personal.FirstNameChanged("Anna"))
        viewModel.onClientEvent(ClientEvent.ToggleActive)

        val client = assertNotNull(viewModel.state.value.client)
        assertEquals("Anna", client.clientPrivate?.firstName)
        assertFalse(client.isActive ?: true)
    }

    private fun testViewModel(
        initialState: ParkingAppState = ParkingAppState()
    ): ParkingAppViewModel {
        return ParkingAppViewModel(
            coroutineScope = CoroutineScope(EmptyCoroutineContext),
            autoInitialize = false,
            initialState = initialState,
        )
    }
}
