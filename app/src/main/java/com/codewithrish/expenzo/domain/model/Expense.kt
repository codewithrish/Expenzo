package com.codewithrish.expenzo.domain.model

import java.time.LocalDate
import java.util.UUID

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val category: Category,
    val date: LocalDate,
    val description: String? = null
)