package com.kontenery.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettlementMailLabelsTest {

    @Test
    fun settlementMailControlsStayOnTheLocalDesktopAdminApp() {
        assertTrue(settlementMailControlsVisible("desktop"))
        assertFalse(settlementMailControlsVisible("przeglądarka"))
        assertFalse(settlementMailControlsVisible("telefon Android"))
        assertFalse(settlementMailControlsVisible("emulator Android"))
    }

    @Test
    fun lastSendDateLabelFormatsIsoDateAndFallsBackWhenMissing() {
        assertEquals("brak", lastSettlementMailDateLabel(null))
        assertEquals("brak", lastSettlementMailDateLabel("  "))
        assertEquals("11/12/2026", lastSettlementMailDateLabel("2026-12-11"))
        assertEquals("11/12/2026", lastSettlementMailDateLabel("2026-12-11T08:15:00Z"))
    }
}
