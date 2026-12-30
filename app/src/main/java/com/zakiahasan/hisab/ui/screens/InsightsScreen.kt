package com.zakiahasan.hisab.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.BrandedEmptyState
import com.zakiahasan.hisab.ui.components.EmptyStateKind
import com.zakiahasan.hisab.ui.components.HisabBudgetProgressBar
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabChartContainer
import com.zakiahasan.hisab.ui.components.HisabChartTableRow
import com.zakiahasan.hisab.ui.components.HisabInsightsSkeleton
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.ui.components.HisabToolBadge
import com.zakiahasan.hisab.ui.components.HisabMetricBadge
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabScrollablePillStrip
import com.zakiahasan.hisab.ui.components.HisabSkeletonHandoff
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.MetricTone
import com.zakiahasan.hisab.ui.components.MoneyText
import com.zakiahasan.hisab.ui.components.MonthlyReportHubSection
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.rememberPressScale
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalHisabModeDesignSystem
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class AnalyticsTimeframe(val daysBack: Int) {
    WEEK(7),
    MONTH(30),
    THREE_MONTHS(90),
    SIX_MONTHS(180),
    YEAR(365),
}

@Composable
fun InsightsScreen(
    state: HisabUiState,
    onExportCsv: suspend () -> String,
    onOpenSplitter: () -> Unit,
    onAddTransaction: () -> Unit = {},
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode
    val isBn = state.prefs.language == AppLanguage.BN
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val profileCfg = state.profileConfig
    val isProMode = profileCfg.profile == ExperienceProfile.PROFESSIONAL
    val isStudentMode = profileCfg.profile == ExperienceProfile.STUDENT
    var timeframe by remember(profileCfg.profile) {
        mutableStateOf(
            if (profileCfg.defaultOverviewRangeDays <= 7) AnalyticsTimeframe.WEEK else AnalyticsTimeframe.MONTH
        )
    }
    var selectedCatId by remember { mutableStateOf<String?>(null) }
    var selectedTrendIdx by remember { mutableStateOf<Int?>(null) }
    var catChartMode by remember { mutableIntStateOf(0) } // 0 = Donut, 1 = Sorted Bars

    val catsMap = remember(state.categories) { state.categories.associateBy { it.id } }

    val windowStartMillis = remember(timeframe) {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -timeframe.daysBack)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val prevWindowStartMillis = remember(timeframe, windowStartMillis) {
        windowStartMillis - timeframe.daysBack * 86_400_000L
    }

    val timeframeTxs = remember(state.transactions, windowStartMillis) {
        state.transactions.filter { it.txTimestampMillis >= windowStartMillis }
    }
    val prevTimeframeTxs = remember(state.transactions, prevWindowStartMillis, windowStartMillis) {
        state.transactions.filter { it.txTimestampMillis in prevWindowStartMillis until windowStartMillis }
    }

    val tfIncomeMinor = remember(timeframeTxs) {
        timeframeTxs.filter { it.txType in listOf("INCOME", "REFUND") }.sumOf { it.reportingAmountMinor }
    }
    val tfExpenseMinor = remember(timeframeTxs) {
        timeframeTxs.filter { it.txType == "EXPENSE" }.sumOf { it.reportingAmountMinor }
    }
    val prevExpenseMinor = remember(prevTimeframeTxs) {
        prevTimeframeTxs.filter { it.txType == "EXPENSE" }.sumOf { it.reportingAmountMinor }
    }

    val catTotals = remember(timeframeTxs, catsMap, isBn) {
        timeframeTxs
            .filter { it.txType == "EXPENSE" }
            .groupBy { it.categoryId ?: "cat_other_expense" }
            .map { (catId, list) ->
                val cat = catsMap[catId]
                val name = if (isBn) cat?.nameBn ?: s.otherCategory else cat?.nameEn ?: s.otherCategory
                val total = list.sumOf { it.reportingAmountMinor }
                val color = Color(cat?.colorHex ?: 0xFF607D69)
                Triple(catId, Triple(name, total, color), list.size)
            }
            .sortedByDescending { it.second.second }
    }

    val trendPoints = remember(timeframeTxs, windowStartMillis, timeframe) {
        val now = System.currentTimeMillis()
        val span = (now - windowStartMillis).coerceAtLeast(6L * 86_400_000L)
        val bucketMs = span / 6L
        val fmt = SimpleDateFormat("dd/MM", Locale.getDefault())
        (0..5).map { idx ->
            val start = windowStartMillis + idx * bucketMs
            val end = if (idx == 5) Long.MAX_VALUE else start + bucketMs
            val sum = timeframeTxs
                .filter { it.txType == "EXPENSE" && it.txTimestampMillis in start until end }
                .sumOf { it.reportingAmountMinor }
            fmt.format(start) to sum
        }
    }

    HisabSkeletonHandoff(
        isLoading = !state.ready,
        skeleton = { HisabInsightsSkeleton() },
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("insights_scroll_list"),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = 16.dp,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(mode.sectionGap),
    ) {
        // Header & Timeframe Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(
                        s.insightsPageTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = extra.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = RoundedCornerShape(mode.controlRadius),
                        color = mode.primaryAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, mode.primaryAccent.copy(alpha = 0.36f)),
                        modifier = Modifier.testTag("insights_mode_tag"),
                    ) {
                        HisabText(
                            text = when (profileCfg.profile) {
                                ExperienceProfile.STUDENT -> s.studentSimpleInsightsTag
                                ExperienceProfile.PROFESSIONAL -> s.proAnalyticsHeaderTag
                                ExperienceProfile.PERSONAL -> s.personalOverviewTag
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = mode.primaryAccent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
                HisabScrollablePillStrip(
                    options = listOf(
                        AnalyticsTimeframe.WEEK to s.timeframeWeek,
                        AnalyticsTimeframe.MONTH to s.timeframeMonth,
                        AnalyticsTimeframe.THREE_MONTHS to s.timeframe3M,
                        AnalyticsTimeframe.SIX_MONTHS to s.timeframe6M,
                        AnalyticsTimeframe.YEAR to s.timeframeYear,
                    ),
                    selected = timeframe,
                    onSelect = { tf ->
                        timeframe = tf
                        selectedCatId = null
                        selectedTrendIdx = null
                    },
                )
                if (isStudentMode) {
                    HisabText(
                        text = s.profileStudentCompactNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = mode.primaryAccent,
                    )
                }
            }
        }

        // Professional Mode: Crisp executive KPI summary grid
        if (isProMode && timeframeTxs.isNotEmpty()) {
            item(key = "pro_insights_kpi_grid") {
                val savingsRate = if (tfIncomeMinor > 0L) {
                    (((tfIncomeMinor - tfExpenseMinor) * 100L) / tfIncomeMinor).toInt().coerceIn(-999, 100)
                } else 0
                val dailyAvg = tfExpenseMinor / timeframe.daysBack.toLong().coerceAtLeast(1L)
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("pro_insights_kpi_strip"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PremiumCard(
                        contentPadding = 14.dp,
                        modifier = Modifier.weight(1f),
                    ) {
                        HisabText(s.proSavingsRateLabel, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        HisabText(
                            text = "${if (bnDigits) MoneyMath.toBanglaDigits("$savingsRate") else "$savingsRate"}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (savingsRate >= 15) extra.income else mode.secondaryAccent,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    PremiumCard(
                        contentPadding = 14.dp,
                        modifier = Modifier.weight(1f),
                    ) {
                        HisabText(s.proDailyRunRateLabel, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        MoneyText(
                            text = MoneyMath.formatMoney(dailyAvg, cur, bnDigits, privacyMasked = masked),
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.textPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        if (timeframeTxs.isEmpty()) {
            item {
                HisabCard {
                    BrandedEmptyState(
                        title = s.insufficientAnalyticsTitle,
                        body = s.insufficientAnalyticsBody,
                        kind = EmptyStateKind.INSUFFICIENT_ANALYTICS,
                        ctaLabel = s.addFirstTransaction,
                        onCtaClick = onAddTransaction,
                    )
                }
            }
        } else {
            // 1. Income vs Expense + Previous Period Delta (gradient bars + table toggle)
            item {
                val net = tfIncomeMinor - tfExpenseMinor
                val maxVal = maxOf(tfIncomeMinor, tfExpenseMinor, 1L).toFloat()
                val targetIncRatio = if (tfIncomeMinor > 0L) (tfIncomeMinor.toFloat() / maxVal).coerceIn(0.03f, 1f) else 0f
                val targetExpRatio = if (tfExpenseMinor > 0L) (tfExpenseMinor.toFloat() / maxVal).coerceIn(0.03f, 1f) else 0f
                val barReveal = remember { Animatable(if (reduced) 1f else 0f) }
                LaunchedEffect(timeframe, reduced) {
                    if (reduced) {
                        barReveal.snapTo(1f)
                    } else {
                        barReveal.snapTo(0.05f)
                        barReveal.animateTo(1f, HisabMotion.chartTween(reduced = false))
                    }
                }
                val animIncRatio by animateFloatAsState(
                    targetValue = targetIncRatio * barReveal.value,
                    animationSpec = HisabMotion.chartTween(reduced),
                    label = "inc_bar_ratio",
                )
                val animExpRatio by animateFloatAsState(
                    targetValue = targetExpRatio * barReveal.value,
                    animationSpec = HisabMotion.chartTween(reduced),
                    label = "exp_bar_ratio",
                )
                val netColor by animateColorAsState(
                    targetValue = if (net >= 0) extra.income else extra.expense,
                    animationSpec = HisabMotion.smallStateTween(reduced),
                    label = "insights_net_color",
                )

                val cashflowRows = listOf(
                    HisabChartTableRow(
                        label = s.income,
                        primaryValue = MoneyMath.formatMoney(tfIncomeMinor, cur, bnDigits, privacyMasked = masked),
                        accentColor = extra.income,
                    ),
                    HisabChartTableRow(
                        label = s.expense,
                        primaryValue = MoneyMath.formatMoney(tfExpenseMinor, cur, bnDigits, privacyMasked = masked),
                        accentColor = extra.expense,
                    ),
                    HisabChartTableRow(
                        label = s.netFlow,
                        primaryValue = MoneyMath.formatMoney(net, cur, bnDigits, showPlus = true, privacyMasked = masked),
                        accentColor = netColor,
                    ),
                )

                HisabStaggeredReveal(index = 0) {
                HisabChartContainer(
                    title = s.incomeVsExpense,
                    tableRows = cashflowRows,
                    toggleContentDescription = s.toggleTableView,
                    headerTrailing = {
                        if (prevExpenseMinor > 0L) {
                            val deltaPct = (((tfExpenseMinor - prevExpenseMinor) * 100L) / prevExpenseMinor).toInt()
                            val sign = if (deltaPct > 0) "+" else ""
                            HisabMetricBadge(
                                label = "$sign${if (bnDigits) MoneyMath.toBanglaDigits("$deltaPct") else "$deltaPct"}% ${s.vsPreviousPeriod}",
                                tone = if (deltaPct <= 0) MetricTone.INCOME else MetricTone.EXPENSE,
                            )
                        }
                    },
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                        val incW = if (animIncRatio > 0f) (animIncRatio * size.width).coerceAtLeast(10.dp.toPx()) else 0f
                        val expW = if (animExpRatio > 0f) (animExpRatio * size.width).coerceAtLeast(10.dp.toPx()) else 0f
                        val barCr = mode.chartBarCornerRadiusDp.dp.toPx()
                        drawRoundRect(
                            color = extra.subtleSurface,
                            topLeft = Offset(0f, 4.dp.toPx()),
                            size = Size(size.width, 18.dp.toPx()),
                            cornerRadius = CornerRadius(barCr, barCr),
                        )
                        if (incW > 0f) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(listOf(extra.income, mode.secondaryAccent)),
                                topLeft = Offset(0f, 4.dp.toPx()),
                                size = Size(incW, 18.dp.toPx()),
                                cornerRadius = CornerRadius(barCr, barCr),
                            )
                        }
                        drawRoundRect(
                            color = extra.subtleSurface,
                            topLeft = Offset(0f, 34.dp.toPx()),
                            size = Size(size.width, 18.dp.toPx()),
                            cornerRadius = CornerRadius(barCr, barCr),
                        )
                        if (expW > 0f) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(listOf(extra.expense, extra.expense.copy(alpha = 0.72f))),
                                topLeft = Offset(0f, 34.dp.toPx()),
                                size = Size(expW, 18.dp.toPx()),
                                cornerRadius = CornerRadius(barCr, barCr),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            HisabText(s.income, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                            MoneyText(MoneyMath.formatMoney(tfIncomeMinor, cur, bnDigits, privacyMasked = masked), color = extra.income, style = MaterialTheme.typography.titleSmall)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            HisabText(s.expense, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                            MoneyText(MoneyMath.formatMoney(tfExpenseMinor, cur, bnDigits, privacyMasked = masked), color = extra.expense, style = MaterialTheme.typography.titleSmall)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            HisabText(s.netFlow, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                            MoneyText(
                                MoneyMath.formatMoney(net, cur, bnDigits, showPlus = true, privacyMasked = masked),
                                color = netColor,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                }
            }

            // 2. Interactive Spending Trend Line + Y-Axis Scale + Animated Curve Draw + Table Toggle
            val maxBucket = trendPoints.maxOfOrNull { it.second } ?: 0L
            if (maxBucket > 0L) {
                item {
                    val lineColor = extra.primary
                    val fillTop = extra.secondary.copy(alpha = 0.28f)
                    val gridColor = extra.border.copy(alpha = 0.65f)
                    val activeIdx = selectedTrendIdx
                    val trendReveal = remember { Animatable(if (reduced) 1f else 0f) }
                    LaunchedEffect(timeframe, maxBucket, reduced) {
                        if (reduced) {
                            trendReveal.snapTo(1f)
                        } else {
                            trendReveal.snapTo(0.05f)
                            trendReveal.animateTo(1f, HisabMotion.chartTween(reduced = false))
                        }
                    }

                    val trendTableRows = remember(trendPoints, cur, bnDigits, masked) {
                        trendPoints.map { (lbl, amt) ->
                            HisabChartTableRow(
                                label = if (bnDigits) MoneyMath.toBanglaDigits(lbl) else lbl,
                                primaryValue = MoneyMath.formatMoney(amt, cur, bnDigits, privacyMasked = masked),
                                accentColor = extra.primary,
                            )
                        }
                    }

                    val activePulse = if (activeIdx != null && !reduced) {
                        val inf = rememberInfiniteTransition(label = "trend_active_pulse")
                        val r by inf.animateFloat(
                            initialValue = 8.5f,
                            targetValue = 13.5f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse,
                            ),
                            label = "trend_pulse_r",
                        )
                        r
                    } else 10f

                    HisabStaggeredReveal(index = 1) {
                    HisabChartContainer(
                        title = s.spendingTrend,
                        subtitle = null,
                        tableRows = trendTableRows,
                        toggleContentDescription = s.toggleTableView,
                        headerTrailing = {
                            AnimatedContent(
                                targetState = activeIdx?.takeIf { it in trendPoints.indices },
                                transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                                label = "trend_tooltip_anim",
                            ) { selIdx ->
                                if (selIdx != null) {
                                    val (lbl, amt) = trendPoints[selIdx]
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = extra.subtleSurface,
                                        border = BorderStroke(1.dp, extra.border),
                                        modifier = Modifier.testTag("trend_tooltip"),
                                    ) {
                                        MoneyText(
                                            text = "${if (bnDigits) MoneyMath.toBanglaDigits(lbl) else lbl}: ${MoneyMath.formatMoney(amt, cur, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extra.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(116.dp),
                        ) {
                            // Crisp Y-axis reference labels
                            Column(
                                modifier = Modifier.fillMaxHeight().padding(end = 8.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.End,
                            ) {
                                MoneyText(
                                    text = MoneyMath.formatMoney(maxBucket, cur, bnDigits, privacyMasked = masked),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                                MoneyText(
                                    text = MoneyMath.formatMoney(maxBucket / 2L, cur, bnDigits, privacyMasked = masked),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                                MoneyText(
                                    text = MoneyMath.formatMoney(0L, cur, bnDigits, privacyMasked = masked),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                            }
                            Canvas(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                val stepX = size.width / (trendPoints.size - 1).coerceAtLeast(1)
                                val padY = 10.dp.toPx()
                                val usableH = (size.height - padY * 2).coerceAtLeast(1f)

                                listOf(0f, 0.5f, 1f).forEach { g ->
                                    val y = padY + usableH * g
                                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                                }

                                val pts = trendPoints.mapIndexed { idx, (_, amt) ->
                                    val x = idx * stepX
                                    val y = padY + usableH * (1f - (amt.toFloat() / maxBucket.toFloat()).coerceIn(0f, 1f))
                                    Offset(x, y)
                                }
                                clipRect(right = size.width * trendReveal.value) {
                                    if (pts.size >= 2) {
                                        val linePath = Path().apply {
                                            moveTo(pts.first().x, pts.first().y)
                                            for (i in 1 until pts.size) {
                                                val prev = pts[i - 1]
                                                val curPt = pts[i]
                                                val midX = (prev.x + curPt.x) / 2f
                                                cubicTo(midX, prev.y, midX, curPt.y, curPt.x, curPt.y)
                                            }
                                        }
                                        val fillPath = Path().apply {
                                            addPath(linePath)
                                            lineTo(pts.last().x, padY + usableH)
                                            lineTo(pts.first().x, padY + usableH)
                                            close()
                                        }
                                        drawPath(
                                            path = fillPath,
                                            brush = Brush.verticalGradient(listOf(fillTop, Color.Transparent)),
                                        )
                                        drawPath(
                                            path = linePath,
                                            color = mode.primaryAccent,
                                            style = Stroke(width = mode.chartLineStrokeDp.dp.toPx(), cap = StrokeCap.Round),
                                        )
                                    }
                                    pts.forEachIndexed { idx, p ->
                                        val isSel = activeIdx == idx
                                        if (isSel) {
                                            drawCircle(
                                                color = extra.expense.copy(alpha = 0.24f),
                                                radius = activePulse.dp.toPx(),
                                                center = p,
                                            )
                                        }
                                        drawCircle(
                                            color = if (isSel) extra.expense else lineColor,
                                            radius = if (isSel) 5.5.dp.toPx() else 3.8.dp.toPx(),
                                            center = p,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            trendPoints.forEachIndexed { idx, (lbl, _) ->
                                val isSel = activeIdx == idx
                                val chipBg by animateColorAsState(
                                    targetValue = if (isSel) extra.primarySoft else Color.Transparent,
                                    animationSpec = HisabMotion.fastTween(reduced),
                                    label = "trend_chip_bg",
                                )
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(chipBg)
                                        .clickable { selectedTrendIdx = if (isSel) null else idx }
                                        .testTag("trend_point_$idx"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    HisabText(
                                        text = if (bnDigits) MoneyMath.toBanglaDigits(lbl) else lbl,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSel) extra.primary else extra.textSecondary,
                                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            }

            // 3. Category Breakdown Donut <-> Sorted Bar Comparison (auto-fallback to bars when > 6 categories)
            if (catTotals.isNotEmpty()) {
                item {
                    val total = catTotals.sumOf { it.second.second }.coerceAtLeast(1L).toFloat()
                    val forceComparisonBars = catTotals.size > 6
                    val showBarMode = forceComparisonBars || catChartMode == 1
                    val donutSweepReveal = remember { Animatable(if (reduced) 1f else 0f) }
                    LaunchedEffect(timeframe, catTotals.size, showBarMode, reduced) {
                        if (reduced) {
                            donutSweepReveal.snapTo(1f)
                        } else {
                            donutSweepReveal.snapTo(0.05f)
                            donutSweepReveal.animateTo(1f, HisabMotion.chartTween(reduced = false))
                        }
                    }
                    val animatedStrokes = catTotals.map { (catId, _, _) ->
                        val isSel = selectedCatId == catId
                        animateDpAsState(
                            targetValue = if (isSel) 20.dp else 14.dp,
                            animationSpec = HisabMotion.smallStateTween(reduced),
                            label = "donut_stroke_$catId",
                        ).value
                    }

                    val catTableRows = remember(catTotals, total, cur, bnDigits, masked) {
                        catTotals.map { (_, triple, _) ->
                            val (name, amt, color) = triple
                            val pct = ((amt * 100L) / total.toLong()).toInt()
                            val pctLabel = "${if (bnDigits) MoneyMath.toBanglaDigits("$pct") else "$pct"}%"
                            HisabChartTableRow(
                                label = name,
                                primaryValue = MoneyMath.formatMoney(amt, cur, bnDigits, privacyMasked = masked),
                                secondaryValue = pctLabel,
                                accentColor = color,
                            )
                        }
                    }

                    HisabStaggeredReveal(index = 2) {
                    HisabChartContainer(
                        title = if (showBarMode) s.categoryComparison else s.categoryBreakdown,
                        subtitle = if (forceComparisonBars) s.categoryBreakdown else null,
                        tableRows = catTableRows,
                        toggleContentDescription = s.toggleTableView,
                        headerTrailing = {
                            if (!forceComparisonBars) {
                                HisabPillGlideGroup(
                                    options = listOf(
                                        0 to s.donutView,
                                        1 to s.barView,
                                    ),
                                    selected = catChartMode,
                                    onSelect = { catChartMode = it },
                                    optionTestTags = mapOf(
                                        0 to "cat_chart_mode_donut",
                                        1 to "cat_chart_mode_bars",
                                    ),
                                    compact = true,
                                    modifier = Modifier.width(124.dp),
                                )
                            }
                        },
                    ) {
                        AnimatedContent(
                            targetState = showBarMode,
                            transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                            label = "cat_chart_mode_switch",
                        ) { barMode ->
                            if (barMode) {
                                val topCatMax = catTotals.maxOfOrNull { it.second.second }?.coerceAtLeast(1L) ?: 1L
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    catTotals.forEach { (catId, triple, _) ->
                                        val (name, amt, color) = triple
                                        val pct = ((amt * 100L) / total.toLong()).toInt()
                                        val ratio = (amt.toFloat() / topCatMax.toFloat()).coerceIn(0.04f, 1f) * donutSweepReveal.value
                                        val isSel = selectedCatId == catId
                                        val rowBg by animateColorAsState(
                                            targetValue = if (isSel) extra.primarySoft else extra.subtleSurface.copy(alpha = 0.55f),
                                            animationSpec = HisabMotion.smallStateTween(reduced),
                                            label = "cat_bar_row_bg",
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = rowBg,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSel) extra.primary.copy(alpha = 0.45f) else extra.border.copy(alpha = 0.6f),
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { selectedCatId = if (isSel) null else catId }
                                                .testTag("cat_breakdown_row_$catId"),
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
                                                        Spacer(Modifier.width(8.dp))
                                                        HisabText(
                                                            text = name,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = extra.textPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                    Spacer(Modifier.width(8.dp))
                                                    MoneyText(
                                                        text = "${MoneyMath.formatMoney(amt, cur, bnDigits, privacyMasked = masked)} (${if (bnDigits) MoneyMath.toBanglaDigits("$pct") else "$pct"}%)",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (isSel) extra.primary else extra.textPrimary,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(extra.surface),
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(ratio)
                                                            .fillMaxHeight()
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(
                                                                Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.72f))),
                                                            ),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(124.dp), contentAlignment = Alignment.Center) {
                                        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                                            var start = -90f
                                            catTotals.forEachIndexed { index, (_, triple, _) ->
                                                val sweep = (triple.second / total) * 360f * donutSweepReveal.value
                                                val strokeWidthDp = animatedStrokes.getOrElse(index) { 14.dp }
                                                drawArc(
                                                    color = triple.third,
                                                    startAngle = start,
                                                    sweepAngle = (sweep - 2f).coerceAtLeast(2f),
                                                    useCenter = false,
                                                    style = Stroke(width = strokeWidthDp.toPx(), cap = StrokeCap.Butt),
                                                )
                                                start += sweep
                                            }
                                        }
                                        MoneyText(
                                            text = MoneyMath.formatMoney(catTotals.sumOf { it.second.second }, cur, bnDigits, privacyMasked = masked),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extra.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        catTotals.take(6).forEach { (catId, triple, _) ->
                                            val (name, amt, color) = triple
                                            val pct = ((amt * 100L) / total.toLong()).toInt()
                                            val isSel = selectedCatId == catId
                                            val rowBg by animateColorAsState(
                                                targetValue = if (isSel) extra.primarySoft else Color.Transparent,
                                                animationSpec = HisabMotion.smallStateTween(reduced),
                                                label = "cat_row_bg",
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = rowBg,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { selectedCatId = if (isSel) null else catId }
                                                    .testTag("cat_breakdown_row_$catId"),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                                                        Spacer(Modifier.width(6.dp))
                                                        HisabText(
                                                            name,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = extra.textPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                    HisabText(
                                                        "${if (bnDigits) MoneyMath.toBanglaDigits("$pct") else "$pct"}%",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isSel) extra.primary else extra.textPrimary,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        val foundCat = selectedCatId?.let { chosenId -> catTotals.firstOrNull { it.first == chosenId } }
                        AnimatedVisibility(
                            visible = foundCat != null,
                            enter = HisabMotion.expandableEnter(reduced),
                            exit = HisabMotion.expandableExit(reduced),
                        ) {
                            foundCat?.let { found ->
                                Column {
                                    Spacer(Modifier.height(12.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = extra.subtleSurface,
                                        border = BorderStroke(1.dp, extra.border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("donut_selected_detail"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            HisabText("${found.second.first} (${found.third})", style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                                            MoneyText(
                                                MoneyMath.formatMoney(found.second.second, cur, bnDigits, privacyMasked = masked),
                                                color = extra.primary,
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }

            // 4. Budget Performance Bars (when budgets exist)
            if (state.budgets.isNotEmpty()) {
                item {
                    HisabCard {
                        HisabText(s.budgetPerformance, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            state.budgets.forEach { b ->
                                val spent = state.budgetSpentMap[b.id] ?: 0L
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        HisabText(b.name, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                                        MoneyText(
                                            text = "${MoneyMath.formatMoney(spent, cur, bnDigits, privacyMasked = masked)} / ${MoneyMath.formatMoney(b.limitMinor, cur, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extra.textSecondary,
                                        )
                                    }
                                    HisabBudgetProgressBar(
                                        spentMinor = spent,
                                        limitMinor = b.limitMinor,
                                        healthyLabel = s.budgetHealthy,
                                        approachingLabel = s.budgetApproaching,
                                        exceededLabel = s.budgetExceeded,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Account Distribution (animated progress bars + table toggle)
            val liquidAccounts = state.accounts.filter { !it.archived && it.accountType != "CREDIT_CARD" }
            val totalPositive = liquidAccounts.sumOf { (state.accountBalances[it.id] ?: 0L).coerceAtLeast(0L) }
            if (liquidAccounts.isNotEmpty() && totalPositive > 0L) {
                item {
                    val accRows = remember(liquidAccounts, state.accountBalances, totalPositive, bnDigits, masked) {
                        liquidAccounts.map { acc ->
                            val bal = (state.accountBalances[acc.id] ?: 0L).coerceAtLeast(0L)
                            val pct = ((bal * 100L) / totalPositive).toInt()
                            HisabChartTableRow(
                                label = acc.name,
                                primaryValue = MoneyMath.formatMoney(bal, acc.currency, bnDigits, privacyMasked = masked),
                                secondaryValue = "${if (bnDigits) MoneyMath.toBanglaDigits("$pct") else "$pct"}%",
                                accentColor = extra.primary,
                            )
                        }
                    }
                    HisabChartContainer(
                        title = s.accountDistribution,
                        tableRows = accRows,
                        toggleContentDescription = s.toggleTableView,
                    ) {
                        liquidAccounts.forEach { acc ->
                            val bal = (state.accountBalances[acc.id] ?: 0L).coerceAtLeast(0L)
                            val targetRatio = (bal.toFloat() / totalPositive.toFloat()).coerceIn(0f, 1f)
                            val animatedRatio by animateFloatAsState(
                                targetValue = targetRatio,
                                animationSpec = HisabMotion.chartTween(reduced),
                                label = "acc_dist_${acc.id}",
                            )
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    HisabText(acc.name, style = MaterialTheme.typography.bodySmall, color = extra.textPrimary)
                                    MoneyText(
                                        MoneyMath.formatMoney(bal, acc.currency, bnDigits, privacyMasked = masked),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { animatedRatio },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = extra.primary,
                                    trackColor = extra.subtleSurface,
                                )
                            }
                        }
                    }
                }
            }

            // 6. Cash-Flow Forecast (30d) — only when real data exists
            item {
                val estBills = state.annualRecurringMinor / 12L
                val estEndBalance = state.liquidBalanceMinor + state.monthIncomeMinor - estBills - state.monthExpenseMinor
                HisabCard {
                    HisabText(s.cashFlowForecast, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HisabText("${s.confirmed}: ${s.liquidBalance}", style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                        MoneyText(MoneyMath.formatMoney(state.liquidBalanceMinor, cur, bnDigits, privacyMasked = masked), style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HisabText("${s.estimated}: ${s.upcomingBills}", style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                        MoneyText(MoneyMath.formatMoney(estBills, cur, bnDigits, privacyMasked = masked), style = MaterialTheme.typography.bodySmall, color = extra.expense)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HisabText("${s.estimated}: ${s.totalBalance}", style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                        MoneyText(MoneyMath.formatMoney(estEndBalance, cur, bnDigits, privacyMasked = masked), style = MaterialTheme.typography.titleSmall, color = extra.primary)
                    }
                }
            }
        }

        if (state.transactions.isNotEmpty() || state.monthlySnapshots.isNotEmpty()) {
            item {
                MonthlyReportHubSection(state = state)
            }
        }

        // 7. Tools: Statement Export & Shared Splitter
        item {
            HisabCard {
                HisabText(s.reportBuilder, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                Spacer(Modifier.height(12.dp))
                HisabPrimaryButton(
                    text = s.exportStatement,
                    icon = Icons.Outlined.Share,
                    onClick = {
                        scope.launch {
                            val csv = onExportCsv()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, s.emailSubjectStatement)
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, s.exportStatement))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                val (splitInteraction, splitScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
                Surface(
                    onClick = onOpenSplitter,
                    interactionSource = splitInteraction,
                    shape = RoundedCornerShape(14.dp),
                    color = extra.subtleSurface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(splitScale)
                        .testTag("open_splitter_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            HisabToolBadge(
                                iconRes = R.drawable.ic_tool_splitter,
                                iconTint = extra.primary,
                                iconBg = extra.primarySoft,
                                size = 40.dp,
                                contentDescription = s.sharedSettlement,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                HisabText(s.sharedSettlement, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                                HisabText(s.sharedSettlementSubtitle, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                            }
                        }
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, s.openSplitter, tint = extra.primary)
                    }
                }
            }
        }
    }
    }
}
