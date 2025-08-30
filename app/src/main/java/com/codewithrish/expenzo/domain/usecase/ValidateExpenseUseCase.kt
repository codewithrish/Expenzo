package com.codewithrish.expenzo.domain.usecase

import com.codewithrish.expenzo.domain.model.Expense
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ValidateExpenseUseCase @Inject constructor() {

    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String? = null
    )

    operator fun invoke(expense: Expense): ValidationResult {
        // Validate title
        if (expense.title.isBlank()) {
            return ValidationResult(false, "Expense title cannot be empty")
        }

        if (expense.title.length > 100) {
            return ValidationResult(false, "Expense title cannot exceed 100 characters")
        }

        // Validate amount
        if (expense.amount <= 0) {
            return ValidationResult(false, "Expense amount must be greater than 0")
        }

        if (expense.amount > 1_000_000) {
            return ValidationResult(false, "Expense amount cannot exceed $1,000,000")
        }

        // Validate date
        val today = LocalDate.now()
        val maxFutureDate = today.plusYears(1)
        val minPastDate = today.minusYears(10)

        if (expense.date.isAfter(maxFutureDate)) {
            return ValidationResult(false, "Expense date cannot be more than 1 year in the future")
        }

        if (expense.date.isBefore(minPastDate)) {
            return ValidationResult(false, "Expense date cannot be more than 10 years in the past")
        }

        // Validate description length if provided
        expense.description?.let { description ->
            if (description.length > 500) {
                return ValidationResult(false, "Description cannot exceed 500 characters")
            }
        }

        // All validations passed
        return ValidationResult(true)
    }

    fun validateAmount(amount: String): ValidationResult {
        if (amount.isBlank()) {
            return ValidationResult(false, "Amount cannot be empty")
        }

        val numericAmount = amount.toDoubleOrNull()
            ?: return ValidationResult(false, "Amount must be a valid number")

        if (numericAmount <= 0) {
            return ValidationResult(false, "Amount must be greater than 0")
        }

        if (numericAmount > 1_000_000) {
            return ValidationResult(false, "Amount cannot exceed $1,000,000")
        }

        return ValidationResult(true)
    }

    fun validateTitle(title: String): ValidationResult {
        if (title.isBlank()) {
            return ValidationResult(false, "Title cannot be empty")
        }

        if (title.length > 100) {
            return ValidationResult(false, "Title cannot exceed 100 characters")
        }

        return ValidationResult(true)
    }
}