// ExpenseReportViewModel.kt
package com.codewithrish.expenzo.ui.expensereport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.domain.usecase.GetExpenseReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class ExpenseReportViewModel @Inject constructor(
    private val getExpenseReportUseCase: GetExpenseReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseReportUiState())
    val uiState: StateFlow<ExpenseReportUiState> = _uiState.asStateFlow()

    private val _selectedReportType = MutableStateFlow(ReportType.MONTHLY)
    val selectedReportType: StateFlow<ReportType> = _selectedReportType.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _categoryTrends =
        MutableStateFlow<Map<Category, List<GetExpenseReportUseCase.MonthlyTrend>>>(emptyMap())
    val categoryTrends: StateFlow<Map<Category, List<GetExpenseReportUseCase.MonthlyTrend>>> =
        _categoryTrends.asStateFlow()

    init {
        loadReport()
        loadCategoryTrends()
    }

    fun onReportTypeChanged(reportType: ReportType) {
        _selectedReportType.value = reportType
        loadReport()
    }

    fun onDateChanged(date: LocalDate) {
        _selectedDate.value = date
        loadReport()
    }

    fun onCustomDateRangeSelected(startDate: LocalDate, endDate: LocalDate) {
        _uiState.value = _uiState.value.copy(
            customStartDate = startDate,
            customEndDate = endDate
        )
        loadCustomRangeReport(startDate, endDate)
    }

    fun onRefresh() {
        loadReport()
        loadCategoryTrends()
    }

    fun onCategorySelected(category: Category?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun loadReport() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val reportFlow = when (_selectedReportType.value) {
                    ReportType.MONTHLY -> {
                        val yearMonth = YearMonth.from(_selectedDate.value)
                        getExpenseReportUseCase.getMonthlyReport(
                            yearMonth.year,
                            yearMonth.monthValue
                        )
                    }

                    ReportType.WEEKLY -> {
                        val startOfWeek =
                            _selectedDate.value.minusDays(_selectedDate.value.dayOfWeek.value - 1L)
                        getExpenseReportUseCase.getWeeklyReport(startOfWeek)
                    }

                    ReportType.YEARLY -> {
                        getExpenseReportUseCase.getYearlyReport(_selectedDate.value.year)
                    }

                    ReportType.CUSTOM -> {
                        val state = _uiState.value
                        if (state.customStartDate != null && state.customEndDate != null) {
                            getExpenseReportUseCase.getCustomRangeReport(
                                state.customStartDate!!,
                                state.customEndDate!!
                            )
                        } else {
                            // Default to current month if custom dates not set
                            val yearMonth = YearMonth.from(_selectedDate.value)
                            getExpenseReportUseCase.getMonthlyReport(
                                yearMonth.year,
                                yearMonth.monthValue
                            )
                        }
                    }
                }

                reportFlow.collect { report ->
                    _uiState.value = _uiState.value.copy(
                        report = report,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load report"
                )
            }
        }
    }

    private fun loadCustomRangeReport(startDate: LocalDate, endDate: LocalDate) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                getExpenseReportUseCase.getCustomRangeReport(startDate, endDate).collect { report ->
                    _uiState.value = _uiState.value.copy(
                        report = report,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load custom range report"
                )
            }
        }
    }

    private fun loadCategoryTrends() {
        viewModelScope.launch {
            try {
                val trendsMap = mutableMapOf<Category, List<GetExpenseReportUseCase.MonthlyTrend>>()

                Category.values().forEach { category ->
                    getExpenseReportUseCase.getCategoryTrends(category, 6).collect { trends ->
                        trendsMap[category] = trends
                        _categoryTrends.value = trendsMap.toMap()
                    }
                }
            } catch (e: Exception) {
                // Silently fail for trends - not critical for main report
            }
        }
    }

    fun navigateToPreviousPeriod() {
        when (_selectedReportType.value) {
            ReportType.MONTHLY -> {
                _selectedDate.value = _selectedDate.value.minusMonths(1)
            }

            ReportType.WEEKLY -> {
                _selectedDate.value = _selectedDate.value.minusWeeks(1)
            }

            ReportType.YEARLY -> {
                _selectedDate.value = _selectedDate.value.minusYears(1)
            }

            ReportType.CUSTOM -> {
                // Don't navigate for custom range
                return
            }
        }
        loadReport()
    }

    fun navigateToNextPeriod() {
        when (_selectedReportType.value) {
            ReportType.MONTHLY -> {
                _selectedDate.value = _selectedDate.value.plusMonths(1)
            }

            ReportType.WEEKLY -> {
                _selectedDate.value = _selectedDate.value.plusWeeks(1)
            }

            ReportType.YEARLY -> {
                _selectedDate.value = _selectedDate.value.plusYears(1)
            }

            ReportType.CUSTOM -> {
                // Don't navigate for custom range
                return
            }
        }
        loadReport()
    }

    fun getCurrentPeriodTitle(): String {
        return when (_selectedReportType.value) {
            ReportType.MONTHLY -> {
                YearMonth.from(_selectedDate.value).toString()
            }

            ReportType.WEEKLY -> {
                val startOfWeek =
                    _selectedDate.value.minusDays(_selectedDate.value.dayOfWeek.value - 1L)
                val endOfWeek = startOfWeek.plusDays(6)
                "${startOfWeek.dayOfMonth}-${endOfWeek.dayOfMonth} ${startOfWeek.month.name}"
            }

            ReportType.YEARLY -> {
                _selectedDate.value.year.toString()
            }

            ReportType.CUSTOM -> {
                val state = _uiState.value
                if (state.customStartDate != null && state.customEndDate != null) {
                    "${state.customStartDate} to ${state.customEndDate}"
                } else {
                    "Custom Range"
                }
            }
        }
    }

    fun getInsights(): List<ReportInsight> {
        val report = _uiState.value.report ?: return emptyList()
        val insights = mutableListOf<ReportInsight>()

        // Total spending insight
        if (report.totalAmount > 0) {
            insights.add(
                ReportInsight(
                    title = "Total Spent",
                    value = "$${String.format("%.2f", report.totalAmount)}",
                    description = "across ${report.totalExpenses} transactions",
                    type = InsightType.TOTAL_SPENDING
                )
            )
        }

        // Average per day insight
        if (report.averagePerDay > 0) {
            insights.add(
                ReportInsight(
                    title = "Daily Average",
                    value = "$${String.format("%.2f", report.averagePerDay)}",
                    description = "average spending per day",
                    type = InsightType.DAILY_AVERAGE
                )
            )
        }

        // Highest expense insight
        report.highestExpense?.let { expense ->
            insights.add(
                ReportInsight(
                    title = "Largest Expense",
                    value = "$${String.format("%.2f", expense.amount)}",
                    description = expense.title,
                    type = InsightType.HIGHEST_EXPENSE
                )
            )
        }

        // Top category insight
        report.mostExpensiveCategory?.let { category ->
            val categoryData = report.categoryBreakdown[category]
            if (categoryData != null && categoryData.totalAmount > 0) {
                insights.add(
                    ReportInsight(
                        title = "Top Category",
                        value = category.displayName,
                        description = "$${
                            String.format(
                                "%.2f",
                                categoryData.totalAmount
                            )
                        } (${String.format("%.1f", categoryData.percentage)}%)",
                        type = InsightType.TOP_CATEGORY
                    )
                )
            }
        }

        return insights
    }
}

data class ExpenseReportUiState(
    val report: GetExpenseReportUseCase.ExpenseReport? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedCategory: Category? = null,
    val customStartDate: LocalDate? = null,
    val customEndDate: LocalDate? = null
)

enum class ReportType(val displayName: String) {
    MONTHLY("Monthly"),
    WEEKLY("Weekly"),
    YEARLY("Yearly"),
    CUSTOM("Custom Range")
}

data class ReportInsight(
    val title: String,
    val value: String,
    val description: String,
    val type: InsightType
)

enum class InsightType {
    TOTAL_SPENDING,
    DAILY_AVERAGE,
    HIGHEST_EXPENSE,
    TOP_CATEGORY
}