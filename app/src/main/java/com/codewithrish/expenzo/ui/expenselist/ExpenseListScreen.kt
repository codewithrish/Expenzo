// ExpenseListScreen.kt
package com.codewithrish.expenzo.ui.expenselist

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codewithrish.expenzo.domain.model.Category
import com.codewithrish.expenzo.domain.model.Expense
import com.codewithrish.expenzo.ui.components.EmptyState
import com.codewithrish.expenzo.ui.components.ExpenseCard
import com.codewithrish.expenzo.ui.components.GradientTotalSpentHeader
import com.codewithrish.expenzo.ui.components.NoExpensesEmptyState
import com.codewithrish.expenzo.ui.components.NoExpensesForDateEmptyState
import com.codewithrish.expenzo.ui.components.NoSearchResultsEmptyState
import com.codewithrish.expenzo.ui.components.TotalSpentHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    onNavigateToAddExpense: () -> Unit,
    onNavigateToEditExpense: (String) -> Unit,
    onNavigateToReports: () -> Unit,
    viewModel: ExpenseListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedDateRange by viewModel.selectedDateRange.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSearchBar by remember { mutableStateOf(false) }
    var showFilterBottomSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    // Handle messages and errors
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    // Handle refresh
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            viewModel.onRefresh()
            isRefreshing = false
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ExpenseListTopBar(
                selectedDateRange = selectedDateRange,
                onDateRangeChanged = viewModel::onDateRangeChanged,
                showSearchBar = showSearchBar,
                searchQuery = uiState.searchQuery,
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onToggleSearch = { showSearchBar = !showSearchBar },
                onShowFilter = { showFilterBottomSheet = true },
                onNavigateToReports = onNavigateToReports
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddExpense,
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add expense",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Active Filters Indicator
            AnimatedVisibility(
                visible = uiState.selectedCategory != null || uiState.searchQuery.isNotBlank(),
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                ActiveFiltersRow(
                    selectedCategory = uiState.selectedCategory,
                    searchQuery = uiState.searchQuery,
                    onClearCategory = { viewModel.onCategoryFilterChanged(null) },
                    onClearSearch = { viewModel.onSearchQueryChanged("") }
                )
            }

            // Content
            when {
                uiState.isLoading && uiState.expenses.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.expenses.isEmpty() -> {
                    EmptyStateContent(
                        selectedDateRange = selectedDateRange,
                        hasFilters = uiState.selectedCategory != null || uiState.searchQuery.isNotBlank(),
                        searchQuery = uiState.searchQuery,
                        onAddExpense = onNavigateToAddExpense,
                        onClearFilters = {
                            viewModel.onCategoryFilterChanged(null)
                            viewModel.onSearchQueryChanged("")
                        }
                    )
                }

                else -> {
                    ExpenseListContent(
                        expenses = uiState.expenses,
                        totalCount = uiState.totalCount,
                        totalAmount = uiState.totalAmount,
                        selectedDateRange = selectedDateRange,
                        onExpenseClick = onNavigateToEditExpense,
                        onDeleteExpense = { expense ->
                            expenseToDelete = expense
                            showDeleteDialog = true
                        },
                        onRefresh = { isRefreshing = true },
                        isRefreshing = uiState.isLoading
                    )
                }
            }
        }
    }

    // Filter Bottom Sheet
    if (showFilterBottomSheet) {
        FilterBottomSheet(
            selectedCategory = uiState.selectedCategory,
            onCategorySelected = viewModel::onCategoryFilterChanged,
            onDismiss = { showFilterBottomSheet = false }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && expenseToDelete != null) {
        DeleteExpenseDialog(
            expense = expenseToDelete!!,
            onConfirm = {
                viewModel.onDeleteExpense(expenseToDelete!!.id)
                expenseToDelete = null
                showDeleteDialog = false
            },
            onDismiss = {
                expenseToDelete = null
                showDeleteDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseListTopBar(
    selectedDateRange: DateRange,
    onDateRangeChanged: (DateRange) -> Unit,
    showSearchBar: Boolean,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onToggleSearch: () -> Unit,
    onShowFilter: () -> Unit,
    onNavigateToReports: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AnimatedContent(
            targetState = showSearchBar,
            transitionSpec = {
                slideInHorizontally { width -> width } + fadeIn() togetherWith
                        slideOutHorizontally { width -> -width } + fadeOut()
            },
            label = "topbar_animation"
        ) { isSearchMode ->
            if (isSearchMode) {
                // Search Bar
                // This SearchBar composable is designed to fill the space on its own.
                SearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChanged,
                    onSearch = { },
                    active = false,
                    onActiveChange = { },
                    placeholder = { Text("Search expenses...") },
                    leadingIcon = {
                        IconButton(onClick = onToggleSearch) {
                            Icon(Icons.Default.Clear, contentDescription = "Close search")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) { }
            } else {
                // Regular Top Bar
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Expenses",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        // Search Button
                        IconButton(onClick = onToggleSearch) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        }

                        // Filter Button
                        IconButton(onClick = onShowFilter) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Filter"
                            )
                        }

                        // Reports Button
                        IconButton(onClick = onNavigateToReports) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Reports"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        }

        // Date Range Selector - Move it outside the AnimatedContent
        // and add an AnimatedVisibility to show/hide it properly
        AnimatedVisibility(
            visible = !showSearchBar,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                // Replaced Row with LazyRow
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    // Use contentPadding to add space around the LazyRow content
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Use items to iterate over the enum entries
                    items(DateRange.entries) { dateRange ->
                        FilterChip(
                            onClick = { onDateRangeChanged(dateRange) },
                            label = { Text(dateRange.displayName) },
                            selected = selectedDateRange == dateRange,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveFiltersRow(
    selectedCategory: Category?,
    searchQuery: String,
    onClearCategory: () -> Unit,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (selectedCategory != null) {
            item {
                FilterChip(
                    onClick = onClearCategory,
                    label = { Text(selectedCategory.displayName) },
                    selected = true,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear category filter",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        if (searchQuery.isNotBlank()) {
            item {
                FilterChip(
                    onClick = onClearSearch,
                    label = { Text("\"$searchQuery\"") },
                    selected = true,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear search",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun ExpenseListContent(
    expenses: List<Expense>,
    totalCount: Int,
    totalAmount: Double,
    selectedDateRange: DateRange,
    onExpenseClick: (String) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Total Spent Header
        item {
            GradientTotalSpentHeader(
                totalAmount = totalAmount,
                period = selectedDateRange.displayName,
                subtitle = "Total spent in $totalCount expenses"
            )
        }

        // Expense List
        items(
            items = expenses,
            key = { it.id }
        ) { expense ->
            var showOptionsMenu by remember { mutableStateOf(false) }

            Box {
                ExpenseCard(
                    expense = expense,
                    onClick = { onExpenseClick(expense.id) },
                    onMenuClick = { showOptionsMenu = true },
                    modifier = Modifier
                )
//            // Options menu
                DropdownMenu(
                    expanded = showOptionsMenu,
                    onDismissRequest = { showOptionsMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = {
                            onExpenseClick(expense.id)
                            showOptionsMenu = false
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            onDeleteExpense(expense)
                            showOptionsMenu = false
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    )
                }
            }
        }

        // Bottom spacing for FAB
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun EmptyStateContent(
    selectedDateRange: DateRange,
    hasFilters: Boolean,
    searchQuery: String,
    onAddExpense: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            hasFilters && searchQuery.isNotBlank() -> {
                NoSearchResultsEmptyState(
                    searchQuery = searchQuery,
                    onClearSearch = onClearFilters
                )
            }

            hasFilters -> {
                EmptyState(
                    title = "No Matching Expenses",
                    description = "No expenses found with the current filters. Try adjusting your filters or add a new expense.",
                    actionText = "Clear Filters",
                    onActionClick = onClearFilters
                )
            }

            selectedDateRange != DateRange.ALL -> {
                NoExpensesForDateEmptyState(
                    date = selectedDateRange.displayName.lowercase(),
                    onAddExpenseClick = onAddExpense
                )
            }

            else -> {
                NoExpensesEmptyState(
                    onAddExpenseClick = onAddExpense
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheet(
    selectedCategory: Category?,
    onCategorySelected: (Category?) -> Unit,
    onDismiss: () -> Unit
) {
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = bottomSheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Filter by Category",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // All Categories Option
            FilterChip(
                onClick = {
                    onCategorySelected(null)
                    onDismiss()
                },
                label = { Text("All Categories") },
                selected = selectedCategory == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            // Individual Categories
            Category.entries.forEach { category ->
                FilterChip(
                    onClick = {
                        onCategorySelected(category)
                        onDismiss()
                    },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(category.displayName)
                        }
                    },
                    selected = selectedCategory == category,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DeleteExpenseDialog(
    expense: Expense,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Delete Expense",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text("Are you sure you want to delete this expense?")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"${expense.title}\" - ${formatAmount(expense.amount)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun formatAmount(amount: Double): String {
    return java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US).format(amount)
}