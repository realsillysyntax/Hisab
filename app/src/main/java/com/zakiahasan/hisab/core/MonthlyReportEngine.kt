package com.zakiahasan.hisab.core

import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.MonthlyReportSnapshotEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class ComparisonMode {
    THIS_VS_LAST,
    PREV_VS_SAME_YEAR,
    LAST_3M,
    LAST_6M,
    LAST_12M,
    CUSTOM_RANGE,
}

data class ReportCategorySlice(
    val categoryId: String,
    val nameEn: String,
    val nameBn: String,
    val colorHex: Long,
    val amountMinor: Long,
    val transactionCount: Int,
    val sharePermille: Int, // 0..1000 (e.g. 254 -> 25.4%)
) {
    fun localizedName(isBangla: Boolean): String = if (isBangla) nameBn else nameEn
}

data class DailySpendPoint(
    val dayOfMonth: Int,
    val startMillis: Long,
    val endExclusiveMillis: Long,
    val incomeMinor: Long,
    val expenseMinor: Long,
    val transactionCount: Int,
)

data class MonthlyReport(
    val monthKey: String,
    val year: Int,
    val monthIndex: Int,
    val window: FinancialPeriodWindow,
    val incomeMinor: Long,
    val personalExpenseMinor: Long,
    val sharedExpenseShareMinor: Long,
    val totalExpenseMinor: Long,
    val netFlowMinor: Long,
    val savingsMinor: Long,
    val budgetLimitMinor: Long,
    val budgetSpentMinor: Long,
    val transactionCount: Int,
    val avgDailySpendMinor: Long,
    val highestCategory: ReportCategorySlice?,
    val categoryBreakdown: List<ReportCategorySlice>,
    val dailySeries: List<DailySpendPoint>,
    val matchingTransactions: List<TransactionEntity>,
    val fromPersistedSnapshot: Boolean = false,
)

data class CategoryComparisonDelta(
    val categoryId: String,
    val nameEn: String,
    val nameBn: String,
    val colorHex: Long,
    val currentMinor: Long,
    val baselineMinor: Long,
    val diffMinor: Long,
    val percentChangeX10: Int?, // null when baselineMinor == 0L
) {
    fun localizedName(isBangla: Boolean): String = if (isBangla) nameBn else nameEn
}

data class PeriodMetricsSummary(
    val label: String,
    val startMillis: Long,
    val endExclusiveMillis: Long,
    val incomeMinor: Long,
    val expenseMinor: Long,
    val netFlowMinor: Long,
    val sharedShareMinor: Long,
    val transactionCount: Int,
)

data class PeriodComparisonReport(
    val mode: ComparisonMode,
    val current: PeriodMetricsSummary,
    val baseline: PeriodMetricsSummary,
    val expenseDiffMinor: Long,
    val expensePercentChangeX10: Int?,
    val incomeDiffMinor: Long,
    val incomePercentChangeX10: Int?,
    val netFlowDiffMinor: Long,
    val hasBaselineData: Boolean,
    val categoryDeltas: List<CategoryComparisonDelta>,
    val monthlyTrend: List<MonthlyReport>,
)

object MonthlyReportEngine {
    const val SHARED_SPLITS_CATEGORY_ID = "cat_shared_splits"

