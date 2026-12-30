package com.zakiahasan.hisab.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.core.ExperienceProfile

enum class ModeEmptyStateStyle {
    BUBBLY_CIRCLE,
    BALANCED_ROUNDED,
    EXECUTIVE_FRAMED,
}

/**
 * Complete visual, typographic, spatial, chart, empty-state, and motion identity
 * for each of the three Hisab Experience Modes (Student, Personal, Professional).
 *
 * All three modes share the exact same financial engine and data layer; this token system
 * transforms presentation, density, atmosphere, and interaction feel app-wide.
 */
@Immutable
data class HisabModeDesignSystem(
    val profile: ExperienceProfile,
    val cardRadius: Dp,
    val heroRadius: Dp,
    val controlRadius: Dp,
    val cardPadding: Dp,
    val sectionGap: Dp,
    val itemSpacing: Dp,
    val borderWidth: Dp,
    val elevatedShadowDp: Dp,
    val showTopAccentStripe: Boolean,
    val showSubtleGridOverlay: Boolean,
    val showBubblyCornerOrbs: Boolean,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val darkHeroStart: Color,
    val darkHeroMid: Color,
    val darkHeroEnd: Color,
    val lightHeroStart: Color,
    val lightHeroMid: Color,
    val lightHeroEnd: Color,
    val darkSurfaceTint: Color,
    val lightSurfaceTint: Color,
    val chartBarCornerRadiusDp: Float,
    val chartLineStrokeDp: Float,
    val headingScale: Float,
    val bodyScale: Float,
    val motionDurationMultiplier: Float,
    val pressScaleCard: Float,
    val springDamping: Float,
    val springStiffness: Float,
    val shimmerDurationMs: Int,
    val emptyStateStyle: ModeEmptyStateStyle,
    @param:DrawableRes val emptyStateIllustrationRes: Int,
) {
    fun heroStart(isDark: Boolean): Color = if (isDark) darkHeroStart else lightHeroStart
    fun heroMid(isDark: Boolean): Color = if (isDark) darkHeroMid else lightHeroMid
    fun heroEnd(isDark: Boolean): Color = if (isDark) darkHeroEnd else lightHeroEnd
    fun surfaceTint(isDark: Boolean): Color = if (isDark) darkSurfaceTint else lightSurfaceTint

    fun <T> modeTween(baseMs: Int, reduced: Boolean): TweenSpec<T> =
        tween(
            durationMillis = if (reduced) 0 else (baseMs * motionDurationMultiplier).toInt().coerceAtLeast(80),
            easing = HisabMotion.StandardEasing,
        )

    fun modeSpring(reduced: Boolean): SpringSpec<Float> =
        if (reduced) spring(stiffness = 10_000f)
        else spring(dampingRatio = springDamping, stiffness = springStiffness)
}

object HisabModeDesignSystems {
    val student = HisabModeDesignSystem(
        profile = ExperienceProfile.STUDENT,
        cardRadius = 24.dp,
        heroRadius = 26.dp,
        controlRadius = 16.dp,
        cardPadding = 20.dp,
        sectionGap = 22.dp,
        itemSpacing = 12.dp,
        borderWidth = 1.dp,
        elevatedShadowDp = 2.dp,
        showTopAccentStripe = false,
        showSubtleGridOverlay = false,
        showBubblyCornerOrbs = true,
        primaryAccent = Color(0xFF2B7A78),
        secondaryAccent = Color(0xFF318765),
        darkHeroStart = Color(0xFF163839),
        darkHeroMid = Color(0xFF102829),
        darkHeroEnd = Color(0xFF0B1C1D),
        lightHeroStart = Color(0xFF1E5654),
        lightHeroMid = Color(0xFF164341),
        lightHeroEnd = Color(0xFF103130),
        darkSurfaceTint = Color(0x1438B2AC),
        lightSurfaceTint = Color(0x0C2B7A78),
        chartBarCornerRadiusDp = 10f,
        chartLineStrokeDp = 3.2f,
        headingScale = 1.03f,
        bodyScale = 1.01f,
        motionDurationMultiplier = 1.05f,
        pressScaleCard = 0.968f,
        springDamping = 0.68f,
        springStiffness = 360f,
        shimmerDurationMs = 1050,
        emptyStateStyle = ModeEmptyStateStyle.BUBBLY_CIRCLE,
        emptyStateIllustrationRes = R.drawable.img_profile_student_1798395737776,
    )

