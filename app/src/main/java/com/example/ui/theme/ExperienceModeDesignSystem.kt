package com.example.ui.theme
import com.zakiahasan.hisab.R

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
import com.example.core.ExperienceProfile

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
        cardRadius = 26.dp,
        heroRadius = 28.dp,
        controlRadius = 18.dp,
        cardPadding = 20.dp,
        sectionGap = 22.dp,
        itemSpacing = 12.dp,
        borderWidth = 1.dp,
        elevatedShadowDp = 3.dp,
        showTopAccentStripe = false,
        showSubtleGridOverlay = false,
        showBubblyCornerOrbs = true,
        primaryAccent = Color(0xFF38BDF8),
        secondaryAccent = Color(0xFF34D399),
        darkHeroStart = Color(0xFF0A3256),
        darkHeroMid = Color(0xFF0B223C),
        darkHeroEnd = Color(0xFF0A1628),
        lightHeroStart = Color(0xFF0284C7),
        lightHeroMid = Color(0xFF0369A1),
        lightHeroEnd = Color(0xFF0C4A6E),
        darkSurfaceTint = Color(0x1438BDF8),
        lightSurfaceTint = Color(0x0E38BDF8),
        chartBarCornerRadiusDp = 10f,
        chartLineStrokeDp = 3.4f,
        headingScale = 1.04f,
        bodyScale = 1.02f,
        motionDurationMultiplier = 1.08f,
        pressScaleCard = 0.962f,
        springDamping = 0.62f,
        springStiffness = 340f,
        shimmerDurationMs = 1050,
        emptyStateStyle = ModeEmptyStateStyle.BUBBLY_CIRCLE,
        emptyStateIllustrationRes = R.drawable.img_profile_student_1798395737776,
    )

    val personal = HisabModeDesignSystem(
        profile = ExperienceProfile.PERSONAL,
        cardRadius = 20.dp,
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
        primaryAccent = Color(0xFF10B981),
        secondaryAccent = Color(0xFF2DD4BF),
        darkHeroStart = Color(0xFF064035),
        darkHeroMid = Color(0xFF092829),
        darkHeroEnd = Color(0xFF0B1522),
        lightHeroStart = Color(0xFF047857),
        lightHeroMid = Color(0xFF0F766E),
        lightHeroEnd = Color(0xFF115E59),
        darkSurfaceTint = Color(0x0E10B981),
        lightSurfaceTint = Color(0x0A10B981),
        chartBarCornerRadiusDp = 6f,
        chartLineStrokeDp = 2.8f,
        headingScale = 1.0f,
        bodyScale = 1.0f,
        motionDurationMultiplier = 1.0f,
        pressScaleCard = 0.972f,
        springDamping = 0.78f,
        springStiffness = 380f,
        shimmerDurationMs = 900,
        emptyStateStyle = ModeEmptyStateStyle.BALANCED_ROUNDED,
        emptyStateIllustrationRes = R.drawable.img_profile_personal_1798395739134,
    )

    val professional = HisabModeDesignSystem(
        profile = ExperienceProfile.PROFESSIONAL,
        cardRadius = 12.dp,
        heroRadius = 16.dp,
        controlRadius = 8.dp,
        cardPadding = 14.dp,
        sectionGap = 14.dp,
        itemSpacing = 8.dp,
        borderWidth = 1.2.dp,
        elevatedShadowDp = 0.dp,
        showTopAccentStripe = true,
        showSubtleGridOverlay = true,
        showBubblyCornerOrbs = false,
        primaryAccent = Color(0xFF6366F1),
        secondaryAccent = Color(0xFFF59E0B),
        darkHeroStart = Color(0xFF1B1F52),
        darkHeroMid = Color(0xFF111733),
        darkHeroEnd = Color(0xFF090D1A),
        lightHeroStart = Color(0xFF312E81),
        lightHeroMid = Color(0xFF1E1B4B),
        lightHeroEnd = Color(0xFF0F172A),
        darkSurfaceTint = Color(0x106366F1),
        lightSurfaceTint = Color(0x086366F1),
        chartBarCornerRadiusDp = 3f,
        chartLineStrokeDp = 2.2f,
        headingScale = 0.94f,
        bodyScale = 0.95f,
        motionDurationMultiplier = 0.80f,
        pressScaleCard = 0.985f,
        springDamping = 0.92f,
        springStiffness = 480f,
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
