//package com.pennywiseai.tracker.presentation.home
//
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.LocalActivity
//import androidx.compose.animation.AnimatedVisibility
//import androidx.compose.animation.animateColorAsState
//import androidx.compose.animation.animateContentSize
//import androidx.compose.animation.fadeIn
//import androidx.compose.animation.fadeOut
//import androidx.compose.foundation.ExperimentalFoundationApi
//import androidx.compose.foundation.background
//import androidx.compose.foundation.combinedClickable
//import androidx.compose.foundation.gestures.detectTapGestures
//import androidx.compose.foundation.interaction.MutableInteractionSource
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.LazyRow
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.isSystemInDarkTheme
//import androidx.compose.foundation.pager.HorizontalPager
//import androidx.compose.foundation.pager.rememberPagerState
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.window.Dialog
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.geometry.Rect
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
//import androidx.navigation.NavController
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ShowChart
//import androidx.compose.material.icons.filled.Add
//import androidx.compose.material.icons.filled.CalendarToday
//import androidx.compose.material.icons.filled.Check
//import androidx.compose.material.icons.filled.CreditCard
//import androidx.compose.material.icons.filled.CurrencyExchange
//import androidx.compose.material.icons.filled.Delete
//import androidx.compose.material.icons.filled.Search
//import androidx.compose.material.icons.filled.Sync
//import androidx.compose.material.icons.filled.SwapHoriz
//import androidx.compose.material.icons.automirrored.filled.ShowChart
//import androidx.compose.material.icons.automirrored.filled.Chat
//import androidx.compose.material.icons.automirrored.filled.TrendingDown
//import androidx.compose.material.icons.automirrored.filled.TrendingUp
//import android.view.HapticFeedbackConstants
//import androidx.compose.ui.hapticfeedback.HapticFeedbackType
//import androidx.compose.ui.input.pointer.pointerInput
//import androidx.compose.ui.platform.LocalHapticFeedback
//import androidx.compose.ui.platform.LocalView
//import androidx.work.WorkInfo
//import com.pennywiseai.tracker.ui.components.SmsParsingProgressDialog
//import kotlinx.coroutines.launch
//import com.pennywiseai.tracker.data.database.entity.SubscriptionEntity
//import com.pennywiseai.tracker.data.database.entity.TransactionEntity
//import com.pennywiseai.tracker.data.database.entity.TransactionType
//import com.pennywiseai.tracker.ui.components.BrandIcon
//import com.pennywiseai.tracker.core.Constants
//import com.pennywiseai.tracker.ui.theme.*
//import com.pennywiseai.tracker.ui.components.SummaryCard
//import com.pennywiseai.tracker.ui.components.ListItemCard
//import com.pennywiseai.tracker.ui.components.SectionHeader
//import com.pennywiseai.tracker.ui.components.PennyWiseCard
//import com.pennywiseai.tracker.ui.components.AccountBalancesCard
//import com.pennywiseai.tracker.data.repository.BudgetOverallSummary
//import com.pennywiseai.tracker.ui.theme.budget_safe_light
//import com.pennywiseai.tracker.ui.theme.budget_safe_dark
//import com.pennywiseai.tracker.ui.theme.budget_warning_light
//import com.pennywiseai.tracker.ui.theme.budget_warning_dark
//import com.pennywiseai.tracker.ui.theme.budget_danger_light
//import com.pennywiseai.tracker.ui.theme.budget_danger_dark
//import com.pennywiseai.tracker.ui.components.CreditCardsCard
//import com.pennywiseai.tracker.ui.components.UnifiedAccountsCard
//import com.pennywiseai.tracker.ui.components.spotlightTarget
//import com.pennywiseai.tracker.utils.CurrencyFormatter
//import com.pennywiseai.tracker.utils.formatAmount
//import java.math.BigDecimal
//import java.time.LocalDate
//import java.time.YearMonth
//import java.time.format.DateTimeFormatter
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun HomeScreen(
//    viewModel: HomeViewModel = hiltViewModel(),
//    navController: NavController,
//    onNavigateToSettings: () -> Unit = {},
//    onNavigateToTransactions: () -> Unit = {},
//    onNavigateToTransactionsWithSearch: () -> Unit = {},
//    onNavigateToSubscriptions: () -> Unit = {},
//    onNavigateToBudgets: () -> Unit = {},
//    onNavigateToAddScreen: () -> Unit = {},
//    onTransactionClick: (Long) -> Unit = {},
//    onTransactionTypeClick: (String?) -> Unit = {},
//    onFabPositioned: (Rect) -> Unit = {}
//) {
//    val uiState by viewModel.uiState.collectAsState()
//    val deletedTransaction by viewModel.deletedTransaction.collectAsState()
//    val smsScanWorkInfo by viewModel.smsScanWorkInfo.collectAsState()
//    val activity = LocalActivity.current
//
//    val snackbarHostState = remember { SnackbarHostState() }
//    val scope = rememberCoroutineScope()
//
//    // State for full resync confirmation dialog
//    var showFullResyncDialog by remember { mutableStateOf(false) }
//
//    // Haptic feedback
//    val view = LocalView.current
//
//    // Currency dropdown state
//
//    // Check for app updates and reviews when the screen is first displayed
//    LaunchedEffect(Unit) {
//        // Refresh account balances to ensure proper currency conversion
//        viewModel.refreshAccountBalances()
//
//        activity?.let {
//            val componentActivity = it as ComponentActivity
//
//            // Check for app updates
//            viewModel.checkForAppUpdate(
//                activity = componentActivity,
//                snackbarHostState = snackbarHostState,
//                scope = scope
//            )
//
//            // Check for in-app review eligibility
//            viewModel.checkForInAppReview(componentActivity)
//        }
//    }
//
//    // Refresh hidden accounts whenever this screen becomes visible
//    // This ensures changes from ManageAccountsScreen are reflected immediately
//    DisposableEffect(Unit) {
//        viewModel.refreshHiddenAccounts()
//        onDispose { }
//    }
//
//    // Handle delete undo snackbar
//    LaunchedEffect(deletedTransaction) {
//        deletedTransaction?.let { transaction ->
//            // Clear the state immediately to prevent re-triggering
//            viewModel.clearDeletedTransaction()
//
//            scope.launch {
//                val result = snackbarHostState.showSnackbar(
//                    message = "Transaction deleted",
//                    actionLabel = "Undo",
//                    duration = SnackbarDuration.Short
//                )
//                if (result == SnackbarResult.ActionPerformed) {
//                    // Pass the transaction directly since state is already cleared
//                    viewModel.undoDeleteTransaction(transaction)
//                }
//            }
//        }
//    }
//
//    // Clear snackbar when navigating away
//    DisposableEffect(Unit) {
//        onDispose {
//            snackbarHostState.currentSnackbarData?.dismiss()
//        }
//    }
//
//    Scaffold(
//        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
//    ) { paddingValues ->
//    Box(modifier = Modifier
//        .fillMaxSize()
//        .padding(paddingValues)) {
//        LazyColumn(
//            modifier = Modifier.fillMaxSize(),
//            contentPadding = PaddingValues(
//                start = Dimensions.Padding.content,
//                end = Dimensions.Padding.content,
//                top = Dimensions.Padding.content,
//                bottom = Dimensions.Padding.content + 120.dp // Space for dual FABs (Add + Sync)
//            ),
//            verticalArrangement = Arrangement.spacedBy(Spacing.md)
//        ) {
//            // Transaction Summary Cards with HorizontalPager
//            item {
//                TransactionSummaryCards(
//                    uiState = uiState,
//                    onCurrencySelected = { viewModel.selectCurrency(it) },
//                    onTypeClick = onTransactionTypeClick
//                )
//            }
//
//            // Unified Accounts Section (Credit Cards + Bank Accounts)
//            if (uiState.creditCards.isNotEmpty() || uiState.accountBalances.isNotEmpty()) {
//                item {
//                    UnifiedAccountsCard(
//                        creditCards = uiState.creditCards,
//                        bankAccounts = uiState.accountBalances,
//                        totalBalance = uiState.totalBalance,
//                        totalAvailableCredit = uiState.totalAvailableCredit,
//                        selectedCurrency = uiState.selectedCurrency,
//                        onAccountClick = { bankName, accountLast4 ->
//                            navController.navigate(
//                                com.pennywiseai.tracker.navigation.AccountDetail(
//                                    bankName = bankName,
//                                    accountLast4 = accountLast4
//                                )
//                            )
//                        }
//                    )
//                }
//            }
//
//            // Budget Summary Card
//            uiState.budgetSummary?.let { summary ->
//                item {
//                    BudgetSummaryHomeCard(
//                        summary = summary,
//                        currency = uiState.selectedCurrency,
//                        onClick = onNavigateToBudgets
//                    )
//                }
//            }
//
//            // Upcoming Subscriptions Alert
//            if (uiState.upcomingSubscriptions.isNotEmpty()) {
//                item {
//                    UpcomingSubscriptionsCard(
//                        subscriptions = uiState.upcomingSubscriptions,
//                        totalAmount = uiState.upcomingSubscriptionsTotal,
//                        currency = uiState.selectedCurrency,
//                        onClick = onNavigateToSubscriptions
//                    )
//                }
//            }
//
//            // Recent Transactions Section
//            item {
//                Spacer(modifier = Modifier.height(Spacing.xs))
//                HorizontalDivider(
//                    thickness = 0.5.dp,
//                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
//                )
//                Spacer(modifier = Modifier.height(Spacing.sm))
//                SectionHeader(
//                    title = "Recent Transactions",
//                    action = {
//                        Row(
//                            horizontalArrangement = Arrangement.spacedBy(4.dp),
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            // Search button
//                            IconButton(
//                                onClick = onNavigateToTransactionsWithSearch,
//                                modifier = Modifier.size(36.dp)
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.Search,
//                                    contentDescription = "Search transactions",
//                                    tint = MaterialTheme.colorScheme.primary
//                                )
//                            }
//
//                            // View All button
//                            TextButton(onClick = onNavigateToTransactions) {
//                                Text("View All")
//                            }
//                        }
//                    }
//                )
//            }
//
//            if (uiState.isLoading) {
//                item {
//                    Box(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(Dimensions.Component.minTouchTarget * 2),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        CircularProgressIndicator()
//                    }
//                }
//            } else if (uiState.recentTransactions.isEmpty()) {
//                item {
//                    PennyWiseCard(
//                        modifier = Modifier.fillMaxWidth()
//                    ) {
//                        Column(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .padding(Dimensions.Padding.card),
//                            horizontalAlignment = Alignment.CenterHorizontally,
//                            verticalArrangement = Arrangement.spacedBy(Spacing.md)
//                        ) {
//                            Icon(
//                                imageVector = Icons.Default.Sync,
//                                contentDescription = null,
//                                modifier = Modifier.size(48.dp),
//                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
//                            )
//                            Text(
//                                text = "No transactions yet",
//                                style = MaterialTheme.typography.titleMedium,
//                                fontWeight = FontWeight.Medium,
//                                color = MaterialTheme.colorScheme.onSurface
//                            )
//                            Text(
//                                text = "Tap the sync button below to scan your SMS and automatically detect transactions",
//                                style = MaterialTheme.typography.bodyMedium,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                                textAlign = TextAlign.Center
//                            )
//                            Button(
//                                onClick = { viewModel.scanSmsMessages() },
//                                modifier = Modifier.padding(top = Spacing.xs)
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.Sync,
//                                    contentDescription = null,
//                                    modifier = Modifier.size(18.dp)
//                                )
//                                Spacer(modifier = Modifier.width(Spacing.sm))
//                                Text("Scan SMS")
//                            }
//                        }
//                    }
//                }
//            } else {
//                items(
//                    items = uiState.recentTransactions,
//                    key = { it.id }
//                ) { transaction ->
//                    SimpleTransactionItem(
//                        transaction = transaction,
//                        convertedAmount = uiState.recentTransactionConvertedAmounts[transaction.id],
//                        displayCurrency = if (uiState.isUnifiedMode) uiState.selectedCurrency else null,
//                        onClick = { onTransactionClick(transaction.id) }
//                    )
//                }
//            }
//        }
//
//        // FABs - Direct access (no speed dial)
//        Column(
//            modifier = Modifier
//                .align(Alignment.BottomEnd)
//                .padding(Dimensions.Padding.content),
//            verticalArrangement = Arrangement.spacedBy(12.dp),
//            horizontalAlignment = Alignment.End
//        ) {
//            // Add FAB (top, small)
//            SmallFloatingActionButton(
//                onClick = onNavigateToAddScreen,
//                containerColor = MaterialTheme.colorScheme.secondaryContainer,
//                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
//            ) {
//                Icon(
//                    imageVector = Icons.Default.Add,
//                    contentDescription = "Add Transaction or Subscription"
//                )
//            }
//
//            // Sync FAB (bottom, primary)
//            // Single tap: incremental scan, Long press: full resync
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.spacedBy(4.dp)
//            ) {
//                Surface(
//                    modifier = Modifier
//                        .spotlightTarget(onFabPositioned)
//                        .size(56.dp)
//                        .pointerInput(Unit) {
//                            detectTapGestures(
//                                onTap = { viewModel.scanSmsMessages() },
//                                onLongPress = {
//                                    // Haptic feedback for long press
//                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
//                                    showFullResyncDialog = true
//                                }
//                            )
//                        },
//                    shape = FloatingActionButtonDefaults.shape,
//                    color = MaterialTheme.colorScheme.primaryContainer,
//                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
//                    shadowElevation = 6.dp
//                ) {
//                    Box(
//                        modifier = Modifier.fillMaxSize(),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Icon(
//                            imageVector = Icons.Default.Sync,
//                            contentDescription = "Sync SMS (long press for full resync)"
//                        )
//                    }
//                }
//                // Hint for long-press functionality - only show for new users (no transactions yet)
//                if (uiState.recentTransactions.isEmpty() && !uiState.isLoading) {
//                    Text(
//                        text = "Hold for full resync",
//                        style = MaterialTheme.typography.labelSmall,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
//                    )
//                }
//            }
//        }
//
//        // Full Resync Confirmation Dialog
//        if (showFullResyncDialog) {
//            AlertDialog(
//                onDismissRequest = { showFullResyncDialog = false },
//                icon = {
//                    Icon(
//                        imageVector = Icons.Default.Sync,
//                        contentDescription = null,
//                        tint = MaterialTheme.colorScheme.primary
//                    )
//                },
//                title = {
//                    Text("Full Resync")
//                },
//                text = {
//                    Text(
//                        "This will reprocess all SMS messages from scratch. " +
//                        "Use this to fix issues caused by updated bank parsers.\n\n" +
//                        "This may take a few seconds depending on your message history."
//                    )
//                },
//                confirmButton = {
//                    Button(
//                        onClick = {
//                            showFullResyncDialog = false
//                            viewModel.scanSmsMessages(forceResync = true)
//                        }
//                    ) {
//                        Text("Resync All")
//                    }
//                },
//                dismissButton = {
//                    TextButton(
//                        onClick = { showFullResyncDialog = false }
//                    ) {
//                        Text("Cancel")
//                    }
//                }
//            )
//        }
//
//        // SMS Parsing Progress Dialog
//        SmsParsingProgressDialog(
//            isVisible = uiState.isScanning,
//            workInfo = smsScanWorkInfo,
//            onDismiss = { viewModel.cancelSmsScan() },
//            onCancel = { viewModel.cancelSmsScan() }
//        )
//
//        // Breakdown Dialog
//        if (uiState.showBreakdownDialog) {
//            BreakdownDialog(
//                currentMonthIncome = uiState.currentMonthIncome,
//                currentMonthExpenses = uiState.currentMonthExpenses,
//                currentMonthTotal = uiState.currentMonthTotal,
//                lastMonthIncome = uiState.lastMonthIncome,
//                lastMonthExpenses = uiState.lastMonthExpenses,
//                lastMonthTotal = uiState.lastMonthTotal,
//                currency = uiState.selectedCurrency,
//                onDismiss = { viewModel.hideBreakdownDialog() }
//            )
//        }
//    }
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun SimpleTransactionItem(
//    transaction: TransactionEntity,
//    convertedAmount: BigDecimal? = null,
//    displayCurrency: String? = null,
//    onClick: () -> Unit = {}
//) {
//    val amountColor = when (transaction.transactionType) {
//        TransactionType.INCOME -> if (!isSystemInDarkTheme()) income_light else income_dark
//        TransactionType.EXPENSE -> if (!isSystemInDarkTheme()) expense_light else expense_dark
//        TransactionType.CREDIT -> if (!isSystemInDarkTheme()) credit_light else credit_dark
//        TransactionType.TRANSFER -> if (!isSystemInDarkTheme()) transfer_light else transfer_dark
//        TransactionType.INVESTMENT -> if (!isSystemInDarkTheme()) investment_light else investment_dark
//    }
//
//    val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM d • h:mm a")
//    val dateTimeText = transaction.dateTime.format(dateTimeFormatter)
//
//    ListItemCard(
//        title = transaction.merchantName,
//        subtitle = dateTimeText,
//        amount = if (convertedAmount != null && displayCurrency != null) {
//            CurrencyFormatter.formatCurrency(convertedAmount, displayCurrency)
//        } else {
//            transaction.formatAmount()
//        },
//        amountColor = amountColor,
//        onClick = onClick,
//        leadingContent = {
//            BrandIcon(
//                merchantName = transaction.merchantName,
//                size = 40.dp,
//                showBackground = true
//            )
//        },
//        trailingContent = if (convertedAmount != null && displayCurrency != null) {
//            {
//                Column(horizontalAlignment = Alignment.End) {
//                    Text(
//                        text = CurrencyFormatter.formatCurrency(convertedAmount, displayCurrency),
//                        style = MaterialTheme.typography.bodyLarge,
//                        fontWeight = FontWeight.SemiBold,
//                        color = amountColor
//                    )
//                    Text(
//                        text = "(${transaction.formatAmount()})",
//                        style = MaterialTheme.typography.bodySmall,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                }
//            }
//        } else null
//    )
//}
//
//@Composable
//private fun MonthSummaryCard(
//    monthTotal: BigDecimal,
//    monthlyChange: BigDecimal,
//    monthlyChangePercent: Int,
//    currency: String,
//    currentExpenses: BigDecimal = BigDecimal.ZERO,
//    lastExpenses: BigDecimal = BigDecimal.ZERO,
//    onShowBreakdown: () -> Unit = {}
//) {
//    val isPositive = monthTotal >= BigDecimal.ZERO
//    val displayAmount = if (isPositive) {
//        "+${CurrencyFormatter.formatCurrency(monthTotal, currency)}"
//    } else {
//        CurrencyFormatter.formatCurrency(monthTotal, currency)
//    }
//    val amountColor = if (isPositive) {
//        if (!isSystemInDarkTheme()) income_light else income_dark
//    } else {
//        if (!isSystemInDarkTheme()) expense_light else expense_dark
//    }
//
//    val expenseChange = currentExpenses - lastExpenses
//    val now = LocalDate.now()
//    val lastMonth = now.minusMonths(1)
//    val periodLabel = "vs ${lastMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} 1-${now.dayOfMonth}"
//
//    val subtitle = when {
//        // No transactions yet
//        currentExpenses == BigDecimal.ZERO && lastExpenses == BigDecimal.ZERO -> {
//            "No transactions yet"
//        }
//        // Spent more than last period
//        expenseChange > BigDecimal.ZERO -> {
//            "😟 Spent ${CurrencyFormatter.formatCurrency(expenseChange.abs(), currency)} more $periodLabel"
//        }
//        // Spent less than last period
//        expenseChange < BigDecimal.ZERO -> {
//            "😊 Spent ${CurrencyFormatter.formatCurrency(expenseChange.abs(), currency)} less $periodLabel"
//        }
//        // Saved more (higher positive balance)
//        monthlyChange > BigDecimal.ZERO && monthTotal > BigDecimal.ZERO -> {
//            "🎉 Saved ${CurrencyFormatter.formatCurrency(monthlyChange.abs(), currency)} more $periodLabel"
//        }
//        // No change
//        else -> {
//            "Same as last period"
//        }
//    }
//
//    val currentMonth = now.month.name.lowercase().replaceFirstChar { it.uppercase() }
//
//    val currencySymbol = CurrencyFormatter.getCurrencySymbol(currency)
//
//    val titleText = "Cash Flow ($currencySymbol) • $currentMonth 1-${now.dayOfMonth}"
//
//    SummaryCard(
//        title = titleText,
//        amount = displayAmount,
//        subtitle = subtitle,
//        amountColor = amountColor,
//        onClick = onShowBreakdown
//    )
//}
//
//@Composable
//private fun TransactionItem(
//    transaction: TransactionEntity,
//    onClick: () -> Unit = {}
//) {
//    val amountColor = when (transaction.transactionType) {
//        TransactionType.INCOME -> if (!isSystemInDarkTheme()) income_light else income_dark
//        TransactionType.EXPENSE -> if (!isSystemInDarkTheme()) expense_light else expense_dark
//        TransactionType.CREDIT -> if (!isSystemInDarkTheme()) credit_light else credit_dark
//        TransactionType.TRANSFER -> if (!isSystemInDarkTheme()) transfer_light else transfer_dark
//        TransactionType.INVESTMENT -> if (!isSystemInDarkTheme()) investment_light else investment_dark
//    }
//
//    // Get subtle background color based on transaction type
//    val cardBackgroundColor = when (transaction.transactionType) {
//        TransactionType.CREDIT -> (if (!isSystemInDarkTheme()) credit_light else credit_dark).copy(alpha = 0.05f)
//        TransactionType.TRANSFER -> (if (!isSystemInDarkTheme()) transfer_light else transfer_dark).copy(alpha = 0.05f)
//        TransactionType.INVESTMENT -> (if (!isSystemInDarkTheme()) investment_light else investment_dark).copy(alpha = 0.05f)
//        TransactionType.INCOME -> (if (!isSystemInDarkTheme()) income_light else income_dark).copy(alpha = 0.03f)
//        else -> Color.Transparent // Default for regular expenses
//    }
//
//    ListItemCard(
//        title = transaction.merchantName,
//        subtitle = transaction.dateTime.format(DateTimeFormatter.ofPattern("MMM d, h:mm a")),
//        amount = transaction.formatAmount(),
//        amountColor = amountColor,
//        onClick = onClick,
//        leadingContent = {
//            BrandIcon(
//                merchantName = transaction.merchantName,
//                size = 40.dp,
//                showBackground = true
//            )
//        },
//        trailingContent = {
//            Row(
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
//            ) {
//                // Show icon for transaction types
//                when (transaction.transactionType) {
//                    TransactionType.CREDIT -> Icon(
//                        Icons.Default.CreditCard,
//                        contentDescription = "Credit Card",
//                        modifier = Modifier.size(Dimensions.Icon.small),
//                        tint = if (!isSystemInDarkTheme()) credit_light else credit_dark
//                    )
//                    TransactionType.TRANSFER -> Icon(
//                        Icons.Default.SwapHoriz,
//                        contentDescription = "Transfer",
//                        modifier = Modifier.size(Dimensions.Icon.small),
//                        tint = if (!isSystemInDarkTheme()) transfer_light else transfer_dark
//                    )
//                    TransactionType.INVESTMENT -> Icon(
//                        Icons.AutoMirrored.Filled.ShowChart,
//                        contentDescription = "Investment",
//                        modifier = Modifier.size(Dimensions.Icon.small),
//                        tint = if (!isSystemInDarkTheme()) investment_light else investment_dark
//                    )
//                    TransactionType.INCOME -> Icon(
//                        Icons.AutoMirrored.Filled.TrendingUp,
//                        contentDescription = "Income",
//                        modifier = Modifier.size(Dimensions.Icon.small),
//                        tint = if (!isSystemInDarkTheme()) income_light else income_dark
//                    )
//                    TransactionType.EXPENSE -> Icon(
//                        Icons.AutoMirrored.Filled.TrendingDown,
//                        contentDescription = "Expense",
//                        modifier = Modifier.size(Dimensions.Icon.small),
//                        tint = if (!isSystemInDarkTheme()) expense_light else expense_dark
//                    )
//                }
//
//                // Always show amount
//                Text(
//                    text = transaction.formatAmount(),
//                    style = MaterialTheme.typography.bodyLarge,
//                    fontWeight = FontWeight.SemiBold,
//                    color = amountColor
//                )
//            }
//        }
//    )
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun BreakdownDialog(
//    currentMonthIncome: BigDecimal,
//    currentMonthExpenses: BigDecimal,
//    currentMonthTotal: BigDecimal,
//    lastMonthIncome: BigDecimal,
//    lastMonthExpenses: BigDecimal,
//    lastMonthTotal: BigDecimal,
//    currency: String = "INR",
//    onDismiss: () -> Unit
//) {
//    val now = LocalDate.now()
//    val currentPeriod = "${now.month.name.lowercase().replaceFirstChar { it.uppercase() }} 1-${now.dayOfMonth}"
//    val lastMonth = now.minusMonths(1)
//    val lastPeriod = "${lastMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} 1-${now.dayOfMonth}"
//
//    Dialog(onDismissRequest = onDismiss) {
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = Spacing.md), // Reduced horizontal padding for wider modal
//            colors = CardDefaults.cardColors(
//                containerColor = MaterialTheme.colorScheme.surface
//            )
//        ) {
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(Dimensions.Padding.card),
//                verticalArrangement = Arrangement.spacedBy(Spacing.md)
//            ) {
//                // Title
//                Text(
//                    text = "Calculation Breakdown",
//                    style = MaterialTheme.typography.headlineSmall,
//                    fontWeight = FontWeight.Bold
//                )
//
//                // Current Period Section
//                Text(
//                    text = currentPeriod,
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.SemiBold,
//                    color = MaterialTheme.colorScheme.primary
//                )
//
//                BreakdownRow(
//                    label = "Income",
//                    amount = currentMonthIncome,
//                    isIncome = true,
//                    currency = currency
//                )
//
//                BreakdownRow(
//                    label = "Expenses",
//                    amount = currentMonthExpenses,
//                    isIncome = false,
//                    currency = currency
//                )
//
//                HorizontalDivider()
//
//                BreakdownRow(
//                    label = "Cash Flow",
//                    amount = currentMonthTotal,
//                    isIncome = currentMonthTotal >= BigDecimal.ZERO,
//                    isBold = true,
//                    currency = currency
//                )
//
//                Spacer(modifier = Modifier.height(Spacing.sm))
//
//                // Last Period Section
//                Text(
//                    text = lastPeriod,
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.SemiBold,
//                    color = MaterialTheme.colorScheme.primary
//                )
//
//                BreakdownRow(
//                    label = "Income",
//                    amount = lastMonthIncome,
//                    isIncome = true,
//                    currency = currency
//                )
//
//                BreakdownRow(
//                    label = "Expenses",
//                    amount = lastMonthExpenses,
//                    isIncome = false,
//                    currency = currency
//                )
//
//                HorizontalDivider()
//
//                BreakdownRow(
//                    label = "Cash Flow",
//                    amount = lastMonthTotal,
//                    isIncome = lastMonthTotal >= BigDecimal.ZERO,
//                    isBold = true,
//                    currency = currency
//                )
//
//                // Formula explanation
//                Spacer(modifier = Modifier.height(Spacing.sm))
//                Card(
//                    colors = CardDefaults.cardColors(
//                        containerColor = MaterialTheme.colorScheme.secondaryContainer
//                    ),
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//                    Text(
//                        text = "Formula: Income - Expenses = Cash Flow\n" +
//                               "Green (+) = Savings | Red (-) = Overspending",
//                        style = MaterialTheme.typography.bodySmall,
//                        color = MaterialTheme.colorScheme.onSecondaryContainer,
//                        modifier = Modifier.padding(Spacing.sm),
//                        textAlign = TextAlign.Center
//                    )
//                }
//
//                // Close button
//                TextButton(
//                    onClick = onDismiss,
//                    modifier = Modifier.align(Alignment.End)
//                ) {
//                    Text("Close")
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun BreakdownRow(
//    label: String,
//    amount: BigDecimal,
//    isIncome: Boolean,
//    isBold: Boolean = false,
//    currency: String = "INR"
//) {
//    Row(
//        modifier = Modifier.fillMaxWidth(),
//        horizontalArrangement = Arrangement.SpaceBetween
//    ) {
//        Text(
//            text = label,
//            style = MaterialTheme.typography.bodyLarge,
//            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
//        )
//        Text(
//            text = "${if (isIncome) "+" else "-"}${CurrencyFormatter.formatCurrency(amount.abs(), currency)}",
//            style = MaterialTheme.typography.bodyLarge,
//            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
//            color = if (isIncome) {
//                if (!isSystemInDarkTheme()) income_light else income_dark
//            } else {
//                if (!isSystemInDarkTheme()) expense_light else expense_dark
//            }
//        )
//    }
//}
//
//@Composable
//private fun UpcomingSubscriptionsCard(
//    subscriptions: List<SubscriptionEntity>,
//    totalAmount: BigDecimal,
//    currency: String = "INR",
//    onClick: () -> Unit = {}
//) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        onClick = onClick,
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.secondaryContainer
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(Dimensions.Padding.content),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Row(
//                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
//                verticalAlignment = Alignment.CenterVertically,
//                modifier = Modifier.weight(1f)
//            ) {
//                Icon(
//                    imageVector = Icons.Default.CalendarToday,
//                    contentDescription = null,
//                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
//                    modifier = Modifier.size(Dimensions.Icon.medium)
//                )
//                Column {
//                    Text(
//                        text = "${subscriptions.size} active subscriptions",
//                        style = MaterialTheme.typography.bodyLarge,
//                        fontWeight = FontWeight.Medium,
//                        color = MaterialTheme.colorScheme.onSecondaryContainer
//                    )
//                    Text(
//                        text = "Monthly total: ${CurrencyFormatter.formatCurrency(totalAmount, currency)}",
//                        style = MaterialTheme.typography.bodyMedium,
//                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = Dimensions.Alpha.subtitle)
//                    )
//                }
//            }
//            Text(
//                text = "View",
//                style = MaterialTheme.typography.labelLarge,
//                color = MaterialTheme.colorScheme.primary,
//                fontWeight = FontWeight.Medium
//            )
//        }
//    }
//}
//
//@OptIn(ExperimentalFoundationApi::class)
//@Composable
//private fun TransactionSummaryCards(
//    uiState: HomeUiState,
//    onCurrencySelected: (String) -> Unit = {},
//    onTypeClick: (String?) -> Unit = {}
//) {
//    val pagerState = rememberPagerState(pageCount = { 4 })
//
//    Column(
//        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
//    ) {
//        // Enhanced Currency Selector (if multiple currencies available)
//        if (uiState.availableCurrencies.size > 1 && !uiState.isUnifiedMode) {
//            EnhancedCurrencySelector(
//                selectedCurrency = uiState.selectedCurrency,
//                availableCurrencies = uiState.availableCurrencies,
//                onCurrencySelected = onCurrencySelected,
//                modifier = Modifier.fillMaxWidth()
//            )
//        }
//
//        HorizontalPager(
//            state = pagerState,
//            modifier = Modifier.fillMaxWidth(),
//            pageSpacing = Spacing.md
//        ) { page ->
//            when (page) {
//                0 -> {
//                    // Net Balance Card (existing implementation)
//                    MonthSummaryCard(
//                        monthTotal = uiState.currentMonthTotal,
//                        monthlyChange = uiState.monthlyChange,
//                        monthlyChangePercent = uiState.monthlyChangePercent,
//                        currency = uiState.selectedCurrency,
//                        currentExpenses = uiState.currentMonthExpenses,
//                        lastExpenses = uiState.lastMonthExpenses,
//                        onShowBreakdown = { onTypeClick(null) }
//                    )
//                }
//                1 -> {
//                    // Credit Card Summary
//                    TransactionTypeCard(
//                        title = "Credit Card",
//                        icon = Icons.Default.CreditCard,
//                        amount = uiState.currentMonthCreditCard,
//                        color = if (!isSystemInDarkTheme()) credit_light else credit_dark,
//                        emoji = "💳",
//                        currency = uiState.selectedCurrency,
//                        onClick = { onTypeClick("CREDIT") }
//                    )
//                }
//                2 -> {
//                    // Transfer Summary
//                    TransactionTypeCard(
//                        title = "Transfers",
//                        icon = Icons.Default.SwapHoriz,
//                        amount = uiState.currentMonthTransfer,
//                        color = if (!isSystemInDarkTheme()) transfer_light else transfer_dark,
//                        emoji = "↔️",
//                        currency = uiState.selectedCurrency,
//                        onClick = { onTypeClick("TRANSFER") }
//                    )
//                }
//                3 -> {
//                    // Investment Summary
//                    TransactionTypeCard(
//                        title = "Investments",
//                        icon = Icons.AutoMirrored.Filled.ShowChart,
//                        amount = uiState.currentMonthInvestment,
//                        color = if (!isSystemInDarkTheme()) investment_light else investment_dark,
//                        emoji = "📈",
//                        currency = uiState.selectedCurrency,
//                        onClick = { onTypeClick("INVESTMENT") }
//                    )
//                }
//            }
//        }
//
//        // Page Indicators
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(top = Spacing.sm),
//            horizontalArrangement = Arrangement.Center,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            repeat(4) { index ->
//                val isSelected = pagerState.currentPage == index
//                val color = if (isSelected) {
//                    MaterialTheme.colorScheme.primary
//                } else {
//                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
//                }
//                Box(
//                    modifier = Modifier
//                        .padding(horizontal = 4.dp)
//                        .size(if (isSelected) 10.dp else 8.dp)
//                        .background(
//                            color = color,
//                            shape = androidx.compose.foundation.shape.CircleShape
//                        )
//                )
//            }
//        }
//    }
//}
//
//@Composable
//private fun TransactionTypeCard(
//    title: String,
//    icon: androidx.compose.ui.graphics.vector.ImageVector,
//    amount: BigDecimal,
//    color: Color,
//    emoji: String,
//    currency: String,
//    onClick: () -> Unit = {}
//) {
//    val currentMonth = LocalDate.now().month.name.lowercase().replaceFirstChar { it.uppercase() }
//    val now = LocalDate.now()
//
//    val subtitle = when {
//        amount > BigDecimal.ZERO -> {
//            when (title) {
//                "Credit Card" -> "Spent on credit this month"
//                "Transfers" -> "Moved between accounts"
//                "Investments" -> "Invested this month"
//                else -> "Total this month"
//            }
//        }
//        else -> {
//            when (title) {
//                "Credit Card" -> "No credit card spending"
//                "Transfers" -> "No transfers this month"
//                "Investments" -> "No investments this month"
//                else -> "No transactions"
//            }
//        }
//    }
//
//    SummaryCard(
//        title = "$emoji $title • $currentMonth",
//        subtitle = subtitle,
//        amount = CurrencyFormatter.formatCurrency(amount, currency),
//        amountColor = color,
//        onClick = onClick
//    )
//}
//
//@Composable
//private fun EnhancedCurrencySelector(
//    selectedCurrency: String,
//    availableCurrencies: List<String>,
//    onCurrencySelected: (String) -> Unit,
//    modifier: Modifier = Modifier
//) {
//    // Compact segmented button style
//    Surface(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(12.dp),
//        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
//        border = BorderStroke(
//            width = 0.5.dp,
//            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
//            horizontalArrangement = Arrangement.SpaceEvenly,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            availableCurrencies.forEach { currency ->
//                val isSelected = selectedCurrency == currency
//                val symbol = CurrencyFormatter.getCurrencySymbol(currency)
//
//                Surface(
//                    onClick = { onCurrencySelected(currency) },
//                    modifier = Modifier
//                        .weight(1f)
//                        .animateContentSize(),
//                    shape = RoundedCornerShape(8.dp),
//                    color = if (isSelected) {
//                        MaterialTheme.colorScheme.primary
//                    } else {
//                        Color.Transparent
//                    }
//                ) {
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(vertical = Spacing.sm, horizontal = Spacing.xs),
//                        horizontalArrangement = Arrangement.Center,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = symbol,
//                            style = MaterialTheme.typography.labelSmall,
//                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
//                            color = if (isSelected) {
//                                MaterialTheme.colorScheme.onPrimary
//                            } else {
//                                MaterialTheme.colorScheme.onSurfaceVariant
//                            }
//                        )
//                        if (symbol != currency) {
//                            Spacer(modifier = Modifier.width(2.dp))
//                            Text(
//                                text = currency,
//                                style = MaterialTheme.typography.labelSmall,
//                                color = if (isSelected) {
//                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
//                                } else {
//                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
//                                }
//                            )
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun BudgetSummaryHomeCard(
//    summary: BudgetOverallSummary,
//    currency: String,
//    onClick: () -> Unit
//) {
//    val isDark = isSystemInDarkTheme()
//    val limitRemaining = summary.totalLimitBudget - summary.totalLimitSpent
//    val pctUsed = if (summary.totalLimitBudget > BigDecimal.ZERO) {
//        (summary.totalLimitSpent.toFloat() / summary.totalLimitBudget.toFloat() * 100f)
//    } else 0f
//
//    val progressColor = when {
//        pctUsed < 50f -> if (isDark) budget_safe_dark else budget_safe_light
//        pctUsed < 80f -> if (isDark) budget_warning_dark else budget_warning_light
//        else -> if (isDark) budget_danger_dark else budget_danger_light
//    }
//
//    Card(
//        onClick = onClick,
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.secondaryContainer
//        )
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(Dimensions.Padding.content),
//            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
//        ) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    text = "Budget",
//                    style = MaterialTheme.typography.titleSmall,
//                    fontWeight = FontWeight.SemiBold
//                )
//                if (summary.daysRemaining > 0 && summary.dailyAllowance > BigDecimal.ZERO) {
//                    Text(
//                        text = "${CurrencyFormatter.formatCurrency(summary.dailyAllowance, currency)}/day",
//                        style = MaterialTheme.typography.bodySmall,
//                        color = MaterialTheme.colorScheme.onSecondaryContainer
//                    )
//                }
//            }
//
//            if (summary.totalLimitBudget > BigDecimal.ZERO) {
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.SpaceBetween,
//                    verticalAlignment = Alignment.Bottom
//                ) {
//                    Text(
//                        text = CurrencyFormatter.formatCurrency(summary.totalLimitSpent, currency),
//                        style = MaterialTheme.typography.titleMedium,
//                        fontWeight = FontWeight.Bold,
//                        color = progressColor
//                    )
//                    Text(
//                        text = "/ ${CurrencyFormatter.formatCurrency(summary.totalLimitBudget, currency)}",
//                        style = MaterialTheme.typography.bodySmall,
//                        color = MaterialTheme.colorScheme.onSecondaryContainer
//                    )
//                }
//
//                LinearProgressIndicator(
//                    progress = { (pctUsed / 100f).coerceIn(0f, 1f) },
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(6.dp),
//                    color = progressColor,
//                    trackColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f)
//                )
//
//                Text(
//                    text = if (limitRemaining >= BigDecimal.ZERO) {
//                        "${CurrencyFormatter.formatCurrency(limitRemaining, currency)} remaining"
//                    } else {
//                        "${CurrencyFormatter.formatCurrency(limitRemaining.abs(), currency)} over budget"
//                    },
//                    style = MaterialTheme.typography.bodySmall,
//                    color = MaterialTheme.colorScheme.onSecondaryContainer
//                )
//            }
//
//            if (summary.totalIncome > BigDecimal.ZERO) {
//                val savingsColor = if (summary.netSavings >= BigDecimal.ZERO) {
//                    if (isDark) budget_safe_dark else budget_safe_light
//                } else {
//                    if (isDark) budget_danger_dark else budget_danger_light
//                }
//
//                Text(
//                    text = "${if (summary.netSavings >= BigDecimal.ZERO) "Saved" else "Overspent"} ${CurrencyFormatter.formatCurrency(summary.netSavings.abs(), currency)} (${String.format("%.0f", kotlin.math.abs(summary.savingsRate))}%)",
//                    style = MaterialTheme.typography.bodySmall,
//                    fontWeight = FontWeight.Medium,
//                    color = savingsColor
//                )
//            }
//        }
//    }
//}


package com.pennywiseai.tracker.presentation.home

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import android.view.HapticFeedbackConstants
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.work.WorkInfo
import com.pennywiseai.tracker.ui.components.SmsParsingProgressDialog
import kotlinx.coroutines.launch
import com.pennywiseai.tracker.data.database.entity.SubscriptionEntity
import com.pennywiseai.tracker.data.database.entity.TransactionEntity
import com.pennywiseai.tracker.data.database.entity.TransactionType
import com.pennywiseai.tracker.ui.components.BrandIcon
import com.pennywiseai.tracker.core.Constants
import com.pennywiseai.tracker.ui.theme.*
import com.pennywiseai.tracker.ui.components.SummaryCard
import com.pennywiseai.tracker.ui.components.ListItemCard
import com.pennywiseai.tracker.ui.components.SectionHeader
import com.pennywiseai.tracker.ui.components.PennyWiseCard
import com.pennywiseai.tracker.ui.components.AccountBalancesCard
import com.pennywiseai.tracker.data.repository.BudgetOverallSummary
import com.pennywiseai.tracker.ui.theme.budget_safe_light
import com.pennywiseai.tracker.ui.theme.budget_safe_dark
import com.pennywiseai.tracker.ui.theme.budget_warning_light
import com.pennywiseai.tracker.ui.theme.budget_warning_dark
import com.pennywiseai.tracker.ui.theme.budget_danger_light
import com.pennywiseai.tracker.ui.theme.budget_danger_dark
import com.pennywiseai.tracker.ui.components.CreditCardsCard
import com.pennywiseai.tracker.ui.components.UnifiedAccountsCard
import com.pennywiseai.tracker.ui.components.spotlightTarget
import com.pennywiseai.tracker.utils.CurrencyFormatter
import com.pennywiseai.tracker.utils.formatAmount
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateToSettings: () -> Unit = {},
    onNavigateToTransactions: () -> Unit = {},
    onNavigateToTransactionsWithSearch: () -> Unit = {},
    onNavigateToSubscriptions: () -> Unit = {},
    onNavigateToBudgets: () -> Unit = {},
    onNavigateToAddScreen: () -> Unit = {},
    onTransactionClick: (Long) -> Unit = {},
    onTransactionTypeClick: (String?) -> Unit = {},
    onFabPositioned: (Rect) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val deletedTransaction by viewModel.deletedTransaction.collectAsState()
    val smsScanWorkInfo by viewModel.smsScanWorkInfo.collectAsState()
    val activity = LocalActivity.current
    val isDark = isSystemInDarkTheme()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showFullResyncDialog by remember { mutableStateOf(false) }
    val view = LocalView.current

    LaunchedEffect(Unit) {
        viewModel.refreshAccountBalances()
        activity?.let {
            val componentActivity = it as ComponentActivity
            viewModel.checkForAppUpdate(
                activity = componentActivity,
                snackbarHostState = snackbarHostState,
                scope = scope
            )
            viewModel.checkForInAppReview(componentActivity)
        }
    }

    DisposableEffect(Unit) {
        viewModel.refreshHiddenAccounts()
        onDispose { }
    }

    LaunchedEffect(deletedTransaction) {
        deletedTransaction?.let { transaction ->
            viewModel.clearDeletedTransaction()
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Transaction deleted",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoDeleteTransaction(transaction)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { snackbarHostState.currentSnackbarData?.dismiss() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // ── HERO SUMMARY CARD ────────────────────────────────────────
                item {
                    HeroSummarySection(
                        uiState = uiState,
                        onCurrencySelected = { viewModel.selectCurrency(it) },
                        onTypeClick = onTransactionTypeClick
                    )
                }

                // ── QUICK STATS ROW ──────────────────────────────────────────
                item {
                    QuickStatsRow(
                        income = uiState.currentMonthIncome,
                        expenses = uiState.currentMonthExpenses,
                        currency = uiState.selectedCurrency,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // ── SPENDING TREND CHART ─────────────────────────────────────
                item {
                    SpendingTrendCard(
                        transactions = uiState.recentTransactions,
                        currency = uiState.selectedCurrency,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // ── ACCOUNTS ─────────────────────────────────────────────────
                if (uiState.creditCards.isNotEmpty() || uiState.accountBalances.isNotEmpty()) {
                    item {
                        UnifiedAccountsCard(
                            creditCards = uiState.creditCards,
                            bankAccounts = uiState.accountBalances,
                            totalBalance = uiState.totalBalance,
                            totalAvailableCredit = uiState.totalAvailableCredit,
                            selectedCurrency = uiState.selectedCurrency,
                            onAccountClick = { bankName, accountLast4 ->
                                navController.navigate(
                                    com.pennywiseai.tracker.navigation.AccountDetail(
                                        bankName = bankName,
                                        accountLast4 = accountLast4
                                    )
                                )
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // ── BUDGET CARD ──────────────────────────────────────────────
                uiState.budgetSummary?.let { summary ->
                    item {
                        BudgetSummaryHomeCard(
                            summary = summary,
                            currency = uiState.selectedCurrency,
                            onClick = onNavigateToBudgets,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // ── UPCOMING SUBSCRIPTIONS ───────────────────────────────────
                if (uiState.upcomingSubscriptions.isNotEmpty()) {
                    item {
                        UpcomingSubscriptionsCard(
                            subscriptions = uiState.upcomingSubscriptions,
                            totalAmount = uiState.upcomingSubscriptionsTotal,
                            currency = uiState.selectedCurrency,
                            onClick = onNavigateToSubscriptions,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // ── RECENT TRANSACTIONS HEADER ───────────────────────────────
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Transactions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onNavigateToTransactionsWithSearch,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            TextButton(onClick = onNavigateToTransactions) {
                                Text(
                                    "View All",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // ── TRANSACTION LIST ─────────────────────────────────────────
                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (uiState.recentTransactions.isEmpty()) {
                    item {
                        EmptyTransactionsCard(
                            onScanClick = { viewModel.scanSmsMessages() },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    items(
                        items = uiState.recentTransactions,
                        key = { it.id }
                    ) { transaction ->
                        SimpleTransactionItem(
                            transaction = transaction,
                            convertedAmount = uiState.recentTransactionConvertedAmounts[transaction.id],
                            displayCurrency = if (uiState.isUnifiedMode) uiState.selectedCurrency else null,
                            onClick = { onTransactionClick(transaction.id) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // ── FABs ─────────────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.End
            ) {
                SmallFloatingActionButton(
                    onClick = onNavigateToAddScreen,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }

                Surface(
                    modifier = Modifier
                        .spotlightTarget(onFabPositioned)
                        .size(56.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { viewModel.scanSmsMessages() },
                                onLongPress = {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    showFullResyncDialog = true
                                }
                            )
                        },
                    shape = FloatingActionButtonDefaults.shape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 6.dp
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = "Sync")
                    }
                }
            }

            // ── DIALOGS ───────────────────────────────────────────────────────
            if (showFullResyncDialog) {
                AlertDialog(
                    onDismissRequest = { showFullResyncDialog = false },
                    icon = { Icon(Icons.Default.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    title = { Text("Full Resync") },
                    text = { Text("This will reprocess all SMS messages from scratch. This may take a few seconds.") },
                    confirmButton = {
                        Button(onClick = {
                            showFullResyncDialog = false
                            viewModel.scanSmsMessages(forceResync = true)
                        }) { Text("Resync All") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showFullResyncDialog = false }) { Text("Cancel") }
                    }
                )
            }

            SmsParsingProgressDialog(
                isVisible = uiState.isScanning,
                workInfo = smsScanWorkInfo,
                onDismiss = { viewModel.cancelSmsScan() },
                onCancel = { viewModel.cancelSmsScan() }
            )

            if (uiState.showBreakdownDialog) {
                BreakdownDialog(
                    currentMonthIncome = uiState.currentMonthIncome,
                    currentMonthExpenses = uiState.currentMonthExpenses,
                    currentMonthTotal = uiState.currentMonthTotal,
                    lastMonthIncome = uiState.lastMonthIncome,
                    lastMonthExpenses = uiState.lastMonthExpenses,
                    lastMonthTotal = uiState.lastMonthTotal,
                    currency = uiState.selectedCurrency,
                    onDismiss = { viewModel.hideBreakdownDialog() }
                )
            }
        }
    }
}

// ─── HERO SUMMARY SECTION ────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeroSummarySection(
    uiState: HomeUiState,
    onCurrencySelected: (String) -> Unit,
    onTypeClick: (String?) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val pagerState = rememberPagerState(pageCount = { 4 })

    val gradientColors = if (isDark) {
        listOf(
            Color(0xFF1A237E),
            Color(0xFF283593),
            Color(0xFF1565C0)
        )
    } else {
        listOf(
            Color(0xFF1565C0),
            Color(0xFF1976D2),
            Color(0xFF42A5F5)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(gradientColors)
            )
            .padding(bottom = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Currency selector inside header
            if (uiState.availableCurrencies.size > 1 && !uiState.isUnifiedMode) {
                CompactCurrencySelector(
                    selectedCurrency = uiState.selectedCurrency,
                    availableCurrencies = uiState.availableCurrencies,
                    onCurrencySelected = onCurrencySelected,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                pageSpacing = 0.dp
            ) { page ->
                when (page) {
                    0 -> HeroCashFlowCard(uiState = uiState, onShowBreakdown = { onTypeClick(null) })
                    1 -> HeroTypeCard("💳", "Credit Card", uiState.currentMonthCreditCard, uiState.selectedCurrency) { onTypeClick("CREDIT") }
                    2 -> HeroTypeCard("↔️", "Transfers", uiState.currentMonthTransfer, uiState.selectedCurrency) { onTypeClick("TRANSFER") }
                    3 -> HeroTypeCard("📈", "Investments", uiState.currentMonthInvestment, uiState.selectedCurrency) { onTypeClick("INVESTMENT") }
                }
            }

            // Dot indicators
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 20.dp else 6.dp, 6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (isSelected) Color.White
                                else Color.White.copy(alpha = 0.4f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCashFlowCard(
    uiState: HomeUiState,
    onShowBreakdown: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val isPositive = uiState.currentMonthTotal >= BigDecimal.ZERO
    val now = LocalDate.now()
    val currentMonth = now.month.name.lowercase().replaceFirstChar { it.uppercase() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$currentMonth Cash Flow",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.8f),
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = CurrencyFormatter.formatCurrency(uiState.currentMonthTotal.abs(), uiState.selectedCurrency),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))

        val expenseChange = uiState.currentMonthExpenses - uiState.lastMonthExpenses
        val changeText = when {
            expenseChange > BigDecimal.ZERO -> "↑ ${CurrencyFormatter.formatCurrency(expenseChange.abs(), uiState.selectedCurrency)} more than last month"
            expenseChange < BigDecimal.ZERO -> "↓ ${CurrencyFormatter.formatCurrency(expenseChange.abs(), uiState.selectedCurrency)} less than last month"
            else -> "Same as last month"
        }
        Text(
            text = changeText,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.75f)
        )

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onShowBreakdown,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
            modifier = Modifier.height(32.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
        ) {
            Text("View Breakdown", style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}

@Composable
private fun HeroTypeCard(
    emoji: String,
    title: String,
    amount: BigDecimal,
    currency: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 32.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.8f),
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = CurrencyFormatter.formatCurrency(amount, currency),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
            modifier = Modifier.height(32.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
        ) {
            Text("View Transactions", style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}

// ─── QUICK STATS ROW ─────────────────────────────────────────────────────────

@Composable
private fun QuickStatsRow(
    income: BigDecimal,
    expenses: BigDecimal,
    currency: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Income card
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) Color(0xFF1B5E20).copy(alpha = 0.4f)
                else Color(0xFFE8F5E9)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isDark) income_dark else income_light
                    )
                    Text(
                        "Income",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDark) income_dark else income_light
                    )
                }
                Text(
                    text = CurrencyFormatter.formatCurrency(income, currency),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) income_dark else income_light
                )
            }
        }

        // Expense card
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) Color(0xFF7F0000).copy(alpha = 0.4f)
                else Color(0xFFFFEBEE)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.TrendingDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isDark) expense_dark else expense_light
                    )
                    Text(
                        "Expenses",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDark) expense_dark else expense_light
                    )
                }
                Text(
                    text = CurrencyFormatter.formatCurrency(expenses, currency),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) expense_dark else expense_light
                )
            }
        }
    }
}

// ─── SPENDING TREND CHART ─────────────────────────────────────────────────────
// Shows last 7 days spending as a smooth line chart

@Composable
private fun SpendingTrendCard(
    transactions: List<TransactionEntity>,
    currency: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val primaryColor = MaterialTheme.colorScheme.primary

    // Aggregate last 7 days spending
    val today = LocalDate.now()
    val last7Days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val dailySpend = last7Days.map { date ->
        val total = transactions
            .filter {
                it.transactionType == TransactionType.EXPENSE &&
                        it.dateTime.toLocalDate() == date
            }
            .fold(BigDecimal.ZERO) { acc, t -> acc + t.amount.abs() }
        date to total
    }

    val maxSpend = dailySpend.maxOfOrNull { it.second } ?: BigDecimal.ONE
    val hasData = dailySpend.any { it.second > BigDecimal.ZERO }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "7-Day Spending",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (hasData) {
                    val totalWeek = dailySpend.fold(BigDecimal.ZERO) { acc, p -> acc + p.second }
                    Text(
                        CurrencyFormatter.formatCurrency(totalWeek, currency),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!hasData) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No spending data yet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Bar chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    dailySpend.forEach { (date, amount) ->
                        val heightFraction = if (maxSpend > BigDecimal.ZERO) {
                            (amount.toFloat() / maxSpend.toFloat()).coerceIn(0.05f, 1f)
                        } else 0.05f

                        val isToday = date == today
                        val barColor = if (isToday) primaryColor
                        else primaryColor.copy(alpha = 0.35f)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .fillMaxHeight(heightFraction)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }

                // Day labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    last7Days.forEach { date ->
                        val isToday = date == today
                        Text(
                            text = if (isToday) "Today" else date.dayOfWeek.name.take(2),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) primaryColor
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}

// ─── COMPACT CURRENCY SELECTOR ────────────────────────────────────────────────

@Composable
private fun CompactCurrencySelector(
    selectedCurrency: String,
    availableCurrencies: List<String>,
    onCurrencySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        availableCurrencies.forEach { currency ->
            val isSelected = selectedCurrency == currency
            Surface(
                onClick = { onCurrencySelected(currency) },
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) Color.White.copy(alpha = 0.25f) else Color.Transparent,
                border = BorderStroke(1.dp, Color.White.copy(alpha = if (isSelected) 0.8f else 0.4f))
            ) {
                Text(
                    text = CurrencyFormatter.getCurrencySymbol(currency) + " $currency",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

// ─── EMPTY STATE ──────────────────────────────────────────────────────────────

@Composable
private fun EmptyTransactionsCard(
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Default.Sync,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
            Text(
                "No transactions yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Tap Sync to scan your SMS and auto-detect transactions",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(onClick = onScanClick) {
                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan SMS")
            }
        }
    }
}

// ─── TRANSACTION ITEM ─────────────────────────────────────────────────────────

@Composable
private fun SimpleTransactionItem(
    transaction: TransactionEntity,
    convertedAmount: BigDecimal? = null,
    displayCurrency: String? = null,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val amountColor = when (transaction.transactionType) {
        TransactionType.INCOME -> if (!isDark) income_light else income_dark
        TransactionType.EXPENSE -> if (!isDark) expense_light else expense_dark
        TransactionType.CREDIT -> if (!isDark) credit_light else credit_dark
        TransactionType.TRANSFER -> if (!isDark) transfer_light else transfer_dark
        TransactionType.INVESTMENT -> if (!isDark) investment_light else investment_dark
    }
    val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM d • h:mm a")

    ListItemCard(
        title = transaction.merchantName,
        subtitle = transaction.dateTime.format(dateTimeFormatter),
        amount = if (convertedAmount != null && displayCurrency != null) {
            CurrencyFormatter.formatCurrency(convertedAmount, displayCurrency)
        } else transaction.formatAmount(),
        amountColor = amountColor,
        onClick = onClick,
        modifier = modifier,
        leadingContent = {
            BrandIcon(merchantName = transaction.merchantName, size = 40.dp, showBackground = true)
        },
        trailingContent = if (convertedAmount != null && displayCurrency != null) {
            {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        CurrencyFormatter.formatCurrency(convertedAmount, displayCurrency),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = amountColor
                    )
                    Text(
                        "(${transaction.formatAmount()})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else null
    )
}

// ─── BUDGET CARD ──────────────────────────────────────────────────────────────

@Composable
private fun BudgetSummaryHomeCard(
    summary: BudgetOverallSummary,
    currency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val limitRemaining = summary.totalLimitBudget - summary.totalLimitSpent
    val pctUsed = if (summary.totalLimitBudget > BigDecimal.ZERO) {
        (summary.totalLimitSpent.toFloat() / summary.totalLimitBudget.toFloat() * 100f)
    } else 0f

    val progressColor = when {
        pctUsed < 50f -> if (isDark) budget_safe_dark else budget_safe_light
        pctUsed < 80f -> if (isDark) budget_warning_dark else budget_warning_light
        else -> if (isDark) budget_danger_dark else budget_danger_light
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Budget", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                if (summary.daysRemaining > 0 && summary.dailyAllowance > BigDecimal.ZERO) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f)
                    ) {
                        Text(
                            "${CurrencyFormatter.formatCurrency(summary.dailyAllowance, currency)}/day",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (summary.totalLimitBudget > BigDecimal.ZERO) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        CurrencyFormatter.formatCurrency(summary.totalLimitSpent, currency),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = progressColor
                    )
                    Text(
                        "/ ${CurrencyFormatter.formatCurrency(summary.totalLimitBudget, currency)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                LinearProgressIndicator(
                    progress = { (pctUsed / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = progressColor,
                    trackColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f)
                )

                Text(
                    text = if (limitRemaining >= BigDecimal.ZERO)
                        "${CurrencyFormatter.formatCurrency(limitRemaining, currency)} remaining · ${pctUsed.toInt()}% used"
                    else
                        "${CurrencyFormatter.formatCurrency(limitRemaining.abs(), currency)} over budget",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            if (summary.totalIncome > BigDecimal.ZERO) {
                val savingsColor = if (summary.netSavings >= BigDecimal.ZERO) {
                    if (isDark) budget_safe_dark else budget_safe_light
                } else {
                    if (isDark) budget_danger_dark else budget_danger_light
                }
                Text(
                    text = "${if (summary.netSavings >= BigDecimal.ZERO) "✓ Saved" else "⚠ Overspent"} ${CurrencyFormatter.formatCurrency(summary.netSavings.abs(), currency)} (${String.format("%.0f", kotlin.math.abs(summary.savingsRate))}%)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = savingsColor
                )
            }
        }
    }
}

// ─── UPCOMING SUBSCRIPTIONS ───────────────────────────────────────────────────

@Composable
private fun UpcomingSubscriptionsCard(
    subscriptions: List<SubscriptionEntity>,
    totalAmount: BigDecimal,
    currency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.15f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        "${subscriptions.size} active subscriptions",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        "Monthly: ${CurrencyFormatter.formatCurrency(totalAmount, currency)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.ShowChart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ─── BREAKDOWN DIALOG (unchanged logic, cleaner layout) ──────────────────────

@Composable
private fun BreakdownDialog(
    currentMonthIncome: BigDecimal,
    currentMonthExpenses: BigDecimal,
    currentMonthTotal: BigDecimal,
    lastMonthIncome: BigDecimal,
    lastMonthExpenses: BigDecimal,
    lastMonthTotal: BigDecimal,
    currency: String = "INR",
    onDismiss: () -> Unit
) {
    val now = LocalDate.now()
    val currentPeriod = "${now.month.name.lowercase().replaceFirstChar { it.uppercase() }} 1-${now.dayOfMonth}"
    val lastMonth = now.minusMonths(1)
    val lastPeriod = "${lastMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} 1-${now.dayOfMonth}"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(Dimensions.Padding.card),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text("Calculation Breakdown", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

                Text(currentPeriod, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                BreakdownRow("Income", currentMonthIncome, true, currency = currency)
                BreakdownRow("Expenses", currentMonthExpenses, false, currency = currency)
                HorizontalDivider()
                BreakdownRow("Cash Flow", currentMonthTotal, currentMonthTotal >= BigDecimal.ZERO, isBold = true, currency = currency)

                Spacer(modifier = Modifier.height(4.dp))
                Text(lastPeriod, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                BreakdownRow("Income", lastMonthIncome, true, currency = currency)
                BreakdownRow("Expenses", lastMonthExpenses, false, currency = currency)
                HorizontalDivider()
                BreakdownRow("Cash Flow", lastMonthTotal, lastMonthTotal >= BigDecimal.ZERO, isBold = true, currency = currency)

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Income - Expenses = Cash Flow\nGreen (+) = Savings  |  Red (-) = Overspending",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(Spacing.sm),
                        textAlign = TextAlign.Center
                    )
                }

                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Close") }
            }
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    amount: BigDecimal,
    isIncome: Boolean,
    isBold: Boolean = false,
    currency: String = "INR"
) {
    val isDark = isSystemInDarkTheme()
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(
            "${if (isIncome) "+" else "-"}${CurrencyFormatter.formatCurrency(amount.abs(), currency)}",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isIncome) (if (!isDark) income_light else income_dark) else (if (!isDark) expense_light else expense_dark)
        )
    }
}