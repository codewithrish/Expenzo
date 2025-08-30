package com.codewithrish.expenzo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.codewithrish.expenzo.ui.expenseentry.ExpenseEntryScreen
import com.codewithrish.expenzo.ui.expenselist.ExpenseListScreen
import com.codewithrish.expenzo.ui.expensereport.ExpenseReportScreen

sealed class Screen(val route: String) {
    object ExpenseList : Screen("expense_list")
    object ExpenseEntry : Screen("expense_entry")
    object ExpenseEdit : Screen("expense_edit/{expenseId}") {
        fun createRoute(expenseId: String) = "expense_edit/$expenseId"
    }

    object ExpenseReport : Screen("expense_report")
}

@Composable
fun ExpenseNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.ExpenseList.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.ExpenseList.route) {
            ExpenseListScreen(
                onNavigateToAddExpense = {
                    navController.navigate(Screen.ExpenseEntry.route)
                },
                onNavigateToEditExpense = { expenseId ->
                    navController.navigate(Screen.ExpenseEdit.createRoute(expenseId))
                },
                onNavigateToReports = {
                    navController.navigate(Screen.ExpenseReport.route)
                }
            )
        }

        composable(Screen.ExpenseEntry.route) {
            ExpenseEntryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onExpenseSaved = {
                     navController.popBackStack()
                }
            )
        }

        composable(Screen.ExpenseEdit.route) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId") ?: ""
            ExpenseEntryScreen(
                expenseId = expenseId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onExpenseSaved = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.ExpenseReport.route) {
            ExpenseReportScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}