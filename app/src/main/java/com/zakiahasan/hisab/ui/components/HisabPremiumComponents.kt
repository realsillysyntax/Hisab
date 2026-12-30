package com.zakiahasan.hisab.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalHisabModeDesignSystem
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion

/**
 * Clean, rounded elevated surface card matching the mint-sage minimal banking aesthetic.
 */
@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    subtle: Boolean = false,
    elevated: Boolean = !subtle,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = Dp.Unspecified,
    cornerRadius: Dp = Dp.Unspecified,
    containerColor: Color? = null,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val pad = if (contentPadding == Dp.Unspecified) mode.cardPadding else contentPadding
    val radius = if (cornerRadius == Dp.Unspecified) mode.cardRadius else cornerRadius
    val bg = containerColor ?: if (subtle) extra.subtleSurface else extra.surface
    val borderCol = borderColor ?: extra.border
    val shadow = if (elevated && !extra.isDark && !subtle) 1.5.dp else 0.dp
    val shape = RoundedCornerShape(radius)

    if (onClick != null) {
        val (interaction, scale) = rememberPressScale(targetScale = mode.pressScaleCard)
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            shape = shape,
            color = bg,
            border = BorderStroke(1.dp, borderCol),
            shadowElevation = shadow,
            modifier = modifier
                .fillMaxWidth()
                .scale(scale),
        ) {
            Column(
                modifier = Modifier.padding(pad),
                content = content,
            )
        }
    } else {
        Surface(
            shape = shape,
            color = bg,
            border = BorderStroke(1.dp, borderCol),
            shadowElevation = shadow,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(pad),
                content = content,
            )
        }
    }
}

/**
 * Large tabular balance display paired cleanly with the reporting currency code.
 */
@Composable
fun BalanceDisplay(
    label: String,
    formattedAmount: String,
    currencyCode: String,
    modifier: Modifier = Modifier,
    amountColor: Color? = null,
) {
    val extra = LocalHisabExtraColors.current
    Column(modifier = modifier) {
        HisabText(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MoneyText(
                text = formattedAmount,
                style = MaterialTheme.typography.displayLarge,
                color = amountColor ?: extra.textPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f, fill = false),
            )
            HisabText(
                text = currencyCode,
                style = MaterialTheme.typography.labelLarge,
                color = extra.textSecondary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 7.dp),
            )
        }
    }
}

/**
 * Dual soft-sage inset tiles displaying Income and Expense side-by-side.
 */
@Composable
fun IncomeExpenseCard(
    incomeLabel: String,
    incomeValue: String,
    expenseLabel: String,
    expenseValue: String,
    modifier: Modifier = Modifier,
    onIncomeClick: (() -> Unit)? = null,
    onExpenseClick: (() -> Unit)? = null,
) {
    val extra = LocalHisabExtraColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MetricInsetTile(
            label = incomeLabel,
            value = incomeValue,
            icon = Icons.Outlined.NorthEast,
            accent = extra.income,
            onClick = onIncomeClick,
            modifier = Modifier.weight(1f),
        )
        MetricInsetTile(
            label = expenseLabel,
            value = expenseValue,
            icon = Icons.Outlined.SouthWest,
            accent = extra.expense,
            onClick = onExpenseClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MetricInsetTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val shape = RoundedCornerShape(16.dp)
    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp),
                )
                HisabText(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            MoneyText(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = extra.textPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = extra.subtleSurface,
            border = BorderStroke(1.dp, extra.border.copy(alpha = 0.7f)),
            modifier = modifier.defaultMinSize(minHeight = 48.dp),
        ) { content() }
    } else {
        Surface(
            shape = shape,
            color = extra.subtleSurface,
            border = BorderStroke(1.dp, extra.border.copy(alpha = 0.7f)),
            modifier = modifier,
        ) { content() }
    }
}

/**
 * Clean minimal banking transaction row for Recent Activity & Ledger grouped lists.
 */
