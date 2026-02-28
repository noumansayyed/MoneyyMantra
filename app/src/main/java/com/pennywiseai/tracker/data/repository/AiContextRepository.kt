//package com.pennywiseai.tracker.data.repository
//
//import com.pennywiseai.tracker.data.database.dao.SubscriptionDao
//import com.pennywiseai.tracker.data.database.dao.TransactionDao
//import com.pennywiseai.tracker.data.database.entity.SubscriptionState
//import com.pennywiseai.tracker.data.database.entity.TransactionType
//import com.pennywiseai.tracker.data.model.*
//import kotlinx.coroutines.async
//import kotlinx.coroutines.coroutineScope
//import java.math.BigDecimal
//import java.math.RoundingMode
//import java.time.LocalDate
//import java.time.YearMonth
//import java.time.temporal.ChronoUnit
//import javax.inject.Inject
//import javax.inject.Singleton
//
///**
// * Repository for gathering AI chat context from financial data
// */
//@Singleton
//class AiContextRepository @Inject constructor(
//    private val transactionDao: TransactionDao,
//    private val subscriptionDao: SubscriptionDao
//) {
//
//    /**
//     * Gathers all financial context for AI chat in parallel
//     */
//    suspend fun getChatContext(): ChatContext = coroutineScope {
//        val currentDate = LocalDate.now()
//
//        // Launch parallel queries
//        val monthSummaryDeferred = async { getMonthSummary(currentDate) }
//        val recentTransactionsDeferred = async { getRecentTransactions(currentDate) }
//        val activeSubscriptionsDeferred = async { getActiveSubscriptions(currentDate) }
//        val topCategoriesDeferred = async { getTopCategories(currentDate) }
//        val quickStatsDeferred = async { getQuickStats(currentDate) }
//
//        ChatContext(
//            currentDate = currentDate,
//            monthSummary = monthSummaryDeferred.await(),
//            recentTransactions = recentTransactionsDeferred.await(),
//            activeSubscriptions = activeSubscriptionsDeferred.await(),
//            topCategories = topCategoriesDeferred.await(),
//            quickStats = quickStatsDeferred.await()
//        )
//    }
//
//    private suspend fun getMonthSummary(currentDate: LocalDate): MonthSummary {
//        val yearMonth = YearMonth.from(currentDate)
//        val startOfMonth = yearMonth.atDay(1)
//        val endOfMonth = yearMonth.atEndOfMonth()
//
//        // Get all transactions for current month
//        val transactions = transactionDao.getTransactionsBetweenDatesList(
//            startOfMonth.atStartOfDay(),
//            endOfMonth.atTime(23, 59, 59)
//        )
//
//        var totalIncome = BigDecimal.ZERO
//        var totalExpense = BigDecimal.ZERO
//        val transactionCount = transactions.size
//
//        // Process in a single pass
//        transactions.forEach { transaction ->
//            when (transaction.transactionType) {
//                TransactionType.INCOME -> totalIncome = totalIncome.add(transaction.amount)
//                TransactionType.EXPENSE -> totalExpense = totalExpense.add(transaction.amount)
//                TransactionType.CREDIT -> totalExpense = totalExpense.add(transaction.amount) // Credit counts as expense
//                TransactionType.TRANSFER -> {} // Transfers don't affect income/expense totals
//                TransactionType.INVESTMENT -> {} // Investments are asset reallocation, not expenses
//            }
//        }
//
//        return MonthSummary(
//            totalIncome = totalIncome,
//            totalExpense = totalExpense,
//            transactionCount = transactionCount,
//            daysInMonth = yearMonth.lengthOfMonth(),
//            currentDay = currentDate.dayOfMonth
//        )
//    }
//
//    private suspend fun getRecentTransactions(currentDate: LocalDate, days: Int = 14): List<TransactionSummary> {
//        val startDate = currentDate.minusDays(days.toLong())
//
//        val transactions = transactionDao.getTransactionsBetweenDatesList(
//            startDate.atStartOfDay(),
//            currentDate.atTime(23, 59, 59)
//        )
//
//        return transactions
//            .sortedByDescending { it.dateTime } // Most recent first
//            .take(20) // Limit to 20 most recent
//            .map { transaction ->
//                val daysAgo = ChronoUnit.DAYS.between(
//                    transaction.dateTime.toLocalDate(),
//                    currentDate
//                ).toInt()
//
//                TransactionSummary(
//                    merchantName = transaction.merchantName,
//                    amount = transaction.amount,
//                    category = transaction.category ?: "Others",
//                    daysAgo = daysAgo,
//                    dateTime = transaction.dateTime,
//                    transactionType = transaction.transactionType
//                )
//            }
//    }
//
//    private suspend fun getActiveSubscriptions(currentDate: LocalDate): List<SubscriptionSummary> {
//        return subscriptionDao.getSubscriptionsByStateList(SubscriptionState.ACTIVE)
//            .map { subscription ->
//                val daysUntilPayment = ChronoUnit.DAYS.between(
//                    currentDate,
//                    subscription.nextPaymentDate
//                ).toInt()
//
//                SubscriptionSummary(
//                    merchantName = subscription.merchantName,
//                    amount = subscription.amount,
//                    nextPaymentDays = daysUntilPayment
//                )
//            }
//            .sortedBy { it.nextPaymentDays }
//            .take(10) // Limit to 10 subscriptions
//    }
//
//    private suspend fun getTopCategories(currentDate: LocalDate): List<CategorySpending> {
//        val yearMonth = YearMonth.from(currentDate)
//        val startOfMonth = yearMonth.atDay(1)
//        val endOfMonth = yearMonth.atEndOfMonth()
//
//        val transactions = transactionDao.getTransactionsBetweenDatesList(
//            startOfMonth.atStartOfDay(),
//            endOfMonth.atTime(23, 59, 59)
//        )
//
//        // Group by category and calculate spending
//        val categoryMap = mutableMapOf<String, MutableList<BigDecimal>>()
//        var totalExpense = BigDecimal.ZERO
//
//        transactions
//            .filter { it.transactionType == TransactionType.EXPENSE }
//            .forEach { transaction ->
//                val category = transaction.category ?: "Others"
//                categoryMap.getOrPut(category) { mutableListOf() }.add(transaction.amount)
//                totalExpense = totalExpense.add(transaction.amount)
//            }
//
//        return categoryMap.map { (category, amounts) ->
//            val categoryTotal = amounts.reduce { acc, amount -> acc.add(amount) }
//            val percentage = if (totalExpense > BigDecimal.ZERO) {
//                categoryTotal.divide(totalExpense, 4, RoundingMode.HALF_UP)
//                    .multiply(BigDecimal(100))
//                    .toFloat()
//            } else 0f
//
//            CategorySpending(
//                category = category,
//                amount = categoryTotal,
//                percentage = percentage,
//                transactionCount = amounts.size
//            )
//        }
//            .sortedByDescending { it.amount }
//            .take(5) // Top 5 categories
//    }
//
//    private suspend fun getQuickStats(currentDate: LocalDate): QuickStats {
//        val yearMonth = YearMonth.from(currentDate)
//        val startOfMonth = yearMonth.atDay(1)
//        val endOfMonth = yearMonth.atEndOfMonth()
//
//        val transactions = transactionDao.getTransactionsBetweenDatesList(
//            startOfMonth.atStartOfDay(),
//            endOfMonth.atTime(23, 59, 59)
//        )
//
//        val expenses = transactions.filter { it.transactionType == TransactionType.EXPENSE }
//
//        // Calculate average daily spending
//        val totalExpense = expenses.sumOf { it.amount.toDouble() }.toBigDecimal()
//        val daysElapsed = currentDate.dayOfMonth
//        val avgDailySpending = if (daysElapsed > 0) {
//            totalExpense.divide(BigDecimal(daysElapsed), 2, RoundingMode.HALF_UP)
//        } else BigDecimal.ZERO
//
//        // Find largest expense
//        val largestExpense = expenses.maxByOrNull { it.amount }?.let { transaction ->
//            val daysAgo = ChronoUnit.DAYS.between(
//                transaction.dateTime.toLocalDate(),
//                currentDate
//            ).toInt()
//
//            TransactionSummary(
//                merchantName = transaction.merchantName,
//                amount = transaction.amount,
//                category = transaction.category ?: "Others",
//                daysAgo = daysAgo
//            )
//        }
//
//        // Find most frequent merchant
//        val merchantCounts = expenses.groupingBy { it.merchantName }.eachCount()
//        val mostFrequent = merchantCounts.maxByOrNull { it.value }
//
//        return QuickStats(
//            avgDailySpending = avgDailySpending,
//            largestExpenseThisMonth = largestExpense,
//            mostFrequentMerchant = mostFrequent?.key,
//            mostFrequentMerchantCount = mostFrequent?.value ?: 0
//        )
//    }
//}


