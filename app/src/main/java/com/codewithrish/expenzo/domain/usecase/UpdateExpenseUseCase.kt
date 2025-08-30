package com.codewithrish.expenzo.domain.usecase

import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.domain.repository.ExpenseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdateExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository,
    private val validateExpenseUseCase: ValidateExpenseUseCase
) {

    sealed class Result {
        object Success : Result()
        data class Error(val message: String) : Result()
        object ExpenseNotFound : Result()
    }

    suspend operator fun invoke(expense: Expense): Result {
        return try {
            // Check if expense exists
            val existingExpense = repository.getExpenseById(expense.id)
            if (existingExpense == null) {
                return Result.ExpenseNotFound
            }

            // Validate updated expense
            val validationResult = validateExpenseUseCase(expense)
            if (!validationResult.isValid) {
                return Result.Error(validationResult.errorMessage ?: "Invalid expense data")
            }

            // Update expense in repository
            repository.updateExpense(expense)
            Result.Success
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to update expense")
        }
    }
}