package com.zakiahasan.hisab.ui.theme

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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
 * Consistent 8dp-grid spacing & geometry tokens for Hisab-হিসাব.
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
    val cardRadius = 22.dp
    val heroRadius = 24.dp
    val controlRadius = 14.dp
}

/**
 * Centralized fintech motion design system (Variance 7/10 · Motion 7/10 · Density 7/10).
 * Calibrated durations, natural deceleration curves, restrained springs, and full Reduced Motion support.
 */
object HisabMotion {
    // Core duration tiers (snappy fintech feel at upper edge of approved bands)
    const val FAST_MS = 160
    const val SMALL_STATE_MS = 200
    const val NAV_MS = 240
    const val ENTRANCE_MS = 350
    const val SHEET_MS = 350
    const val CHART_MS = 680
    const val NUMBER_TICK_MS = 280
    const val TOGGLE_SQUASH_MS = 200
    const val PILL_GLIDE_MS = 260
    const val MENU_MS = 230
    const val SKELETON_HANDOFF_MS = 280
    const val HEART_BURST_MS = 460
    const val HOLD_CONFIRM_MS = 1100
    const val STAGGER_STEP_MS = 60
    const val MAX_STAGGER_ITEMS = 6

    // Compatibility aliases
    const val MICRO_MS = FAST_MS
    const val STANDARD_MS = NAV_MS
    const val EMPHASIZED_MS = ENTRANCE_MS

    // Crisp tactile press scale factors (responsive without cartoonish bounce)
    const val PRESS_SCALE_BUTTON = 0.955f
    const val PRESS_SCALE_CARD = 0.972f
    const val PRESS_SCALE_FAB = 0.89f
    const val TILT_MAX_DEGREES = 6.0f

    // Calibrated Bezier easing curves
    val EnterEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val ExitEasing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val StandardEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val ChartEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

    // Restrained spring specs
    val SubtleSpring: SpringSpec<Float> = spring(dampingRatio = 0.80f, stiffness = 420f)
    val StateSpring: SpringSpec<Float> = spring(dampingRatio = 0.82f, stiffness = 340f)
    val InteractiveSpring: SpringSpec<Float> = spring(dampingRatio = 0.76f, stiffness = 380f)
    val BouncySpring: SpringSpec<Float> = spring(dampingRatio = 0.60f, stiffness = 380f)
    val PillSpring: SpringSpec<Float> = spring(dampingRatio = 0.74f, stiffness = 380f)
    val SquashSpring: SpringSpec<Float> = spring(dampingRatio = 0.54f, stiffness = 420f)
    val TiltSpring: SpringSpec<Float> = spring(dampingRatio = 0.72f, stiffness = 240f)
    val SheetSpring: SpringSpec<Float> = spring(dampingRatio = 0.84f, stiffness = 320f)

    fun duration(ms: Int, reduced: Boolean): Int = if (reduced) 0 else ms

    fun staggerDelayMs(index: Int, reduced: Boolean): Int =
        if (reduced) 0 else index.coerceIn(0, MAX_STAGGER_ITEMS) * STAGGER_STEP_MS

    fun <T> fastTween(reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(FAST_MS, reduced), easing = StandardEasing)

    fun <T> smallStateTween(reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(SMALL_STATE_MS, reduced), easing = StandardEasing)

    fun <T> pillTween(reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(PILL_GLIDE_MS, reduced), easing = StandardEasing)

    fun <T> navTween(reduced: Boolean): TweenSpec<T> =
        tween(durationMillis = duration(NAV_MS, reduced), easing = StandardEasing)

    fun <T> enterTween(ms: Int = ENTRANCE_MS, reduced: Boolean, delayMs: Int = 0): TweenSpec<T> =
        tween(durationMillis = duration(ms, reduced), delayMillis = if (reduced) 0 else delayMs, easing = EnterEasing)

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

    fun heroEntrance(reduced: Boolean): EnterTransition =
        if (reduced) EnterTransition.None
        else fadeIn(enterTween(ENTRANCE_MS, reduced = false)) +
            scaleIn(initialScale = 0.97f, animationSpec = enterTween(ENTRANCE_MS, reduced = false)) +
            slideInVertically(enterTween(ENTRANCE_MS, reduced = false)) { it / 12 }