    val personal = HisabModeDesignSystem(
        profile = ExperienceProfile.PERSONAL,
        cardRadius = 22.dp,
        heroRadius = 24.dp,
        controlRadius = 14.dp,
        cardPadding = 18.dp,
        sectionGap = 20.dp,
        itemSpacing = 10.dp,
        borderWidth = 1.dp,
        elevatedShadowDp = 2.dp,
        showTopAccentStripe = false,
        showSubtleGridOverlay = false,
        showBubblyCornerOrbs = false,
        primaryAccent = Color(0xFF2D5A45),
        secondaryAccent = Color(0xFF607D69),
        darkHeroStart = Color(0xFF1D3B2D),
        darkHeroMid = Color(0xFF152920),
        darkHeroEnd = Color(0xFF0E1A14),
        lightHeroStart = Color(0xFF234737),
        lightHeroMid = Color(0xFF193529),
        lightHeroEnd = Color(0xFF11231B),
        darkSurfaceTint = Color(0x0F529975),
        lightSurfaceTint = Color(0x0A607D69),
        chartBarCornerRadiusDp = 7f,
        chartLineStrokeDp = 2.8f,
        headingScale = 1.0f,
        bodyScale = 1.0f,
        motionDurationMultiplier = 1.0f,
        pressScaleCard = 0.976f,
        springDamping = 0.80f,
        springStiffness = 390f,
        shimmerDurationMs = 900,
        emptyStateStyle = ModeEmptyStateStyle.BALANCED_ROUNDED,
        emptyStateIllustrationRes = R.drawable.img_profile_personal_1798395739134,
    )

    val professional = HisabModeDesignSystem(
        profile = ExperienceProfile.PROFESSIONAL,
        cardRadius = 16.dp,
        heroRadius = 20.dp,
        controlRadius = 10.dp,
        cardPadding = 16.dp,
        sectionGap = 16.dp,
        itemSpacing = 8.dp,
        borderWidth = 1.dp,
        elevatedShadowDp = 1.dp,
        showTopAccentStripe = true,
        showSubtleGridOverlay = true,
        showBubblyCornerOrbs = false,
        primaryAccent = Color(0xFF2F455C),
        secondaryAccent = Color(0xFF8C6D3F),
        darkHeroStart = Color(0xFF192736),
        darkHeroMid = Color(0xFF121C27),
        darkHeroEnd = Color(0xFF0B1118),
        lightHeroStart = Color(0xFF24374A),
        lightHeroMid = Color(0xFF1B2A38),
        lightHeroEnd = Color(0xFF121D27),
        darkSurfaceTint = Color(0x105D7E9E),
        lightSurfaceTint = Color(0x082F455C),
        chartBarCornerRadiusDp = 4f,
        chartLineStrokeDp = 2.4f,
        headingScale = 0.96f,
        bodyScale = 0.97f,
        motionDurationMultiplier = 0.85f,
        pressScaleCard = 0.985f,
        springDamping = 0.90f,
        springStiffness = 460f,
        shimmerDurationMs = 700,
        emptyStateStyle = ModeEmptyStateStyle.EXECUTIVE_FRAMED,
        emptyStateIllustrationRes = R.drawable.img_profile_professional_1798395738476,
    )

    fun forProfile(profile: ExperienceProfile): HisabModeDesignSystem = when (profile) {
        ExperienceProfile.STUDENT -> student
        ExperienceProfile.PROFESSIONAL -> professional
        ExperienceProfile.PERSONAL -> personal
    }
}

val LocalHisabModeDesignSystem = staticCompositionLocalOf { HisabModeDesignSystems.personal }
