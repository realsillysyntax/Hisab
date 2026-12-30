package com.zakiahasan.hisab.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 4. SKELETON HANDOFF
 * Smoothly crossfades dimension-matched skeleton placeholders into real content with zero layout shift
 * and stops shimmer immediately once [isLoading] is false.
 */
@Composable
fun HisabSkeletonHandoff(
    isLoading: Boolean,
    skeleton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = LocalReducedMotion.current
    AnimatedContent(
        targetState = isLoading,
        transitionSpec = { HisabMotion.skeletonHandoffTransition(reduced) },
        modifier = modifier,
        label = "skeleton_handoff",
    ) { loading ->
        if (loading) skeleton() else content()
    }
}

@Composable
fun HisabHomeSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = HisabSpacing.screenHorizontal, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header skeleton
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                HisabShimmerBar(modifier = Modifier.width(108.dp), height = 12.dp)
                HisabShimmerBar(modifier = Modifier.width(160.dp), height = 22.dp)
            }
            HisabShimmerBar(modifier = Modifier.width(84.dp), height = 32.dp)
        }
        // Hero balance card skeleton
        HisabCard(contentPadding = 20.dp) {
            HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.42f), height = 14.dp)
            Spacer(Modifier.height(14.dp))
            HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.68f), height = 34.dp)
            Spacer(Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HisabShimmerBar(modifier = Modifier.weight(1f), height = 38.dp)
                HisabShimmerBar(modifier = Modifier.weight(1f), height = 38.dp)
                HisabShimmerBar(modifier = Modifier.weight(1f), height = 38.dp)
            }
        }
        // Quick actions skeleton
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(3) {
                HisabShimmerBar(modifier = Modifier.weight(1f), height = 66.dp)
            }
        }
        // Recent list skeleton
        HisabCard(contentPadding = 16.dp) {
            repeat(3) { idx ->
                if (idx > 0) Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.58f), height = 14.dp)
                        HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.38f), height = 10.dp)
                    }
                    HisabShimmerBar(modifier = Modifier.width(68.dp), height = 16.dp)
                }
            }
        }
    }
}

@Composable
fun HisabLedgerSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HisabCard(contentPadding = 14.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HisabShimmerBar(modifier = Modifier.weight(1f), height = 32.dp)
                HisabShimmerBar(modifier = Modifier.weight(1f), height = 32.dp)
                HisabShimmerBar(modifier = Modifier.weight(1f), height = 32.dp)
            }
        }
        HisabCard(contentPadding = 16.dp) {
            repeat(4) { idx ->
                if (idx > 0) Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.55f), height = 13.dp)
                        HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.36f), height = 10.dp)
                    }
                    HisabShimmerBar(modifier = Modifier.width(60.dp), height = 15.dp)
                }
            }
        }
    }
}

@Composable
fun HisabInsightsSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HisabCard {
            HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.46f), height = 16.dp)
            Spacer(Modifier.height(14.dp))
            HisabShimmerBar(modifier = Modifier.fillMaxWidth(), height = 18.dp)
            Spacer(Modifier.height(10.dp))
            HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.75f), height = 18.dp)
        }
        HisabCard {
            HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.42f), height = 16.dp)
            Spacer(Modifier.height(14.dp))
            HisabShimmerBar(modifier = Modifier.fillMaxWidth(), height = 112.dp)
        }
    }
}

@Composable
fun HisabAccountsSkeleton(modifier: Modifier = Modifier) {
    HisabCard(modifier = modifier, contentPadding = 16.dp) {
        repeat(3) { idx ->
            if (idx > 0) Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.48f), height = 14.dp)
                    HisabShimmerBar(modifier = Modifier.fillMaxWidth(0.28f), height = 10.dp)
                }
                HisabShimmerBar(modifier = Modifier.width(74.dp), height = 16.dp)
            }
        }
    }
}

/**
 * 6. ORIGIN-AWARE MENU
 * Anchored contextual menu that opens and closes with scale+fade radiating directly
 * from the triggering anchor corner while respecting viewport edges.
 */
data class HisabOriginMenuItem(
    val label: String,
    val icon: ImageVector,
    val isDestructive: Boolean = false,
    val testTag: String? = null,
    val onClick: () -> Unit,
)

