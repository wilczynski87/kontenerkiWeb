package com.kontenery.util

import com.kontenery.config.apiDeviceLabel
import kotlinx.datetime.LocalDate

/** Przycisk i data ostatniej wysyłki są tylko w lokalnej aplikacji desktopowej. */
fun settlementMailControlsVisible(deviceLabel: String = apiDeviceLabel()): Boolean =
    deviceLabel == "desktop"

fun lastSettlementMailDateLabel(raw: String?): String {
    val value = raw?.trim().orEmpty()
    if (value.isEmpty()) return "brak"
    val datePart = value.substringBefore('T').substringBefore(' ')
    return runCatching { formatLocalDate(LocalDate.parse(datePart)) }.getOrDefault(value)
}
