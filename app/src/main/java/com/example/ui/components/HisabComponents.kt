package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.MoneyMath
import com.example.data.local.CategoryEntity
import com.example.data.local.TransactionEntity
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.hisabMixedScriptString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class EmptyStateKind {
    NO_TRANSACTIONS,
    NO_FILTER_MATCHES,
    INSUFFICIENT_ANALYTICS,
    NO_BUDGETS,
    NO_BILLS,
    NO_DEBTS,
    NO_GOALS,
    NO_JOURNAL,
    NO_ACCOUNTS,
    SYNC_ERROR,
}

@Composable
fun HisabText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
) {
    val annotated = remember(text) { hisabMixedScriptString(text) }
    Text(
        text = annotated,
        modifier = modifier,
        color = color,
        style = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
    )
}

@Composable
fun rememberPressScale(
    enabled: Boolean = true,
    targetScale: Float = HisabMotion.PRESS_SCALE_BUTTON,
): Pair<MutableInteractionSource, Float> {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = LocalReducedMotion.current
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed && !reduced) targetScale else 1f,
        animationSpec = HisabMotion.fastTween(reduced),
        label = "hisab_press_scale",
    )
    return interaction to scale
}

/**
 * Editorial grouped surface — clean contrast without heavy outlines everywhere.
 */
@Composable
fun HisabCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 18.dp,
    containerColor: Color? = null,
    borderColor: Color? = null,
    showBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val bg = containerColor ?: if (elevated) extra.elevated else extra.surface
    val stroke = when {
        borderColor != null -> BorderStroke(1.dp, borderColor)
        showBorder || !extra.isDark -> BorderStroke(1.dp, extra.border.copy(alpha = if (extra.isDark) 0.55f else 0.9f))
        else -> null
    }
    val shape = RoundedCornerShape(18.dp)

    if (onClick != null) {
        val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            modifier = modifier
                .fillMaxWidth()
                .scale(scale),
            shape = shape,
            color = bg,
            border = stroke,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = bg,
            border = stroke,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun HisabSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val extra = LocalHisabExtraColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HisabText(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = extra.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                HisabText(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.primary,
                )
            }
        }
    }
}