@Composable
fun HisabOriginMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<HisabOriginMenuItem>,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val density = LocalDensity.current
    val marginPx = with(density) { 12.dp.roundToPx() }
    val verticalGapPx = with(density) { 6.dp.roundToPx() }

    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = expanded

    var transformOrigin by remember { mutableStateOf(TransformOrigin(1f, 0f)) }

    if (transitionState.currentState || transitionState.targetState) {
        val positionProvider = remember(marginPx, verticalGapPx) {
            object : PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: IntRect,
                    windowSize: IntSize,
                    layoutDirection: LayoutDirection,
                    popupContentSize: IntSize,
                ): IntOffset {
                    val preferRightAligned = (anchorBounds.right - popupContentSize.width) >= marginPx
                    val rawX = if (preferRightAligned) {
                        anchorBounds.right - popupContentSize.width
                    } else {
                        anchorBounds.left
                    }
                    val x = rawX.coerceIn(
                        marginPx,
                        (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx),
                    )
                    val spaceBelow = windowSize.height - anchorBounds.bottom - marginPx
                    val openBelow = spaceBelow >= popupContentSize.height || anchorBounds.top < popupContentSize.height
                    val rawY = if (openBelow) {
                        anchorBounds.bottom + verticalGapPx
                    } else {
                        anchorBounds.top - popupContentSize.height - verticalGapPx
                    }
                    val y = rawY.coerceIn(
                        marginPx,
                        (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx),
                    )
                    val pivotX = ((anchorBounds.center.x - x).toFloat() / popupContentSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val pivotY = if (openBelow) 0f else 1f
                    transformOrigin = TransformOrigin(pivotX, pivotY)
                    return IntOffset(x, y)
                }
            }
        }

        Popup(
            popupPositionProvider = positionProvider,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(focusable = true),
        ) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = HisabMotion.originMenuEnter(transformOrigin, reduced),
                exit = HisabMotion.originMenuExit(transformOrigin, reduced),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extra.elevated,
                    border = BorderStroke(1.dp, extra.glassBorder),
                    shadowElevation = 8.dp,
                    modifier = modifier
                        .widthIn(min = 188.dp, max = 260.dp)
                        .clip(RoundedCornerShape(16.dp)),
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        items.forEachIndexed { idx, entry ->
                            if (idx > 0 && entry.isDestructive) {
                                HorizontalDivider(
                                    color = extra.border.copy(alpha = 0.65f),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                            val ink = if (entry.isDestructive) extra.expense else extra.textPrimary
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable {
                                        onDismissRequest()
                                        entry.onClick()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .then(if (entry.testTag != null) Modifier.testTag(entry.testTag) else Modifier),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = entry.icon,
                                    contentDescription = entry.label,
                                    tint = if (entry.isDestructive) extra.expense else extra.primary,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                HisabText(
                                    text = entry.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ink,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 7. VELOCITY TILT
 * Subtle pointer-driven 3D tilt for decorative hero/account/goal cards ONLY.
 * Uses PointerEventPass.Initial WITHOUT consuming events, so scroll & tap work naturally.
 * Strictly disabled when Reduced Motion is active; requires zero device-motion permissions.
 */
fun Modifier.velocityTilt(
    enabled: Boolean = true,
    maxDegrees: Float = HisabMotion.TILT_MAX_DEGREES,
): Modifier = composed {
    val reduced = LocalReducedMotion.current
    if (!enabled || reduced) return@composed this

    var isTouching by remember { mutableStateOf(false) }
    val targetRot = remember { mutableStateOf(Offset.Zero) }
    val springX = remember { Animatable(0f) }
    val springY = remember { Animatable(0f) }

    LaunchedEffect(isTouching, targetRot.value) {
        if (isTouching) {
            launch { springX.animateTo(targetRot.value.x, HisabMotion.fastTween(reduced = false)) }
            launch { springY.animateTo(targetRot.value.y, HisabMotion.fastTween(reduced = false)) }
        } else {
            launch { springX.animateTo(0f, HisabMotion.TiltSpring) }
            launch { springY.animateTo(0f, HisabMotion.TiltSpring) }
        }
    }

    this
        .pointerInput(enabled, maxDegrees) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                    val change = event.changes.firstOrNull() ?: continue
                    if (change.pressed) {
                        val w = size.width.coerceAtLeast(1).toFloat()
                        val h = size.height.coerceAtLeast(1).toFloat()
                        val nx = ((change.position.x / w) - 0.5f) * 2f
                        val ny = ((change.position.y / h) - 0.5f) * 2f
                        val delta = change.position - change.previousPosition
                        val vx = (delta.x / w).coerceIn(-0.4f, 0.4f)
                        val vy = (delta.y / h).coerceIn(-0.4f, 0.4f)
                        targetRot.value = Offset(
                            x = (-(ny + vy * 1.2f) * maxDegrees).coerceIn(-maxDegrees, maxDegrees),
                            y = ((nx + vx * 1.2f) * maxDegrees).coerceIn(-maxDegrees, maxDegrees),
                        )
                        isTouching = true
                    } else if (isTouching) {
                        isTouching = false
                        targetRot.value = Offset.Zero
                    }
                }
            }
        }
        .graphicsLayer {
            rotationX = springX.value
            rotationY = springY.value
            cameraDistance = 14f * density
        }
}

/**
 * 8. LIQUID HEART
 * Optional non-critical favorite interaction (savings goals, journal reflections ONLY).
 * Renders a smooth rising liquid fill wave with subtle droplet completion burst.
 */
@Composable
fun HisabLiquidHeartButton(
    favorited: Boolean,
    contentDescription: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = Color(0xFFF43F5E),
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val haptics = LocalHapticFeedback.current
    val fillProgress = remember { Animatable(if (favorited) 1f else 0f) }
    val scalePulse = remember { Animatable(1f) }
    val burstProgress = remember { Animatable(0f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(favorited, reduced) {
        if (!initialized) {
            initialized = true
            fillProgress.snapTo(if (favorited) 1f else 0f)
            return@LaunchedEffect
        }
        if (reduced) {
            fillProgress.snapTo(if (favorited) 1f else 0f)
            scalePulse.snapTo(1f)
            burstProgress.snapTo(0f)
            return@LaunchedEffect
        }
        if (favorited) {
            launch {
                fillProgress.animateTo(1f, tween(HisabMotion.HEART_BURST_MS, easing = HisabMotion.StandardEasing))
            }
            launch {
                scalePulse.snapTo(0.84f)
                scalePulse.animateTo(1.18f, tween(130, easing = HisabMotion.EnterEasing))
                scalePulse.animateTo(1f, HisabMotion.SquashSpring)
            }
            launch {
                burstProgress.snapTo(0f)
                burstProgress.animateTo(1f, tween(HisabMotion.HEART_BURST_MS, easing = HisabMotion.StandardEasing))
                burstProgress.snapTo(0f)
            }
        } else {
            launch {
                fillProgress.animateTo(0f, tween(HisabMotion.SMALL_STATE_MS, easing = HisabMotion.ExitEasing))
            }
            launch {
                scalePulse.snapTo(0.92f)
                scalePulse.animateTo(1f, HisabMotion.SubtleSpring)
            }
        }
    }

    IconButton(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggle()
        },
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        val outlineInk = if (favorited) activeColor else extra.textSecondary
        Canvas(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = scalePulse.value
                    scaleY = scalePulse.value
                },
        ) {
            val w = size.width
            val h = size.height
            val heartPath = buildHeartPath(w, h)

            // Subtle droplet burst around the heart when newly favorited
            val b = burstProgress.value
            if (b > 0f && b < 1f) {
                val center = Offset(w / 2f, h / 2f)
                val alpha = (1f - b).coerceIn(0f, 1f) * 0.85f
                val maxR = w * 0.72f
                val r = w * 0.42f + (maxR - w * 0.42f) * b
                for (i in 0 until 6) {
                    val angle = (i * 60.0 - 90.0) * (PI / 180.0)
                    val cx = center.x + (cos(angle) * r).toFloat()
                    val cy = center.y + (sin(angle) * r).toFloat()
                    drawCircle(
                        color = activeColor.copy(alpha = alpha),
                        radius = (2.1.dp.toPx() * (1f - b * 0.55f)).coerceAtLeast(0.5f),
                        center = Offset(cx, cy),
                    )
                }
            }

            // Liquid rising fill inside the heart clip
            val fill = fillProgress.value.coerceIn(0f, 1f)
            if (fill > 0f) {
                clipPath(heartPath) {
                    val waterTop = h * (1f - fill)
                    val waveAmp = if (fill in 0.05f..0.95f) 2.2.dp.toPx() else 0f
                    val wavePhase = fill * 2.5f * PI.toFloat()
                    val liquidPath = Path().apply {
                        moveTo(0f, h + 2f)
                        lineTo(0f, waterTop)
                        val steps = 8
                        for (s in 0..steps) {
                            val x = w * (s / steps.toFloat())
                            val y = waterTop + sin(wavePhase + (s / steps.toFloat()) * PI.toFloat() * 2f) * waveAmp
                            lineTo(x, y)
                        }
                        lineTo(w, h + 2f)
                        close()
                    }
                    drawPath(liquidPath, color = activeColor)
                }
            }

            // Crisp heart stroke outline
            drawPath(
                path = heartPath,
                color = outlineInk,
                style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

private fun buildHeartPath(w: Float, h: Float): Path {
    return Path().apply {
        val topY = h * 0.30f
        moveTo(w * 0.50f, h * 0.88f)
        cubicTo(w * 0.14f, h * 0.64f, w * 0.05f, h * 0.36f, w * 0.24f, h * 0.19f)
        cubicTo(w * 0.35f, h * 0.09f, w * 0.46f, h * 0.16f, w * 0.50f, topY)
        cubicTo(w * 0.54f, h * 0.16f, w * 0.65f, h * 0.09f, w * 0.76f, h * 0.19f)
        cubicTo(w * 0.95f, h * 0.36f, w * 0.86f, h * 0.64f, w * 0.50f, h * 0.88f)
        close()
    }
}