    fun computeAllMonthlyReports(
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        categories: List<CategoryEntity>,
        persistedSnapshots: List<MonthlyReportSnapshotEntity> = emptyList(),
        firstTrackingDateMillis: Long? = null,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
        sharedExpenseUserShareInRange: (Long, Long) -> Long = { _, _ -> 0L },
    ): List<MonthlyReport> {
        val catsById = categories.associateBy { it.id }
        val earliestTx = transactions.minOfOrNull { it.txTimestampMillis }
        val earliestSnap = persistedSnapshots.minOfOrNull { it.periodStartMillis }
        val earliest = listOfNotNull(
            firstTrackingDateMillis?.takeIf { it > 0L },
            earliestTx?.takeIf { it > 0L },
            earliestSnap?.takeIf { it > 0L },
            nowMillis,
        ).minOrNull() ?: nowMillis

        val windows = FinancialPeriodEngine.listTrackedMonths(
            earliestMillis = earliest,
            nowMillis = nowMillis,
            firstTrackingDateMillis = firstTrackingDateMillis,
            timeZone = timeZone,
        )
        val snapByKey = persistedSnapshots.associateBy { it.monthKey }

        return windows.map { window ->
            val windowTxs = transactions.filter {
                it.txTimestampMillis in window.startMillis until window.endExclusiveMillis
            }
            val sharedShare = sharedExpenseUserShareInRange(window.startMillis, window.endExclusiveMillis).coerceAtLeast(0L)
            val existingSnap = snapByKey[window.monthKey]
            if (windowTxs.isEmpty() && sharedShare == 0L && existingSnap != null && existingSnap.transactionCount > 0) {
                fromSnapshotEntity(existingSnap, window)
            } else {
                buildMonthlyReport(
                    window = window,
                    windowTransactions = windowTxs,
                    allBudgets = budgets,
                    catsById = catsById,
                    sharedShareMinor = sharedShare,
                    nowMillis = nowMillis,
                    timeZone = timeZone,
                )
            }
        }
    }

    fun buildMonthlyReport(
        window: FinancialPeriodWindow,
        windowTransactions: List<TransactionEntity>,
        allBudgets: List<BudgetEntity>,
        catsById: Map<String, CategoryEntity>,
        sharedShareMinor: Long = 0L,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): MonthlyReport {
        var incomeMinor = 0L
        var personalExpenseMinor = 0L
        val catAmounts = LinkedHashMap<String, Pair<Long, Int>>()

        for (tx in windowTransactions) {
            val amt = tx.reportingAmountMinor
            when (tx.txType) {
                "INCOME", "REFUND" -> incomeMinor += amt
                "EXPENSE" -> {
                    personalExpenseMinor += amt
                    val catId = tx.categoryId ?: "cat_other_expense"
                    val prev = catAmounts[catId] ?: (0L to 0)
                    catAmounts[catId] = (prev.first + amt) to (prev.second + 1)
                }
            }
        }

        if (sharedShareMinor > 0L) {
            val prev = catAmounts[SHARED_SPLITS_CATEGORY_ID] ?: (0L to 0)
            catAmounts[SHARED_SPLITS_CATEGORY_ID] = (prev.first + sharedShareMinor) to (prev.second + 1)
        }

        val totalExpenseMinor = personalExpenseMinor + sharedShareMinor
        val netFlowMinor = incomeMinor - totalExpenseMinor
        val savingsMinor = netFlowMinor.coerceAtLeast(0L)

        val breakdown = catAmounts.entries
            .map { (catId, pair) ->
                val (amt, count) = pair
                val cat = catsById[catId]
                val nameEn = when {
                    catId == SHARED_SPLITS_CATEGORY_ID -> "Shared Splits"
                    cat != null -> cat.nameEn
                    else -> "Other"
                }
                val nameBn = when {
                    catId == SHARED_SPLITS_CATEGORY_ID -> "যৌথ খরচ"
                    cat != null -> cat.nameBn
                    else -> "অন্যান্য"
                }
                val colorHex = when {
                    catId == SHARED_SPLITS_CATEGORY_ID -> 0xFF7C4DFFL
                    cat != null -> cat.colorHex
                    else -> 0xFF465CFFL
                }
                val sharePermille = if (totalExpenseMinor > 0L) {
                    ((amt * 1000L) / totalExpenseMinor).toInt().coerceIn(0, 1000)
                } else 0
                ReportCategorySlice(
                    categoryId = catId,
                    nameEn = nameEn,
                    nameBn = nameBn,
                    colorHex = colorHex,
                    amountMinor = amt,
                    transactionCount = count,
                    sharePermille = sharePermille,
                )
            }
            .sortedByDescending { it.amountMinor }

        val dailySeries = buildDailySeries(
            startMillis = window.startMillis,
            endExclusiveMillis = window.endExclusiveMillis,
            transactions = windowTransactions,
            timeZone = timeZone,
        )

        val activeDaysDenominator = if (nowMillis in window.startMillis until window.endExclusiveMillis) {
            FinancialPeriodEngine.elapsedCalendarDays(window.startMillis, window.endExclusiveMillis, nowMillis, timeZone)
        } else {
            window.totalDaysInWindow
        }.coerceAtLeast(1)

        val avgDailySpendMinor = totalExpenseMinor / activeDaysDenominator.toLong()

        val applicableBudgets = allBudgets.filter { b ->
            when (b.period.uppercase()) {
                "CUSTOM" -> {
                    val bStart = b.startDateMillis ?: 0L
                    val bEnd = b.endDateMillis ?: Long.MAX_VALUE
                    bStart < window.endExclusiveMillis && bEnd >= window.startMillis
                }
                else -> true
            }
        }
        val overallBudget = applicableBudgets.firstOrNull { it.categoryId == null }
        val budgetLimitMinor = overallBudget?.limitMinor ?: applicableBudgets.sumOf { it.limitMinor }
        val budgetSpentMinor = if (overallBudget != null) {
            totalExpenseMinor
        } else {
            val catIds = applicableBudgets.mapNotNull { it.categoryId }.toSet()
            if (catIds.isEmpty()) 0L else breakdown.filter { it.categoryId in catIds }.sumOf { it.amountMinor }
        }

        return MonthlyReport(
            monthKey = window.monthKey,
            year = window.year,
            monthIndex = window.monthIndex,
            window = window,
            incomeMinor = incomeMinor,
            personalExpenseMinor = personalExpenseMinor,
            sharedExpenseShareMinor = sharedShareMinor,
            totalExpenseMinor = totalExpenseMinor,
            netFlowMinor = netFlowMinor,
            savingsMinor = savingsMinor,
            budgetLimitMinor = budgetLimitMinor,
            budgetSpentMinor = budgetSpentMinor,
            transactionCount = windowTransactions.size,
            avgDailySpendMinor = avgDailySpendMinor,
            highestCategory = breakdown.firstOrNull(),
            categoryBreakdown = breakdown,
            dailySeries = dailySeries,
            matchingTransactions = windowTransactions.sortedByDescending { it.txTimestampMillis },
            fromPersistedSnapshot = false,
        )
    }

