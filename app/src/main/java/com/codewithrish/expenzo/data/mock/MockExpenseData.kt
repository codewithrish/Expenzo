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
        ),
        Expense(
            id = "9",
            title = "Office Stationery",
            amount = 60.0,
            category = Category.UTILITY,
            date = LocalDate.now().minusDays(8),
            description = "Pens, papers, and supplies"
        ),
        Expense(
            id = "10",
            title = "Client Dinner",
            amount = 150.0,
            category = Category.FOOD,
            date = LocalDate.now().minusDays(9),
            description = "Dinner with potential client"
        ),
        Expense(
            id = "11",
            title = "Taxi to Airport",
            amount = 35.0,
            category = Category.TRAVEL,
            date = LocalDate.now().minusDays(10),
            description = "Airport transfer"
        ),
        Expense(
            id = "12",
            title = "Graphic Designer Salary",
            amount = 3000.0,
            category = Category.STAFF,
            date = LocalDate.now().minusDays(11),
            description = "Monthly salary payment"
        ),
        Expense(
            id = "13",
            title = "Office Cleaning Service",
            amount = 200.0,
            category = Category.UTILITY,
            date = LocalDate.now().minusDays(12),
            description = "Monthly cleaning charges"
        ),
        Expense(
            id = "14",
            title = "Team Snacks",
            amount = 75.0,
            category = Category.FOOD,
            date = LocalDate.now().minusDays(13),
            description = "Weekly snacks for staff"
        ),
        Expense(
            id = "15",
            title = "Metro Card Recharge",
            amount = 50.0,
            category = Category.TRAVEL,
            date = LocalDate.now().minusDays(14),
            description = "Public transport expenses"
        ),
        Expense(
            id = "16",
            title = "Marketing Consultant Fee",
            amount = 1200.0,
            category = Category.STAFF,
            date = LocalDate.now().minusDays(15),
            description = "Monthly retainer fee"
        ),
        Expense(
            id = "17",
            title = "Printer Ink Purchase",
            amount = 90.0,
            category = Category.UTILITY,
            date = LocalDate.now().minusDays(16),
            description = "Printer cartridges and supplies"
        ),
        Expense(
            id = "18",
            title = "Team Breakfast",
            amount = 55.0,
            category = Category.FOOD,
            date = LocalDate.now().minusDays(17),
            description = "Morning meeting breakfast"
        ),
        Expense(
            id = "19",
            title = "Hotel Stay for Business Trip",
            amount = 220.0,
            category = Category.TRAVEL,
            date = LocalDate.now().minusDays(18),
            description = "2-night hotel stay during trip"
        ),
        Expense(
            id = "20",
            title = "Part-time Accountant Payment",
            amount = 1500.0,
            category = Category.STAFF,
            date = LocalDate.now().minusDays(19),
            description = "Monthly payment for accountant"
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