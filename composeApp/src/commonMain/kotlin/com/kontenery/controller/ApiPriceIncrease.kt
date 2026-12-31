package com.kontenery.controller

import com.kontenery.config.ApiConfig.baseUrl
import com.kontenery.model.PriceIncreasePreviewResponse
import com.kontenery.model.PriceIncreaseRequest
import com.kontenery.model.PriceIncreaseSendResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class ApiPriceIncrease(
    private val httpClient: HttpClient,
) {
    suspend fun preview(
        clientId: Long,
        percent: String,
        inflationUrl: String,
    ): PriceIncreasePreviewResponse {
        val response = httpClient.get("$baseUrl/priceIncrease/$clientId/preview") {
            parameter("percent", percent)
            parameter("inflationUrl", inflationUrl)
        }
        if (!response.status.isSuccess()) {
            throw IllegalStateException(response.bodyAsText().ifBlank { "Nie udało się przygotować podglądu" })
        }
        return response.body()
    }

    suspend fun send(
        clientId: Long,
        percent: String,
        inflationUrl: String,
    ): PriceIncreaseSendResponse {
        val response = httpClient.post("$baseUrl/priceIncrease/$clientId/send") {
            contentType(ContentType.Application.Json)
            setBody(PriceIncreaseRequest(percent = percent, inflationUrl = inflationUrl))
        }
        if (!response.status.isSuccess()) {
            throw IllegalStateException(response.bodyAsText().ifBlank { "Nie udało się wysłać maila o podwyżce" })
        }
        return response.body()
    }
}
