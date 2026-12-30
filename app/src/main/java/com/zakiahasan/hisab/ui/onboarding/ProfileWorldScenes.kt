package com.zakiahasan.hisab.ui.onboarding

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.core.ExperienceProfile
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Distinct color, lighting, and artwork specification for each profile's loading world.
 * Zero neon gradients, zero rainbow accents, and intentional typography readability.
 */
@Immutable
internal data class ProfileWorldPalette(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val ambientGlow: Color,
    val secondaryGlow: Color,
    val letterStroke: Color,
    val letterInteriorBaseTop: Color,
    val letterInteriorBaseBottom: Color,
    val motifHighlight: Color,
    val motifSecondary: Color,
    val motifInk: Color,
    val titleColor: Color,
    val subtitleColor: Color,
    val badgeBg: Color,
    val badgeBorder: Color,
    val progressTrack: Color,
    val progressFillStart: Color,
    val progressFillEnd: Color,
    @DrawableRes val worldDrawableRes: Int,
)

internal fun worldPaletteFor(profile: ExperienceProfile): ProfileWorldPalette = when (profile) {
    ExperienceProfile.STUDENT -> ProfileWorldPalette(
        bgTop = Color(0xFF0A1E14),
        bgMid = Color(0xFF112D1F),
        bgBottom = Color(0xFF081710),
        ambientGlow = Color(0xFFF3C669),
        secondaryGlow = Color(0xFF6FA87C),
        letterStroke = Color(0xFFF6EFE0),
        letterInteriorBaseTop = Color(0xFF1D432E),
        letterInteriorBaseBottom = Color(0xFF0F261A),
        motifHighlight = Color(0xFFF5D07A),
        motifSecondary = Color(0xFFF6EFE0),
        motifInk = Color(0xFF163524),
        titleColor = Color(0xFFF8F2E6),
        subtitleColor = Color(0xFFD5DFD3),
        badgeBg = Color(0x28F6EFE0),
        badgeBorder = Color(0x4DF5D07A),
        progressTrack = Color(0x2EF6EFE0),
        progressFillStart = Color(0xFF81B98C),
        progressFillEnd = Color(0xFFF3C669),
        worldDrawableRes = R.drawable.world_student_scene_1798455393390,
    )
    ExperienceProfile.PERSONAL -> ProfileWorldPalette(
        bgTop = Color(0xFF18241C),
        bgMid = Color(0xFF233328),
        bgBottom = Color(0xFF131D16),
        ambientGlow = Color(0xFFDFC07C),
        secondaryGlow = Color(0xFF8BAE90),
        letterStroke = Color(0xFFF5EFE4),
        letterInteriorBaseTop = Color(0xFF3E5343),
        letterInteriorBaseBottom = Color(0xFF223026),
        motifHighlight = Color(0xFFE7C785),
        motifSecondary = Color(0xFFF5EFE4),
        motifInk = Color(0xFF243428),
        titleColor = Color(0xFFF7F2E8),
        subtitleColor = Color(0xFFDCE2D6),
        badgeBg = Color(0x28F5EFE4),
        badgeBorder = Color(0x4D8BAE90),
        progressTrack = Color(0x2DF5EFE4),
        progressFillStart = Color(0xFF8BAE90),
        progressFillEnd = Color(0xFFE2C17E),
        worldDrawableRes = R.drawable.world_personal_scene_1798455395303,
    )
    ExperienceProfile.PROFESSIONAL -> ProfileWorldPalette(
        bgTop = Color(0xFF071210),
        bgMid = Color(0xFF0B221B),
        bgBottom = Color(0xFF060B0E),
        ambientGlow = Color(0xFFC9A45C),
        secondaryGlow = Color(0xFF1C5E4B),
        letterStroke = Color(0xFFEAD7AE),
        letterInteriorBaseTop = Color(0xFF103128),
        letterInteriorBaseBottom = Color(0xFF0B1418),
        motifHighlight = Color(0xFFD8B774),
        motifSecondary = Color(0xFFF2EDE2),
        motifInk = Color(0xFF091B16),
        titleColor = Color(0xFFF4EFE5),
        subtitleColor = Color(0xFFC9D4CF),
        badgeBg = Color(0x240F2D24),
        badgeBorder = Color(0x52C9A45C),
        progressTrack = Color(0x2AF2EDE2),
        progressFillStart = Color(0xFF2C8A6E),
        progressFillEnd = Color(0xFFD8B774),
        worldDrawableRes = R.drawable.world_professional_scene_1798455395137,
    )
}