    private fun buildDailySeries(
        startMillis: Long,
        endExclusiveMillis: Long,
        transactions: List<TransactionEntity>,
        timeZone: TimeZone,
    ): List<DailySpendPoint> {
        val out = mutableListOf<DailySpendPoint>()
        val cursor = Calendar.getInstance(timeZone).apply {
            timeInMillis = FinancialPeriodEngine.startOfDayMillis(startMillis, timeZone)
        }
        var guard = 0
        while (cursor.timeInMillis < endExclusiveMillis && guard < 32) {
            val dayStart = cursor.timeInMillis
            val dom = cursor.get(Calendar.DAY_OF_MONTH)
            cursor.add(Calendar.DAY_OF_YEAR, 1)
            val dayEnd = minOf(cursor.timeInMillis, endExclusiveMillis)
            val dayTxs = transactions.filter { it.txTimestampMillis in dayStart until dayEnd }
            val inc = dayTxs.filter { it.txType == "INCOME" || it.txType == "REFUND" }.sumOf { it.reportingAmountMinor }
            val exp = dayTxs.filter { it.txType == "EXPENSE" }.sumOf { it.reportingAmountMinor }
            out.add(
                DailySpendPoint(
                    dayOfMonth = dom,
                    startMillis = dayStart,
                    endExclusiveMillis = dayEnd,
                    incomeMinor = inc,
                    expenseMinor = exp,
                    transactionCount = dayTxs.size,
                )
            )
            guard++
        }
        return out
    }

