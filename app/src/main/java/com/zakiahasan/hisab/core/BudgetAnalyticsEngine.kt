package com.zakiahasan.hisab.core

import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import java.util.TimeZone

enum class BudgetTrackStatus {
    ON_TRACK,
    WATCH_PACE,
    EXCEEDED,
}

enum class ConfidenceLevel {
    LOW,
    MEDIUM,
    HIGH,
}

enum class ExceedRiskLevel {
    LOW,
    MEDIUM,
    HIGH,
}

data class BudgetMetrics(
    val budget: BudgetEntity,
    val windowStartMillis: Long,
    val windowEndExclusiveMillis: Long,
    val totalDays: Int,
    val elapsedDays: Int,
    val remainingDays: Int,
    val spentMinor: Long,
    val remainingMinor: Long,
    val basicDailySafeMinor: Long,
    val upcomingBillsInWindowMinor: Long,
    val upcomingBillsInWindow: List<RecurringBillEntity>,
    val adjustedRemainingMinor: Long,
    val adjustedDailySafeMinor: Long,
    val projectedTotalSpendMinor: Long,
    val trackStatus: BudgetTrackStatus,
    val exceedRisk: ExceedRiskLevel,
) {
    val onTrack: Boolean get() = trackStatus == BudgetTrackStatus.ON_TRACK
    val usageRatio: Float
        get() = if (budget.limitMinor <= 0L) 0f else (spentMinor.toFloat() / budget.limitMinor.toFloat())
}

data class CategorySpendAnomaly(
    val categoryId: String,
    val categoryNameEn: String,
    val categoryNameBn: String,
    val currentMonthMinor: Long,
    val threeMonthAvgMinor: Long,
    val spikePercent: Int,
)

data class DeterministicBudgetAnalysis(
    val confidence: ConfidenceLevel,
    val activeHistoryDays: Int,
    val totalExpenseCount: Int,
    val hasSufficientHistory: Boolean,
    val totalBudgetLimitMinor: Long,
    val totalBudgetSpentMinor: Long,
    val totalRemainingMinor: Long,
    val overallBasicDailyMinor: Long,
    val overallAdjustedDailyMinor: Long,
    val upcomingCommittedMinor: Long,
    val highestExceedRisk: ExceedRiskLevel,
    val budgetsAtRiskCount: Int,
    val topCategoryAnomalies: List<CategorySpendAnomaly>,
    val topSpendingCategories: List<Triple<String, String, Long>>, // nameEn, nameBn, amountMinor
    val primaryMetrics: List<BudgetMetrics>,
)

object BudgetAnalyticsEngine {

