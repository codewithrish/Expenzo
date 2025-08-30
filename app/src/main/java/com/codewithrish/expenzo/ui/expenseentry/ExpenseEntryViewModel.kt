// ExpenseEntryViewModel.kt
package com.codewithrish.expenzo.ui.expenseentry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codewithrish.expenzo.data.mock.MockExpenseData.sampleExpenses
import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ExpenseEntryViewModel @Inject constructor(
    private val addExpenseUseCase: AddExpenseUseCase,
    private val updateExpenseUseCase: UpdateExpenseUseCase,
    private val getExpensesByDateUseCase: GetExpensesByDateUseCase,
    private val validateExpenseUseCase: ValidateExpenseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseEntryUiState())
    val uiState: StateFlow<ExpenseEntryUiState> = _uiState.asStateFlow()

    // Add a backing mutable state flow
    private val _totalSpentToday = MutableStateFlow(0.0)
    val totalSpentToday: StateFlow<Double> = _totalSpentToday.asStateFlow()

    private var existingExpenseId: String? = null

    init {
        calculateTotalSpentToday()
    }

    // Call this from load or init block
    fun calculateTotalSpentToday() {
        viewModelScope.launch {
            getExpensesByDateUseCase.getTodayExpenses()
                .collect { expenses ->
                    _totalSpentToday.value = expenses.sumOf { it.amount }
                }
        }
    }

    fun loadExpenseForEdit(expenseId: String) {
        existingExpenseId = expenseId
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val expense = getExpensesByDateUseCase.getExpenseById(expenseId)
                if (expense != null) {
                    _uiState.value = _uiState.value.copy(
                        title = expense.title,
                        amount = expense.amount.toString(),
                        category = expense.category,
                        date = expense.date,
                        description = expense.description ?: "",
                        isLoading = false,
                        isEditMode = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Expense not found"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load expense"
                )
            }
        }
    }

    fun onTitleChanged(title: String) {
        _uiState.value = _uiState.value.copy(
            title = title,
            titleError = null
        )
        validateTitle(title)
    }

    fun onAmountChanged(amount: String) {
        _uiState.value = _uiState.value.copy(
            amount = amount,
            amountError = null
        )
        validateAmount(amount)
    }

    fun onCategoryChanged(category: Category) {
        _uiState.value = _uiState.value.copy(category = category)
    }

    fun onDateChanged(date: LocalDate) {
        _uiState.value = _uiState.value.copy(date = date)
    }

    fun onDescriptionChanged(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun onSaveExpense() {
        val state = _uiState.value

        // Validate all fields
        val titleValidation = validateExpenseUseCase.validateTitle(state.title)
        val amountValidation = validateExpenseUseCase.validateAmount(state.amount)

        _uiState.value = state.copy(
            titleError = if (!titleValidation.isValid) titleValidation.errorMessage else null,
            amountError = if (!amountValidation.isValid) amountValidation.errorMessage else null
        )

        if (!titleValidation.isValid || !amountValidation.isValid) {
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val expense = Expense(
                    id = existingExpenseId ?: java.util.UUID.randomUUID().toString(),
                    title = state.title,
                    amount = state.amount.toDouble(),
                    category = state.category,
                    date = state.date,
                    description = state.description.takeIf { it.isNotBlank() }
                )

                val result = if (existingExpenseId != null) {
                    updateExpenseUseCase(expense)
                } else {
                    addExpenseUseCase(expense)
                }

                when (result) {
                    is AddExpenseUseCase.Result.Success,
                    is UpdateExpenseUseCase.Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSaved = true
                        )
                    }

                    is AddExpenseUseCase.Result.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = (result as AddExpenseUseCase.Result.Error).message
                        )
                    }

                    is UpdateExpenseUseCase.Result.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = (result as UpdateExpenseUseCase.Result.Error).message
                        )
                    }

                    is UpdateExpenseUseCase.Result.ExpenseNotFound -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Expense not found"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to save expense"
                )
            }
        }
    }

    fun onSeedSampleExpenses() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // Iterate and insert all sample expenses
                sampleExpenses.forEach { expense ->
                    addExpenseUseCase(expense)
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSaved = true
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to seed expenses"
                )
            }
        }
    }


    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun validateTitle(title: String) {
        val validation = validateExpenseUseCase.validateTitle(title)
        _uiState.value = _uiState.value.copy(
            titleError = if (!validation.isValid) validation.errorMessage else null
        )
    }

    private fun validateAmount(amount: String) {
        val validation = validateExpenseUseCase.validateAmount(amount)
        _uiState.value = _uiState.value.copy(
            amountError = if (!validation.isValid) validation.errorMessage else null
        )
    }
}

data class ExpenseEntryUiState(
    val title: String = "",
    val amount: String = "",
    val category: Category = Category.FOOD,
    val date: LocalDate = LocalDate.now(),
    val description: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val titleError: String? = null,
    val amountError: String? = null,
    val isSaved: Boolean = false,
    val isEditMode: Boolean = false
)