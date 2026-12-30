package com.example.ui.screens
import com.zakiahasan.hisab.R

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ExperienceProfileCatalog
import com.example.core.FinancialPeriodEngine
import com.example.core.GreetingEngine
import com.example.core.HomeQuickActionId
import com.example.core.HomeWidgetId
import com.example.core.MoneyMath
import com.example.data.local.TransactionEntity
import com.example.i18n.AppLanguage
import com.example.ui.HisabUiState
import com.example.ui.components.BrandedEmptyState
import com.example.ui.components.EmptyStateKind
import com.example.ui.components.HisabBudgetProgressBar
import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import com.example.ui.components.HisabAccountBadge
import com.example.ui.components.HisabAvatar
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabChartContainer
import com.example.ui.components.HisabChartTableRow
import com.example.ui.components.HisabErrorState
import com.example.ui.components.HisabHeroGlassCard
import com.example.ui.components.HisabHomeSkeleton
import com.example.ui.components.HisabIconActionButton
import com.example.ui.components.HisabMetricBadge
import com.example.ui.components.HisabOriginMenu
import com.example.ui.components.HisabOriginMenuItem
import com.example.ui.components.HisabPillGlideGroup
import com.example.ui.components.HisabSectionHeader
import com.example.ui.components.HisabSkeletonHandoff
import com.example.ui.components.HisabSquashIconToggle
import com.example.ui.components.HisabStaggeredReveal
import com.example.ui.components.HisabSyncStatusChip
import com.example.ui.components.HisabText
import com.example.ui.components.MetricTone
import com.example.ui.components.MoneyText
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.accountIconFor
import com.example.ui.components.rememberPressScale
import com.example.ui.components.velocityTilt
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalHisabModeDesignSystem
import com.example.ui.theme.LocalReducedMotion
import com.example.core.ExperienceProfile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Tune
import com.example.i18n.aiAgentStringsFor
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.platform.LocalDensity
import com.example.data.local.RecurringBillEntity
import com.example.ui.components.AllToolsShortcutCard
import com.example.ui.components.DueItemKind
import com.example.ui.components.DueUrgency
import com.example.ui.components.EducationFocusCard
import com.example.ui.components.HisabDueCalculator
import com.example.ui.components.HisabDueSummaryItem
import com.example.ui.components.HisabToolBadge
import com.example.ui.components.ProfileTipCard
import com.example.ui.components.SavingsGoalsSnapshotCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private data class HomeAlert(
    val title: String,
    val detail: String,
    val isUrgent: Boolean,
)

private enum class HomeOverviewRange {
    WEEK,
    MONTH,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    state: HisabUiState,
    onTogglePrivacy: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickAdd: (txType: String, openVoice: Boolean, openReceipt: Boolean) -> Unit,
    onOpenLedger: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenDues: () -> Unit = onOpenBudgets,
    onOpenBills: () -> Unit = onOpenBudgets,
    onOpenGoals: () -> Unit = onOpenBudgets,
    onOpenMore: () -> Unit = onOpenSettings,
    onMarkBillPaid: (RecurringBillEntity) -> Unit = {},
    onOpenAccounts: () -> Unit = {},
    onRetrySync: () -> Unit = onOpenSettings,
    onEditTransaction: (TransactionEntity) -> Unit,
    onOpenNotificationCenter: (() -> Unit)? = null,
    onOpenAiAgent: () -> Unit = {},
    onToggleProWidget: (String) -> Unit = {},
    onResetProWidgets: () -> Unit = {},
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode
    val isBn = state.prefs.language == AppLanguage.BN
    val profileCfg = state.profileConfig
    val profileAccent = mode.primaryAccent
    val isStudentMode = profileCfg.profile == ExperienceProfile.STUDENT
    val isProMode = profileCfg.profile == ExperienceProfile.PROFESSIONAL
    val proHidden = if (isProMode) state.prefs.proHiddenWidgets else emptySet()
    fun isWidgetShown(id: HomeWidgetId): Boolean =
        id in profileCfg.dashboardWidgets && id.name !in proHidden

    var showSafeDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showProCustomizeSheet by remember { mutableStateOf(false) }
    var heroMenuOpen by remember { mutableStateOf(false) }
    var selectedAccountId by remember { mutableStateOf<String?>(null) }
    var overviewRange by remember(profileCfg.profile) {
        mutableStateOf(if (profileCfg.defaultOverviewRangeDays >= 30) HomeOverviewRange.MONTH else HomeOverviewRange.WEEK)
    }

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
    val selectedAccount = remember(selectedAccountId, accMap) {
        selectedAccountId?.let { accMap[it] }
    }

    val scopedTransactions = remember(state.transactions, selectedAccount) {
        val acc = selectedAccount ?: return@remember state.transactions
        state.transactions.filter { it.accountId == acc.id || it.toAccountId == acc.id }
    }

    val activeTz = remember(state.timeZoneId) { TimeZone.getTimeZone(state.timeZoneId) }
    val monthRange = remember(state.activePeriodWindow.startMillis) {
        state.activePeriodWindow.startMillis
    }

    val heroBalanceMinor = remember(selectedAccount, state.liquidBalanceMinor, state.accountBalances) {
        if (selectedAccount == null) state.liquidBalanceMinor
        else state.accountBalances[selectedAccount.id] ?: 0L
    }
    val heroCurrency = selectedAccount?.currency ?: cur

    val heroIncomeMinor = remember(selectedAccount, scopedTransactions, state.monthIncomeMinor, monthRange) {
        if (selectedAccount == null) state.monthIncomeMinor
        else scopedTransactions
            .filter {
                it.txTimestampMillis >= monthRange &&
                    (it.txType in listOf("INCOME", "REFUND") ||
                        (it.txType == "TRANSFER" && it.toAccountId == selectedAccount.id))
            }
            .sumOf { if (selectedAccount.currency == cur) it.reportingAmountMinor else it.amountMinor }
    }
    val heroExpenseMinor = remember(selectedAccount, scopedTransactions, state.monthExpenseMinor, monthRange) {
        if (selectedAccount == null) state.monthExpenseMinor
        else scopedTransactions
            .filter {
                it.txTimestampMillis >= monthRange &&
                    (it.txType == "EXPENSE" ||
                        (it.txType == "TRANSFER" && it.accountId == selectedAccount.id))
            }
            .sumOf { if (selectedAccount.currency == cur) it.reportingAmountMinor else it.amountMinor }
    }

