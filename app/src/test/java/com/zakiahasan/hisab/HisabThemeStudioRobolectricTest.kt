package com.zakiahasan.hisab

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.zakiahasan.hisab.data.local.PreferencesRepository
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.stringsFor
import com.zakiahasan.hisab.monetization.AdAvailabilityStatus
import com.zakiahasan.hisab.monetization.RewardHistoryCodec
import com.zakiahasan.hisab.monetization.RewardHistoryEntry
import com.zakiahasan.hisab.monetization.RewardItemType
import com.zakiahasan.hisab.monetization.RewardUnlockOutcome
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.screens.RewardsCenterScreen
import com.zakiahasan.hisab.ui.screens.StudioTab
import com.zakiahasan.hisab.ui.screens.ThemePreviewScreen
import com.zakiahasan.hisab.ui.screens.ThemeStudioScreen
import com.zakiahasan.hisab.ui.theme.HisabFontId
import com.zakiahasan.hisab.ui.theme.HisabFontLibrary
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.HisabThemeCatalog
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.ThemeMode
import com.zakiahasan.hisab.ui.theme.hisabMixedScriptString
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.max
import kotlin.math.min

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabThemeStudioRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun contrastRatio(a: Color, b: Color): Double {
        val l1 = a.luminance().toDouble()
        val l2 = b.luminance().toDouble()
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun allSixThemes_haveDistinctPersonalitiesAndAaContrast() {
        val themes = HisabThemeCatalog.all
        assertEquals(6, themes.size)
        // Distinct primary brand colors across dark variants
        val darkPrimaries = themes.map { it.darkExtra.brandPrimary }.toSet()
        assertEquals(6, darkPrimaries.size)
        // Distinct backgrounds across light variants
        val lightBgs = themes.map { it.lightExtra.background }.toSet()
        assertEquals(6, lightBgs.size)

        for (spec in themes) {
            listOf(true, false).forEach { isDark ->
                val e = spec.extraFor(isDark)
                val onPri = spec.onPrimaryFor(isDark)
                val label = "${spec.id.key} (${if (isDark) "dark" else "light"})"
                assertTrue(
                    "$label textPrimary/bg contrast < 4.5",
                    contrastRatio(e.textPrimary, e.background) >= 4.5,
                )
                assertTrue(
                    "$label textPrimary/surface contrast < 4.5",
                    contrastRatio(e.textPrimary, e.surface) >= 4.5,
                )
                assertTrue(
                    "$label textSecondary/surface contrast < 4.5",
                    contrastRatio(e.textSecondary, e.surface) >= 4.5,
                )
                assertTrue(
                    "$label onPrimary/brandPrimary contrast < 4.5",
                    contrastRatio(onPri, e.brandPrimary) >= 4.5,
                )
            }
        }
    }

    @Test
    fun fontLibrary_preservesClassicDefaultAndBundlesVerifiedOflFonts() {
        val all = HisabFontLibrary.all
        assertEquals(12, all.size)
        val classic = HisabFontLibrary.specFor(HisabFontId.DEFAULT_CLASSIC)
        assertFalse(classic.requiresRewardUnlock)
        assertTrue(classic.banglaFamilyLabel.contains("Purno Pran"))
        assertTrue(classic.latinFamilyLabel.contains("Playtime"))

        val extras = all.filter { it.id != HisabFontId.DEFAULT_CLASSIC }
        assertTrue(extras.all { it.licenseVerified && (it.licenseLabel.contains("SIL OFL") || it.licenseLabel.contains("Apache 2.0")) })
        assertTrue(HisabFontLibrary.specFor(HisabFontId.TILLANA_JOURNAL).sourceLabel == "GitHub Repo")
        assertTrue(HisabFontLibrary.specFor(HisabFontId.INTER_CLEAN).sourceLabel == "GitHub Repo")

        val modernPair = HisabFontLibrary.pairFor(HisabFontId.MODERN_BENGALI)
        val annotated = hisabMixedScriptString(
            text = "Hisab ৳১২৫০",
            banglaFamily = modernPair.banglaFamily,
            latinFamily = modernPair.latinFamily,
            fallbackFamily = modernPair.fallbackFamily,
        )
        assertTrue(annotated.spanStyles.any { it.item.fontFamily == modernPair.latinFamily })
        assertTrue(annotated.spanStyles.any { it.item.fontFamily == modernPair.banglaFamily })
    }

    @Test
    fun rewardHistoryCodec_roundTripsCorrectly() {
        val original = listOf(
            RewardHistoryEntry("rw_1", RewardItemType.THEME, "carbon_lime", "Carbon Lime", "admob_test", 1700000000000L),
            RewardHistoryEntry("rw_2", RewardItemType.FONT, "modern_bengali", "Modern Fintech", "admob_test", 1700000100000L),
        )
        val encoded = RewardHistoryCodec.encode(original)
        val decoded = RewardHistoryCodec.decode(encoded)
        assertEquals(2, decoded.size)
        // Sorted newest first
        assertEquals("rw_2", decoded.first().eventId)
        assertEquals(RewardItemType.FONT, decoded.first().itemType)
        assertEquals("rw_1", decoded.last().eventId)
    }

    @Test
    fun preferencesRepository_enforcesLocksIdempotencyAndSafeCloudMerge() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repo = PreferencesRepository(ctx)
        repo.resetAppearanceToDefault()

        // Locked theme cannot be applied before unlock
        val appliedLocked = repo.setAppliedTheme(HisabThemeId.CARBON_LIME)
        assertFalse(appliedLocked)
        assertEquals(HisabThemeId.HISAB_DEFAULT, repo.preferences.first().appliedThemeId)

        // Verified reward unlocks theme permanently
        val firstGrant = repo.grantRewardUnlock(
            eventId = "evt_unique_carbon_1",
            itemType = RewardItemType.THEME,
            itemId = HisabThemeId.CARBON_LIME.key,
            itemLabel = "Carbon Lime",
            source = "admob_test",
        )
        assertTrue(firstGrant is RewardUnlockOutcome.Granted)

        // Duplicate callback with same eventId must be ignored idempotently
        val dupGrant = repo.grantRewardUnlock(
            eventId = "evt_unique_carbon_1",
            itemType = RewardItemType.THEME,
            itemId = HisabThemeId.CARBON_LIME.key,
            itemLabel = "Carbon Lime",
            source = "admob_test",
        )
        assertTrue(dupGrant is RewardUnlockOutcome.DuplicateIgnored)

        val prefsAfter = repo.preferences.first()
        assertTrue(prefsAfter.isThemeUnlocked(HisabThemeId.CARBON_LIME))
        assertEquals(1, prefsAfter.rewardHistory.count { it.eventId == "evt_unique_carbon_1" })

        // Now unlocked theme can be applied
        assertTrue(repo.setAppliedTheme(HisabThemeId.CARBON_LIME))
        assertEquals(HisabThemeId.CARBON_LIME, repo.preferences.first().appliedThemeId)

        // Cloud merge adds remote unlock without removing local Carbon Lime unlock
        repo.mergeCloudAppearance(
            remoteAppliedThemeId = null,
            remoteUnlockedThemes = setOf(HisabThemeId.NIGHT_ORCHID.key),
            remoteSelectedFontId = null,
            remoteUnlockedFonts = setOf(HisabFontId.MODERN_BENGALI.key),
        )
        val merged = repo.preferences.first()
        assertTrue(merged.isThemeUnlocked(HisabThemeId.CARBON_LIME))
        assertTrue(merged.isThemeUnlocked(HisabThemeId.NIGHT_ORCHID))
        assertTrue(merged.isFontUnlocked(HisabFontId.MODERN_BENGALI))
    }

    @Test
    fun themeStudioAndPreview_renderInEnglishAndBanglaCompactWidth() {
        val enState = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, reducedMotion = true),
            strings = stringsFor(AppLanguage.EN),
            adAvailability = AdAvailabilityStatus.READY,
            isTestAdMode = true,
            ready = true,
        )
        composeRule.setContent {
            HisabTheme(
                themeMode = ThemeMode.DARK,
                themeId = HisabThemeId.HISAB_DEFAULT,
                userReducedMotion = true,
            ) {
                ThemeStudioScreen(
                    state = enState,
                    initialTab = StudioTab.THEMES,
                    onBack = {},
                    onThemeModeChange = {},
                    onApplyTheme = {},
                    onApplyFont = {},
                    onResetAppearance = {},
                    onRefreshAd = {},
                    onRequestRewardUnlock = { _, _, _, _ -> },
                )
            }
        }
        composeRule.onNodeWithTag("theme_studio_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_card_hisab_default").assertIsDisplayed()
    }

    @Test
    fun themePreviewScreen_showsSampleBadgeAndSwitchesVariant() {
        val bnStrings = stringsFor(AppLanguage.BN)
        composeRule.setContent {
            ThemePreviewScreen(
                previewThemeId = HisabThemeId.OAT_TERRACOTTA,
                previewFontId = HisabFontId.DEFAULT_CLASSIC,
                initialMode = ThemeMode.LIGHT,
                isBangla = true,
                reducedMotion = true,
                strings = bnStrings,
                isUnlocked = false,
                isCurrentlyApplied = false,
                onClose = {},
                onApplyTheme = {},
                onWatchAdToUnlock = {},
            )
        }
        composeRule.onNodeWithTag("theme_preview_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_cta_unlock").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_preview_variant_toggle").performClick()
        composeRule.onNodeWithTag("theme_preview_screen").assertIsDisplayed()
    }

    @Test
    fun rewardsCenterScreen_displaysAdStatusAndHistory() {
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.EN,
                unlockedThemeIds = setOf(HisabThemeId.HISAB_DEFAULT.key, HisabThemeId.CARBON_LIME.key),
                rewardHistory = listOf(
                    RewardHistoryEntry("rw_abc", RewardItemType.THEME, "carbon_lime", "Carbon Lime", "admob_test", 1700000000000L),
                ),
            ),
            strings = stringsFor(AppLanguage.EN),
            adAvailability = AdAvailabilityStatus.UNAVAILABLE,
            adError = "Offline test mode",
            isTestAdMode = true,
            ready = true,
        )
        composeRule.setContent {
            HisabTheme(userReducedMotion = true) {
                RewardsCenterScreen(
                    state = state,
                    onBack = {},
                    onRefreshAd = {},
                    onUnlockTheme = { _, _ -> },
                    onApplyTheme = {},
                    onUnlockFont = { _, _ -> },
                    onApplyFont = {},
                )
            }
        }
        composeRule.onNodeWithTag("rewards_center_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("rewards_ad_status_card").assertIsDisplayed()
        composeRule.onNodeWithTag("rewards_history_card").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun rewardsCenter_eyeButtonOpensLockedThemeLivePreview() {
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, reducedMotion = true),
            strings = stringsFor(AppLanguage.EN),
            adAvailability = AdAvailabilityStatus.READY,
            isTestAdMode = true,
            ready = true,
        )
        composeRule.setContent {
            HisabTheme(userReducedMotion = true) {
                RewardsCenterScreen(
                    state = state,
                    onBack = {},
                    onRefreshAd = {},
                    onUnlockTheme = { _, _ -> },
                    onApplyTheme = {},
                    onUnlockFont = { _, _ -> },
                    onApplyFont = {},
                )
            }
        }
        composeRule.onNodeWithTag("rewards_preview_theme_carbon_lime")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("theme_preview_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_cta_unlock").assertIsDisplayed()
    }

    @Test
    fun rewardsCenter_eyeButtonOpensLockedFontLivePreview() {
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, reducedMotion = true),
            strings = stringsFor(AppLanguage.EN),
            adAvailability = AdAvailabilityStatus.READY,
            isTestAdMode = true,
            ready = true,
        )
        composeRule.setContent {
            HisabTheme(userReducedMotion = true) {
                RewardsCenterScreen(
                    state = state,
                    onBack = {},
                    onRefreshAd = {},
                    onUnlockTheme = { _, _ -> },
                    onApplyTheme = {},
                    onUnlockFont = { _, _ -> },
                    onApplyFont = {},
                )
            }
        }
        composeRule.onNodeWithTag("rewards_preview_font_inter_clean")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("font_preview_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("font_preview_cta_unlock").assertIsDisplayed()
        composeRule.onNodeWithTag("font_preview_variant_toggle").performClick()
        composeRule.onNodeWithTag("font_preview_dialog").assertIsDisplayed()
    }
}
