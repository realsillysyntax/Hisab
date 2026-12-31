package com.zakiahasan.hisab.ui.components
import com.zakiahasan.hisab.R

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalHisabModeDesignSystem
import com.zakiahasan.hisab.ui.theme.ModeEmptyStateStyle
import com.zakiahasan.hisab.ui.theme.LocalHisabFontPair
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.zakiahasan.hisab.ui.theme.hisabMixedScriptString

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

enum class MetricTone {
    INCOME,
    EXPENSE,
    TRANSFER,
    WARNING,
    INFO,
    SUCCESS,
    NEUTRAL,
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
    softWrap: Boolean = true,
) {
    val fontPair = LocalHisabFontPair.current
    val ambientFamily = style.fontFamily
    val annotated = remember(text, fontPair, ambientFamily) {
        hisabMixedScriptString(
            text = text,
            banglaFamily = fontPair.banglaFamily,
            latinFamily = fontPair.latinFamily,
            fallbackFamily = fontPair.fallbackFamily,
            ambientFamily = ambientFamily,
        )
    }
    Text(
        text = annotated,
        modifier = modifier,
        color = color,
        style = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
        softWrap = softWrap,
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
 * Sequentially reveals cards and dashboard sections with crisp vertical glide + fade,
 * instantly snapping to final state when Reduced Motion is active.
 */
@Composable
fun HisabStaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = LocalReducedMotion.current
    val progress = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(reduced) {
        if (reduced) {
            progress.snapTo(1f)
        } else if (progress.value < 1f) {
            val staggerDelay = HisabMotion.staggerDelayMs(index, reduced = false)
            if (staggerDelay > 0) delay(staggerDelay.toLong())
            progress.animateTo(1f, HisabMotion.enterTween(HisabMotion.ENTRANCE_MS, reduced = false))
        }
    }
    val densityOffsetPx = with(androidx.compose.ui.platform.LocalDensity.current) { 22.dp.toPx() }
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = (1f - p) * densityOffsetPx
            val s = 0.965f + (0.035f * p)
            scaleX = s
            scaleY = s
        },
    ) {
        content()
    }
}

/**
 * Selective Glassmorphic Hero Panel â€” reserved exclusively for primary balance & signature headers.
 * Renders a layered cobalt-to-OLED-navy surface with softly drifting radial sheen and 1dp luminous border.
 */