    val greeting = state.greetingText.ifBlank {
        GreetingEngine.greetingFor(s, state.clockNowMillis, activeTz)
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

    val overviewStats = remember(scopedTransactions, overviewRange, state.clockNowMillis, state.timeZoneId) {
        val daysCount = if (overviewRange == HomeOverviewRange.WEEK) 7 else 30
        val bucketCount = if (overviewRange == HomeOverviewRange.WEEK) 7 else 6
        val daysPerBucket = if (overviewRange == HomeOverviewRange.WEEK) 1 else 5
        val dayFmt = SimpleDateFormat(if (overviewRange == HomeOverviewRange.WEEK) "EEE" else "dd/MM", Locale.getDefault()).apply {
            timeZone = activeTz
        }
        val today = Calendar.getInstance(activeTz).apply {
            timeInMillis = state.clockNowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -(daysCount - 1)) }.timeInMillis
        val endMs = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
        val prevStartMs = startMs - daysCount * 86_400_000L

        val buckets = LongArray(bucketCount)
        val labels = Array(bucketCount) { "" }
        for (i in 0 until bucketCount) {
            val c = (today.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -(daysCount - 1) + i * daysPerBucket)
            }
            labels[i] = if (overviewRange == HomeOverviewRange.WEEK) dayFmt.format(c.time).take(2) else dayFmt.format(c.time)
        }