package com.pennywiseai.tracker.data.repository

import com.pennywiseai.tracker.data.database.dao.SubscriptionDao
import com.pennywiseai.tracker.data.database.dao.TransactionDao
import com.pennywiseai.tracker.data.database.entity.SubscriptionState
import com.pennywiseai.tracker.data.database.entity.TransactionType
import com.pennywiseai.tracker.data.model.*
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiContextRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val subscriptionDao: SubscriptionDao
) {

    suspend fun getChatContext(): ChatContext = coroutineScope {
        val currentDate = LocalDate.now()
        val lastMonthDate = currentDate.minusMonths(1)

        val monthSummaryDeferred         = async { getMonthSummary(currentDate) }
        val lastMonthSummaryDeferred     = async { getMonthSummary(lastMonthDate) }
        val recentTransactionsDeferred   = async { getRecentTransactions(currentDate) }
        val activeSubscriptionsDeferred  = async { getActiveSubscriptions(currentDate) }
        val topCategoriesDeferred        = async { getTopCategories(currentDate) }
        val lastMonthCategoriesDeferred  = async { getTopCategories(lastMonthDate) }
        val quickStatsDeferred           = async { getQuickStats(currentDate) }
        val monthlyHistoryDeferred       = async { getMonthlyHistory(currentDate) }
        val totalMonthsDeferred          = async { getTotalRecordedMonths() }

        ChatContext(
            currentDate = currentDate,
            monthSummary = monthSummaryDeferred.await(),
            lastMonthSummary = lastMonthSummaryDeferred.await(),
            recentTransactions = recentTransactionsDeferred.await(),
            activeSubscriptions = activeSubscriptionsDeferred.await(),
            topCategories = topCategoriesDeferred.await(),
            lastMonthTopCategories = lastMonthCategoriesDeferred.await(),
            quickStats = quickStatsDeferred.await(),
            monthlyHistory = monthlyHistoryDeferred.await(),
            totalRecordedMonths = totalMonthsDeferred.await()
        )
    }

    private suspend fun getMonthSummary(date: LocalDate): MonthSummary {
        val yearMonth = YearMonth.from(date)
        val startOfMonth = yearMonth.atDay(1)
        val endOfMonth = yearMonth.atEndOfMonth()

        val transactions = transactionDao.getTransactionsBetweenDatesList(
            startOfMonth.atStartOfDay(),
            endOfMonth.atTime(23, 59, 59)
        )

        var totalIncome = BigDecimal.ZERO
        var totalExpense = BigDecimal.ZERO

        transactions.forEach { transaction ->
            when (transaction.transactionType) {
                TransactionType.INCOME   -> totalIncome = totalIncome.add(transaction.amount)
                TransactionType.EXPENSE  -> totalExpense = totalExpense.add(transaction.amount)
                TransactionType.CREDIT   -> totalExpense = totalExpense.add(transaction.amount)
                TransactionType.TRANSFER -> {}
                TransactionType.INVESTMENT -> {}
            }
        }

        val now = LocalDate.now()
        val currentDay = if (date.month == now.month && date.year == now.year)
            now.dayOfMonth else yearMonth.lengthOfMonth()

        return MonthSummary(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            transactionCount = transactions.size,
            daysInMonth = yearMonth.lengthOfMonth(),
            currentDay = currentDay,
            monthName = date.month.name.lowercase().replaceFirstChar { it.uppercase() }
        )
    }

    private suspend fun getRecentTransactions(currentDate: LocalDate): List<TransactionSummary> {
        // Pull last 45 days so comparisons across months work
        val startDate = currentDate.minusDays(45)

        val transactions = transactionDao.getTransactionsBetweenDatesList(
            startDate.atStartOfDay(),
            currentDate.atTime(23, 59, 59)
        )

        return transactions
            .sortedByDescending { it.dateTime }
            .take(40)
            .map { transaction ->
                val daysAgo = ChronoUnit.DAYS.between(
                    transaction.dateTime.toLocalDate(),
                    currentDate
                ).toInt()

                TransactionSummary(
                    merchantName = transaction.merchantName,
                    amount = transaction.amount,
                    category = transaction.category ?: "Others",
                    daysAgo = daysAgo,
                    dateTime = transaction.dateTime,
                    transactionType = transaction.transactionType
                )
            }
    }

    private suspend fun getActiveSubscriptions(currentDate: LocalDate): List<SubscriptionSummary> {
        return subscriptionDao.getSubscriptionsByStateList(SubscriptionState.ACTIVE)
            .map { subscription ->
                val daysUntilPayment = ChronoUnit.DAYS.between(
                    currentDate,
                    subscription.nextPaymentDate
                ).toInt()

                SubscriptionSummary(
                    merchantName = subscription.merchantName,
                    amount = subscription.amount,
                    nextPaymentDays = daysUntilPayment
                )
            }
            .sortedBy { it.nextPaymentDays }
            .take(10)
    }

    private suspend fun getTopCategories(date: LocalDate): List<CategorySpending> {
        val yearMonth = YearMonth.from(date)
        val startOfMonth = yearMonth.atDay(1)
        val endOfMonth = yearMonth.atEndOfMonth()

        val transactions = transactionDao.getTransactionsBetweenDatesList(
            startOfMonth.atStartOfDay(),
            endOfMonth.atTime(23, 59, 59)
        )

        val categoryMap = mutableMapOf<String, MutableList<BigDecimal>>()
        var totalExpense = BigDecimal.ZERO

        transactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .forEach { transaction ->
                val category = transaction.category ?: "Others"
                categoryMap.getOrPut(category) { mutableListOf() }.add(transaction.amount)
                totalExpense = totalExpense.add(transaction.amount)
            }

        return categoryMap.map { (category, amounts) ->
            val categoryTotal = amounts.reduce { acc, amount -> acc.add(amount) }
            val percentage = if (totalExpense > BigDecimal.ZERO) {
                categoryTotal.divide(totalExpense, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal(100))
                    .toFloat()
            } else 0f

            CategorySpending(
                category = category,
                amount = categoryTotal,
                percentage = percentage,
                transactionCount = amounts.size
            )
        }
            .sortedByDescending { it.amount }
            .take(5)
    }

    private suspend fun getQuickStats(currentDate: LocalDate): QuickStats {
        val yearMonth = YearMonth.from(currentDate)
        val startOfMonth = yearMonth.atDay(1)
        val endOfMonth = yearMonth.atEndOfMonth()

        val transactions = transactionDao.getTransactionsBetweenDatesList(
            startOfMonth.atStartOfDay(),
            endOfMonth.atTime(23, 59, 59)
        )

        val expenses = transactions.filter { it.transactionType == TransactionType.EXPENSE }

        val totalExpense = expenses.sumOf { it.amount.toDouble() }.toBigDecimal()
        val daysElapsed = currentDate.dayOfMonth
        val avgDailySpending = if (daysElapsed > 0)
            totalExpense.divide(BigDecimal(daysElapsed), 2, RoundingMode.HALF_UP)
        else BigDecimal.ZERO

        val largestExpense = expenses.maxByOrNull { it.amount }?.let { transaction ->
            TransactionSummary(
                merchantName = transaction.merchantName,
                amount = transaction.amount,
                category = transaction.category ?: "Others",
                daysAgo = ChronoUnit.DAYS.between(
                    transaction.dateTime.toLocalDate(), currentDate
                ).toInt()
            )
        }

        val merchantCounts = expenses.groupingBy { it.merchantName }.eachCount()
        val mostFrequent = merchantCounts.maxByOrNull { it.value }

        return QuickStats(
            avgDailySpending = avgDailySpending,
            largestExpenseThisMonth = largestExpense,
            mostFrequentMerchant = mostFrequent?.key,
            mostFrequentMerchantCount = mostFrequent?.value ?: 0
        )
    }

    // Last 6 months of monthly overviews (skips empty months)
    private suspend fun getMonthlyHistory(currentDate: LocalDate): List<MonthlySnapshot> {
        val snapshots = mutableListOf<MonthlySnapshot>()

        for (i in 1..6) {
            val date = currentDate.minusMonths(i.toLong())
            val yearMonth = YearMonth.from(date)
            val startOfMonth = yearMonth.atDay(1)
            val endOfMonth = yearMonth.atEndOfMonth()

            val transactions = transactionDao.getTransactionsBetweenDatesList(
                startOfMonth.atStartOfDay(),
                endOfMonth.atTime(23, 59, 59)
            )

            if (transactions.isEmpty()) continue

            var income = BigDecimal.ZERO
            var expense = BigDecimal.ZERO

            transactions.forEach { t ->
                when (t.transactionType) {
                    TransactionType.INCOME  -> income = income.add(t.amount)
                    TransactionType.EXPENSE -> expense = expense.add(t.amount)
                    TransactionType.CREDIT  -> expense = expense.add(t.amount)
                    else -> {}
                }
            }

            snapshots.add(
                MonthlySnapshot(
                    monthName = date.month.name.lowercase().replaceFirstChar { it.uppercase() },
                    year = date.year,
                    totalIncome = income,
                    totalExpense = expense,
                    transactionCount = transactions.size
                )
            )
        }

        return snapshots
    }

    // Count distinct months that have any transaction data
    private suspend fun getTotalRecordedMonths(): Int {
        val allTransactions = transactionDao.getTransactionsBetweenDatesList(
            LocalDate.now().minusYears(2).atStartOfDay(),
            LocalDate.now().atTime(23, 59, 59)
        )
        return allTransactions
            .map { YearMonth.from(it.dateTime.toLocalDate()) }
            .distinct()
            .size
    }
}