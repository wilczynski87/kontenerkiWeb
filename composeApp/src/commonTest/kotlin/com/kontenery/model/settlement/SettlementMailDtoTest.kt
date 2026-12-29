package com.kontenery.model.settlement

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SettlementMailDtoTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun lastSendReadsIsoTimestampOrNull() {
        val sent = json.decodeFromString<SettlementLastSendResponse>(
            """{"clientId":7,"lastSentAt":"2026-12-29T16:50:00Z"}""",
        )
        assertEquals(7, sent.clientId)
        assertEquals("2026-12-29T16:50:00Z", sent.lastSentAt)

        val never = json.decodeFromString<SettlementLastSendResponse>(
            """{"clientId":7,"lastSentAt":null}""",
        )
        assertNull(never.lastSentAt)
    }

    @Test
    fun sendResponseKeepsRecipientAndLastSentAt() {
        val sent = json.decodeFromString<SettlementSendClientResponse>(
            """{"clientId":7,"lastSentAt":"2026-12-29T17:10:00Z","recipient":"klient@example.com"}""",
        )
        assertEquals("2026-12-29T17:10:00Z", sent.lastSentAt)
        assertEquals("klient@example.com", sent.recipient)
    }

    @Test
    fun operationsResponseExposesLastSentAt() {
        val operations = json.decodeFromString<SettlementOperationsResponse>(
            """{"clientId":7,"currentYear":2026,"asOf":"2026-12-29","lastSentAt":"2026-12-11T08:15:00Z","operations":[]}""",
        )
        assertEquals("2026-12-11T08:15:00Z", operations.lastSentAt)
    }
}
