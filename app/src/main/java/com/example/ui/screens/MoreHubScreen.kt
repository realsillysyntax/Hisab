package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.MoneyMath
import com.example.ui.HisabUiState
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabText
import com.example.ui.components.MoneyText
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors

@Composable
fun MoreHubScreen(
    state: HisabUiState,
    onOpenPlan: (initialTab: Int) -> Unit,
    onOpenJournal: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenSharedSplitter: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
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
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Editorial Screen Title
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HisabText(
                    text = s.moreHubTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = extra.textPrimary,
                )
                HisabText(
                    text = s.moreHubSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
        }

        // Compact Account / Sync Summary Card
        item {
            HisabCard(
                onClick = onOpenSettings,
                contentPadding = 16.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (state.currentUser != null) extra.incomeSoft else extra.primarySoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (state.currentUser != null) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = if (state.currentUser != null) extra.income else extra.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            HisabText(
                                text = state.currentUser?.displayName ?: state.currentUser?.email ?: s.guestModeActive,
                                style = MaterialTheme.typography.titleMedium,
                                color = extra.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            HisabText(
                                text = if (state.currentUser != null) s.syncedStatus else s.offlineOnlyStatus,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textSecondary,
                            )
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

        // Financial Tools Group
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HisabText(
                    text = s.moreSectionTools,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = extra.surface,
                    border = if (extra.isDark) null else BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        MoreDestinationRow(
                            title = s.navPlan,
                            subtitle = s.planAndBudgetsDesc,
                            icon = Icons.Outlined.PieChart,
                            iconTint = extra.primary,
                            iconBg = extra.primarySoft,
                            badge = if (state.budgets.isNotEmpty()) "${state.budgets.size}" else null,
                            onClick = { onOpenPlan(0) },
                            testTag = "more_item_plan",
                        )
                        HorizontalDivider(color = extra.border.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))
                        MoreDestinationRow(
                            title = s.recurringPaymentsTitle,
                            subtitle = s.recurringPaymentsDesc,
                            icon = Icons.Outlined.Payments,
                            iconTint = extra.warning,
                            iconBg = extra.warningSoft,
                            badge = if (state.bills.isNotEmpty()) "${state.bills.size}" else null,
                            onClick = onOpenRecurring,
                            testTag = "more_item_recurring",
                        )
                        HorizontalDivider(color = extra.border.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))
                        MoreDestinationRow(
                            title = s.navJournal,
                            subtitle = s.journalDesc,
                            icon = Icons.Outlined.AutoStories,
                            iconTint = extra.transfer,
                            iconBg = extra.transferSoft,
                            badge = if (state.journal.isNotEmpty()) "${state.journal.size}" else null,
                            onClick = onOpenJournal,
                            testTag = "more_item_journal",
                        )
                        HorizontalDivider(color = extra.border.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))
                        MoreDestinationRow(
                            title = s.sharedSettlement,
                            subtitle = s.sharedExpensesDesc,
                            icon = Icons.Outlined.Group,
                            iconTint = extra.income,
                            iconBg = extra.incomeSoft,
                            onClick = onOpenSharedSplitter,
                            testTag = "more_item_splitter",
                        )
                    }
                }
            }
        }

        // Accounts & Preferences Group
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HisabText(
                    text = s.moreSectionSystem,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = extra.surface,
                    border = if (extra.isDark) null else BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        MoreDestinationRow(
                            title = s.accountsTitle,
                            subtitle = s.accountsAndWalletsDesc,
                            icon = Icons.Outlined.AccountBalanceWallet,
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
                        HorizontalDivider(color = extra.border.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))
                        MoreDestinationRow(
                            title = s.settings,
                            subtitle = s.settingsDesc,
                            icon = Icons.Outlined.Settings,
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

@Composable
private fun MoreDestinationRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    testTag: String,
    badge: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val extra = LocalHisabExtraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
        }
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
                color = extra.textSecondary,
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
                color = extra.subtleSurface,
            ) {
                HisabText(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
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