    fun sheetEnter(reduced: Boolean): EnterTransition =
        if (reduced) EnterTransition.None
        else fadeIn(enterTween(SHEET_MS, reduced = false)) +
            slideInVertically(enterTween(SHEET_MS, reduced = false)) { it / 6 }

    fun sheetExit(reduced: Boolean): ExitTransition =
        if (reduced) ExitTransition.None
        else fadeOut(exitTween(SMALL_STATE_MS, reduced = false)) +
            slideOutVertically(exitTween(SMALL_STATE_MS, reduced = false)) { it / 8 }

    fun originMenuEnter(origin: androidx.compose.ui.graphics.TransformOrigin, reduced: Boolean): EnterTransition =
        if (reduced) EnterTransition.None
        else fadeIn(tween(MENU_MS, easing = EnterEasing)) +
            scaleIn(
                initialScale = 0.86f,
                transformOrigin = origin,
                animationSpec = tween(MENU_MS, easing = EnterEasing),
            )

    fun originMenuExit(origin: androidx.compose.ui.graphics.TransformOrigin, reduced: Boolean): ExitTransition =
        if (reduced) ExitTransition.None
        else fadeOut(tween(FAST_MS, easing = ExitEasing)) +
            scaleOut(
                targetScale = 0.90f,
                transformOrigin = origin,
                animationSpec = tween(FAST_MS, easing = ExitEasing),
            )

    fun skeletonHandoffTransition(reduced: Boolean): ContentTransform {
        val dur = duration(SKELETON_HANDOFF_MS, reduced)
        val exitDur = duration(FAST_MS, reduced)
        return fadeIn(tween(dur, easing = EnterEasing)) togetherWith
            fadeOut(tween(exitDur, easing = ExitEasing))
    }

    fun tabCrossfade(reduced: Boolean): ContentTransform {
        val enterDur = duration(NAV_MS, reduced)
        val exitDur = duration(FAST_MS, reduced)
        return fadeIn(tween(enterDur, easing = EnterEasing)) togetherWith
            fadeOut(tween(exitDur, easing = ExitEasing))
    }

    fun tabDirectionalTransition(forward: Boolean, reduced: Boolean): ContentTransform {
        if (reduced) {
            return fadeIn(tween(0)) togetherWith fadeOut(tween(0))
        }
        val sign = if (forward) 1 else -1
        return (fadeIn(enterTween(NAV_MS, reduced = false)) +
            slideInHorizontally(enterTween(NAV_MS, reduced = false)) { width -> sign * (width / 7) }) togetherWith
            (fadeOut(exitTween(FAST_MS, reduced = false)) +
                slideOutHorizontally(exitTween(FAST_MS, reduced = false)) { width -> -sign * (width / 9) })
    }

    fun rootStageTransition(reduced: Boolean): ContentTransform {
        if (reduced) {
            return fadeIn(tween(0)) togetherWith fadeOut(tween(0))
        }
        return (fadeIn(enterTween(ENTRANCE_MS, reduced = false)) +
            scaleIn(initialScale = 0.96f, animationSpec = enterTween(ENTRANCE_MS, reduced = false))) togetherWith
            (fadeOut(exitTween(SMALL_STATE_MS, reduced = false)) +
                scaleOut(targetScale = 1.02f, animationSpec = exitTween(SMALL_STATE_MS, reduced = false)))
    }

    fun popConfirmEnter(reduced: Boolean): EnterTransition =
        if (reduced) EnterTransition.None
        else fadeIn(fastTween(reduced = false)) +
            scaleIn(initialScale = 0.84f, animationSpec = BouncySpring)

    fun numberTickTransition(reduced: Boolean): ContentTransform {
        if (reduced) {
            return fadeIn(tween(0)) togetherWith fadeOut(tween(0))
        }
        return (fadeIn(tween(NUMBER_TICK_MS, easing = EnterEasing)) +
            slideInVertically(tween(NUMBER_TICK_MS, easing = EnterEasing)) { it / 4 }) togetherWith
            (fadeOut(tween(FAST_MS, easing = ExitEasing)) +
                slideOutVertically(tween(FAST_MS, easing = ExitEasing)) { -it / 5 })
    }

