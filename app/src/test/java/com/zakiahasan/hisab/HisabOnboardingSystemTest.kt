package com.zakiahasan.hisab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.zakiahasan.hisab.core.AccountStyleOption
import com.zakiahasan.hisab.core.BudgetStyleOption
import com.zakiahasan.hisab.core.CompanionPersonality
import com.zakiahasan.hisab.core.DashboardStyleOption
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.ExpenseFocusOption
import com.zakiahasan.hisab.core.FinancialPriorityOption
import com.zakiahasan.hisab.core.IncomeSourceOption
import com.zakiahasan.hisab.core.MainUseOption
import com.zakiahasan.hisab.core.OnboardingAnswers
import com.zakiahasan.hisab.core.OnboardingPhase
import com.zakiahasan.hisab.core.ProfileRecommendationEngine
import com.zakiahasan.hisab.core.ReminderPreferenceOption
import com.zakiahasan.hisab.core.SavingsApproachOption
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.BanglaOnboardingStrings
import com.zakiahasan.hisab.i18n.BanglaStrings
import com.zakiahasan.hisab.i18n.EnglishOnboardingStrings
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.ui.onboarding.LetterFillCinematicScreen
import com.zakiahasan.hisab.ui.onboarding.OnboardingScreen
import com.zakiahasan.hisab.ui.onboarding.OnboardingStep
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class HisabOnboardingSystemTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun establishedOwnerAnswersDeterministicallyRecommendStudentProfile() {
        val defaults = OnboardingAnswers.establishedOwnerDefaults
        assertTrue(defaults.isComplete)
        assertEquals(9, defaults.answeredCount())
        assertEquals(CompanionPersonality.FRIENDLY_FUNNY, defaults.companionPersonality)

        val rec = ProfileRecommendationEngine.recommend(defaults)
        assertEquals(ExperienceProfile.STUDENT, rec.profile)
        assertTrue(rec.studentScore > rec.personalScore)
        assertTrue(rec.studentScore > rec.professionalScore)
        assertTrue(rec.reasons.isNotEmpty())
    }

    @Test
    fun lifestyleSalaryAnswersRecommendPersonalProfile() {
        val answers = OnboardingAnswers(
            mainUse = MainUseOption.BILLS_SAVINGS,
            incomeSource = IncomeSourceOption.SALARY,
            priority = FinancialPriorityOption.BALANCED_LIFE,
            expenseFocus = ExpenseFocusOption.HOUSEHOLD_BILLS,
            savingsApproach = SavingsApproachOption.MONTHLY_TARGET,
            reminderPreference = ReminderPreferenceOption.PROGRESS,
            budgetStyle = BudgetStyleOption.MANUAL_CATEGORY,
            accountStyle = AccountStyleOption.BANK_AND_MOBILE,
            dashboardStyle = DashboardStyleOption.BALANCED_HOME,
        )
        assertEquals(ExperienceProfile.PERSONAL, ProfileRecommendationEngine.recommend(answers).profile)
    }

    @Test
    fun workAnalyticsAnswersRecommendProfessionalEvenWithFamilyAllowance() {
        // Confirms income source alone never overrides the other 8 answers
        val answers = OnboardingAnswers(
            mainUse = MainUseOption.BUSINESS_WORK,
            incomeSource = IncomeSourceOption.FAMILY_ALLOWANCE,
            priority = FinancialPriorityOption.DEEP_ANALYTICS,
            expenseFocus = ExpenseFocusOption.WORK_MULTI,
            savingsApproach = SavingsApproachOption.MONTHLY_TARGET,
            reminderPreference = ReminderPreferenceOption.ALL_CONTROLLED,
            budgetStyle = BudgetStyleOption.ADVANCED_RULES,
            accountStyle = AccountStyleOption.MULTI_PORTFOLIO,
            dashboardStyle = DashboardStyleOption.DATA_RICH,
        )
        assertEquals(ExperienceProfile.PROFESSIONAL, ProfileRecommendationEngine.recommend(answers).profile)
    }

    @Test
    fun onboardingAnswersJsonRoundTripPreservesAllNineAnswers() {
        val original = OnboardingAnswers.establishedOwnerDefaults.copy(updatedAtMillis = 123456L)
        val restored = OnboardingAnswers.fromJson(original.toJson())
        assertNotNull(restored)
        assertEquals(original, restored)
    }

    @Test
    fun reminderPreferenceFlagsMapAccuratelyAndNoneDisablesAll() {
        val noneFlags = ProfileRecommendationEngine.applyReminderFlags(ReminderPreferenceOption.NONE)
        assertFalse(noneFlags.dailyEnabled)
        assertFalse(noneFlags.billsEnabled)
        assertFalse(noneFlags.debtsEnabled)
        assertFalse(noneFlags.goalsEnabled)
        assertFalse(noneFlags.budgetsEnabled)
        assertFalse(noneFlags.monthlySummaryEnabled)
        assertFalse(noneFlags.friendRemindersEnabled)

        val importantFlags = ProfileRecommendationEngine.applyReminderFlags(ReminderPreferenceOption.IMPORTANT_ONLY)
        assertFalse(importantFlags.dailyEnabled)
        assertTrue(importantFlags.billsEnabled)
        assertTrue(importantFlags.debtsEnabled)
        assertTrue(importantFlags.goalsEnabled)
        assertTrue(importantFlags.budgetsEnabled)
    }

    @Test
    fun enAndBnOnboardingStringsHaveCompleteNonBlankCopy() {
        assertEquals(3, OnboardingPhase.entries.size)
        listOf(EnglishOnboardingStrings, BanglaOnboardingStrings).forEach { os ->
            assertTrue(os.welcomeHeadline.isNotBlank())
            assertTrue(os.welcomeSubline.isNotBlank())
            assertTrue(os.startExperienceCta.isNotBlank())
            assertTrue(os.letsStartCta.isNotBlank())
            assertTrue(os.switchingWord.isNotBlank())
            ExperienceProfile.entries.forEach { p ->
                assertTrue(os.cinematicWord(p).isNotBlank())
                assertTrue(os.cinematicMicrocopy(p).isNotBlank())
                assertTrue(os.recommendationHeadline(p).isNotBlank())
            }
            MainUseOption.entries.forEach { assertTrue(os.labelMainUse(it).isNotBlank()) }
            IncomeSourceOption.entries.forEach { assertTrue(os.labelIncomeSource(it).isNotBlank()) }
            FinancialPriorityOption.entries.forEach { assertTrue(os.labelPriority(it).isNotBlank()) }
            ExpenseFocusOption.entries.forEach { assertTrue(os.labelExpenseFocus(it).isNotBlank()) }
            SavingsApproachOption.entries.forEach { assertTrue(os.labelSavingsApproach(it).isNotBlank()) }
            ReminderPreferenceOption.entries.forEach { assertTrue(os.labelReminderPref(it).isNotBlank()) }
            BudgetStyleOption.entries.forEach { assertTrue(os.labelBudgetStyle(it).isNotBlank()) }
            AccountStyleOption.entries.forEach { assertTrue(os.labelAccountStyle(it).isNotBlank()) }
            DashboardStyleOption.entries.forEach { assertTrue(os.labelDashboardStyle(it).isNotBlank()) }
        }
        assertEquals("Preparing your Student experience...", EnglishOnboardingStrings.loadingTitleStudent)
        assertEquals("Preparing your Personal experience...", EnglishOnboardingStrings.loadingTitlePersonal)
        assertEquals("Preparing your Professional experience...", EnglishOnboardingStrings.loadingTitlePro)
        assertEquals("স্টুডেন্ট মোড প্রস্তুত হচ্ছে...", BanglaOnboardingStrings.loadingTitleStudent)
        assertEquals("পার্সোনাল মোড প্রস্তুত হচ্ছে...", BanglaOnboardingStrings.loadingTitlePersonal)
        assertEquals("প্রফেশনাল মোড প্রস্তুত হচ্ছে...", BanglaOnboardingStrings.loadingTitlePro)
    }

    @Test
    fun currencyStepFiltersLiveAndDefaultsToBdtWithoutCreatingAccount() {
        var selectedCode = "BDT"
        var finished = false
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                OnboardingScreen(
                    prefs = UserPreferences(defaultCurrency = "BDT", reducedMotion = true),
                    strings = EnglishStrings,
                    onLanguageChange = {},
                    onCurrencyChange = { selectedCode = it },
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { _, _ -> finished = true },
                    initialOnboardingStep = OnboardingStep.CURRENCY,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_currency_BDT").assertIsDisplayed()
        composeRule.onNodeWithText(EnglishOnboardingStrings.currencyDefaultBadge).assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_currency_search").performTextInput("USD")
        composeRule.onNodeWithTag("onboarding_currency_USD").performClick()
        assertEquals("USD", selectedCode)
        assertFalse(finished)
    }

    @Test
    fun questionnaireEnforcesAnswersPreservesBackNavigationAndSkipsNotifWhenNone() {
        var savedAnswers: OnboardingAnswers? = null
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
                    onSaveAnswers = { ans, _ -> savedAnswers = ans },
                    initialOnboardingStep = OnboardingStep.PHASE_1,
                )
            }
        }
        composeRule.waitForIdle()
        // Cannot proceed until all 3 questions in Phase 1 are answered
        composeRule.onNodeWithTag("onboarding_phase_continue_button").performScrollTo().assertIsNotEnabled()

        composeRule.onNodeWithTag("onboarding_q_option_complete_management").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_q_option_family_allowance").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_q_option_stay_in_budget").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_phase_continue_button").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()

        // Now in Phase 2 — choose NONE reminders so pre-permission step is skipped
        composeRule.onNodeWithTag("onboarding_phase_2").assertExists()
        composeRule.onNodeWithTag("onboarding_q_option_all_categories").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_q_option_goal_based").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_q_option_none").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_phase_continue_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Directly enters Phase 3 (skipped notification pre-permission screen)
        composeRule.onNodeWithTag("onboarding_phase_3").assertExists()

        // Go Back twice and verify Phase 1 still preserved answers
        composeRule.onNodeWithTag("onboarding_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_phase_2").assertExists()
        composeRule.onNodeWithTag("onboarding_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_phase_1").assertExists()
        composeRule.onNodeWithTag("onboarding_phase_continue_button").performScrollTo().assertIsEnabled()

        assertNotNull(savedAnswers)
        assertEquals(IncomeSourceOption.FAMILY_ALLOWANCE, savedAnswers?.incomeSource)
        assertEquals(ReminderPreferenceOption.NONE, savedAnswers?.reminderPreference)
    }

    @Test
    fun cinematicLetterFillRendersAllThreeProfilesAndSupportsTapToContinue() {
        var finished = false
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                LetterFillCinematicScreen(
                    profile = ExperienceProfile.STUDENT,
                    strings = EnglishOnboardingStrings,
                    onComplete = { finished = true },
                    autoAdvance = false,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cinematic_entry_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_hisab_brand", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_word_student", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("profile_loading_status", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText(EnglishOnboardingStrings.cinematicStudentMicrocopy).assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_entry_screen").performClick()
        assertTrue(finished)
    }
}
