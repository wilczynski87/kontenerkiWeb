package com.kontenery.controller

import com.kontenery.config.ApiConfig.baseUrl
import com.kontenery.model.settlement.SettlementLastSendResponse
import com.kontenery.model.settlement.SettlementOperationsResponse
import com.kontenery.model.settlement.SettlementSendClientResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText

class ApiSettlement(
    private val httpClient: HttpClient,
) {
    suspend fun lastSend(clientId: Long): SettlementLastSendResponse =
        httpClient.get("$baseUrl/settlement/$clientId/lastSend").body()

    suspend fun operations(clientId: Long, year: Int? = null): SettlementOperationsResponse =
        httpClient.get("$baseUrl/settlement/$clientId") {
            if (year != null) parameter("year", year)
        }.body()

    suspend fun previewHtml(clientId: Long, year: Int? = null): String =
        httpClient.get("$baseUrl/settlement/$clientId/preview") {
            if (year != null) parameter("year", year)
        }.bodyAsText()

    suspend fun send(clientId: Long, year: Int? = null): Result<SettlementSendClientResponse> {
        return try {
            val result: SettlementSendClientResponse =
                httpClient.post("$baseUrl/settlement/$clientId/send") {
                    if (year != null) parameter("year", year)
                }.body()
            Result.success(result)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }
}
