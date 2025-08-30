package com.codewithrish.expenzo.ui.expensereport

import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Utility to create mocked last 7 days daily totals
fun getMockLast7DaysTotals(): List<Pair<LocalDate, Double>> {
    val today = LocalDate.now()
    return (0..6).map { offset ->
        val date = today.minusDays(6 - offset.toLong())
        date to (50..500).random().toDouble() // Mocked amount between 50-500
    }
}
