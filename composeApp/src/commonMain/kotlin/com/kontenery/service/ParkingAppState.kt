package com.kontenery.service

import com.kontenery.data.AuthState
import com.kontenery.model.Client
import com.kontenery.model.ClientBankAccount
import com.kontenery.model.ClientOnList
import com.kontenery.model.Contract
import com.kontenery.model.ModalData
import com.kontenery.model.Payment
import com.kontenery.model.PaymentDto
import com.kontenery.model.PaymentsListForFinanceTable
import com.kontenery.model.PrevYearBalance
import com.kontenery.model.PriceIncreasePreviewResponse
import com.kontenery.model.PriceIncreaseSendResponse
import com.kontenery.model.Product
import com.kontenery.model.Reading
import com.kontenery.model.Submeter
import com.kontenery.model.TableRowFinance
import com.kontenery.model.auth.UserCredentials
import com.kontenery.model.enums.CurrentScreen
import com.kontenery.model.enums.InvoiceType
import com.kontenery.model.enums.now
import com.kontenery.model.errors.ErrorMessage
import com.kontenery.model.invoice.Invoice
import com.kontenery.model.invoice.InvoiceFeature
import com.kontenery.model.invoice.Position
import com.kontenery.ui.login.LoginUiState
import kotlinx.datetime.LocalDate

data class ParkingAppState(
    val authState: AuthState = AuthState(),
    val userCredentials: UserCredentials? = null,

    val subheading: String? = null,
    val clientNavRow: Long? = null,
    val client: Client? = null,
    val canGoBack: Boolean = false,
    val targetScreen: CurrentScreen? = null,
    val triggerScreen: CurrentScreen? = null,
    val currentScreen: CurrentScreen = CurrentScreen.CLIENTS_LIST,
    val newProduct: Product? = null,
    val productNavRow: Long? = null,
    val contractNavRow: Long? = null,
    val contract: Contract? = null,
    val clientEnabled: Boolean? = true,
    val productEnabled: Boolean? = true,
    val addNewProductError: Boolean = false,
    val clientListError: Boolean = false,
    val invoice: Invoice? = null,
    val position: Position? = null,
    val bankAccount: ClientBankAccount? = null,
    val payment: PaymentDto? = null,
    val transferTargetClient: Client? = null,
    val enabledChangeClient: Boolean? = true,
    val forDate: LocalDate? = LocalDate.now(),
    val loginUi: LoginUiState = LoginUiState(),
    val financeYear: Int? = LocalDate.now().year,
    val prevYearsBalance: PrevYearBalance? = null,
    val invoiceFeature: InvoiceFeature = InvoiceFeature(InvoiceType.UTILITIES),
    val reading: Reading? = null,
    val readings: List<Reading> = emptyList(),
    val submeter: Submeter? = null,
    val submitContentMap: Map<String, SubmitContent> = emptyMap(),

    val confirmModal: ModalData? = null,

    val clients: List<ClientOnList> = listOf(), // mockClientsList,
    val products: List<Product> = listOf(), // mockProducts,
    val contracts: List<Contract> = listOf(),
    val invoices: List<Invoice> = listOf(),
    val payments: List<Payment> = listOf(),
    val responseErrors: List<ErrorMessage> = listOf(),
    val submeters: List<Submeter> = emptyList(),  // fakeSubmeter,
    val clientsWithPayments: List<PaymentsListForFinanceTable> = listOf(),
    val financeTable: List<TableRowFinance> = listOf(),
    /** MagazynkiFat: cron auto-send of periodic invoices (1st of month). null = not loaded yet. */
    val periodicAutoSendEnabled: Boolean? = null,
    val priceIncrease: PriceIncreaseFormState = PriceIncreaseFormState(),
)

data class PriceIncreaseFormState(
    val clientId: Long? = null,
    val clientName: String? = null,
    val inflationUrl: String = "",
    val percent: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val preview: PriceIncreasePreviewResponse? = null,
    val result: PriceIncreaseSendResponse? = null,
) {
    val canSubmit: Boolean
        get() = clientId != null && inflationUrl.isNotBlank() && percent.isNotBlank()
}

data class SubmitContent(
    val isLoading: Boolean = false,
    val errors: List<String> = emptyList(),
) {
}

