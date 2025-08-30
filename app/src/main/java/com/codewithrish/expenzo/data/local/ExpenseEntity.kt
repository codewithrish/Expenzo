package com.codewithrish.expenzo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.codewithrish.expenzo.domain.model.Category
import java.time.LocalDate

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val amount: Double,
    val category: Category,
    val date: LocalDate,
    val description: String?
)