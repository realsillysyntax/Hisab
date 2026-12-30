package com.zakiahasan.hisab.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.monetization.RewardItemType
import androidx.compose.ui.res.painterResource
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.velocityTilt
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.theme.HisabFontId
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.HisabThemeCatalog
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.HisabThemeSpec
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.zakiahasan.hisab.ui.theme.ThemeMode

enum class StudioTab { THEMES, FONTS, REWARDS }

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun ThemeStudioScreen(
    state: HisabUiState,
    initialTab: StudioTab = StudioTab.THEMES,
    onBack: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onApplyTheme: (HisabThemeId) -> Unit,
    onApplyFont: (HisabFontId) -> Unit,
    onResetAppearance: () -> Unit,
    onRefreshAd: () -> Unit,
    onRequestRewardUnlock: (Activity?, RewardItemType, String, String) -> Unit,
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var previewThemeId by remember { mutableStateOf<HisabThemeId?>(null) }
    var previewFontId by remember { mutableStateOf<HisabFontId?>(null) }
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val s = state.strings
    val isBn = state.prefs.language == AppLanguage.BN

    LaunchedEffect(Unit) { onRefreshAd() }

    if (previewThemeId != null) {
        val targetId = previewThemeId!!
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
                onRequestRewardUnlock(activity, RewardItemType.THEME, targetId.key, label)
            },
        )
        return
    }

    previewFontId?.let { fontId ->
        val fontSpec = com.zakiahasan.hisab.ui.theme.HisabFontLibrary.specFor(fontId)
        FontPreviewDialog(
            spec = fontSpec,
            activeThemeId = state.prefs.appliedThemeId,
            initialMode = state.prefs.themeMode,
            isBangla = isBn,
            strings = s,
            isUnlocked = state.prefs.isFontUnlocked(fontId),
            isCurrentlyApplied = state.prefs.selectedFontId == fontId,
            onDismiss = { previewFontId = null },
            onApplyFont = {
                onApplyFont(fontId)
                previewFontId = null
            },
            onWatchAdToUnlock = {
                val label = if (isBn) fontSpec.nameBn else fontSpec.nameEn
                previewFontId = null
                onRequestRewardUnlock(activity, RewardItemType.FONT, fontId.key, label)
            },
        )
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("theme_studio_screen"),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("theme_studio_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = s.back,
                    tint = extra.textPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                HisabText(
                    text = s.themeStudioTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = extra.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                HisabText(
                    text = s.themeStudioDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onResetAppearance,
                modifier = Modifier.testTag("theme_studio_reset"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = s.resetAppearance,
                    tint = extra.textSecondary,
                )
            }
        }

        // Pill Glide Tabs: Themes | Fonts | Rewards
        Box(modifier = Modifier.padding(horizontal = HisabSpacing.screenHorizontal, vertical = 6.dp)) {
            HisabPillGlideGroup(
                options = listOf(
                    StudioTab.THEMES to s.tabThemes,
                    StudioTab.FONTS to s.tabFonts,
                    StudioTab.REWARDS to s.tabRewards,
                ),
                selected = activeTab,
                onSelect = { activeTab = it },
                compact = true,
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("theme_studio_list"),
            contentPadding = PaddingValues(
                start = HisabSpacing.screenHorizontal,
                end = HisabSpacing.screenHorizontal,
                top = 10.dp,
                bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                    label = "theme_studio_tab_content",
                ) { tab ->
                    when (tab) {
                        StudioTab.THEMES -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Light / Dark / System mode selector
                            PremiumCard {
                                HisabText(
                                    text = s.chooseTheme,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = extra.textPrimary,
                                )
                                Spacer(Modifier.height(8.dp))
                                HisabPillGlideGroup(
                                    options = listOf(
                                        ThemeMode.DARK to s.themeDark,
                                        ThemeMode.LIGHT to s.themeLight,
                                        ThemeMode.SYSTEM to s.themeSystem,
                                    ),
                                    selected = state.prefs.themeMode,
                                    onSelect = onThemeModeChange,
                                    compact = true,
                                )
                            }

                            HisabThemeCatalog.all.forEachIndexed { idx, spec ->
                                val unlocked = state.prefs.isThemeUnlocked(spec.id)
                                val applied = state.prefs.appliedThemeId == spec.id
                                HisabStaggeredReveal(index = idx) {
                                    ThemeCatalogCard(
                                        spec = spec,
                                        isBn = isBn,
                                        unlocked = unlocked,
                                        applied = applied,
                                        previewLabel = s.previewLabel,
                                        applyLabel = s.applyLabel,
                                        appliedLabel = s.appliedLabel,
                                        unlockedLabel = s.unlockedLabel,
                                        oneAdLabel = s.oneAdToUnlock,
                                        watchAdLabel = s.watchAdToUnlock,
                                        onPreview = { previewThemeId = spec.id },
                                        onApply = { onApplyTheme(spec.id) },
                                        onUnlock = {
                                            val label = if (isBn) spec.nameBn else spec.nameEn
                                            onRequestRewardUnlock(activity, RewardItemType.THEME, spec.id.key, label)
                                        },
                                    )
                                }
                            }
                        }
                        StudioTab.FONTS -> FontLibrarySection(
                            state = state,
                            onApplyFont = onApplyFont,
                            onUnlockFont = { fontSpec ->
                                val label = if (isBn) fontSpec.nameBn else fontSpec.nameEn
                                onRequestRewardUnlock(activity, RewardItemType.FONT, fontSpec.id.key, label)
                            },
                            onPreviewFont = { fontSpec -> previewFontId = fontSpec.id },
                        )
                        StudioTab.REWARDS -> RewardsCenterSection(
                            state = state,
                            onRefreshAd = onRefreshAd,
                            onUnlockTheme = { id, label ->
                                onRequestRewardUnlock(activity, RewardItemType.THEME, id.key, label)
                            },
                            onApplyTheme = onApplyTheme,
                            onUnlockFont = { id, label ->
                                onRequestRewardUnlock(activity, RewardItemType.FONT, id.key, label)
                            },
                            onApplyFont = onApplyFont,
                            onPreviewTheme = { previewThemeId = it },
                            onPreviewFont = { previewFontId = it },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeCatalogCard(
    spec: HisabThemeSpec,
    isBn: Boolean,
    unlocked: Boolean,
    applied: Boolean,
    previewLabel: String,
    applyLabel: String,
    appliedLabel: String,
    unlockedLabel: String,
    oneAdLabel: String,
    watchAdLabel: String,
    onPreview: () -> Unit,
    onApply: () -> Unit,
    onUnlock: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val borderColor = if (applied) extra.primary else extra.border

    PremiumCard(
        elevated = applied,
        borderColor = borderColor,
        modifier = Modifier
            .velocityTilt(maxDegrees = 3.5f)
            .testTag("theme_card_${spec.id.key}"),
    ) {
        // Signature Palette Hero Band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(spec.darkExtra.heroStart, spec.darkExtra.heroMid, spec.swatchPrimary.copy(alpha = 0.85f)),
                    )
                )
                .border(
                    width = if (applied) 1.5.dp else 1.dp,
                    color = if (applied) spec.swatchPrimary else Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SwatchDot(spec.swatchPrimary)
                    SwatchDot(spec.swatchSecondary)
                    SwatchDot(spec.swatchSurfaceDark)
                    SwatchDot(spec.swatchSurfaceLight)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                ) {
                    HisabText(
                        text = when {
                            applied -> appliedLabel
                            unlocked -> unlockedLabel
                            else -> oneAdLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                HisabText(
                    text = if (isBn) spec.nameBn else spec.nameEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary,
                )
                Spacer(Modifier.height(2.dp))
                HisabText(
                    text = if (isBn) spec.taglineBn else spec.taglineEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
            IconButton(
                onClick = onPreview,
                modifier = Modifier.testTag("theme_eye_preview_${spec.id.key}"),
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
                        contentDescription = "$previewLabel ${if (isBn) spec.nameBn else spec.nameEn}",
                        tint = extra.primary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ui_sparkle),
                contentDescription = null,
                tint = extra.primary,
                modifier = Modifier.size(16.dp),
            )
            HisabText(
                text = if (isBn) "${spec.specialtyBn} · ${spec.transitionLabelBn}" else "${spec.specialtyEn} · ${spec.transitionLabelEn}",
                style = MaterialTheme.typography.labelSmall,
                color = extra.textSecondary,
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = extra.border.copy(alpha = 0.75f))
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            HisabSecondaryButton(
                text = previewLabel,
                icon = Icons.Outlined.Visibility,
                onClick = onPreview,
                modifier = Modifier
                    .weight(1f)
                    .testTag("theme_preview_${spec.id.key}"),
            )
            when {
                applied -> {
                    HisabSecondaryButton(
                        text = appliedLabel,
                        icon = Icons.Outlined.CheckCircle,
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1f),
                    )
                }
                unlocked -> {
                    HisabPrimaryButton(
                        text = applyLabel,
                        icon = Icons.Outlined.CheckCircle,
                        onClick = onApply,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_apply_${spec.id.key}"),
                    )
                }
                else -> {
                    HisabPrimaryButton(
                        text = watchAdLabel,
                        icon = Icons.Outlined.PlayCircleOutline,
                        onClick = onUnlock,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_unlock_${spec.id.key}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun SwatchDot(color: Color) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
    )
}
