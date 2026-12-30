package com.zakiahasan.hisab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.zakiahasan.hisab.core.BudgetAnalyticsEngine
import com.zakiahasan.hisab.core.BudgetMetrics
import com.zakiahasan.hisab.core.BudgetTrackStatus
import com.zakiahasan.hisab.core.ConfidenceLevel
import com.zakiahasan.hisab.core.ExceedRiskLevel
import com.zakiahasan.hisab.core.FinancialPeriodEngine
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.remote.BudgetAiUiState
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.BrandedEmptyState
import com.zakiahasan.hisab.ui.components.EmptyStateKind
import com.zakiahasan.hisab.ui.components.HisabBudgetProgressBar
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.ui.components.HisabAccountBadge
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabToolBadge
import androidx.compose.material.icons.outlined.NotificationsActive
import com.zakiahasan.hisab.companion.CompanionEngine
import com.zakiahasan.hisab.notifications.NotificationConstants
import com.zakiahasan.hisab.ui.components.CompanionBannerCard
import com.zakiahasan.hisab.ui.components.FriendReminderDialog
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabLiquidHeartButton
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabSegmentedSelector
import com.zakiahasan.hisab.ui.components.HisabTertiaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.DueUrgency
import com.zakiahasan.hisab.ui.components.HisabDueCalculator
import com.zakiahasan.hisab.ui.components.HisabSquashIconToggle
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabToggleSwitch
import com.zakiahasan.hisab.ui.components.HoldToConfirmButton
import com.zakiahasan.hisab.ui.components.MoneyText
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.velocityTilt
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PlanHubScreen(
    state: HisabUiState,
    initialTab: Int = 0,
    onBack: () -> Unit = {},
    onToggleZeroBased: (Boolean) -> Unit,
    onSaveBudget: (BudgetEntity) -> Unit,
    onDeleteBudget: (String) -> Unit,
    onAnalyzeBudgets: () -> Unit = {},
    onSaveBill: (RecurringBillEntity) -> Unit,
    onMarkBillPaid: (RecurringBillEntity) -> Unit,
    onDeleteBill: (String) -> Unit,
    onSaveDebt: (DebtEntity) -> Unit,
    onRepayDebt: (DebtEntity, Long, String) -> Unit,
    onDeleteDebt: (String) -> Unit,
    onSaveGoal: (SavingsGoalEntity) -> Unit,
    onAdjustGoal: (SavingsGoalEntity, Long) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onToggleFavorite: (String) -> Unit = {},
    onCompanionDisplayed: (messageId: String, topicName: String) -> Unit = { _, _ -> },
    onSendFriendReminder: (
        targetUid: String?,
        targetName: String,
        contextType: String,
        refEntityId: String,
        presetId: String,
        messageText: String,
        deepLinkRoute: String,
    ) -> Unit = { _, _, _, _, _, _, _ -> },
) {
    BackHandler(onBack = onBack)

    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode
    val isBn = state.prefs.language == AppLanguage.BN
    val activeTz = remember(state.timeZoneId) { TimeZone.getTimeZone(state.timeZoneId) }
    val planDateFmt = remember(state.timeZoneId) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).apply { timeZone = activeTz }
    }

    var tabIndex by remember(initialTab) { mutableIntStateOf(initialTab) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }
    var budgetDetailTarget by remember { mutableStateOf<BudgetMetrics?>(null) }
    var showBillDialog by remember { mutableStateOf(false) }
    var showDebtDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var repayTarget by remember { mutableStateOf<DebtEntity?>(null) }
    var reminderDebtTarget by remember { mutableStateOf<DebtEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("plan_hub_screen"),
    ) {
        Column(
            modifier = Modifier.padding(
                start = HisabSpacing.screenHorizontal,
                end = HisabSpacing.screenHorizontal,
                top = 12.dp,
                bottom = 12.dp,
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HisabIconActionButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = s.back,
                    onClick = onBack,
                    tint = extra.textPrimary,
                    modifier = Modifier.testTag("plan_back_button"),
                )
                Spacer(Modifier.width(4.dp))
                HisabText(
                    text = s.navPlan,
                    style = MaterialTheme.typography.headlineMedium,
                    color = extra.textPrimary,
                )
            }
            Spacer(Modifier.height(12.dp))
            HisabSegmentedSelector(
                options = listOf(
                    0 to s.tabBudgets,
                    1 to s.tabBills,
                    2 to s.tabDebts,
                    3 to s.tabGoals,
                ),
                selected = tabIndex,
                onSelect = { tabIndex = it },
            )
        }

        AnimatedContent(
            targetState = tabIndex,
            transitionSpec = {
                HisabMotion.tabDirectionalTransition(
                    forward = targetState >= initialState,
                    reduced = reduced,
                )
            },
            label = "plan_tab_transition",
            modifier = Modifier.weight(1f),
        ) { activeTab ->
            when (activeTab) {
                0 -> {
                    val totalLimit = state.budgets.sumOf { it.limitMinor }
                    val totalSpent = state.budgets.sumOf { state.budgetSpentMap[it.id] ?: 0L }
                    val daysLeftText = if (bnDigits) {
                        MoneyMath.toBanglaDigits("${state.safeToSpend.daysRemaining}")
                    } else {
                        "${state.safeToSpend.daysRemaining}"
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = HisabSpacing.screenHorizontal,
                            end = HisabSpacing.screenHorizontal,
                            top = 4.dp,
                            bottom = 48.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item {
                            val budgetTopic = remember(state.budgets, state.transactions, state.clockNowMillis, activeTz) {
                                CompanionEngine.topicForBudgets(state.budgets, state.transactions, state.clockNowMillis, activeTz)
                            }
                            CompanionBannerCard(
                                topic = budgetTopic,
                                isBangla = isBn,
                                historyJson = state.prefs.companionHistoryJson,
                                strings = s,
                                onMessageDisplayed = onCompanionDisplayed,
                                profile = state.prefs.experienceProfile,
                            )
                        }
                        item {
                            HisabStaggeredReveal(index = 0) {
                                PremiumCard(contentPadding = 18.dp, modifier = Modifier.velocityTilt(maxDegrees = 3.5f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            HisabText(
                                                text = s.adjustedSafeToSpendLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.textSecondary,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            MoneyText(
                                                text = "${MoneyMath.formatMoney(state.safeToSpend.adjustedSafePerDayMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                                                color = extra.primary,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            HisabText(
                                                text = "${s.basicSafeToSpendLabel}: ${MoneyMath.formatMoney(state.safeToSpend.basicSafePerDayMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.textSecondary,
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            HisabText(
                                                text = "${s.remaining} · $daysLeftText ${s.daysLeft}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.textSecondary,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            val remAll = totalLimit - totalSpent
                                            MoneyText(
                                                text = MoneyMath.formatMoney(remAll, cur, bnDigits, privacyMasked = masked),
                                                color = if (remAll < 0L) extra.expense else extra.income,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            HisabText(
                                                text = s.formatBudgetCycleDay(state.prefs.budgetCycleStartDay, bnDigits),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.textSecondary,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    HorizontalDivider(color = extra.border.copy(alpha = 0.6f))
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        HisabText(
                                            text = s.zeroBasedMode,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = extra.textPrimary,
                                        )
                                        HisabToggleSwitch(
                                            checked = state.prefs.zeroBasedBudgeting,
                                            onCheckedChange = onToggleZeroBased,
                                        )
                                    }
                                    AnimatedVisibility(
                                        visible = state.prefs.zeroBasedBudgeting,
                                        enter = HisabMotion.expandableEnter(reduced),
                                        exit = HisabMotion.expandableExit(reduced),
                                    ) {
                                        val assigned = state.budgets.sumOf { it.assignedMinor.takeIf { v -> v > 0 } ?: it.limitMinor }
                                        val unassigned = state.monthIncomeMinor - assigned
                                        Column {
                                            Spacer(Modifier.height(8.dp))
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                HisabText(s.assigned, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                                                MoneyText(
                                                    MoneyMath.formatMoney(assigned, cur, bnDigits, privacyMasked = masked),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = extra.textPrimary,
                                                )
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                HisabText(s.unassigned, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                                                MoneyText(
                                                    MoneyMath.formatMoney(unassigned, cur, bnDigits, privacyMasked = masked),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (unassigned < 0) extra.expense else extra.income,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            HisabPrimaryButton(
                                text = s.addBudget,
                                icon = Icons.Outlined.Add,
                                onClick = {
                                    editingBudget = null
                                    showBudgetDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        if (state.budgets.isEmpty()) {
                            item {
                                HisabCard {
                                    BrandedEmptyState(
                                        title = s.noBudgetsTitle,
                                        body = s.noBudgetsBody,
                                        kind = EmptyStateKind.NO_BUDGETS,
                                        ctaLabel = s.addBudget,
                                        onCtaClick = {
                                            editingBudget = null
                                            showBudgetDialog = true
                                        },
                                    )
                                }
                            }
                        } else {
                            items(state.budgets, key = { it.id }) { b ->
                                val metrics = state.budgetMetricsMap[b.id] ?: run {
                                    val computed = BudgetAnalyticsEngine.computeBudgetMetrics(
                                        budget = b,
                                        transactions = state.transactions,
                                        bills = state.bills,
                                        paydayStartDay = state.prefs.budgetCycleStartDay,
                                        firstTrackingDateMillis = state.prefs.firstTrackingDateMillis,
                                        nowMillis = state.clockNowMillis,
                                        timeZone = activeTz,
                                    )
                                    val mapSpent = state.budgetSpentMap[b.id]
                                    if (mapSpent != null && mapSpent != computed.spentMinor) {
                                        val remOverride = b.limitMinor - mapSpent
                                        val effDays = computed.remainingDays.coerceAtLeast(1)
                                        val basicOverride = if (computed.remainingDays > 0 && remOverride > 0L) remOverride / effDays else 0L
                                        val adjRemOverride = remOverride - computed.upcomingBillsInWindowMinor
                                        val adjOverride = if (computed.remainingDays > 0 && adjRemOverride > 0L) adjRemOverride / effDays else 0L
                                        val statusOverride = when {
                                            remOverride <= 0L -> BudgetTrackStatus.EXCEEDED
                                            adjRemOverride <= 0L && computed.upcomingBillsInWindowMinor > 0L -> BudgetTrackStatus.WATCH_PACE
                                            else -> BudgetTrackStatus.ON_TRACK
                                        }
                                        computed.copy(
                                            spentMinor = mapSpent,
                                            remainingMinor = remOverride,
                                            basicDailySafeMinor = basicOverride,
                                            adjustedRemainingMinor = adjRemOverride,
                                            adjustedDailySafeMinor = adjOverride,
                                            trackStatus = statusOverride,
                                        )
                                    } else {
                                        computed
                                    }
                                }
                                val spent = metrics.spentMinor
                                val rem = metrics.remainingMinor
                                val groupLabel = when (b.groupType) {
                                    "FIXED" -> s.fixedGroup
                                    "NON_MONTHLY" -> s.nonMonthlyGroup
                                    else -> s.flexibleGroup
                                }
                                val dateRangeLabel = FinancialPeriodEngine.formatShortDateRange(
                                    metrics.windowStartMillis,
                                    metrics.windowEndExclusiveMillis,
                                    isBn,
                                    activeTz,
                                )
                                val statusColor = when (metrics.trackStatus) {
                                    BudgetTrackStatus.ON_TRACK -> extra.income
                                    BudgetTrackStatus.WATCH_PACE -> extra.warning
                                    BudgetTrackStatus.EXCEEDED -> extra.expense
                                }
                                val headerPaceBadge = when (metrics.trackStatus) {
                                    BudgetTrackStatus.ON_TRACK -> s.budgetOnTrackLabel
                                    BudgetTrackStatus.WATCH_PACE -> s.budgetWatchPaceLabel
                                    BudgetTrackStatus.EXCEEDED -> null // Shown in progress bar below
                                }
                                HisabCard(
                                    onClick = { budgetDetailTarget = metrics },
                                    modifier = Modifier
                                        .animateItem()
                                        .testTag("budget_card_${b.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                HisabText(
                                                    text = b.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = extra.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (headerPaceBadge != null) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = statusColor.copy(alpha = 0.14f),
                                                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.32f)),
                                                    ) {
                                                        HisabText(
                                                            text = headerPaceBadge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = statusColor,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            HisabText(
                                                text = "$groupLabel · ${s.formatBudgetPeriod(b.period)} · $dateRangeLabel",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.textSecondary,
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            HisabIconActionButton(
                                                icon = Icons.Outlined.Edit,
                                                contentDescription = s.edit,
                                                onClick = {
                                                    editingBudget = b
                                                    showBudgetDialog = true
                                                },
                                                tint = extra.textSecondary,
                                                modifier = Modifier.testTag("budget_edit_${b.id}"),
                                            )
                                            HisabIconActionButton(
                                                icon = Icons.Outlined.DeleteOutline,
                                                contentDescription = s.delete,
                                                onClick = { pendingDelete = b.name to { onDeleteBudget(b.id) } },
                                                tint = extra.expense,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    HisabBudgetProgressBar(
                                        spentMinor = spent,
                                        limitMinor = b.limitMinor,
                                        healthyLabel = s.budgetHealthy,
                                        approachingLabel = s.budgetApproaching,
                                        exceededLabel = s.budgetExceeded,
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        MoneyText(
                                            text = "${s.spent}: ${MoneyMath.formatMoney(spent, cur, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.textSecondary,
                                            fontWeight = FontWeight.Normal,
                                        )
                                        MoneyText(
                                            text = "${s.remaining}: ${MoneyMath.formatMoney(rem, cur, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (rem < 0) extra.expense else extra.income,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = extra.subtleSurface,
                                        border = BorderStroke(1.dp, extra.border),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        val remDaysStr = if (bnDigits) MoneyMath.toBanglaDigits("${metrics.remainingDays}") else "${metrics.remainingDays}"
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column {
                                                HisabText(
                                                    text = s.basicSafeToSpendLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = extra.textSecondary,
                                                )
                                                MoneyText(
                                                    text = "${MoneyMath.formatMoney(metrics.basicDailySafeMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = extra.textPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                HisabText(
                                                    text = if (metrics.upcomingBillsInWindowMinor > 0L) {
                                                        s.adjustedSafeToSpendLabel
                                                    } else {
                                                        "$remDaysStr ${s.daysLeft}"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = extra.textSecondary,
                                                )
                                                MoneyText(
                                                    text = if (metrics.upcomingBillsInWindowMinor > 0L) {
                                                        "${MoneyMath.formatMoney(metrics.adjustedDailySafeMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}"
                                                    } else {
                                                        "$remDaysStr / ${if (bnDigits) MoneyMath.toBanglaDigits("${metrics.totalDays}") else "${metrics.totalDays}"}"
                                                    },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (metrics.upcomingBillsInWindowMinor > 0L) extra.primary else extra.textPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Smart Budget Analysis (Firebase AI Logic)
                        item {
                            SmartBudgetAnalysisCard(
                                state = state,
                                onAnalyzeBudgets = onAnalyzeBudgets,
                            )
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = HisabSpacing.screenHorizontal,
                            end = HisabSpacing.screenHorizontal,
                            top = 4.dp,
                            bottom = 48.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item {
                            val billTopic = remember(state.bills, state.clockNowMillis) {
                                CompanionEngine.topicForBills(state.bills, state.clockNowMillis)
                            }
                            CompanionBannerCard(
                                topic = billTopic,
                                isBangla = isBn,
                                historyJson = state.prefs.companionHistoryJson,
                                strings = s,
                                onMessageDisplayed = onCompanionDisplayed,
                                profile = state.prefs.experienceProfile,
                            )
                        }
                        item {
                            HisabStaggeredReveal(index = 0) {
                            HisabCard(modifier = Modifier.velocityTilt(maxDegrees = 3.5f)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        HisabText(s.monthlyCost, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                        Spacer(Modifier.height(2.dp))
                                        MoneyText(
                                            MoneyMath.formatMoney(state.annualRecurringMinor / 12L, cur, bnDigits, privacyMasked = masked),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = extra.primary,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        HisabText(s.annualCost, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                        Spacer(Modifier.height(2.dp))
                                        MoneyText(
                                            MoneyMath.formatMoney(state.annualRecurringMinor, cur, bnDigits, privacyMasked = masked),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = extra.textPrimary,
                                        )
                                    }
                                }
                            }
                            }
                        }
                        item {
                            HisabPrimaryButton(
                                text = s.addBill,
                                icon = Icons.Outlined.Add,
                                onClick = { showBillDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (state.bills.isEmpty()) {
                            item {
                                HisabCard {
                                    BrandedEmptyState(
                                        title = s.noBillsTitle,
                                        body = s.noBillsBody,
                                        kind = EmptyStateKind.NO_BILLS,
                                        ctaLabel = s.addBill,
                                        onCtaClick = { showBillDialog = true },
                                    )
                                }
                            }
                        } else {
                            items(state.bills, key = { it.id }) { bill ->
                                val isOverdue = bill.active && bill.nextDueMillis < System.currentTimeMillis()
                                val billBorder by animateColorAsState(
                                    targetValue = if (isOverdue) extra.expense.copy(alpha = 0.5f) else Color.Transparent,
                                    animationSpec = HisabMotion.smallStateTween(reduced),
                                    label = "bill_border",
                                )
                                val billStatus = when {
                                    isOverdue -> 1
                                    !bill.active -> 2
                                    else -> 0
                                }
                                HisabCard(
                                    modifier = Modifier.animateItem(),
                                    borderColor = if (isOverdue) billBorder else null,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                HisabText(
                                                    text = bill.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = extra.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                AnimatedContent(
                                                    targetState = billStatus,
                                                    transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                                                    label = "bill_status_badge",
                                                ) { status ->
                                                    when (status) {
                                                        1 -> Row {
                                                            Spacer(Modifier.width(8.dp))
                                                            Surface(
                                                                shape = RoundedCornerShape(6.dp),
                                                                color = extra.expenseSoft,
                                                                border = BorderStroke(1.dp, extra.expense.copy(alpha = 0.28f)),
                                                            ) {
                                                                HisabText(
                                                                    text = s.overdue,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = extra.expense,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                                )
                                                            }
                                                        }
                                                        2 -> Row {
                                                            Spacer(Modifier.width(8.dp))
                                                            Surface(
                                                                shape = RoundedCornerShape(6.dp),
                                                                color = extra.subtleSurface,
                                                                border = BorderStroke(1.dp, extra.border),
                                                            ) {
                                                                HisabText(
                                                                    text = s.paused,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = extra.textSecondary,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                                )
                                                            }
                                                        }
                                                        else -> Spacer(Modifier.width(0.dp))
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            val billDelta = HisabDueCalculator.daysFromToday(bill.nextDueMillis)
                                            val billDueStatus = when {
                                                !bill.active -> s.paused
                                                billDelta < 0 -> s.formatOverdueDays(-billDelta, bnDigits)
                                                billDelta == 0 -> s.dueTodayLabel
                                                billDelta <= 7 -> s.formatDueInDays(billDelta, bnDigits)
                                                else -> "${s.dueDate}: ${planDateFmt.format(Date(bill.nextDueMillis))}"
                                            }
                                            HisabText(
                                                text = "${s.formatSchedule(bill.schedule)} · $billDueStatus",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isOverdue) extra.expense else if (bill.active && billDelta <= 3) extra.warning else extra.textSecondary,
                                            )
                                        }
                                        MoneyText(
                                            text = MoneyMath.formatMoney(bill.amountMinor, bill.currency, bnDigits, privacyMasked = masked),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extra.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        HisabPrimaryButton(
                                            text = s.markPaid,
                                            icon = Icons.Outlined.CheckCircle,
                                            onClick = { onMarkBillPaid(bill) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        HisabSquashIconToggle(
                                            active = bill.active,
                                            activeIcon = Icons.Outlined.Pause,
                                            inactiveIcon = Icons.Outlined.PlayArrow,
                                            contentDescription = s.paused,
                                            onToggle = { onSaveBill(bill.copy(active = !bill.active)) },
                                            tint = if (bill.active) extra.primary else extra.textSecondary,
                                            modifier = Modifier.testTag("bill_toggle_${bill.id}"),
                                        )
                                        HisabIconActionButton(
                                            icon = Icons.Outlined.DeleteOutline,
                                            contentDescription = s.delete,
                                            onClick = { pendingDelete = bill.title to { onDeleteBill(bill.id) } },
                                            tint = extra.expense,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val lentTotal = state.debts.filter { !it.settled && it.direction == "LENT" }.sumOf { it.remainingMinor }
                    val borrowedTotal = state.debts.filter { !it.settled && it.direction == "BORROWED" }.sumOf { it.remainingMinor }
                    val cards = state.accounts.filter { it.accountType == "CREDIT_CARD" && !it.archived }

                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = HisabSpacing.screenHorizontal,
                            end = HisabSpacing.screenHorizontal,
                            top = 4.dp,
                            bottom = 48.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item {
                            val debtTopic = remember(state.debts) {
                                CompanionEngine.topicForDebts(state.debts)
                            }
                            CompanionBannerCard(
                                topic = debtTopic,
                                isBangla = isBn,
                                historyJson = state.prefs.companionHistoryJson,
                                strings = s,
                                onMessageDisplayed = onCompanionDisplayed,
                                profile = state.prefs.experienceProfile,
                            )
                        }
                        item {
                            HisabStaggeredReveal(index = 0) {
                                val debtDueItems = remember(state.bills, state.debts, state.accounts, state.accountBalances) {
                                    HisabDueCalculator.buildDueItems(state.bills, state.debts, state.accounts, state.accountBalances)
                                }
                                val overdueCnt = debtDueItems.count { it.urgency == DueUrgency.OVERDUE }
                                val soonCnt = debtDueItems.count { it.urgency == DueUrgency.TODAY || it.urgency == DueUrgency.SOON }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        HisabCard(
                                            modifier = Modifier.weight(1f).velocityTilt(maxDegrees = 3.5f),
                                            containerColor = extra.incomeSoft,
                                            borderColor = extra.income.copy(alpha = 0.25f),
                                        ) {
                                            HisabText(s.owedToYou, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                            Spacer(Modifier.height(4.dp))
                                            MoneyText(
                                                MoneyMath.formatMoney(lentTotal, cur, bnDigits, privacyMasked = masked),
                                                color = extra.income,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        HisabCard(
                                            modifier = Modifier.weight(1f).velocityTilt(maxDegrees = 3.5f),
                                            containerColor = extra.expenseSoft,
                                            borderColor = extra.expense.copy(alpha = 0.25f),
                                        ) {
                                            HisabText(s.youOwe, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                            Spacer(Modifier.height(4.dp))
                                            MoneyText(
                                                MoneyMath.formatMoney(borrowedTotal, cur, bnDigits, privacyMasked = masked),
                                                color = extra.expense,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    if (overdueCnt > 0 || soonCnt > 0) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (overdueCnt > 0) {
                                                val ovTxt = if (bnDigits) MoneyMath.toBanglaDigits("$overdueCnt") else "$overdueCnt"
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = extra.expenseSoft,
                                                    border = BorderStroke(1.dp, extra.expense.copy(alpha = 0.35f)),
                                                ) {
                                                    HisabText(
                                                        text = "$ovTxt ${s.overdue}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = extra.expense,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                    )
                                                }
                                            }
                                            if (soonCnt > 0) {
                                                val snTxt = if (bnDigits) MoneyMath.toBanglaDigits("$soonCnt") else "$soonCnt"
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = extra.warningSoft,
                                                    border = BorderStroke(1.dp, extra.warning.copy(alpha = 0.35f)),
                                                ) {
                                                    HisabText(
                                                        text = "$snTxt · ${s.dueSoon7Days}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = extra.warning,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (cards.isNotEmpty()) {
                            item {
                                HisabText(
                                    text = s.creditCards,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = extra.textPrimary,
                                )
                            }
                            items(cards, key = { it.id }) { card ->
                                val bal = state.accountBalances[card.id] ?: 0L
                                val outstanding = (-bal).coerceAtLeast(0L)
                                val avail = (card.creditLimitMinor - outstanding).coerceAtLeast(0L)
                                val ratio = if (card.creditLimitMinor > 0L) (outstanding.toFloat() / card.creditLimitMinor.toFloat()).coerceIn(0f, 1f) else 0f
                                val animRatio by animateFloatAsState(
                                    targetValue = ratio,
                                    animationSpec = HisabMotion.chartTween(reduced),
                                    label = "card_ratio_${card.id}",
                                )
                                val barColor by animateColorAsState(
                                    targetValue = if (ratio > 0.7f) extra.expense else extra.primary,
                                    animationSpec = HisabMotion.smallStateTween(reduced),
                                    label = "card_bar_color",
                                )
                                HisabCard(modifier = Modifier.animateItem().velocityTilt(maxDegrees = 4.0f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            HisabAccountBadge(
                                                accountType = "CREDIT_CARD",
                                                size = 38.dp,
                                                contentDescription = card.name,
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            HisabText(card.name, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                        }
                                        card.dueDay?.let { dd ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = extra.warningSoft,
                                                border = BorderStroke(1.dp, extra.warning.copy(alpha = 0.35f)),
                                            ) {
                                                HisabText(
                                                    text = s.formatCardDueDay(dd, bnDigits),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = extra.warning,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { animRatio },
                                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                        color = barColor,
                                        trackColor = extra.subtleSurface,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        MoneyText(
                                            text = "${s.outstanding}: ${MoneyMath.formatMoney(outstanding, card.currency, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.expense,
                                            fontWeight = FontWeight.Normal,
                                        )
                                        MoneyText(
                                            text = "${s.availableCredit}: ${MoneyMath.formatMoney(avail, card.currency, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.income,
                                            fontWeight = FontWeight.Normal,
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            HisabPrimaryButton(
                                text = s.addDebt,
                                icon = Icons.Outlined.Add,
                                onClick = { showDebtDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        if (state.debts.isEmpty()) {
                            item {
                                HisabCard {
                                    BrandedEmptyState(
                                        title = s.noDebtsTitle,
                                        body = s.noDebtsBody,
                                        kind = EmptyStateKind.NO_DEBTS,
                                        ctaLabel = s.addDebt,
                                        onCtaClick = { showDebtDialog = true },
                                    )
                                }
                            }
                        } else {
                            items(state.debts, key = { it.id }) { debt ->
                                val isLent = debt.direction == "LENT"
                                val dueDelta = debt.dueDateMillis?.let { HisabDueCalculator.daysFromToday(it) }
                                val isOverdue = !debt.settled && dueDelta != null && dueDelta < 0
                                HisabCard(
                                    modifier = Modifier.animateItem(),
                                    borderColor = if (isOverdue) extra.expense.copy(alpha = 0.5f) else null,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                HisabText(debt.personName, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                                if (isOverdue) {
                                                    Spacer(Modifier.width(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = extra.expenseSoft,
                                                        border = BorderStroke(1.dp, extra.expense.copy(alpha = 0.3f)),
                                                    ) {
                                                        HisabText(
                                                            text = s.overdue,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = extra.expense,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            HisabText(
                                                text = "${if (isLent) s.lent else s.borrowed} · ${if (debt.settled) s.settled else "${s.remaining}: ${MoneyMath.formatMoney(debt.remainingMinor, debt.currency, bnDigits, privacyMasked = masked)}"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (debt.settled) extra.income else extra.textSecondary,
                                            )
                                            if (!debt.settled && debt.dueDateMillis != null && dueDelta != null) {
                                                Spacer(Modifier.height(2.dp))
                                                val dueText = when {
                                                    dueDelta < 0 -> s.formatOverdueDays(-dueDelta, bnDigits)
                                                    dueDelta == 0 -> s.dueTodayLabel
                                                    dueDelta <= 7 -> s.formatDueInDays(dueDelta, bnDigits)
                                                    else -> "${s.dueDate}: ${planDateFmt.format(Date(debt.dueDateMillis))}"
                                                }
                                                HisabText(
                                                    text = dueText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = when {
                                                        dueDelta < 0 -> extra.expense
                                                        dueDelta <= 7 -> extra.warning
                                                        else -> extra.textSecondary
                                                    },
                                                )
                                            }
                                        }
                                        if (!debt.settled && isLent) {
                                            HisabIconActionButton(
                                                icon = androidx.compose.material.icons.Icons.Outlined.NotificationsActive,
                                                contentDescription = s.friendlyReminderAction,
                                                onClick = { reminderDebtTarget = debt },
                                                tint = extra.primary,
                                                modifier = Modifier.testTag("remind_debt_${debt.id}"),
                                            )
                                        }
                                        if (!debt.settled) {
                                            HisabTertiaryButton(
                                                text = s.recordRepayment,
                                                onClick = { repayTarget = debt },
                                            )
                                        }
                                        HisabIconActionButton(
                                            icon = Icons.Outlined.DeleteOutline,
                                            contentDescription = s.delete,
                                            onClick = { pendingDelete = debt.personName to { onDeleteDebt(debt.id) } },
                                            tint = extra.expense,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = HisabSpacing.screenHorizontal,
                            end = HisabSpacing.screenHorizontal,
                            top = 4.dp,
                            bottom = 48.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item {
                            val goalTopic = remember(state.goals) {
                                CompanionEngine.topicForGoals(state.goals)
                            }
                            CompanionBannerCard(
                                topic = goalTopic,
                                isBangla = isBn,
                                historyJson = state.prefs.companionHistoryJson,
                                strings = s,
                                onMessageDisplayed = onCompanionDisplayed,
                                profile = state.prefs.experienceProfile,
                            )
                        }
                        item {
                            HisabPrimaryButton(
                                text = s.addGoal,
                                icon = Icons.Outlined.Add,
                                onClick = { showGoalDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (state.goals.isEmpty()) {
                            item {
                                HisabCard {
                                    BrandedEmptyState(
                                        title = s.noGoalsTitle,
                                        body = s.noGoalsBody,
                                        kind = EmptyStateKind.NO_GOALS,
                                        ctaLabel = s.addGoal,
                                        onCtaClick = { showGoalDialog = true },
                                    )
                                }
                            }
                        } else {
                            items(state.goals, key = { it.id }) { goal ->
                                val ratio = if (goal.targetMinor > 0L) (goal.savedMinor.toFloat() / goal.targetMinor.toFloat()).coerceIn(0f, 1f) else 0f
                                val animatedRatio by animateFloatAsState(
                                    targetValue = ratio,
                                    animationSpec = HisabMotion.chartTween(reduced),
                                    label = "goal_progress_${goal.id}",
                                )
                                val pct = (ratio * 100f).toInt()
                                PremiumCard(
                                    modifier = Modifier
                                        .animateItem()
                                        .animateContentSize(HisabMotion.intSizeTween(reduced))
                                        .velocityTilt(maxDegrees = 3.2f),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            HisabToolBadge(
                                                iconRes = R.drawable.ic_tool_goals,
                                                iconTint = extra.income,
                                                iconBg = extra.incomeSoft,
                                                size = 40.dp,
                                                contentDescription = goal.title,
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    HisabText(goal.title, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                                    AnimatedVisibility(
                                                        visible = goal.completed,
                                                        enter = HisabMotion.expandableEnter(reduced),
                                                        exit = HisabMotion.expandableExit(reduced),
                                                    ) {
                                                        Row {
                                                            Spacer(Modifier.width(6.dp))
                                                            Surface(
                                                                shape = RoundedCornerShape(6.dp),
                                                                color = extra.incomeSoft,
                                                                border = BorderStroke(1.dp, extra.income.copy(alpha = 0.28f)),
                                                            ) {
                                                                HisabText(
                                                                    text = s.completed,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = extra.income,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                MoneyText(
                                                    text = "${MoneyMath.formatMoney(goal.savedMinor, goal.currency, bnDigits, privacyMasked = masked)} / ${MoneyMath.formatMoney(goal.targetMinor, goal.currency, bnDigits, privacyMasked = masked)} (${if (bnDigits) MoneyMath.toBanglaDigits("$pct") else "$pct"}%)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = extra.textSecondary,
                                                    fontWeight = FontWeight.Normal,
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            val isFav = goal.id in state.prefs.favoriteIds
                                            HisabLiquidHeartButton(
                                                favorited = isFav,
                                                contentDescription = if (isFav) s.unfavorite else s.favorite,
                                                onToggle = { onToggleFavorite(goal.id) },
                                                modifier = Modifier.testTag("goal_favorite_${goal.id}"),
                                            )
                                            HisabIconActionButton(
                                                icon = Icons.Outlined.DeleteOutline,
                                                contentDescription = s.delete,
                                                onClick = { pendingDelete = goal.title to { onDeleteGoal(goal.id) } },
                                                tint = extra.expense,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { animatedRatio },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = extra.income,
                                        trackColor = extra.subtleSurface,
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        HisabPrimaryButton(
                                            text = "+${MoneyMath.formatMoney(50000L, goal.currency, bnDigits)}",
                                            onClick = { onAdjustGoal(goal, 50000L) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        HisabSecondaryButton(
                                            text = "−${MoneyMath.formatMoney(50000L, goal.currency, bnDigits)}",
                                            onClick = { onAdjustGoal(goal, -50000L) },
                                            modifier = Modifier.weight(1f),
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

    if (showBudgetDialog) {
        val existing = editingBudget
        var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
        var limitText by remember(existing?.id) {
            mutableStateOf(existing?.let { MoneyMath.minorToDecimalString(it.limitMinor) }.orEmpty())
        }
        var period by remember(existing?.id) { mutableStateOf(existing?.period ?: "MONTHLY") }
        var catId by remember(existing?.id) { mutableStateOf(existing?.categoryId) }
        var groupType by remember(existing?.id) { mutableStateOf(existing?.groupType ?: "FLEXIBLE") }
        var notes by remember(existing?.id) { mutableStateOf(existing?.notes.orEmpty()) }

        val defaultBounds = remember(period, existing?.id, state.clockNowMillis, state.timeZoneId, state.prefs.budgetCycleStartDay) {
            FinancialPeriodEngine.budgetWindow(
                period = period,
                customStartMillis = existing?.startDateMillis,
                customEndMillis = existing?.endDateMillis,
                paydayStartDay = state.prefs.budgetCycleStartDay,
                nowMillis = state.clockNowMillis,
                firstTrackingDateMillis = state.prefs.firstTrackingDateMillis,
                timeZone = activeTz,
            )
        }
        var startDateMillis by remember(existing?.id, period) {
            mutableStateOf(existing?.startDateMillis ?: defaultBounds.first)
        }
        var endDateMillis by remember(existing?.id, period) {
            mutableStateOf(existing?.endDateMillis ?: (defaultBounds.second - 1L).coerceAtLeast(defaultBounds.first))
        }
        var pickingStartDate by remember { mutableStateOf(false) }
        var pickingEndDate by remember { mutableStateOf(false) }
        var validationError by remember { mutableStateOf<String?>(null) }

        val resolvedStart = FinancialPeriodEngine.startOfDayMillis(startDateMillis, activeTz)
        val resolvedEndEx = FinancialPeriodEngine.endOfDayInclusiveMillis(endDateMillis, activeTz) + 1L
        val previewDays = FinancialPeriodEngine.countCalendarDays(resolvedStart, resolvedEndEx, activeTz).coerceAtLeast(1)
        val previewLimitMinor = MoneyMath.parseToMinorUnits(limitText) ?: 0L
        val previewDailyMinor = if (previewLimitMinor > 0L) previewLimitMinor / previewDays else 0L

        AlertDialog(
            onDismissRequest = {
                showBudgetDialog = false
                editingBudget = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 480.dp),
            containerColor = extra.elevated,
            title = {
                HisabText(
                    if (existing == null) s.addBudget else s.editBudgetTitle,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; validationError = null },
                        label = { HisabText(s.description, style = MaterialTheme.typography.labelMedium) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("budget_name_input"),
                    )
                    OutlinedTextField(
                        value = limitText,
                        onValueChange = { limitText = it; validationError = null },
                        label = { HisabText(s.budgetAmountLabel, style = MaterialTheme.typography.labelMedium) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth().testTag("budget_amount_input"),
                    )
                    HisabText(s.budgetPeriodLabel, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DAILY", "WEEKLY", "MONTHLY", "CUSTOM").forEach { p ->
                            FilterChip(
                                selected = period == p,
                                onClick = {
                                    period = p
                                    validationError = null
                                    val bounds = FinancialPeriodEngine.budgetWindow(
                                        period = p,
                                        customStartMillis = if (p == "CUSTOM") startDateMillis else null,
                                        customEndMillis = if (p == "CUSTOM") endDateMillis else null,
                                        paydayStartDay = state.prefs.budgetCycleStartDay,
                                        nowMillis = state.clockNowMillis,
                                        firstTrackingDateMillis = state.prefs.firstTrackingDateMillis,
                                        timeZone = activeTz,
                                    )
                                    startDateMillis = bounds.first
                                    endDateMillis = (bounds.second - 1L).coerceAtLeast(bounds.first)
                                },
                                label = { HisabText(s.formatBudgetPeriod(p), style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("budget_period_$p"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = { pickingStartDate = true },
                            shape = RoundedCornerShape(12.dp),
                            color = extra.subtleSurface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("budget_start_date_btn"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = extra.primary, modifier = Modifier.size(16.dp))
                                Column {
                                    HisabText(s.budgetStartDateLabel, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                    HisabText(planDateFmt.format(Date(startDateMillis)), style = MaterialTheme.typography.labelMedium, color = extra.textPrimary)
                                }
                            }
                        }
                        Surface(
                            onClick = { pickingEndDate = true },
                            shape = RoundedCornerShape(12.dp),
                            color = extra.subtleSurface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("budget_end_date_btn"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = extra.primary, modifier = Modifier.size(16.dp))
                                Column {
                                    HisabText(s.budgetEndDateLabel, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                    HisabText(planDateFmt.format(Date(endDateMillis)), style = MaterialTheme.typography.labelMedium, color = extra.textPrimary)
                                }
                            }
                        }
                    }

                    if (previewDailyMinor > 0L) {
                        val daysTxt = if (bnDigits) MoneyMath.toBanglaDigits("$previewDays") else "$previewDays"
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extra.primarySoft,
                            border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HisabText(
                                    text = "${s.basicSafeToSpendLabel} ($daysTxt ${s.daysLeft})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.primary,
                                )
                                MoneyText(
                                    text = "${MoneyMath.formatMoney(previewDailyMinor, cur, bnDigits)}${s.perDaySuffix}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extra.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("FIXED" to s.fixedGroup, "FLEXIBLE" to s.flexibleGroup, "NON_MONTHLY" to s.nonMonthlyGroup).forEach { (k, l) ->
                            FilterChip(
                                selected = groupType == k,
                                onClick = { groupType = k },
                                label = { HisabText(l, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }

                    HisabText(s.budgetScopeLabel, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = catId == null,
                            onClick = { catId = null },
                            label = { HisabText(s.budgetOverallScope, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                        state.categories.filter { it.kind == "EXPENSE" && !it.archived }.forEach { c ->
                            FilterChip(
                                selected = catId == c.id,
                                onClick = { catId = c.id },
                                label = { HisabText(if (isBn) c.nameBn else c.nameEn, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(500) },
                        label = { HisabText(s.budgetNotesLabel, style = MaterialTheme.typography.labelMedium) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    validationError?.let { err ->
                        HisabText(err, style = MaterialTheme.typography.bodySmall, color = extra.expense)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.testTag("budget_save_confirm"),
                    onClick = {
                        val minor = MoneyMath.parseToMinorUnits(limitText)
                        if (minor == null || minor <= 0L || name.isBlank()) {
                            validationError = s.invalidAmount
                            return@TextButton
                        }
                        if (endDateMillis < FinancialPeriodEngine.startOfDayMillis(startDateMillis, activeTz)) {
                            validationError = s.budgetInvalidDatesError
                            return@TextButton
                        }
                        val saveStart = if (period == "CUSTOM") startDateMillis else null
                        val saveEnd = if (period == "CUSTOM") endDateMillis else null
                        onSaveBudget(
                            BudgetEntity(
                                id = existing?.id ?: "b_${UUID.randomUUID().toString().take(8)}",
                                name = name.trim(),
                                categoryId = catId,
                                period = period,
                                limitMinor = minor,
                                assignedMinor = minor,
                                groupType = groupType,
                                rollover = existing?.rollover ?: false,
                                startDateMillis = saveStart,
                                endDateMillis = saveEnd,
                                notes = notes.trim(),
                                createdAtMillis = existing?.createdAtMillis ?: state.clockNowMillis,
                                updatedAtMillis = state.clockNowMillis,
                            )
                        )
                        showBudgetDialog = false
                        editingBudget = null
                    },
                ) { HisabText(s.save, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
            },
            dismissButton = {
                TextButton({
                    showBudgetDialog = false
                    editingBudget = null
                }) { HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary) }
            },
        )

        if (pickingStartDate) {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = startDateMillis)
            DatePickerDialog(
                onDismissRequest = { pickingStartDate = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let {
                            startDateMillis = it
                            period = "CUSTOM"
                            validationError = null
                        }
                        pickingStartDate = false
                    }) { HisabText(s.confirm, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
                },
                dismissButton = {
                    TextButton(onClick = { pickingStartDate = false }) {
                        HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                    }
                },
            ) {
                DatePicker(state = pickerState)
            }
        }

        if (pickingEndDate) {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = endDateMillis)
            DatePickerDialog(
                onDismissRequest = { pickingEndDate = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let {
                            endDateMillis = it
                            period = "CUSTOM"
                            validationError = null
                        }
                        pickingEndDate = false
                    }) { HisabText(s.confirm, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
                },
                dismissButton = {
                    TextButton(onClick = { pickingEndDate = false }) {
                        HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                    }
                },
            ) {
                DatePicker(state = pickerState)
            }
        }
    }

    budgetDetailTarget?.let { m ->
        val totalDaysTxt = if (bnDigits) MoneyMath.toBanglaDigits("${m.totalDays}") else "${m.totalDays}"
        val remDaysTxt = if (bnDigits) MoneyMath.toBanglaDigits("${m.remainingDays}") else "${m.remainingDays}"
        val statusColor = when (m.trackStatus) {
            BudgetTrackStatus.ON_TRACK -> extra.income
            BudgetTrackStatus.WATCH_PACE -> extra.warning
            BudgetTrackStatus.EXCEEDED -> extra.expense
        }
        val statusText = when (m.trackStatus) {
            BudgetTrackStatus.ON_TRACK -> s.budgetOnTrackLabel
            BudgetTrackStatus.WATCH_PACE -> s.budgetWatchPaceLabel
            BudgetTrackStatus.EXCEEDED -> s.budgetExceeded
        }
        AlertDialog(
            onDismissRequest = { budgetDetailTarget = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 480.dp),
            containerColor = extra.elevated,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        HisabText(m.budget.name, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary)
                        HisabText(
                            text = "${s.formatBudgetPeriod(m.budget.period)} · ${FinancialPeriodEngine.formatShortDateRange(m.windowStartMillis, m.windowEndExclusiveMillis, isBn, activeTz)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                    ) {
                        HisabText(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BudgetDetailMetricRow(s.totalBudgetLabel, MoneyMath.formatMoney(m.budget.limitMinor, cur, bnDigits, privacyMasked = masked))
                    BudgetDetailMetricRow(s.spent, MoneyMath.formatMoney(m.spentMinor, cur, bnDigits, privacyMasked = masked))
                    BudgetDetailMetricRow(s.remaining, MoneyMath.formatMoney(m.remainingMinor, cur, bnDigits, privacyMasked = masked))
                    BudgetDetailMetricRow(s.budgetDaysRemainingLabel, "$remDaysTxt / $totalDaysTxt")
                    HorizontalDivider(color = extra.border.copy(alpha = 0.6f))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extra.subtleSurface,
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BudgetDetailMetricRow(
                                s.basicSafeToSpendLabel,
                                "${MoneyMath.formatMoney(m.basicDailySafeMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                            )
                            HisabText(s.basicSafeFormulaNote, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extra.primarySoft,
                        border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BudgetDetailMetricRow(
                                s.adjustedSafeToSpendLabel,
                                "${MoneyMath.formatMoney(m.adjustedDailySafeMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                            )
                            HisabText(s.adjustedSafeFormulaNote, style = MaterialTheme.typography.labelSmall, color = extra.primary)
                        }
                    }
                    if (m.upcomingBillsInWindow.isNotEmpty()) {
                        HorizontalDivider(color = extra.border.copy(alpha = 0.6f))
                        HisabText(s.scheduledBillsInWindowLabel, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                        m.upcomingBillsInWindow.take(5).forEach { bill ->
                            BudgetDetailMetricRow(
                                bill.title,
                                MoneyMath.formatMoney(bill.amountMinor, bill.currency, bnDigits, privacyMasked = masked),
                            )
                        }
                    }
                    if (m.budget.notes.isNotBlank()) {
                        HorizontalDivider(color = extra.border.copy(alpha = 0.6f))
                        HisabText(m.budget.notes, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    editingBudget = m.budget
                    budgetDetailTarget = null
                    showBudgetDialog = true
                }) { HisabText(s.edit, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
            },
            dismissButton = {
                TextButton(onClick = { budgetDetailTarget = null }) {
                    HisabText(s.close, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                }
            },
        )
    }

    if (showBillDialog) {
        var title by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var schedule by remember { mutableStateOf("MONTHLY") }
        var dueOffsetDays by remember { mutableIntStateOf(7) }
        AlertDialog(
            onDismissRequest = { showBillDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
            containerColor = extra.elevated,
            title = { HisabText(s.addBill, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(title, { title = it }, label = { HisabText(s.description, style = MaterialTheme.typography.labelMedium) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(amountText, { amountText = it }, label = { HisabText(s.amount, style = MaterialTheme.typography.labelMedium) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("WEEKLY", "MONTHLY", "YEARLY").forEach { sch ->
                            FilterChip(
                                selected = schedule == sch,
                                onClick = { schedule = sch },
                                label = { HisabText(s.formatSchedule(sch), style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                    HisabText(s.dueDate, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to s.todayOption, 7 to s.in7DaysOption, 14 to s.in14DaysOption, 30 to s.in30DaysOption).forEach { (days, lbl) ->
                            FilterChip(
                                selected = dueOffsetDays == days,
                                onClick = { dueOffsetDays = days },
                                label = { HisabText(lbl, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = MoneyMath.parseToMinorUnits(amountText) ?: return@TextButton
                    val accId = state.accounts.firstOrNull()?.id ?: return@TextButton
                    if (title.isBlank() || minor <= 0L) return@TextButton
                    val dueMs = System.currentTimeMillis() + dueOffsetDays.toLong() * 86_400_000L
                    onSaveBill(RecurringBillEntity("bill_${UUID.randomUUID().toString().take(8)}", title.trim(), minor, cur, accId, "cat_bills", schedule, "EXPENSE", dueMs))
                    showBillDialog = false
                }) { HisabText(s.save, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
            },
            dismissButton = { TextButton({ showBillDialog = false }) { HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary) } },
        )
    }

    if (showDebtDialog) {
        var person by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var dir by remember { mutableStateOf("LENT") }
        var dueDaysChoice by remember { mutableStateOf<Int?>(7) }
        AlertDialog(
            onDismissRequest = { showDebtDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
            containerColor = extra.elevated,
            title = { HisabText(s.addDebt, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = dir == "LENT",
                            onClick = { dir = "LENT" },
                            label = { HisabText(s.lent, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                        FilterChip(
                            selected = dir == "BORROWED",
                            onClick = { dir = "BORROWED" },
                            label = { HisabText(s.borrowed, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                    OutlinedTextField(person, { person = it }, label = { HisabText(s.personName, style = MaterialTheme.typography.labelMedium) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(amountText, { amountText = it }, label = { HisabText(s.amount, style = MaterialTheme.typography.labelMedium) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    HisabText(s.dueDate, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf<Pair<Int?, String>>(
                            null to s.noDueDate,
                            0 to s.todayOption,
                            7 to s.in7DaysOption,
                            14 to s.in14DaysOption,
                            30 to s.in30DaysOption,
                        ).forEach { (days, lbl) ->
                            FilterChip(
                                selected = dueDaysChoice == days,
                                onClick = { dueDaysChoice = days },
                                label = { HisabText(lbl, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = MoneyMath.parseToMinorUnits(amountText) ?: return@TextButton
                    if (person.isBlank() || minor <= 0L) return@TextButton
                    val dueMs = dueDaysChoice?.let { System.currentTimeMillis() + it.toLong() * 86_400_000L }
                    onSaveDebt(DebtEntity("debt_${UUID.randomUUID().toString().take(8)}", person.trim(), dir, minor, minor, cur, dueDateMillis = dueMs))
                    showDebtDialog = false
                }) { HisabText(s.save, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
            },
            dismissButton = { TextButton({ showDebtDialog = false }) { HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary) } },
        )
    }

    reminderDebtTarget?.let { debt ->
        val myUid = state.currentUser?.uid.orEmpty()
        val matchedFriend = state.socialState.friends.firstOrNull { f ->
            f.peerName(myUid).equals(debt.personName.trim(), ignoreCase = true)
        }
        FriendReminderDialog(
            targetName = debt.personName,
            targetUid = matchedFriend?.peerUid(myUid),
            senderName = state.effectiveDisplayName,
            amountFormatted = MoneyMath.formatMoney(debt.remainingMinor, debt.currency, bnDigits),
            contextTitle = debt.notes.ifBlank { debt.personName },
            isBangla = isBn,
            strings = s,
            onDismiss = { reminderDebtTarget = null },
            onSendExplicitly = { presetId, _, body ->
                reminderDebtTarget = null
                onSendFriendReminder(
                    matchedFriend?.peerUid(myUid),
                    debt.personName,
                    "DEBT",
                    debt.id,
                    presetId,
                    body,
                    NotificationConstants.ROUTE_PLAN_DEBTS,
                )
            },
        )
    }

    repayTarget?.let { debt ->
        var repayText by remember { mutableStateOf(MoneyMath.minorToDecimalString(debt.remainingMinor)) }
        AlertDialog(
            onDismissRequest = { repayTarget = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
            containerColor = extra.elevated,
            title = { HisabText(s.recordRepayment, style = MaterialTheme.typography.titleLarge) },
            text = { OutlinedTextField(repayText, { repayText = it }, label = { HisabText(s.amount, style = MaterialTheme.typography.labelMedium) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    val minor = MoneyMath.parseToMinorUnits(repayText) ?: return@TextButton
                    val accId = state.accounts.firstOrNull()?.id ?: return@TextButton
                    onRepayDebt(debt, minor, accId)
                    repayTarget = null
                }) { HisabText(s.confirm, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
            },
            dismissButton = { TextButton({ repayTarget = null }) { HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary) } },
        )
    }

    if (showGoalDialog) {
        var title by remember { mutableStateOf("") }
        var targetText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
            containerColor = extra.elevated,
            title = { HisabText(s.addGoal, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(title, { title = it }, label = { HisabText(s.description, style = MaterialTheme.typography.labelMedium) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(targetText, { targetText = it }, label = { HisabText(s.targetAmount, style = MaterialTheme.typography.labelMedium) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = MoneyMath.parseToMinorUnits(targetText) ?: return@TextButton
                    if (title.isBlank() || minor <= 0L) return@TextButton
                    onSaveGoal(SavingsGoalEntity("goal_${UUID.randomUUID().toString().take(8)}", title.trim(), minor, 0L, cur))
                    showGoalDialog = false
                }) { HisabText(s.save, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
            },
            dismissButton = { TextButton({ showGoalDialog = false }) { HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary) } },
        )
    }

    pendingDelete?.let { (label, action) ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
            containerColor = extra.elevated,
            title = { HisabText(label, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    HisabText(s.holdToConfirmHint, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    Spacer(Modifier.height(14.dp))
                    HoldToConfirmButton(
                        text = s.holdToDelete,
                        onConfirmed = {
                            action()
                            pendingDelete = null
                        },
                        testTag = "plan_hold_delete_confirm",
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun SmartBudgetAnalysisCard(
    state: HisabUiState,
    onAnalyzeBudgets: () -> Unit,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val analysis = state.deterministicBudgetAnalysis
    val aiState = state.budgetAiState
    val hasBudgets = state.budgets.isNotEmpty()

    val (confidenceLabel, confidenceColor) = when (analysis?.confidence) {
        ConfidenceLevel.HIGH -> s.aiBudgetConfidenceHigh to extra.income
        ConfidenceLevel.MEDIUM -> s.aiBudgetConfidenceMedium to extra.primary
        else -> s.aiBudgetConfidenceLow to extra.warning
    }

    HisabCard(
        modifier = Modifier.testTag("smart_budget_analysis_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = extra.primarySoft,
                    border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.25f)),
                ) {
                    Box(Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = extra.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Column {
                    HisabText(
                        text = s.aiBudgetAssistantTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (analysis != null && hasBudgets) {
                        HisabText(
                            text = confidenceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = confidenceColor,
                        )
                    }
                }
            }
            if (hasBudgets && aiState !is BudgetAiUiState.Loading && aiState !is BudgetAiUiState.Streaming) {
                HisabSecondaryButton(
                    text = if (aiState is BudgetAiUiState.Success) s.aiBudgetRefreshCta else s.aiBudgetAnalyzeCta,
                    icon = if (aiState is BudgetAiUiState.Success) Icons.Outlined.Refresh else Icons.Outlined.AutoAwesome,
                    onClick = onAnalyzeBudgets,
                    modifier = Modifier.testTag("ai_budget_analyze_button"),
                )
            }
        }

        if (analysis != null && !analysis.hasSufficientHistory && hasBudgets) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = extra.warningSoft,
                border = BorderStroke(1.dp, extra.warning.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                HisabText(
                    text = s.aiBudgetInsufficientHistoryNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.warning,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        when {
            !hasBudgets -> {
                HisabText(
                    text = s.aiBudgetNoBudgetsHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
            aiState is BudgetAiUiState.Idle -> {
                HisabText(
                    text = s.aiBudgetEmptyPromptHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
            aiState is BudgetAiUiState.Loading || aiState is BudgetAiUiState.Streaming -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = extra.primary,
                    )
                    HisabText(
                        text = s.aiBudgetStreamingLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
            }
            aiState is BudgetAiUiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = extra.expenseSoft,
                    border = BorderStroke(1.dp, extra.expense.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        HisabText(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.expense,
                        )
                    }
                }
            }
            aiState is BudgetAiUiState.Success -> {
                val advice = aiState.advice
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HisabText(
                        text = advice.headline,
                        style = MaterialTheme.typography.titleSmall,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (advice.patternSummary.isNotBlank()) {
                        HisabText(
                            text = advice.patternSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                        )
                    }
                    if (advice.exceedRiskSummary.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extra.subtleSurface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                HisabText(
                                    text = s.aiBudgetExceedRiskTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                HisabText(
                                    text = advice.exceedRiskSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textPrimary,
                                )
                            }
                        }
                    }
                    if (advice.dailyAllowanceNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extra.primarySoft,
                            border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                HisabText(
                                    text = s.aiBudgetDailyGuidanceTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                HisabText(
                                    text = advice.dailyAllowanceNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textPrimary,
                                )
                            }
                        }
                    }
                    if (advice.highSpendAlerts.isNotEmpty()) {
                        HisabText(
                            text = s.aiBudgetAlertsTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.expense,
                            fontWeight = FontWeight.SemiBold,
                        )
                        advice.highSpendAlerts.forEach { alert ->
                            HisabText("• $alert", style = MaterialTheme.typography.bodySmall, color = extra.expense)
                        }
                    }
                    if (advice.categoryRecommendations.isNotEmpty()) {
                        HisabText(
                            text = s.aiBudgetCategoryTipsTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        advice.categoryRecommendations.forEach { tip ->
                            HisabText("• $tip", style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                        }
                    }
                    if (advice.confidenceExplanation.isNotBlank()) {
                        HisabText(
                            text = advice.confidenceExplanation,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetDetailMetricRow(label: String, value: String) {
    val extra = LocalHisabExtraColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HisabText(label, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
        MoneyText(value, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
    }
}

