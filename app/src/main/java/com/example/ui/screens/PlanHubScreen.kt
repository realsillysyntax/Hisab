package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.MoneyMath
import com.example.data.local.BudgetEntity
import com.example.data.local.DebtEntity
import com.example.data.local.RecurringBillEntity
import com.example.data.local.SavingsGoalEntity
import com.example.i18n.AppLanguage
import com.example.ui.HisabUiState
import com.example.ui.components.BrandedEmptyState
import com.example.ui.components.EmptyStateKind
import com.example.ui.components.HisabBudgetProgressBar
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabIconActionButton
import com.example.ui.components.HisabPrimaryButton
import com.example.ui.components.HisabSecondaryButton
import com.example.ui.components.HisabSegmentedSelector
import com.example.ui.components.HisabTertiaryButton
import com.example.ui.components.HisabText
import com.example.ui.components.MoneyText
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanHubScreen(
    state: HisabUiState,
    initialTab: Int = 0,
    onBack: () -> Unit = {},
    onToggleZeroBased: (Boolean) -> Unit,
    onSaveBudget: (BudgetEntity) -> Unit,
    onDeleteBudget: (String) -> Unit,
    onSaveBill: (RecurringBillEntity) -> Unit,
    onMarkBillPaid: (RecurringBillEntity) -> Unit,
    onDeleteBill: (String) -> Unit,
    onSaveDebt: (DebtEntity) -> Unit,
    onRepayDebt: (DebtEntity, Long, String) -> Unit,
    onDeleteDebt: (String) -> Unit,
    onSaveGoal: (SavingsGoalEntity) -> Unit,
    onAdjustGoal: (SavingsGoalEntity, Long) -> Unit,
    onDeleteGoal: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode
    val isBn = state.prefs.language == AppLanguage.BN

    var tabIndex by remember(initialTab) { mutableIntStateOf(initialTab) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showBillDialog by remember { mutableStateOf(false) }
    var showDebtDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var repayTarget by remember { mutableStateOf<DebtEntity?>(null) }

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
                val dur = if (reduced) 0 else HisabMotion.STANDARD_MS
                fadeIn(tween(dur)) togetherWith fadeOut(tween(dur / 2))
            },
            label = "plan_tab_transition",
            modifier = Modifier.weight(1f),
        ) { activeTab ->
            when (activeTab) {
                0 -> {
                    val totalLimit = state.budgets.sumOf { it.limitMinor }
                    val totalSpent = state.budgets.sumOf { state.budgetSpentMap[it.id] ?: 0L }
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
                            HisabCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        HisabText(
                                            text = s.safeToSpendDaily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extra.textSecondary,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        MoneyText(
                                            text = MoneyMath.formatMoney(
                                                state.safeToSpend.safePerDayMinor,
                                                cur,
                                                bnDigits,
                                                privacyMasked = masked,
                                            ),
                                            color = extra.primary,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        HisabText(
                                            text = s.remaining,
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
                                    Switch(
                                        checked = state.prefs.zeroBasedBudgeting,
                                        onCheckedChange = onToggleZeroBased,
                                    )
                                }
                                if (state.prefs.zeroBasedBudgeting) {
                                    val assigned = state.budgets.sumOf { it.assignedMinor.takeIf { v -> v > 0 } ?: it.limitMinor }
                                    val unassigned = state.monthIncomeMinor - assigned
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

                        item {
                            HisabPrimaryButton(
                                text = s.addBudget,
                                icon = Icons.Outlined.Add,
                                onClick = { showBudgetDialog = true },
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
                                        onCtaClick = { showBudgetDialog = true },
                                    )
                                }
                            }
                        } else {
                            items(state.budgets, key = { it.id }) { b ->
                                val spent = state.budgetSpentMap[b.id] ?: 0L
                                val rem = b.limitMinor - spent
                                val groupLabel = when (b.groupType) {
                                    "FIXED" -> s.fixedGroup
                                    "NON_MONTHLY" -> s.nonMonthlyGroup
                                    else -> s.flexibleGroup
                                }
                                HisabCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            HisabText(b.name, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                            HisabText(
                                                text = "$groupLabel · ${b.period}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.textSecondary,
                                            )
                                        }
                                        HisabIconActionButton(
                                            icon = Icons.Outlined.DeleteOutline,
                                            contentDescription = s.delete,
                                            onClick = { onDeleteBudget(b.id) },
                                            tint = extra.expense,
                                        )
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
                                        HisabText(
                                            text = "${s.spent}: ${MoneyMath.formatMoney(spent, cur, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.textSecondary,
                                        )
                                        HisabText(
                                            text = "${s.remaining}: ${MoneyMath.formatMoney(rem, cur, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (rem < 0) extra.expense else extra.income,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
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
                            HisabCard {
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
                            val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                            items(state.bills, key = { it.id }) { bill ->
                                val isOverdue = bill.active && bill.nextDueMillis < System.currentTimeMillis()
                                HisabCard(
                                    borderColor = if (isOverdue) extra.expense.copy(alpha = 0.5f) else null,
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
                                                if (isOverdue) {
                                                    Spacer(Modifier.width(8.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = extra.expenseSoft,
                                                    ) {
                                                        HisabText(
                                                            text = s.overdue,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = extra.expense,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                } else if (!bill.active) {
                                                    Spacer(Modifier.width(8.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = extra.subtleSurface,
                                                    ) {
                                                        HisabText(
                                                            text = s.paused,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = extra.textSecondary,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            HisabText(
                                                text = "${bill.schedule} · ${s.dueDate}: ${fmt.format(Date(bill.nextDueMillis))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isOverdue) extra.expense else extra.textSecondary,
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
                                        HisabIconActionButton(
                                            icon = if (bill.active) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                            contentDescription = s.paused,
                                            onClick = { onSaveBill(bill.copy(active = !bill.active)) },
                                            tint = extra.textSecondary,
                                        )
                                        HisabIconActionButton(
                                            icon = Icons.Outlined.DeleteOutline,
                                            contentDescription = s.delete,
                                            onClick = { onDeleteBill(bill.id) },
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
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                HisabCard(
                                    modifier = Modifier.weight(1f),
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
                                    modifier = Modifier.weight(1f),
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
                                HisabCard {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(extra.primarySoft),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Outlined.CreditCard, null, tint = extra.primary, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        HisabText(card.name, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                        color = if (ratio > 0.7f) extra.expense else extra.primary,
                                        trackColor = extra.subtleSurface,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        HisabText(
                                            text = "${s.outstanding}: ${MoneyMath.formatMoney(outstanding, card.currency, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.expense,
                                        )
                                        HisabText(
                                            text = "${s.availableCredit}: ${MoneyMath.formatMoney(avail, card.currency, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.income,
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
                                HisabCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            HisabText(debt.personName, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                            HisabText(
                                                text = "${if (isLent) s.lent else s.borrowed} · ${if (debt.settled) s.settled else "${s.remaining}: ${MoneyMath.formatMoney(debt.remainingMinor, debt.currency, bnDigits, privacyMasked = masked)}"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (debt.settled) extra.income else extra.textSecondary,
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
                                            onClick = { onDeleteDebt(debt.id) },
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
                                val pct = (ratio * 100f).toInt()
                                HisabCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(extra.incomeSoft),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Outlined.Savings, null, tint = extra.income, modifier = Modifier.size(20.dp))
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                HisabText(goal.title, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                                HisabText(
                                                    text = "${MoneyMath.formatMoney(goal.savedMinor, goal.currency, bnDigits, privacyMasked = masked)} / ${MoneyMath.formatMoney(goal.targetMinor, goal.currency, bnDigits, privacyMasked = masked)} (${if (bnDigits) MoneyMath.toBanglaDigits("$pct") else "$pct"}%)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = extra.textSecondary,
                                                )
                                            }
                                        }
                                        HisabIconActionButton(
                                            icon = Icons.Outlined.DeleteOutline,
                                            contentDescription = s.delete,
                                            onClick = { onDeleteGoal(goal.id) },
                                            tint = extra.expense,
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { ratio },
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
        var name by remember { mutableStateOf("") }
        var limitText by remember { mutableStateOf("") }
        var catId by remember { mutableStateOf<String?>(null) }
        var groupType by remember { mutableStateOf("FLEXIBLE") }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.addBudget, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text(s.description) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(limitText, { limitText = it }, label = { Text(s.budgetLimit) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("FIXED" to s.fixedGroup, "FLEXIBLE" to s.flexibleGroup, "NON_MONTHLY" to s.nonMonthlyGroup).forEach { (k, l) ->
                            FilterChip(
                                selected = groupType == k,
                                onClick = { groupType = k },
                                label = { Text(l) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = catId == null,
                            onClick = { catId = null },
                            label = { Text(s.all) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                        state.categories.filter { it.kind == "EXPENSE" }.take(6).forEach { c ->
                            FilterChip(
                                selected = catId == c.id,
                                onClick = { catId = c.id },
                                label = { Text(if (isBn) c.nameBn else c.nameEn) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = MoneyMath.parseToMinorUnits(limitText) ?: return@TextButton
                    if (name.isBlank() || minor <= 0L) return@TextButton
                    onSaveBudget(BudgetEntity("b_${UUID.randomUUID().toString().take(8)}", name.trim(), catId, "MONTHLY", minor, minor, groupType))
                    showBudgetDialog = false
                }) { Text(s.save) }
            },
            dismissButton = { TextButton({ showBudgetDialog = false }) { Text(s.cancel) } },
        )
    }

    if (showBillDialog) {
        var title by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var schedule by remember { mutableStateOf("MONTHLY") }
        AlertDialog(
            onDismissRequest = { showBillDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.addBill, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text(s.description) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(amountText, { amountText = it }, label = { Text(s.amount) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("WEEKLY", "MONTHLY", "YEARLY").forEach { sch ->
                            FilterChip(
                                selected = schedule == sch,
                                onClick = { schedule = sch },
                                label = { Text(sch) },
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
                    onSaveBill(RecurringBillEntity("bill_${UUID.randomUUID().toString().take(8)}", title.trim(), minor, cur, accId, "cat_bills", schedule, "EXPENSE", System.currentTimeMillis() + 7L * 86400000))
                    showBillDialog = false
                }) { Text(s.save) }
            },
            dismissButton = { TextButton({ showBillDialog = false }) { Text(s.cancel) } },
        )
    }

    if (showDebtDialog) {
        var person by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var dir by remember { mutableStateOf("LENT") }
        AlertDialog(
            onDismissRequest = { showDebtDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.addDebt, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = dir == "LENT",
                            onClick = { dir = "LENT" },
                            label = { Text(s.lent) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                        FilterChip(
                            selected = dir == "BORROWED",
                            onClick = { dir = "BORROWED" },
                            label = { Text(s.borrowed) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                    OutlinedTextField(person, { person = it }, label = { Text(s.personName) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(amountText, { amountText = it }, label = { Text(s.amount) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = MoneyMath.parseToMinorUnits(amountText) ?: return@TextButton
                    if (person.isBlank() || minor <= 0L) return@TextButton
                    onSaveDebt(DebtEntity("debt_${UUID.randomUUID().toString().take(8)}", person.trim(), dir, minor, minor, cur))
                    showDebtDialog = false
                }) { Text(s.save) }
            },
            dismissButton = { TextButton({ showDebtDialog = false }) { Text(s.cancel) } },
        )
    }

    repayTarget?.let { debt ->
        var repayText by remember { mutableStateOf(MoneyMath.minorToDecimalString(debt.remainingMinor)) }
        AlertDialog(
            onDismissRequest = { repayTarget = null },
            containerColor = extra.surface,
            title = { HisabText(s.recordRepayment, style = MaterialTheme.typography.titleLarge) },
            text = { OutlinedTextField(repayText, { repayText = it }, label = { Text(s.amount) }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    val minor = MoneyMath.parseToMinorUnits(repayText) ?: return@TextButton
                    val accId = state.accounts.firstOrNull()?.id ?: return@TextButton
                    onRepayDebt(debt, minor, accId)
                    repayTarget = null
                }) { Text(s.confirm) }
            },
            dismissButton = { TextButton({ repayTarget = null }) { Text(s.cancel) } },
        )
    }

    if (showGoalDialog) {
        var title by remember { mutableStateOf("") }
        var targetText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.addGoal, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text(s.description) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(targetText, { targetText = it }, label = { Text(s.targetAmount) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = MoneyMath.parseToMinorUnits(targetText) ?: return@TextButton
                    if (title.isBlank() || minor <= 0L) return@TextButton
                    onSaveGoal(SavingsGoalEntity("goal_${UUID.randomUUID().toString().take(8)}", title.trim(), minor, 0L, cur))
                    showGoalDialog = false
                }) { Text(s.save) }
            },
            dismissButton = { TextButton({ showGoalDialog = false }) { Text(s.cancel) } },
        )
    }
}
