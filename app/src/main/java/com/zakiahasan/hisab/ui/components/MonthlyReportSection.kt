package com.zakiahasan.hisab.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.core.ComparisonMode
import com.zakiahasan.hisab.core.DailySpendPoint
import com.zakiahasan.hisab.core.FinancialPeriodEngine
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.core.MonthlyReport
import com.zakiahasan.hisab.core.MonthlyReportEngine
import com.zakiahasan.hisab.core.ReportCategorySlice
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private sealed interface ReportDrilldownTarget {
    data class Day(val point: DailySpendPoint, val txs: List<TransactionEntity>) : ReportDrilldownTarget
    data class Category(val slice: ReportCategorySlice, val txs: List<TransactionEntity>) : ReportDrilldownTarget
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MonthlyReportHubSection(
    state: HisabUiState,
    sharedExpenseUserShareInRange: (Long, Long) -> Long = { _, _ -> 0L },
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode
    val isBn = state.prefs.language == AppLanguage.BN
    val tz = remember(state.timeZoneId) { TimeZone.getTimeZone(state.timeZoneId) }

    val reports = remember(
        state.monthlyReports,
        state.transactions,
        state.budgets,
        state.categories,
        state.monthlySnapshots,
        state.prefs.firstTrackingDateMillis,
        state.clockNowMillis,
        state.timeZoneId,
    ) {
        if (state.monthlyReports.isNotEmpty()) {
            state.monthlyReports
        } else if (state.transactions.isNotEmpty() || state.monthlySnapshots.isNotEmpty()) {
            MonthlyReportEngine.computeAllMonthlyReports(
                transactions = state.transactions,
                budgets = state.budgets,
                categories = state.categories,
                persistedSnapshots = state.monthlySnapshots,
                firstTrackingDateMillis = state.prefs.firstTrackingDateMillis.takeIf { it > 0L },
                nowMillis = state.clockNowMillis,
                timeZone = tz,
                sharedExpenseUserShareInRange = sharedExpenseUserShareInRange,
            )
        } else {
            emptyList()
        }
    }

    if (reports.isEmpty()) return

    var selectedMonthKey by remember(reports.firstOrNull()?.monthKey) {
        mutableStateOf(reports.first().monthKey)
    }
    val selectedReport = reports.firstOrNull { it.monthKey == selectedMonthKey } ?: reports.first()
    var drilldownTarget by remember { mutableStateOf<ReportDrilldownTarget?>(null) }

    var comparisonMode by remember { mutableStateOf(ComparisonMode.THIS_VS_LAST) }
    var customStartMs by remember(state.clockNowMillis) {
        mutableStateOf(state.clockNowMillis - 29L * 86_400_000L)
    }
    var customEndMs by remember(state.clockNowMillis) {
        mutableStateOf(state.clockNowMillis)
    }
    var pickingStartDate by remember { mutableStateOf(false) }
    var pickingEndDate by remember { mutableStateOf(false) }

    val comparisonReport = remember(
        comparisonMode,
        selectedReport,
        reports,
        state.transactions,
        state.categories,
        isBn,
        customStartMs,
        customEndMs,
        state.clockNowMillis,
        state.timeZoneId,
    ) {
        MonthlyReportEngine.buildComparison(
            mode = comparisonMode,
            selectedMonthReport = selectedReport,
            allReports = reports,
            transactions = state.transactions,
            categories = state.categories,
            isBangla = isBn,
            customStartMillis = customStartMs,
            customEndMillis = customEndMs,
            nowMillis = state.clockNowMillis,
            timeZone = tz,
            sharedExpenseUserShareInRange = sharedExpenseUserShareInRange,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Monthly Financial Report Hub Card
        HisabCard(modifier = Modifier.testTag("monthly_report_hub")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        s.monthlyReportHubTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                    )
                    HisabText(
                        s.monthlyReportHubSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textSecondary,
                    )
                }
                if (state.monthlySnapshots.any { it.monthKey == selectedReport.monthKey }) {
                    HisabMetricBadge(
                        label = s.snapshotSavedBadge,
                        tone = MetricTone.INFO,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Scrollable month pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                reports.forEach { rep ->
                    val isSel = rep.monthKey == selectedReport.monthKey
                    val label = FinancialPeriodEngine.formatMonthLabel(rep.year, rep.monthIndex, isBn)
                    Surface(
                        onClick = { selectedMonthKey = rep.monthKey },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) extra.primarySoft else extra.subtleSurface,
                        border = BorderStroke(
                            1.dp,
                            if (isSel) extra.primary else extra.border.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("monthly_report_month_pill_${rep.monthKey}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            HisabText(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) extra.primary else extra.textPrimary,
                                fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }

            if (selectedReport.window.isPartialInitialMonth || selectedReport.fromPersistedSnapshot) {
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selectedReport.window.isPartialInitialMonth) {
                        HisabMetricBadge(
                            label = "${s.partialFirstMonthBadge} · ${
                                FinancialPeriodEngine.formatShortDateRange(
                                    selectedReport.window.startMillis,
                                    selectedReport.window.endExclusiveMillis,
                                    isBn,
                                    tz,
                                )
                            }",
                            tone = MetricTone.INFO,
                        )
                    }
                    if (selectedReport.fromPersistedSnapshot) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.History,
                                contentDescription = s.snapshotArchivedNote,
                                tint = extra.textSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            HisabText(
                                s.snapshotArchivedNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 2-column metrics summary
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportStatTile(
                    label = s.income,
                    value = MoneyMath.formatMoney(selectedReport.incomeMinor, cur, bnDigits, privacyMasked = masked),
                    accent = extra.income,
                    modifier = Modifier.weight(1f),
                )
                ReportStatTile(
                    label = s.expense,
                    value = MoneyMath.formatMoney(selectedReport.totalExpenseMinor, cur, bnDigits, privacyMasked = masked),
                    accent = extra.expense,
                    subtitle = if (selectedReport.sharedExpenseShareMinor > 0L) {
                        "${s.sharedPersonalShareLabel}: ${
                            MoneyMath.formatMoney(selectedReport.sharedExpenseShareMinor, cur, bnDigits, privacyMasked = masked)
                        }"
                    } else null,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportStatTile(
                    label = s.netFlow,
                    value = MoneyMath.formatMoney(
                        selectedReport.netFlowMinor,
                        cur,
                        bnDigits,
                        showPlus = true,
                        privacyMasked = masked,
                    ),
                    accent = if (selectedReport.netFlowMinor >= 0L) extra.income else extra.expense,
                    modifier = Modifier.weight(1f),
                )
                ReportStatTile(
                    label = s.tabGoals,
                    value = MoneyMath.formatMoney(selectedReport.savingsMinor, cur, bnDigits, privacyMasked = masked),
                    accent = extra.primary,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportStatTile(
                    label = s.avgDailySpendLabel,
                    value = "${MoneyMath.formatMoney(selectedReport.avgDailySpendMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                    accent = extra.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                val topCat = selectedReport.highestCategory
                ReportStatTile(
                    label = s.highestCategoryLabel,
                    value = topCat?.localizedName(isBn) ?: "—",
                    accent = if (topCat != null) Color(topCat.colorHex) else extra.textSecondary,
                    subtitle = topCat?.let {
                        MoneyMath.formatMoney(it.amountMinor, cur, bnDigits, privacyMasked = masked)
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            if (selectedReport.budgetLimitMinor > 0L) {
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HisabText(s.budgetVsActualLabel, style = MaterialTheme.typography.labelMedium, color = extra.textPrimary)
                        MoneyText(
                            text = "${MoneyMath.formatMoney(selectedReport.budgetSpentMinor, cur, bnDigits, privacyMasked = masked)} / ${
                                MoneyMath.formatMoney(selectedReport.budgetLimitMinor, cur, bnDigits, privacyMasked = masked)
                            }",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textSecondary,
                        )
                    }
                    HisabBudgetProgressBar(
                        spentMinor = selectedReport.budgetSpentMinor,
                        limitMinor = selectedReport.budgetLimitMinor,
                        healthyLabel = s.budgetHealthy,
                        approachingLabel = s.budgetApproaching,
                        exceededLabel = s.budgetExceeded,
                    )
                }
            }

            // Daily spending bar strip (tap any bar to drill down)
            if (selectedReport.dailySeries.any { it.expenseMinor > 0L || it.transactionCount > 0 }) {
                Spacer(Modifier.height(14.dp))
                HisabText(
                    s.dailySpendingBarsTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textSecondary,
                )
                Spacer(Modifier.height(8.dp))
                val maxDayExp = selectedReport.dailySeries.maxOfOrNull { it.expenseMinor }?.coerceAtLeast(1L) ?: 1L
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    selectedReport.dailySeries.forEach { dayPt ->
                        val ratio = (dayPt.expenseMinor.toFloat() / maxDayExp.toFloat()).coerceIn(0f, 1f)
                        val dayLabel = if (bnDigits) MoneyMath.toBanglaDigits("${dayPt.dayOfMonth}") else "${dayPt.dayOfMonth}"
                        Column(
                            modifier = Modifier
                                .width(36.dp)
                                .defaultMinSize(minHeight = 76.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val txs = selectedReport.matchingTransactions.filter {
                                        it.txTimestampMillis in dayPt.startMillis until dayPt.endExclusiveMillis
                                    }
                                    drilldownTarget = ReportDrilldownTarget.Day(dayPt, txs)
                                }
                                .padding(vertical = 4.dp)
                                .testTag("daily_bar_${dayPt.dayOfMonth}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(extra.subtleSurface),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                if (dayPt.expenseMinor > 0L) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(ratio.coerceAtLeast(0.12f))
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(extra.primary),
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            HisabText(
                                text = dayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                }
            }

            // Category breakdown clickable rows for drilldown
            if (selectedReport.categoryBreakdown.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    selectedReport.categoryBreakdown.take(5).forEach { slice ->
                        val pctWhole = slice.sharePermille / 10
                        val pctStr = "${if (bnDigits) MoneyMath.toBanglaDigits("$pctWhole") else "$pctWhole"}%"
                        Surface(
                            onClick = {
                                val matching = selectedReport.matchingTransactions.filter {
                                    it.txType == "EXPENSE" && (it.categoryId ?: "cat_other_expense") == slice.categoryId
                                }
                                drilldownTarget = ReportDrilldownTarget.Category(slice, matching)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = extra.subtleSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("report_cat_slice_${slice.categoryId}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(slice.colorHex)),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    HisabText(
                                        text = slice.localizedName(isBn),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                MoneyText(
                                    text = "${MoneyMath.formatMoney(slice.amountMinor, cur, bnDigits, privacyMasked = masked)} ($pctStr)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extra.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            if (state.prefs.budgetCycleStartDay > 1) {
                Spacer(Modifier.height(10.dp))
                HisabText(
                    s.calendarReportsNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                )
            }
        }

        // 2. Period Comparison Card
        HisabCard(modifier = Modifier.testTag("period_comparison_card")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Outlined.CompareArrows, contentDescription = null, tint = extra.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                HisabText(s.periodComparisonTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
            }
            Spacer(Modifier.height(10.dp))

            val modeOptions = listOf(
                ComparisonMode.THIS_VS_LAST to s.compareThisVsLast,
                ComparisonMode.PREV_VS_SAME_YEAR to s.comparePrevVsYear,
                ComparisonMode.LAST_3M to s.compareLast3M,
                ComparisonMode.LAST_6M to s.compareLast6M,
                ComparisonMode.LAST_12M to s.compareLast12M,
                ComparisonMode.CUSTOM_RANGE to s.compareCustomRange,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                modeOptions.forEach { (mode, label) ->
                    val isSel = comparisonMode == mode
                    Surface(
                        onClick = { comparisonMode = mode },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSel) extra.primarySoft else extra.subtleSurface,
                        border = BorderStroke(1.dp, if (isSel) extra.primary else extra.border.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("compare_mode_${mode.name}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            HisabText(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) extra.primary else extra.textPrimary,
                                fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = comparisonMode == ComparisonMode.CUSTOM_RANGE) {
                val dateFmt = remember(isBn, tz) {
                    SimpleDateFormat("d MMM yyyy", if (isBn) Locale.forLanguageTag("bn-BD") else Locale.US).apply {
                        timeZone = tz
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { pickingStartDate = true },
                        shape = RoundedCornerShape(12.dp),
                        color = extra.subtleSurface,
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.CalendarMonth, null, tint = extra.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            HisabText(
                                dateFmt.format(Date(customStartMs)),
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textPrimary,
                            )
                        }
                    }
                    Surface(
                        onClick = { pickingEndDate = true },
                        shape = RoundedCornerShape(12.dp),
                        color = extra.subtleSurface,
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.CalendarMonth, null, tint = extra.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            HisabText(
                                dateFmt.format(Date(customEndMs)),
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textPrimary,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportStatTile(
                    label = "${s.selectedPeriodLabel}: ${comparisonReport.current.label}",
                    value = MoneyMath.formatMoney(comparisonReport.current.expenseMinor, cur, bnDigits, privacyMasked = masked),
                    accent = extra.expense,
                    subtitle = "${s.income}: ${MoneyMath.formatMoney(comparisonReport.current.incomeMinor, cur, bnDigits, privacyMasked = masked)}",
                    modifier = Modifier.weight(1f),
                )
                ReportStatTile(
                    label = "${s.baselinePeriodLabel}: ${comparisonReport.baseline.label}",
                    value = MoneyMath.formatMoney(comparisonReport.baseline.expenseMinor, cur, bnDigits, privacyMasked = masked),
                    accent = extra.textSecondary,
                    subtitle = "${s.income}: ${MoneyMath.formatMoney(comparisonReport.baseline.incomeMinor, cur, bnDigits, privacyMasked = masked)}",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(10.dp))
            val pctLabel = MonthlyReportEngine.formatPercentX10(comparisonReport.expensePercentChangeX10, bnDigits)
            val diffFormatted = MoneyMath.formatMoney(
                comparisonReport.expenseDiffMinor,
                cur,
                bnDigits,
                showPlus = true,
                privacyMasked = masked,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = extra.subtleSurface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        HisabText(s.expense, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                        MoneyText(
                            text = diffFormatted,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (comparisonReport.expenseDiffMinor <= 0L) extra.income else extra.expense,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (pctLabel != null) {
                        HisabMetricBadge(
                            label = pctLabel,
                            tone = if (comparisonReport.expenseDiffMinor <= 0L) MetricTone.INCOME else MetricTone.EXPENSE,
                        )
                    } else {
                        HisabText(
                            s.noComparisonBaselineNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                        )
                    }
                }
            }

            if (comparisonReport.monthlyTrend.size >= 2) {
                Spacer(Modifier.height(12.dp))
                val trendMax = comparisonReport.monthlyTrend.maxOfOrNull { maxOf(it.incomeMinor, it.totalExpenseMinor) }?.coerceAtLeast(1L) ?: 1L
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    comparisonReport.monthlyTrend.forEach { rep ->
                        val ratio = (rep.totalExpenseMinor.toFloat() / trendMax.toFloat()).coerceIn(0.03f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                HisabText(
                                    FinancialPeriodEngine.formatMonthLabel(rep.year, rep.monthIndex, isBn),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textPrimary,
                                )
                                MoneyText(
                                    MoneyMath.formatMoney(rep.totalExpenseMinor, cur, bnDigits, privacyMasked = masked),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(extra.subtleSurface),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(extra.primary),
                                )
                            }
                        }
                    }
                }
            }

            if (comparisonReport.categoryDeltas.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                HisabText(s.categoryChangesTitle, style = MaterialTheme.typography.labelMedium, color = extra.textPrimary)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    comparisonReport.categoryDeltas.take(5).forEach { delta ->
                        val deltaPct = MonthlyReportEngine.formatPercentX10(delta.percentChangeX10, bnDigits)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(delta.colorHex)))
                                Spacer(Modifier.width(8.dp))
                                HisabText(
                                    delta.localizedName(isBn),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            MoneyText(
                                text = buildString {
                                    append(MoneyMath.formatMoney(delta.diffMinor, cur, bnDigits, showPlus = true, privacyMasked = masked))
                                    if (deltaPct != null) append(" ($deltaPct)")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (delta.diffMinor <= 0L) extra.income else extra.expense,
                            )
                        }
                    }
                }
            }
        }
    }

    // Custom date range pickers
    if (pickingStartDate) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = customStartMs)
        DatePickerDialog(
            onDismissRequest = { pickingStartDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let {
                        customStartMs = it
                        if (customEndMs < it) customEndMs = it
                    }
                    pickingStartDate = false
                }) { HisabText(s.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { pickingStartDate = false }) { HisabText(s.cancel) }
            },
        ) { DatePicker(state = dpState) }
    }
    if (pickingEndDate) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = customEndMs)
        DatePickerDialog(
            onDismissRequest = { pickingEndDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let {
                        customEndMs = maxOf(it, customStartMs)
                    }
                    pickingEndDate = false
                }) { HisabText(s.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { pickingEndDate = false }) { HisabText(s.cancel) }
            },
        ) { DatePicker(state = dpState) }
    }

    // Transaction drilldown modal for tapped day or category slice
    val target = drilldownTarget
    if (target != null) {
        val fmt = remember(isBn, tz) {
            SimpleDateFormat("d MMM, h:mm a", if (isBn) Locale.forLanguageTag("bn-BD") else Locale.US).apply {
                timeZone = tz
            }
        }
        val title = when (target) {
            is ReportDrilldownTarget.Day -> {
                val dStr = if (bnDigits) MoneyMath.toBanglaDigits("${target.point.dayOfMonth}") else "${target.point.dayOfMonth}"
                "${s.drilldownTransactionsTitle} · $dStr"
            }
            is ReportDrilldownTarget.Category -> "${target.slice.localizedName(isBn)} · ${s.drilldownTransactionsTitle}"
        }
        val txs = when (target) {
            is ReportDrilldownTarget.Day -> target.txs
            is ReportDrilldownTarget.Category -> target.txs
        }
        AlertDialog(
            onDismissRequest = { drilldownTarget = null },
            modifier = Modifier.testTag("report_drilldown_dialog"),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    IconButton(onClick = { drilldownTarget = null }) {
                        Icon(Icons.Outlined.Close, contentDescription = s.close)
                    }
                }
            },
            text = {
                if (txs.isEmpty()) {
                    HisabText(s.noMatchingTxInDrilldown, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        txs.take(12).forEach { tx ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    HisabText(
                                        tx.merchant.ifBlank { tx.description }.ifBlank { s.otherCategory },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    HisabText(
                                        fmt.format(Date(tx.txTimestampMillis)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.textSecondary,
                                    )
                                }
                                MoneyText(
                                    MoneyMath.formatMoney(tx.reportingAmountMinor, cur, bnDigits, privacyMasked = masked),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (tx.txType == "INCOME" || tx.txType == "REFUND") extra.income else extra.expense,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { drilldownTarget = null }) {
                    HisabText(s.close)
                }
            },
        )
    }
}

@Composable
private fun ReportStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val extra = LocalHisabExtraColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = extra.subtleSurface,
        border = BorderStroke(1.dp, extra.border.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            HisabText(label, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            MoneyText(value, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
            if (!subtitle.isNullOrBlank()) {
                HisabText(subtitle, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