    fun <T> stateSpringOrSnap(reduced: Boolean): SpringSpec<T> =
        if (reduced) spring(stiffness = 10_000f) else spring(dampingRatio = 0.86f, stiffness = 360f)

    fun <T> pillSpringOrSnap(reduced: Boolean): SpringSpec<T> =
        if (reduced) spring(stiffness = 10_000f) else spring(dampingRatio = 0.82f, stiffness = 420f)

    fun bouncySpringOrSnap(reduced: Boolean): SpringSpec<Float> =
        if (reduced) spring(stiffness = 10_000f) else BouncySpring

    fun intSizeTween(reduced: Boolean): TweenSpec<IntSize> =
        tween(durationMillis = duration(SMALL_STATE_MS, reduced), easing = StandardEasing)
}

@Immutable
data class HisabExtraColors(
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val subtleSurface: Color,
    val glassSurface: Color,
    val glassElevated: Color,
    val brandPrimary: Color,
    val primary: Color,
    val secondary: Color,
    val primarySoft: Color,
    val accent: Color,
    val income: Color,
    val incomeSoft: Color,
    val expense: Color,
    val expenseSoft: Color,
    val transfer: Color,
    val transferSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val info: Color,
    val infoSoft: Color,
    val destructive: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val glassBorder: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val isDark: Boolean,
)

private fun buildDarkExtra(accent: AccentPreset): HisabExtraColors {
    val (brandPrimary, interactivePrimary, secondary, primarySoft, heroStart) = when (accent) {
        AccentPreset.ELECTRIC, AccentPreset.INDIGO -> Quint(
            DarkPrimary,
            DarkInteractive,
            DarkSecondary,
            DarkPrimarySoft,
            DarkHeroStart,
        )
        AccentPreset.CYAN_TEAL -> Quint(
            TealBrandDark,
            TealAccentDark,
            TealAccentDark,
            Color(0x2E22D3EE),
            Color(0xFF0E4A64),
        )
        AccentPreset.EMERALD -> Quint(
            EmeraldBrandDark,
            EmeraldAccentDark,
            EmeraldAccentDark,
            Color(0x2E10B981),
            Color(0xFF064E3B),
        )
    }
    return HisabExtraColors(
        background = DarkBackground,
        surface = DarkSurface,
        elevated = DarkElevated,
        subtleSurface = DarkSubtleSurface,
        glassSurface = DarkGlassSurface,
        glassElevated = DarkGlassElevated,
        brandPrimary = brandPrimary,
        primary = interactivePrimary,
        secondary = secondary,
        primarySoft = primarySoft,
        accent = DarkAccent,
        income = DarkIncome,
        incomeSoft = DarkIncomeSoft,
        expense = DarkExpense,
        expenseSoft = DarkExpenseSoft,
        transfer = DarkTransfer,
        transferSoft = DarkTransferSoft,
        warning = DarkWarning,
        warningSoft = DarkWarningSoft,
        info = DarkInfo,
        infoSoft = DarkInfoSoft,
        destructive = DarkDestructive,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        border = DarkBorder,
        glassBorder = DarkGlassBorder,
        heroStart = heroStart,
        heroMid = DarkHeroMid,
        heroEnd = DarkHeroEnd,
        isDark = true,
    )
}