@Composable
fun HisabHeroGlassCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val reduced = LocalReducedMotion.current
    val shape = RoundedCornerShape(mode.heroRadius)
    val heroBrush = remember(extra.heroStart, extra.heroMid, extra.heroEnd) {
        Brush.linearGradient(
            colors = listOf(extra.heroStart, extra.heroMid, extra.heroEnd),
        )
    }
    val glowPrimary = mode.primaryAccent.copy(alpha = if (mode.showBubblyCornerOrbs) 0.34f else 0.24f)
    val glowAccent = mode.secondaryAccent.copy(alpha = if (mode.showBubblyCornerOrbs) 0.24f else 0.16f)
    val heroInf = if (reduced) null else rememberInfiniteTransition(label = "hero_ambient_glow")
    // Read animated values only inside drawBehind to avoid recomposing card content every frame.
    val glowPhaseState = heroInf?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (5200 * mode.motionDurationMultiplier).toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_glow_phase",
    )
    val sheenProgressState = heroInf?.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (6200 * mode.motionDurationMultiplier).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hero_glass_sheen",
    )
    val (interaction, scale) = rememberPressScale(
        enabled = onClick != null,
        targetScale = mode.pressScaleCard,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(shape)
            .background(heroBrush)
            .drawBehind {
                if (mode.showSubtleGridOverlay) {
                    // Crisp executive fintech dot/grid motif for Professional mode
                    val step = 24.dp.toPx()
                    val gridColor = Color.White.copy(alpha = 0.045f)
                    var x = step
                    while (x < size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.75.dp.toPx())
                        x += step
                    }
                    var y = step
                    while (y < size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.75.dp.toPx())
                        y += step
                    }
                    // Top accent hairline rule
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(mode.primaryAccent.copy(alpha = 0.85f), mode.secondaryAccent.copy(alpha = 0.70f), Color.Transparent),
                        ),
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(size.width, 2.5.dp.toPx()),
                    )
                }
                val glowPhase = glowPhaseState?.value ?: 0.5f
                val sheenProgress = sheenProgressState?.value ?: -1f
                val primaryCenter = Offset(
                    x = size.width * (0.82f + 0.08f * glowPhase),
                    y = size.height * (0.10f + 0.10f * glowPhase),
                )
                val accentCenter = Offset(
                    x = size.width * (0.18f - 0.08f * glowPhase),
                    y = size.height * (0.94f - 0.08f * glowPhase),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowPrimary, Color.Transparent),
                        center = primaryCenter,
                        radius = size.width * 0.65f,
                    ),
                    radius = size.width * 0.65f,
                    center = primaryCenter,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowAccent, Color.Transparent),
                        center = accentCenter,
                        radius = size.width * 0.50f,
                    ),
                    radius = size.width * 0.50f,
                    center = accentCenter,
                )
                if (mode.showBubblyCornerOrbs) {
                    // Playful airy floating bubble rings for Student mode
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = 42.dp.toPx(),
                        center = Offset(size.width * 0.92f, size.height * (0.18f + 0.04f * glowPhase)),
                    )
                    drawCircle(
                        color = mode.secondaryAccent.copy(alpha = 0.12f),
                        radius = 22.dp.toPx(),
                        center = Offset(size.width * 0.78f, size.height * (0.88f - 0.05f * glowPhase)),
                    )
                }
                if (!reduced && sheenProgress in -0.25f..1.35f) {
                    val centerX = size.width * sheenProgress
                    val band = size.width * 0.28f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = if (mode.showSubtleGridOverlay) 0.045f else 0.085f),
                                Color.Transparent,
                            ),
                            start = Offset(centerX - band, 0f),
                            end = Offset(centerX + band, size.height),
                        ),
                    )
                }
            }
            .border(mode.borderWidth, if (mode.showSubtleGridOverlay) mode.primaryAccent.copy(alpha = 0.35f) else extra.glassBorder, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current,
                        onClick = onClick,
                    )
                } else Modifier
            ),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Layered fintech card with crisp hairline borders and optional selective glass frosting.
 */
