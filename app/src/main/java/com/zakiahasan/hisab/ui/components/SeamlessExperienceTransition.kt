package com.zakiahasan.hisab.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.i18n.FriendsAndTransitionStrings
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import kotlinx.coroutines.delay

/**
 * Refined fintech cubic bezier easing (no bounce, no cartoon overshoot).
 */
private val FintechEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val VeilEase = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private data class TransitionVisualSpec(
    val bgTop: Color,
    val bgBottom: Color,
    val accent: Color,
    val accentSecondary: Color,
    val cardCornerDp: Float,
    val gridAlpha: Float,
    val densityLevel: Int, // 1 = Student airy, 2 = Personal balanced, 3 = Pro information-rich
    val showCashFlowCurve: Boolean,
    val showKpiStrip: Boolean,
)

private fun specFor(profile: ExperienceProfile): TransitionVisualSpec = when (profile) {
    ExperienceProfile.STUDENT -> TransitionVisualSpec(
        bgTop = Color(0xFF0A1B30),
        bgBottom = Color(0xFF0F263B),
        accent = Color(0xFF38BDF8),
        accentSecondary = Color(0xFF34D399),
        cardCornerDp = 24f,
        gridAlpha = 0.0f,
        densityLevel = 1,
        showCashFlowCurve = false,
        showKpiStrip = false,
    )
    ExperienceProfile.PERSONAL -> TransitionVisualSpec(
        bgTop = Color(0xFF091E1D),
        bgBottom = Color(0xFF102829),
        accent = Color(0xFF10B981),
        accentSecondary = Color(0xFF14B8A6),
        cardCornerDp = 18f,
        gridAlpha = 0.04f,
        densityLevel = 2,
        showCashFlowCurve = false,
        showKpiStrip = true,
    )
    ExperienceProfile.PROFESSIONAL -> TransitionVisualSpec(
        bgTop = Color(0xFF090E17),
        bgBottom = Color(0xFF0D1D1A),
        accent = Color(0xFF10B981),
        accentSecondary = Color(0xFFF59E0B),
        cardCornerDp = 10f,
        gridAlpha = 0.09f,
        densityLevel = 3,
        showCashFlowCurve = true,
        showKpiStrip = true,
    )
}

/**
 * Duration budget targeting ~2,000 ms total:
 * - Veil enter: 280 ms
 * - Layered morph & parallax crossfade: 1,240 ms
 * - Settle pause: 160 ms
 * - Veil exit revealing persisted dashboard: 320 ms
 * Total = 2,000 ms exactly.
 */
object SeamlessTransitionTiming {
    const val VEIL_ENTER_MS = 280
    const val MORPH_MS = 1240
    const val SETTLE_MS = 160L
    const val VEIL_EXIT_MS = 320
    const val TOTAL_MS = VEIL_ENTER_MS + MORPH_MS + SETTLE_MS.toInt() + VEIL_EXIT_MS
}

/**
 * Seamless fintech Experience Transition overlay replacing the literal "SWITCHING" text screen.
 *
 * Uses controlled depth parallax, subtle scale interpolation, layered dashboard geometry morphing
 * (corner radii, density rows, KPI band, optional executive grid & cash-flow curve), refined
 * gradient light sweep, and calm directional typography for all 6 profile pairs.
 *
 * - Never shows literal giant "SWITCHING" letters, spinners, bouncing cartoons, or particle bursts.
 * - Immediately skips when [LocalReducedMotion] is enabled.
 * - Cleans up cleanly if the app backgrounds or composables dispose mid-transition.
 */
