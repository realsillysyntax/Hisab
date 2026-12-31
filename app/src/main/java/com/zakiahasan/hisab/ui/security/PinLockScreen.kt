package com.zakiahasan.hisab.ui.security

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.rememberPressScale
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import kotlin.math.roundToInt

@Composable
fun PinLockScreen(
    strings: HisabStrings,
    hasPinLock: Boolean = true,
    biometricEnabled: Boolean = false,
    onUnlockAttempt: (String) -> Boolean,
    onBiometricSuccess: () -> Unit = {},
) {
    val extra = LocalHisabExtraColors.current
    val context = LocalContext.current
    val reduced = LocalReducedMotion.current
    val availability = remember(context) { BiometricLockHelper.checkAvailability(context) }

    var entered by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorPulse by remember { mutableIntStateOf(0) }
    var bioStatusMsg by remember { mutableStateOf<String?>(null) }

    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(errorPulse) {
        if (errorPulse > 0 && !reduced) {
            listOf(-14f, 14f, -10f, 10f, -5f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    val triggerBiometric: () -> Unit = {
        bioStatusMsg = null
        when (availability) {
            BiometricAvailability.AVAILABLE -> {
                BiometricLockHelper.authenticate(
                    context = context,
                    title = strings.biometricPromptTitle,
                    subtitle = strings.biometricPromptSubtitle,
                    negativeButtonText = if (hasPinLock) strings.usePinFallback else strings.cancel,
                    allowDeviceCredentialFallback = !hasPinLock,
                    onSuccess = onBiometricSuccess,
                    onError = { msg -> bioStatusMsg = msg.ifBlank { strings.biometricFailedTryAgain } },
                    onCancelled = {
                        if (!hasPinLock) bioStatusMsg = strings.biometricFailedTryAgain
                    },
                )
            }
            BiometricAvailability.NONE_ENROLLED -> {
                bioStatusMsg = strings.biometricNotEnrolled
                BiometricLockHelper.launchEnrollmentSettings(context)
            }
            BiometricAvailability.UNAVAILABLE -> {
                bioStatusMsg = strings.biometricUnavailable
            }
        }
    }

    // Automatically launch biometric prompt when enabled and hardware is ready
    LaunchedEffect(biometricEnabled, availability) {
        if (biometricEnabled && availability == BiometricAvailability.AVAILABLE) {
            triggerBiometric()
        }
    }

    fun handleDigit(digit: String) {
        if (entered.length < 4) {
            showError = false
            bioStatusMsg = null
            entered += digit
            if (entered.length == 4) {
                if (!onUnlockAttempt(entered)) {
                    showError = true
                    errorPulse++
                    entered = ""
                }
            }
        }
    }

    val badgePulseState = if (reduced || !biometricEnabled) {
        null
    } else {
        val inf = rememberInfiniteTransition(label = "lock_badge_pulse")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "lock_badge_scale",
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        HisabStaggeredReveal(index = 0) {
            Box(contentAlignment = Alignment.Center) {
                if (biometricEnabled && !reduced) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .graphicsLayer {
                                val s = badgePulseState?.value ?: 1f
                                scaleX = s
                                scaleY = s
                            }
                            .clip(CircleShape)
                            .border(1.5.dp, extra.primary.copy(alpha = 0.22f), CircleShape),
                    )
                }
                Surface(
                    modifier = Modifier.size(68.dp),
                    shape = CircleShape,
                    color = extra.primarySoft,
                    border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.35f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (biometricEnabled && !hasPinLock) Icons.Outlined.Fingerprint else Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = extra.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        HisabText(
            text = strings.appTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = extra.textPrimary,
        )
        Spacer(Modifier.height(6.dp))
        HisabText(
            text = if (hasPinLock) strings.enterPin else strings.biometricPromptSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.textSecondary,
            textAlign = TextAlign.Center,
        )

        if (!hasPinLock && biometricEnabled) {
            Spacer(Modifier.height(28.dp))
            Column(
                modifier = Modifier.widthIn(max = 320.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                HisabPrimaryButton(
                    text = strings.unlockWithFingerprint,
                    icon = Icons.Outlined.Fingerprint,
                    onClick = triggerBiometric,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("biometric_unlock_button"),
                )
                AnimatedVisibility(visible = bioStatusMsg != null) {
                    HisabText(
                        text = bioStatusMsg.orEmpty(),
                        color = extra.expense,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                repeat(4) { i ->
                    val filled = i < entered.length
                    val dotScale by animateFloatAsState(
                        targetValue = if (filled && !reduced) 1.24f else 1f,
                        animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
                        label = "pin_dot_scale",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            showError -> extra.expense
                            filled -> extra.primary
                            else -> extra.border
                        },
                        animationSpec = HisabMotion.fastTween(reduced),
                        label = "pin_dot_color",
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .scale(dotScale)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                }
            }

            AnimatedVisibility(
                visible = showError || bioStatusMsg != null,
                enter = HisabMotion.expandableEnter(reduced),
                exit = HisabMotion.expandableExit(reduced),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(12.dp))
                    HisabText(
                        text = if (showError) strings.wrongPin else bioStatusMsg.orEmpty(),
                        color = extra.expense,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
            )
            rows.forEachIndexed { rowIdx, row ->
                HisabStaggeredReveal(index = rowIdx + 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        row.forEach { digit ->
                            PinKey(label = digit) { handleDigit(digit) }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                if (biometricEnabled) {
                    val (bioInteraction, bioScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_FAB)
                    Surface(
                        onClick = triggerBiometric,
                        interactionSource = bioInteraction,
                        shape = CircleShape,
                        color = extra.primarySoft,
                        border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .size(68.dp)
                            .scale(bioScale)
                            .testTag("biometric_unlock_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Fingerprint,
                                contentDescription = strings.unlockWithFingerprint,
                                tint = extra.primary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.size(68.dp))
                }

                PinKey(label = "0") { handleDigit("0") }

                val (backInteraction, backScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_FAB)
                IconButton(
                    onClick = { if (entered.isNotEmpty()) entered = entered.dropLast(1) },
                    interactionSource = backInteraction,
                    modifier = Modifier
                        .size(68.dp)
                        .scale(backScale),
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Backspace,
                        contentDescription = strings.delete,
                        tint = extra.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PinKey(label: String, onClick: () -> Unit) {
    val extra = LocalHisabExtraColors.current
    val (interaction, scale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_FAB)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = CircleShape,
        color = if (extra.isDark) extra.elevated else extra.surface,
        border = BorderStroke(1.dp, extra.border),
        modifier = Modifier
            .size(68.dp)
            .scale(scale)
            .testTag("pin_key_$label"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            HisabText(
                text = label,
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                color = extra.textPrimary,
            )
        }
    }
}
