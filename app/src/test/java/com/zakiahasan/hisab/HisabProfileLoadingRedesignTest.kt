package com.zakiahasan.hisab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.OnboardingAnswers
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.BanglaOnboardingStrings
import com.zakiahasan.hisab.i18n.EnglishOnboardingStrings
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.ui.ProfileInitProgressState
import com.zakiahasan.hisab.ui.onboarding.LetterFillCinematicScreen
import com.zakiahasan.hisab.ui.onboarding.OnboardingScreen
import com.zakiahasan.hisab.ui.onboarding.OnboardingStep
import com.zakiahasan.hisab.ui.onboarding.decodeSampledWorldBitmap
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class HisabProfileLoadingRedesignTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun allThreeProfilesRenderDistinctWorldsAndEnglishLoadingStrings() {
        var activeProfile by mutableStateOf(ExperienceProfile.STUDENT)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                LetterFillCinematicScreen(
                    profile = activeProfile,
                    strings = EnglishOnboardingStrings,
                    onComplete = {},
                    autoAdvance = false,
                )
            }
        }
        ExperienceProfile.entries.forEach { profile ->
            composeRule.runOnUiThread { activeProfile = profile }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("cinematic_hisab_brand", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("cinematic_word_${profile.key}", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("profile_loading_status", useUnmergedTree = true)
                .assertTextEquals(EnglishOnboardingStrings.loadingTitle(profile))
            composeRule.onNodeWithText(EnglishOnboardingStrings.cinematicMicrocopy(profile)).assertIsDisplayed()
        }
    }

    @Test
    fun banglaProfileLoadingStringsRenderAccuratelyForAllModes() {
        var activeProfile by mutableStateOf(ExperienceProfile.STUDENT)
        composeRule.setContent {
            HisabTheme(isBangla = true, themeMode = ThemeMode.DARK, userReducedMotion = true) {
                LetterFillCinematicScreen(
                    profile = activeProfile,
                    strings = BanglaOnboardingStrings,
                    onComplete = {},
                    autoAdvance = false,
                )
            }
        }
        ExperienceProfile.entries.forEach { profile ->
            composeRule.runOnUiThread { activeProfile = profile }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("profile_loading_status", useUnmergedTree = true)
                .assertTextEquals(BanglaOnboardingStrings.loadingTitle(profile))
            composeRule.onNodeWithText(BanglaOnboardingStrings.cinematicMicrocopy(profile)).assertIsDisplayed()
        }
    }

    @Test
    fun honestProgressWaitsForRealInitializationBeforeCompletingAndDeduplicatesCallbacks() {
        composeRule.mainClock.autoAdvance = false
        var completeCount = 0
        var initState by mutableStateOf(
            ProfileInitProgressState(
                isRunning = true,
                progress = 0.45f,
                stageIndex = 1,
                activeProfile = ExperienceProfile.PROFESSIONAL,
                isComplete = false,
            ),
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                LetterFillCinematicScreen(
                    profile = ExperienceProfile.PROFESSIONAL,
                    strings = EnglishOnboardingStrings,
                    onComplete = { completeCount++ },
                    autoAdvance = true,
                    initState = initState,
                )
            }
        }

        // Advance full animation duration while initialization is STILL incomplete
        repeat(10) { composeRule.mainClock.advanceTimeBy(450L) }
        composeRule.onNodeWithTag("cinematic_entry_screen").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals("Must NOT complete while async initialization is pending", 0, completeCount)
        composeRule.onNodeWithText(EnglishOnboardingStrings.loadingStageWorkspace).assertIsDisplayed()

        // Complete initialization -> screen completes once and never fires twice
        initState = ProfileInitProgressState(
            isRunning = false,
            progress = 1f,
            stageIndex = 3,
            activeProfile = ExperienceProfile.PROFESSIONAL,
            isComplete = true,
        )
        repeat(5) { composeRule.mainClock.advanceTimeBy(300L) }
        composeRule.onNodeWithTag("cinematic_entry_screen").performClick()
        assertEquals("Completion callback must fire exactly once", 1, completeCount)
    }

    @Test
    fun recommendationContinueTriggersRealPrepareExperienceAndEntersCinematicScreen() {
        var preparedProfile: ExperienceProfile? = null
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                OnboardingScreen(
                    prefs = UserPreferences(reducedMotion = true),
                    strings = EnglishStrings,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { _, _ -> },
                    initialOnboardingStep = OnboardingStep.RECOMMENDATION,
                    onPrepareExperience = { profile, _ -> preparedProfile = profile },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_profile_continue_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertNotNull(preparedProfile)
        composeRule.onNodeWithTag("cinematic_entry_screen").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun compactPhoneViewportRendersAllLoadingElementsCleanly() {
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                LetterFillCinematicScreen(
                    profile = ExperienceProfile.PROFESSIONAL,
                    strings = EnglishOnboardingStrings,
                    onComplete = {},
                    autoAdvance = false,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cinematic_hisab_brand", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_word_professional", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("profile_loading_progress_bar", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tabletViewportRendersAllLoadingElementsCleanly() {
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT, userReducedMotion = true) {
                LetterFillCinematicScreen(
                    profile = ExperienceProfile.PERSONAL,
                    strings = EnglishOnboardingStrings,
                    onComplete = {},
                    autoAdvance = false,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cinematic_hisab_brand", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_word_personal", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("profile_loading_progress_bar", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun sampledWorldResourcesExistInDrawableCatalog() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val ids = listOf(
            R.drawable.world_student_scene_1798455393390,
            R.drawable.world_personal_scene_1798455395303,
            R.drawable.world_professional_scene_1798455395137,
        )
        ids.forEach { resId ->
            assertTrue(resId != 0)
            // Does not throw even under Robolectric resource shadows
            runCatching { decodeSampledWorldBitmap(ctx, resId) }.isSuccess.let { assertTrue(it) }
        }
    }
}
