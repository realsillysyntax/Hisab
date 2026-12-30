package com.zakiahasan.hisab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.monetization.AdAvailabilityStatus
import com.zakiahasan.hisab.monetization.RewardHistoryEntry
import com.zakiahasan.hisab.monetization.RewardItemType
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabHeroGlassCard
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.velocityTilt
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.HisabToolBadge
import com.zakiahasan.hisab.ui.theme.HisabFontCollectionSpec
import com.zakiahasan.hisab.ui.theme.HisabFontId
import com.zakiahasan.hisab.ui.theme.HisabFontLibrary
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.HisabThemeCatalog
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.HisabThemeSpec
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.zakiahasan.hisab.ui.theme.hisabMixedScriptString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class RewardsFilter { ALL, THEMES, FONTS }

@Composable
fun RewardsCenterScreen(
    state: HisabUiState,
    onBack: () -> Unit,
    onRefreshAd: () -> Unit,
    onUnlockTheme: (HisabThemeId, String) -> Unit,
    onApplyTheme: (HisabThemeId) -> Unit,
    onUnlockFont: (HisabFontId, String) -> Unit,
    onApplyFont: (HisabFontId) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val s = state.strings
    val isBn = state.prefs.language == AppLanguage.BN
    var previewThemeId by remember { mutableStateOf<HisabThemeId?>(null) }
    var previewFontId by remember { mutableStateOf<HisabFontId?>(null) }

    LaunchedEffect(Unit) { onRefreshAd() }

    // Full isolated Theme Live Preview when Eye button is tapped on any theme
    previewThemeId?.let { targetId ->
        val spec = HisabThemeCatalog.specFor(targetId)
        ThemePreviewScreen(
            previewThemeId = targetId,
            previewFontId = state.prefs.selectedFontId,
            initialMode = state.prefs.themeMode,
            isBangla = isBn,
            reducedMotion = state.prefs.reducedMotion,
            strings = s,
            isUnlocked = state.prefs.isThemeUnlocked(targetId),
            isCurrentlyApplied = state.prefs.appliedThemeId == targetId,
            onClose = { previewThemeId = null },
            onApplyTheme = {
                onApplyTheme(targetId)
                previewThemeId = null
            },
            onWatchAdToUnlock = {
                val label = if (isBn) spec.nameBn else spec.nameEn
                onUnlockTheme(targetId, label)
            },
        )
        return
    }

    // Isolated live Font Preview Dialog when Eye button is tapped on any font
    previewFontId?.let { fontId ->
        val fontSpec = HisabFontLibrary.specFor(fontId)
        val unlocked = state.prefs.isFontUnlocked(fontId)
        val applied = state.prefs.selectedFontId == fontId
        FontPreviewDialog(
            spec = fontSpec,
            activeThemeId = state.prefs.appliedThemeId,
            initialMode = state.prefs.themeMode,
            isBangla = isBn,
            strings = s,
            isUnlocked = unlocked,
            isCurrentlyApplied = applied,
            onDismiss = { previewFontId = null },
            onApplyFont = {
                onApplyFont(fontId)
                previewFontId = null
            },
            onWatchAdToUnlock = {
                val label = if (isBn) fontSpec.nameBn else fontSpec.nameEn
                previewFontId = null
                onUnlockFont(fontId, label)
            },
        )
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("rewards_center_screen"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("rewards_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = s.back,
                    tint = extra.textPrimary,
                )
            }
            Spacer(Modifier.width(4.dp))
            HisabToolBadge(
                iconRes = R.drawable.ic_tool_rewards,
                iconTint = extra.primary,
                iconBg = extra.primarySoft,
                size = 38.dp,
                contentDescription = s.rewardsCenterTitle,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                HisabText(
                    text = s.rewardsCenterTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = extra.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                HisabText(
                    text = s.rewardsCenterDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = HisabSpacing.screenHorizontal,
                end = HisabSpacing.screenHorizontal,
                top = 6.dp,
                bottom = 96.dp,
            ),
        ) {
            item {
                RewardsCenterSection(
                    state = state,
                    onRefreshAd = onRefreshAd,
                    onUnlockTheme = onUnlockTheme,
                    onApplyTheme = onApplyTheme,
                    onUnlockFont = onUnlockFont,
                    onApplyFont = onApplyFont,
                    onPreviewTheme = { previewThemeId = it },
                    onPreviewFont = { previewFontId = it },
                )
            }
        }
    }
}

@Composable
fun RewardsCenterSection(
    state: HisabUiState,
    onRefreshAd: () -> Unit,
    onUnlockTheme: (HisabThemeId, String) -> Unit,
    onApplyTheme: (HisabThemeId) -> Unit,
    onUnlockFont: (HisabFontId, String) -> Unit,
    onApplyFont: (HisabFontId) -> Unit,
    onPreviewTheme: ((HisabThemeId) -> Unit)? = null,
    onPreviewFont: ((HisabFontId) -> Unit)? = null,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val isBn = state.prefs.language == AppLanguage.BN
    var filter by remember { mutableStateOf(RewardsFilter.ALL) }
    var localPreviewFontId by remember { mutableStateOf<HisabFontId?>(null) }

    // Fallback font preview dialog if embedded inside a parent without custom handler
    localPreviewFontId?.let { fontId ->
        val fontSpec = HisabFontLibrary.specFor(fontId)
        FontPreviewDialog(
            spec = fontSpec,
            activeThemeId = state.prefs.appliedThemeId,
            initialMode = state.prefs.themeMode,
            isBangla = isBn,
            strings = s,
            isUnlocked = state.prefs.isFontUnlocked(fontId),
            isCurrentlyApplied = state.prefs.selectedFontId == fontId,
            onDismiss = { localPreviewFontId = null },
            onApplyFont = {
                onApplyFont(fontId)
                localPreviewFontId = null
            },
            onWatchAdToUnlock = {
                val label = if (isBn) fontSpec.nameBn else fontSpec.nameEn
                localPreviewFontId = null
                onUnlockFont(fontId, label)
            },
        )
    }

    val statusText = when (state.adAvailability) {
        AdAvailabilityStatus.READY -> s.adStatusReady
        AdAvailabilityStatus.LOADING -> s.adStatusLoading
        AdAvailabilityStatus.SHOWING -> s.adStatusShowing
        AdAvailabilityStatus.UNAVAILABLE -> s.adStatusUnavailable
        AdAvailabilityStatus.ERROR -> s.adStatusError
        AdAvailabilityStatus.IDLE -> s.adStatusIdle
    }
    val statusColor = when (state.adAvailability) {
        AdAvailabilityStatus.READY -> Color(0xFF34D399)
        AdAvailabilityStatus.LOADING, AdAvailabilityStatus.SHOWING -> Color(0xFF93C5FD)
        AdAvailabilityStatus.UNAVAILABLE, AdAvailabilityStatus.ERROR -> Color(0xFFFBBF24)
        AdAvailabilityStatus.IDLE -> Color(0xFFCBD5E1)
    }

    val allThemes = HisabThemeCatalog.all
    val allFonts = HisabFontLibrary.all
    val unlockedThemes = allThemes.filter { state.prefs.isThemeUnlocked(it.id) }
    val lockedThemes = allThemes.filter { !state.prefs.isThemeUnlocked(it.id) }
    val unlockedFonts = allFonts.filter { state.prefs.isFontUnlocked(it.id) }
    val lockedFonts = allFonts.filter { !state.prefs.isFontUnlocked(it.id) }

    val totalItems = allThemes.size + allFonts.size
    val totalUnlocked = unlockedThemes.size + unlockedFonts.size
    val unlockProgress = if (totalItems > 0) (totalUnlocked.toFloat() / totalItems.toFloat()).coerceIn(0f, 1f) else 0f

    val showThemes = filter == RewardsFilter.ALL || filter == RewardsFilter.THEMES
    val showFonts = filter == RewardsFilter.ALL || filter == RewardsFilter.FONTS

    val visibleLockedThemes = if (showThemes) lockedThemes else emptyList()
    val visibleLockedFonts = if (showFonts) lockedFonts else emptyList()
    val visibleUnlockedThemes = if (showThemes) unlockedThemes else emptyList()
    val visibleUnlockedFonts = if (showFonts) unlockedFonts else emptyList()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Signature Glassmorphic Rewards Hero Card
        HisabStaggeredReveal(index = 0) {
        HisabHeroGlassCard(
            contentPadding = 18.dp,
            modifier = Modifier
                .velocityTilt(maxDegrees = 4.5f)
                .testTag("rewards_ad_status_card"),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tool_rewards),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(25.dp),
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(statusColor),
                                    )
                                    HisabText(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        HisabText(
                            text = s.formatCollectionUnlocked(totalUnlocked, totalItems, state.prefs.useBanglaDigits),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                IconButton(
                    onClick = onRefreshAd,
                    modifier = Modifier.testTag("rewards_refresh_ad_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = s.refreshAdLabel,
                        tint = Color.White,
                    )
                }
            }

            state.adError?.takeIf { it.isNotBlank() }?.let { err ->
                Spacer(Modifier.height(8.dp))
                HisabText(
                    text = err,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }

            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { unlockProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF34D399),
                trackColor = Color.White.copy(alpha = 0.20f),
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val bnDig = state.prefs.useBanglaDigits
                fun fmtCount(n: Int): String = if (bnDig) com.zakiahasan.hisab.core.MoneyMath.toBanglaDigits("$n") else "$n"
                HeroCounterTile(
                    label = s.tabThemes,
                    value = "${fmtCount(unlockedThemes.size)}/${fmtCount(allThemes.size)}",
                    modifier = Modifier.weight(1f),
                )
                HeroCounterTile(
                    label = s.tabFonts,
                    value = "${fmtCount(unlockedFonts.size)}/${fmtCount(allFonts.size)}",
                    modifier = Modifier.weight(1f),
                )
                HeroCounterTile(
                    label = s.rewardHistoryTitle,
                    value = fmtCount(state.prefs.rewardHistory.size),
                    modifier = Modifier.weight(1f),
                )
            }
        }
        }

        // 2. Smooth Pill Glide Filter Bar: All | Themes | Fonts
        HisabPillGlideGroup(
            options = listOf(
                RewardsFilter.ALL to s.all,
                RewardsFilter.THEMES to s.tabThemes,
                RewardsFilter.FONTS to s.tabFonts,
            ),
            selected = filter,
            onSelect = { filter = it },
            compact = true,
            modifier = Modifier.testTag("rewards_filter_bar"),
        )

        // 3. Available to Unlock (with Eye preview button beside EVERY item)
        AnimatedContent(
            targetState = Triple(visibleLockedThemes.size, visibleLockedFonts.size, filter),
            transitionSpec = { HisabMotion.tabCrossfade(reduced) },
            label = "rewards_filter_transition",
        ) { _ ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (visibleLockedThemes.isNotEmpty() || visibleLockedFonts.isNotEmpty()) {
                    HisabCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_ui_sparkle),
                                contentDescription = null,
                                tint = extra.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            HisabText(
                                text = s.lockedItemsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = extra.textPrimary,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        visibleLockedThemes.forEachIndexed { idx, theme ->
                            val label = if (isBn) theme.nameBn else theme.nameEn
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = extra.border.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            }
                            ThemeRewardRow(
                                spec = theme,
                                isBn = isBn,
                                subtitle = if (isBn) theme.transitionLabelBn else theme.transitionLabelEn,
                                buttonLabel = s.watchAdToUnlock,
                                previewContentDescription = "${s.previewLabel} $label",
                                isUnlockAction = true,
                                enabled = true,
                                onPreview = { onPreviewTheme?.invoke(theme.id) },
                                showPreviewButton = onPreviewTheme != null,
                                onClick = { onUnlockTheme(theme.id, label) },
                                previewTestTag = "rewards_preview_theme_${theme.id.key}",
                                actionTestTag = "rewards_unlock_theme_${theme.id.key}",
                            )
                        }
                        visibleLockedFonts.forEachIndexed { idx, font ->
                            val label = if (isBn) font.nameBn else font.nameEn
                            if (visibleLockedThemes.isNotEmpty() || idx > 0) {
                                HorizontalDivider(
                                    color = extra.border.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            }
                            FontRewardRow(
                                spec = font,
                                isBn = isBn,
                                subtitle = font.licenseLabel,
                                buttonLabel = s.watchAdToUnlock,
                                previewContentDescription = "${s.previewLabel} $label",
                                isUnlockAction = true,
                                enabled = true,
                                onPreview = {
                                    if (onPreviewFont != null) onPreviewFont(font.id) else localPreviewFontId = font.id
                                },
                                onClick = { onUnlockFont(font.id, label) },
                                previewTestTag = "rewards_preview_font_${font.id.key}",
                                actionTestTag = "rewards_unlock_font_${font.id.key}",
                            )
                        }
                    }
                }

                // 4. Unlocked Collection (with Eye preview button beside EVERY item)
                if (visibleUnlockedThemes.isNotEmpty() || visibleUnlockedFonts.isNotEmpty()) {
                    HisabCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = extra.income,
                                modifier = Modifier.size(18.dp),
                            )
                            HisabText(
                                text = s.unlockedItemsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = extra.textPrimary,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        visibleUnlockedThemes.forEachIndexed { idx, theme ->
                            val isApplied = state.prefs.appliedThemeId == theme.id
                            val label = if (isBn) theme.nameBn else theme.nameEn
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = extra.border.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            }
                            ThemeRewardRow(
                                spec = theme,
                                isBn = isBn,
                                subtitle = if (isApplied) s.appliedLabel else s.unlockedLabel,
                                buttonLabel = if (isApplied) s.appliedLabel else s.applyLabel,
                                previewContentDescription = "${s.previewLabel} $label",
                                isUnlockAction = false,
                                enabled = !isApplied,
                                onPreview = { onPreviewTheme?.invoke(theme.id) },
                                showPreviewButton = onPreviewTheme != null,
                                onClick = { onApplyTheme(theme.id) },
                                previewTestTag = "rewards_preview_theme_${theme.id.key}",
                                actionTestTag = "rewards_apply_theme_${theme.id.key}",
                            )
                        }
                        visibleUnlockedFonts.forEachIndexed { idx, font ->
                            val isApplied = state.prefs.selectedFontId == font.id
                            val label = if (isBn) font.nameBn else font.nameEn
                            if (visibleUnlockedThemes.isNotEmpty() || idx > 0) {
                                HorizontalDivider(
                                    color = extra.border.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            }
                            FontRewardRow(
                                spec = font,
                                isBn = isBn,
                                subtitle = if (isApplied) s.appliedLabel else s.unlockedLabel,
                                buttonLabel = if (isApplied) s.appliedLabel else s.applyLabel,
                                previewContentDescription = "${s.previewLabel} $label",
                                isUnlockAction = false,
                                enabled = !isApplied,
                                onPreview = {
                                    if (onPreviewFont != null) onPreviewFont(font.id) else localPreviewFontId = font.id
                                },
                                onClick = { onApplyFont(font.id) },
                                previewTestTag = "rewards_preview_font_${font.id.key}",
                                actionTestTag = "rewards_apply_font_${font.id.key}",
                            )
                        }
                    }
                }
            }
        }

        // 5. Styled Unlock History Card
        HisabCard(modifier = Modifier.testTag("rewards_history_card")) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = extra.primary,
                    modifier = Modifier.size(18.dp),
                )
                HisabText(
                    text = s.rewardHistoryTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary,
                )
            }
            Spacer(Modifier.height(10.dp))
            if (state.prefs.rewardHistory.isEmpty()) {
                HisabText(
                    text = s.rewardHistoryEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            } else {
                state.prefs.rewardHistory.forEachIndexed { idx, entry ->
                    if (idx > 0) {
                        HorizontalDivider(
                            color = extra.border.copy(alpha = 0.55f),
                            modifier = Modifier.padding(vertical = 9.dp),
                        )
                    }
                    RewardHistoryRow(entry)
                }
            }
        }
    }
}

