package com.zakiahasan.hisab.ui.components
import com.zakiahasan.hisab.R

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.ExperienceProfileCatalog
import com.zakiahasan.hisab.core.ExperienceProfileConfig
import com.zakiahasan.hisab.core.HomeQuickActionId
import com.zakiahasan.hisab.core.HomeWidgetId
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion

/**
 * Premium interactive selectable card for Student, Professional, or Personal experience profile.
 */
@Composable
fun ProfileSelectionCard(
    config: ExperienceProfileConfig,
    strings: HisabStrings,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    testTag: String = "profile_card_${config.profile.key}",
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val accent = Color(config.accentHex)
    val accent2 = Color(config.accentSecondaryHex)

    val (interaction, pressScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
    val selScale by animateFloatAsState(
        targetValue = if (selected && !reduced) 1.015f else 1f,
        animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
        label = "profile_sel_scale_${config.profile.key}",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 1.dp,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "profile_border_w_${config.profile.key}",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else extra.border,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "profile_border_c_${config.profile.key}",
    )
    val cardBg by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.08f) else extra.surface,
        animationSpec = HisabMotion.smallStateTween(reduced),
        label = "profile_bg_${config.profile.key}",
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(config.illustrationRes)
    } else null

    val cardRadius = when (config.profile) {
        ExperienceProfile.STUDENT -> 26.dp
        ExperienceProfile.PERSONAL -> 20.dp
        ExperienceProfile.PROFESSIONAL -> 12.dp
    }
    Surface(
        onClick = onSelect,
        interactionSource = interaction,
        shape = RoundedCornerShape(cardRadius),
        color = cardBg,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .scale(pressScale * selScale)
            .velocityTilt(maxDegrees = 3.0f)
            .testTag(testTag),
    ) {
        Column {
            // Top visual banner with custom generated illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 86.dp else 120.dp)
                    .clip(RoundedCornerShape(topStart = cardRadius, topEnd = cardRadius))
                    .background(Color(0xFF0B1526)),
            ) {
                AsyncImage(
                    model = config.illustrationRes,
                    contentDescription = config.title(strings),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFF0B1526).copy(alpha = 0.25f),
                                    Color(0xFF0B1526).copy(alpha = 0.85f),
                                ),
                            ),
                        ),
                )
                // Profile Badge pill top-start
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                ) {
                    HisabText(
                        text = config.badgeLabel(strings),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                // Animated check indicator top-end
                androidx.compose.animation.AnimatedVisibility(
                    visible = selected,
                    enter = HisabMotion.popConfirmEnter(reduced),
                    exit = fadeOut(HisabMotion.fastTween(reduced)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = strings.profileSelectedBadge,
                                tint = Color(0xFF08111F),
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
                // Title anchored cleanly at bottom-start of banner
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(accent.copy(alpha = 0.35f), accent2.copy(alpha = 0.28f)),
                                ),
                            )
                            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(config.iconRes),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        HisabText(
                            text = config.title(strings),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Bullet highlights
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = if (compact) 9.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
            ) {
                val bullets = config.bullets(strings)
                val shown = if (compact) bullets.take(3) else bullets
                shown.forEach { line ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (selected) accent else accent.copy(alpha = 0.6f)),
                        )
                        HisabText(
                            text = line,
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

/**
 * Confirmation & live interactive preview modal bottom sheet used when switching Experience Profiles.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSwitchPreviewSheet(
    currentProfile: ExperienceProfile,
    initialCandidate: ExperienceProfile,
    categories: List<CategoryEntity>,
    isBangla: Boolean,
    strings: HisabStrings,
    onDismiss: () -> Unit,
    onConfirmSwitch: (ExperienceProfile) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var candidate by remember(initialCandidate) { mutableStateOf(initialCandidate) }
    val cfg = remember(candidate) { ExperienceProfileCatalog.configFor(candidate) }
    val accent = Color(cfg.accentHex)
    val accent2 = Color(cfg.accentSecondaryHex)
    val isCurrent = candidate == currentProfile

    val previewCategories = remember(categories, candidate) {
        ExperienceProfileCatalog.prioritizeCategories(
            categories = categories.filter { it.kind == "EXPENSE" && !it.archived },
            kind = "EXPENSE",
            profile = candidate,
        ).take(4)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extra.elevated,
        modifier = Modifier.testTag("profile_switch_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = strings.profileSwitchSheetTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    HisabText(
                        text = strings.profileSwitchSheetSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
                HisabIconActionButton(
                    icon = Icons.Outlined.Close,
                    contentDescription = strings.close,
                    onClick = onDismiss,
                    tint = extra.textSecondary,
                )
            }

            // Segmented Profile Switcher inside preview
            HisabPillGlideGroup(
                options = ExperienceProfileCatalog.all.map { it.profile to it.title(strings) },
                selected = candidate,
                onSelect = { candidate = it },
                optionTestTags = ExperienceProfile.entries.associateWith { "profile_preview_tab_${it.key}" },
                compact = true,
            )

            // Live Layout Preview Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = extra.surface,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_live_preview_card"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp),
                            )
                            HisabText(
                                text = strings.profilePreviewHeader,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.16f),
                        ) {
                            HisabText(
                                text = cfg.badgeLabel(strings),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    // Mini Hero Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0C1830), accent.copy(alpha = 0.45f), accent2.copy(alpha = 0.28f)),
                                ),
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            HisabText(
                                text = cfg.heroBalanceTitle(strings),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            HisabText(
                                text = cfg.heroContextLabel(strings),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    // Quick Actions preview
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        HisabText(
                            text = strings.profilePreviewActionsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            (cfg.primaryQuickActions + cfg.secondaryQuickActions).forEach { act ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = extra.subtleSurface,
                                    border = BorderStroke(1.dp, extra.border),
                                ) {
                                    HisabText(
                                        text = quickActionLabel(act, strings),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.textPrimary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Widget Order preview
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        HisabText(
                            text = strings.profilePreviewWidgetsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                        )
                        val visibleWidgets = cfg.dashboardWidgets.filter {
                            it != HomeWidgetId.QUICK_ACTIONS &&
                                it != HomeWidgetId.PROFILE_TIP &&
                                it != HomeWidgetId.ALL_TOOLS_SHORTCUT
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            visibleWidgets.forEachIndexed { idx, w ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (idx < 2) accent.copy(alpha = 0.14f) else extra.subtleSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (idx < 2) accent.copy(alpha = 0.42f) else extra.border,
                                    ),
                                ) {
                                    HisabText(
                                        text = "${idx + 1}. ${widgetLabel(w, strings)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx < 2) accent else extra.textPrimary,
                                        fontWeight = if (idx < 2) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Top suggested categories preview
                    if (previewCategories.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HisabText(
                                text = strings.profilePreviewCategoriesLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                previewCategories.forEach { cat ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(cat.colorHex).copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, Color(cat.colorHex).copy(alpha = 0.35f)),
                                    ) {
                                        HisabText(
                                            text = if (isBangla) cat.nameBn else cat.nameEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extra.textPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Data Safety Reassurance Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extra.incomeSoft,
                border = BorderStroke(1.dp, extra.income.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = extra.income,
                        modifier = Modifier.size(20.dp),
                    )
                    HisabText(
                        text = strings.profileDataSafetyNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HisabSecondaryButton(
                    text = strings.cancel,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                HisabPrimaryButton(
                    text = if (isCurrent) strings.profileAlreadyActive else strings.profileConfirmSwitch,
                    enabled = !isCurrent,
                    onClick = { onConfirmSwitch(candidate) },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("profile_confirm_switch_button"),
                )
            }
        }
    }
}

/**
 * Compact Settings card thumbnail row for an experience profile.
 */
@Composable
fun ProfileThumbnailCard(
    config: ExperienceProfileConfig,
    strings: HisabStrings,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val accent = Color(config.accentHex)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(config.illustrationRes)
    } else null

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (active) accent.copy(alpha = 0.12f) else extra.subtleSurface,
        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) accent else extra.border),
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .testTag("settings_profile_option_${config.profile.key}"),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0B1526)),
            ) {
                AsyncImage(
                    model = config.illustrationRes,
                    contentDescription = config.title(strings),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (active) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = strings.profileAlreadyActive,
                            tint = Color(0xFF08111F),
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
            HisabText(
                text = config.title(strings),
                style = MaterialTheme.typography.labelMedium,
                color = if (active) accent else extra.textPrimary,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Lightweight, non-blocking 60fps profile-switch radial accent wave + brief mode identity reveal.
 * Triggered ONLY when [triggerNonce] > 0 (never on app launch) and skipped under reducedMotion.
 */
@Composable
fun ProfileTransitionOverlay(
    profile: ExperienceProfile,
    triggerNonce: Int,
    modifier: Modifier = Modifier,
    strings: HisabStrings? = null,
) {
    val reduced = LocalReducedMotion.current
    val progress = remember { Animatable(0f) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(triggerNonce) {
        if (triggerNonce > 0 && !reduced) {
            visible = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing),
            )
            visible = false
        }
    }

    if (!visible) return
    val cfg = ExperienceProfileCatalog.configFor(profile)
    val accent = Color(cfg.accentHex)
    val accent2 = Color(cfg.accentSecondaryHex)
    val extra = LocalHisabExtraColors.current
    val p = progress.value
    // Smooth enter (0..0.24), brief hold (0.24..0.68), smooth exit (0.68..1.0)
    val badgeAlpha = when {
        p < 0.24f -> (p / 0.24f).coerceIn(0f, 1f)
        p < 0.68f -> 1f
        else -> ((1f - p) / 0.32f).coerceIn(0f, 1f)
    }
    val badgeScale = 0.90f + 0.10f * badgeAlpha

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fade = (1f - p).coerceIn(0f, 1f)
            val center = Offset(size.width * 0.5f, size.height * 0.30f)
            val maxR = size.maxDimension * 1.15f
            val r = maxR * p

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.24f * fade),
                        accent2.copy(alpha = 0.12f * fade),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = r.coerceAtLeast(1f),
                ),
                radius = r.coerceAtLeast(1f),
                center = center,
            )
            drawCircle(
                color = accent.copy(alpha = 0.45f * fade),
                radius = r.coerceAtLeast(1f),
                center = center,
                style = Stroke(width = (3.dp.toPx() * fade).coerceAtLeast(0.5f)),
            )
        }
        if (strings != null && badgeAlpha > 0.02f) {
            val modeShape = when (profile) {
                ExperienceProfile.STUDENT -> RoundedCornerShape(28.dp)
                ExperienceProfile.PERSONAL -> RoundedCornerShape(20.dp)
                ExperienceProfile.PROFESSIONAL -> RoundedCornerShape(12.dp)
            }
            Surface(
                shape = modeShape,
                color = extra.elevated.copy(alpha = (0.95f * badgeAlpha).coerceIn(0f, 1f)),
                border = BorderStroke(1.5.dp, accent.copy(alpha = (0.65f * badgeAlpha).coerceIn(0f, 1f))),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .scale(badgeScale)
                    .padding(horizontal = 24.dp)
                    .testTag("profile_transition_identity_badge"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(if (profile == ExperienceProfile.STUDENT) CircleShape else RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(listOf(accent.copy(alpha = 0.28f), accent2.copy(alpha = 0.22f))),
                            )
                            .border(1.dp, accent.copy(alpha = 0.55f), if (profile == ExperienceProfile.STUDENT) CircleShape else RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(cfg.iconRes),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        HisabText(
                            text = "${strings.modeSwitchingToLabel} ${cfg.title(strings)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.textPrimary.copy(alpha = badgeAlpha),
                            fontWeight = FontWeight.Bold,
                        )
                        HisabText(
                            text = strings.modeDataSafeNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary.copy(alpha = badgeAlpha),
                        )
                    }
                }
            }
        }
    }
}