private fun buildLightExtra(accent: AccentPreset): HisabExtraColors {
    val (brandPrimary, interactivePrimary, secondary, primarySoft, heroStart) = when (accent) {
        AccentPreset.ELECTRIC, AccentPreset.INDIGO -> Quint(
            LightPrimary,
            LightInteractive,
            LightSecondary,
            LightPrimarySoft,
            LightHeroStart,
        )
        AccentPreset.CYAN_TEAL -> Quint(
            TealAccentLight,
            TealAccentLight,
            Color(0xFF0891B2),
            Color(0xFFCFFAFE),
            Color(0xFF0E7490),
        )
        AccentPreset.EMERALD -> Quint(
            EmeraldAccentLight,
            EmeraldAccentLight,
            Color(0xFF059669),
            Color(0xFFD1FAE5),
            Color(0xFF065F46),
        )
    }
    return HisabExtraColors(
        background = LightBackground,
        surface = LightSurface,
        elevated = LightElevated,
        subtleSurface = LightSubtleSurface,
        glassSurface = LightGlassSurface,
        glassElevated = LightGlassElevated,
        brandPrimary = brandPrimary,
        primary = interactivePrimary,
        secondary = secondary,
        primarySoft = primarySoft,
        accent = LightAccent,
        income = LightIncome,
        incomeSoft = LightIncomeSoft,
        expense = LightExpense,
        expenseSoft = LightExpenseSoft,
        transfer = LightTransfer,
        transferSoft = LightTransferSoft,
        warning = LightWarning,
        warningSoft = LightWarningSoft,
        info = LightInfo,
        infoSoft = LightInfoSoft,
        destructive = LightDestructive,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary,
        border = LightBorder,
        glassBorder = LightGlassBorder,
        heroStart = heroStart,
        heroMid = LightHeroMid,
        heroEnd = LightHeroEnd,
        isDark = false,
    )
}

private data class Quint<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

val LocalHisabExtraColors = staticCompositionLocalOf { buildDarkExtra(AccentPreset.ELECTRIC) }
val LocalReducedMotion = staticCompositionLocalOf { false }
val LocalHisabThemeId = staticCompositionLocalOf { HisabThemeId.HISAB_DEFAULT }
val LocalHisabThemeSpec = staticCompositionLocalOf { HisabThemeCatalog.defaultThemeSpec }
val LocalHisabFontPair = staticCompositionLocalOf { HisabFontLibrary.defaultPair }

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
        primary = extra.brandPrimary,
        onPrimary = Color.White,
        primaryContainer = extra.primarySoft,
        onPrimaryContainer = DarkTextPrimary,
        secondary = extra.secondary,
        onSecondary = Color.White,
        secondaryContainer = extra.transferSoft,
        onSecondaryContainer = DarkTextPrimary,
        tertiary = extra.accent,
        onTertiary = Color.White,
        tertiaryContainer = extra.incomeSoft,
        onTertiaryContainer = Color(0xFFD1FAE5),
        background = extra.background,
        onBackground = extra.textPrimary,
        surface = extra.surface,
        onSurface = extra.textPrimary,
        surfaceVariant = extra.elevated,
        onSurfaceVariant = extra.textSecondary,
        surfaceContainerLowest = Color(0xFF080D0A),
        surfaceContainerLow = extra.subtleSurface,
        surfaceContainer = extra.surface,
        surfaceContainerHigh = extra.elevated,
        surfaceContainerHighest = Color(0xFF23322A),
        outline = extra.border,
        outlineVariant = extra.glassBorder,
        error = extra.destructive,
        onError = Color.White,
        errorContainer = extra.expenseSoft,
        onErrorContainer = Color(0xFFFEE2E2),
    )
}

private fun buildLightFintechScheme(accent: AccentPreset): ColorScheme {
    val extra = buildLightExtra(accent)
    return lightColorScheme(
        primary = extra.brandPrimary,
        onPrimary = Color.White,
        primaryContainer = extra.primarySoft,
        onPrimaryContainer = LightTextPrimary,
        secondary = extra.secondary,
        onSecondary = Color.White,
        secondaryContainer = extra.transferSoft,
        onSecondaryContainer = LightTextPrimary,
        tertiary = extra.accent,
        onTertiary = Color.White,
        tertiaryContainer = extra.incomeSoft,
        onTertiaryContainer = Color(0xFF143A29),
        background = extra.background,
        onBackground = extra.textPrimary,
        surface = extra.surface,
        onSurface = extra.textPrimary,
        surfaceVariant = extra.subtleSurface,
        onSurfaceVariant = extra.textSecondary,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = LightBackground,
        surfaceContainer = extra.surface,
        surfaceContainerHigh = extra.subtleSurface,
        surfaceContainerHighest = LightBorder,
        outline = extra.border,
        outlineVariant = extra.glassBorder,
        error = extra.destructive,
        onError = Color.White,
        errorContainer = extra.expenseSoft,
        onErrorContainer = Color(0xFF7F1D1D),
    )
}

