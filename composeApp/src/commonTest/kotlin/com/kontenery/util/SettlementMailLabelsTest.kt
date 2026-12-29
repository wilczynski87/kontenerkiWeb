package com.kontenery.util

import kotlin.test.Test
import kotlin.test.assertEquals

class SettlementMailLabelsTest {

    @Test
    fun clientBalanceAddsOpeningBalanceToYearPaymentsMinusInvoices() {
        assertEquals(-4805.12, clientPaymentsBalance(-3430.00, 1626.28 * 2, 1877.44), 0.001)
        assertEquals(150.0, clientPaymentsBalance(null, 100.0, 250.0), 0.001)
    }

    @Test
    fun lastSendDateLabelFormatsIsoDateAndFallsBackWhenMissing() {
        assertEquals("brak", lastSettlementMailDateLabel(null))
        assertEquals("brak", lastSettlementMailDateLabel("  "))
        assertEquals("11/12/2026", lastSettlementMailDateLabel("2026-12-11"))
        assertEquals("11/12/2026", lastSettlementMailDateLabel("2026-12-11T08:15:00Z"))
    }
}
