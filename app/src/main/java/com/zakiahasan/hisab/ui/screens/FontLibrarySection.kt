package com.zakiahasan.hisab.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.theme.HisabFontCollectionSpec
import com.zakiahasan.hisab.ui.theme.HisabFontId
import com.zakiahasan.hisab.ui.theme.HisabFontLibrary
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalHisabThemeSpec
import com.zakiahasan.hisab.ui.theme.hisabMixedScriptString

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FontLibrarySection(
    state: HisabUiState,
    onApplyFont: (HisabFontId) -> Unit,
    onUnlockFont: (HisabFontCollectionSpec) -> Unit,
    onPreviewFont: ((HisabFontCollectionSpec) -> Unit)? = null,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val isBn = state.prefs.language == AppLanguage.BN
    var localPreviewSpec by remember { mutableStateOf<HisabFontCollectionSpec?>(null) }

    localPreviewSpec?.let { spec ->
        val unlocked = state.prefs.isFontUnlocked(spec.id)
        val applied = state.prefs.selectedFontId == spec.id
        FontPreviewDialog(
            spec = spec,
            activeThemeId = state.prefs.appliedThemeId,
            initialMode = state.prefs.themeMode,
            isBangla = isBn,
            strings = s,
            isUnlocked = unlocked,
            isCurrentlyApplied = applied,
            onDismiss = { localPreviewSpec = null },
            onApplyFont = {
                onApplyFont(spec.id)
                localPreviewSpec = null
            },
            onWatchAdToUnlock = {
                localPreviewSpec = null
                onUnlockFont(spec)
            },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Quick reset button when using a non-default font
        if (state.prefs.selectedFontId != HisabFontId.DEFAULT_CLASSIC) {
            HisabSecondaryButton(
                text = s.fontResetDefault,
                icon = Icons.Outlined.Refresh,
                onClick = { onApplyFont(HisabFontId.DEFAULT_CLASSIC) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("font_reset_default_button"),
            )
        }

        HisabFontLibrary.all.forEachIndexed { idx, spec ->
            val unlocked = state.prefs.isFontUnlocked(spec.id)
            val applied = state.prefs.selectedFontId == spec.id
            HisabStaggeredReveal(index = idx) {
                FontCollectionCard(
                    spec = spec,
                    isBn = isBn,
                    unlocked = unlocked,
                    applied = applied,
                    sampleEn = s.fontSampleEn,
                    sampleBn = s.fontSampleBn,
                    sampleMoney = s.fontSampleMoney,
                    applyLabel = s.applyLabel,
                    appliedLabel = s.appliedLabel,
                    unlockedLabel = s.unlockedLabel,
                    lockedLabel = s.oneAdToUnlock,
                    watchAdLabel = s.watchAdToUnlock,
                    previewLabel = s.previewLabel,
                    onPreview = {
                        if (onPreviewFont != null) onPreviewFont(spec) else localPreviewSpec = spec
                    },
                    onApply = { onApplyFont(spec.id) },
                    onUnlock = { onUnlockFont(spec) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FontCollectionCard(
    spec: HisabFontCollectionSpec,
    isBn: Boolean,
    unlocked: Boolean,
    applied: Boolean,
    sampleEn: String,
    sampleBn: String,
    sampleMoney: String,
    applyLabel: String,
    appliedLabel: String,
    unlockedLabel: String,
    lockedLabel: String,
    watchAdLabel: String,
    previewLabel: String,
    onPreview: () -> Unit,
    onApply: () -> Unit,
    onUnlock: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val themeSpec = LocalHisabThemeSpec.current
    val borderColor = if (applied) extra.primary else extra.border

    HisabCard(
        elevated = applied,
        modifier = Modifier.testTag("font_card_${spec.id.key}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                HisabText(
                    text = if (isBn) spec.nameBn else spec.nameEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary,
                )
                HisabText(
                    text = "${spec.banglaFamilyLabel} · ${spec.latinFamilyLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        applied -> extra.primarySoft
                        unlocked -> extra.incomeSoft
                        else -> extra.subtleSurface
                    },
                    border = BorderStroke(
                        width = themeSpec.selectedBorderWidth,
                        color = borderColor.copy(alpha = if (applied) 0.7f else 0.35f),
                    ),
                ) {
                    HisabText(
                        text = when {
                            applied -> appliedLabel
                            unlocked -> unlockedLabel
                            else -> lockedLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            applied -> extra.primary
                            unlocked -> extra.income
                            else -> extra.textSecondary
                        },
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                IconButton(
                    onClick = onPreview,
                    modifier = Modifier.testTag("font_preview_${spec.id.key}"),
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
        }

        Spacer(Modifier.height(10.dp))

        // Live Typography Specimen Box rendered strictly with THIS collection's fonts
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(extra.subtleSurface, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = hisabMixedScriptString(
                    text = sampleBn,
                    banglaFamily = spec.pair.banglaFamily,
                    latinFamily = spec.pair.latinFamily,
                    fallbackFamily = spec.pair.fallbackFamily,
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = spec.pair.banglaFamily),
                color = extra.textPrimary,
            )
            Text(
                text = hisabMixedScriptString(
                    text = sampleEn,
                    banglaFamily = spec.pair.banglaFamily,
                    latinFamily = spec.pair.latinFamily,
                    fallbackFamily = spec.pair.fallbackFamily,
                ),
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = spec.pair.latinFamily),
                color = extra.textPrimary,
            )
            Text(
                text = hisabMixedScriptString(
                    text = sampleMoney,
                    banglaFamily = spec.pair.banglaFamily,
                    latinFamily = spec.pair.latinFamily,
                    fallbackFamily = spec.pair.fallbackFamily,
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = spec.pair.latinFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = extra.primary,
            )
        }

        Spacer(Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MetaChip(spec.sourceLabel, extra.primarySoft, extra.primary)
            MetaChip(spec.scriptsSupported, extra.subtleSurface, extra.textSecondary)
            MetaChip(spec.formatLabel, extra.subtleSurface, extra.textSecondary)
            MetaChip(
                text = spec.licenseLabel,
                bg = if (spec.licenseVerified) extra.incomeSoft else extra.warningSoft,
                ink = if (spec.licenseVerified) extra.income else extra.warning,
                verified = spec.licenseVerified,
            )
        }

        Spacer(Modifier.height(8.dp))
        HisabText(
            text = if (isBn) spec.licenseNoteBn else spec.licenseNoteEn,
            style = MaterialTheme.typography.labelSmall,
            color = extra.textSecondary,
        )

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = extra.border.copy(alpha = 0.6f))
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HisabSecondaryButton(
                text = previewLabel,
                icon = Icons.Outlined.Visibility,
                onClick = onPreview,
                modifier = Modifier.weight(0.95f),
            )
            when {
                applied -> {
                    HisabSecondaryButton(
                        text = appliedLabel,
                        icon = Icons.Outlined.CheckCircle,
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1.05f),
                    )
                }
                unlocked -> {
                    HisabPrimaryButton(
                        text = applyLabel,
                        icon = Icons.Outlined.CheckCircle,
                        onClick = onApply,
                        modifier = Modifier
                            .weight(1.05f)
                            .testTag("font_apply_${spec.id.key}"),
                    )
                }
                else -> {
                    HisabPrimaryButton(
                        text = watchAdLabel,
                        icon = Icons.Outlined.PlayCircleOutline,
                        onClick = onUnlock,
                        modifier = Modifier
                            .weight(1.05f)
                            .testTag("font_unlock_${spec.id.key}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaChip(
    text: String,
    bg: androidx.compose.ui.graphics.Color,
    ink: androidx.compose.ui.graphics.Color,
    verified: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (verified) {
                Icon(
                    imageVector = Icons.Outlined.Verified,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(12.dp),
                )
            }
            HisabText(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = ink,
            )
        }
    }
}
