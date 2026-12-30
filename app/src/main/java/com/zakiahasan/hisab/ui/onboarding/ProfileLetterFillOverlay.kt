package com.zakiahasan.hisab.ui.onboarding

import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.i18n.OnboardingStrings
import com.zakiahasan.hisab.ui.ProfileInitProgressState
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import kotlinx.coroutines.delay
import kotlin.math.min

private val EditorialEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Redesigned, cinema-grade profile entry & loading screen for **Hisab — হিসাব**.
 *
 * Choreography:
 * 1. Elegant **Hisab — হিসাব** brand lockup fades in cleanly.
 * 2. Selected profile title (`STUDENT`, `PERSONAL`, or `PROFESSIONAL`) reveals **letter by letter**
 *    as crisp luminous silhouettes.
 * 3. Each letter immediately fills internally using an isolated per-letter `saveLayer` +
 *    `PorterDuff.Mode.SRC_IN` mask clipping a unique horizontal scene crop + bespoke illustrated
 *    vignette tailored to that specific profile world.
 * 4. Surrounding world environment blooms smoothly while the honest bottom progress bar tracks
 *    real initialization work ([initState]) before entering the next screen.
 */
@Composable
fun LetterFillCinematicScreen(
    profile: ExperienceProfile,
    strings: OnboardingStrings,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    autoAdvance: Boolean = true,
    initState: ProfileInitProgressState? = null,
) {
    val context = LocalContext.current
    val reduced = LocalReducedMotion.current
    val palette = remember(profile) { worldPaletteFor(profile) }
    val worldBitmap = rememberProfileWorldBitmap(profile)
    val word = strings.cinematicWord(profile)
    val microcopy = strings.cinematicMicrocopy(profile)
    val loadingStatusText = strings.loadingTitle(profile)

    val brandAlpha = remember(profile, reduced) { Animatable(if (reduced) 1f else 0f) }
    val revealProgress = remember(profile, reduced) { Animatable(if (reduced) 1f else 0f) }
    val environmentBloom = remember(profile, reduced) { Animatable(if (reduced) 1f else 0f) }
    val microAlpha = remember(profile, reduced) { Animatable(if (reduced) 1f else 0f) }
    var animSequenceFinished by rememberSaveable(profile.key) { mutableStateOf(reduced) }

    val infiniteTransition = rememberInfiniteTransition(label = "profile_world_motion")
    val worldPhase by if (reduced) {
        remember { mutableStateOf(0.32f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "world_drift_phase",
        )
    }

    val isInitReady = initState == null || initState.isComplete
    var completedOnce by rememberSaveable(profile.key) { mutableStateOf(false) }

    val triggerCompleteIfReady: () -> Unit = {
        if (!completedOnce && isInitReady) {
            completedOnce = true
            onComplete()
        }
    }

    // Drive signature editorial animation sequence cleanly without duplicate restarts on resume
    LaunchedEffect(profile, reduced) {
        if (reduced || animSequenceFinished) {
            brandAlpha.snapTo(1f)
            revealProgress.snapTo(1f)
            environmentBloom.snapTo(1f)
            microAlpha.snapTo(1f)
            animSequenceFinished = true
            return@LaunchedEffect
        }
        brandAlpha.animateTo(1f, animationSpec = tween(durationMillis = 420, easing = EditorialEase))
        revealProgress.animateTo(1f, animationSpec = tween(durationMillis = 2500, easing = EditorialEase))
        environmentBloom.animateTo(1f, animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing))
        microAlpha.animateTo(1f, animationSpec = tween(durationMillis = 420, easing = EditorialEase))
        animSequenceFinished = true
    }

    // Advance ONLY when both the visual choreography AND actual initialization are finished
    LaunchedEffect(autoAdvance, animSequenceFinished, isInitReady) {
        if (autoAdvance && animSequenceFinished && isInitReady && !completedOnce) {
            delay(if (reduced) 420L else 520L)
            triggerCompleteIfReady()
        }
    }

    // Honest combined progress value: never displays 100% if real async init is still pending
    val visualProgress = (brandAlpha.value * 0.14f + revealProgress.value * 0.72f + environmentBloom.value * 0.14f)
        .coerceIn(0.04f, 1f)
    val honestProgress = if (initState != null) {
        if (initState.isComplete) {
            visualProgress
        } else {
            min(visualProgress, initState.progress.coerceIn(0.08f, 0.94f))
        }
    } else {
        visualProgress
    }

    val displayTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.space_grotesk) }
            .getOrNull()
            ?: Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom),
                ),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (isInitReady) {
                        triggerCompleteIfReady()
                    }
                },
            )
            .testTag("cinematic_entry_screen"),
    ) {
        // 1. Subtle blooming atmospheric world photography + editorial backdrop geometry
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bmp = worldBitmap
            val bloom = environmentBloom.value
            if (bmp != null && !bmp.isRecycled && bmp.width > 16 && bmp.height > 16) {
                val imgAlpha = 0.05f + 0.16f * bloom
                val scaleX = size.width / bmp.width.toFloat()
                val scaleY = size.height / bmp.height.toFloat()
                val scale = maxOf(scaleX, scaleY)
                val drawW = (bmp.width * scale).toInt()
                val drawH = (bmp.height * scale).toInt()
                val offX = ((size.width - drawW) * 0.5f).toInt()
                val offY = ((size.height - drawH) * 0.5f).toInt()
                drawImage(
                    image = bmp.asImageBitmap(),
                    dstOffset = IntOffset(offX, offY),
                    dstSize = IntSize(drawW, drawH),
                    alpha = imgAlpha,
                )
            }
            // Deep atmospheric vignette keeping foreground text crisp and legible
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.bgTop.copy(alpha = 0.88f),
                        palette.bgMid.copy(alpha = 0.62f - 0.10f * bloom),
                        palette.bgBottom.copy(alpha = 0.92f),
                    ),
                ),
            )
            drawWorldEnvironmentBackdrop(
                profile = profile,
                palette = palette,
                ambientBloom = bloom,
                worldPhase = worldPhase,
            )
        }

        // 2. Responsive layout with proper edge-to-edge system insets
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            val isWide = maxWidth >= 600.dp
            val isCompactHeight = maxHeight < 640.dp
            val letterCanvasHeight = when {
                isWide -> 184.dp
                isCompactHeight -> 116.dp
                else -> 148.dp
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // TOP: Refined Hisab — হিসাব Brand Lockup
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .alpha(brandAlpha.value)
                        .padding(top = if (isCompactHeight) 4.dp else 14.dp)
                        .testTag("cinematic_hisab_brand"),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.badgeBg,
                        border = BorderStroke(1.dp, palette.badgeBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_hisab_logo_art_1798219797280),
                                contentDescription = "Hisab",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            HisabText(
                                text = strings.welcomeHeadline,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.titleColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    HisabText(
                        text = strings.welcomeTagline.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.motifHighlight.copy(alpha = 0.85f),
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                // CENTER: Signature Per-Letter Masked Illustrated Profile Typography
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 14.dp else 20.dp),
                ) {
                    MaskedProfileWordCanvas(
                        word = word,
                        profile = profile,
                        palette = palette,
                        worldBitmap = worldBitmap,
                        displayTypeface = displayTypeface,
                        revealProgress = revealProgress.value,
                        worldPhase = worldPhase,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(letterCanvasHeight)
                            .testTag("cinematic_word_${profile.key}"),
                    )

                    HisabText(
                        text = microcopy,
                        style = if (isWide) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                        color = palette.titleColor.copy(alpha = 0.94f),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .alpha(microAlpha.value)
                            .padding(horizontal = 12.dp)
                            .testTag("cinematic_microcopy"),
                    )
                }

                // BOTTOM: Honest Progress Indicator + Localized Status + Ready Cue
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(bottom = if (isCompactHeight) 6.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HisabText(
                        text = loadingStatusText,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.titleColor,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("profile_loading_status"),
                    )

                    // Sleek progress bar driven honestly by actual progress
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.progressTrack)
                            .testTag("profile_loading_progress_bar"),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(honestProgress)
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.progressFillStart, palette.progressFillEnd),
                                    ),
                                ),
                        )
                    }

                    val stageCaption = when {
                        initState != null -> strings.loadingStageLabel(initState.stageIndex)
                        animSequenceFinished -> strings.cinematicTapToContinue
                        else -> strings.loadingStagePrefs
                    }
                    HisabText(
                        text = stageCaption,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.subtitleColor.copy(alpha = 0.84f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("profile_loading_stage_caption"),
                    )

                    if (animSequenceFinished && isInitReady && !autoAdvance) {
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.badgeBg,
                            border = BorderStroke(1.dp, palette.badgeBorder),
                        ) {
                            HisabText(
                                text = strings.cinematicTapToContinue,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.titleColor,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders [word] with genuine per-letter isolation:
 * - Stage 1 reveals clean glyph silhouettes letter-by-letter.
 * - Stage 2 opens an isolated native offscreen `saveLayer` + `PorterDuff.Mode.SRC_IN` for EACH
 *   letter individually and paints a distinct horizontal slice of the profile world illustration
 *   plus unique per-letter vector scene details strictly inside that letter's glyph boundary.
 */
private class WordGlyphLayout(
    val word: String,
    val width: Float,
    val height: Float,
    val typeface: Typeface,
    val fittedSize: Float,
    val strokeWidth: Float,
    val baseline: Float,
    val glyphTopRel: Float,
    val glyphBottomRel: Float,
    val totalWidth: Float,
    val startX: Float,
    val hasNonAscii: Boolean,
    val glyphs: Array<String>,
    val charWidths: FloatArray,
    val gap: Float,
)

@Composable
private fun MaskedProfileWordCanvas(
    word: String,
    profile: ExperienceProfile,
    palette: ProfileWorldPalette,
    worldBitmap: android.graphics.Bitmap?,
    displayTypeface: Typeface,
    revealProgress: Float,
    worldPhase: Float,
    modifier: Modifier = Modifier,
) {
    val srcInMode = remember { PorterDuffXfermode(PorterDuff.Mode.SRC_IN) }
    val letterMaskPaint = remember(displayTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = displayTypeface
            textAlign = Paint.Align.CENTER
        }
    }
    val letterStrokePaint = remember(displayTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = displayTypeface
            textAlign = Paint.Align.CENTER
            style = Paint.Style.STROKE
        }
    }
    val scenePaint = remember { Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG) }
    val letterBounds = remember { RectF() }
    val bitmapSrc = remember { Rect() }
    val bitmapDst = remember { RectF() }
    val sceneScratch = remember { SceneDrawScratch() }
    val cachedLayout = remember { arrayOfNulls<WordGlyphLayout>(1) }

    Canvas(
        modifier = modifier.semantics { contentDescription = word },
    ) {
        val w = size.width
        val h = size.height
        if (w <= 8f || h <= 8f || word.isEmpty()) return@Canvas

        val prev = cachedLayout[0]
        val layout = if (prev != null && prev.word == word && prev.width == w && prev.height == h && prev.typeface === displayTypeface) {
            prev
        } else {
            val hasNonAscii = word.any { it.code > 127 }
            val spacing = if (hasNonAscii) 0.02f else 0.07f
            letterMaskPaint.letterSpacing = spacing
            letterStrokePaint.letterSpacing = spacing

            var fittedSize = min(h * 0.72f, w * 0.23f).coerceAtLeast(24f)
            letterMaskPaint.textSize = fittedSize
            val maxWordWidth = w * 0.94f
            val initialMeasure = letterMaskPaint.measureText(word)
            if (initialMeasure > maxWordWidth && initialMeasure > 0f) {
                fittedSize *= (maxWordWidth / initialMeasure)
            }
            letterMaskPaint.textSize = fittedSize
            val strokeWidth = (fittedSize * 0.024f).coerceIn(1.4f, 3.6f)
            val fm = letterMaskPaint.fontMetrics
            val glyphTopRel = fm.ascent * 0.92f
            val glyphBottomRel = fm.descent * 0.85f
            val baseline = h * 0.5f - (fm.ascent + fm.descent) * 0.5f
            val totalWidth = letterMaskPaint.measureText(word)
            val startX = (w - totalWidth) * 0.5f
            val glyphs = if (hasNonAscii) emptyArray() else Array(word.length) { idx -> word[idx].toString() }
            val charWidths = if (hasNonAscii) FloatArray(0) else FloatArray(word.length) { idx -> letterMaskPaint.measureText(glyphs[idx]) }
            val sumWidths = charWidths.sum().coerceAtLeast(1f)
            val gap = if (hasNonAscii || word.isEmpty()) 0f else (totalWidth - sumWidths) / word.length.coerceAtLeast(1)

            WordGlyphLayout(
                word = word,
                width = w,
                height = h,
                typeface = displayTypeface,
                fittedSize = fittedSize,
                strokeWidth = strokeWidth,
                baseline = baseline,
                glyphTopRel = glyphTopRel,
                glyphBottomRel = glyphBottomRel,
                totalWidth = totalWidth,
                startX = startX,
                hasNonAscii = hasNonAscii,
                glyphs = glyphs,
                charWidths = charWidths,
                gap = gap,
            ).also { cachedLayout[0] = it }
        }

        val spacing = if (layout.hasNonAscii) 0.02f else 0.07f
        letterMaskPaint.letterSpacing = spacing
        letterStrokePaint.letterSpacing = spacing
        letterMaskPaint.textSize = layout.fittedSize
        letterStrokePaint.textSize = layout.fittedSize
        letterStrokePaint.strokeWidth = layout.strokeWidth

        drawIntoCanvas { composeCanvas ->
            val nc = composeCanvas.nativeCanvas

            if (layout.hasNonAscii) {
                letterStrokePaint.color = palette.letterStroke.copy(alpha = 0.42f).toArgb()
                nc.drawText(word, w * 0.5f, layout.baseline, letterStrokePaint)

                val layerCount = nc.saveLayer(0f, 0f, w, h, null)
                letterMaskPaint.xfermode = null
                letterMaskPaint.color = android.graphics.Color.WHITE
                nc.drawText(word, w * 0.5f, layout.baseline, letterMaskPaint)

                scenePaint.xfermode = srcInMode
                letterBounds.set(
                    layout.startX,
                    layout.baseline + layout.glyphTopRel,
                    layout.startX + layout.totalWidth,
                    layout.baseline + layout.glyphBottomRel,
                )
                drawUniqueLetterIllustrationScene(
                    canvas = nc,
                    letterBounds = letterBounds,
                    letterIndex = 0,
                    letterCount = 1,
                    profile = profile,
                    palette = palette,
                    worldBitmap = worldBitmap,
                    fillProgress = revealProgress.coerceIn(0f, 1f),
                    worldPhase = worldPhase,
                    paint = scenePaint,
                    bitmapRectDst = bitmapDst,
                    bitmapRectSrc = bitmapSrc,
                    scratch = sceneScratch,
                )
                scenePaint.xfermode = null
                nc.restoreToCount(layerCount)
                return@drawIntoCanvas
            }

            val charCount = layout.glyphs.size
            var cursorX = layout.startX
            for (i in 0 until charCount) {
                val ch = layout.glyphs[i]
                val cw = layout.charWidths[i]
                val centerX = cursorX + cw * 0.5f

                val appearStart = (i.toFloat() / charCount.toFloat()) * 0.36f
                val outlineAlphaProgress = ((revealProgress - appearStart) / 0.16f).coerceIn(0f, 1f)
                val fillStart = appearStart + 0.10f
                val letterFillProgress = ((revealProgress - fillStart) / 0.42f).coerceIn(0f, 1f)

                if (outlineAlphaProgress > 0.01f) {
                    val riseOffset = (1f - outlineAlphaProgress) * (layout.fittedSize * 0.12f)
                    val curBaseline = layout.baseline + riseOffset
                    val lTop = curBaseline + layout.glyphTopRel
                    val lBottom = curBaseline + layout.glyphBottomRel
                    val lLeft = (cursorX - cw * 0.06f).coerceAtLeast(0f)
                    val lRight = (cursorX + cw * 1.06f).coerceAtMost(w)

                    letterMaskPaint.xfermode = null
                    letterMaskPaint.color = palette.letterStroke.copy(alpha = 0.06f * outlineAlphaProgress).toArgb()
                    nc.drawText(ch, centerX, curBaseline, letterMaskPaint)

                    letterStrokePaint.color = palette.letterStroke
                        .copy(alpha = (0.34f + 0.32f * letterFillProgress) * outlineAlphaProgress)
                        .toArgb()
                    nc.drawText(ch, centerX, curBaseline, letterStrokePaint)

                    if (letterFillProgress > 0.01f) {
                        val layerPad = (layout.fittedSize * 0.14f).coerceAtLeast(8f)
                        val layerId = nc.saveLayer(
                            (lLeft - layerPad).coerceAtLeast(0f),
                            (lTop - layerPad).coerceAtLeast(0f),
                            (lRight + layerPad).coerceAtMost(w),
                            (lBottom + layerPad).coerceAtMost(h),
                            null,
                        )
                        letterMaskPaint.xfermode = null
                        letterMaskPaint.color = android.graphics.Color.WHITE
                        nc.drawText(ch, centerX, curBaseline, letterMaskPaint)

                        scenePaint.xfermode = srcInMode
                        letterBounds.set(lLeft, lTop, lRight, lBottom)
                        drawUniqueLetterIllustrationScene(
                            canvas = nc,
                            letterBounds = letterBounds,
                            letterIndex = i,
                            letterCount = charCount,
                            profile = profile,
                            palette = palette,
                            worldBitmap = worldBitmap,
                            fillProgress = letterFillProgress,
                            worldPhase = worldPhase,
                            paint = scenePaint,
                            bitmapRectDst = bitmapDst,
                            bitmapRectSrc = bitmapSrc,
                            scratch = sceneScratch,
                        )
                        scenePaint.xfermode = null
                        nc.restoreToCount(layerId)

                        letterStrokePaint.color = palette.letterStroke
                            .copy(alpha = 0.48f * letterFillProgress)
                            .toArgb()
                        nc.drawText(ch, centerX, curBaseline, letterStrokePaint)
                    }
                }
                cursorX += cw + layout.gap
            }
        }
    }
}
