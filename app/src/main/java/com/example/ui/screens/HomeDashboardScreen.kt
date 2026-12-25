package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.MoneyMath
import com.example.data.local.TransactionEntity
import com.example.i18n.AppLanguage
import com.example.ui.HisabUiState
import com.example.ui.components.BrandedEmptyState
import com.example.ui.components.EmptyStateKind
import com.example.ui.components.HisabBudgetProgressBar
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabIconActionButton
import com.example.ui.components.HisabSectionHeader
import com.example.ui.components.HisabText
import com.example.ui.components.MoneyText
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.accountIconFor
import com.example.ui.components.rememberPressScale
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class HomeAlert(
    val title: String,
    val detail: String,
    val isUrgent: Boolean,
)

@Composable
fun HomeDashboardScreen(
    state: HisabUiState,
    onTogglePrivacy: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickAdd: (txType: String, openVoice: Boolean, openReceipt: Boolean) -> Unit,
    onOpenLedger: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenAccounts: () -> Unit = {},
    onEditTransaction: (TransactionEntity) -> Unit,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode
    val isBn = state.prefs.language == AppLanguage.BN

    var showSafeDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val heroReveal = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(reduced) {
        if (reduced) {
            heroReveal.snapTo(1f)
        } else if (heroReveal.value < 1f) {
            heroReveal.animateTo(1f, HisabMotion.enterTween(HisabMotion.ENTRANCE_MS, reduced = false))
        }
    }

    val catsMap = remember(state.categories) { state.categories.associateBy { it.id } }
    val accMap = remember(state.accounts) { state.accounts.associateBy { it.id } }

    val greeting = remember(s) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> s.greetingMorning
            hour < 17 -> s.greetingAfternoon
            else -> s.greetingEvening
        }
    }

    val alerts = remember(state.budgets, state.budgetSpentMap, state.bills, cur, bnDigits, masked) {
        val list = mutableListOf<HomeAlert>()
        state.budgets.forEach { b ->
            val spent = state.budgetSpentMap[b.id] ?: 0L
            if (b.limitMinor > 0L) {
                val pct = ((spent * 100L) / b.limitMinor).toInt()
                if (pct >= 100) {
                    list.add(
                        HomeAlert(
                            title = "${b.name}: ${s.budgetExceeded}",
                            detail = "${MoneyMath.formatMoney(spent, cur, bnDigits, privacyMasked = masked)} / ${MoneyMath.formatMoney(b.limitMinor, cur, bnDigits, privacyMasked = masked)}",
                            isUrgent = true,
                        )
                    )
                } else if (pct >= 75) {
                    list.add(
                        HomeAlert(
                            title = "${b.name}: ${s.budgetApproaching}",
                            detail = "${if (bnDigits) MoneyMath.toBanglaDigits("$pct") else "$pct"}%",
                            isUrgent = false,
                        )
                    )
                }
            }
        }
        val now = System.currentTimeMillis()
        val threeDays = 3L * 24 * 60 * 60 * 1000
        state.bills.filter { it.active && it.nextDueMillis <= now + threeDays }.forEach { bill ->
            val overdue = bill.nextDueMillis < now
            list.add(
                HomeAlert(
                    title = if (overdue) "${bill.title} (${s.overdue})" else "${bill.title} (${s.upcomingBills})",
                    detail = MoneyMath.formatMoney(bill.amountMinor, bill.currency, bnDigits, privacyMasked = masked),
                    isUrgent = overdue,
                )
            )
        }
        list
    }

    val weeklySeries = remember(state.transactions) {
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val buckets = Array(7) { 0L }
        val labels = Array(7) { "" }
        for (i in 0..6) {
            val c = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i - 6) }
            labels[i] = dayFmt.format(c.time).take(2)
        }
        val startMs = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -6) }.timeInMillis
        val endMs = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
        for (tx in state.transactions) {
            if (tx.txType == "EXPENSE" && tx.txTimestampMillis in startMs until endMs) {
                val idx = ((tx.txTimestampMillis - startMs) / (24L * 60 * 60 * 1000)).toInt().coerceIn(0, 6)
                buckets[idx] += tx.reportingAmountMinor
            }
        }
        labels.toList().zip(buckets.toList())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("home_scroll_list"),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = 16.dp,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Clean Editorial Header (no crowded badge cluster)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = greeting,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HisabText(
                            text = s.appTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = extra.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (state.currentUser != null) extra.income else extra.textSecondary.copy(alpha = 0.45f))
                                .clickable(onClick = onOpenSettings),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        HisabIconActionButton(
                            icon = Icons.Outlined.Notifications,
                            contentDescription = s.notificationsTitle,
                            onClick = { showNotificationsDialog = true },
                            tint = extra.textPrimary,
                            modifier = Modifier.testTag("notifications_button"),
                        )
                        if (alerts.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .clip(CircleShape)
                                    .background(if (alerts.any { it.isUrgent }) extra.expense else extra.warning),
                            )
                        }
                    }
                    HisabIconActionButton(
                        icon = if (masked) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = s.privacyMode,
                        onClick = onTogglePrivacy,
                        tint = extra.textPrimary,
                        modifier = Modifier.testTag("toggle_privacy_button"),
                    )
                }
            }
        }

        // 2. Restrained Editorial Balance Overview (no garish blue gradient or studio watermark)
        item {
            val netFlow = state.monthIncomeMinor - state.monthExpenseMinor
            val netColor by animateColorAsState(
                targetValue = if (netFlow >= 0) extra.income else extra.expense,
                animationSpec = HisabMotion.smallStateTween(reduced),
                label = "net_flow_color",
            )
            val (safeInteraction, safeScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)

            HisabCard(
                elevated = false,
                contentPadding = 20.dp,
                modifier = Modifier.graphicsLayer {
                    alpha = heroReveal.value
                    translationY = (1f - heroReveal.value) * 14f
                },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        HisabText(
                            text = s.totalBalance,
                            style = MaterialTheme.typography.titleSmall,
                            color = extra.textSecondary,
                        )
                        HisabText(
                            text = s.combinedContext,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary.copy(alpha = 0.8f),
                        )
                    }
                    Surface(
                        onClick = { showSafeDialog = true },
                        interactionSource = safeInteraction,
                        shape = RoundedCornerShape(10.dp),
                        color = extra.primarySoft,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .scale(safeScale)
                            .testTag("safe_to_spend_pill"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MoneyText(
                                text = "${MoneyMath.formatMoney(state.safeToSpend.safePerDayMinor, cur, bnDigits, privacyMasked = masked)}/d",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = s.safeToSpendTitle,
                                tint = extra.primary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                MoneyText(
                    text = MoneyMath.formatMoney(
                        state.liquidBalanceMinor,
                        cur,
                        bnDigits,
                        privacyMasked = masked,
                    ),
                    color = extra.textPrimary,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = extra.border.copy(alpha = 0.65f))
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    EditorialMetricItem(
                        label = s.income,
                        value = MoneyMath.formatMoney(state.monthIncomeMinor, cur, bnDigits, privacyMasked = masked),
                        color = extra.income,
                        modifier = Modifier.weight(1f),
                    )
                    EditorialMetricItem(
                        label = s.expense,
                        value = MoneyMath.formatMoney(state.monthExpenseMinor, cur, bnDigits, privacyMasked = masked),
                        color = extra.expense,
                        modifier = Modifier.weight(1f),
                    )
                    EditorialMetricItem(
                        label = s.netFlow,
                        value = MoneyMath.formatMoney(netFlow, cur, bnDigits, showPlus = true, privacyMasked = masked),
                        color = netColor,
                        modifier = Modifier.weight(1f),
                        alignEnd = true,
                    )
                }
            }
        }

        // 3. Generously Spaced Quick Actions (3 primary + 2 secondary tools — never squeezed at 360dp)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PrimaryQuickPill(
                        label = s.quickExpense,
                        icon = Icons.Outlined.ArrowUpward,
                        ink = extra.expense,
                        bg = extra.expenseSoft,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_expense_btn",
                    ) { onQuickAdd("EXPENSE", false, false) }

                    PrimaryQuickPill(
                        label = s.quickIncome,
                        icon = Icons.Outlined.ArrowDownward,
                        ink = extra.income,
                        bg = extra.incomeSoft,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_income_btn",
                    ) { onQuickAdd("INCOME", false, false) }

                    PrimaryQuickPill(
                        label = s.quickTransfer,
                        icon = Icons.AutoMirrored.Outlined.CompareArrows,
                        ink = extra.primary,
                        bg = extra.primarySoft,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_transfer_btn",
                    ) { onQuickAdd("TRANSFER", false, false) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryQuickPill(
                        label = s.quickScan,
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_receipt_btn",
                    ) { onQuickAdd("EXPENSE", false, true) }

                    SecondaryQuickPill(
                        label = s.quickVoice,
                        icon = Icons.Outlined.Mic,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_voice_btn",
                    ) { onQuickAdd("EXPENSE", true, false) }
                }
            }
        }

        // 4. Accounts Overview Strip (clean horizontal summary)
        if (state.accounts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HisabSectionHeader(
                        title = s.accountsTitle,
                        actionLabel = s.seeAll,
                        onActionClick = onOpenAccounts,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.accounts.filter { !it.archived }, key = { it.id }) { acc ->
                            val bal = state.accountBalances[acc.id] ?: 0L
                            val isCard = acc.accountType == "CREDIT_CARD"
                            val (accInteraction, accScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
                            Surface(
                                onClick = onOpenAccounts,
                                interactionSource = accInteraction,
                                shape = RoundedCornerShape(16.dp),
                                color = extra.surface,
                                border = if (extra.isDark) null else BorderStroke(1.dp, extra.border),
                                modifier = Modifier
                                    .width(152.dp)
                                    .animateItem()
                                    .scale(accScale),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(extra.primarySoft),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                accountIconFor(acc.accountType),
                                                contentDescription = acc.name,
                                                tint = extra.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        HisabText(
                                            text = acc.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = extra.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    MoneyText(
                                        text = MoneyMath.formatMoney(bal, acc.currency, bnDigits, privacyMasked = masked),
                                        color = if (isCard && bal < 0L) extra.expense else extra.textPrimary,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Honest 7-Day Spending Snapshot (ONLY shown when real spending exists — never draws empty gray bars)
        val totalWeekMinor = weeklySeries.sumOf { it.second }
        val overallBudget = state.budgets.firstOrNull { it.categoryId == null } ?: state.budgets.firstOrNull()
        if (totalWeekMinor > 0L || overallBudget != null) {
            item {
                HisabCard {
                    if (totalWeekMinor > 0L) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                HisabText(s.weeklyChartTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                HisabText(s.spendingOverview, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                            }
                            MoneyText(
                                text = MoneyMath.formatMoney(totalWeekMinor, cur, bnDigits, privacyMasked = masked),
                                color = extra.expense,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        val maxDay = weeklySeries.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L
                        val primaryBar = extra.primary
                        val todayBar = extra.expense
                        val baselineColor = extra.border
                        val barReveal = remember { Animatable(if (reduced) 1f else 0f) }
                        LaunchedEffect(totalWeekMinor, reduced) {
                            if (reduced) {
                                barReveal.snapTo(1f)
                            } else {
                                barReveal.snapTo(0.05f)
                                barReveal.animateTo(1f, HisabMotion.chartTween(reduced = false))
                            }
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp),
                        ) {
                            val count = weeklySeries.size
                            val slotW = size.width / count
                            val barW = (slotW * 0.44f).coerceAtMost(22.dp.toPx())
                            drawLine(
                                color = baselineColor,
                                start = Offset(0f, size.height),
                                end = Offset(size.width, size.height),
                                strokeWidth = 1.dp.toPx(),
                            )
                            weeklySeries.forEachIndexed { idx, (_, amt) ->
                                if (amt > 0L) {
                                    val left = idx * slotW + (slotW - barW) / 2f
                                    val ratio = (amt.toFloat() / maxDay.toFloat()).coerceIn(0.08f, 1f)
                                    val h = size.height * ratio * barReveal.value
                                    drawRoundRect(
                                        color = if (idx == count - 1) todayBar else primaryBar,
                                        topLeft = Offset(left, size.height - h),
                                        size = Size(barW, h),
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weeklySeries.forEachIndexed { idx, (label, _) ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    HisabText(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx == weeklySeries.lastIndex) extra.textPrimary else extra.textSecondary,
                                        fontWeight = if (idx == weeklySeries.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }

                    if (overallBudget != null) {
                        if (totalWeekMinor > 0L) {
                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = extra.border.copy(alpha = 0.6f))
                            Spacer(Modifier.height(14.dp))
                        }
                        val spent = state.budgetSpentMap[overallBudget.id] ?: 0L
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenBudgets),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HisabText(overallBudget.name, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                            MoneyText(
                                text = "${MoneyMath.formatMoney(spent, cur, bnDigits, privacyMasked = masked)} / ${MoneyMath.formatMoney(overallBudget.limitMinor, cur, bnDigits, privacyMasked = masked)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textSecondary,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        HisabBudgetProgressBar(
                            spentMinor = spent,
                            limitMinor = overallBudget.limitMinor,
                            healthyLabel = s.budgetHealthy,
                            approachingLabel = s.budgetApproaching,
                            exceededLabel = s.budgetExceeded,
                        )
                    }
                }
            }
        }

        // 6. Explainable Smart Insight (single concise callout when applicable)
        if (state.insights.isNotEmpty()) {
            item {
                val topInsight = state.insights.first()
                HisabCard(
                    containerColor = if (topInsight.isWarning) extra.warningSoft else extra.surface,
                    borderColor = if (topInsight.isWarning) extra.warning.copy(alpha = 0.45f) else null,
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (topInsight.isWarning) extra.warning.copy(alpha = 0.2f) else extra.primarySoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (topInsight.isWarning) Icons.Outlined.WarningAmber else Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = if (topInsight.isWarning) extra.warning else extra.primary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            HisabText(
                                text = if (isBn) topInsight.titleBn else topInsight.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = extra.textPrimary,
                            )
                            Spacer(Modifier.height(2.dp))
                            HisabText(
                                text = if (isBn) topInsight.detailBn else topInsight.detailEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        // 7. Recent Transactions — clean grouped editorial surface
        item {
            HisabSectionHeader(
                title = s.recentTransactions,
                actionLabel = if (state.transactions.isNotEmpty()) s.seeAll else null,
                onActionClick = onOpenLedger,
            )
        }

        if (state.transactions.isEmpty()) {
            item {
                HisabCard {
                    BrandedEmptyState(
                        title = s.noTransactionsTitle,
                        body = s.noTransactionsBody,
                        kind = EmptyStateKind.NO_TRANSACTIONS,
                        ctaLabel = s.addFirstTransaction,
                        onCtaClick = { onQuickAdd("EXPENSE", false, false) },
                    )
                }
            }
        } else {
            item {
                val recent = state.transactions.take(5)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = extra.surface,
                    border = if (extra.isDark) null else BorderStroke(1.dp, extra.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(HisabMotion.intSizeTween(reduced)),
                ) {
                    Column {
                        recent.forEachIndexed { idx, tx ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = extra.border.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                            TransactionRowCard(
                                tx = tx,
                                category = catsMap[tx.categoryId],
                                accountName = accMap[tx.accountId]?.name ?: tx.accountId,
                                toAccountName = tx.toAccountId?.let { accMap[it]?.name },
                                isBangla = isBn,
                                useBanglaDigits = bnDigits,
                                privacyMasked = masked,
                                onClick = { onEditTransaction(tx) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSafeDialog) {
        val bd = state.safeToSpend
        AlertDialog(
            onDismissRequest = { showSafeDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.safeToSpendTitle, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BreakdownRow(s.liquidBalance, MoneyMath.formatMoney(bd.liquidBalanceMinor, cur, bnDigits, privacyMasked = masked))
                    BreakdownRow("− ${s.committedBills}", MoneyMath.formatMoney(bd.upcomingBillsMinor, cur, bnDigits, privacyMasked = masked))
                    BreakdownRow("− ${s.savingsReserved}", MoneyMath.formatMoney(bd.savingsReserveMinor, cur, bnDigits, privacyMasked = masked))
                    bd.remainingBudgetMinor?.let { rem ->
                        BreakdownRow(s.remaining, MoneyMath.formatMoney(rem, cur, bnDigits, privacyMasked = masked))
                    }
                    BreakdownRow("÷ ${s.daysLeft}", if (bnDigits) MoneyMath.toBanglaDigits("${bd.daysRemaining}") else "${bd.daysRemaining}")
                    Spacer(Modifier.height(4.dp))
                    HisabText(
                        text = s.safeToSpendDisclaimer,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSafeDialog = false }) {
                    HisabText(s.close, style = MaterialTheme.typography.labelLarge, color = extra.primary)
                }
            },
        )
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.notificationsTitle, style = MaterialTheme.typography.titleLarge) },
            text = {
                if (alerts.isEmpty()) {
                    HisabText(s.noNotifications, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        alerts.forEach { alert ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (alert.isUrgent) extra.expenseSoft else extra.warningSoft,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    HisabText(
                                        alert.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (alert.isUrgent) extra.expense else extra.warning,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    HisabText(alert.detail, style = MaterialTheme.typography.bodySmall, color = extra.textPrimary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    HisabText(s.close, style = MaterialTheme.typography.labelLarge, color = extra.primary)
                }
            },
        )
    }
}

@Composable
private fun EditorialMetricItem(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false,
) {
    val extra = LocalHisabExtraColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
    ) {
        HisabText(
            text = label,
            color = extra.textSecondary,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        MoneyText(
            text = value,
            color = color,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PrimaryQuickPill(
    label: String,
    icon: ImageVector,
    ink: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_BUTTON)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        color = extra.surface,
        border = if (extra.isDark) null else BorderStroke(1.dp, extra.border),
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .scale(scale)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(6.dp))
            HisabText(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = extra.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SecondaryQuickPill(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_BUTTON)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(14.dp),
        color = extra.subtleSurface,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .scale(scale)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = extra.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            HisabText(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = extra.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        HisabText(label, style = MaterialTheme.typography.bodyMedium)
        MoneyText(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
