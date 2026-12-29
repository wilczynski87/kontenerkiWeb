package com.kontenery.util

import kotlinx.datetime.LocalDate

fun clientPaymentsBalance(
    previousYearsBalance: Double?,
    yearInvoices: Double,
    yearPayments: Double,
): Double = (previousYearsBalance ?: 0.0) + (yearPayments - yearInvoices)

fun lastSettlementMailDateLabel(raw: String?): String {
    val value = raw?.trim().orEmpty()
    if (value.isEmpty()) return "brak"
    val datePart = value.substringBefore('T').substringBefore(' ')
    return runCatching { formatLocalDate(LocalDate.parse(datePart)) }.getOrDefault(value)
}