    fun buildComparison(
        mode: ComparisonMode,
        selectedMonthReport: MonthlyReport?,
        allReports: List<MonthlyReport>,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        isBangla: Boolean,
        customStartMillis: Long? = null,
        customEndMillis: Long? = null,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
        sharedExpenseUserShareInRange: (Long, Long) -> Long = { _, _ -> 0L },
    ): PeriodComparisonReport {
        val catsById = categories.associateBy { it.id }
        val anchor = selectedMonthReport ?: allReports.firstOrNull()
        val anchorYear = anchor?.year ?: Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }.get(Calendar.YEAR)
        val anchorMonth = anchor?.monthIndex ?: (Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }.get(Calendar.MONTH) + 1)

        val (curRange, baseRange, trendReports) = when (mode) {
            ComparisonMode.THIS_VS_LAST -> {
                val curWin = anchor?.window ?: FinancialPeriodEngine.calendarMonthWindow(anchorYear, anchorMonth, null, nowMillis, timeZone)
                val prevWin = FinancialPeriodEngine.previousCalendarMonthWindow(anchorYear, anchorMonth, 1, null, nowMillis, timeZone)
                val trend = listOfNotNull(
                    allReports.firstOrNull { it.monthKey == prevWin.monthKey },
                    allReports.firstOrNull { it.monthKey == curWin.monthKey },
                )
                Triple(
                    FinancialPeriodEngine.formatMonthLabel(curWin.year, curWin.monthIndex, isBangla) to (curWin.startMillis to curWin.endExclusiveMillis),
                    FinancialPeriodEngine.formatMonthLabel(prevWin.year, prevWin.monthIndex, isBangla) to (prevWin.startMillis to prevWin.endExclusiveMillis),
                    trend,
                )
            }
            ComparisonMode.PREV_VS_SAME_YEAR -> {
                val curWin = anchor?.window ?: FinancialPeriodEngine.calendarMonthWindow(anchorYear, anchorMonth, null, nowMillis, timeZone)
                val prevYearWin = FinancialPeriodEngine.previousCalendarMonthWindow(anchorYear, anchorMonth, 12, null, nowMillis, timeZone)
                val trend = listOfNotNull(
                    allReports.firstOrNull { it.monthKey == prevYearWin.monthKey },
                    allReports.firstOrNull { it.monthKey == curWin.monthKey },
                )
                Triple(
                    FinancialPeriodEngine.formatMonthLabel(curWin.year, curWin.monthIndex, isBangla) to (curWin.startMillis to curWin.endExclusiveMillis),
                    FinancialPeriodEngine.formatMonthLabel(prevYearWin.year, prevYearWin.monthIndex, isBangla) to (prevYearWin.startMillis to prevYearWin.endExclusiveMillis),
                    trend,
                )
            }
            ComparisonMode.LAST_3M, ComparisonMode.LAST_6M, ComparisonMode.LAST_12M -> {
                val n = when (mode) {
                    ComparisonMode.LAST_3M -> 3
                    ComparisonMode.LAST_6M -> 6
                    else -> 12
                }
                val curStartWin = FinancialPeriodEngine.previousCalendarMonthWindow(anchorYear, anchorMonth, n - 1, null, nowMillis, timeZone)
                val curEndWin = anchor?.window ?: FinancialPeriodEngine.calendarMonthWindow(anchorYear, anchorMonth, null, nowMillis, timeZone)
                val baseStartWin = FinancialPeriodEngine.previousCalendarMonthWindow(anchorYear, anchorMonth, (n * 2) - 1, null, nowMillis, timeZone)
                val baseEndWin = FinancialPeriodEngine.previousCalendarMonthWindow(anchorYear, anchorMonth, n, null, nowMillis, timeZone)
                val curLabel = FinancialPeriodEngine.formatShortDateRange(curStartWin.startMillis, curEndWin.endExclusiveMillis, isBangla, timeZone)
                val baseLabel = FinancialPeriodEngine.formatShortDateRange(baseStartWin.startMillis, baseEndWin.endExclusiveMillis, isBangla, timeZone)
                val trend = allReports
                    .filter { it.window.startMillis in curStartWin.startMillis..curEndWin.startMillis }
                    .sortedBy { it.window.startMillis }
                Triple(
                    curLabel to (curStartWin.startMillis to curEndWin.endExclusiveMillis),
                    baseLabel to (baseStartWin.startMillis to baseEndWin.endExclusiveMillis),
                    trend,
                )
            }
            ComparisonMode.CUSTOM_RANGE -> {
                val rawS = FinancialPeriodEngine.startOfDayMillis(customStartMillis ?: (nowMillis - 29L * 86_400_000L), timeZone)
                val rawEIncl = FinancialPeriodEngine.startOfDayMillis(maxOf(customEndMillis ?: nowMillis, rawS), timeZone)
                val curEndExcl = Calendar.getInstance(timeZone).apply {
                    timeInMillis = rawEIncl
                    add(Calendar.DAY_OF_YEAR, 1)
                }.timeInMillis
                val spanDays = FinancialPeriodEngine.countCalendarDays(rawS, curEndExcl, timeZone).coerceAtLeast(1)
                val baseStart = Calendar.getInstance(timeZone).apply {
                    timeInMillis = rawS
                    add(Calendar.DAY_OF_YEAR, -spanDays)
                }.timeInMillis
                val curLabel = FinancialPeriodEngine.formatShortDateRange(rawS, curEndExcl, isBangla, timeZone)
                val baseLabel = FinancialPeriodEngine.formatShortDateRange(baseStart, rawS, isBangla, timeZone)
                Triple(
                    curLabel to (rawS to curEndExcl),
                    baseLabel to (baseStart to rawS),
                    emptyList(),
                )
            }
        }

        val (curSummary, curCats) = summarizeRange(
            label = curRange.first,
            startMillis = curRange.second.first,
            endExclusiveMillis = curRange.second.second,
            transactions = transactions,
            catsById = catsById,
            sharedShareMinor = sharedExpenseUserShareInRange(curRange.second.first, curRange.second.second),
        )
        val (baseSummary, baseCats) = summarizeRange(
            label = baseRange.first,
            startMillis = baseRange.second.first,
            endExclusiveMillis = baseRange.second.second,
            transactions = transactions,
            catsById = catsById,
            sharedShareMinor = sharedExpenseUserShareInRange(baseRange.second.first, baseRange.second.second),
        )

        val allCatIds = (curCats.keys + baseCats.keys).distinct()
        val deltas = allCatIds.map { cid ->
            val curVal = curCats[cid] ?: 0L
            val baseVal = baseCats[cid] ?: 0L
            val diff = curVal - baseVal
            val cat = catsById[cid]
            CategoryComparisonDelta(
                categoryId = cid,
                nameEn = if (cid == SHARED_SPLITS_CATEGORY_ID) "Shared Splits" else cat?.nameEn ?: "Other",
                nameBn = if (cid == SHARED_SPLITS_CATEGORY_ID) "যৌথ খরচ" else cat?.nameBn ?: "অন্যান্য",
                colorHex = if (cid == SHARED_SPLITS_CATEGORY_ID) 0xFF7C4DFFL else cat?.colorHex ?: 0xFF465CFFL,
                currentMinor = curVal,
                baselineMinor = baseVal,
                diffMinor = diff,
                percentChangeX10 = computePercentChangeX10(curVal, baseVal),
            )
        }.sortedByDescending { kotlin.math.abs(it.diffMinor) }

        val hasBaseline = baseSummary.transactionCount > 0 || baseSummary.expenseMinor > 0L || baseSummary.incomeMinor > 0L

        return PeriodComparisonReport(
            mode = mode,
            current = curSummary,
            baseline = baseSummary,
            expenseDiffMinor = curSummary.expenseMinor - baseSummary.expenseMinor,
            expensePercentChangeX10 = computePercentChangeX10(curSummary.expenseMinor, baseSummary.expenseMinor),
            incomeDiffMinor = curSummary.incomeMinor - baseSummary.incomeMinor,
            incomePercentChangeX10 = computePercentChangeX10(curSummary.incomeMinor, baseSummary.incomeMinor),
            netFlowDiffMinor = curSummary.netFlowMinor - baseSummary.netFlowMinor,
            hasBaselineData = hasBaseline,
            categoryDeltas = deltas,
            monthlyTrend = trendReports,
        )
    }

    private fun summarizeRange(
        label: String,
        startMillis: Long,
        endExclusiveMillis: Long,
        transactions: List<TransactionEntity>,
        catsById: Map<String, CategoryEntity>,
        sharedShareMinor: Long,
    ): Pair<PeriodMetricsSummary, Map<String, Long>> {
        var inc = 0L
        var exp = 0L
        var count = 0
        val catMap = LinkedHashMap<String, Long>()
        for (tx in transactions) {
            if (tx.txTimestampMillis in startMillis until endExclusiveMillis) {
                count++
                val amt = tx.reportingAmountMinor
                when (tx.txType) {
                    "INCOME", "REFUND" -> inc += amt
                    "EXPENSE" -> {
                        exp += amt
                        val cid = tx.categoryId ?: "cat_other_expense"
                        catMap[cid] = (catMap[cid] ?: 0L) + amt
                    }
                }
            }
        }
        val cleanShared = sharedShareMinor.coerceAtLeast(0L)
        if (cleanShared > 0L) {
            catMap[SHARED_SPLITS_CATEGORY_ID] = (catMap[SHARED_SPLITS_CATEGORY_ID] ?: 0L) + cleanShared
        }
        val totalExp = exp + cleanShared
        val summary = PeriodMetricsSummary(
            label = label,
            startMillis = startMillis,
            endExclusiveMillis = endExclusiveMillis,
            incomeMinor = inc,
            expenseMinor = totalExp,
            netFlowMinor = inc - totalExp,
            sharedShareMinor = cleanShared,
            transactionCount = count,
        )
        return summary to catMap
    }

    fun computePercentChangeX10(currentMinor: Long, baselineMinor: Long): Int? {
        if (baselineMinor <= 0L) return null
        return (((currentMinor - baselineMinor) * 1000L) / baselineMinor).toInt()
    }

    fun formatPercentX10(pctX10: Int?, useBanglaDigits: Boolean, showPlus: Boolean = true): String? {
        pctX10 ?: return null
        val absTenths = kotlin.math.abs(pctX10)
        val whole = absTenths / 10
        val tenths = absTenths % 10
        val sign = when {
            pctX10 > 0 && showPlus -> "+"
            pctX10 < 0 -> "−"
            else -> ""
        }
        val raw = if (tenths == 0) "$sign$whole%" else "$sign$whole.$tenths%"
        return if (useBanglaDigits) MoneyMath.toBanglaDigits(raw) else raw
    }

    fun toSnapshotEntity(report: MonthlyReport, currency: String): MonthlyReportSnapshotEntity {
        val catJson = JSONArray().apply {
            report.categoryBreakdown.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.categoryId)
                    put("en", c.nameEn)
                    put("bn", c.nameBn)
                    put("color", c.colorHex)
                    put("amt", c.amountMinor)
                    put("cnt", c.transactionCount)
                    put("pct10", c.sharePermille)
                })
            }
        }.toString()

        val dailyJson = JSONArray().apply {
            report.dailySeries.forEach { d ->
                put(JSONObject().apply {
                    put("day", d.dayOfMonth)
                    put("s", d.startMillis)
                    put("e", d.endExclusiveMillis)
                    put("inc", d.incomeMinor)
                    put("exp", d.expenseMinor)
                    put("cnt", d.transactionCount)
                })
            }
        }.toString()

        return MonthlyReportSnapshotEntity(
            monthKey = report.monthKey,
            year = report.year,
            monthIndex = report.monthIndex,
            periodStartMillis = report.window.startMillis,
            periodEndMillis = report.window.endExclusiveMillis,
            isPartialInitialMonth = report.window.isPartialInitialMonth,
            currency = currency,
            incomeMinor = report.incomeMinor,
            expenseMinor = report.totalExpenseMinor,
            netFlowMinor = report.netFlowMinor,
            savingsMinor = report.savingsMinor,
            budgetLimitMinor = report.budgetLimitMinor,
            budgetSpentMinor = report.budgetSpentMinor,
            transactionCount = report.transactionCount,
            avgDailySpendMinor = report.avgDailySpendMinor,
            topCategoryId = report.highestCategory?.categoryId,
            topCategoryNameEn = report.highestCategory?.nameEn ?: "",
            topCategoryNameBn = report.highestCategory?.nameBn ?: "",
            topCategoryMinor = report.highestCategory?.amountMinor ?: 0L,
            categoryBreakdownJson = catJson,
            dailySeriesJson = dailyJson,
            updatedAtMillis = System.currentTimeMillis(),
        )
    }

    fun fromSnapshotEntity(
        entity: MonthlyReportSnapshotEntity,
        windowOverride: FinancialPeriodWindow? = null,
    ): MonthlyReport {
        val window = windowOverride ?: FinancialPeriodEngine.calendarMonthWindow(
            year = entity.year,
            monthIndex1Based = entity.monthIndex,
            firstTrackingDateMillis = if (entity.isPartialInitialMonth) entity.periodStartMillis else null,
            nowMillis = entity.periodEndMillis,
        )
        val cats = parseSnapshotCategories(entity.categoryBreakdownJson)
        val daily = parseSnapshotDailySeries(entity.dailySeriesJson)
        return MonthlyReport(
            monthKey = entity.monthKey,
            year = entity.year,
            monthIndex = entity.monthIndex,
            window = window,
            incomeMinor = entity.incomeMinor,
            personalExpenseMinor = entity.expenseMinor,
            sharedExpenseShareMinor = 0L,
            totalExpenseMinor = entity.expenseMinor,
            netFlowMinor = entity.netFlowMinor,
            savingsMinor = entity.savingsMinor,
            budgetLimitMinor = entity.budgetLimitMinor,
            budgetSpentMinor = entity.budgetSpentMinor,
            transactionCount = entity.transactionCount,
            avgDailySpendMinor = entity.avgDailySpendMinor,
            highestCategory = cats.firstOrNull(),
            categoryBreakdown = cats,
            dailySeries = daily,
            matchingTransactions = emptyList(),
            fromPersistedSnapshot = true,
        )
    }

    fun parseSnapshotCategories(json: String): List<ReportCategorySlice> = runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ReportCategorySlice(
                categoryId = o.optString("id", "cat_other_expense"),
                nameEn = o.optString("en", "Other"),
                nameBn = o.optString("bn", "অন্যান্য"),
                colorHex = o.optLong("color", 0xFF465CFFL),
                amountMinor = o.optLong("amt", 0L),
                transactionCount = o.optInt("cnt", 0),
                sharePermille = o.optInt("pct10", 0),
            )
        }
    }.getOrDefault(emptyList())

    fun parseSnapshotDailySeries(json: String): List<DailySpendPoint> = runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            DailySpendPoint(
                dayOfMonth = o.optInt("day", i + 1),
                startMillis = o.optLong("s", 0L),
                endExclusiveMillis = o.optLong("e", 0L),
                incomeMinor = o.optLong("inc", 0L),
                expenseMinor = o.optLong("exp", 0L),
                transactionCount = o.optInt("cnt", 0),
            )
        }
    }.getOrDefault(emptyList())

    fun snapshotsDiffer(a: MonthlyReportSnapshotEntity?, b: MonthlyReportSnapshotEntity): Boolean {
        if (a == null) return true
        return a.copy(updatedAtMillis = 0L) != b.copy(updatedAtMillis = 0L)
    }
}
