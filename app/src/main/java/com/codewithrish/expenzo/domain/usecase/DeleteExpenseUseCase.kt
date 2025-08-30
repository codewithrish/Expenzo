package com.codewithrish.expenzo.domain.usecase

import com.codewithrish.expenzo.domain.repository.ExpenseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeleteExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {

    sealed class Result {
        object Success : Result()
        data class Error(val message: String) : Result()
        object ExpenseNotFound : Result()
    }

    suspend operator fun invoke(expenseId: String): Result {
        return try {
            // Check if expense exists before deleting
            val existingExpense = repository.getExpenseById(expenseId)
            if (existingExpense == null) {
                return Result.ExpenseNotFound
            }

            // Delete expense from repository
            repository.deleteExpense(expenseId)
            Result.Success
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to delete expense")
        }
    }

    suspend fun deleteMultiple(expenseIds: List<String>): Result {
        return try {
            expenseIds.forEach { id ->
                repository.deleteExpense(id)
            }
            Result.Success
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to delete expenses")
        }
    }
}