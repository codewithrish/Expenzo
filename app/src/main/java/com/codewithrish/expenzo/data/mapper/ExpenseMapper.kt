// ExpenseMapper.kt - Entity ↔ Domain mapping

package com.codewithrish.expenzo.data.mapper

import com.codewithrish.expenzo.data.local.ExpenseEntity
import com.codewithrish.expenzo.domain.model.Expense

fun ExpenseEntity.toDomain(): Expense {
    return Expense(
        id = id,
        title = title,
        amount = amount,
        category = category,
        date = date,
        description = description
    )
}

fun Expense.toEntity(): ExpenseEntity {
    return ExpenseEntity(
        id = id,
        title = title,
        amount = amount,
        category = category,
        date = date,
        description = description
    )
}

fun List<ExpenseEntity>.toDomain(): List<Expense> {
    return map { it.toDomain() }
}

fun List<Expense>.toEntity(): List<ExpenseEntity> {
    return map { it.toEntity() }
}