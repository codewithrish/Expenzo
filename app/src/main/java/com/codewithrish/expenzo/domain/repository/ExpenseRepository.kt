package com.codewithrish.expenzo.domain.repository

import com.codewithrish.expenzo.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ExpenseRepository {
    suspend fun addExpense(expense: Expense)
    suspend fun deleteExpense(expenseId: String)
    suspend fun updateExpense(expense: Expense)
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpensesByDate(date: LocalDate): Flow<List<Expense>>
    fun getExpensesByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Expense>>
    suspend fun getExpenseById(id: String): Expense?
}