@Composable
private fun HeroCounterTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HisabText(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            HisabText(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ThemeRewardRow(
    spec: HisabThemeSpec,
    isBn: Boolean,
    subtitle: String,
    buttonLabel: String,
    previewContentDescription: String,
    isUnlockAction: Boolean,
    enabled: Boolean,
    showPreviewButton: Boolean,
    onPreview: () -> Unit,
    onClick: () -> Unit,
    previewTestTag: String,
    actionTestTag: String,
) {
    val extra = LocalHisabExtraColors.current
    val title = if (isBn) spec.nameBn else spec.nameEn

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(enabled = showPreviewButton, onClick = onPreview),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live gradient theme swatch orb
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(spec.darkExtra.heroStart, spec.swatchPrimary, spec.swatchSecondary),
                        ),
                    )
                    .border(1.dp, spec.swatchPrimary.copy(alpha = 0.55f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_tool_themes),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                HisabText(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                HisabText(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (showPreviewButton) {
                PreviewEyeButton(
                    contentDescription = previewContentDescription,
                    onClick = onPreview,
                    testTag = previewTestTag,
                )
            }
        }
        ActionButtonRow(
            buttonLabel = buttonLabel,
            isUnlockAction = isUnlockAction,
            enabled = enabled,
            onClick = onClick,
            testTag = actionTestTag,
        )
    }
}

@Composable
private fun FontRewardRow(
    spec: HisabFontCollectionSpec,
    isBn: Boolean,
    subtitle: String,
    buttonLabel: String,
    previewContentDescription: String,
    isUnlockAction: Boolean,
    enabled: Boolean,
    onPreview: () -> Unit,
    onClick: () -> Unit,
    previewTestTag: String,
    actionTestTag: String,
) {
    val extra = LocalHisabExtraColors.current
    val title = if (isBn) spec.nameBn else spec.nameEn
    val glyph = if (isBn) "অ" else "Aa"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(onClick = onPreview),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live miniature font specimen tile rendered IN that font family
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(extra.primary.copy(alpha = 0.22f), extra.primarySoft),
                        ),
                    )
                    .border(1.dp, extra.primary.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = hisabMixedScriptString(
                        text = glyph,
                        banglaFamily = spec.pair.banglaFamily,
                        latinFamily = spec.pair.latinFamily,
                        fallbackFamily = spec.pair.fallbackFamily,
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = if (isBn) spec.pair.banglaFamily else spec.pair.latinFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = extra.primary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                HisabText(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                HisabText(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            PreviewEyeButton(
                contentDescription = previewContentDescription,
                onClick = onPreview,
                testTag = previewTestTag,
            )
        }
        ActionButtonRow(
            buttonLabel = buttonLabel,
            isUnlockAction = isUnlockAction,
            enabled = enabled,
            onClick = onClick,
            testTag = actionTestTag,
        )
    }
}

@Composable
private fun PreviewEyeButton(
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val extra = LocalHisabExtraColors.current
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(extra.primarySoft)
                .border(1.dp, extra.primary.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Visibility,
                contentDescription = contentDescription,
                tint = extra.primary,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun ActionButtonRow(
    buttonLabel: String,
    isUnlockAction: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    if (isUnlockAction) {
        HisabPrimaryButton(
            text = buttonLabel,
            icon = Icons.Outlined.PlayCircleOutline,
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    } else {
        HisabSecondaryButton(
            text = buttonLabel,
            icon = Icons.Outlined.CheckCircle,
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}

@Composable
private fun RewardHistoryRow(entry: RewardHistoryEntry) {
    val extra = LocalHisabExtraColors.current
    val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    val timeStr = if (entry.timestampMillis > 0L) fmt.format(Date(entry.timestampMillis)) else "—"
    val iconRes = if (entry.itemType == RewardItemType.THEME) R.drawable.ic_tool_themes else R.drawable.ic_ui_sparkle
    val iconTint = if (entry.itemType == RewardItemType.THEME) extra.primary else extra.income
    val iconBg = if (entry.itemType == RewardItemType.THEME) extra.primarySoft else extra.incomeSoft

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HisabToolBadge(
            iconRes = iconRes,
            iconTint = iconTint,
            iconBg = iconBg,
            size = 36.dp,
            contentDescription = null,
        )
        Column(modifier = Modifier.weight(1f)) {
            HisabText(
                text = entry.itemLabel,
                style = MaterialTheme.typography.titleSmall,
                color = extra.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            HisabText(
                text = "${entry.itemType.key.uppercase()} · ${entry.source} · ${entry.eventId.take(10)}",
                style = MaterialTheme.typography.labelSmall,
                color = extra.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        HisabText(
            text = timeStr,
            style = MaterialTheme.typography.labelSmall,
            color = extra.textSecondary,
        )
    }
}
