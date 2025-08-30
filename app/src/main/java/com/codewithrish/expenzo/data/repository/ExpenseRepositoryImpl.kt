package com.codewithrish.expenzo.data.repository

import com.codewithrish.expenzo.data.local.ExpenseDao
import com.codewithrish.expenzo.data.mapper.toDomain
import com.codewithrish.expenzo.data.mapper.toEntity
import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {

    override suspend fun addExpense(expense: Expense) {
        expenseDao.insertExpense(expense.toEntity())
    }

    override suspend fun deleteExpense(expenseId: String) {
        expenseDao.deleteExpenseById(expenseId)
    }

    override suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense.toEntity())
    }

    override fun getAllExpenses(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses().map { entities ->
            entities.toDomain()
        }
    }

    override fun getExpensesByDate(date: LocalDate): Flow<List<Expense>> {
        return expenseDao.getExpensesByDate(date).map { entities ->
            entities.toDomain()
        }
    }

    override fun getExpensesByDateRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<Expense>> {
        return expenseDao.getExpensesByDateRange(startDate, endDate).map { entities ->
            entities.toDomain()
        }
    }

    override suspend fun getExpenseById(id: String): Expense? {
        return expenseDao.getExpenseById(id)?.toDomain()
    }
}