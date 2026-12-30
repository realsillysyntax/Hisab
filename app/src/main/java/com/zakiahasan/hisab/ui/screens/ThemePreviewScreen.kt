package com.zakiahasan.hisab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.velocityTilt
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.theme.HisabFontId
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.HisabThemeCatalog
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalHisabThemeSpec
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.zakiahasan.hisab.ui.theme.ThemeMode

private enum class PreviewTab { HOME, LEDGER, ADD, INSIGHTS, MORE }

/**
 * Isolated Live Theme Preview showing strictly sample preview data (never real user data)
 * wrapped in its own [HisabTheme] so users can inspect every screen, button, card, chart,
 * and navigation state before unlocking or applying.
 */
@Composable
fun ThemePreviewScreen(
    previewThemeId: HisabThemeId,
    previewFontId: HisabFontId,
    initialMode: ThemeMode,
    isBangla: Boolean,
    reducedMotion: Boolean,
    strings: HisabStrings,
    isUnlocked: Boolean,
    isCurrentlyApplied: Boolean,
    onClose: () -> Unit,
    onApplyTheme: () -> Unit,
    onWatchAdToUnlock: () -> Unit,
) {
    BackHandler(onBack = onClose)
    var localDark by remember(initialMode) {
        mutableStateOf(initialMode != ThemeMode.LIGHT)
    }
    var activeTab by remember { mutableStateOf(PreviewTab.HOME) }
    val previewMode = if (localDark) ThemeMode.DARK else ThemeMode.LIGHT
    val spec = remember(previewThemeId) { HisabThemeCatalog.specFor(previewThemeId) }

    HisabTheme(
        themeMode = previewMode,
        themeId = previewThemeId,
        fontId = previewFontId,
        isBangla = isBangla,
        userReducedMotion = reducedMotion,
    ) {
        val extra = LocalHisabExtraColors.current
        val reduced = LocalReducedMotion.current
        val themeSpec = LocalHisabThemeSpec.current
        val onPrimaryInk = MaterialTheme.colorScheme.onPrimary

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(extra.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("theme_preview_screen"),
        ) {
            // Top bar with Sample Data badge & Light/Dark variant switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("theme_preview_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = strings.back,
                        tint = extra.textPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = if (isBangla) spec.nameBn else spec.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    HisabText(
                        text = strings.samplePreviewBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.warning,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                com.zakiahasan.hisab.ui.components.HisabSquashIconToggle(
                    active = localDark,
                    activeIcon = Icons.Outlined.DarkMode,
                    inactiveIcon = Icons.Outlined.LightMode,
                    contentDescription = strings.variantLabel,
                    onToggle = { localDark = !localDark },
                    tint = extra.primary,
                    modifier = Modifier.testTag("theme_preview_variant_toggle"),
                )
            }

            // Screen switcher
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                HisabPillGlideGroup(
                    options = listOf(
                        PreviewTab.HOME to strings.previewHome,
                        PreviewTab.LEDGER to strings.previewLedger,
                        PreviewTab.ADD to strings.previewAdd,
                        PreviewTab.INSIGHTS to strings.previewInsights,
                        PreviewTab.MORE to strings.previewMore,
                    ),
                    selected = activeTab,
                    onSelect = { activeTab = it },
                    compact = true,
                )
            }

            Spacer(Modifier.height(8.dp))

            // Interactive isolated preview body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                    label = "preview_tab_content",
                ) { tab ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        when (tab) {
                            PreviewTab.HOME -> {
                                item {
                                    // Hero card preview
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .velocityTilt(maxDegrees = 5.0f)
                                            .clip(RoundedCornerShape(themeSpec.cardRadius))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(extra.heroStart, extra.heroMid, extra.heroEnd),
                                                )
                                            )
                                            .border(
                                                width = themeSpec.selectedBorderWidth,
                                                color = extra.glassBorder,
                                                shape = RoundedCornerShape(themeSpec.cardRadius),
                                            )
                                            .padding(20.dp),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                HisabText(
                                                    text = strings.previewTotalBalanceSample,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White.copy(alpha = 0.80f),
                                                )
                                                Icon(
                                                    imageVector = Icons.Outlined.Visibility,
                                                    contentDescription = null,
                                                    tint = Color.White.copy(alpha = 0.80f),
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            HisabText(
                                                text = if (isBangla) "৳ ৮৪,২৫০.০০" else "৳ 84,250.00",
                                                style = MaterialTheme.typography.displayMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                PreviewPill(
                                                    text = if (isBangla) "+৳ ৪৫,০০০" else "+৳ 45,000",
                                                    bg = extra.income.copy(alpha = 0.24f),
                                                    ink = Color.White,
                                                )
                                                PreviewPill(
                                                    text = if (isBangla) "−৳ ১৮,৭৫০" else "−৳ 18,750",
                                                    bg = extra.expense.copy(alpha = 0.24f),
                                                    ink = Color.White,
                                                )
                                            }
                                        }
                                    }
                                }
                                item {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        HisabPrimaryButton(
                                            text = strings.expense,
                                            onClick = {},
                                            modifier = Modifier.weight(1f),
                                        )
                                        HisabSecondaryButton(
                                            text = strings.transferShort,
                                            onClick = {},
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                                item {
                                    HisabCard {
                                        HisabText(
                                            text = strings.previewSampleActivity,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extra.textPrimary,
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        PreviewTxRow(
                                            title = strings.previewGroceriesTitle,
                                            subtitle = strings.previewGroceriesSub,
                                            amount = if (isBangla) "−৳ ১,২৫০" else "−৳ 1,250",
                                            color = extra.expense,
                                        )
                                        HorizontalDivider(color = extra.border, modifier = Modifier.padding(vertical = 8.dp))
                                        PreviewTxRow(
                                            title = strings.previewSalaryTitle,
                                            subtitle = strings.previewSalarySub,
                                            amount = if (isBangla) "+৳ ৪৫,০০০" else "+৳ 45,000",
                                            color = extra.income,
                                        )
                                    }
                                }
                            }
                            PreviewTab.LEDGER -> {
                                item {
                                    HisabCard {
                                        PreviewTxRow(
                                            title = strings.previewLunchTitle,
                                            subtitle = strings.previewLunchSub,
                                            amount = if (isBangla) "−৳ ৩৪০" else "−৳ 340",
                                            color = extra.expense,
                                        )
                                        HorizontalDivider(color = extra.border, modifier = Modifier.padding(vertical = 10.dp))
                                        PreviewTxRow(
                                            title = strings.previewTransferTitle,
                                            subtitle = strings.previewTransferSub,
                                            amount = if (isBangla) "৳ ৫,০০০" else "৳ 5,000",
                                            color = extra.transfer,
                                        )
                                        HorizontalDivider(color = extra.border, modifier = Modifier.padding(vertical = 10.dp))
                                        PreviewTxRow(
                                            title = strings.previewFreelanceTitle,
                                            subtitle = strings.previewFreelanceSub,
                                            amount = if (isBangla) "+৳ ১২,০০০" else "+৳ 12,000",
                                            color = extra.income,
                                        )
                                    }
                                }
                            }
                            PreviewTab.ADD -> {
                                item {
                                    HisabCard {
                                        HisabText(
                                            text = strings.previewQuickEntrySample,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extra.textPrimary,
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = extra.subtleSurface,
                                            border = BorderStroke(themeSpec.selectedBorderWidth, extra.primary),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            HisabText(
                                                text = if (isBangla) "৳ ১,৫০০.০০" else "৳ 1,500.00",
                                                style = MaterialTheme.typography.headlineLarge,
                                                color = extra.textPrimary,
                                                modifier = Modifier.padding(16.dp),
                                            )
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PreviewPill(strings.expense, extra.expenseSoft, extra.expense)
                                            PreviewPill(strings.income, extra.incomeSoft, extra.income)
                                            PreviewPill(strings.transferShort, extra.transferSoft, extra.transfer)
                                        }
                                        Spacer(Modifier.height(14.dp))
                                        HisabPrimaryButton(
                                            text = strings.save,
                                            onClick = {},
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                            PreviewTab.INSIGHTS -> {
                                item {
                                    val palette = themeSpec.chartPaletteFor(localDark)
                                    HisabCard {
                                        HisabText(
                                            text = strings.previewChartPalette,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extra.textPrimary,
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        val bars = listOf(0.82f, 0.54f, 0.94f, 0.42f, 0.68f)
                                        Canvas(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(130.dp),
                                        ) {
                                            val gap = 14.dp.toPx()
                                            val barW = ((size.width - gap * (bars.size - 1)) / bars.size).coerceAtLeast(10f)
                                            bars.forEachIndexed { idx, frac ->
                                                val h = size.height * frac
                                                drawRoundRect(
                                                    color = palette[idx % palette.size],
                                                    topLeft = Offset(idx * (barW + gap), size.height - h),
                                                    size = Size(barW, h),
                                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        HisabText(
                                            text = if (isBangla) themeSpec.specialtyBn else themeSpec.specialtyEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.textSecondary,
                                        )
                                    }
                                }
                            }
                            PreviewTab.MORE -> {
                                item {
                                    HisabCard {
                                        HisabText(
                                            text = strings.previewThemeSignature,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extra.textPrimary,
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        HisabText(
                                            text = if (isBangla) themeSpec.specialtyBn else themeSpec.specialtyEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = extra.textSecondary,
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        PreviewPill(
                                            text = if (isBangla) themeSpec.transitionLabelBn else themeSpec.transitionLabelEn,
                                            bg = extra.primarySoft,
                                            ink = extra.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mini bottom bar preview strip
            Surface(
                color = extra.glassSurface,
                border = BorderStroke(1.dp, extra.glassBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(extra.brandPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = onPrimaryInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    when {
                        isCurrentlyApplied -> {
                            HisabSecondaryButton(
                                text = strings.appliedLabel,
                                icon = Icons.Outlined.CheckCircle,
                                onClick = onClose,
                                modifier = Modifier.weight(1f).testTag("preview_cta_applied"),
                            )
                        }
                        isUnlocked -> {
                            HisabPrimaryButton(
                                text = strings.applyLabel,
                                icon = Icons.Outlined.CheckCircle,
                                onClick = onApplyTheme,
                                modifier = Modifier.weight(1f).testTag("preview_cta_apply"),
                            )
                        }
                        else -> {
                            HisabPrimaryButton(
                                text = strings.watchAdToUnlock,
                                icon = Icons.Outlined.PlayCircleOutline,
                                onClick = onWatchAdToUnlock,
                                modifier = Modifier.weight(1f).testTag("preview_cta_unlock"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewPill(text: String, bg: Color, ink: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
    ) {
        HisabText(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = ink,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun PreviewTxRow(title: String, subtitle: String, amount: String, color: Color) {
    val extra = LocalHisabExtraColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            HisabText(title, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
            HisabText(subtitle, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
        }
        HisabText(
            text = amount,
            style = MaterialTheme.typography.titleSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
