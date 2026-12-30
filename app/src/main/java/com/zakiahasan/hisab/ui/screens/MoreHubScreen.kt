package com.zakiahasan.hisab.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.core.MoreToolId
import com.zakiahasan.hisab.ui.HisabUiState
import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.HisabToolBadge
import com.zakiahasan.hisab.ui.components.MoneyText
import com.zakiahasan.hisab.ui.components.HisabDueCalculator
import com.zakiahasan.hisab.ui.components.DueUrgency
import com.zakiahasan.hisab.ui.components.rememberPressScale
import com.zakiahasan.hisab.ui.components.velocityTilt
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalHisabModeDesignSystem
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.zakiahasan.hisab.i18n.friendsAndTransitionStringsFor

@Composable
fun MoreHubScreen(
    state: HisabUiState,
    onOpenPlan: (initialTab: Int) -> Unit,
    onOpenJournal: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenSharedSplitter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenThemes: () -> Unit = {},
    onOpenRewards: () -> Unit = {},
    onOpenFriends: () -> Unit = {},
    onOpenAiAgent: (startVoice: Boolean) -> Unit = {},
) {
    val s = state.strings
    val fs = friendsAndTransitionStringsFor(state.prefs.language)
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("more_hub_list"),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = 16.dp,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(mode.sectionGap),
    ) {
        // Editorial Screen Title + Active Experience Profile Pill
        item {
            val profileCfg = state.profileConfig
            val profileAccent = mode.primaryAccent
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(
                        text = s.moreHubTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = extra.textPrimary,
                    )
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(mode.controlRadius),
                        color = profileAccent.copy(alpha = 0.14f),
                        border = BorderStroke(mode.borderWidth, profileAccent.copy(alpha = 0.36f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("more_active_profile_chip"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                painter = painterResource(profileCfg.iconRes),
                                contentDescription = null,
                                tint = profileAccent,
                                modifier = Modifier.size(16.dp),
                            )
                            HisabText(
                                text = profileCfg.title(s),
                                style = MaterialTheme.typography.labelMedium,
                                color = profileAccent,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        // Compact Account / Sync Summary Card
        item {
            val syncKey = when {
                state.isSyncing -> "syncing"
                state.syncError != null -> "error"
                state.currentUser != null -> "synced"
                else -> "offline"
            }
            HisabStaggeredReveal(index = 0) {
            PremiumCard(
                onClick = onOpenSettings,
                elevated = true,
                contentPadding = 16.dp,
                modifier = Modifier
                    .velocityTilt(maxDegrees = 4.0f)
                    .testTag("more_sync_summary_card"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = syncKey,
                            transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                            label = "more_sync_icon",
                        ) { mode ->
                            val iconBg = when (mode) {
                                "syncing" -> extra.primarySoft
                                "error" -> extra.expenseSoft
                                "synced" -> extra.incomeSoft
                                else -> extra.primarySoft
                            }
                            val iconRim = when (mode) {
                                "error" -> extra.expense.copy(alpha = 0.28f)
                                "synced" -> extra.income.copy(alpha = 0.28f)
                                else -> extra.primary.copy(alpha = 0.28f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iconBg)
                                    .border(1.dp, iconRim, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (mode == "syncing") {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = extra.primary,
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(if (mode == "synced") R.drawable.ic_status_synced else R.drawable.ic_status_offline),
                                        contentDescription = null,
                                        tint = when (mode) {
                                            "error" -> extra.expense
                                            "synced" -> extra.income
                                            else -> extra.primary
                                        },
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            HisabText(
                                text = state.currentUser?.displayName ?: state.currentUser?.email ?: s.continueWithGoogle,
                                style = MaterialTheme.typography.titleMedium,
                                color = extra.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val secondaryLabel = when (syncKey) {
                                "syncing" -> s.loading
                                "error" -> s.syncErrorTitle
                                "synced" -> state.currentUser?.email ?: s.syncedStatus
                                else -> s.backupRestore
                            }
                            if (secondaryLabel != (state.currentUser?.displayName ?: state.currentUser?.email ?: s.continueWithGoogle)) {
                                Spacer(Modifier.height(2.dp))
                                HisabText(
                                    text = secondaryLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (syncKey == "error") extra.expense else extra.textSecondary,
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = s.settings,
                        tint = extra.textSecondary,
                    )
                }
            }
            }
        }

        // Highlighted Hisab AI Assistant Entry
        item {
            val aiS = com.zakiahasan.hisab.i18n.aiAgentStringsFor(state.prefs.language)
            PremiumCard(
                contentPadding = 16.dp,
                cornerRadius = mode.cardRadius,
                borderColor = extra.primary.copy(alpha = 0.28f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAiAgent(false) }
                    .testTag("more_item_ai_agent"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(extra.primarySoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = aiS.moreRowTitle,
                            tint = extra.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        HisabText(
                            text = aiS.moreRowTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        HisabText(
                            text = aiS.moreRowSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        onClick = { onOpenAiAgent(true) },
                        shape = RoundedCornerShape(12.dp),
                        color = extra.primarySoft,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("more_ai_voice_btn"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Mic,
                                contentDescription = aiS.speakButton,
                                tint = extra.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Financial Tools Group
        item {
            HisabStaggeredReveal(index = 1) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HisabText(
                    text = s.moreSectionTools,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                PremiumCard(contentPadding = 0.dp) {
                    Column {
                        val dueItems = HisabDueCalculator.buildDueItems(
                            bills = state.bills,
                            debts = state.debts,
                            accounts = state.accounts,
                            accountBalances = state.accountBalances,
                        )
                        val overdueCount = dueItems.count { it.urgency == DueUrgency.OVERDUE }
                        val orderedTools = state.profileConfig.moreToolOrder
                            .filter { it in listOf(MoreToolId.PLAN_BUDGETS, MoreToolId.DUES_DEBTS, MoreToolId.RECURRING, MoreToolId.JOURNAL, MoreToolId.SPLITTER) }
                            .ifEmpty {
                                listOf(MoreToolId.PLAN_BUDGETS, MoreToolId.DUES_DEBTS, MoreToolId.RECURRING, MoreToolId.JOURNAL, MoreToolId.SPLITTER)
                            }
                        orderedTools.forEachIndexed { idx, tool ->
                            if (idx > 0) {
                                HorizontalDivider(color = extra.border.copy(alpha = 0.75f), modifier = Modifier.padding(horizontal = 16.dp))
                            }
                            when (tool) {
                                MoreToolId.PLAN_BUDGETS -> MoreDestinationRow(
                                    title = s.navPlan,
                                    subtitle = s.planAndBudgetsDesc,
                                    iconRes = R.drawable.ic_tool_budget,
                                    iconTint = extra.primary,
                                    iconBg = extra.primarySoft,
                                    badge = if (state.budgets.isNotEmpty()) "${state.budgets.size}" else null,
                                    onClick = { onOpenPlan(state.profileConfig.recommendedPlanTab.let { if (it == 3) 3 else 0 }) },
                                    testTag = "more_item_plan",
                                )
                                MoreToolId.DUES_DEBTS -> MoreDestinationRow(
                                    title = s.duesAndDebtsTitle,
                                    subtitle = if (overdueCount > 0) {
                                        val ovNum = if (bnDigits) MoneyMath.toBanglaDigits("$overdueCount") else "$overdueCount"
                                        "$ovNum ${s.overdue} · ${s.duesAndDebtsDesc}"
                                    } else s.duesAndDebtsDesc,
                                    iconRes = R.drawable.ic_tool_debts,
                                    iconTint = if (overdueCount > 0) extra.expense else extra.primary,
                                    iconBg = if (overdueCount > 0) extra.expenseSoft else extra.primarySoft,
                                    badge = if (dueItems.isNotEmpty()) {
                                        if (bnDigits) MoneyMath.toBanglaDigits("${dueItems.size}") else "${dueItems.size}"
                                    } else null,
                                    badgeUrgent = overdueCount > 0,
                                    onClick = { onOpenPlan(2) },
                                    testTag = "more_item_dues",
                                )
                                MoreToolId.RECURRING -> MoreDestinationRow(
                                    title = s.recurringPaymentsTitle,
                                    subtitle = s.recurringPaymentsDesc,
                                    iconRes = R.drawable.ic_tool_bills,
                                    iconTint = extra.warning,
                                    iconBg = extra.warningSoft,
                                    badge = if (state.bills.isNotEmpty()) "${state.bills.size}" else null,
                                    onClick = onOpenRecurring,
                                    testTag = "more_item_recurring",
                                )
                                MoreToolId.JOURNAL -> MoreDestinationRow(
                                    title = s.navJournal,
                                    subtitle = s.journalDesc,
                                    iconRes = R.drawable.ic_tool_journal,
                                    iconTint = extra.transfer,
                                    iconBg = extra.transferSoft,
                                    badge = if (state.journal.isNotEmpty()) "${state.journal.size}" else null,
                                    onClick = onOpenJournal,
                                    testTag = "more_item_journal",
                                )
                                MoreToolId.SPLITTER -> MoreDestinationRow(
                                    title = s.sharedSettlement,
                                    subtitle = s.sharedExpensesDesc,
                                    iconRes = R.drawable.ic_tool_splitter,
                                    iconTint = extra.income,
                                    iconBg = extra.incomeSoft,
                                    onClick = onOpenSharedSplitter,
                                    testTag = "more_item_splitter",
                                )
                                else -> Unit
                            }
                        }
                    }
                }
            }
            }
        }

        // Accounts & Preferences Group
        item {
            HisabStaggeredReveal(index = 2) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HisabText(
                    text = s.moreSectionSystem,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                PremiumCard(contentPadding = 0.dp) {
                    Column {
                        MoreDestinationRow(
                            title = s.accountsTitle,
                            subtitle = s.accountsAndWalletsDesc,
                            iconRes = R.drawable.ic_tool_accounts,
                            iconTint = extra.income,
                            iconBg = extra.incomeSoft,
                            trailingContent = {
                                MoneyText(
                                    text = MoneyMath.formatMoney(state.liquidBalanceMinor, cur, bnDigits, privacyMasked = masked),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extra.textPrimary,
                                )
                            },
                            onClick = onOpenAccounts,
                            testTag = "more_item_accounts",
                        )
                        HorizontalDivider(color = extra.border.copy(alpha = 0.75f), modifier = Modifier.padding(horizontal = 16.dp))
                        val incomingFriendCount = state.socialState.incomingFriendRequests.size
                        MoreDestinationRow(
                            title = fs.friendsScreenTitle,
                            subtitle = fs.moreFriendsEntryDesc,
                            iconRes = R.drawable.ic_tool_splitter,
                            iconTint = extra.primary,
                            iconBg = extra.primarySoft,
                            badge = if (incomingFriendCount > 0) {
                                if (bnDigits) MoneyMath.toBanglaDigits("$incomingFriendCount") else "$incomingFriendCount"
                            } else null,
                            badgeUrgent = incomingFriendCount > 0,
                            onClick = onOpenFriends,
                            testTag = "more_item_friends",
                        )
                        HorizontalDivider(color = extra.border.copy(alpha = 0.75f), modifier = Modifier.padding(horizontal = 16.dp))
                        MoreDestinationRow(
                            title = s.themeStudioTitle,
                            subtitle = s.themeStudioDesc,
                            iconRes = R.drawable.ic_tool_themes,
                            iconTint = extra.primary,
                            iconBg = extra.primarySoft,
                            onClick = onOpenThemes,
                            testTag = "more_item_themes",
                        )
                        HorizontalDivider(color = extra.border.copy(alpha = 0.75f), modifier = Modifier.padding(horizontal = 16.dp))
                        MoreDestinationRow(
                            title = s.rewardsCenterTitle,
                            subtitle = s.rewardsCenterDesc,
                            iconRes = R.drawable.ic_tool_rewards,
                            iconTint = extra.accent,
                            iconBg = extra.incomeSoft,
                            onClick = onOpenRewards,
                            testTag = "more_item_rewards",
                        )
                        HorizontalDivider(color = extra.border.copy(alpha = 0.75f), modifier = Modifier.padding(horizontal = 16.dp))
                        MoreDestinationRow(
                            title = s.settings,
                            subtitle = s.settingsDesc,
                            iconRes = R.drawable.ic_tool_settings,
                            iconTint = extra.textPrimary,
                            iconBg = extra.subtleSurface,
                            onClick = onOpenSettings,
                            testTag = "more_item_settings",
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun MoreDestinationRow(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    testTag: String,
    badge: String? = null,
    badgeUrgent: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val extra = LocalHisabExtraColors.current
    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .scale(scale)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HisabToolBadge(
            iconRes = iconRes,
            iconTint = iconTint,
            iconBg = iconBg,
            size = 44.dp,
            contentDescription = title,
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            HisabText(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = extra.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            HisabText(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (badgeUrgent) extra.expense else extra.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        if (trailingContent != null) {
            trailingContent()
            Spacer(Modifier.width(6.dp))
        } else if (badge != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (badgeUrgent) extra.expenseSoft else extra.subtleSurface,
                border = BorderStroke(1.dp, if (badgeUrgent) extra.expense.copy(alpha = 0.4f) else extra.border),
            ) {
                HisabText(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (badgeUrgent) extra.expense else extra.textSecondary,
                    fontWeight = if (badgeUrgent) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Spacer(Modifier.width(6.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = extra.textSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}