/**
 * Loads a downsampled RGB_565 panoramic world illustration (~530 KB in memory instead
 * of ~4.2 MB) and safely handles headless/Robolectric environments without failing.
 */
@Composable
internal fun rememberProfileWorldBitmap(profile: ExperienceProfile): Bitmap? {
    val context = LocalContext.current
    val resId = remember(profile) { worldPaletteFor(profile).worldDrawableRes }
    val bitmap = remember(context, resId) {
        decodeSampledWorldBitmap(context, resId)
    }
    DisposableEffect(bitmap) {
        onDispose {
            // Leave GC/Android runtime free; avoid premature recycle while draw pass might finish
        }
    }
    return bitmap
}

private val worldBitmapCache = object : LruCache<Int, Bitmap>(2 * 1024 * 1024) {
    override fun sizeOf(key: Int, value: Bitmap): Int = value.allocationByteCount.coerceAtLeast(1)
}

internal fun decodeSampledWorldBitmap(context: Context, @DrawableRes resId: Int): Bitmap? {
    worldBitmapCache.get(resId)?.let { cached ->
        if (!cached.isRecycled) return cached
        worldBitmapCache.remove(resId)
    }
    return runCatching {
        val opts = BitmapFactory.Options().apply {
            inSampleSize = 2
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        BitmapFactory.decodeResource(context.resources, resId, opts)?.also { decoded ->
            if (!decoded.isRecycled && decoded.allocationByteCount <= 1_500_000) {
                worldBitmapCache.put(resId, decoded)
            }
        }
    }.getOrNull()
}

internal class SceneDrawScratch {
    val rectA = RectF()
    val rectB = RectF()
    val path = Path()
}

/**
 * Draws the full-bleed atmospheric backdrop environment surrounding the central hero typography.
 * Blooms smoothly from subdued depth toward composed world warmth after letters fill.
 */
internal fun DrawScope.drawWorldEnvironmentBackdrop(
    profile: ExperienceProfile,
    palette: ProfileWorldPalette,
    ambientBloom: Float,
    worldPhase: Float,
) {
    when (profile) {
        ExperienceProfile.STUDENT -> {
            // Warm morning window sunbeams descending softly across deep forest matte
            val rayAlpha = 0.04f + 0.08f * ambientBloom
            val beamPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * 0.05f, 0f)
                lineTo(size.width * 0.42f, 0f)
                lineTo(size.width * 0.78f, size.height)
                lineTo(size.width * 0.25f, size.height)
                close()
            }
            drawPath(
                path = beamPath,
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        palette.ambientGlow.copy(alpha = rayAlpha),
                        Color.Transparent,
                    ),
                    start = Offset(size.width * 0.2f, 0f),
                    end = Offset(size.width * 0.65f, size.height * 0.9f),
                ),
            )
            // Quiet study desk horizon line along lower third
            drawLine(
                color = palette.letterStroke.copy(alpha = 0.07f + 0.07f * ambientBloom),
                start = Offset(0f, size.height * 0.72f),
                end = Offset(size.width, size.height * 0.72f),
                strokeWidth = 1.dp.toPx(),
            )
            // Gentle drifting sunlight motes (minimal, refined, not particle confetti)
            for (i in 0 until 7) {
                val fx = ((i * 0.17f + 0.12f) % 0.86f) + 0.07f
                val fy = ((i * 0.23f + worldPhase * 0.08f) % 0.64f) + 0.16f
                drawCircle(
                    color = palette.ambientGlow.copy(alpha = (0.12f + 0.10f * ambientBloom) * (0.6f + 0.4f * sin(worldPhase * 2 * PI + i).toFloat())),
                    radius = (1.5f + (i % 2)).dp.toPx(),
                    center = Offset(size.width * fx, size.height * fy),
                )
            }
        }
        ExperienceProfile.PERSONAL -> {
            // Soft sunlit ivory-gold morning glow & warm architectural arch framing
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(
                        palette.ambientGlow.copy(alpha = 0.12f + 0.10f * ambientBloom),
                        palette.secondaryGlow.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.44f),
                    radius = size.minDimension * 0.72f,
                ),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.5f, size.height * 0.44f),
            )
            val archAlpha = 0.07f + 0.08f * ambientBloom
            drawArc(
                color = palette.letterStroke.copy(alpha = archAlpha),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width * 0.12f, size.height * 0.18f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height * 0.62f),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawLine(
                color = palette.secondaryGlow.copy(alpha = archAlpha),
                start = Offset(size.width * 0.08f, size.height * 0.74f),
                end = Offset(size.width * 0.92f, size.height * 0.74f),
                strokeWidth = 1.dp.toPx(),
            )
        }
        ExperienceProfile.PROFESSIONAL -> {
            // Precision executive coordinate grid & brushed champagne-gold horizon rule
            val gridAlpha = 0.04f + 0.05f * ambientBloom
            val step = 52.dp.toPx()
            var gx = (size.width % step) * 0.5f
            while (gx < size.width) {
                drawLine(
                    color = palette.ambientGlow.copy(alpha = gridAlpha),
                    start = Offset(gx, 0f),
                    end = Offset(gx, size.height),
                    strokeWidth = 0.8f,
                )
                gx += step
            }
            var gy = (size.height % step) * 0.5f
            while (gy < size.height) {
                drawLine(
                    color = palette.secondaryGlow.copy(alpha = gridAlpha * 1.15f),
                    start = Offset(0f, gy),
                    end = Offset(size.width, gy),
                    strokeWidth = 0.8f,
                )
                gy += step
            }
            drawLine(
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(Color.Transparent, palette.ambientGlow.copy(alpha = 0.28f + 0.22f * ambientBloom), Color.Transparent),
                ),
                start = Offset(0f, size.height * 0.73f),
                end = Offset(size.width, size.height * 0.73f),
                strokeWidth = 1.2.dp.toPx(),
            )
        }
    }
}

