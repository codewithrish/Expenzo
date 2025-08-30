// AddExpenseUseCase.kt
package com.codewithrish.expenzo.domain.usecase

import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.domain.repository.ExpenseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository,
    private val validateExpenseUseCase: ValidateExpenseUseCase
) {

    sealed class Result {
        object Success : Result()
        data class Error(val message: String) : Result()
    }

    suspend operator fun invoke(expense: Expense): Result {
        return try {
            // Validate expense before adding
            val validationResult = validateExpenseUseCase(expense)
            if (!validationResult.isValid) {
                return Result.Error(validationResult.errorMessage ?: "Invalid expense data")
            }

            // Add expense to repository
            repository.addExpense(expense)
            Result.Success
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to add expense")
        }
    }
}