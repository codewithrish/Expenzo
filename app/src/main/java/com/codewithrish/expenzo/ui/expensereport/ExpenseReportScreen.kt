package com.codewithrish.expenzo.ui.expensereport

// ExpenseReportScreen.kt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.domain.usecase.GetExpenseReportUseCase
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseReportScreen(
    onNavigateBack: () -> Unit,
    viewModel: ExpenseReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedReportType by viewModel.selectedReportType.collectAsStateWithLifecycle()
//    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val categoryTrends by viewModel.categoryTrends.collectAsStateWithLifecycle()

//    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
//    val coroutineScope = rememberCoroutineScope()

    var showReportTypeDropdown by remember { mutableStateOf(false) }
//    var showDatePicker by remember { mutableStateOf(false) }
    var showCustomRangePicker by remember { mutableStateOf(false) }

    val dailyTotals = remember { getMockLast7DaysTotals() }
    var showExportDialog by remember { mutableStateOf(false) }

    // Handle errors
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ReportTopBar(
                onNavigateBack = onNavigateBack,
                selectedReportType = selectedReportType,
                periodTitle = viewModel.getCurrentPeriodTitle(),
                onReportTypeClick = { showReportTypeDropdown = true },
                onPreviousPeriod = viewModel::navigateToPreviousPeriod,
                onNextPeriod = viewModel::navigateToNextPeriod,
                showNavigation = selectedReportType != ReportType.CUSTOM
            )
        },
        bottomBar = {
            Button(
                onClick = { showExportDialog = true },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text("Export Report")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.report != null -> {
                    ReportContent(
                        report = uiState.report!!,
                        dailyTotals = dailyTotals,
                        selectedReportType = selectedReportType,
                        categoryTrends = categoryTrends,
                        insights = viewModel.getInsights(),
                        onRefresh = viewModel::onRefresh,
                        onCustomRangeClick = { showCustomRangePicker = true },
                        modifier = Modifier.padding(paddingValues)
                    )
                }

                else -> {
                    EmptyReportState(
                        onRefresh = viewModel::onRefresh,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    )
                }
            }

            // Report Type Dropdown
            DropdownMenu(
                expanded = showReportTypeDropdown,
                onDismissRequest = { showReportTypeDropdown = false },
                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
            ) {
                ReportType.entries.forEach { reportType ->
                    DropdownMenuItem(
                        text = { Text(reportType.displayName) },
                        onClick = {
                            viewModel.onReportTypeChanged(reportType)
                            showReportTypeDropdown = false
                            if (reportType == ReportType.CUSTOM) {
                                showCustomRangePicker = true
                            }
                        },
                        leadingIcon = {
                            if (reportType == selectedReportType) {
                                Icon(
                                    imageVector = Icons.Default.PieChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    // Custom Range Date Picker
    if (showCustomRangePicker) {
        CustomRangeDatePicker(
            onDismiss = { showCustomRangePicker = false },
            onDateRangeSelected = { startDate, endDate ->
                viewModel.onCustomDateRangeSelected(startDate, endDate)
                showCustomRangePicker = false
            }
        )
    }

    // Export dialog
    if (showExportDialog) {
        ExportDialog(
            onDismiss = { showExportDialog = false },
            onExportCsv = {
                // Simulate CSV export
                // Show toast/snackbar or log message
                println("CSV Export simulated")
            },
            onExportPdf = {
                // Simulate PDF export
                println("PDF Export simulated")
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportTopBar(
    onNavigateBack: () -> Unit,
    selectedReportType: ReportType,
    periodTitle: String,
    onReportTypeClick: () -> Unit,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    showNavigation: Boolean
) {
    Column {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "Expense Reports",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Go back"
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Report Type and Period Selector
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Report Type Selector
                OutlinedButton(
                    onClick = onReportTypeClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(selectedReportType.displayName)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Change report type"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Period Navigation
                if (showNavigation) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPreviousPeriod) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowLeft,
                                contentDescription = "Previous period",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Text(
                            text = periodTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = onNextPeriod) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowRight,
                                contentDescription = "Next period",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                } else {
                    Text(
                        text = periodTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportContent(
    report: GetExpenseReportUseCase.ExpenseReport,
    dailyTotals: List<Pair<LocalDate, Double>>,
    selectedReportType: ReportType,
    categoryTrends: Map<Category, List<GetExpenseReportUseCase.MonthlyTrend>>,
    insights: List<ReportInsight>,
    onRefresh: () -> Unit,
    onCustomRangeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Inside LazyColumn items:
        item {
            DailyTotalsSection(dailyTotals = dailyTotals)
        }

        item {
            WeeklyBarChartSection(dailyTotals = dailyTotals)
        }

        // Key Insights
        if (insights.isNotEmpty()) {
            item {
                InsightsSection(insights = insights)
            }
        }

        // Summary Cards
        item {
            SummaryCards(report = report)
        }

        // Category Breakdown
        item {
            CategoryBreakdownSection(
                categoryBreakdown = report.categoryBreakdown,
                totalAmount = report.totalAmount
            )
        }

        // Category Trends (if available)
        if (categoryTrends.isNotEmpty()) {
            item {
                CategoryTrendsSection(categoryTrends = categoryTrends)
            }
        }

        // Additional Details
        item {
            AdditionalDetailsSection(report = report)
        }

        // Bottom spacing
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun InsightsSection(
    insights: List<ReportInsight>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Key Insights",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            insights.forEach { insight ->
                InsightItem(insight = insight)
                if (insight != insights.last()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun InsightItem(
    insight: ReportInsight,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = insight.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
            )
            Text(
                text = insight.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6f)
            )
        }

        Text(
            text = insight.value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

@Composable
private fun SummaryCards(
    report: GetExpenseReportUseCase.ExpenseReport,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Total Amount Card
        SummaryCard(
            title = "Total Spent",
            value = "$${String.format(Locale.getDefault(),"%.2f", report.totalAmount)}",
            subtitle = report.period,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )

        // Transaction Count Card
        SummaryCard(
            title = "Transactions",
            value = report.totalExpenses.toString(),
            subtitle = "total expenses",
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = color.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CategoryBreakdownSection(
    categoryBreakdown: Map<Category, GetExpenseReportUseCase.CategorySummary>,
    totalAmount: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Category Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filter out categories with no expenses
            val activeCategories = categoryBreakdown.filter { it.value.totalAmount > 0 }
                .toList()
                .sortedByDescending { it.second.totalAmount }

            if (activeCategories.isEmpty()) {
                Text(
                    text = "No expenses in this period",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                activeCategories.forEach { (category, summary) ->
                    CategoryBreakdownItem(
                        category = category,
                        summary = summary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownItem(
    category: Category,
    summary: GetExpenseReportUseCase.CategorySummary,
    modifier: Modifier = Modifier
) {
    val categoryColor = getCategoryColor(category)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.displayName,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${summary.expenseCount} transactions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${String.format(Locale.getDefault(),"%.2f", summary.totalAmount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = categoryColor
                )
                Text(
                    text = "${String.format(Locale.getDefault(), "%.1f", summary.percentage)}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (summary.percentage / 100).toFloat().coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(categoryColor)
            )
        }
    }
}

@Composable
private fun CategoryTrendsSection(
    categoryTrends: Map<Category, List<GetExpenseReportUseCase.MonthlyTrend>>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "6-Month Trends",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            categoryTrends.forEach { (category, trends) ->
                if (trends.any { it.amount > 0 }) {
                    CategoryTrendItem(
                        category = category,
                        trends = trends,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTrendItem(
    category: Category,
    trends: List<GetExpenseReportUseCase.MonthlyTrend>,
    modifier: Modifier = Modifier
) {
    val categoryColor = getCategoryColor(category)
    val maxAmount = trends.maxOfOrNull { it.amount } ?: 1.0

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.displayName,
                tint = categoryColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Simple bar chart
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            trends.forEach { trend ->
                val height = if (maxAmount > 0) {
                    ((trend.amount / maxAmount) * 40).dp
                } else 0.dp

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(max(height.value, 2f).dp)
                            .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                            .background(categoryColor.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}

@Composable
private fun AdditionalDetailsSection(
    report: GetExpenseReportUseCase.ExpenseReport,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            DetailRow(
                label = "Period",
                value = report.period
            )

            DetailRow(
                label = "Daily Average",
                value = "$${String.format(Locale.getDefault(),"%.2f", report.averagePerDay)}"
            )

            report.highestExpense?.let { expense ->
                DetailRow(
                    label = "Highest Expense",
                    value = "${expense.title} - $${String.format(Locale.getDefault(),"%.2f", expense.amount)}"
                )
            }

            report.mostExpensiveCategory?.let { category ->
                DetailRow(
                    label = "Top Category",
                    value = category.displayName
                )
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EmptyReportState(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PieChart,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No Report Data",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Unable to generate report for the selected period",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onRefresh) {
            Text("Retry")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomRangeDatePicker(
    onDismiss: () -> Unit,
    onDateRangeSelected: (LocalDate, LocalDate) -> Unit
) {
    var startDate by remember { mutableStateOf<LocalDate?>(null) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var isSelectingStartDate by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isSelectingStartDate) "Select Start Date" else "Select End Date",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                if (startDate != null) {
                    Text("Start: ${startDate!!.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}")
                }
                if (endDate != null) {
                    Text("End: ${endDate!!.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Simplified date selection - in a real app, you'd use a proper date picker
                Text(
                    text = if (isSelectingStartDate) "Tap to select start date" else "Tap to select end date",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (startDate != null && endDate != null) {
                        onDateRangeSelected(startDate!!, endDate!!)
                    } else if (isSelectingStartDate && startDate == null) {
                        startDate = LocalDate.now().minusDays(30)
                        isSelectingStartDate = false
                    } else if (!isSelectingStartDate && endDate == null) {
                        endDate = LocalDate.now()
                        if (startDate != null && endDate != null) {
                            onDateRangeSelected(startDate!!, endDate!!)
                        }
                    }
                },
                enabled = if (isSelectingStartDate) true else startDate != null
            ) {
                Text(
                    when {
                        startDate != null && endDate != null -> "Apply"
                        isSelectingStartDate -> "Select Start"
                        else -> "Select End"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun getCategoryColor(category: Category): Color {
    return when (category) {
        Category.FOOD -> Color(0xFF4CAF50)      // Green
        Category.TRAVEL -> Color(0xFF2196F3)    // Blue  
        Category.STAFF -> Color(0xFF9C27B0)     // Purple
        Category.UTILITY -> Color(0xFFFF9800)   // Orange
    }
}