@Composable
fun HisabTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.ELECTRIC,
    themeId: HisabThemeId = HisabThemeId.HISAB_DEFAULT,
    fontId: HisabFontId = HisabFontId.DEFAULT_CLASSIC,
    isBangla: Boolean = false,
    userReducedMotion: Boolean = false,
    experienceProfile: com.zakiahasan.hisab.core.ExperienceProfile = com.zakiahasan.hisab.core.ExperienceProfile.PERSONAL,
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

    val themeSpec = remember(themeId) { HisabThemeCatalog.specFor(themeId) }
    val fontPair = remember(fontId) { HisabFontLibrary.pairFor(fontId) }
    val modeDesign = remember(experienceProfile) { HisabModeDesignSystems.forProfile(experienceProfile) }

    val (colorScheme, extraColors) = remember(themeId, useDark, accentPreset, modeDesign) {
        val basePair = if (themeId == HisabThemeId.HISAB_DEFAULT && accentPreset != AccentPreset.ELECTRIC && accentPreset != AccentPreset.INDIGO) {
            val s = if (useDark) buildDarkFintechScheme(accentPreset) else buildLightFintechScheme(accentPreset)
            val e = if (useDark) buildDarkExtra(accentPreset) else buildLightExtra(accentPreset)
            s to e
        } else {
            themeSpec.colorSchemeFor(useDark) to themeSpec.extraFor(useDark)
        }
        if (themeId == HisabThemeId.HISAB_DEFAULT && accentPreset == AccentPreset.ELECTRIC) {
            val tintedExtra = basePair.second.copy(
                heroStart = modeDesign.heroStart(useDark),
                heroMid = modeDesign.heroMid(useDark),
                heroEnd = modeDesign.heroEnd(useDark),
                secondary = modeDesign.secondaryAccent,
            )
            basePair.first to tintedExtra
        } else {
            basePair
        }
    }
    val typography = remember(isBangla, fontPair, modeDesign) {
        val base = buildHisabTypography(isBangla = isBangla, fontPair = fontPair)
        if (modeDesign.headingScale == 1f && modeDesign.bodyScale == 1f) {
            base
        } else {
            base.copy(
                displayLarge = base.displayLarge.copy(fontSize = base.displayLarge.fontSize * modeDesign.headingScale),
                headlineLarge = base.headlineLarge.copy(fontSize = base.headlineLarge.fontSize * modeDesign.headingScale),
                headlineMedium = base.headlineMedium.copy(fontSize = base.headlineMedium.fontSize * modeDesign.headingScale),
                headlineSmall = base.headlineSmall.copy(fontSize = base.headlineSmall.fontSize * modeDesign.headingScale),
                titleLarge = base.titleLarge.copy(fontSize = base.titleLarge.fontSize * modeDesign.headingScale),
                bodyMedium = base.bodyMedium.copy(fontSize = base.bodyMedium.fontSize * modeDesign.bodyScale),
                bodySmall = base.bodySmall.copy(fontSize = base.bodySmall.fontSize * modeDesign.bodyScale),
            )
        }
    }
    val shapes = remember(themeSpec.cardRadius, themeId, modeDesign) {
        val cardR = if (themeId == HisabThemeId.HISAB_DEFAULT) modeDesign.cardRadius else themeSpec.cardRadius
        val ctrlR = if (themeId == HisabThemeId.HISAB_DEFAULT) modeDesign.controlRadius else (cardR - 6.dp).coerceAtLeast(10.dp)
        Shapes(
            extraSmall = RoundedCornerShape((ctrlR - 4.dp).coerceAtLeast(4.dp)),
            small = RoundedCornerShape(ctrlR),
            medium = RoundedCornerShape((cardR - 4.dp).coerceAtLeast(8.dp)),
            large = RoundedCornerShape(cardR),
            extraLarge = RoundedCornerShape(cardR + 4.dp),
        )
    }

    CompositionLocalProvider(
        LocalHisabExtraColors provides extraColors,
        LocalReducedMotion provides reducedMotion,
        LocalHisabThemeId provides themeId,
        LocalHisabThemeSpec provides themeSpec,
        LocalHisabFontPair provides fontPair,
        LocalHisabModeDesignSystem provides modeDesign,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