@Composable
fun TransactionItem(
    tx: TransactionEntity,
    category: CategoryEntity?,
    accountName: String,
    toAccountName: String? = null,
    isBangla: Boolean,
    useBanglaDigits: Boolean,
    privacyMasked: Boolean,
    showDivider: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        TransactionRowCard(
            tx = tx,
            category = category,
            accountName = accountName,
            toAccountName = toAccountName,
            isBangla = isBangla,
            useBanglaDigits = useBanglaDigits,
            privacyMasked = privacyMasked,
            onClick = onClick,
        )
        if (showDivider) {
            HorizontalDivider(
                color = extra.border.copy(alpha = 0.75f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

/**
 * Account summary card with selection highlight, account icon badge, and crisp tabular balance.
 */
@Composable
fun AccountCard(
    account: AccountEntity,
    typeLabel: String,
    balanceFormatted: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) extra.primary else extra.border,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "account_card_border",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) extra.primarySoft.copy(alpha = if (extra.isDark) 0.35f else 0.5f) else extra.surface,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "account_card_bg",
    )
    PremiumCard(
        onClick = onClick,
        containerColor = bgColor,
        borderColor = borderColor,
        contentPadding = 14.dp,
        cornerRadius = 18.dp,
        modifier = modifier.defaultMinSize(minWidth = 152.dp, minHeight = 48.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HisabAccountBadge(
                accountType = account.accountType,
                size = 34.dp,
                contentDescription = account.name,
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(extra.primary),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        HisabText(
            text = account.name,
            style = MaterialTheme.typography.titleSmall,
            color = extra.textPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HisabText(
            text = typeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = extra.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        MoneyText(
            text = balanceFormatted,
            style = MaterialTheme.typography.titleMedium,
            color = extra.textPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    HisabSectionHeader(
        title = title,
        modifier = modifier,
        actionLabel = actionLabel,
        onActionClick = onActionClick,
    )
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
) {
    HisabPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        icon = icon,
    )
}

@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    kind: EmptyStateKind = EmptyStateKind.NO_TRANSACTIONS,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
) {
    BrandedEmptyState(
        title = title,
        body = body,
        modifier = modifier,
        kind = kind,
        ctaLabel = ctaLabel,
        onCtaClick = onCtaClick,
    )
}

@Composable
fun BudgetProgressCard(
    title: String,
    spentFormatted: String,
    limitFormatted: String,
    spentMinor: Long,
    limitMinor: Long,
    healthyLabel: String,
    approachingLabel: String,
    exceededLabel: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val extra = LocalHisabExtraColors.current
    PremiumCard(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HisabText(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = extra.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            MoneyText(
                text = "$spentFormatted / $limitFormatted",
                style = MaterialTheme.typography.titleSmall,
                color = extra.textPrimary,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(10.dp))
        HisabBudgetProgressBar(
            spentMinor = spentMinor,
            limitMinor = limitMinor,
            healthyLabel = healthyLabel,
            approachingLabel = approachingLabel,
            exceededLabel = exceededLabel,
        )
    }
}

/**
 * Clean floating Savings Goal card directly matching the reference visual card motif.
 */
@Composable
fun SavingsGoalCard(
    sectionTitle: String,
    goal: SavingsGoalEntity,
    useBanglaDigits: Boolean,
    privacyMasked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val ratio = if (goal.targetMinor > 0L) (goal.savedMinor.toFloat() / goal.targetMinor.toFloat()).coerceIn(0f, 1f) else 0f
    val animRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = HisabMotion.chartTween(reduced),
        label = "savings_goal_ratio",
    )
    val savedFmt = MoneyMath.formatMoney(goal.savedMinor, goal.currency, useBanglaDigits, privacyMasked = privacyMasked)
    val targetFmt = MoneyMath.formatMoney(goal.targetMinor, goal.currency, useBanglaDigits, privacyMasked = privacyMasked)

    PremiumCard(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = extra.primary,
                    modifier = Modifier.size(16.dp),
                )
                HisabText(
                    text = "$sectionTitle · ${goal.title}",
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val pct = (ratio * 100f).toInt()
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = extra.primarySoft,
            ) {
                HisabText(
                    text = if (useBanglaDigits) "${MoneyMath.toBanglaDigits("$pct")}%" else "$pct%",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        MoneyText(
            text = "$savedFmt / $targetFmt",
            style = MaterialTheme.typography.headlineSmall,
            color = extra.textPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { animRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = extra.income,
            trackColor = extra.subtleSurface,
        )
    }
}
