package com.kontenery.controller

import com.kontenery.config.ApiConfig.baseUrl
import com.kontenery.model.Payment
import com.kontenery.model.PaymentDto
import com.kontenery.model.PaymentTransferRequest
import com.kontenery.model.PaymentTransferResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class ApiPayments(
    private val httpClient: HttpClient
) {
    suspend fun getPaymentsForClient(
        clientId: Long,
        from: String?,
        to: String?
    ): List<Payment> = httpClient.get("$baseUrl/payment/${clientId}/byClient") {
        parameter("clientId", clientId)
        parameter("from", from)
        parameter("to", to)
        parameter("page", 0)
        parameter("size", 1000)
    }.body()

    suspend fun postPayment(
        paymentDto: PaymentDto
    ): Payment? = httpClient.post("$baseUrl/payment") {
        contentType(ContentType.Application.Json)
        setBody(paymentDto)
    }.body()

    suspend fun transferPayment(
        request: PaymentTransferRequest,
    ): PaymentTransferResponse = httpClient.post("$baseUrl/payment/transfer") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()

    suspend fun deletePayment(
        paymentId: Long
    ): Boolean = httpClient.delete("$baseUrl/payment/${paymentId}/delete") {
        parameter("paymentId", paymentId)
    }.body()


}