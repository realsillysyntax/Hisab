package com.zakiahasan.hisab.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.ExperienceProfileCatalog
import com.zakiahasan.hisab.core.ProfileRecommendation
import com.zakiahasan.hisab.core.SupportedCurrency
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.i18n.OnboardingStrings
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.ProfileSelectionCard
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import kotlin.math.PI
import kotlin.math.sin

/** Screen 1: Branded Welcome / Intro */
@Composable
fun WelcomeIntroStep(
    onboardingStrings: OnboardingStrings,
    strings: HisabStrings,
    onStart: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val logoScale = remember { Animatable(if (reduced) 1f else 0.82f) }
    val contentAlpha = remember { Animatable(if (reduced) 1f else 0f) }

    LaunchedEffect(reduced) {
        if (reduced) {
            logoScale.snapTo(1f)
            contentAlpha.snapTo(1f)
        } else {
            logoScale.animateTo(1f, animationSpec = tween(560, easing = FastOutSlowInEasing))
            contentAlpha.animateTo(1f, animationSpec = tween(480, easing = FastOutSlowInEasing))
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "welcome_pulse")
    val pulse by if (reduced) {
        remember { mutableStateOf(0.4f) }
    } else {
        pulseTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "welcome_ambient",
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Branded hero visual with subtle animated financial wave & orbit rings
        val heroBgColors = if (extra.isDark) {
            listOf(extra.heroStart, extra.heroMid, extra.heroEnd)
        } else {
            listOf(extra.primarySoft, extra.subtleSurface, extra.surface)
        }
        val heroBorderColor = if (extra.isDark) extra.glassBorder else extra.border
        val ringColor = if (extra.isDark) Color.White.copy(alpha = 0.14f) else extra.primary.copy(alpha = 0.16f)
        val waveColor = if (extra.isDark) extra.income.copy(alpha = 0.55f) else extra.income.copy(alpha = 0.45f)
        val logoFrameBg = if (extra.isDark) Color.White.copy(alpha = 0.14f) else extra.surface
        val logoFrameBorder = if (extra.isDark) Color.White.copy(alpha = 0.28f) else extra.border
        val pillBg = if (extra.isDark) Color.White.copy(alpha = 0.16f) else extra.surface
        val pillInk = if (extra.isDark) Color.White else extra.primary

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(heroBgColors))
                .border(1.dp, heroBorderColor, RoundedCornerShape(28.dp))
                .testTag("onboarding_hero_banner"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.48f)
                // Soft concentric financial pulse rings
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            extra.primary.copy(alpha = if (extra.isDark) 0.26f else 0.14f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = size.minDimension * (0.48f + 0.08f * sin(pulse * 2f * PI).toFloat()),
                    ),
                    radius = size.minDimension * 0.56f,
                    center = center,
                )
                drawCircle(
                    color = ringColor,
                    radius = size.minDimension * 0.34f,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                // Subtle rising financial trendline wave along bottom of hero
                val trendPath = Path().apply {
                    val steps = 8
                    for (i in 0..steps) {
                        val fx = i.toFloat() / steps
                        val px = size.width * fx
                        val wave = sin(pulse * 2f * PI + fx * 3.8).toFloat() * 10.dp.toPx()
                        val py = size.height * (0.86f - fx * 0.22f) + wave
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                }
                drawPath(
                    path = trendPath,
                    color = waveColor,
                    style = Stroke(width = 2.5.dp.toPx()),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.scale(logoScale.value),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = logoFrameBg,
                    shadowElevation = if (extra.isDark) 0.dp else 4.dp,
                    border = BorderStroke(1.dp, logoFrameBorder),
                    modifier = Modifier.size(76.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(R.drawable.ic_hisab_logo_art_1798219797280),
                            contentDescription = strings.appTitle,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = pillBg,
                    border = BorderStroke(1.dp, heroBorderColor),
                ) {
                    HisabText(
                        text = onboardingStrings.welcomeTagline,
                        style = MaterialTheme.typography.labelMedium,
                        color = pillInk,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(contentAlpha.value)
                .padding(horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HisabText(
                text = onboardingStrings.welcomeHeadline,
                style = MaterialTheme.typography.headlineLarge,
                color = extra.textPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            HisabText(
                text = onboardingStrings.welcomeSubline,
                style = MaterialTheme.typography.bodyLarge,
                color = extra.textSecondary,
                textAlign = TextAlign.Center,
            )
            val aiS = remember(strings.appTitle, onboardingStrings.welcomeTagline) {
                com.zakiahasan.hisab.i18n.aiAgentStringsFor(
                    if (onboardingStrings.welcomeTagline.any { it in '\u0980'..'\u09FF' }) {
                        com.zakiahasan.hisab.i18n.AppLanguage.BN
                    } else {
                        com.zakiahasan.hisab.i18n.AppLanguage.EN
                    }
                )
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extra.primarySoft,
                border = BorderStroke(1.dp, extra.primary.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .testTag("onboarding_ai_tip_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = aiS.onboardingTipTitle,
                        tint = extra.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    HisabText(
                        text = aiS.onboardingTipBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            HisabText(
                text = "${strings.studioName} · ${strings.creatorBy}",
                style = MaterialTheme.typography.labelSmall,
                color = extra.textSecondary.copy(alpha = 0.72f),
            )
        }

        Spacer(Modifier.height(6.dp))

        HisabPrimaryButton(
            text = onboardingStrings.startExperienceCta,
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_next_button"),
        )
    }
}

/** Screen 2: Friendly introduction before personalization */
@Composable
fun SetupIntroStep(
    onboardingStrings: OnboardingStrings,
    onLetsStart: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val phaseAnim = rememberInfiniteTransition(label = "setup_intro_orbit")
    val phase by if (reduced) {
        remember { mutableStateOf(0.2f) }
    } else {
        phaseAnim.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
            label = "orbit_phase",
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Box(
            modifier = Modifier
                .size(164.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(extra.primary.copy(alpha = 0.28f), extra.primarySoft.copy(alpha = 0.08f)),
                    ),
                )
                .border(1.dp, extra.primary.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val r = size.minDimension * 0.42f
                val angle = phase * 2f * PI
                val dotCenter = Offset(
                    x = size.width * 0.5f + kotlin.math.cos(angle).toFloat() * r,
                    y = size.height * 0.5f + sin(angle).toFloat() * r,
                )
                drawCircle(
                    color = extra.primary.copy(alpha = 0.85f),
                    radius = 5.dp.toPx(),
                    center = dotCenter,
                )
            }
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = onboardingStrings.setupIntroHeadline,
                tint = extra.primary,
                modifier = Modifier.size(62.dp),
            )
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = extra.primarySoft,
        ) {
            HisabText(
                text = onboardingStrings.setupIntroBadge,
                style = MaterialTheme.typography.labelMedium,
                color = extra.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }

        HisabText(
            text = onboardingStrings.setupIntroHeadline,
            style = MaterialTheme.typography.headlineMedium,
            color = extra.textPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        HisabText(
            text = onboardingStrings.setupIntroBody,
            style = MaterialTheme.typography.bodyLarge,
            color = extra.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        Spacer(Modifier.height(6.dp))

        HisabPrimaryButton(
            text = onboardingStrings.letsStartCta,
            onClick = onLetsStart,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_lets_start_button"),
        )
    }
}

/** Language Selection Step (বাংলা / English) with instant live save */
@Composable
fun LanguageSelectionStep(
    selectedLanguage: AppLanguage,
    onboardingStrings: OnboardingStrings,
    strings: HisabStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HisabText(
                text = onboardingStrings.languageStepTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = extra.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            HisabText(
                text = onboardingStrings.languageStepSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textSecondary,
            )
        }

        LanguageChoiceCard(
            badgeText = "বাং",
            title = "বাংলা (বাংলাদেশ)",
            subtitle = onboardingStrings.languageBnSubtitle,
            selected = selectedLanguage == AppLanguage.BN,
            savedHint = onboardingStrings.languageSavedHint,
            testTag = "onboarding_lang_bn",
            onClick = { onSelectLanguage(AppLanguage.BN) },
        )

        LanguageChoiceCard(
            badgeText = "EN",
            title = "English (US)",
            subtitle = onboardingStrings.languageEnSubtitle,
            selected = selectedLanguage == AppLanguage.EN,
            savedHint = onboardingStrings.languageSavedHint,
            testTag = "onboarding_lang_en",
            onClick = { onSelectLanguage(AppLanguage.EN) },
        )

        Spacer(Modifier.height(8.dp))

        HisabPrimaryButton(
            text = strings.next,
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_lang_continue_button"),
        )
    }
}

@Composable
private fun LanguageChoiceCard(
    badgeText: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    savedHint: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) extra.primary else extra.border,
        animationSpec = tween(if (reduced) 0 else HisabMotion.FAST_MS),
        label = "lang_border",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) extra.primarySoft.copy(alpha = 0.65f) else extra.surface,
        animationSpec = tween(if (reduced) 0 else HisabMotion.FAST_MS),
        label = "lang_bg",
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 76.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) extra.primary else extra.subtleSurface),
                contentAlignment = Alignment.Center,
            ) {
                HisabText(
                    text = badgeText,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) Color.White else extra.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                HisabText(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
                HisabText(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
            if (selected) {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = savedHint,
                        tint = extra.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

/** Searchable Currency Selection Step (BDT default, creates ZERO accounts) */
@Composable
fun CurrencySelectionStep(
    selectedCurrencyCode: String,
    language: AppLanguage,
    onboardingStrings: OnboardingStrings,
    strings: HisabStrings,
    onSelectCurrency: (String) -> Unit,
    onContinue: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(query, language) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            SupportedCurrency.entries
        } else {
            SupportedCurrency.entries.filter { cur ->
                cur.code.lowercase().contains(q) ||
                    cur.symbol.lowercase().contains(q) ||
                    cur.labelEn.lowercase().contains(q) ||
                    cur.labelBn.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HisabText(
                text = onboardingStrings.currencyStepTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = extra.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            HisabText(
                text = onboardingStrings.currencyStepSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textSecondary,
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                HisabText(
                    onboardingStrings.currencySearchPlaceholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textSecondary,
                )
            },
            leadingIcon = {
                Icon(Icons.Outlined.Search, contentDescription = strings.search, tint = extra.textSecondary)
            },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Outlined.Clear, contentDescription = strings.clearField, tint = extra.textSecondary)
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_currency_search"),
        )

        if (filtered.isEmpty()) {
            PremiumCard(subtle = true, contentPadding = 16.dp) {
                HisabText(
                    text = onboardingStrings.currencyNoResults,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filtered.forEach { currency ->
                    val isSelected = currency.code.equals(selectedCurrencyCode, ignoreCase = true)
                    val name = if (language == AppLanguage.BN) currency.labelBn else currency.labelEn
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) extra.primarySoft.copy(alpha = 0.6f) else extra.surface,
                        border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, if (isSelected) extra.primary else extra.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectCurrency(currency.code) }
                            .testTag("onboarding_currency_${currency.code}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) extra.primary else extra.subtleSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                HisabText(
                                    text = currency.symbol,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) Color.White else extra.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    HisabText(
                                        text = currency.code,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = extra.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (currency == SupportedCurrency.BDT) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = extra.income.copy(alpha = 0.16f),
                                        ) {
                                            HisabText(
                                                text = onboardingStrings.currencyDefaultBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.income,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                HisabText(
                                    text = name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = currency.code,
                                    tint = extra.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        HisabPrimaryButton(
            text = strings.next,
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_currency_continue_button"),
        )
    }
}

/** Notification Pre-Permission Benefits Step (real OS permission flow) */
@Composable
fun NotificationPrePermissionStep(
    onboardingStrings: OnboardingStrings,
    osPermissionGranted: Boolean,
    permissionAttemptedAndDenied: Boolean,
    onRequestOsPermission: () -> Unit,
    onContinue: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(if (osPermissionGranted) extra.income.copy(alpha = 0.18f) else extra.primarySoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (permissionAttemptedAndDenied && !osPermissionGranted) {
                    Icons.Outlined.NotificationsOff
                } else {
                    Icons.Outlined.NotificationsActive
                },
                contentDescription = onboardingStrings.notifStepTitle,
                tint = if (osPermissionGranted) extra.income else extra.primary,
                modifier = Modifier.size(40.dp),
            )
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = extra.primarySoft,
        ) {
            HisabText(
                text = onboardingStrings.notifStepBadge,
                style = MaterialTheme.typography.labelMedium,
                color = extra.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }

        HisabText(
            text = onboardingStrings.notifStepTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = extra.textPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        HisabText(
            text = onboardingStrings.notifStepBody,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.textSecondary,
            textAlign = TextAlign.Center,
        )

        PremiumCard(contentPadding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    onboardingStrings.notifBenefitBills,
                    onboardingStrings.notifBenefitBudget,
                    onboardingStrings.notifBenefitGoals,
                    onboardingStrings.notifBenefitQuiet,
                ).forEach { benefit ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = extra.income,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp),
                        )
                        HisabText(
                            text = benefit,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (osPermissionGranted) {
            HisabText(
                text = onboardingStrings.notifGrantedHint,
                style = MaterialTheme.typography.bodySmall,
                color = extra.income,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("onboarding_notif_granted_hint"),
            )
            HisabPrimaryButton(
                text = onboardingStrings.letsStartCta,
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_notif_continue_button"),
            )
        } else if (permissionAttemptedAndDenied) {
            HisabText(
                text = onboardingStrings.notifDeniedHint,
                style = MaterialTheme.typography.bodySmall,
                color = extra.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("onboarding_notif_denied_hint"),
            )
            HisabPrimaryButton(
                text = onboardingStrings.notifContinueWithoutCta,
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_notif_skip_button"),
            )
        } else {
            HisabPrimaryButton(
                text = onboardingStrings.notifEnableCta,
                onClick = onRequestOsPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_notif_enable_button"),
            )
            HisabSecondaryButton(
                text = onboardingStrings.notifContinueWithoutCta,
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_notif_skip_button"),
            )
        }
    }
}

/** Recommendation Step showing matched profile, reasons, and 3 distinct selectable cards */
@Composable
fun ProfileRecommendationStep(
    recommendation: ProfileRecommendation,
    selectedProfile: ExperienceProfile,
    onboardingStrings: OnboardingStrings,
    strings: HisabStrings,
    onSelectProfile: (ExperienceProfile) -> Unit,
    onContinue: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val recConfig = ExperienceProfileCatalog.configFor(recommendation.profile)
    val recAccent = Color(recConfig.accentHex)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Highlighted match banner
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = recAccent.copy(alpha = 0.12f),
            border = BorderStroke(1.2.dp, recAccent.copy(alpha = 0.42f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_recommendation_banner"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = onboardingStrings.recommendationBadge,
                        tint = recAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    HisabText(
                        text = onboardingStrings.recommendationBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = recAccent,
                        fontWeight = FontWeight.Bold,
                    )
                }
                HisabText(
                    text = onboardingStrings.recommendationHeadline(recommendation.profile),
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
                HisabText(
                    text = strings.profileOnboardingTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textSecondary,
                )
                if (recommendation.reasons.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        HisabText(
                            text = onboardingStrings.recommendationReasonHeader,
                            style = MaterialTheme.typography.labelSmall,
                            color = recAccent,
                            fontWeight = FontWeight.SemiBold,
                        )
                        recommendation.reasons.forEach { reason ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = recAccent,
                                    modifier = Modifier.size(15.dp).padding(top = 2.dp),
                                )
                                HisabText(
                                    text = onboardingStrings.reasonText(reason),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }

        HisabText(
            text = onboardingStrings.recommendationSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = extra.textSecondary,
        )

        // All 3 visually distinct profile cards (user free to choose any)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExperienceProfileCatalog.all.forEach { cfg ->
                val isRecommended = cfg.profile == recommendation.profile
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isRecommended) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(start = 6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = recAccent,
                            ) {
                                HisabText(
                                    text = onboardingStrings.recommendedChip,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    ProfileSelectionCard(
                        config = cfg,
                        strings = strings,
                        selected = selectedProfile == cfg.profile,
                        onSelect = { onSelectProfile(cfg.profile) },
                        testTag = "onboarding_profile_card_${cfg.profile.key}",
                    )
                }
            }
        }

        HisabPrimaryButton(
            text = onboardingStrings.recommendationContinueCta,
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_profile_continue_button"),
        )
    }
}