// 1. Primary Button
@Composable
fun HisabPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
) {
    val (interaction, scale) = rememberPressScale(
        enabled = enabled && !loading,
        targetScale = HisabMotion.PRESS_SCALE_BUTTON,
    )
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        interactionSource = interaction,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .scale(scale),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            HisabText(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// 2. Secondary Button (clean outlined / tonal separation)
@Composable
fun HisabSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val extra = LocalHisabExtraColors.current
    val (interaction, scale) = rememberPressScale(enabled = enabled, targetScale = HisabMotion.PRESS_SCALE_BUTTON)
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, extra.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = extra.surface,
            contentColor = extra.textPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .scale(scale),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = extra.primary)
            Spacer(Modifier.width(8.dp))
        }
        HisabText(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// 3. Tertiary Button (borderless text button with 48.dp touch height)
@Composable
fun HisabTertiaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    color: Color? = null,
) {
    val extra = LocalHisabExtraColors.current
    val ink = color ?: extra.primary
    val (interaction, scale) = rememberPressScale(enabled = enabled, targetScale = HisabMotion.PRESS_SCALE_BUTTON)
    TextButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .scale(scale),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        HisabText(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// 4. Destructive Button
@Composable
fun HisabDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val extra = LocalHisabExtraColors.current
    val (interaction, scale) = rememberPressScale(enabled = enabled, targetScale = HisabMotion.PRESS_SCALE_BUTTON)
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, extra.expense.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = extra.expenseSoft,
            contentColor = extra.expense,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .scale(scale),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = extra.expense)
            Spacer(Modifier.width(8.dp))
        }
        HisabText(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = extra.expense,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// 5. Accessible Icon-only Button (48.dp minimum touch target)
@Composable
fun HisabIconActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    selected: Boolean = false,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_FAB)
    val bgColor by animateColorAsState(
        targetValue = if (selected) extra.primarySoft else Color.Transparent,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "icon_btn_bg",
    )
    IconButton(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint ?: if (selected) extra.primary else extra.textSecondary,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
fun <T> HisabSegmentedSelector(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = extra.subtleSurface,
        border = if (extra.isDark) null else BorderStroke(1.dp, extra.border),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (value, label) ->
                val isSel = value == selected
                val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
                val bg by animateColorAsState(
                    targetValue = if (isSel) extra.surface else Color.Transparent,
                    animationSpec = HisabMotion.smallStateTween(reduced),
                    label = "seg_bg",
                )
                val ink by animateColorAsState(
                    targetValue = if (isSel) extra.textPrimary else extra.textSecondary,
                    animationSpec = HisabMotion.smallStateTween(reduced),
                    label = "seg_ink",
                )
                Surface(
                    onClick = { onSelect(value) },
                    interactionSource = interaction,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .scale(scale),
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    shadowElevation = if (isSel && !extra.isDark) 1.dp else 0.dp,
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        HisabText(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                            color = ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HisabBudgetProgressBar(
    spentMinor: Long,
    limitMinor: Long,
    healthyLabel: String,
    approachingLabel: String,
    exceededLabel: String,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val ratio = if (limitMinor > 0L) (spentMinor.toFloat() / limitMinor.toFloat()) else 0f
    val clamped = ratio.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = HisabMotion.enterTween(HisabMotion.ENTRANCE_MS, reduced),
        label = "budget_bar",
    )

    val (targetColor, targetBg, statusIcon, statusText) = when {
        ratio >= 1f -> Quad(extra.expense, extra.expenseSoft, Icons.Outlined.ErrorOutline, exceededLabel)
        ratio >= 0.75f -> Quad(extra.warning, extra.warningSoft, Icons.Outlined.WarningAmber, approachingLabel)
        else -> Quad(extra.income, extra.incomeSoft, Icons.Outlined.CheckCircle, healthyLabel)
    }
    val statusColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "budget_color",
    )
    val statusBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "budget_bg",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = statusColor,
            trackColor = extra.subtleSurface,
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = statusBg,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(statusIcon, contentDescription = statusText, tint = statusColor, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                HisabText(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

@Composable
fun MoneyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    fontWeight: FontWeight = FontWeight.SemiBold,
) {
    val reduced = LocalReducedMotion.current
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            val dur = HisabMotion.duration(HisabMotion.SMALL_STATE_MS, reduced)
            fadeIn(tween(dur, easing = HisabMotion.EnterEasing)) togetherWith
                fadeOut(tween(HisabMotion.duration(HisabMotion.FAST_MS, reduced), easing = HisabMotion.ExitEasing))
        },
        label = "money_transition",
    ) { value ->
        val annotated = remember(value) { hisabMixedScriptString(value) }
        Text(
            text = annotated,
            modifier = modifier,
            color = color,
            style = style.copy(
                fontWeight = fontWeight,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun BrandedEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    kind: EmptyStateKind = EmptyStateKind.NO_TRANSACTIONS,
    showIllustration: Boolean = true,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
) {
    val extra = LocalHisabExtraColors.current
    val (icon, accent, bg) = when (kind) {
        EmptyStateKind.NO_TRANSACTIONS -> Triple(Icons.AutoMirrored.Outlined.ReceiptLong, extra.primary, extra.primarySoft)
        EmptyStateKind.NO_FILTER_MATCHES -> Triple(Icons.Outlined.SearchOff, extra.textSecondary, extra.subtleSurface)
        EmptyStateKind.INSUFFICIENT_ANALYTICS -> Triple(Icons.Outlined.Insights, extra.primary, extra.primarySoft)
        EmptyStateKind.NO_BUDGETS -> Triple(Icons.Outlined.Wallet, extra.income, extra.incomeSoft)
        EmptyStateKind.NO_BILLS -> Triple(Icons.Outlined.Payments, extra.warning, extra.warningSoft)
        EmptyStateKind.NO_DEBTS -> Triple(Icons.Outlined.Handshake, extra.transfer, extra.transferSoft)
        EmptyStateKind.NO_GOALS -> Triple(Icons.Outlined.Savings, extra.income, extra.incomeSoft)
        EmptyStateKind.NO_JOURNAL -> Triple(Icons.Outlined.Book, extra.primary, extra.primarySoft)
        EmptyStateKind.NO_ACCOUNTS -> Triple(Icons.Outlined.AccountBalanceWallet, extra.primary, extra.primarySoft)
        EmptyStateKind.SYNC_ERROR -> Triple(Icons.Outlined.CloudOff, extra.expense, extra.expenseSoft)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (showIllustration) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        HisabText(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = extra.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        HisabText(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = extra.textSecondary,
            textAlign = TextAlign.Center,
        )
        if (ctaLabel != null && onCtaClick != null) {
            Spacer(Modifier.height(18.dp))
            HisabPrimaryButton(
                text = ctaLabel,
                onClick = onCtaClick,
                modifier = Modifier.fillMaxWidth(0.76f),
            )
        }
    }
}

@Composable
fun HisabShimmerBar(
    modifier: Modifier = Modifier,
    height: Dp = 18.dp,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val alpha = if (reduced) {
        0.35f
    } else {
        val transition = rememberInfiniteTransition(label = "shimmer")
        val anim by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.55f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
            label = "shimmer_alpha",
        )
        anim
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .background(extra.subtleSurface.copy(alpha = alpha)),
    )
}

@Composable
fun HisabSkeletonCard(modifier: Modifier = Modifier) {
    HisabCard(modifier = modifier) {
        HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.45f), height = 14.dp)
        Spacer(Modifier.height(12.dp))
        HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.72f), height = 28.dp)
        Spacer(Modifier.height(12.dp))
        HisabShimmerBar(modifier = Modifier.fillMaxWidth(), height = 12.dp)
    }
}

/**
 * Clean editorial banking ledger row — no boxed border per row.
 */
@Composable
fun TransactionRowCard(
    tx: TransactionEntity,
    category: CategoryEntity?,
    accountName: String,
    toAccountName: String? = null,
    isBangla: Boolean,
    useBanglaDigits: Boolean,
    privacyMasked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingAccessory: (@Composable () -> Unit)? = null,
) {
    val extra = LocalHisabExtraColors.current
    val isIncome = tx.txType in listOf("INCOME", "REFUND", "DEBT_RECEIVED")
    val isTransfer = tx.txType in listOf("TRANSFER", "CREDIT_CARD_PAYMENT")
    val amountColor = when {
        isTransfer -> extra.transfer
        isIncome -> extra.income
        else -> extra.expense
    }
    val prefix = when {
        isTransfer -> ""
        isIncome -> "+"
        else -> "−"
    }
    val title = tx.description.ifBlank {
        if (isTransfer && toAccountName != null) "$accountName → $toAccountName"
        else if (isBangla) category?.nameBn ?: tx.txType else category?.nameEn ?: tx.txType
    }
    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val timeStr = timeFmt.format(Date(tx.txTimestampMillis)).let {
        if (useBanglaDigits) MoneyMath.toBanglaDigits(it) else it
    }
    val catLabel = if (isBangla) category?.nameBn ?: tx.txType else category?.nameEn ?: tx.txType

    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .scale(scale)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIconBadge(
            iconKey = category?.iconKey ?: if (isTransfer) "payments" else "more_horiz",
            colorHex = category?.colorHex ?: if (isTransfer) 0xFF465CFF else 0xFF68738A,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            HisabText(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = extra.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            HisabText(
                text = "$catLabel · $accountName · $timeStr",
                style = MaterialTheme.typography.bodySmall,
                color = extra.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            MoneyText(
                text = "$prefix${MoneyMath.formatMoney(tx.amountMinor, tx.originalCurrency, useBanglaDigits, privacyMasked = privacyMasked)}",
                color = amountColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (tx.originalCurrency != tx.reportingCurrency && !privacyMasked) {
                HisabText(
                    text = "≈ ${MoneyMath.formatMoney(tx.reportingAmountMinor, tx.reportingCurrency, useBanglaDigits)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                )
            }
        }
        if (trailingAccessory != null) {
            Spacer(Modifier.width(4.dp))
            trailingAccessory()
        }
    }
}

@Composable
fun CategoryIconBadge(
    iconKey: String,
    colorHex: Long,
    size: Dp = 42.dp,
) {
    val iconColor = Color(colorHex)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(iconColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = categoryIconFor(iconKey),
            contentDescription = iconKey,
            tint = iconColor,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

fun categoryIconFor(key: String): ImageVector = when (key) {
    "restaurant" -> Icons.Outlined.Restaurant
    "shopping_basket" -> Icons.Outlined.ShoppingBasket
    "directions_bus" -> Icons.Outlined.DirectionsBus
    "home" -> Icons.Outlined.Home
    "bolt" -> Icons.Outlined.Bolt
    "wifi" -> Icons.Outlined.Wifi
    "local_hospital" -> Icons.Outlined.LocalHospital
    "school" -> Icons.Outlined.School
    "shopping_bag" -> Icons.Outlined.ShoppingBag
    "family_restroom" -> Icons.Outlined.FamilyRestroom
    "movie" -> Icons.Outlined.Movie
    "payments" -> Icons.Outlined.Payments
    "storefront" -> Icons.Outlined.Storefront
    "laptop" -> Icons.Outlined.Laptop
    "card_giftcard" -> Icons.Outlined.CardGiftcard
    "savings" -> Icons.Outlined.Savings
    else -> Icons.Outlined.MoreHoriz
}

fun accountIconFor(type: String): ImageVector = when (type) {
    "BANK" -> Icons.Outlined.AccountBalance
    "BKASH", "NAGAD", "ROCKET" -> Icons.Outlined.PhoneAndroid
    "SAVINGS" -> Icons.Outlined.Savings
    "CREDIT_CARD" -> Icons.Outlined.CreditCard
    else -> Icons.Outlined.AccountBalanceWallet
}
