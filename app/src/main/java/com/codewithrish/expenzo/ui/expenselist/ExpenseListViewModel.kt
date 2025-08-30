// ExpenseListViewModel.kt
package com.codewithrish.expenzo.ui.expenselist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val getExpensesByDateUseCase: GetExpensesByDateUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val getExpenseReportUseCase: GetExpenseReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseListUiState())
    val uiState: StateFlow<ExpenseListUiState> = _uiState.asStateFlow()

    private val _selectedDateRange = MutableStateFlow(DateRange.TODAY)
    val selectedDateRange: StateFlow<DateRange> = _selectedDateRange.asStateFlow()

    init {
        loadExpenses()
    }

    fun onDateRangeChanged(dateRange: DateRange) {
        _selectedDateRange.value = dateRange
        loadExpenses()
    }

    fun onCategoryFilterChanged(category: Category?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        loadExpenses()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        loadExpenses()
    }

    fun onDeleteExpense(expenseId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            when (val result = deleteExpenseUseCase(expenseId)) {
                is DeleteExpenseUseCase.Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = "Expense deleted successfully"
                    )
                }

                is DeleteExpenseUseCase.Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }

                is DeleteExpenseUseCase.Result.ExpenseNotFound -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Expense not found"
                    )
                }
            }
        }
    }

    fun onRefresh() {
        loadExpenses()
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val expensesFlow = when (_selectedDateRange.value) {
                    DateRange.TODAY -> getExpensesByDateUseCase.getTodayExpenses()
                    DateRange.WEEK -> getExpensesByDateUseCase.getCurrentWeekExpenses()
                    DateRange.MONTH -> getExpensesByDateUseCase.getCurrentMonthExpenses()
                    DateRange.ALL -> getExpensesByDateUseCase.getAllExpenses()
                }

                expensesFlow.collect { expenses ->
                    val filteredExpenses = filterExpenses(expenses)
                    val totalCount = filteredExpenses.size
                    val totalAmount = filteredExpenses.sumOf { it.amount }

                    _uiState.value = _uiState.value.copy(
                        expenses = filteredExpenses,
                        totalCount = totalCount,
                        totalAmount = totalAmount,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load expenses"
                )
            }
        }
    }

    private fun filterExpenses(expenses: List<Expense>): List<Expense> {
        val state = _uiState.value
        return expenses.filter { expense ->
            // Category filter
            val categoryMatch = state.selectedCategory?.let { category ->
                expense.category == category
            } ?: true

            // Search filter
            val searchMatch = state.searchQuery.takeIf { it.isNotBlank() }?.let { query ->
                expense.title.contains(query, ignoreCase = true) ||
                        expense.description?.contains(query, ignoreCase = true) == true ||
                        expense.category.displayName.contains(query, ignoreCase = true)
            } ?: true

            categoryMatch && searchMatch
        }
    }
}

data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val totalCount: Int = 0,
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val selectedCategory: Category? = null,
    val searchQuery: String = ""
)

enum class DateRange(val displayName: String) {
    TODAY("Today"),
    WEEK("This Week"),
    MONTH("This Month"),
    ALL("All Time")
}