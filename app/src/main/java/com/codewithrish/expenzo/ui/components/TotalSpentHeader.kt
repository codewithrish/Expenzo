// TotalSpentHeader.kt
package com.codewithrish.expenzo.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.ui.theme.ExpenzoTheme
import java.text.NumberFormat
import java.util.*

@Composable
fun TotalSpentHeader(
    totalAmount: Double,
    period: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trend: SpendingTrend? = null,
    categoryBreakdown: Map<Category, Double> = emptyMap(),
    showBreakdown: Boolean = false
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Period Label
            Text(
                text = period,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Total Amount with Animation
            AnimatedAmount(
                amount = totalAmount,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )

            // Subtitle
            subtitle?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }

            // Spending Trend
            trend?.let {
                Spacer(modifier = Modifier.height(12.dp))
                SpendingTrendIndicator(trend = it)
            }

            // Category Breakdown
            if (showBreakdown && categoryBreakdown.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                CategoryBreakdownSection(categoryBreakdown = categoryBreakdown)
            }
        }
    }
}

@Composable
private fun AnimatedAmount(
    amount: Double,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    fontWeight: FontWeight
) {
    val animatedValue by animateFloatAsState(
        targetValue = amount.toFloat(),
        animationSpec = tween(durationMillis = 1000),
        label = "amount_animation"
    )

    Text(
        text = formatAmount(animatedValue.toDouble()),
        style = style,
        color = color,
        fontWeight = fontWeight,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun SpendingTrendIndicator(
    trend: SpendingTrend,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector
    val color: Color
    val text: String

    when (trend.type) {
        TrendType.INCREASE -> {
            icon = Icons.Default.KeyboardArrowUp
            color = Color(0xFFE57373)
            text = "↑ ${formatAmount(trend.amount)} vs last ${trend.comparisonPeriod}"
        }

        TrendType.DECREASE -> {
            icon = Icons.Default.KeyboardArrowDown
            color = Color(0xFF81C784)
            text = "↓ ${formatAmount(trend.amount)} vs last ${trend.comparisonPeriod}"
        }

        TrendType.SAME -> {
            icon = Icons.Default.KeyboardArrowUp
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
            text = "Same as last ${trend.comparisonPeriod}"
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CategoryBreakdownSection(
    categoryBreakdown: Map<Category, Double>,
    modifier: Modifier = Modifier
) {
    val totalAmount = categoryBreakdown.values.sum()

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Category Breakdown",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Category bars
        categoryBreakdown.entries.sortedByDescending { it.value }.forEach { (category, amount) ->
            if (amount > 0) {
                CategoryBreakdownItem(
                    category = category,
                    amount = amount,
                    percentage = if (totalAmount > 0) (amount / totalAmount) * 100 else 0.0,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownItem(
    category: Category,
    amount: Double,
    percentage: Double,
    modifier: Modifier = Modifier
) {
    val categoryColor = getCategoryColor(category)

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = category.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = formatAmount(amount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (percentage / 100).toFloat().coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(categoryColor)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "${percentage.toInt()}%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.End)
        )
    }
}

// Gradient version for premium look
@Composable
fun GradientTotalSpentHeader(
    totalAmount: Double,
    period: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trend: SpendingTrend? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primaryContainer
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = period,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedAmount(
                amount = totalAmount,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            subtitle?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }

            trend?.let {
                Spacer(modifier = Modifier.height(12.dp))
                SpendingTrendIndicator(trend = it)
            }
        }
    }
}

// Data classes
data class SpendingTrend(
    val type: TrendType,
    val amount: Double,
    val comparisonPeriod: String
)

enum class TrendType {
    INCREASE, DECREASE, SAME
}

// Helper functions
private fun getCategoryColor(category: Category): Color {
    return when (category) {
        Category.FOOD -> Color(0xFF4CAF50)
        Category.TRAVEL -> Color(0xFF2196F3)
        Category.STAFF -> Color(0xFF9C27B0)
        Category.UTILITY -> Color(0xFFFF9800)
    }
}

private fun formatAmount(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(amount)
}

// Previews
@Preview(showBackground = true)
@Composable
private fun TotalSpentHeaderPreview() {
    ExpenzoTheme {
        Surface(modifier = Modifier.padding(16.dp)) {
            TotalSpentHeader(
                totalAmount = 2847.50,
                period = "This Month",
                subtitle = "Total expenses for November 2024",
                trend = SpendingTrend(
                    type = TrendType.INCREASE,
                    amount = 245.30,
                    comparisonPeriod = "month"
                ),
                categoryBreakdown = mapOf(
                    Category.FOOD to 850.0,
                    Category.TRAVEL to 650.0,
                    Category.STAFF to 1200.0,
                    Category.UTILITY to 147.50
                ),
                showBreakdown = true
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GradientTotalSpentHeaderPreview() {
    ExpenzoTheme {
        Surface(modifier = Modifier.padding(16.dp)) {
            GradientTotalSpentHeader(
                totalAmount = 1250.75,
                period = "This Week",
                subtitle = "Weekly spending summary",
                trend = SpendingTrend(
                    type = TrendType.DECREASE,
                    amount = 150.25,
                    comparisonPeriod = "week"
                )
            )
        }
    }
}