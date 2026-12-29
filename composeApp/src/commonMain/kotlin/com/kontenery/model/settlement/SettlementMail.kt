package com.kontenery.model.settlement

import kotlinx.serialization.Serializable

/** `GET /settlement/{clientId}/lastSend` — `{ clientId, lastSentAt }` ISO-8601 albo `null`. */
@Serializable
data class SettlementLastSendResponse(
    val clientId: Long,
    val lastSentAt: String? = null,
)

/** `POST /settlement/{clientId}/send` — `{ clientId, lastSentAt, recipient }`. */
@Serializable
data class SettlementSendClientResponse(
    val clientId: Long,
    val lastSentAt: String,
    val recipient: String,
)

/** Fragment `GET /settlement/{clientId}` potrzebny panelowi: data ostatniej wysyłki. */
@Serializable
data class SettlementOperationsResponse(
    val clientId: Long,
    val currentYear: Int,
    val asOf: String,
    val lastSentAt: String? = null,
)