/**
 * Draws the unique horizontal slice of the profile's panoramic scene plus bespoke
 * letter-specific vector illustration details inside an already active `SRC_IN`
 * single-letter mask layer. Every letter index renders a distinctly different scene crop.
 */
internal fun drawUniqueLetterIllustrationScene(
    canvas: Canvas,
    letterBounds: RectF,
    letterIndex: Int,
    letterCount: Int,
    profile: ExperienceProfile,
    palette: ProfileWorldPalette,
    worldBitmap: Bitmap?,
    fillProgress: Float,
    worldPhase: Float,
    paint: Paint,
    bitmapRectDst: RectF,
    bitmapRectSrc: Rect,
    scratch: SceneDrawScratch = SceneDrawScratch(),
) {
    val left = letterBounds.left
    val top = letterBounds.top
    val right = letterBounds.right
    val bottom = letterBounds.bottom
    val lw = (right - left).coerceAtLeast(8f)
    val lh = (bottom - top).coerceAtLeast(8f)

    // Rising interior reveal clip inside this specific letter
    val revealTop = bottom - (lh * fillProgress.coerceIn(0f, 1f))
    val saveReveal = canvas.save()
    canvas.clipRect(left - 2f, revealTop, right + 2f, bottom + 2f)

    // 1. Rich tonal interior foundation (so even edges look cohesive)
    paint.style = Paint.Style.FILL
    paint.xfermode = null
    paint.shader = LinearGradient(
        left, top, left, bottom,
        palette.letterInteriorBaseTop.toArgb(),
        palette.letterInteriorBaseBottom.toArgb(),
        Shader.TileMode.CLAMP,
    )
    canvas.drawRect(left, top, right, bottom, paint)
    paint.shader = null

    // 2. Distinct horizontal slice from the bespoke 16:9 panoramic world artwork
    if (worldBitmap != null && !worldBitmap.isRecycled && worldBitmap.width > 16 && worldBitmap.height > 16) {
        val bw = worldBitmap.width
        val bh = worldBitmap.height
        val sliceWidth = (bw * 0.24f).toInt().coerceIn(24, bw)
        val safeCount = (letterCount - 1).coerceAtLeast(1)
        val maxStartX = (bw - sliceWidth).coerceAtLeast(1)
        val panDrift = (sin((worldPhase * 2f * PI) + letterIndex * 0.85).toFloat() * 0.04f)
        val centerFrac = ((letterIndex.toFloat() / safeCount.toFloat()) + panDrift).coerceIn(0f, 1f)
        val srcLeft = (centerFrac * maxStartX).toInt().coerceIn(0, maxStartX)

        val panYShift = ((worldPhase - 0.5f) * bh * 0.08f).toInt()
        val cropHeight = (bh * 0.84f).toInt().coerceIn(24, bh)
        val srcTop = ((bh - cropHeight) / 2 + panYShift).coerceIn(0, (bh - cropHeight).coerceAtLeast(0))

        bitmapRectSrc.set(srcLeft, srcTop, srcLeft + sliceWidth, srcTop + cropHeight)
        bitmapRectDst.set(left - lw * 0.08f, top - lh * 0.04f, right + lw * 0.08f, bottom + lh * 0.04f)
        paint.alpha = 235
        canvas.drawBitmap(worldBitmap, bitmapRectSrc, bitmapRectDst, paint)
        paint.alpha = 255
    }

    // 3. Soft vignette wash + crisp letter-index-specific vector details so every single glyph
    // carries unmistakable thematic iconography even on compact devices or headless test renderers
    drawLetterSpecificVectorVignette(
        canvas = canvas,
        bounds = letterBounds,
        letterIndex = letterIndex,
        profile = profile,
        palette = palette,
        worldPhase = worldPhase,
        paint = paint,
        scratch = scratch,
    )

    // 4. Warm golden/champagne rising meniscus highlight along the fill edge while actively filling
    if (fillProgress in 0.04f..0.96f) {
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            left, revealTop, left, revealTop + (lh * 0.14f).coerceAtLeast(8f),
            palette.ambientGlow.copy(alpha = 0.65f).toArgb(),
            Color.Transparent.toArgb(),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(left, revealTop, right, revealTop + (lh * 0.16f).coerceAtLeast(8f), paint)
        paint.shader = null
    }

    canvas.restoreToCount(saveReveal)
}

