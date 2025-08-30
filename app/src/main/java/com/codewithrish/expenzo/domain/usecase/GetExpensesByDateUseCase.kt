// GetExpensesByDateUseCase.kt
package com.codewithrish.expenzo.domain.usecase

import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetExpensesByDateUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {

    fun getAllExpenses(): Flow<List<Expense>> {
        return repository.getAllExpenses()
    }

    fun getExpensesByDate(date: LocalDate): Flow<List<Expense>> {
        return repository.getExpensesByDate(date)
    }

    fun getExpensesByDateRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<Expense>> {
        return repository.getExpensesByDateRange(startDate, endDate)
    }

    fun getTodayExpenses(): Flow<List<Expense>> {
        return getExpensesByDate(LocalDate.now())
    }

    fun getCurrentWeekExpenses(): Flow<List<Expense>> {
        val today = LocalDate.now()
        val startOfWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1)
        val endOfWeek = startOfWeek.plusDays(6)
        return getExpensesByDateRange(startOfWeek, endOfWeek)
    }

    fun getCurrentMonthExpenses(): Flow<List<Expense>> {
        val today = LocalDate.now()
        val startOfMonth = today.withDayOfMonth(1)
        val endOfMonth = today.withDayOfMonth(today.lengthOfMonth())
        return getExpensesByDateRange(startOfMonth, endOfMonth)
    }

    suspend fun getExpenseById(id: String): Expense? {
        return repository.getExpenseById(id)
    }
}