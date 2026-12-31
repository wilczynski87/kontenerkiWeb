package com.kontenery.service

import com.kontenery.model.ClientOnList
import com.kontenery.model.ModalData
import com.kontenery.model.enums.CurrentScreen
import kotlinx.coroutines.CoroutineScope
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ParkingAppViewModelPriceIncreaseTest {
    @Test
    fun menuActionOpensMailOPodwyzce() {
        val viewModel = testViewModel()

        viewModel.toPriceIncreaseMail()

        assertEquals(CurrentScreen.PRICE_INCREASE_MAIL, viewModel.state.value.currentScreen)
        assertEquals("Mail o podwyżce", viewModel.state.value.subheading)
        assertNull(viewModel.state.value.priceIncrease.error)
    }

    @Test
    fun sendConfirmationModalUsesPriceIncreaseCopy() {
        val viewModel = testViewModel()
        var confirmed = false

        viewModel.createConfirmationModal(
            ModalData(
                onDismissRequest = { viewModel.closeConfirmationModal() },
                onConfirmation = { confirmed = true },
                dialogTitle = "Wyślij mail o podwyżce",
                dialogText = "Mail pójdzie do jednego klienta. Po udanej wysyłce stawki netto na jego aktywnych umowach zostaną zmienione od razu.",
            ),
        )

        val modal = viewModel.state.value.confirmModal
        assertEquals("Wyślij mail o podwyżce", modal?.dialogTitle)
        assertEquals(
            "Mail pójdzie do jednego klienta. Po udanej wysyłce stawki netto na jego aktywnych umowach zostaną zmienione od razu.",
            modal?.dialogText,
        )

        modal?.onConfirmation?.invoke()
        assertTrue(confirmed)

        viewModel.closeConfirmationModal()
        assertNull(viewModel.state.value.confirmModal)
    }

    @Test
    fun selectingClientAndEditingFormClearsPreviousPreview() {
        val viewModel = testViewModel()
        val client = ClientOnList(
            id = 7,
            name = "Patryk Nowak",
            contracts = listOf("Kontener A1"),
            active = true,
            invoice = false,
            lastBill = null,
        )

        viewModel.selectPriceIncreaseClient(client)
        viewModel.updatePriceIncreasePercent("3,5")
        viewModel.updatePriceIncreaseUrl("https://stat.gov.pl/inflacja")

        val form = viewModel.state.value.priceIncrease
        assertEquals(7, form.clientId)
        assertEquals("Patryk Nowak", form.clientName)
        assertEquals("3,5", form.percent)
        assertEquals("https://stat.gov.pl/inflacja", form.inflationUrl)
        assertTrue(form.canSubmit)
        assertNull(form.preview)
        assertNull(form.result)
    }

    @Test
    fun previewAndSendDoNothingWithoutSelectedClient() {
        val viewModel = testViewModel()

        viewModel.previewPriceIncreaseMail()
        viewModel.sendPriceIncreaseMail()

        val form = viewModel.state.value.priceIncrease
        assertFalse(form.loading)
        assertNull(form.preview)
        assertNull(form.result)
        assertNull(form.error)
    }

    private fun testViewModel(): ParkingAppViewModel {
        return ParkingAppViewModel(
            coroutineScope = CoroutineScope(EmptyCoroutineContext),
            autoInitialize = false,
        )
    }
}