private fun drawLetterSpecificVectorVignette(
    canvas: Canvas,
    bounds: RectF,
    letterIndex: Int,
    profile: ExperienceProfile,
    palette: ProfileWorldPalette,
    worldPhase: Float,
    paint: Paint,
    scratch: SceneDrawScratch,
) {
    val l = bounds.left
    val t = bounds.top
    val r = bounds.right
    val b = bounds.bottom
    val w = (r - l).coerceAtLeast(8f)
    val h = (b - t).coerceAtLeast(8f)
    val cx = (l + r) * 0.5f
    val cy = (t + b) * 0.5f
    val drift = sin(worldPhase * 2f * PI + letterIndex * 1.1).toFloat() * (h * 0.025f)

    // Subtle atmospheric contrast glaze so highlights pop cleanly
    paint.style = Paint.Style.FILL
    paint.color = palette.letterInteriorBaseBottom.copy(alpha = 0.24f).toArgb()
    canvas.drawRect(l, t, r, b, paint)

    paint.strokeCap = Paint.Cap.ROUND
    paint.strokeJoin = Paint.Join.ROUND

    when (profile) {
        ExperienceProfile.STUDENT -> when (letterIndex % 7) {
            0 -> { // S: Arched study window & sunbeam diagonals
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = (w * 0.06f).coerceIn(1.5f, 3.5f)
                paint.color = palette.motifSecondary.copy(alpha = 0.62f).toArgb()
                scratch.rectA.set(l + w * 0.2f, t + h * 0.12f, r - w * 0.2f, t + h * 0.55f)
                canvas.drawArc(scratch.rectA, 180f, 180f, false, paint)
                paint.color = palette.motifHighlight.copy(alpha = 0.55f).toArgb()
                canvas.drawLine(l + w * 0.2f, t + h * 0.25f, r - w * 0.15f, b - h * 0.18f + drift, paint)
                canvas.drawLine(l + w * 0.35f, t + h * 0.20f, r - w * 0.05f, b - h * 0.28f + drift, paint)
            }
            1 -> { // T: Stacked hardcover study books
                paint.style = Paint.Style.FILL
                val topFracs = floatArrayOf(0.56f, 0.68f, 0.80f)
                val cols = intArrayOf(
                    palette.motifSecondary.copy(alpha = 0.68f).toArgb(),
                    palette.motifHighlight.copy(alpha = 0.68f).toArgb(),
                    palette.letterInteriorBaseTop.copy(alpha = 0.68f).toArgb(),
                )
                for (idx in 0 until 3) {
                    paint.color = cols[idx]
                    val bw = w * (0.58f - idx * 0.06f)
                    val topFrac = topFracs[idx]
                    scratch.rectA.set(cx - bw * 0.5f, t + h * topFrac + drift * 0.5f, cx + bw * 0.5f, t + h * (topFrac + 0.09f) + drift * 0.5f)
                    canvas.drawRoundRect(scratch.rectA, 3f, 3f, paint)
                }
            }
            2 -> { // U: Cute cat ears + graduation cap with gold tassel
                paint.style = Paint.Style.FILL
                paint.color = palette.motifSecondary.copy(alpha = 0.72f).toArgb()
                canvas.drawCircle(cx, cy + h * 0.16f + drift, w * 0.24f, paint)
                // Cap diamond mortarboard
                val capPath = scratch.path.apply {
                    reset()
                    moveTo(cx, t + h * 0.24f + drift)
                    lineTo(cx + w * 0.28f, t + h * 0.34f + drift)
                    lineTo(cx, t + h * 0.44f + drift)
                    lineTo(cx - w * 0.28f, t + h * 0.34f + drift)
                    close()
                }
                paint.color = palette.motifInk.copy(alpha = 0.85f).toArgb()
                canvas.drawPath(capPath, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                paint.color = palette.motifHighlight.copy(alpha = 0.90f).toArgb()
                canvas.drawLine(cx + w * 0.22f, t + h * 0.35f + drift, cx + w * 0.26f, t + h * 0.52f + drift, paint)
            }
            3 -> { // D: Open ruled notebook & fountain pen line
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.6f
                paint.color = palette.motifSecondary.copy(alpha = 0.54f).toArgb()
                for (row in 1..4) {
                    val ly = t + h * (0.28f + row * 0.12f)
                    canvas.drawLine(l + w * 0.22f, ly, r - w * 0.22f, ly, paint)
                }
                paint.strokeWidth = 2.4f
                paint.color = palette.motifHighlight.copy(alpha = 0.76f).toArgb()
                canvas.drawLine(l + w * 0.28f, b - h * 0.22f + drift, r - w * 0.22f, t + h * 0.26f + drift, paint)
            }
            4 -> { // E: Compass divider & warm steam curl
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.2f
                paint.color = palette.motifHighlight.copy(alpha = 0.75f).toArgb()
                canvas.drawLine(cx, t + h * 0.24f + drift, l + w * 0.28f, b - h * 0.20f, paint)
                canvas.drawLine(cx, t + h * 0.24f + drift, r - w * 0.28f, b - h * 0.20f, paint)
                canvas.drawCircle(cx, t + h * 0.24f + drift, w * 0.07f, paint)
            }
            5 -> { // N: Study lamp beam cone
                paint.style = Paint.Style.FILL
                val cone = scratch.path.apply {
                    reset()
                    moveTo(cx - w * 0.14f, t + h * 0.30f + drift)
                    lineTo(cx + w * 0.14f, t + h * 0.30f + drift)
                    lineTo(r - w * 0.12f, b - h * 0.12f)
                    lineTo(l + w * 0.12f, b - h * 0.12f)
                    close()
                }
                paint.color = palette.motifHighlight.copy(alpha = 0.26f).toArgb()
                canvas.drawPath(cone, paint)
            }
            else -> { // T: Botanical fern leaves
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.2f
                paint.color = palette.secondaryGlow.copy(alpha = 0.78f).toArgb()
                canvas.drawLine(cx, b - h * 0.14f, cx, t + h * 0.24f + drift, paint)
                for (leaf in 0..2) {
                    val ly = b - h * (0.28f + leaf * 0.16f) + drift * 0.5f
                    canvas.drawLine(cx, ly, cx - w * 0.20f, ly - h * 0.08f, paint)
                    canvas.drawLine(cx, ly, cx + w * 0.20f, ly - h * 0.08f, paint)
                }
            }
        }

        ExperienceProfile.PERSONAL -> when (letterIndex % 8) {
            0 -> { // P: Flowing sunlit curtain folds
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.2f
                paint.color = palette.motifSecondary.copy(alpha = 0.56f).toArgb()
                for (col in 0..2) {
                    val px = l + w * (0.28f + col * 0.22f)
                    canvas.drawLine(px, t + h * 0.14f, px + drift * 0.6f, b - h * 0.14f, paint)
                }
            }
            1 -> { // E: Home calendar grid with marked today highlight
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.6f
                paint.color = palette.motifSecondary.copy(alpha = 0.52f).toArgb()
                scratch.rectA.set(l + w * 0.22f, t + h * 0.26f, r - w * 0.22f, b - h * 0.24f)
                canvas.drawRoundRect(scratch.rectA, 4f, 4f, paint)
                paint.style = Paint.Style.FILL
                paint.color = palette.motifHighlight.copy(alpha = 0.75f).toArgb()
                canvas.drawCircle(cx + w * 0.10f, cy + h * 0.06f + drift * 0.4f, w * 0.08f, paint)
            }
            2 -> { // R: Glass savings jar + coin & sprout
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.0f
                paint.color = palette.motifSecondary.copy(alpha = 0.66f).toArgb()
                scratch.rectA.set(l + w * 0.24f, t + h * 0.34f, r - w * 0.24f, b - h * 0.16f)
                canvas.drawRoundRect(scratch.rectA, 6f, 6f, paint)
                paint.style = Paint.Style.FILL
                paint.color = palette.motifHighlight.copy(alpha = 0.78f).toArgb()
                canvas.drawCircle(cx - w * 0.08f, b - h * 0.26f + drift * 0.5f, w * 0.07f, paint)
                canvas.drawCircle(cx + w * 0.08f, b - h * 0.31f + drift * 0.5f, w * 0.07f, paint)
            }
            3 -> { // S: Olive stitched wallet fold
                paint.style = Paint.Style.FILL
                paint.color = palette.secondaryGlow.copy(alpha = 0.58f).toArgb()
                scratch.rectA.set(l + w * 0.20f, cy - h * 0.16f, r - w * 0.20f, cy + h * 0.20f)
                canvas.drawRoundRect(scratch.rectA, 6f, 6f, paint)
                paint.color = palette.motifHighlight.copy(alpha = 0.85f).toArgb()
                canvas.drawCircle(r - w * 0.30f, cy + h * 0.02f, w * 0.06f, paint)
            }
            4 -> { // O: Everyday woven tote bag handle & body
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.2f
                paint.color = palette.motifSecondary.copy(alpha = 0.66f).toArgb()
                scratch.rectA.set(cx - w * 0.16f, t + h * 0.22f, cx + w * 0.16f, t + h * 0.48f)
                canvas.drawArc(scratch.rectA, 180f, 180f, false, paint)
                canvas.drawRect(l + w * 0.24f, t + h * 0.36f, r - w * 0.24f, b - h * 0.20f, paint)
            }
            5 -> { // N: Monstera potted leaf silhouette
                paint.style = Paint.Style.FILL
                paint.color = palette.secondaryGlow.copy(alpha = 0.68f).toArgb()
                scratch.rectA.set(cx - w * 0.22f, t + h * 0.24f + drift, cx + w * 0.22f, cy + h * 0.14f + drift)
                canvas.drawOval(scratch.rectA, paint)
                paint.color = palette.motifSecondary.copy(alpha = 0.58f).toArgb()
                canvas.drawRect(cx - w * 0.14f, cy + h * 0.16f, cx + w * 0.14f, b - h * 0.18f, paint)
            }
            6 -> { // A: Warm morning coffee cup & planner
                paint.style = Paint.Style.FILL
                paint.color = palette.motifSecondary.copy(alpha = 0.66f).toArgb()
                scratch.rectA.set(cx - w * 0.18f, cy, cx + w * 0.18f, b - h * 0.22f)
                canvas.drawRoundRect(scratch.rectA, 5f, 5f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.8f
                paint.color = palette.motifHighlight.copy(alpha = 0.65f).toArgb()
                scratch.rectB.set(cx - w * 0.08f, t + h * 0.28f + drift, cx + w * 0.08f, cy - h * 0.04f + drift)
                canvas.drawArc(scratch.rectB, 90f, 180f, false, paint)
            }
            else -> { // L: Warm brass lamp & shelf line
                paint.style = Paint.Style.FILL
                paint.color = palette.motifHighlight.copy(alpha = 0.60f).toArgb()
                scratch.rectA.set(cx - w * 0.24f, t + h * 0.26f + drift, cx + w * 0.24f, t + h * 0.54f + drift)
                canvas.drawArc(scratch.rectA, 180f, 180f, true, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                paint.color = palette.motifSecondary.copy(alpha = 0.55f).toArgb()
                canvas.drawLine(l + w * 0.18f, b - h * 0.22f, r - w * 0.18f, b - h * 0.22f, paint)
            }
        }

        ExperienceProfile.PROFESSIONAL -> when (letterIndex % 6) {
            0 -> { // Vertical architectural emerald columns
                paint.style = Paint.Style.FILL
                paint.color = palette.motifHighlight.copy(alpha = 0.50f).toArgb()
                for (bar in 0..2) {
                    val bx = l + w * (0.24f + bar * 0.22f)
                    val bh = h * (0.34f + bar * 0.14f)
                    canvas.drawRect(bx, b - bh - h * 0.14f + drift * 0.5f, bx + w * 0.12f, b - h * 0.14f, paint)
                }
            }
            1 -> { // Champagne-gold cash-flow ribbon line
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.6f
                paint.color = palette.motifHighlight.copy(alpha = 0.85f).toArgb()
                val curve = scratch.path.apply {
                    reset()
                    moveTo(l + w * 0.16f, b - h * 0.24f)
                    quadTo(cx, t + h * 0.32f + drift, r - w * 0.16f, t + h * 0.24f)
                }
                canvas.drawPath(curve, paint)
            }
            2 -> { // Crisp circular allocation donut ring
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = (w * 0.08f).coerceIn(2f, 5f)
                paint.color = palette.motifHighlight.copy(alpha = 0.78f).toArgb()
                val rad = w.coerceAtMost(h) * 0.24f
                scratch.rectA.set(cx - rad, cy - rad + drift * 0.5f, cx + rad, cy + rad + drift * 0.5f)
                canvas.drawArc(scratch.rectA, -90f, 240f, false, paint)
                paint.color = palette.motifSecondary.copy(alpha = 0.55f).toArgb()
                canvas.drawArc(scratch.rectA, 150f, 110f, false, paint)
            }
            3 -> { // Bound cream executive financial report dossier
                paint.style = Paint.Style.FILL
                paint.color = palette.motifSecondary.copy(alpha = 0.48f).toArgb()
                scratch.rectA.set(l + w * 0.24f, t + h * 0.24f, r - w * 0.24f, b - h * 0.22f)
                canvas.drawRoundRect(scratch.rectA, 4f, 4f, paint)
                paint.color = palette.motifHighlight.copy(alpha = 0.88f).toArgb()
                canvas.drawRect(l + w * 0.24f, cy - h * 0.03f, r - w * 0.24f, cy + h * 0.03f, paint)
            }
            4 -> { // Precision grid & baseline ticks
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.4f
                paint.color = palette.motifSecondary.copy(alpha = 0.42f).toArgb()
                for (row in 1..3) {
                    val y = t + h * (row * 0.25f)
                    canvas.drawLine(l + w * 0.14f, y, r - w * 0.14f, y, paint)
                }
                paint.color = palette.motifHighlight.copy(alpha = 0.76f).toArgb()
                canvas.drawLine(cx, t + h * 0.16f, cx, b - h * 0.16f, paint)
            }
            else -> { // Dusk executive skyline silhouette
                paint.style = Paint.Style.FILL
                paint.color = palette.motifSecondary.copy(alpha = 0.36f).toArgb()
                canvas.drawRect(l + w * 0.18f, cy, l + w * 0.36f, b - h * 0.14f, paint)
                canvas.drawRect(l + w * 0.40f, t + h * 0.34f, l + w * 0.62f, b - h * 0.14f, paint)
                canvas.drawRect(l + w * 0.66f, cy + h * 0.08f, r - w * 0.16f, b - h * 0.14f, paint)
            }
        }
    }
}
