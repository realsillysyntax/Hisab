package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.MoneyMath
import com.example.data.local.CategoryEntity
import com.example.data.local.TransactionEntity
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class HisabChartTableRow(
    val label: String,
    val primaryValue: String,
    val secondaryValue: String? = null,
    val accentColor: Color? = null,
)

/**
 * Standardized Chart Container providing consistent header hierarchy, optional header accessory,
 * and an accessible Chart <-> Data Table toggle for screen readers & exact precision reading.
 */
@Composable
fun HisabChartContainer(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    headerTrailing: (@Composable () -> Unit)? = null,
    tableRows: List<HisabChartTableRow> = emptyList(),
    toggleContentDescription: String = "Toggle table view",
    chartContent: @Composable ColumnScope.() -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    var showTable by remember { mutableStateOf(false) }

    HisabCard(modifier = modifier.animateContentSize(HisabMotion.intSizeTween(reduced))) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackTrailing = headerTrailing != null && maxWidth < 330.dp
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        HisabText(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            HisabText(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!stackTrailing && headerTrailing != null) {
                            Box(modifier = Modifier.widthIn(max = 168.dp)) {
                                headerTrailing()
                            }
                        }
                        if (tableRows.isNotEmpty()) {
                            if (!stackTrailing && headerTrailing != null) {
                                Spacer(Modifier.width(4.dp))
                            }
                            HisabIconActionButton(
                                icon = if (showTable) Icons.Outlined.BarChart else Icons.Outlined.TableChart,
                                contentDescription = toggleContentDescription,
                                selected = showTable,
                                onClick = { showTable = !showTable },
                                modifier = Modifier.testTag("chart_table_toggle_${title.hashCode()}"),
                            )
                        }
                    }
                }
                if (stackTrailing && headerTrailing != null) {
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        headerTrailing()
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        if (tableRows.isNotEmpty()) {
            AnimatedContent(
                targetState = showTable,
                transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                label = "chart_table_switch",
            ) { tableMode ->
                if (tableMode) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(extra.subtleSurface)
                            .border(1.dp, extra.border, RoundedCornerShape(12.dp)),
                    ) {
                        tableRows.forEachIndexed { idx, row ->
                            if (idx > 0) {
                                HorizontalDivider(color = extra.border)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    if (row.accentColor != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(row.accentColor),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    HisabText(
                                        text = row.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    MoneyText(
                                        text = row.primaryValue,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = row.accentColor ?: extra.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (!row.secondaryValue.isNullOrBlank()) {
                                        HisabText(
                                            text = row.secondaryValue,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extra.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(content = chartContent)
                }
            }
        } else {
            Column(content = chartContent)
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

    val barSheen = if (reduced || clamped <= 0.06f) {
        -1f
    } else {
        val inf = rememberInfiniteTransition(label = "budget_bar_sheen")
        val p by inf.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "budget_sheen_pos",
        )
        p
    }

    Column(modifier = modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .drawWithContent {
                    drawContent()
                    if (!reduced && animated > 0.06f && barSheen in -0.1f..animated) {
                        val filledWidth = size.width * animated
                        val cx = size.width * barSheen
                        val band = (size.width * 0.16f).coerceAtLeast(24f)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.28f),
                                    Color.Transparent,
                                ),
                                startX = cx - band,
                                endX = cx + band,
                            ),
                            size = androidx.compose.ui.geometry.Size(filledWidth, size.height),
                        )
                    }
                },
            color = statusColor,
            trackColor = extra.subtleSurface,
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            modifier = Modifier.animateContentSize(HisabMotion.intSizeTween(reduced)),
            shape = RoundedCornerShape(8.dp),
            color = statusBg,
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.25f)),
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

/**
 * Clean Swiss editorial banking ledger row — paired color + directional sign + category ring.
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
        isTransfer -> "⇄ "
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
            .defaultMinSize(minHeight = 62.dp)
            .scale(scale)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIconBadge(
            iconKey = category?.iconKey ?: if (isTransfer) "payments" else "more_horiz",
            colorHex = category?.colorHex ?: if (isTransfer) 0xFF3B82F6 else 0xFF94A3B8,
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
    val shape = RoundedCornerShape((size.value * 0.29f).dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        iconColor.copy(alpha = 0.24f),
                        iconColor.copy(alpha = 0.12f),
                    ),
                ),
            )
            .border(1.dp, iconColor.copy(alpha = 0.30f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(HisabIconPack.categoryDrawable(iconKey)),
            contentDescription = iconKey,
            tint = iconColor,
            modifier = Modifier.size(size * 0.56f),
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
