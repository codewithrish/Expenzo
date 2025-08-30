// GetExpenseReportUseCase.kt
package com.codewithrish.expenzo.domain.usecase

import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetExpenseReportUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {

    data class ExpenseReport(
        val totalAmount: Double,
        val totalExpenses: Int,
        val categoryBreakdown: Map<Category, CategorySummary>,
        val period: String,
        val averagePerDay: Double,
        val highestExpense: Expense?,
        val mostExpensiveCategory: Category?
    )

    data class CategorySummary(
        val category: Category,
        val totalAmount: Double,
        val expenseCount: Int,
        val percentage: Double
    )

    fun getMonthlyReport(year: Int, month: Int): Flow<ExpenseReport> {
        val startDate = LocalDate.of(year, month, 1)
        val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())

        return repository.getExpensesByDateRange(startDate, endDate)
            .map { expenses ->
                generateReport(
                    expenses = expenses,
                    period = startDate.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                    days = startDate.lengthOfMonth()
                )
            }
    }

    fun getWeeklyReport(startDate: LocalDate): Flow<ExpenseReport> {
        val endDate = startDate.plusDays(6)

        return repository.getExpensesByDateRange(startDate, endDate)
            .map { expenses ->
                generateReport(
                    expenses = expenses,
                    period = "${startDate.format(DateTimeFormatter.ofPattern("MMM dd"))} - ${
                        endDate.format(
                            DateTimeFormatter.ofPattern("MMM dd, yyyy")
                        )
                    }",
                    days = 7
                )
            }
    }

    fun getYearlyReport(year: Int): Flow<ExpenseReport> {
        val startDate = LocalDate.of(year, 1, 1)
        val endDate = LocalDate.of(year, 12, 31)

        return repository.getExpensesByDateRange(startDate, endDate)
            .map { expenses ->
                generateReport(
                    expenses = expenses,
                    period = year.toString(),
                    days = if (startDate.isLeapYear) 366 else 365
                )
            }
    }

    fun getCustomRangeReport(startDate: LocalDate, endDate: LocalDate): Flow<ExpenseReport> {
        return repository.getExpensesByDateRange(startDate, endDate)
            .map { expenses ->
                val days = startDate.until(endDate).days + 1
                generateReport(
                    expenses = expenses,
                    period = "${startDate.format(DateTimeFormatter.ofPattern("MMM dd"))} - ${
                        endDate.format(
                            DateTimeFormatter.ofPattern("MMM dd, yyyy")
                        )
                    }",
                    days = days.toInt()
                )
            }
    }

    private fun generateReport(expenses: List<Expense>, period: String, days: Int): ExpenseReport {
        val totalAmount = expenses.sumOf { it.amount }
        val totalExpenses = expenses.size

        // Category breakdown
        val categoryBreakdown = Category.values().associateWith { category ->
            val categoryExpenses = expenses.filter { it.category == category }
            val categoryTotal = categoryExpenses.sumOf { it.amount }
            val percentage = if (totalAmount > 0) (categoryTotal / totalAmount) * 100 else 0.0

            CategorySummary(
                category = category,
                totalAmount = categoryTotal,
                expenseCount = categoryExpenses.size,
                percentage = percentage
            )
        }

        // Find highest expense
        val highestExpense = expenses.maxByOrNull { it.amount }

        // Find most expensive category
        val mostExpensiveCategory = categoryBreakdown.maxByOrNull { it.value.totalAmount }?.key

        // Calculate average per day
        val averagePerDay = if (days > 0) totalAmount / days else 0.0

        return ExpenseReport(
            totalAmount = totalAmount,
            totalExpenses = totalExpenses,
            categoryBreakdown = categoryBreakdown,
            period = period,
            averagePerDay = averagePerDay,
            highestExpense = highestExpense,
            mostExpensiveCategory = mostExpensiveCategory
        )
    }

    fun getCategoryTrends(category: Category, months: Int = 12): Flow<List<MonthlyTrend>> {
        val endDate = LocalDate.now()
        val startDate = endDate.minusMonths(months.toLong()).withDayOfMonth(1)

        return repository.getExpensesByDateRange(startDate, endDate)
            .map { expenses ->
                val categoryExpenses = expenses.filter { it.category == category }

                generateMonthlyTrends(categoryExpenses, months)
            }
    }

    data class MonthlyTrend(
        val month: String,
        val amount: Double,
        val expenseCount: Int
    )

    private fun generateMonthlyTrends(expenses: List<Expense>, months: Int): List<MonthlyTrend> {
        val trends = mutableListOf<MonthlyTrend>()
        val endDate = LocalDate.now()

        repeat(months) { i ->
            val month = endDate.minusMonths(i.toLong())
            val monthStart = month.withDayOfMonth(1)
            val monthEnd = month.withDayOfMonth(month.lengthOfMonth())

            val monthExpenses = expenses.filter { expense ->
                !expense.date.isBefore(monthStart) && !expense.date.isAfter(monthEnd)
            }

            trends.add(
                MonthlyTrend(
                    month = month.format(DateTimeFormatter.ofPattern("MMM yyyy")),
                    amount = monthExpenses.sumOf { it.amount },
                    expenseCount = monthExpenses.size
                )
            )
        }

        return trends.reversed() // Return in chronological order
    }
}