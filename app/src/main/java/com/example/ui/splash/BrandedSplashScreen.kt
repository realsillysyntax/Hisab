package com.example.ui.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.HisabText
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BrandedSplashScreen(
    appReady: Boolean = true,
    onFinished: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reducedMotion = LocalReducedMotion.current
    val currentAppReady by rememberUpdatedState(appReady)
    var revealDone by remember { mutableStateOf(false) }

    val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.90f) }
    val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val titleAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val titleOffset = remember { Animatable(if (reducedMotion) 0f else 10f) }
    val creditAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            coroutineScope {
                launch {
                    logoAlpha.animateTo(1f, tween(HisabMotion.NAV_MS, easing = HisabMotion.EnterEasing))
                }
                launch {
                    logoScale.animateTo(1f, tween(HisabMotion.ENTRANCE_MS, easing = HisabMotion.EnterEasing))
                }
                launch {
                    delay(70)
                    titleAlpha.animateTo(1f, tween(HisabMotion.NAV_MS, easing = HisabMotion.EnterEasing))
                }
                launch {
                    delay(70)
                    titleOffset.animateTo(0f, tween(HisabMotion.NAV_MS, easing = HisabMotion.EnterEasing))
                }
                launch {
                    delay(120)
                    creditAlpha.animateTo(1f, tween(HisabMotion.SMALL_STATE_MS, easing = HisabMotion.EnterEasing))
                }
            }
        }
        revealDone = true
    }

    // Complete immediately once reveal finishes AND initialization is ready (never wait artificially)
    LaunchedEffect(revealDone, currentAppReady) {
        if (revealDone && currentAppReady) {
            onFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        extra.primary.copy(alpha = (if (extra.isDark) 0.16f else 0.08f) * logoAlpha.value),
                        Color.Transparent,
                    ),
                    center = Offset(size.width / 2f, size.height * 0.44f),
                    radius = size.minDimension * 0.52f,
                ),
                center = Offset(size.width / 2f, size.height * 0.44f),
                radius = size.minDimension * 0.52f,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.ic_hisab_logo_art_1798219797280)
            } else null

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .clip(RoundedCornerShape(22.dp))
                    .background(extra.surface)
                    .border(1.dp, extra.border, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.ic_hisab_logo_art_1798219797280,
                    contentDescription = "Hisab-হিসাব",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(22.dp))

            HisabText(
                text = "Hisab-হিসাব",
                color = extra.textPrimary,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .alpha(titleAlpha.value)
                    .offset(y = titleOffset.value.dp),
            )

            Spacer(Modifier.height(6.dp))

            HisabText(
                text = "Track Every Taka.",
                color = extra.primary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .alpha(titleAlpha.value)
                    .offset(y = (titleOffset.value * 0.6f).dp),
            )

            Spacer(Modifier.height(28.dp))

            HisabText(
                text = "Edgar · EDGARWORKS",
                color = extra.textSecondary,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                modifier = Modifier.alpha(creditAlpha.value),
            )

            // Only displayed if database/preferences are still initializing after reveal completes
            AnimatedVisibility(
                visible = revealDone && !appReady,
                enter = fadeIn(HisabMotion.smallStateTween(reducedMotion)),
                exit = fadeOut(HisabMotion.fastTween(reducedMotion)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(20.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .width(104.dp)
                            .height(3.dp)
                            .clip(CircleShape),
                        color = extra.primary,
                        trackColor = extra.subtleSurface,
                    )
                }
            }
        }
    }
}