@Composable
fun HisabCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    glass: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = Dp.Unspecified,
    containerColor: Color? = null,
    borderColor: Color? = null,
    showBorder: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val resolvedPadding = if (contentPadding == Dp.Unspecified) mode.cardPadding else contentPadding
    val bg = containerColor ?: when {
        glass && elevated -> extra.glassElevated
        glass -> extra.glassSurface
        elevated -> extra.elevated
        else -> extra.surface
    }
    val stroke = when {
        borderColor != null -> BorderStroke(mode.borderWidth, borderColor)
        glass || elevated -> BorderStroke(mode.borderWidth, if (mode.showTopAccentStripe) mode.primaryAccent.copy(alpha = 0.24f) else extra.glassBorder)
        showBorder -> BorderStroke(mode.borderWidth, extra.border)
        else -> null
    }
    val shape = RoundedCornerShape(mode.cardRadius)
    val surfaceDecorModifier = Modifier.drawBehind {
        if (mode.showTopAccentStripe && (elevated || glass)) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(mode.primaryAccent.copy(alpha = 0.72f), mode.secondaryAccent.copy(alpha = 0.35f), Color.Transparent),
                ),
                topLeft = Offset.Zero,
                size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()),
            )
        }
        if (glass) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (extra.isDark) 0.04f else 0.35f),
                        Color.Transparent,
                    ),
                    endY = size.height * 0.45f,
                ),
            )
        } else if (mode.showBubblyCornerOrbs && elevated) {
            drawCircle(
                color = mode.primaryAccent.copy(alpha = 0.05f),
                radius = 52.dp.toPx(),
                center = Offset(size.width * 0.94f, size.height * 0.06f),
            )
        }
    }
    val shadowDp = if (!extra.isDark && containerColor == null && (elevated || showBorder)) {
        if (elevated) mode.elevatedShadowDp else 0.5.dp
    } else 0.dp

    if (onClick != null) {
        val (interaction, scale) = rememberPressScale(targetScale = mode.pressScaleCard)
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            modifier = modifier
                .fillMaxWidth()
                .scale(scale),
            shape = shape,
            color = bg,
            border = stroke,
            shadowElevation = shadowDp,
        ) {
            Column(
                modifier = surfaceDecorModifier.padding(resolvedPadding),
                content = content,
            )
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = bg,
            border = stroke,
            shadowElevation = shadowDp,
        ) {
            Column(
                modifier = surfaceDecorModifier.padding(resolvedPadding),
                content = content,
            )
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

// 1. Primary Button (Rich brand cobalt fill with crisp white ink)
@Composable
fun HisabPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
) {
    val extra = LocalHisabExtraColors.current
    val onPrimaryInk = MaterialTheme.colorScheme.onPrimary
    val (interaction, scale) = rememberPressScale(
        enabled = enabled && !loading,
        targetScale = HisabMotion.PRESS_SCALE_BUTTON,
    )
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        interactionSource = interaction,
        shape = RoundedCornerShape(HisabSpacing.controlRadius),
        border = if (enabled) BorderStroke(1.dp, onPrimaryInk.copy(alpha = 0.14f)) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = extra.brandPrimary,
            contentColor = onPrimaryInk,
            disabledContainerColor = extra.brandPrimary.copy(alpha = 0.42f),
            disabledContentColor = onPrimaryInk.copy(alpha = 0.65f),
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .scale(scale),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = onPrimaryInk,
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

// 2. Secondary Button (clean recessed tonal surface with crisp hairline border)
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
        shape = RoundedCornerShape(HisabSpacing.controlRadius),
        border = BorderStroke(1.dp, if (extra.isDark) extra.glassBorder else extra.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (extra.isDark) extra.elevated else extra.surface,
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

// 3. Tertiary Button (borderless text button with >= 48dp touch height)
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
        shape = RoundedCornerShape(HisabSpacing.controlRadius),
        border = BorderStroke(1.dp, extra.expense.copy(alpha = 0.45f)),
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

// 5. Accessible Icon-only Button (48dp minimum touch target)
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
    val animInk by animateColorAsState(
        targetValue = tint ?: if (selected) extra.primary else extra.textSecondary,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "icon_btn_ink",
    )
    val selectedScale by animateFloatAsState(
        targetValue = if (selected && !reduced) 1.08f else 1f,
        animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
        label = "icon_btn_sel_scale",
    )
    IconButton(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .scale(scale * selectedScale)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = animInk,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

/**
 * Standardized Search Field with animated focus rim and accessible clear action.
 */
@Composable
fun HisabSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    clearContentDescription: String,
    modifier: Modifier = Modifier,
    onSearchAction: (() -> Unit)? = null,
    fieldTestTag: String? = null,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    var focused by remember { mutableStateOf(false) }
    val borderCol by animateColorAsState(
        targetValue = if (focused) extra.secondary else extra.border,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "search_focus_border",
    )
    val containerCol by animateColorAsState(
        targetValue = if (focused) extra.surface else extra.subtleSurface,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "search_focus_bg",
    )

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = extra.textPrimary),
        placeholder = {
            HisabText(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = if (focused) extra.primary else extra.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = clearContentDescription,
                        tint = extra.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchAction?.invoke() }),
        shape = RoundedCornerShape(HisabSpacing.controlRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerCol,
            unfocusedContainerColor = containerCol,
            focusedBorderColor = borderCol,
            unfocusedBorderColor = borderCol,
            cursorColor = extra.primary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .then(if (fieldTestTag != null) Modifier.testTag(fieldTestTag) else Modifier),
    )
}

/**
 * Semantic Badge combining color + icon + concise label so status never relies on color alone.
 */
@Composable
fun HisabMetricBadge(
    label: String,
    tone: MetricTone,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val extra = LocalHisabExtraColors.current
    val (bg, ink, defaultIcon) = when (tone) {
        MetricTone.INCOME -> Triple(extra.incomeSoft, extra.income, Icons.Outlined.CheckCircle)
        MetricTone.EXPENSE -> Triple(extra.expenseSoft, extra.expense, Icons.Outlined.ErrorOutline)
        MetricTone.TRANSFER -> Triple(extra.transferSoft, extra.transfer, Icons.Outlined.Info)
        MetricTone.WARNING -> Triple(extra.warningSoft, extra.warning, Icons.Outlined.WarningAmber)
        MetricTone.INFO -> Triple(extra.infoSoft, extra.info, Icons.Outlined.Info)
        MetricTone.SUCCESS -> Triple(extra.incomeSoft, extra.accent, Icons.Outlined.CheckCircle)
        MetricTone.NEUTRAL -> Triple(extra.subtleSurface, extra.textSecondary, Icons.Outlined.Info)
    }

    Surface(
        modifier = modifier.animateContentSize(HisabMotion.intSizeTween(LocalReducedMotion.current)),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, ink.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon ?: defaultIcon,
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(5.dp))
            HisabText(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ink,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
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
    HisabPillGlideGroup(
        options = options,
        selected = selected,
        onSelect = onSelect,
        modifier = modifier,
    )
}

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
        transitionSpec = { HisabMotion.numberTickTransition(reduced) },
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

/**
 * Standardized Error State card with semantic destructive border, explanation, and optional retry CTA.
 */
@Composable
fun HisabErrorState(
    title: String,
    message: String,
    retryLabel: String? = null,
    onRetry: (() -> Unit)? = null,
    retryTestTag: String? = null,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    HisabCard(
        modifier = modifier,
        containerColor = extra.expenseSoft,
        borderColor = extra.expense.copy(alpha = 0.4f),
        contentPadding = 16.dp,
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extra.expense.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = title,
                    tint = extra.expense,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                HisabText(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.expense,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                HisabText(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
                if (retryLabel != null && onRetry != null) {
                    Spacer(Modifier.height(10.dp))
                    HisabTertiaryButton(
                        text = retryLabel,
                        icon = Icons.Outlined.Refresh,
                        color = extra.expense,
                        onClick = onRetry,
                        modifier = if (retryTestTag != null) Modifier.testTag(retryTestTag) else Modifier,
                    )
                }
            }
        }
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
    val mode = LocalHisabModeDesignSystem.current
    val (_, baseAccent, bg) = when (kind) {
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
    val accent = if (kind == EmptyStateKind.NO_TRANSACTIONS || kind == EmptyStateKind.INSUFFICIENT_ANALYTICS) {
        mode.primaryAccent
    } else baseAccent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (mode.emptyStateStyle == ModeEmptyStateStyle.EXECUTIVE_FRAMED) 14.dp else 20.dp,
                vertical = if (mode.emptyStateStyle == ModeEmptyStateStyle.BUBBLY_CIRCLE) 26.dp else 20.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (showIllustration) {
            when (mode.emptyStateStyle) {
                ModeEmptyStateStyle.BUBBLY_CIRCLE -> {
                    // Airy playful double-ring circle halo for Student mode
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(mode.primaryAccent.copy(alpha = 0.12f))
                            .border(1.5.dp, mode.secondaryAccent.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(mode.primaryAccent.copy(alpha = 0.28f), mode.secondaryAccent.copy(alpha = 0.18f)),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(HisabIconPack.emptyStateDrawable(kind)),
                                contentDescription = title,
                                tint = mode.primaryAccent,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }
                ModeEmptyStateStyle.EXECUTIVE_FRAMED -> {
                    // Crisp structured geometric frame for Professional mode
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(extra.subtleSurface)
                            .border(1.2.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .drawBehind {
                                drawRect(
                                    color = mode.secondaryAccent.copy(alpha = 0.85f),
                                    topLeft = Offset.Zero,
                                    size = androidx.compose.ui.geometry.Size(size.width, 2.5.dp.toPx()),
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(HisabIconPack.emptyStateDrawable(kind)),
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                ModeEmptyStateStyle.BALANCED_ROUNDED -> {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.22f),
                                        bg,
                                    ),
                                ),
                            )
                            .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(HisabIconPack.emptyStateDrawable(kind)),
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(if (mode.emptyStateStyle == ModeEmptyStateStyle.EXECUTIVE_FRAMED) 12.dp else 16.dp))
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
            Spacer(Modifier.height(if (mode.emptyStateStyle == ModeEmptyStateStyle.EXECUTIVE_FRAMED) 14.dp else 18.dp))
            HisabPrimaryButton(
                text = ctaLabel,
                onClick = onCtaClick,
                modifier = Modifier.fillMaxWidth(if (mode.emptyStateStyle == ModeEmptyStateStyle.EXECUTIVE_FRAMED) 0.86f else 0.76f),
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
    val mode = LocalHisabModeDesignSystem.current
    val reduced = LocalReducedMotion.current
    val alphaState = if (reduced) {
        null
    } else {
        val transition = rememberInfiniteTransition(label = "shimmer")
        transition.animateFloat(
            initialValue = 0.22f,
            targetValue = 0.52f,
            animationSpec = infiniteRepeatable(tween(mode.shimmerDurationMs, easing = LinearEasing), RepeatMode.Reverse),
            label = "shimmer_alpha",
        )
    }
    val baseColor = extra.elevated
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape((mode.controlRadius / 2).coerceAtLeast(4.dp)))
            .drawBehind {
                drawRect(color = baseColor.copy(alpha = alphaState?.value ?: 0.35f))
            },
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

@Composable
fun HisabSyncStatusChip(
    isSignedIn: Boolean,
    isSyncing: Boolean,
    hasSyncError: Boolean,
    strings: HisabStrings,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val statusKey = when {
        isSyncing -> "syncing"
        hasSyncError -> "error"
        isSignedIn -> "synced"
        else -> "offline"
    }
    val (bg, ink, label) = when (statusKey) {
        "syncing" -> Triple(extra.primarySoft, extra.primary, strings.loading)
        "error" -> Triple(extra.expenseSoft, extra.expense, strings.retry)
        "synced" -> Triple(extra.incomeSoft, extra.income, strings.syncSuccessShort)
        else -> Triple(extra.subtleSurface, extra.textSecondary, strings.offlineOnlyStatus)
    }
    val animBg by animateColorAsState(bg, HisabMotion.smallStateTween(reduced), label = "sync_chip_bg")
    val animInk by animateColorAsState(ink, HisabMotion.smallStateTween(reduced), label = "sync_chip_ink")
    val (interaction, scale) = rememberPressScale(
        enabled = onClick != null,
        targetScale = HisabMotion.PRESS_SCALE_BUTTON,
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current,
                            onClick = onClick,
                        )
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = animBg,
            border = BorderStroke(1.dp, animInk.copy(alpha = 0.22f)),
        ) {
            AnimatedContent(
                targetState = statusKey,
                transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                label = "sync_chip_content",
            ) { mode ->
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (mode == "syncing") {
                        CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 1.8.dp,
                            color = animInk,
                        )
                    } else {
                        Icon(
                            painter = painterResource(if (mode == "synced") com.zakiahasan.hisab.R.drawable.ic_status_synced else com.zakiahasan.hisab.R.drawable.ic_status_offline),
                            contentDescription = label,
                            tint = animInk,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    HisabText(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = animInk,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