private fun quickActionLabel(id: HomeQuickActionId, s: HisabStrings): String = when (id) {
    HomeQuickActionId.EXPENSE -> s.quickExpense
    HomeQuickActionId.INCOME -> s.quickIncome
    HomeQuickActionId.TRANSFER -> s.quickTransfer
    HomeQuickActionId.SCAN_RECEIPT -> s.quickScan
    HomeQuickActionId.VOICE -> s.quickVoice
    HomeQuickActionId.BUDGETS -> s.tabBudgets
    HomeQuickActionId.GOALS -> s.tabGoals
    HomeQuickActionId.DUES -> s.tabDebts
}

private fun widgetLabel(id: HomeWidgetId, s: HisabStrings): String = when (id) {
    HomeWidgetId.HERO_BALANCE -> s.profileWidgetHero
    HomeWidgetId.EDUCATION_FOCUS -> s.profileWidgetEducation
    HomeWidgetId.SAVINGS_GOALS -> s.profileWidgetGoals
    HomeWidgetId.ACCOUNTS_CAROUSEL -> s.profileWidgetAccounts
    HomeWidgetId.DUES_AND_UPCOMING -> s.profileWidgetDues
    HomeWidgetId.SPENDING_CHART -> s.profileWidgetChart
    HomeWidgetId.SMART_INSIGHT -> s.profileWidgetInsights
    HomeWidgetId.RECENT_TRANSACTIONS -> s.profileWidgetRecent
    HomeWidgetId.QUICK_ACTIONS -> s.profilePreviewActionsLabel
    HomeWidgetId.PROFILE_TIP -> s.profileWidgetInsights
    HomeWidgetId.ALL_TOOLS_SHORTCUT -> s.profileAllToolsTitle
}
