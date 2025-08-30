package com.codewithrish.expenzo.data.mock

import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.domain.model.Expense
import java.time.LocalDate

object MockExpenseData {

    val sampleExpenses = listOf(
        Expense(
            id = "1",
            title = "Office Lunch",
            amount = 25.50,
            category = Category.FOOD,
            date = LocalDate.now(),
            description = "Team lunch at local restaurant"
        ),
        Expense(
            id = "2",
            title = "Uber to Client Meeting",
            amount = 18.75,
            category = Category.TRAVEL,
            date = LocalDate.now().minusDays(1),
            description = "Transportation to downtown office"
        ),
        Expense(
            id = "3",
            title = "Software Developer Salary",
            amount = 5000.0,
            category = Category.STAFF,
            date = LocalDate.now().minusDays(2),
            description = "Monthly salary payment"
        ),
        Expense(
            id = "4",
            title = "Office Electricity Bill",
            amount = 120.0,
            category = Category.UTILITY,
            date = LocalDate.now().minusDays(3),
            description = "Monthly electricity charges"
        ),
        Expense(
            id = "5",
            title = "Coffee Supplies",
            amount = 45.0,
            category = Category.FOOD,
            date = LocalDate.now().minusDays(4),
            description = "Monthly coffee and snacks for office"
        ),
        Expense(
            id = "6",
            title = "Flight to Conference",
            amount = 350.0,
            category = Category.TRAVEL,
            date = LocalDate.now().minusDays(5),
            description = "Round trip flight for tech conference"
        ),
        Expense(
            id = "7",
            title = "Internet Service",
            amount = 80.0,
            category = Category.UTILITY,
            date = LocalDate.now().minusDays(6),
            description = "Monthly internet subscription"
        ),
        Expense(
            id = "8",
            title = "Freelancer Payment",
            amount = 800.0,
            category = Category.STAFF,
            date = LocalDate.now().minusDays(7),
            description = "UI/UX designer payment"
        )
    )

    fun getExpensesByCategory(category: Category): List<Expense> {
        return sampleExpenses.filter { it.category == category }
    }

    fun getExpensesByDateRange(startDate: LocalDate, endDate: LocalDate): List<Expense> {
        return sampleExpenses.filter { expense ->
            !expense.date.isBefore(startDate) && !expense.date.isAfter(endDate)
        }
    }

    fun getTotalAmount(): Double {
        return sampleExpenses.sumOf { it.amount }
    }

    fun getTotalAmountByCategory(category: Category): Double {
        return getExpensesByCategory(category).sumOf { it.amount }
    }

    fun getRecentExpenses(limit: Int = 5): List<Expense> {
        return sampleExpenses.sortedByDescending { it.date }.take(limit)
    }
}