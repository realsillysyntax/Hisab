package com.example.ui.theme

import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

enum class AccentPreset(val key: String) {
    ELECTRIC("electric"),
    INDIGO("indigo"),
    CYAN_TEAL("teal"),
    EMERALD("emerald"),
}

enum class ThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system"),
}

/**
 * Consistent 8dp-grid spacing & elevation tokens for Hisab-হিসাব.
 */
object HisabSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val screenHorizontal = 20.dp
    val sectionGap = 20.dp
}

/**
 * Centralized fintech motion design system for Hisab-হিসাব.
 * Calibrated durations, natural easing curves, and restrained springs.
 */
object HisabMotion {
    // Core duration tiers
    const val FAST_MS = 130
    const val SMALL_STATE_MS = 180
    const val NAV_MS = 210
    const val ENTRANCE_MS = 300
    const val SHEET_MS = 320
    const val CHART_MS = 600

    // Compatibility aliases
    const val MICRO_MS = FAST_MS
    const val STANDARD_MS = NAV_MS
    const val EMPHASIZED_MS = ENTRANCE_MS

    // Subtle press scale factors (natural tactile response without bounce)
    const val PRESS_SCALE_BUTTON = 0.97f
    const val PRESS_SCALE_CARD = 0.985f
    const val PRESS_SCALE_FAB = 0.92f

    // Easing curves
    val EnterEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val ExitEasing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val StandardEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val ChartEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

    // Restrained spring specs
    val SubtleSpring: SpringSpec<Float> = spring(dampingRatio = 0.85f, stiffness = 450f)
    val StateSpring: SpringSpec<Float> = spring(dampingRatio = 0.88f, stiffness = 360f)

    fun duration(ms: Int, reduced: Boolean): Int = if (reduced) 0 else ms

    fun <T> fastTween(reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(FAST_MS, reduced), easing = StandardEasing)

    fun <T> smallStateTween(reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(SMALL_STATE_MS, reduced), easing = StandardEasing)

    fun <T> navTween(reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(NAV_MS, reduced), easing = StandardEasing)

    fun <T> enterTween(ms: Int = ENTRANCE_MS, reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(ms, reduced), easing = EnterEasing)

    fun <T> exitTween(ms: Int = FAST_MS, reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(ms, reduced), easing = ExitEasing)

    fun <T> chartTween(reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(CHART_MS, reduced), easing = ChartEasing)

    fun expandableEnter(reduced: Boolean): EnterTransition =
        if (reduced) EnterTransition.None
        else fadeIn(enterTween(SMALL_STATE_MS, reduced = false)) +
            expandVertically(tween(durationMillis = SMALL_STATE_MS, easing = EnterEasing)) { it / 4 }

    fun expandableExit(reduced: Boolean): ExitTransition =
        if (reduced) ExitTransition.None
        else fadeOut(exitTween(FAST_MS, reduced = false)) +
            shrinkVertically(tween(durationMillis = FAST_MS, easing = ExitEasing)) { 0 }

    fun tabCrossfade(reduced: Boolean): ContentTransform {
        val enterDur = duration(NAV_MS, reduced)
        val exitDur = duration(FAST_MS, reduced)
        return fadeIn(tween(enterDur, easing = EnterEasing)) togetherWith
            fadeOut(tween(exitDur, easing = ExitEasing))
    }

    fun <T> stateSpringOrSnap(reduced: Boolean): SpringSpec<T> =
        if (reduced) spring(stiffness = 10_000f) else spring(dampingRatio = 0.88f, stiffness = 360f)

    fun intSizeTween(reduced: Boolean): TweenSpec<IntSize> =
        tween(durationMillis = duration(SMALL_STATE_MS, reduced), easing = StandardEasing)
}

@Immutable
data class HisabExtraColors(
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val subtleSurface: Color,
    val primary: Color,
    val primarySoft: Color,
    val income: Color,
    val incomeSoft: Color,
    val expense: Color,
    val expenseSoft: Color,
    val transfer: Color,
    val transferSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val isDark: Boolean,
)

private fun buildDarkExtra(accent: AccentPreset): HisabExtraColors {
    val primary = when (accent) {
        AccentPreset.ELECTRIC, AccentPreset.INDIGO -> DarkPrimary
        AccentPreset.CYAN_TEAL -> TealAccentDark
        AccentPreset.EMERALD -> EmeraldAccentDark
    }
    return HisabExtraColors(
        background = DarkBackground,
        surface = DarkSurface,
        elevated = DarkElevated,
        subtleSurface = DarkSubtleSurface,
        primary = primary,
        primarySoft = DarkPrimarySoft,
        income = DarkIncome,
        incomeSoft = DarkIncomeSoft,
        expense = DarkExpense,
        expenseSoft = DarkExpenseSoft,
        transfer = TealAccentDark,
        transferSoft = Color(0xFF132D3F),
        warning = DarkWarning,
        warningSoft = DarkWarningSoft,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        border = DarkBorder,
        isDark = true,
    )
}

