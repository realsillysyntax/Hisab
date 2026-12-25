package com.example.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import kotlinx.coroutines.delay

@Composable
fun BrandedSplashScreen(
    onFinished: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reducedMotion = LocalReducedMotion.current
    val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.88f) }
    val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val titleAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val titleOffset = remember { Animatable(if (reducedMotion) 0f else 10f) }
    val creditAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            logoAlpha.animateTo(1f, tween(200, easing = HisabMotion.StandardEasing))
            logoScale.animateTo(1f, tween(240, easing = HisabMotion.StandardEasing))
            titleAlpha.animateTo(1f, tween(180, easing = HisabMotion.StandardEasing))
            titleOffset.animateTo(0f, tween(180, easing = HisabMotion.StandardEasing))
            creditAlpha.animateTo(1f, tween(160, easing = HisabMotion.StandardEasing))
            delay(220)
        } else {
            delay(100)
        }
        onFinished()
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
                        extra.primary.copy(alpha = if (extra.isDark) 0.16f else 0.08f),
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
                modifier = Modifier.alpha(titleAlpha.value),
            )

            Spacer(Modifier.height(28.dp))

            HisabText(
                text = "Edgar · EDGARWORKS",
                color = extra.textSecondary,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                modifier = Modifier.alpha(creditAlpha.value),
            )
        }
    }
}
