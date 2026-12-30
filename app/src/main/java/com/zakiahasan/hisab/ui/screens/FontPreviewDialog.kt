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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PlayCircleOutline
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.ui.components.CategoryIconBadge
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.theme.HisabFontCollectionSpec
import com.zakiahasan.hisab.ui.theme.HisabFontLibrary
import com.zakiahasan.hisab.ui.theme.HisabThemeCatalog
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.ThemeMode
import com.zakiahasan.hisab.ui.theme.hisabMixedScriptString

/**
 * Isolated live font preview dialog allowing any user to inspect a locked or unlocked
 * font collection rendered across realistic Hisab UI samples (English, Bengali, money,
 * transaction rows, headings, and buttons) without mutating their active app font.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FontPreviewDialog(
    spec: HisabFontCollectionSpec,
    activeThemeId: HisabThemeId,
    initialMode: ThemeMode,
    isBangla: Boolean,
    strings: HisabStrings,
    isUnlocked: Boolean,
    isCurrentlyApplied: Boolean,
    onDismiss: () -> Unit,
    onApplyFont: () -> Unit,
    onWatchAdToUnlock: () -> Unit,
) {
    var localDark by remember(initialMode) { mutableStateOf(initialMode != ThemeMode.LIGHT) }
    val themeSpec = HisabThemeCatalog.specFor(activeThemeId)
    val extra = themeSpec.extraFor(localDark)
    val pair = remember(spec.id) { HisabFontLibrary.pairFor(spec.id) }

    fun mixed(text: String) = hisabMixedScriptString(
        text = text,
        banglaFamily = pair.banglaFamily,
        latinFamily = pair.latinFamily,
        fallbackFamily = pair.fallbackFamily,
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 680.dp)
                .testTag("font_preview_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = extra.background,
            border = BorderStroke(1.dp, extra.border),
            tonalElevation = 8.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                                tint = extra.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = mixed(strings.previewLabel.uppercase()),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = pair.latinFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = extra.primary,
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = mixed(if (isBangla) spec.nameBn else spec.nameEn),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = if (isBangla) pair.banglaFamily else pair.latinFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = extra.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${spec.banglaFamilyLabel} · ${spec.latinFamilyLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    com.zakiahasan.hisab.ui.components.HisabSquashIconToggle(
                        active = localDark,
                        activeIcon = Icons.Outlined.LightMode,
                        inactiveIcon = Icons.Outlined.DarkMode,
                        contentDescription = if (localDark) strings.themeLight else strings.themeDark,
                        onToggle = { localDark = !localDark },
                        tint = extra.textPrimary,
                        modifier = Modifier.testTag("font_preview_variant_toggle"),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("font_preview_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = strings.close,
                            tint = extra.textPrimary,
                        )
                    }
                }

                HorizontalDivider(color = extra.border.copy(alpha = 0.65f))

                // Scrollable Live Specimen Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Isolated Sample Disclosure Banner
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extra.infoSoft,
                        border = BorderStroke(1.dp, extra.info.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = mixed(strings.samplePreviewBadge),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = if (isBangla) pair.banglaFamily else pair.latinFamily,
                            ),
                            color = extra.info,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }

                    // Simulated Hero Balance Card in target font
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(extra.heroStart, extra.heroMid, extra.heroEnd),
                                ),
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                            .padding(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = mixed(strings.fontPreviewHeroCaption),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = pair.latinFamily),
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = mixed(if (isBangla) "৳৪৮,৫০০.০০" else "৳48,500.00"),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = pair.latinFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = Color.White,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = mixed(strings.fontPreviewIncomeSample),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = pair.latinFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = Color(0xFF34D399),
                                )
                                Text(
                                    text = mixed(strings.fontPreviewSpentSample),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = pair.latinFamily,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = Color(0xFFF87171),
                                )
                            }
                        }
                    }

                    // Simulated Bilingual Ledger Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extra.surface,
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = mixed(strings.fontSampleBn),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = pair.banglaFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = extra.textPrimary,
                            )
                            Text(
                                text = mixed(strings.fontSampleEn),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = pair.latinFamily,
                                ),
                                color = extra.textSecondary,
                            )
                            HorizontalDivider(color = extra.border.copy(alpha = 0.55f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CategoryIconBadge("shopping_basket", 0xFF52796F, size = 36.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = mixed(strings.fontPreviewRowTitle),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = pair.latinFamily,
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            color = extra.textPrimary,
                                        )
                                        Text(
                                            text = mixed(strings.fontPreviewRowSub),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = pair.latinFamily,
                                            ),
                                            color = extra.textSecondary,
                                        )
                                    }
                                }
                                Text(
                                    text = mixed(if (isBangla) "−৳১,২৫০" else "−৳1,250"),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = pair.latinFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = extra.expense,
                                )
                            }
                        }
                    }

                    // Character & Numeric Scale Specimen
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extra.subtleSurface,
                        border = BorderStroke(1.dp, extra.border.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = mixed("Aa Bb Cc · 0 1 2 3 4 5 6 7 8 9"),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = pair.latinFamily,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = extra.textPrimary,
                            )
                            Text(
                                text = mixed("অ আ ই ঈ ক খ গ ঘ · ০ ১ ২ ৩ ৪ ৫ ৬ ৭ ৮ ৯"),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = pair.banglaFamily,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = extra.textPrimary,
                            )
                            Text(
                                text = mixed(strings.fontSampleMoney),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = pair.latinFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = extra.primary,
                            )
                        }
                    }

                    // Metadata & License chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = extra.primarySoft) {
                            Text(
                                text = spec.sourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = extra.subtleSurface) {
                            Text(
                                text = spec.scriptsSupported,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (spec.licenseVerified) extra.incomeSoft else extra.warningSoft,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (spec.licenseVerified) {
                                    Icon(
                                        imageVector = Icons.Outlined.Verified,
                                        contentDescription = null,
                                        tint = extra.income,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                                Text(
                                    text = spec.licenseLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (spec.licenseVerified) extra.income else extra.warning,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = extra.border.copy(alpha = 0.65f))

                // Footer Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HisabSecondaryButton(
                        text = strings.close,
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.8f),
                    )
                    when {
                        isCurrentlyApplied -> {
                            HisabSecondaryButton(
                                text = strings.appliedLabel,
                                icon = Icons.Outlined.CheckCircle,
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.weight(1.2f),
                            )
                        }
                        isUnlocked -> {
                            HisabPrimaryButton(
                                text = strings.applyLabel,
                                icon = Icons.Outlined.CheckCircle,
                                onClick = onApplyFont,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("font_preview_cta_apply"),
                            )
                        }
                        else -> {
                            HisabPrimaryButton(
                                text = strings.watchAdToUnlock,
                                icon = Icons.Outlined.PlayCircleOutline,
                                onClick = onWatchAdToUnlock,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("font_preview_cta_unlock"),
                            )
                        }
                    }
                }
            }
        }
    }
}