    /**
     * Computes deterministic metrics for a single [budget] across its resolved period window,
     * including both Basic Daily Safe-to-Spend (`Remaining / RemainingDays`) and Adjusted Daily
     * Safe-to-Spend (`(Remaining - ScheduledBillsInWindow) / RemainingDays`).
     */
    fun computeBudgetMetrics(
        budget: BudgetEntity,
        transactions: List<TransactionEntity>,
        bills: List<RecurringBillEntity>,
        paydayStartDay: Int = 1,
        firstTrackingDateMillis: Long? = null,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): BudgetMetrics {
        val (winStart, winEndEx) = FinancialPeriodEngine.budgetWindow(
            period = budget.period,
            customStartMillis = budget.startDateMillis,
            customEndMillis = budget.endDateMillis,
            paydayStartDay = paydayStartDay,
            nowMillis = nowMillis,
            firstTrackingDateMillis = firstTrackingDateMillis,
            timeZone = timeZone,
        )
        val totalDays = FinancialPeriodEngine.countCalendarDays(winStart, winEndEx, timeZone).coerceAtLeast(1)
        val elapsedDays = FinancialPeriodEngine.elapsedCalendarDays(winStart, winEndEx, nowMillis, timeZone)
        val remainingDays = FinancialPeriodEngine.remainingCalendarDays(winStart, winEndEx, nowMillis, timeZone)

        var spentMinor = 0L
        for (tx in transactions) {
            if (tx.txType != "EXPENSE") continue
            if (tx.txTimestampMillis !in winStart until winEndEx) continue
            if (budget.categoryId == null || tx.categoryId == budget.categoryId) {
                spentMinor += tx.reportingAmountMinor
            }
        }

        val todayStart = FinancialPeriodEngine.startOfDayMillis(nowMillis, timeZone)
        val windowUpcomingBills = bills.filter { bill ->
            bill.active &&
                bill.billType == "EXPENSE" &&
                bill.nextDueMillis in todayStart until winEndEx &&
                (budget.categoryId == null || bill.categoryId == budget.categoryId)
        }
        val upcomingBillsMinor = windowUpcomingBills.sumOf { it.amountMinor }

        val remainingMinor = budget.limitMinor - spentMinor
        val effectiveDaysLeft = remainingDays.coerceAtLeast(1)
        val basicDailySafe = if (remainingDays > 0 && remainingMinor > 0L) {
            remainingMinor / effectiveDaysLeft
        } else {
            0L
        }

        val adjustedRemaining = remainingMinor - upcomingBillsMinor
        val adjustedDailySafe = if (remainingDays > 0 && adjustedRemaining > 0L) {
            adjustedRemaining / effectiveDaysLeft
        } else {
            0L
        }

        val avgDailySoFar = if (elapsedDays > 0) spentMinor.toDouble() / elapsedDays.toDouble() else 0.0
        val projectedTotal = (avgDailySoFar * totalDays.toDouble()).toLong()
        val expectedSpendAtToday = if (totalDays > 0 && elapsedDays > 0) {
            (budget.limitMinor * elapsedDays.toLong()) / totalDays.toLong()
        } else {
            0L
        }

        val trackStatus = when {
            remainingMinor <= 0L -> BudgetTrackStatus.EXCEEDED
            elapsedDays > 0 && spentMinor > expectedSpendAtToday + (budget.limitMinor / 20L) -> BudgetTrackStatus.WATCH_PACE
            adjustedRemaining <= 0L && upcomingBillsMinor > 0L -> BudgetTrackStatus.WATCH_PACE
            else -> BudgetTrackStatus.ON_TRACK
        }

        val exceedRisk = when {
            remainingMinor <= 0L -> ExceedRiskLevel.HIGH
            projectedTotal > (budget.limitMinor * 110L) / 100L -> ExceedRiskLevel.HIGH
            adjustedRemaining <= 0L || trackStatus == BudgetTrackStatus.WATCH_PACE -> ExceedRiskLevel.MEDIUM
            else -> ExceedRiskLevel.LOW
        }

        return BudgetMetrics(
            budget = budget,
            windowStartMillis = winStart,
            windowEndExclusiveMillis = winEndEx,
            totalDays = totalDays,
            elapsedDays = elapsedDays,
            remainingDays = remainingDays,
            spentMinor = spentMinor,
            remainingMinor = remainingMinor,
            basicDailySafeMinor = basicDailySafe,
            upcomingBillsInWindowMinor = upcomingBillsMinor,
            upcomingBillsInWindow = windowUpcomingBills,
            adjustedRemainingMinor = adjustedRemaining,
            adjustedDailySafeMinor = adjustedDailySafe,
            projectedTotalSpendMinor = projectedTotal,
            trackStatus = trackStatus,
            exceedRisk = exceedRisk,
        )
    }

