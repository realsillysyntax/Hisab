package com.zakiahasan.hisab.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.hypot

/**
 * Lightweight, non-blocking Canvas overlay that plays a theme's signature reveal animation
 * strictly when the user explicitly applies or switches a theme (never on cold start,
 * never under Reduced Motion, and zero touch interception).
 */
@Composable
fun ThemeTransitionOverlay(
    themeId: HisabThemeId,
    triggerNonce: Int,
    modifier: Modifier = Modifier,
) {
    val reduced = LocalReducedMotion.current
    val progress = remember { Animatable(1f) }
    var activeSpec by remember { mutableStateOf<HisabThemeSpec?>(null) }

    LaunchedEffect(triggerNonce) {
        if (triggerNonce <= 0 || reduced) {
            activeSpec = null
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        activeSpec = HisabThemeCatalog.specFor(themeId)
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 680,
                easing = CubicBezierEasing(0.18f, 0.88f, 0.30f, 1f),
            ),
        )
        activeSpec = null
    }

    val spec = activeSpec ?: return
    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        when (spec.transitionStyle) {
            ThemeTransitionStyle.LIME_ENERGY_SWEEP -> drawLimeSweep(p, spec)
            ThemeTransitionStyle.LAVENDER_BLOOM -> drawLavenderBloom(p, spec)
            ThemeTransitionStyle.ORCHID_WAVE -> drawOrchidWave(p, spec)
            ThemeTransitionStyle.PAPER_WASH -> drawPaperWash(p, spec)
            ThemeTransitionStyle.EMBER_SWEEP -> drawEmberSweep(p, spec)
            ThemeTransitionStyle.COBALT_PULSE -> drawCobaltPulse(p, spec)
        }
    }
}

private fun DrawScope.drawLimeSweep(p: Float, spec: HisabThemeSpec) {
    val fade = (1f - p).coerceIn(0f, 1f)
    val bandCenter = -size.width * 0.35f + (size.width * 1.85f) * p
    val bandWidth = size.width * 0.42f
    rotate(degrees = -18f, pivot = center) {
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    spec.swatchPrimary.copy(alpha = 0.28f * fade),
                    Color(0xFFD9F99D).copy(alpha = 0.46f * fade),
                    spec.swatchSecondary.copy(alpha = 0.16f * fade),
                    Color.Transparent,
                ),
                startX = bandCenter - bandWidth,
                endX = bandCenter + bandWidth,
            ),
            topLeft = Offset(-size.width * 0.5f, -size.height * 0.5f),
            size = androidx.compose.ui.geometry.Size(size.width * 2f, size.height * 2f),
        )
    }
}

private fun DrawScope.drawLavenderBloom(p: Float, spec: HisabThemeSpec) {
    val fade = kotlin.math.sin(p * Math.PI).toFloat().coerceIn(0f, 1f)
    val maxR = hypot(size.width, size.height) * 0.85f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFE9D5FF).copy(alpha = 0.42f * fade),
                spec.swatchSecondary.copy(alpha = 0.26f * fade),
                Color.Transparent,
            ),
            center = Offset(size.width * 0.5f, size.height * (0.42f - 0.12f * p)),
            radius = (maxR * (0.18f + 0.82f * p)).coerceAtLeast(1f),
        ),
        radius = maxR,
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFC4B5FD).copy(alpha = 0.28f * fade),
                Color.Transparent,
            ),
            center = Offset(size.width * (0.2f + 0.5f * p), size.height * 0.72f),
            radius = (size.minDimension * 0.65f).coerceAtLeast(1f),
        ),
        radius = size.minDimension * 0.65f,
    )
}

private fun DrawScope.drawOrchidWave(p: Float, spec: HisabThemeSpec) {
    val fade = (1f - p).coerceIn(0f, 1f)
    val waveY = size.height * (1.15f - 1.35f * p)
    val amp = size.height * 0.06f
    val path = Path().apply {
        moveTo(0f, waveY)
        cubicTo(
            size.width * 0.30f, waveY - amp,
            size.width * 0.68f, waveY + amp,
            size.width, waveY - amp * 0.4f,
        )
        lineTo(size.width, waveY + size.height * 0.42f)
        lineTo(0f, waveY + size.height * 0.42f)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF0ABFC).copy(alpha = 0.42f * fade),
                spec.swatchPrimary.copy(alpha = 0.26f * fade),
                spec.swatchSecondary.copy(alpha = 0.10f * fade),
                Color.Transparent,
            ),
            startY = waveY - amp,
            endY = waveY + size.height * 0.42f,
        ),
    )
}

private fun DrawScope.drawPaperWash(p: Float, spec: HisabThemeSpec) {
    val fade = (1f - p * 0.92f).coerceIn(0f, 1f) * kotlin.math.sin(p * Math.PI).toFloat().coerceIn(0f, 1f) * 1.2f
    val sweepX = size.width * (-0.3f + 1.6f * p)
    val washWidth = size.width * 0.55f
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFFFDE68A).copy(alpha = 0.20f * fade.coerceIn(0f, 1f)),
                Color(0xFFEA580C).copy(alpha = 0.24f * fade.coerceIn(0f, 1f)),
                spec.swatchPrimary.copy(alpha = 0.14f * fade.coerceIn(0f, 1f)),
                Color.Transparent,
            ),
            startX = sweepX - washWidth,
            endX = sweepX + washWidth,
        ),
    )
}

private fun DrawScope.drawEmberSweep(p: Float, spec: HisabThemeSpec) {
    val fade = (1f - p).coerceIn(0f, 1f)
    val startX = -size.width * 0.25f + size.width * 1.55f * p
    val w = size.width * 0.45f
    rotate(degrees = 22f, pivot = center) {
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    spec.swatchSecondary.copy(alpha = 0.28f * fade),
                    spec.swatchPrimary.copy(alpha = 0.44f * fade),
                    Color(0xFFFEF3C7).copy(alpha = 0.24f * fade),
                    Color.Transparent,
                ),
                startX = startX - w,
                endX = startX + w,
            ),
            topLeft = Offset(-size.width * 0.5f, -size.height * 0.5f),
            size = androidx.compose.ui.geometry.Size(size.width * 2f, size.height * 2f),
        )
    }
}

private fun DrawScope.drawCobaltPulse(p: Float, spec: HisabThemeSpec) {
    val fade = kotlin.math.sin(p * Math.PI).toFloat().coerceIn(0f, 1f)
    val maxR = hypot(size.width, size.height) * 0.85f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                spec.swatchSecondary.copy(alpha = 0.34f * fade),
                spec.swatchPrimary.copy(alpha = 0.18f * fade),
                Color.Transparent,
            ),
            center = Offset(size.width * 0.5f, size.height * 0.35f),
            radius = (maxR * (0.15f + 0.85f * p)).coerceAtLeast(1f),
        ),
        radius = maxR,
    )
}
