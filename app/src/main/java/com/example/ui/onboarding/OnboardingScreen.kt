package com.example.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.core.SupportedCurrency
import com.example.data.local.UserPreferences
import com.example.data.remote.HisabAuthManager
import com.example.i18n.AppLanguage
import com.example.i18n.HisabStrings
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabPrimaryButton
import com.example.ui.components.HisabSecondaryButton
import com.example.ui.components.HisabText
import com.example.ui.components.rememberPressScale
import com.example.ui.theme.HisabMotion
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.ThemeMode
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    prefs: UserPreferences,
    strings: HisabStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onGoogleSignedIn: (FirebaseUser) -> Unit,
    onFinish: (guestMode: Boolean, startingAccountType: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current

    var step by remember { mutableIntStateOf(0) }
    var startingAccount by remember { mutableStateOf("CASH") }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val logoAlpha = remember { Animatable(if (reduced) 1f else 0f) }
    val logoScale = remember { Animatable(if (reduced) 1f else 0.92f) }
    LaunchedEffect(reduced) {
        if (!reduced) {
            launch { logoAlpha.animateTo(1f, HisabMotion.enterTween(HisabMotion.ENTRANCE_MS, reduced = false)) }
            launch { logoScale.animateTo(1f, HisabMotion.enterTween(HisabMotion.ENTRANCE_MS, reduced = false)) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = HisabSpacing.screenHorizontal, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val isSel = prefs.language == lang
                        val chipScale by animateFloatAsState(
                            targetValue = if (isSel && !reduced) 1.03f else 1f,
                            animationSpec = HisabMotion.fastTween(reduced),
                            label = "lang_chip_scale",
                        )
                        FilterChip(
                            selected = isSel,
                            onClick = { onLanguageChange(lang) },
                            label = { HisabText(lang.label, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier
                                .scale(chipScale)
                                .testTag("lang_chip_${lang.code}"),
                        )
                    }
                }
                val (skipInteraction, skipScale) = rememberPressScale()
                TextButton(
                    onClick = { onFinish(true, startingAccount) },
                    interactionSource = skipInteraction,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .scale(skipScale)
                        .testTag("onboarding_skip_button"),
                ) {
                    HisabText(strings.skip, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                }
            }

            Spacer(Modifier.height(14.dp))

            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.ic_hisab_logo_art_1798219797280)
            } else null

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .clip(RoundedCornerShape(18.dp))
                    .background(extra.surface),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.ic_hisab_logo_art_1798219797280,
                    contentDescription = strings.appTitle,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(14.dp))

            HisabText(
                text = strings.appTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = extra.textPrimary,
            )
            Spacer(Modifier.height(4.dp))
            HisabText(
                text = strings.tagline,
                style = MaterialTheme.typography.titleMedium,
                color = extra.primary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(2) { idx ->
                    val isActive = step == idx
                    val pillWidth by animateDpAsState(
                        targetValue = if (isActive) 28.dp else 8.dp,
                        animationSpec = HisabMotion.smallStateTween(reduced),
                        label = "step_dot_w",
                    )
                    val pillColor by animateColorAsState(
                        targetValue = if (isActive) extra.primary else extra.border,
                        animationSpec = HisabMotion.smallStateTween(reduced),
                        label = "step_dot_c",
                    )
                    Box(
                        modifier = Modifier
                            .size(width = pillWidth, height = 8.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable { step = idx },
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (reduced) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        val forward = targetState > initialState
                        val slideIn = slideInHorizontally(
                            animationSpec = tween(HisabMotion.NAV_MS, easing = HisabMotion.EnterEasing),
                        ) { fullWidth -> if (forward) fullWidth / 5 else -fullWidth / 5 }
                        val slideOut = slideOutHorizontally(
                            animationSpec = tween(HisabMotion.FAST_MS, easing = HisabMotion.ExitEasing),
                        ) { fullWidth -> if (forward) -fullWidth / 7 else fullWidth / 7 }
                        (slideIn + fadeIn(HisabMotion.enterTween(HisabMotion.NAV_MS, reduced = false))) togetherWith
                            (slideOut + fadeOut(HisabMotion.exitTween(HisabMotion.FAST_MS, reduced = false)))
                    }
                },
                label = "onboarding_step",
            ) { currentStep ->
                if (currentStep == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FeatureRow(Icons.Outlined.AccountBalanceWallet, strings.onboardingTitle1, strings.onboardingBody1, delayMs = 0)
                        FeatureRow(Icons.Outlined.CloudDone, strings.onboardingTitle2, strings.onboardingBody2, delayMs = 45)
                        FeatureRow(Icons.Outlined.Security, strings.onboardingTitle3, strings.onboardingBody3, delayMs = 90)
                        Spacer(Modifier.height(8.dp))
                        HisabPrimaryButton(
                            text = strings.next,
                            onClick = { step = 1 },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_next_button"),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        HisabCard(contentPadding = 16.dp) {
                            HisabText(strings.chooseCurrency, style = MaterialTheme.typography.titleSmall, color = extra.textSecondary)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SupportedCurrency.entries.forEach { cur ->
                                    FilterChip(
                                        selected = prefs.defaultCurrency == cur.code,
                                        onClick = { onCurrencyChange(cur.code) },
                                        label = { HisabText("${cur.symbol} ${cur.code}", style = MaterialTheme.typography.labelMedium) },
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            HisabText(strings.chooseTheme, style = MaterialTheme.typography.titleSmall, color = extra.textSecondary)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    ThemeMode.DARK to strings.themeDark,
                                    ThemeMode.LIGHT to strings.themeLight,
                                    ThemeMode.SYSTEM to strings.themeSystem,
                                ).forEach { (mode, label) ->
                                    FilterChip(
                                        selected = prefs.themeMode == mode,
                                        onClick = { onThemeChange(mode) },
                                        label = { HisabText(label, style = MaterialTheme.typography.labelMedium) },
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            HisabText(strings.chooseStartingAccount, style = MaterialTheme.typography.titleSmall, color = extra.textSecondary)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("CASH" to "Cash", "BKASH" to "bKash", "NAGAD" to "Nagad", "BANK" to "Bank", "ROCKET" to "Rocket")
                                    .forEach { (key, label) ->
                                        FilterChip(
                                            selected = startingAccount == key,
                                            onClick = { startingAccount = key },
                                            leadingIcon = if (startingAccount == key) {
                                                { Icon(Icons.Outlined.Check, null, Modifier.size(16.dp)) }
                                            } else null,
                                            label = { HisabText(label, style = MaterialTheme.typography.labelMedium) },
                                        )
                                    }
                            }
                        }

                        authError?.let { msg ->
                            HisabText(
                                text = msg,
                                color = extra.expense,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        HisabPrimaryButton(
                            text = strings.continueWithGoogle,
                            loading = isSigningIn,
                            onClick = {
                                isSigningIn = true
                                authError = null
                                HisabAuthManager.launchGoogleSignIn(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = { user ->
                                        isSigningIn = false
                                        onGoogleSignedIn(user)
                                        onFinish(false, startingAccount)
                                    },
                                    onAuthError = { err ->
                                        isSigningIn = false
                                        authError = err
                                    },
                                    onAuthCancelled = {
                                        isSigningIn = false
                                    },
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("google_sign_in_button"),
                        )

                        HisabSecondaryButton(
                            text = strings.continueAsGuest,
                            onClick = { onFinish(true, startingAccount) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("continue_guest_button"),
                        )

                        HisabText(
                            text = strings.guestModeNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FeatureRow(
    icon: ImageVector,
    title: String,
    body: String,
    delayMs: Long = 0L,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val alpha = remember { Animatable(if (reduced) 1f else 0f) }
    val offsetY = remember { Animatable(if (reduced) 0f else 8f) }

    LaunchedEffect(reduced) {
        if (!reduced) {
            if (delayMs > 0) delay(delayMs)
            launch { alpha.animateTo(1f, HisabMotion.enterTween(HisabMotion.ENTRANCE_MS, reduced = false)) }
            launch { offsetY.animateTo(0f, HisabMotion.enterTween(HisabMotion.ENTRANCE_MS, reduced = false)) }
        }
    }

    HisabCard(
        contentPadding = 16.dp,
        modifier = Modifier
            .alpha(alpha.value)
            .offset(y = offsetY.value.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extra.primarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = extra.primary)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                HisabText(title, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                Spacer(Modifier.height(3.dp))
                HisabText(body, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
            }
        }
    }
}
