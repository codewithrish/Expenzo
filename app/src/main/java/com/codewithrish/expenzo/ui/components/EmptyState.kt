// EmptyState.kt
package com.codewithrish.expenzo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codewithrish.expenzo.ui.theme.ExpenzoTheme

@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Info,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Title
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Description
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        // Action Button (optional)
        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onActionClick,
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text(text = actionText)
            }
        }
    }
}

@Composable
fun NoExpensesEmptyState(
    modifier: Modifier = Modifier,
    onAddExpenseClick: (() -> Unit)? = null
) {
    EmptyState(
        title = "No Expenses Yet",
        description = "Start tracking your expenses by adding your first expense entry.",
        icon = Icons.Default.Info,
        actionText = "Add Expense",
        onActionClick = onAddExpenseClick,
        modifier = modifier
    )
}

@Composable
fun NoExpensesForDateEmptyState(
    date: String,
    modifier: Modifier = Modifier,
    onAddExpenseClick: (() -> Unit)? = null
) {
    EmptyState(
        title = "No Expenses Found",
        description = "No expenses were recorded for $date. Add an expense to get started.",
        icon = Icons.Default.Info,
        actionText = "Add Expense",
        onActionClick = onAddExpenseClick,
        modifier = modifier
    )
}

@Composable
fun NoSearchResultsEmptyState(
    searchQuery: String,
    modifier: Modifier = Modifier,
    onClearSearch: (() -> Unit)? = null
) {
    EmptyState(
        title = "No Results Found",
        description = "No expenses match your search for \"$searchQuery\". Try adjusting your search terms.",
        icon = Icons.Default.Info,
        actionText = "Clear Search",
        onActionClick = onClearSearch,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    ExpenzoTheme {
        Surface {
            EmptyState(
                title = "No Expenses Yet",
                description = "Start tracking your expenses by adding your first expense entry.",
                actionText = "Add Expense",
                onActionClick = { }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NoExpensesEmptyStatePreview() {
    ExpenzoTheme {
        Surface {
            NoExpensesEmptyState(
                onAddExpenseClick = { }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NoExpensesForDateEmptyStatePreview() {
    ExpenzoTheme {
        Surface {
            NoExpensesForDateEmptyState(
                date = "Today",
                onAddExpenseClick = { }
            )
        }
    }
}