    /**
     * Produces a deterministic, non-AI analytical foundation over user transactions, budgets, and bills.
     * Any AI advisor MUST cite only figures present in this summary.
     */
    fun buildAnalysisSummary(
        budgets: List<BudgetEntity>,
        metrics: List<BudgetMetrics>,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): DeterministicBudgetAnalysis {
        val expenses = transactions.filter { it.txType == "EXPENSE" }
        val earliestTs = expenses.minOfOrNull { it.txTimestampMillis } ?: nowMillis
        val activeDays = if (expenses.isEmpty()) 0 else {
            FinancialPeriodEngine.countCalendarDays(
                FinancialPeriodEngine.startOfDayMillis(earliestTs, timeZone),
                FinancialPeriodEngine.startOfDayMillis(nowMillis, timeZone) + 86_400_000L,
                timeZone,
            )
        }
        val confidence = when {
            activeDays >= 28 && expenses.size >= 15 -> ConfidenceLevel.HIGH
            activeDays >= 7 && expenses.size >= 5 -> ConfidenceLevel.MEDIUM
            else -> ConfidenceLevel.LOW
        }

        val currentMonthWin = FinancialPeriodEngine.currentCalendarMonthWindow(nowMillis, null, timeZone)
        val catsById = categories.associateBy { it.id }

        val curMonthByCat = HashMap<String, Long>()
        for (tx in expenses) {
            if (tx.txTimestampMillis in currentMonthWin.startMillis until currentMonthWin.endExclusiveMillis) {
                val cid = tx.categoryId ?: "cat_other_expense"
                curMonthByCat[cid] = (curMonthByCat[cid] ?: 0L) + tx.reportingAmountMinor
            }
        }

        // Compare current month category totals against prior 3 full months average
        val prevWindows = (1..3).map { back ->
            FinancialPeriodEngine.previousCalendarMonthWindow(
                currentMonthWin.year,
                currentMonthWin.monthIndex,
                monthsBack = back,
                nowMillis = nowMillis,
                timeZone = timeZone,
            )
        }
        val anomalies = mutableListOf<CategorySpendAnomaly>()
        val populatedPrevMonths = prevWindows.count { win ->
            expenses.any { it.txTimestampMillis in win.startMillis until win.endExclusiveMillis }
        }
        if (populatedPrevMonths >= 1) {
            for ((catId, curMinor) in curMonthByCat) {
                if (curMinor <= 0L) continue
                val prevTotal = prevWindows.sumOf { win ->
                    expenses.filter {
                        it.txTimestampMillis in win.startMillis until win.endExclusiveMillis &&
                            (it.categoryId ?: "cat_other_expense") == catId
                    }.sumOf { it.reportingAmountMinor }
                }
                val avg = prevTotal / populatedPrevMonths
                if (avg > 0L && curMinor > (avg * 130L) / 100L) {
                    val spikePct = (((curMinor - avg) * 100L) / avg).toInt()
                    val cat = catsById[catId]
                    anomalies.add(
                        CategorySpendAnomaly(
                            categoryId = catId,
                            categoryNameEn = cat?.nameEn ?: "Other",
                            categoryNameBn = cat?.nameBn ?: "অন্যান্য",
                            currentMonthMinor = curMinor,
                            threeMonthAvgMinor = avg,
                            spikePercent = spikePct,
                        )
                    )
                }
            }
        }

        val overallMetric = metrics.firstOrNull { it.budget.categoryId == null }
        val totalLimit = overallMetric?.budget?.limitMinor ?: metrics.sumOf { it.budget.limitMinor }
        val totalSpent = overallMetric?.spentMinor ?: metrics.sumOf { it.spentMinor }
        val totalRem = totalLimit - totalSpent
        val upcomingCommitted = overallMetric?.upcomingBillsInWindowMinor
            ?: metrics.maxOfOrNull { it.upcomingBillsInWindowMinor }
            ?: 0L
        val basicDaily = overallMetric?.basicDailySafeMinor
            ?: (metrics.maxOfOrNull { it.basicDailySafeMinor } ?: 0L)
        val adjustedDaily = overallMetric?.adjustedDailySafeMinor
            ?: (metrics.maxOfOrNull { it.adjustedDailySafeMinor } ?: 0L)

        val highestRisk = when {
            metrics.any { it.exceedRisk == ExceedRiskLevel.HIGH } -> ExceedRiskLevel.HIGH
            metrics.any { it.exceedRisk == ExceedRiskLevel.MEDIUM } -> ExceedRiskLevel.MEDIUM
            else -> ExceedRiskLevel.LOW
        }
        val atRiskCount = metrics.count { it.exceedRisk != ExceedRiskLevel.LOW }

        val topCategories = curMonthByCat.entries
            .sortedByDescending { it.value }
            .take(4)
            .map { (cid, amt) ->
                val c = catsById[cid]
                Triple(c?.nameEn ?: "Other", c?.nameBn ?: "অন্যান্য", amt)
            }

        return DeterministicBudgetAnalysis(
            confidence = confidence,
            activeHistoryDays = activeDays,
            totalExpenseCount = expenses.size,
            hasSufficientHistory = activeDays >= 7 && expenses.size >= 5,
            totalBudgetLimitMinor = totalLimit,
            totalBudgetSpentMinor = totalSpent,
            totalRemainingMinor = totalRem,
            overallBasicDailyMinor = basicDaily,
            overallAdjustedDailyMinor = adjustedDaily,
            upcomingCommittedMinor = upcomingCommitted,
            highestExceedRisk = highestRisk,
            budgetsAtRiskCount = atRiskCount,
            topCategoryAnomalies = anomalies.sortedByDescending { it.spikePercent }.take(3),
            topSpendingCategories = topCategories,
            primaryMetrics = metrics,
        )
    }
}