private fun buildLightExtra(accent: AccentPreset): HisabExtraColors {
    val primary = when (accent) {
        AccentPreset.ELECTRIC, AccentPreset.INDIGO -> LightPrimary
        AccentPreset.CYAN_TEAL -> TealAccentLight
        AccentPreset.EMERALD -> EmeraldAccentLight
    }
    return HisabExtraColors(
        background = LightBackground,
        surface = LightSurface,
        elevated = LightElevated,
        subtleSurface = LightSubtleSurface,
        primary = primary,
        primarySoft = LightPrimarySoft,
        income = LightIncome,
        incomeSoft = LightIncomeSoft,
        expense = LightExpense,
        expenseSoft = LightExpenseSoft,
        transfer = TealAccentLight,
        transferSoft = Color(0xFFE3F5FA),
        warning = LightWarning,
        warningSoft = LightWarningSoft,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary,
        border = LightBorder,
        isDark = false,
    )
}

val LocalHisabExtraColors = staticCompositionLocalOf { buildDarkExtra(AccentPreset.ELECTRIC) }
val LocalReducedMotion = staticCompositionLocalOf { false }

private val HisabShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private fun buildDarkFintechScheme(accent: AccentPreset): ColorScheme {
    val extra = buildDarkExtra(accent)
    return darkColorScheme(
        primary = extra.primary,
        onPrimary = Color(0xFF0A0F24),
        primaryContainer = extra.primarySoft,
        onPrimaryContainer = DarkTextPrimary,
        secondary = extra.transfer,
        onSecondary = DarkBackground,
        secondaryContainer = extra.transferSoft,
        onSecondaryContainer = DarkTextPrimary,
        tertiary = extra.income,
        onTertiary = DarkBackground,
        tertiaryContainer = extra.incomeSoft,
        onTertiaryContainer = Color(0xFFD5F9ED),
        background = extra.background,
        onBackground = extra.textPrimary,
        surface = extra.surface,
        onSurface = extra.textPrimary,
        surfaceVariant = extra.elevated,
        onSurfaceVariant = extra.textSecondary,
        surfaceContainerLowest = Color(0xFF080C18),
        surfaceContainerLow = extra.surface,
        surfaceContainer = extra.surface,
        surfaceContainerHigh = extra.elevated,
        surfaceContainerHighest = Color(0xFF233250),
        outline = extra.border,
        outlineVariant = extra.border.copy(alpha = 0.6f),
        error = extra.expense,
        onError = Color(0xFF2E0B0A),
        errorContainer = extra.expenseSoft,
        onErrorContainer = Color(0xFFFFDAD6),
    )
}

private fun buildLightFintechScheme(accent: AccentPreset): ColorScheme {
    val extra = buildLightExtra(accent)
    return lightColorScheme(
        primary = extra.primary,
        onPrimary = Color.White,
        primaryContainer = extra.primarySoft,
        onPrimaryContainer = LightTextPrimary,
        secondary = extra.transfer,
        onSecondary = Color.White,
        secondaryContainer = extra.transferSoft,
        onSecondaryContainer = LightTextPrimary,
        tertiary = extra.income,
        onTertiary = Color.White,
        tertiaryContainer = extra.incomeSoft,
        onTertiaryContainer = Color(0xFF0A3A2B),
        background = extra.background,
        onBackground = extra.textPrimary,
        surface = extra.surface,
        onSurface = extra.textPrimary,
        surfaceVariant = extra.subtleSurface,
        onSurfaceVariant = extra.textSecondary,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF9FAFD),
        surfaceContainer = extra.surface,
        surfaceContainerHigh = extra.subtleSurface,
        surfaceContainerHighest = Color(0xFFE7EAF2),
        outline = extra.border,
        outlineVariant = extra.border,
        error = extra.expense,
        onError = Color.White,
        errorContainer = extra.expenseSoft,
        onErrorContainer = Color(0xFF4F130F),
    )
}

@Composable
fun HisabTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.ELECTRIC,
    isBangla: Boolean = false,
    userReducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val systemReducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
    val reducedMotion = systemReducedMotion || userReducedMotion

    val colorScheme = if (useDark) buildDarkFintechScheme(accentPreset) else buildLightFintechScheme(accentPreset)
    val extraColors = if (useDark) buildDarkExtra(accentPreset) else buildLightExtra(accentPreset)
    val typography = buildHisabTypography(isBangla = isBangla)

    CompositionLocalProvider(
        LocalHisabExtraColors provides extraColors,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = HisabShapes,
            content = content,
        )
    }
}
