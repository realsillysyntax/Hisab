package com.zakiahasan.hisab.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 1. TOGGLE SQUASH
 * Applies a subtle squash-and-stretch impulse on state activation with a spring-like release.
 * Disabled immediately under Reduced Motion.
 */
fun Modifier.toggleSquash(trigger: Any?): Modifier = composed {
    val reduced = LocalReducedMotion.current
    val scaleX = remember { Animatable(1f) }
    val scaleY = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(trigger, reduced) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        if (reduced) {
            scaleX.snapTo(1f)
            scaleY.snapTo(1f)
            return@LaunchedEffect
        }
        scaleX.snapTo(1.16f)
        scaleY.snapTo(0.84f)
        launch { scaleX.animateTo(1f, HisabMotion.SquashSpring) }
        launch { scaleY.animateTo(1f, HisabMotion.SquashSpring) }
    }

    graphicsLayer {
        this.scaleX = scaleX.value
        this.scaleY = scaleY.value
    }
}

/**
 * Switch wrapper that provides consistent 48dp touch height and subtle Toggle Squash feedback.
 */
@Composable
fun HisabToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .toggleSquash(checked),
    )
}

/**
 * Icon toggle with subtle Toggle Squash + crossfaded active/inactive icon transition.
 */
@Composable
fun HisabSquashIconToggle(
    active: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    contentDescription: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val (interaction, pressScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_FAB)
    val bgColor by animateColorAsState(
        targetValue = if (active) extra.primarySoft else Color.Transparent,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "squash_toggle_bg",
    )
    val inkColor by animateColorAsState(
        targetValue = tint ?: if (active) extra.primary else extra.textPrimary,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "squash_toggle_ink",
    )

    IconButton(
        onClick = onToggle,
        interactionSource = interaction,
        modifier = modifier.toggleSquash(active),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .scale(pressScale)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = active,
                transitionSpec = {
                    if (reduced) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    else fadeIn(HisabMotion.fastTween(reduced = false)) togetherWith
                        fadeOut(HisabMotion.fastTween(reduced = false))
                },
                label = "squash_icon_morph",
            ) { isAct ->
                Icon(
                    imageVector = if (isAct) activeIcon else inactiveIcon,
                    contentDescription = contentDescription,
                    tint = inkColor,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

/**
 * 2. HOLD TO CONFIRM
 * Destructive confirmation button that fills smoothly while held and fires [onConfirmed]
 * only after holding for [holdDurationMs]. Releasing early smoothly cancels back to zero.
 */
@Composable
fun HoldToConfirmButton(
    text: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    holdDurationMs: Int = HisabMotion.HOLD_CONFIRM_MS,
    enabled: Boolean = true,
    icon: ImageVector = Icons.Outlined.DeleteForever,
    containerColor: Color? = null,
    fillColor: Color? = null,
    contentColor: Color? = null,
    testTag: String? = null,
) {
    val extra = LocalHisabExtraColors.current
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var confirmed by remember { mutableStateOf(false) }

    val baseBg = containerColor ?: extra.expenseSoft
    val activeFill = fillColor ?: extra.destructive
    val defaultInk = contentColor ?: extra.expense
    val inkColor by animateColorAsState(
        targetValue = if (progress.value > 0.48f) Color.White else defaultInk,
        animationSpec = HisabMotion.fastTween(reduced),
        label = "hold_confirm_ink",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isHolding && !reduced) 0.975f else 1f,
        animationSpec = HisabMotion.fastTween(reduced),
        label = "hold_confirm_scale",
    )
    val shape = RoundedCornerShape(HisabSpacing.controlRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .scale(pressScale)
            .clip(shape)
            .background(baseBg)
            .border(1.dp, activeFill.copy(alpha = 0.55f), shape)
            .semantics {
                contentDescription = text
                progressBarRangeInfo = ProgressBarRangeInfo(progress.value, 0f..1f)
            }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .pointerInput(enabled, holdDurationMs, confirmed) {
                if (!enabled || confirmed) return@pointerInput
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        val fillJob = scope.launch {
                            try {
                                progress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(
                                        durationMillis = ((1f - progress.value) * holdDurationMs).toInt().coerceAtLeast(1),
                                        easing = LinearEasing,
                                    ),
                                )
                                confirmed = true
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmed()
                            } catch (_: CancellationException) {
                                // Released early — handled below
                            }
                        }
                        val released = tryAwaitRelease()
                        isHolding = false
                        if (!confirmed || !released) {
                            fillJob.cancel()
                            scope.launch {
                                if (reduced) {
                                    progress.snapTo(0f)
                                } else {
                                    progress.animateTo(0f, tween(HisabMotion.SMALL_STATE_MS, easing = HisabMotion.ExitEasing))
                                }
                            }
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Linear fill progress sweep
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = progress.value.coerceIn(0f, 1f)
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                }
                .background(activeFill),
        )
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (confirmed) Icons.Outlined.CheckCircle else icon,
                contentDescription = null,
                tint = inkColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            HisabText(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = inkColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 3A. TAP PILL GLIDE (Equal-width segmented control)
 * Physically glides a single elevated active pill underneath options without layout jumps.
 */
@Composable
fun <T> HisabPillGlideGroup(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionTestTags: Map<T, String> = emptyMap(),
    compact: Boolean = false,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val selectedIndex = options.indexOfFirst { it.first == selected }
    val outerPad = if (compact) 3.dp else 4.dp
    val trackHeight = if (compact) 54.dp else 56.dp
    val pillRadius = RoundedCornerShape(10.dp)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(HisabSpacing.controlRadius),
        color = extra.subtleSurface,
        border = BorderStroke(1.dp, extra.border),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .padding(outerPad),
        ) {
            val count = options.size.coerceAtLeast(1)
            val slotWidth = maxWidth / count
            if (selectedIndex >= 0) {
                val targetOffset = slotWidth * selectedIndex
                val animatedOffset by animateDpAsState(
                    targetValue = targetOffset,
                    animationSpec = HisabMotion.pillSpringOrSnap(reduced),
                    label = "pill_glide_offset",
                )
                Box(
                    modifier = Modifier
                        .offset(x = animatedOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .clip(pillRadius)
                        .background(if (extra.isDark) extra.elevated else extra.surface)
                        .border(1.dp, extra.glassBorder, pillRadius),
                )
            }
            Row(modifier = Modifier.matchParentSize()) {
                options.forEach { (value, label) ->
                    val isSel = value == selected
                    val (interaction, pressScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
                    val ink by animateColorAsState(
                        targetValue = if (isSel) extra.textPrimary else extra.textSecondary,
                        animationSpec = HisabMotion.pillTween(reduced),
                        label = "pill_glide_ink",
                    )
                    val tag = optionTestTags[value]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .scale(pressScale)
                            .clip(pillRadius)
                            .clickable(
                                interactionSource = interaction,
                                indication = LocalIndication.current,
                                onClick = { onSelect(value) },
                            )
                            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        HisabText(
                            text = label,
                            style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium).let {
                                it.copy(lineHeight = if (compact) it.fontSize * 1.25f else it.lineHeight)
                            },
                            fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                            color = ink,
                            maxLines = 2,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

private data class PillSlotBounds(val xPx: Float, val widthPx: Int)

/**
 * 3B. TAP PILL GLIDE (Horizontally scrollable variable-width filter strip)
 * Tracks each option's exact position and width inside the scrollable row so a single
 * active pill smoothly glides & resizes across filter choices without interfering with scroll.
 */
@Composable
fun <T> HisabScrollablePillStrip(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    itemSpacing: Dp = 6.dp,
    optionTestTags: Map<T, String> = emptyMap(),
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val slotMap = remember { mutableStateMapOf<T, PillSlotBounds>() }

    val targetBounds = slotMap[selected]
    val animX by animateFloatAsState(
        targetValue = targetBounds?.xPx ?: 0f,
        animationSpec = HisabMotion.pillSpringOrSnap(reduced),
        label = "scroll_pill_x",
    )
    val animWidthDp by animateDpAsState(
        targetValue = with(density) { (targetBounds?.widthPx ?: 0).toDp() },
        animationSpec = HisabMotion.pillSpringOrSnap(reduced),
        label = "scroll_pill_w",
    )
    val pillShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
    ) {
        if (targetBounds != null && targetBounds.widthPx > 0) {
            Box(
                modifier = Modifier
                    .matchParentSize(),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(animX.roundToInt(), 0) }
                        .width(animWidthDp)
                        .height(36.dp)
                        .clip(pillShape)
                        .background(extra.primarySoft)
                        .border(1.dp, extra.secondary.copy(alpha = 0.55f), pillShape),
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { (value, label) ->
                val isSel = value == selected
                val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_BUTTON)
                val ink by animateColorAsState(
                    targetValue = if (isSel) extra.primary else extra.textSecondary,
                    animationSpec = HisabMotion.pillTween(reduced),
                    label = "scroll_pill_ink",
                )
                val tag = optionTestTags[value]
                Box(
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            val x = coords.positionInParent().x
                            val w = coords.size.width
                            val prev = slotMap[value]
                            if (prev == null || prev.xPx != x || prev.widthPx != w) {
                                slotMap[value] = PillSlotBounds(x, w)
                            }
                        }
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .scale(scale)
                        .clip(pillShape)
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current,
                            onClick = { onSelect(value) },
                        )
                        .then(if (tag != null) Modifier.testTag(tag) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .then(
                                if (!isSel) {
                                    Modifier
                                        .clip(pillShape)
                                        .background(extra.subtleSurface)
                                        .border(1.dp, extra.border, pillShape)
                                } else Modifier,
                            )
                            .padding(horizontal = 14.dp),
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
            if (trailingAction != null) {
                trailingAction()
            }
        }
    }
}

/**
 * 5. BUTTON TO PROGRESS
 * Morphs cleanly between Idle -> Loading -> Success / Error while blocking duplicate taps.
 * Never shows Success unless caller explicitly sets [buttonState] to [HisabButtonState.SUCCESS].
 */
enum class HisabButtonState {
    IDLE,
    LOADING,
    SUCCESS,
    ERROR,
}

@Composable
fun HisabProgressButton(
    text: String,
    state: HisabButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loadingText: String? = null,
    successText: String? = null,
    errorText: String? = null,
    testTag: String? = null,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val interactive = enabled && state != HisabButtonState.LOADING && state != HisabButtonState.SUCCESS
    val (interaction, pressScale) = rememberPressScale(
        enabled = interactive,
        targetScale = HisabMotion.PRESS_SCALE_BUTTON,
    )

    val targetContainer = when (state) {
        HisabButtonState.SUCCESS -> extra.income
        HisabButtonState.ERROR -> extra.expense
        else -> extra.brandPrimary
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "progress_btn_bg",
    )

    Button(
        onClick = { if (interactive) onClick() },
        enabled = enabled || state == HisabButtonState.LOADING || state == HisabButtonState.SUCCESS,
        interactionSource = interaction,
        shape = RoundedCornerShape(HisabSpacing.controlRadius),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White,
            disabledContainerColor = extra.brandPrimary.copy(alpha = 0.42f),
            disabledContentColor = Color.White.copy(alpha = 0.65f),
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .scale(pressScale)
            .animateContentSize(HisabMotion.intSizeTween(reduced))
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                if (reduced) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                else fadeIn(HisabMotion.fastTween(reduced = false)) togetherWith
                    fadeOut(HisabMotion.fastTween(reduced = false))
            },
            label = "progress_btn_content",
        ) { mode ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                when (mode) {
                    HisabButtonState.LOADING -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                        if (!loadingText.isNullOrBlank()) {
                            Spacer(Modifier.width(8.dp))
                            HisabText(loadingText, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    HisabButtonState.SUCCESS -> {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        HisabText(successText ?: text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    HisabButtonState.ERROR -> {
                        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        HisabText(errorText ?: text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    HisabButtonState.IDLE -> {
                        if (icon != null) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        HisabText(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