@Composable
fun SeamlessExperienceTransitionOverlay(
    fromProfile: ExperienceProfile,
    toProfile: ExperienceProfile,
    triggerNonce: Int,
    strings: FriendsAndTransitionStrings,
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {},
) {
    val reduced = LocalReducedMotion.current
    var handledNonce by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }

    val veilAlpha = remember { Animatable(0f) }
    val morph = remember { Animatable(0f) }

    LaunchedEffect(triggerNonce, reduced) {
        if (triggerNonce <= 0 || triggerNonce == handledNonce) return@LaunchedEffect
        handledNonce = triggerNonce
        if (reduced) {
            visible = false
            onComplete()
            return@LaunchedEffect
        }
        visible = true
        veilAlpha.snapTo(0f)
        morph.snapTo(0f)
        // Phase 1: Soft translucent veil eases over departing dashboard
        veilAlpha.animateTo(1f, tween(SeamlessTransitionTiming.VEIL_ENTER_MS, easing = VeilEase))
        // Phase 2: Continuous morph from source visual language -> destination visual language
        morph.animateTo(1f, tween(SeamlessTransitionTiming.MORPH_MS, easing = FintechEase))
        delay(SeamlessTransitionTiming.SETTLE_MS)
        // Phase 3: Reveal the already-persisted destination dashboard cleanly
        veilAlpha.animateTo(0f, tween(SeamlessTransitionTiming.VEIL_EXIT_MS, easing = VeilEase))
        visible = false
        onComplete()
    }

    if (!visible) return

    val fromSpec = remember(fromProfile) { specFor(fromProfile) }
    val toSpec = remember(toProfile) { specFor(toProfile) }
    val t = morph.value.coerceIn(0f, 1f)

    // Smoothly interpolated visual language between source & destination profiles
    val bgTop = lerp(fromSpec.bgTop, toSpec.bgTop, t)
    val bgBottom = lerp(fromSpec.bgBottom, toSpec.bgBottom, t)
    val accent = lerp(fromSpec.accent, toSpec.accent, t)
    val accent2 = lerp(fromSpec.accentSecondary, toSpec.accentSecondary, t)
    val gridAlpha = lerp(fromSpec.gridAlpha, toSpec.gridAlpha, t)
    val cornerDp = lerp(fromSpec.cardCornerDp, toSpec.cardCornerDp, t)
    val expandingComplexity = toSpec.densityLevel > fromSpec.densityLevel

    // Subtle parallax & depth scale (restrained, fintech-grade)
    val surfaceScale = lerp(0.96f, 1.0f, t)
    val parallaxOffsetPx = if (expandingComplexity) lerp(26f, 0f, t) else lerp(-22f, 0f, t)
    val headlineText = strings.transitionHeadline(fromProfile, toProfile)
    val subtitleText = strings.transitionSubtitle(fromProfile, toProfile)

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(veilAlpha.value)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bgTop.copy(alpha = 0.96f),
                        bgBottom.copy(alpha = 0.98f),
                    ),
                ),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { /* absorb stray taps during active 2s transition */ },
            )
            .semantics { contentDescription = "$headlineText. $subtitleText" }
            .testTag("seamless_profile_transition_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        // Full-bleed subtle architectural grid + soft ambient directional light sweep
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Precision background grid smoothly fades in (towards Pro) or dissolves (towards Student)
            if (gridAlpha > 0.004f) {
                val step = 44.dp.toPx()
                var gx = 0f
                while (gx < size.width) {
                    drawLine(
                        color = accent.copy(alpha = gridAlpha),
                        start = Offset(gx, 0f),
                        end = Offset(gx, size.height),
                        strokeWidth = 1f,
                    )
                    gx += step
                }
                var gy = 0f
                while (gy < size.height) {
                    drawLine(
                        color = accent.copy(alpha = gridAlpha),
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 1f,
                    )
                    gy += step
                }
            }

            // Soft diagonal gradient light sweep gliding across the canvas (zero harsh particles)
            val sweepX = lerp(-size.width * 0.4f, size.width * 1.4f, t)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.18f),
                        accent2.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(sweepX, size.height * 0.36f),
                    radius = size.minDimension * 0.85f,
                ),
                radius = size.minDimension * 0.85f,
                center = Offset(sweepX, size.height * 0.36f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 24.dp)
                .graphicsLayer {
                    scaleX = surfaceScale
                    scaleY = surfaceScale
                    translationY = parallaxOffsetPx
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Layered Dashboard Silhouette Preview smoothly morphing geometry & density
            MorphingDashboardSurface(
                fromSpec = fromSpec,
                toSpec = toSpec,
                progress = t,
                accent = accent,
                accent2 = accent2,
                cornerDp = cornerDp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .testTag("seamless_transition_surface_preview"),
            )

            // Refined, understated directional typography (NO giant "SWITCHING" letters)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.alpha(lerp(0.5f, 1f, t)),
                ) {
                    ProfilePillLabel(
                        text = strings.profileLabel(fromProfile),
                        tint = fromSpec.accent,
                        highlighted = false,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.9f),
                        modifier = Modifier.size(16.dp),
                    )
                    ProfilePillLabel(
                        text = strings.profileLabel(toProfile),
                        tint = toSpec.accent,
                        highlighted = true,
                    )
                }

                HisabText(
                    text = headlineText,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("seamless_transition_title"),
                )

                HisabText(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .alpha(lerp(0.65f, 1f, t)),
                )

                Spacer(Modifier.height(2.dp))

                // Ultra-thin precision progress rule reflecting morph completion
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.36f)
                        .height(2.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(t.coerceIn(0.05f, 1f))
                            .height(2.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(accent, accent2))),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfilePillLabel(
    text: String,
    tint: Color,
    highlighted: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (highlighted) tint.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (highlighted) tint.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.16f),
        ),
    ) {
        HisabText(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlighted) Color.White else Color(0xFFCBD5E1),
            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

/**
 * Abstracted layered fintech dashboard preview morphing continuously between
 * Student (calm rounded hero + spacious pair), Personal (balanced hero + bills/budget bands),
 * and Professional (crisp structured hero + KPI strip + analytical trendline).
 */
@Composable
private fun MorphingDashboardSurface(
    fromSpec: TransitionVisualSpec,
    toSpec: TransitionVisualSpec,
    progress: Float,
    accent: Color,
    accent2: Color,
    cornerDp: Float,
    modifier: Modifier = Modifier,
) {
    val kpiAlpha = lerp(if (fromSpec.showKpiStrip) 1f else 0f, if (toSpec.showKpiStrip) 1f else 0f, progress)
    val curveAlpha = lerp(if (fromSpec.showCashFlowCurve) 1f else 0f, if (toSpec.showCashFlowCurve) 1f else 0f, progress)
    val densityBlend = lerp(fromSpec.densityLevel.toFloat(), toSpec.densityLevel.toFloat(), progress)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerDp.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(cornerDp.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 16.dp.toPx()
            val innerW = size.width - pad * 2
            val r = (cornerDp * 0.62f).dp.toPx()

            // Hero balance glass block (shrinks gently when adding Pro analytical density)
            val heroH = lerp(84.dp.toPx(), 58.dp.toPx(), ((densityBlend - 1f) / 2f).coerceIn(0f, 1f))
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), accent2.copy(alpha = 0.14f)),
                    start = Offset(pad, pad),
                    end = Offset(pad + innerW, pad + heroH),
                ),
                topLeft = Offset(pad, pad),
                size = Size(innerW, heroH),
                cornerRadius = CornerRadius(r, r),
            )
            // Subtle hero label + balance bar placeholder
            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(pad + 14.dp.toPx(), pad + 14.dp.toPx()),
                size = Size(innerW * 0.26f, 6.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.72f),
                topLeft = Offset(pad + 14.dp.toPx(), pad + heroH - 22.dp.toPx()),
                size = Size(innerW * 0.44f, 10.dp.toPx()),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            )

            // Secondary row: either 2 airy Student cards OR 3 crisp KPI tiles fading in/out
            val rowTop = pad + heroH + 12.dp.toPx()
            val rowH = 38.dp.toPx()
            val gap = 8.dp.toPx()
            val tileCount = if (kpiAlpha >= 0.45f) 3 else 2
            val tileW = (innerW - gap * (tileCount - 1)) / tileCount
            for (i in 0 until tileCount) {
                val tx = pad + i * (tileW + gap)
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.08f + 0.04f * kpiAlpha),
                    topLeft = Offset(tx, rowTop),
                    size = Size(tileW, rowH),
                    cornerRadius = CornerRadius(r * 0.65f, r * 0.65f),
                )
                drawRoundRect(
                    color = (if (i == 0) accent else if (i == 1) accent2 else Color.White).copy(alpha = 0.55f),
                    topLeft = Offset(tx + 10.dp.toPx(), rowTop + rowH * 0.42f),
                    size = Size(tileW * 0.52f, 6.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )
            }

            // Bottom analytics / overview area
            val chartTop = rowTop + rowH + 12.dp.toPx()
            val chartH = (size.height - chartTop - pad).coerceAtLeast(16.dp.toPx())
            drawRoundRect(
                color = Color.White.copy(alpha = 0.04f),
                topLeft = Offset(pad, chartTop),
                size = Size(innerW, chartH),
                cornerRadius = CornerRadius(r * 0.65f, r * 0.65f),
            )

            // Bars morph smoothly in width & count from airy (5) to executive (10)
            val barCount = if (densityBlend > 2.2f) 10 else if (densityBlend > 1.4f) 7 else 5
            val barGap = innerW / (barCount + 1.5f)
            val barW = barGap * 0.56f
            for (i in 0 until barCount) {
                val bx = pad + 14.dp.toPx() + i * ((innerW - 28.dp.toPx() - barW) / (barCount - 1).coerceAtLeast(1))
                val frac = 0.30f + 0.48f * (((i * 3 + 1) % 5) / 4f)
                val bh = (chartH - 16.dp.toPx()) * frac * (0.65f + 0.35f * progress)
                drawRoundRect(
                    color = (if (i % 3 == 0) accent2 else accent).copy(alpha = 0.46f),
                    topLeft = Offset(bx, chartTop + chartH - 8.dp.toPx() - bh),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius((cornerDp * 0.25f).dp.toPx(), (cornerDp * 0.25f).dp.toPx()),
                )
            }

            // Crisp cash-flow bezier line fades in smoothly ONLY when transitioning toward Professional
            if (curveAlpha > 0.02f) {
                val path = Path().apply {
                    val pts = 7
                    for (i in 0..pts) {
                        val fx = i.toFloat() / pts
                        val x = pad + 12.dp.toPx() + (innerW - 24.dp.toPx()) * fx
                        val y = chartTop + chartH * (0.68f - fx * 0.32f - (if (i % 2 == 0) 0.14f else -0.06f))
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = 0.78f * curveAlpha),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }
    }
}