        var prevTotal = 0L
        val bucketSpanMs = daysPerBucket * 86_400_000L
        for (tx in scopedTransactions) {
            if (tx.txType != "EXPENSE") continue
            val ts = tx.txTimestampMillis
            if (ts in startMs until endMs) {
                val idx = ((ts - startMs) / bucketSpanMs).toInt().coerceIn(0, bucketCount - 1)
                buckets[idx] += tx.reportingAmountMinor
            } else if (ts in prevStartMs until startMs) {
                prevTotal += tx.reportingAmountMinor
            }
        }
        Triple(labels.toList().zip(buckets.toList()), buckets.sum(), prevTotal)
    }
    val seriesPoints = overviewStats.first
    val totalPeriodMinor = overviewStats.second
    val prevPeriodMinor = overviewStats.third

    HisabSkeletonHandoff(
        isLoading = !state.ready,
        skeleton = { HisabHomeSkeleton() },
    ) {
    androidx.compose.animation.AnimatedContent(
        targetState = profileCfg.profile,
        transitionSpec = {
            if (reduced) {
                androidx.compose.animation.fadeIn(tween(0)) togetherWith androidx.compose.animation.fadeOut(tween(0))
            } else {
                (androidx.compose.animation.fadeIn(HisabMotion.enterTween(HisabMotion.NAV_MS, reduced = false)) +
                    androidx.compose.animation.scaleIn(initialScale = 0.985f, animationSpec = HisabMotion.enterTween(HisabMotion.NAV_MS, reduced = false))) togetherWith
                    androidx.compose.animation.fadeOut(HisabMotion.exitTween(HisabMotion.FAST_MS, reduced = false))
            }
        },
        label = "home_profile_crossfade",
    ) { _ ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("home_scroll_list"),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = if (isProMode) 12.dp else 16.dp,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(mode.sectionGap),
    ) {
        // 1. Clean Editorial Header with Sync, Alerts, Privacy & Profile Avatar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        HisabText(
                            text = s.appTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = extra.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val aiStrings = remember(state.prefs.language) { aiAgentStringsFor(state.prefs.language) }
                        Surface(
                            onClick = onOpenAiAgent,
                            shape = RoundedCornerShape(99.dp),
                            color = extra.primarySoft,
                            border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.40f)),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .padding(end = 4.dp)
                                .testTag("home_ai_agent_btn"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = aiStrings.screenTitle,
                                    tint = extra.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                HisabText(
                                    text = aiStrings.homeAiPillLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extra.primary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                        if (state.isSyncing || state.syncError != null) {
                            HisabSyncStatusChip(
                                isSignedIn = state.currentUser != null,
                                isSyncing = state.isSyncing,
                                hasSyncError = state.syncError != null,
                                strings = s,
                                onClick = if (state.syncError != null) onRetrySync else onOpenSettings,
                                modifier = Modifier.testTag("home_sync_status_chip"),
                            )
                        }
                        Box {
                            androidx.compose.material3.IconButton(
                                onClick = {
                                    if (onOpenNotificationCenter != null) {
                                        onOpenNotificationCenter()
                                    } else {
                                        showNotificationsDialog = true
                                    }
                                },
                                modifier = Modifier.testTag("notifications_button"),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_ui_bell),
                                    contentDescription = s.notificationsTitle,
                                    tint = extra.textPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            if (state.unreadNotificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 4.dp, end = 4.dp)
                                        .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                        .clip(CircleShape)
                                        .background(extra.expense)
                                        .padding(horizontal = 4.dp)
                                        .testTag("home_unread_badge"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val badgeText = if (state.unreadNotificationCount > 99) "99+" else state.unreadNotificationCount.toString()
                                    HisabText(
                                        text = if (bnDigits) MoneyMath.toBanglaDigits(badgeText) else badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                    )
                                }
                            } else if (alerts.isNotEmpty()) {
                                val alertScale = if (reduced) {
                                    1f
                                } else {
                                    val inf = rememberInfiniteTransition(label = "alert_dot_pulse")
                                    val sAnim by inf.animateFloat(
                                        initialValue = 1f,
                                        targetValue = 1.35f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                                            repeatMode = RepeatMode.Reverse,
                                        ),
                                        label = "alert_dot_s",
                                    )
                                    sAnim
                                }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .padding(top = 8.dp, end = 8.dp)
                                        .scale(alertScale)
                                        .clip(CircleShape)
                                        .background(if (alerts.any { it.isUrgent }) extra.expense else extra.warning),
                                )
                            }
                        }
                        HisabSquashIconToggle(
                            active = masked,
                            activeIcon = Icons.Outlined.VisibilityOff,
                            inactiveIcon = Icons.Outlined.Visibility,
                            contentDescription = s.privacyMode,
                            onToggle = onTogglePrivacy,
                            tint = extra.textPrimary,
                            modifier = Modifier.testTag("toggle_privacy_button"),
                        )
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenSettings)
                                .testTag("home_profile_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            HisabAvatar(
                                displayName = state.effectiveDisplayName,
                                customPhotoDataUri = state.prefs.customAvatarDataUri.takeIf { it.isNotBlank() },
                                googlePhotoUrl = state.currentUser?.photoUrl?.toString(),
                                size = 34.dp,
                            )
                        }
                    }
                }
                AnimatedVisibility(
                    visible = state.syncError != null,
                    enter = HisabMotion.expandableEnter(reduced),
                    exit = HisabMotion.expandableExit(reduced),
                ) {
                    HisabErrorState(
                        title = s.syncErrorTitle,
                        message = s.syncErrorBody,
                        retryLabel = s.retry,
                        onRetry = onRetrySync,
                        retryTestTag = "home_sync_retry_button",
                        modifier = Modifier.testTag("home_sync_error_banner"),
                    )
                }
            }
        }

        // 2. Signature Glassmorphic Hero Balance Card (deep cobalt + OLED gradient with white ink)
        item {
            val netFlow = heroIncomeMinor - heroExpenseMinor
            val heroIncomeColor = Color(0xFF34D399)
            val heroExpenseColor = Color(0xFFF87171)
            val heroNetColor by animateColorAsState(
                targetValue = if (netFlow >= 0) heroIncomeColor else heroExpenseColor,
                animationSpec = HisabMotion.smallStateTween(reduced),
                label = "net_flow_color",
            )
            val (safeInteraction, safeScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
            val heroRevealOffsetPx = with(LocalDensity.current) { 24.dp.toPx() }

            HisabHeroGlassCard(
                contentPadding = 20.dp,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = heroReveal.value
                        translationY = (1f - heroReveal.value) * heroRevealOffsetPx
                    }
                    .velocityTilt()
                    .testTag("home_hero_card"),
            ) {
                // Header row: title + profile badge (wrapping cleanly as whole pills) with only the overflow button trailing
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        HisabText(
                            text = selectedAccount?.name ?: profileCfg.heroBalanceTitle(s),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (selectedAccount == null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = profileAccent.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, profileAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("home_hero_profile_badge"),
                            ) {
                                HisabText(
                                    text = profileCfg.title(s),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Box {
                        HisabIconActionButton(
                            icon = Icons.Outlined.MoreVert,
                            contentDescription = s.moreOptions,
                            onClick = { heroMenuOpen = true },
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.testTag("home_hero_menu_button"),
                        )
                        HisabOriginMenu(
                            expanded = heroMenuOpen,
                            onDismissRequest = { heroMenuOpen = false },
                            items = listOf(
                                HisabOriginMenuItem(
                                    label = s.viewSafeToSpend,
                                    icon = Icons.Outlined.Info,
                                    testTag = "hero_menu_safe_spend",
                                    onClick = { showSafeDialog = true },
                                ),
                                HisabOriginMenuItem(
                                    label = s.accountsTitle,
                                    icon = Icons.Outlined.AccountBalanceWallet,
                                    testTag = "hero_menu_accounts",
                                    onClick = onOpenAccounts,
                                ),
                                HisabOriginMenuItem(
                                    label = s.privacyMode,
                                    icon = if (masked) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                    testTag = "hero_menu_privacy",
                                    onClick = onTogglePrivacy,
                                ),
                                HisabOriginMenuItem(
                                    label = s.navLedger,
                                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    testTag = "hero_menu_ledger",
                                    onClick = onOpenLedger,
                                ),
                            ),
                        )
                    }
                }

                // Full-width context line so "First partial month" never wraps vertically
                if (selectedAccount != null) {
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedAccountId = null }
                            .testTag("home_reset_account_filter"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HisabText(
                                    text = s.allAccountsLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Outlined.Close, contentDescription = s.reset, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                } else {
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        HisabText(
                            text = profileCfg.heroContextLabel(s),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (state.activePeriodWindow.isPartialInitialMonth) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier.testTag("home_partial_month_badge"),
                            ) {
                                HisabText(
                                    text = s.partialFirstMonthBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                MoneyText(
                    text = MoneyMath.formatMoney(
                        heroBalanceMinor,
                        heroCurrency,
                        bnDigits,
                        privacyMasked = masked,
                    ),
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(Modifier.height(10.dp))

                // Safe-to-Spend pill placed on its own full-width row so it never compresses the title or badges
                Surface(
                    onClick = { showSafeDialog = true },
                    interactionSource = safeInteraction,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .scale(safeScale)
                        .testTag("safe_to_spend_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MoneyText(
                            text = "${MoneyMath.formatMoney(state.safeToSpend.safePerDayMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = s.safeToSpendTitle,
                            tint = Color(0xFF93C5FD),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Spacer(Modifier.height(if (isStudentMode) 16.dp else 14.dp))

                when {
                    isStudentMode -> {
                        // Student Mode: Cheerful, airy 2x2 pocket-money snapshot tiles
                        val todayStartMs = remember(state.clockNowMillis, activeTz) {
                            Calendar.getInstance(activeTz).apply {
                                timeInMillis = state.clockNowMillis
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                        }
                        val todaySpentMinor = remember(scopedTransactions, todayStartMs) {
                            scopedTransactions
                                .filter { it.txType == "EXPENSE" && it.txTimestampMillis >= todayStartMs }
                                .sumOf { it.reportingAmountMinor }
                        }
                        val totalSavedMinor = remember(state.goals) { state.goals.sumOf { it.savedMinor } }
                        val remainingBudgetMinor = state.safeToSpend.remainingBudgetMinor ?: state.safeToSpend.liquidBalanceMinor

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.testTag("student_hero_tiles")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                StudentHeroTile(
                                    label = s.studentPocketMoneyLabel,
                                    value = MoneyMath.formatMoney(heroIncomeMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                    accent = heroIncomeColor,
                                    modifier = Modifier.weight(1f),
                                )
                                StudentHeroTile(
                                    label = s.studentDailySpendLabel,
                                    value = MoneyMath.formatMoney(todaySpentMinor, cur, bnDigits, privacyMasked = masked),
                                    accent = heroExpenseColor,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                StudentHeroTile(
                                    label = s.studentRemainingBudgetLabel,
                                    value = MoneyMath.formatMoney(remainingBudgetMinor, cur, bnDigits, privacyMasked = masked),
                                    accent = mode.primaryAccent,
                                    modifier = Modifier.weight(1f),
                                )
                                StudentHeroTile(
                                    label = s.studentSavingsTotalLabel,
                                    value = MoneyMath.formatMoney(totalSavedMinor, cur, bnDigits, privacyMasked = masked),
                                    accent = mode.secondaryAccent,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                    isProMode -> {
                        // Professional Mode: Crisp executive KPI ticker strip + Income/Expense/Net row
                        val savingsRatePct = if (heroIncomeMinor > 0L) {
                            (((heroIncomeMinor - heroExpenseMinor) * 100L) / heroIncomeMinor).toInt().coerceIn(-999, 100)
                        } else 0
                        val activeAccountCount = remember(state.accounts) { state.accounts.count { !it.archived } }
                        val daysElapsed = remember(state.activePeriodWindow.startMillis, state.clockNowMillis) {
                            ((state.clockNowMillis - state.activePeriodWindow.startMillis) / 86_400_000L).coerceAtLeast(1L)
                        }
                        val dailyRunRate = heroExpenseMinor / daysElapsed

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, mode.primaryAccent.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth().testTag("pro_hero_kpi_strip"),
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                val useThreeCol = maxWidth >= 300.dp
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (useThreeCol) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            HeroMetricItem(
                                                label = "â†‘ ${s.income}",
                                                value = MoneyMath.formatMoney(heroIncomeMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                                color = heroIncomeColor,
                                                modifier = Modifier.weight(1f),
                                            )
                                            HeroMetricItem(
                                                label = "â†“ ${s.expense}",
                                                value = MoneyMath.formatMoney(heroExpenseMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                                color = heroExpenseColor,
                                                modifier = Modifier.weight(1f),
                                            )
                                            HeroMetricItem(
                                                label = s.netFlow,
                                                value = MoneyMath.formatMoney(netFlow, heroCurrency, bnDigits, showPlus = true, privacyMasked = masked),
                                                color = heroNetColor,
                                                modifier = Modifier.weight(1f),
                                                alignEnd = true,
                                            )
                                        }
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            HeroMetricItem(
                                                label = s.proSavingsRateLabel,
                                                value = "${if (bnDigits) MoneyMath.toBanglaDigits("$savingsRatePct") else "$savingsRatePct"}%",
                                                color = if (savingsRatePct >= 15) heroIncomeColor else mode.secondaryAccent,
                                                modifier = Modifier.weight(1f),
                                            )
                                            HeroMetricItem(
                                                label = s.proDailyRunRateLabel,
                                                value = MoneyMath.formatMoney(dailyRunRate, cur, bnDigits, privacyMasked = masked),
                                                color = Color.White.copy(alpha = 0.92f),
                                                modifier = Modifier.weight(1f),
                                            )
                                            HeroMetricItem(
                                                label = s.proAccountsActiveLabel,
                                                value = if (bnDigits) MoneyMath.toBanglaDigits("$activeAccountCount") else "$activeAccountCount",
                                                color = mode.primaryAccent,
                                                modifier = Modifier.weight(1f),
                                                alignEnd = true,
                                            )
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            HeroMetricItem(
                                                label = "â†‘ ${s.income}",
                                                value = MoneyMath.formatMoney(heroIncomeMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                                color = heroIncomeColor,
                                                modifier = Modifier.weight(1f),
                                            )
                                            HeroMetricItem(
                                                label = "â†“ ${s.expense}",
                                                value = MoneyMath.formatMoney(heroExpenseMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                                color = heroExpenseColor,
                                                modifier = Modifier.weight(1f),
                                                alignEnd = true,
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            HeroMetricItem(
                                                label = s.netFlow,
                                                value = MoneyMath.formatMoney(netFlow, heroCurrency, bnDigits, showPlus = true, privacyMasked = masked),
                                                color = heroNetColor,
                                                modifier = Modifier.weight(1f),
                                            )
                                            HeroMetricItem(
                                                label = s.proSavingsRateLabel,
                                                value = "${if (bnDigits) MoneyMath.toBanglaDigits("$savingsRatePct") else "$savingsRatePct"}%",
                                                color = if (savingsRatePct >= 15) heroIncomeColor else mode.secondaryAccent,
                                                modifier = Modifier.weight(1f),
                                                alignEnd = true,
                                            )
                                        }
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            HeroMetricItem(
                                                label = s.proDailyRunRateLabel,
                                                value = MoneyMath.formatMoney(dailyRunRate, cur, bnDigits, privacyMasked = masked),
                                                color = Color.White.copy(alpha = 0.92f),
                                                modifier = Modifier.weight(1f),
                                            )
                                            HeroMetricItem(
                                                label = s.proAccountsActiveLabel,
                                                value = if (bnDigits) MoneyMath.toBanglaDigits("$activeAccountCount") else "$activeAccountCount",
                                                color = mode.primaryAccent,
                                                modifier = Modifier.weight(1f),
                                                alignEnd = true,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // Personal Mode: Balanced warm-modern Income / Expense / Net summary capsule
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                if (maxWidth >= 280.dp) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        HeroMetricItem(
                                            label = "â†‘ ${s.income}",
                                            value = MoneyMath.formatMoney(heroIncomeMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                            color = heroIncomeColor,
                                            modifier = Modifier.weight(1f),
                                        )
                                        HeroMetricItem(
                                            label = "â†“ ${s.expense}",
                                            value = MoneyMath.formatMoney(heroExpenseMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                            color = heroExpenseColor,
                                            modifier = Modifier.weight(1f),
                                        )
                                        HeroMetricItem(
                                            label = s.netFlow,
                                            value = MoneyMath.formatMoney(netFlow, heroCurrency, bnDigits, showPlus = true, privacyMasked = masked),
                                            color = heroNetColor,
                                            modifier = Modifier.weight(1f),
                                            alignEnd = true,
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            HeroMetricItem(
                                                label = "â†‘ ${s.income}",
                                                value = MoneyMath.formatMoney(heroIncomeMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                                color = heroIncomeColor,
                                                modifier = Modifier.weight(1f),
                                            )
                                            HeroMetricItem(
                                                label = "â†“ ${s.expense}",
                                                value = MoneyMath.formatMoney(heroExpenseMinor, heroCurrency, bnDigits, privacyMasked = masked),
                                                color = heroExpenseColor,
                                                modifier = Modifier.weight(1f),
                                                alignEnd = true,
                                            )
                                        }
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            HisabText(
                                                text = s.netFlow,
                                                color = Color(0xFFCBD5E1),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            MoneyText(
                                                text = MoneyMath.formatMoney(netFlow, heroCurrency, bnDigits, showPlus = true, privacyMasked = masked),
                                                color = heroNetColor,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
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

        // 3. Dynamic Quick Actions driven by active ExperienceProfileConfig
        item {
            HisabStaggeredReveal(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        profileCfg.primaryQuickActions.forEach { action ->
                            when (action) {
                                HomeQuickActionId.EXPENSE -> PrimaryQuickPill(
                                    label = s.quickExpense,
                                    iconRes = R.drawable.ic_action_expense,
                                    ink = extra.expense,
                                    bg = extra.expenseSoft,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_expense_btn",
                                ) { onQuickAdd("EXPENSE", false, false) }
                                HomeQuickActionId.INCOME -> PrimaryQuickPill(
                                    label = s.quickIncome,
                                    iconRes = R.drawable.ic_action_income,
                                    ink = extra.income,
                                    bg = extra.incomeSoft,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_income_btn",
                                ) { onQuickAdd("INCOME", false, false) }
                                HomeQuickActionId.TRANSFER -> PrimaryQuickPill(
                                    label = s.quickTransfer,
                                    iconRes = R.drawable.ic_action_transfer,
                                    ink = extra.primary,
                                    bg = extra.primarySoft,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_transfer_btn",
                                ) { onQuickAdd("TRANSFER", false, false) }
                                HomeQuickActionId.GOALS -> PrimaryQuickPill(
                                    label = s.tabGoals,
                                    iconRes = R.drawable.ic_tool_goals,
                                    ink = profileAccent,
                                    bg = profileAccent.copy(alpha = 0.14f),
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_goals_btn",
                                ) { onOpenGoals() }
                                HomeQuickActionId.BUDGETS -> PrimaryQuickPill(
                                    label = s.tabBudgets,
                                    iconRes = R.drawable.ic_tool_budget,
                                    ink = extra.primary,
                                    bg = extra.primarySoft,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_budgets_btn",
                                ) { onOpenBudgets() }
                                HomeQuickActionId.DUES -> PrimaryQuickPill(
                                    label = s.tabDebts,
                                    iconRes = R.drawable.ic_tool_debts,
                                    ink = extra.warning,
                                    bg = extra.warningSoft,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_dues_btn",
                                ) { onOpenDues() }
                                HomeQuickActionId.SCAN_RECEIPT -> PrimaryQuickPill(
                                    label = s.quickScan,
                                    iconRes = R.drawable.ic_action_receipt,
                                    ink = extra.primary,
                                    bg = extra.primarySoft,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_receipt_btn",
                                ) { onQuickAdd("EXPENSE", false, true) }
                                HomeQuickActionId.VOICE -> PrimaryQuickPill(
                                    label = s.quickVoice,
                                    iconRes = R.drawable.ic_action_voice,
                                    ink = extra.primary,
                                    bg = extra.primarySoft,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_voice_btn",
                                ) { onQuickAdd("EXPENSE", true, false) }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        profileCfg.secondaryQuickActions.forEach { action ->
                            when (action) {
                                HomeQuickActionId.SCAN_RECEIPT -> SecondaryQuickPill(
                                    label = s.quickScan,
                                    iconRes = R.drawable.ic_action_receipt,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_receipt_btn",
                                ) { onQuickAdd("EXPENSE", false, true) }
                                HomeQuickActionId.VOICE -> SecondaryQuickPill(
                                    label = s.quickVoice,
                                    iconRes = R.drawable.ic_action_voice,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_voice_btn",
                                ) { onQuickAdd("EXPENSE", true, false) }
                                HomeQuickActionId.BUDGETS -> SecondaryQuickPill(
                                    label = s.tabBudgets,
                                    iconRes = R.drawable.ic_tool_budget,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_budgets_btn",
                                ) { onOpenBudgets() }
                                HomeQuickActionId.GOALS -> SecondaryQuickPill(
                                    label = s.tabGoals,
                                    iconRes = R.drawable.ic_tool_goals,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_goals_btn",
                                ) { onOpenGoals() }
                                HomeQuickActionId.DUES -> SecondaryQuickPill(
                                    label = s.tabDebts,
                                    iconRes = R.drawable.ic_tool_debts,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_dues_btn",
                                ) { onOpenDues() }
                                else -> SecondaryQuickPill(
                                    label = s.quickTransfer,
                                    iconRes = R.drawable.ic_action_transfer,
                                    modifier = Modifier.weight(1f),
                                    testTag = "quick_transfer_btn",
                                ) { onQuickAdd("TRANSFER", false, false) }
                            }
                        }
                    }
                }
            }
        }

        // Professional Mode: Compact customizable dashboard layout trigger
        if (isProMode) {
            item(key = "pro_customize_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = { showProCustomizeSheet = true },
                        shape = RoundedCornerShape(8.dp),
                        color = extra.surface,
                        border = BorderStroke(1.dp, mode.primaryAccent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("pro_customize_dashboard_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = s.proCustomizeDashboard,
                                tint = mode.primaryAccent,
                                modifier = Modifier.size(16.dp),
                            )
                            HisabText(
                                text = s.proCustomizeDashboard,
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        // 4. Interactive Accounts Overview Carousel (tap card to filter Home context)
        if (isWidgetShown(HomeWidgetId.ACCOUNTS_CAROUSEL) && state.accounts.isNotEmpty()) {
            item {
                HisabStaggeredReveal(index = 2) {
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
                                val isSelected = selectedAccountId == acc.id
                                val (accInteraction, accScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
                                val selectedLiftScale by animateFloatAsState(
                                    targetValue = if (isSelected && !reduced) 1.03f else 1f,
                                    animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
                                    label = "acc_sel_lift",
                                )
                                val cardBg by animateColorAsState(
                                    targetValue = if (isSelected) extra.primarySoft else extra.surface,
                                    animationSpec = HisabMotion.smallStateTween(reduced),
                                    label = "acc_card_bg",
                                )
                                val cardBorder by animateColorAsState(
                                    targetValue = if (isSelected) extra.secondary else extra.border,
                                    animationSpec = HisabMotion.smallStateTween(reduced),
                                    label = "acc_card_border",
                                )

                                Surface(
                                    onClick = {
                                        selectedAccountId = if (isSelected) null else acc.id
                                    },
                                    interactionSource = accInteraction,
                                    shape = RoundedCornerShape(mode.cardRadius),
                                    color = cardBg,
                                    border = BorderStroke(if (isSelected) 1.5.dp else mode.borderWidth, cardBorder),
                                    modifier = Modifier
                                        .width(if (isProMode) 156.dp else 168.dp)
                                        .animateItem()
                                        .scale(accScale * selectedLiftScale)
                                        .velocityTilt(maxDegrees = 3.2f)
                                        .testTag("home_account_card_${acc.id}"),
                                ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        HisabAccountBadge(
                                            accountType = acc.accountType,
                                            size = 34.dp,
                                            contentDescription = acc.name,
                                        )
                                        HisabText(
                                            text = acc.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = extra.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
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
        }

        // 4b. Due & Upcoming (Bills, Debts & Credit Card Due Dates)
        if (isWidgetShown(HomeWidgetId.DUES_AND_UPCOMING)) {
        item {
            val dueItems = remember(state.bills, state.debts, state.accounts, state.accountBalances) {
                HisabDueCalculator.buildDueItems(
                    bills = state.bills,
                    debts = state.debts,
                    accounts = state.accounts,
                    accountBalances = state.accountBalances,
                )
            }
            val urgentCount = remember(dueItems) {
                HisabDueCalculator.activeUrgentCount(dueItems)
            }
            val overdueCount = remember(dueItems) {
                dueItems.count { it.urgency == DueUrgency.OVERDUE }
            }
            HisabStaggeredReveal(index = 3) {
                HomeDuesCard(
                    items = dueItems,
                    urgentCount = urgentCount,
                    overdueCount = overdueCount,
                    s = s,
                    cur = cur,
                    bnDigits = bnDigits,
                    masked = masked,
                    onOpenDues = onOpenDues,
                    onOpenBills = onOpenBills,
                    onMarkBillPaid = onMarkBillPaid,
                )
            }
        }
        }

        // 5. Spending Snapshot with 7D/30D Toggle, Period Delta & Accessible Data Table
        val overallBudget = state.budgets.firstOrNull { it.categoryId == null } ?: state.budgets.firstOrNull()
        if (isWidgetShown(HomeWidgetId.SPENDING_CHART) && (totalPeriodMinor > 0L || overallBudget != null)) {
            item {
                val chartTableRows = remember(seriesPoints, cur, bnDigits, masked, extra.expense) {
                    seriesPoints.map { (lbl, amt) ->
                        HisabChartTableRow(
                            label = lbl,
                            primaryValue = MoneyMath.formatMoney(amt, cur, bnDigits, privacyMasked = masked),
                            accentColor = if (amt > 0L) extra.expense else null,
                        )
                    }
                }

                HisabStaggeredReveal(index = 3) {
                HisabChartContainer(
                    title = if (overviewRange == HomeOverviewRange.WEEK) s.weeklyChartTitle else s.monthlyChartTitle,
                    subtitle = selectedAccount?.name ?: s.spendingOverview,
                    tableRows = if (totalPeriodMinor > 0L) chartTableRows else emptyList(),
                    toggleContentDescription = s.toggleTableView,
                    headerTrailing = {
                        if (totalPeriodMinor > 0L) {
                            HisabPillGlideGroup(
                                options = listOf(
                                    HomeOverviewRange.WEEK to s.period7Days,
                                    HomeOverviewRange.MONTH to s.period30Days,
                                ),
                                selected = overviewRange,
                                onSelect = { overviewRange = it },
                                optionTestTags = mapOf(
                                    HomeOverviewRange.WEEK to "home_range_7d",
                                    HomeOverviewRange.MONTH to "home_range_30d",
                                ),
                                compact = true,
                                modifier = Modifier.widthIn(min = 128.dp, max = 200.dp),
                            )
                        }
                    },
                ) {
                    if (totalPeriodMinor > 0L) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MoneyText(
                                text = MoneyMath.formatMoney(totalPeriodMinor, cur, bnDigits, privacyMasked = masked),
                                color = extra.expense,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            if (prevPeriodMinor > 0L) {
                                val deltaPct = (((totalPeriodMinor - prevPeriodMinor) * 100L) / prevPeriodMinor).toInt()
                                val sign = if (deltaPct > 0) "+" else ""
                                val pctTxt = "$sign${if (bnDigits) MoneyMath.toBanglaDigits("$deltaPct") else "$deltaPct"}%"
                                HisabMetricBadge(
                                    label = pctTxt,
                                    tone = if (deltaPct <= 0) MetricTone.INCOME else MetricTone.EXPENSE,
                                    icon = if (deltaPct <= 0) Icons.AutoMirrored.Outlined.TrendingDown else Icons.AutoMirrored.Outlined.TrendingUp,
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        val maxDay = seriesPoints.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L
                        val barGradientTop = extra.secondary
                        val barGradientBottom = extra.brandPrimary
                        val todayBarTop = extra.expense
                        val todayBarBottom = extra.destructive
                        val baselineColor = extra.border
                        val barReveal = remember { Animatable(if (reduced) 1f else 0f) }
                        LaunchedEffect(totalPeriodMinor, overviewRange, reduced) {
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
                                .height(92.dp),
                        ) {
                            val count = seriesPoints.size
                            val slotW = size.width / count
                            val barW = (slotW * 0.44f).coerceAtMost(24.dp.toPx())
                            drawLine(
                                color = baselineColor,
                                start = Offset(0f, size.height),
                                end = Offset(size.width, size.height),
                                strokeWidth = 1.dp.toPx(),
                            )
                            seriesPoints.forEachIndexed { idx, (_, amt) ->
                                if (amt > 0L) {
                                    val left = idx * slotW + (slotW - barW) / 2f
                                    val ratio = (amt.toFloat() / maxDay.toFloat()).coerceIn(0.08f, 1f)
                                    val h = size.height * ratio * barReveal.value
                                    val isLatest = idx == count - 1
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            colors = if (isLatest) listOf(todayBarTop, todayBarBottom) else listOf(barGradientTop, barGradientBottom),
                                            startY = size.height - h,
                                            endY = size.height,
                                        ),
                                        topLeft = Offset(left, size.height - h),
                                        size = Size(barW, h),
                                        cornerRadius = CornerRadius(mode.chartBarCornerRadiusDp.dp.toPx(), mode.chartBarCornerRadiusDp.dp.toPx()),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            seriesPoints.forEachIndexed { idx, (label, _) ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    HisabText(
                                        text = if (bnDigits) MoneyMath.toBanglaDigits(label) else label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx == seriesPoints.lastIndex) extra.textPrimary else extra.textSecondary,
                                        fontWeight = if (idx == seriesPoints.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }

                    if (overallBudget != null) {
                        if (totalPeriodMinor > 0L) {
                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = extra.border)
                            Spacer(Modifier.height(14.dp))
                        }
                        val spent = state.budgetSpentMap[overallBudget.id] ?: 0L
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenBudgets)
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HisabText(
                                overallBudget.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = extra.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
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
        }

        // 6. Explainable Smart Insight Callout
        if (isWidgetShown(HomeWidgetId.SMART_INSIGHT) && state.insights.isNotEmpty()) {
            item {
                val topInsight = state.insights.first()
                HisabStaggeredReveal(index = 4) {
                HisabCard(
                    containerColor = if (topInsight.isWarning) extra.warningSoft else extra.surface,
                    borderColor = if (topInsight.isWarning) extra.warning.copy(alpha = 0.45f) else extra.glassBorder,
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (topInsight.isWarning) extra.warning.copy(alpha = 0.22f) else extra.primarySoft)
                                .border(
                                    1.dp,
                                    (if (topInsight.isWarning) extra.warning else extra.primary).copy(alpha = 0.3f),
                                    RoundedCornerShape(10.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(if (topInsight.isWarning) R.drawable.ic_mood_cautious else R.drawable.ic_ui_insight),
                                contentDescription = null,
                                tint = if (topInsight.isWarning) extra.warning else extra.primary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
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
        }

        // Profile-aware sections (Student Essentials, Savings Goals Snapshot, Contextual Tip, All Tools Shortcut)
        if (HomeWidgetId.EDUCATION_FOCUS in profileCfg.dashboardWidgets) {
            item(key = "widget_education_focus") {
                HisabStaggeredReveal(index = 2) {
                    EducationFocusCard(
                        transactions = scopedTransactions,
                        categories = state.categories,
                        monthStartMillis = monthRange,
                        currency = cur,
                        isBangla = isBn,
                        bnDigits = bnDigits,
                        masked = masked,
                        accent = profileAccent,
                        s = s,
                        onAddExpense = { onQuickAdd("EXPENSE", false, false) },
                    )
                }
            }
        }

        if (HomeWidgetId.SAVINGS_GOALS in profileCfg.dashboardWidgets) {
            item(key = "widget_savings_goals") {
                HisabStaggeredReveal(index = 3) {
                    SavingsGoalsSnapshotCard(
                        goals = state.goals,
                        currency = cur,
                        bnDigits = bnDigits,
                        masked = masked,
                        accent = profileAccent,
                        s = s,
                        onOpenGoals = onOpenGoals,
                    )
                }
            }
        }

        // 7. Recent Transactions â€” clean grouped Swiss ledger card
        if (isWidgetShown(HomeWidgetId.RECENT_TRANSACTIONS)) {
        item {
            HisabStaggeredReveal(index = 5) {
                HisabSectionHeader(
                    title = s.recentTransactions,
                    actionLabel = if (scopedTransactions.isNotEmpty()) s.seeAll else null,
                    onActionClick = onOpenLedger,
                )
            }
        }

        if (scopedTransactions.isEmpty()) {
            item {
                HisabStaggeredReveal(index = 5) {
                    HisabCard {
                        BrandedEmptyState(
                            title = profileCfg.emptyTxTitle(s),
                            body = profileCfg.emptyTxBody(s),
                            kind = EmptyStateKind.NO_TRANSACTIONS,
                            ctaLabel = s.addFirstTransaction,
                            onCtaClick = { onQuickAdd("EXPENSE", false, false) },
                        )
                    }
                }
            }
        } else {
            item {
                val recent = scopedTransactions.take(profileCfg.recentTxLimit)
                HisabStaggeredReveal(index = 5) {
                    HisabCard(
                        contentPadding = 0.dp,
                        modifier = Modifier.animateContentSize(HisabMotion.intSizeTween(reduced)),
                    ) {
                        recent.forEachIndexed { idx, tx ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = extra.border,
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

        if (isWidgetShown(HomeWidgetId.PROFILE_TIP)) {
            item(key = "widget_profile_tip") {
                HisabStaggeredReveal(index = 6) {
                    ProfileTipCard(
                        config = profileCfg,
                        s = s,
                        onActionClick = {
                            when (profileCfg.profile) {
                                com.example.core.ExperienceProfile.STUDENT -> onOpenBudgets()
                                com.example.core.ExperienceProfile.PROFESSIONAL -> onOpenDues()
                                com.example.core.ExperienceProfile.PERSONAL -> onOpenBudgets()
                            }
                        },
                    )
                }
            }
        }

        if (HomeWidgetId.ALL_TOOLS_SHORTCUT in profileCfg.dashboardWidgets) {
            item(key = "widget_all_tools_shortcut") {
                HisabStaggeredReveal(index = 7) {
                    AllToolsShortcutCard(
                        s = s,
                        onOpenAllTools = onOpenMore,
                    )
                }
            }
        }
    }
    }
    }

    if (showSafeDialog) {
        val bd = state.safeToSpend
        val daysStr = if (bnDigits) MoneyMath.toBanglaDigits("${bd.daysRemaining}") else "${bd.daysRemaining}"
        val periodLabel = FinancialPeriodEngine.formatShortDateRange(
            state.activePeriodWindow.startMillis,
            state.activePeriodWindow.endExclusiveMillis,
            isBn,
            activeTz,
        )
        AlertDialog(
            onDismissRequest = { showSafeDialog = false },
            containerColor = extra.elevated,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(
                        text = s.safeToSpendTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = extra.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (bd.onTrack) extra.incomeSoft else extra.warningSoft,
                        border = BorderStroke(1.dp, (if (bd.onTrack) extra.income else extra.warning).copy(alpha = 0.35f)),
                    ) {
                        HisabText(
                            text = if (bd.onTrack) s.budgetOnTrackLabel else s.budgetWatchPaceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bd.onTrack) extra.income else extra.warning,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HisabText(
                        text = periodLabel + if (state.activePeriodWindow.isPartialInitialMonth) " Â· ${s.partialFirstMonthBadge}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textSecondary,
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extra.subtleSurface,
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BreakdownRow(
                                s.basicSafeToSpendLabel,
                                "${MoneyMath.formatMoney(bd.basicSafePerDayMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                            )
                            HisabText(
                                text = s.basicSafeFormulaNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extra.primarySoft,
                        border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BreakdownRow(
                                s.adjustedSafeToSpendLabel,
                                "${MoneyMath.formatMoney(bd.adjustedSafePerDayMinor, cur, bnDigits, privacyMasked = masked)}${s.perDaySuffix}",
                            )
                            HisabText(
                                text = s.adjustedSafeFormulaNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.primary,
                            )
                        }
                    }
                    HorizontalDivider(color = extra.border.copy(alpha = 0.6f))
                    BreakdownRow(s.liquidBalance, MoneyMath.formatMoney(bd.liquidBalanceMinor, cur, bnDigits, privacyMasked = masked))
                    bd.remainingBudgetMinor?.let { rem ->
                        BreakdownRow(
                            bd.activeBudgetName?.let { "$it (${s.remaining})" } ?: s.remaining,
                            MoneyMath.formatMoney(rem, cur, bnDigits, privacyMasked = masked),
                        )
                    }
                    BreakdownRow("âˆ’ ${s.committedBills}", MoneyMath.formatMoney(bd.upcomingBillsMinor, cur, bnDigits, privacyMasked = masked))
                    BreakdownRow("âˆ’ ${s.savingsReserved}", MoneyMath.formatMoney(bd.savingsReserveMinor, cur, bnDigits, privacyMasked = masked))
                    BreakdownRow("Ã· ${s.budgetDaysRemainingLabel}", daysStr)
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
            containerColor = extra.elevated,
            title = { HisabText(s.notificationsTitle, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary) },
            text = {
                if (alerts.isEmpty()) {
                    HisabText(s.noNotifications, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        alerts.forEach { alert ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (alert.isUrgent) extra.expenseSoft else extra.warningSoft,
                                border = BorderStroke(1.dp, (if (alert.isUrgent) extra.expense else extra.warning).copy(alpha = 0.3f)),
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

    if (showProCustomizeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val customizableWidgets = listOf(
            HomeWidgetId.ACCOUNTS_CAROUSEL to s.profileWidgetAccounts,
            HomeWidgetId.DUES_AND_UPCOMING to s.profileWidgetDues,
            HomeWidgetId.SPENDING_CHART to s.profileWidgetChart,
            HomeWidgetId.SMART_INSIGHT to s.profileWidgetInsights,
            HomeWidgetId.RECENT_TRANSACTIONS to s.profileWidgetRecent,
            HomeWidgetId.PROFILE_TIP to s.profileProfessionalTipTitle,
        )
        ModalBottomSheet(
            onDismissRequest = { showProCustomizeSheet = false },
            sheetState = sheetState,
            containerColor = extra.elevated,
            modifier = Modifier.testTag("pro_customize_sheet"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(s.proCustomizeDashboard, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary, fontWeight = FontWeight.Bold)
                    TextButton(
                        onClick = onResetProWidgets,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("pro_customize_reset_btn"),
                    ) {
                        HisabText(s.proResetLayout, style = MaterialTheme.typography.labelLarge, color = mode.primaryAccent)
                    }
                }
                HisabText(s.proCustomizeDashboardSubtitle, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                Spacer(Modifier.height(4.dp))
                customizableWidgets.forEach { (wid, label) ->
                    val visible = wid.name !in state.prefs.proHiddenWidgets
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extra.surface,
                        border = BorderStroke(1.dp, if (visible) mode.primaryAccent.copy(alpha = 0.35f) else extra.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HisabText(label, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                            Switch(
                                checked = visible,
                                onCheckedChange = { onToggleProWidget(wid.name) },
                                modifier = Modifier.testTag("pro_widget_toggle_${wid.name.lowercase()}"),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StudentHeroTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            HisabText(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            MoneyText(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun HomeDuesCard(
    items: List<HisabDueSummaryItem>,
    urgentCount: Int,
    overdueCount: Int,
    s: com.example.i18n.HisabStrings,
    cur: String,
    bnDigits: Boolean,
    masked: Boolean,
    onOpenDues: () -> Unit,
    onOpenBills: () -> Unit,
    onMarkBillPaid: (RecurringBillEntity) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }

    HisabCard(
        elevated = overdueCount > 0,
        borderColor = when {
            overdueCount > 0 -> extra.expense.copy(alpha = 0.45f)
            urgentCount > 0 -> extra.warning.copy(alpha = 0.40f)
            else -> null
        },
        modifier = Modifier
            .fillMaxWidth()
            .velocityTilt(maxDegrees = 3.5f)
            .testTag("home_dues_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                HisabToolBadge(
                    iconRes = if (overdueCount > 0) R.drawable.ic_tool_bills else R.drawable.ic_tool_debts,
                    iconTint = if (overdueCount > 0) extra.expense else if (urgentCount > 0) extra.warning else extra.primary,
                    iconBg = if (overdueCount > 0) extra.expenseSoft else if (urgentCount > 0) extra.warningSoft else extra.primarySoft,
                    size = 38.dp,
                    contentDescription = s.upcomingDuesTitle,
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HisabText(
                            text = s.upcomingDuesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = extra.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (items.isNotEmpty()) {
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (overdueCount > 0) extra.expenseSoft else extra.primarySoft,
                                border = BorderStroke(
                                    1.dp,
                                    (if (overdueCount > 0) extra.expense else extra.primary).copy(alpha = 0.3f),
                                ),
                            ) {
                                HisabText(
                                    text = if (bnDigits) MoneyMath.toBanglaDigits("${items.size}") else "${items.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (overdueCount > 0) extra.expense else extra.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    if (overdueCount > 0) {
                        val reducedDues = LocalReducedMotion.current
                        val pulseAlpha = if (reducedDues) {
                            1f
                        } else {
                            val inf = rememberInfiniteTransition(label = "dues_overdue_pulse")
                            val a by inf.animateFloat(
                                initialValue = 0.45f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse,
                                ),
                                label = "dues_dot_alpha",
                            )
                            a
                        }
                        val ovText = if (bnDigits) MoneyMath.toBanglaDigits("$overdueCount") else "$overdueCount"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .graphicsLayer {
                                        alpha = pulseAlpha
                                        val s = 0.85f + 0.28f * pulseAlpha
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .clip(CircleShape)
                                    .background(extra.expense),
                            )
                            HisabText(
                                text = "$ovText ${s.overdue}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.expense,
                            )
                        }
                    } else if (urgentCount > 0) {
                        val urgText = if (bnDigits) MoneyMath.toBanglaDigits("$urgentCount") else "$urgentCount"
                        HisabText(
                            text = "$urgText Â· ${s.dueSoon7Days}",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.warning,
                        )
                    }
                }
            }
            TextButton(
                onClick = onOpenDues,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("home_dues_see_all"),
            ) {
                HisabText(
                    text = s.seeAll,
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.primary,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (items.isEmpty()) {
            HisabText(
                text = s.noDuesYet,
                style = MaterialTheme.typography.titleSmall,
                color = extra.textPrimary,
            )
            Spacer(Modifier.height(2.dp))
            HisabText(
                text = s.noDuesSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = extra.textSecondary,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = onOpenBills,
                    shape = RoundedCornerShape(12.dp),
                    color = extra.warningSoft,
                    border = BorderStroke(1.dp, extra.warning.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("home_dues_add_bill"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        HisabText(
                            text = s.addDueBill,
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.warning,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Surface(
                    onClick = onOpenDues,
                    shape = RoundedCornerShape(12.dp),
                    color = extra.primarySoft,
                    border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("home_dues_add_debt"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        HisabText(
                            text = s.addDueDebt,
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.take(3).forEachIndexed { idx, due ->
                    if (idx > 0) {
                        HorizontalDivider(color = extra.border.copy(alpha = 0.55f))
                    }
                    val badgeColor = when (due.urgency) {
                        DueUrgency.OVERDUE -> extra.expense
                        DueUrgency.TODAY -> extra.warning
                        DueUrgency.SOON -> extra.warning
                        else -> extra.textSecondary
                    }
                    val statusLabel = when {
                        due.daysDelta == null -> s.noDueDate
                        due.daysDelta < 0 -> s.formatOverdueDays(-due.daysDelta, bnDigits)
                        due.daysDelta == 0 -> s.dueTodayLabel
                        due.daysDelta <= 7 -> s.formatDueInDays(due.daysDelta, bnDigits)
                        due.cardDueDay != null -> s.formatCardDueDay(due.cardDueDay, bnDigits)
                        due.dueMillis != null -> "${s.dueDate}: ${dateFmt.format(Date(due.dueMillis))}"
                        else -> s.noDueDate
                    }
                    val kindTag = when (due.kind) {
                        DueItemKind.BILL -> s.tabBills
                        DueItemKind.DEBT_LENT -> s.owedToYou
                        DueItemKind.DEBT_BORROWED -> s.youOwe
                        DueItemKind.CREDIT_CARD -> s.creditCards
                    }
                    val amountColor = when (due.kind) {
                        DueItemKind.DEBT_LENT -> extra.income
                        else -> if (due.urgency == DueUrgency.OVERDUE) extra.expense else extra.textPrimary
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (due.kind == DueItemKind.BILL) onOpenBills() else onOpenDues()
                            }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            HisabText(
                                text = due.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = extra.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            HisabText(
                                text = "$kindTag Â· $statusLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MoneyText(
                                text = MoneyMath.formatMoney(due.amountMinor, due.currency.ifBlank { cur }, bnDigits, privacyMasked = masked),
                                style = MaterialTheme.typography.titleSmall,
                                color = amountColor,
                                fontWeight = FontWeight.Bold,
                            )
                            if (due.billRef != null) {
                                Surface(
                                    onClick = { onMarkBillPaid(due.billRef) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = extra.incomeSoft,
                                    border = BorderStroke(1.dp, extra.income.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("home_due_pay_${due.billRef.id}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        HisabText(
                                            text = s.markPaid,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extra.income,
                                            fontWeight = FontWeight.SemiBold,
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
}

@Composable
private fun HeroMetricItem(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
    ) {
        HisabText(
            text = label,
            color = Color(0xFFCBD5E1),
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
private fun PeriodChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val extra = LocalHisabExtraColors.current
    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_BUTTON)
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (selected) extra.primarySoft else extra.subtleSurface,
            border = BorderStroke(1.dp, if (selected) extra.secondary else extra.border),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                HisabText(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) extra.primary else extra.textSecondary,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun PrimaryQuickPill(
    label: String,
    @DrawableRes iconRes: Int,
    ink: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_BUTTON)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(mode.controlRadius),
        color = extra.surface,
        border = BorderStroke(mode.borderWidth, extra.border),
        modifier = modifier
            .defaultMinSize(minHeight = 68.dp)
            .scale(scale)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val iconShape = when (mode.profile) {
                ExperienceProfile.STUDENT -> CircleShape
                ExperienceProfile.PERSONAL -> RoundedCornerShape(11.dp)
                ExperienceProfile.PROFESSIONAL -> RoundedCornerShape(7.dp)
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(iconShape)
                    .background(bg)
                    .border(1.dp, ink.copy(alpha = 0.28f), iconShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(21.dp),
                )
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
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_BUTTON)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(mode.controlRadius),
        color = extra.subtleSurface,
        border = BorderStroke(mode.borderWidth, extra.border),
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
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = extra.primary,
                modifier = Modifier.size(20.dp),
            )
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HisabText(
            label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        MoneyText(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

