// ExpenseCard.kt
package com.codewithrish.expenzo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.ui.theme.ExpenzoTheme
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseCard(
    expense: Expense,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onMenuClick: (() -> Unit)? = null,
    showMenuButton: Boolean = true
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 8.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon
            CategoryIcon(
                category = expense.category,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Expense Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Title
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Category and Date
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = expense.category.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = getCategoryColor(expense.category),
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = formatDate(expense.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Description (if available)
                expense.description?.let { description ->
                    if (description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Amount and Menu
            Column(
                horizontalAlignment = Alignment.End
            ) {
                // Amount
                Text(
                    text = formatAmount(expense.amount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Menu Button
                if (showMenuButton) {
                    IconButton(
                        onClick = { onMenuClick?.invoke() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryIcon(
    category: Category,
    modifier: Modifier = Modifier
) {
    val backgroundColor = getCategoryColor(category).copy(alpha = 0.1f)
    val iconColor = getCategoryColor(category)

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = category.displayName,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun getCategoryColor(category: Category): Color {
    return when (category) {
        Category.FOOD -> Color(0xFF4CAF50)      // Green
        Category.TRAVEL -> Color(0xFF2196F3)    // Blue  
        Category.STAFF -> Color(0xFF9C27B0)     // Purple
        Category.UTILITY -> Color(0xFFFF9800)   // Orange
    }
}

private fun formatAmount(amount: Double): String {
    val indiaLocale = Locale("en", "IN")
    val formatter = NumberFormat.getCurrencyInstance(indiaLocale)
    return formatter.format(amount)
}

private fun formatDate(date: LocalDate): String {
    val today = LocalDate.now()
    val yesterday = today.minusDays(1)

    return when (date) {
        today -> "Today"
        yesterday -> "Yesterday"
        else -> {
            if (date.year == today.year) {
                date.format(DateTimeFormatter.ofPattern("MMM dd"))
            } else {
                date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
            }
        }
    }
}

// Compact version for smaller spaces
@Composable
fun CompactExpenseCard(
    expense: Expense,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryIcon(
                category = expense.category,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${expense.category.displayName} • ${formatDate(expense.date)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = formatAmount(expense.amount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseCardPreview() {
    ExpenzoTheme {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            ExpenseCard(
                expense = Expense(
                    id = "1",
                    title = "Office Lunch",
                    amount = 25.50,
                    category = Category.FOOD,
                    date = LocalDate.now(),
                    description = "Team lunch at the local restaurant"
                ),
                onClick = { },
                onMenuClick = { }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CompactExpenseCardPreview() {
    ExpenzoTheme {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            CompactExpenseCard(
                expense = Expense(
                    id = "2",
                    title = "Uber to Client Meeting",
                    amount = 18.75,
                    category = Category.TRAVEL,
                    date = LocalDate.now().minusDays(1),
                    description = "Transportation to downtown office"
                ),
                onClick = { }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseCardVariantsPreview() {
    ExpenzoTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpenseCard(
                    expense = Expense(
                        id = "1",
                        title = "Software Developer Salary",
                        amount = 5000.0,
                        category = Category.STAFF,
                        date = LocalDate.now().minusDays(2),
                        description = "Monthly salary payment for John Doe"
                    ),
                    onClick = { }
                )

                ExpenseCard(
                    expense = Expense(
                        id = "2",
                        title = "Office Electricity Bill",
                        amount = 120.0,
                        category = Category.UTILITY,
                        date = LocalDate.now().minusDays(3),
                        description = null
                    ),
                    onClick = { }
                )

                CompactExpenseCard(
                    expense = Expense(
                        id = "3",
                        title = "Flight to Conference",
                        amount = 350.0,
                        category = Category.TRAVEL,
                        date = LocalDate.now().minusDays(5)
                    ),
                    onClick = { }
                )
            }
        }
    }
}