package com.zakiahasan.hisab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.runtime.mutableStateOf
import androidx.test.core.app.ApplicationProvider
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.ExperienceProfileCatalog
import com.zakiahasan.hisab.core.FinancialPeriodEngine
import com.zakiahasan.hisab.core.HomeQuickActionId
import com.zakiahasan.hisab.core.HomeWidgetId
import com.zakiahasan.hisab.core.MoreToolId
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.PreferencesRepository
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.BanglaStrings
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.i18n.stringsFor
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.onboarding.OnboardingScreen
import com.zakiahasan.hisab.ui.screens.HomeDashboardScreen
import com.zakiahasan.hisab.ui.screens.MoreHubScreen
import com.zakiahasan.hisab.ui.screens.SettingsScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabExperienceProfileTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleCategories = listOf(
        CategoryEntity("cat_bills", "Bills", "বিল", "EXPENSE", "receipt", 0xFFEF4444),
        CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFF59E0B),
        CategoryEntity("cat_education", "Education", "শিক্ষা", "EXPENSE", "school", 0xFF38BDF8),
        CategoryEntity("cat_transport", "Transport", "যাতায়াত", "EXPENSE", "directions_bus", 0xFF34D399),
        CategoryEntity("cat_rent", "Rent", "বাসা ভাড়া", "EXPENSE", "home", 0xFF8B5CF6),
        CategoryEntity("cat_salary", "Salary", "বেতন", "INCOME", "work", 0xFF10B981),
        CategoryEntity("cat_gift", "Allowance / Gift", "হাতখরচ / উপহার", "INCOME", "card_giftcard", 0xFF38BDF8),
    )

    private val sampleAccounts = listOf(
        AccountEntity("acc_cash", "Cash", "CASH", "BDT", 500_000L),
        AccountEntity("acc_bkash", "bKash", "BKASH", "BDT", 250_000L),
    )

    private val sampleTransactions = listOf(
        TransactionEntity(
            id = "tx_1",
            txType = "EXPENSE",
            amountMinor = 15_000L,
            reportingAmountMinor = 15_000L,
            categoryId = "cat_education",
            accountId = "acc_cash",
            description = "Books",
        ),
        TransactionEntity(
            id = "tx_2",
            txType = "EXPENSE",
            amountMinor = 8_000L,
            reportingAmountMinor = 8_000L,
            categoryId = "cat_food",
            accountId = "acc_bkash",
            description = "Lunch",
        ),
    )

    private val sampleBudgets = listOf(
        BudgetEntity("b_1", "Monthly", null, "MONTHLY", 1_000_000L),
    )

    private val sampleGoals = listOf(
        SavingsGoalEntity("g_1", "Laptop", 5_000_000L, 1_500_000L),
    )

    private fun buildState(
        profile: ExperienceProfile,
        language: AppLanguage = AppLanguage.EN,
    ): HisabUiState = HisabUiState(
        ready = true,
        prefs = UserPreferences(
            onboardingCompleted = true,
            language = language,
            themeMode = ThemeMode.DARK,
            reducedMotion = true,
            experienceProfile = profile,
        ),
        strings = stringsFor(language),
        accounts = sampleAccounts,
        accountBalances = mapOf("acc_cash" to 485_000L, "acc_bkash" to 242_000L),
        liquidBalanceMinor = 727_000L,
        monthIncomeMinor = 1_200_000L,
        monthExpenseMinor = 23_000L,
        categories = sampleCategories,
        transactions = sampleTransactions,
        budgets = sampleBudgets,
        goals = sampleGoals,
    )

    @Test
    fun experienceProfileKeyParsingAndFallback() {
        assertEquals(ExperienceProfile.STUDENT, ExperienceProfile.fromKey("student"))
        assertEquals(ExperienceProfile.PROFESSIONAL, ExperienceProfile.fromKey("PROFESSIONAL"))
        assertEquals(ExperienceProfile.PERSONAL, ExperienceProfile.fromKey("personal"))
        assertEquals(ExperienceProfile.PERSONAL, ExperienceProfile.fromKey("unknown_profile"))
        assertEquals(ExperienceProfile.PERSONAL, ExperienceProfile.fromKey(null))
        assertEquals(ExperienceProfile.PERSONAL, ExperienceProfile.fromKey(""))
    }

    @Test
    fun profileCatalogDefinesDistinctDashboardAndNavigationConfigurations() {
        val student = ExperienceProfileCatalog.configFor(ExperienceProfile.STUDENT)
        val professional = ExperienceProfileCatalog.configFor(ExperienceProfile.PROFESSIONAL)
        val personal = ExperienceProfileCatalog.configFor(ExperienceProfile.PERSONAL)

        // Dashboard widget composition differs meaningfully
        assertTrue(HomeWidgetId.EDUCATION_FOCUS in student.dashboardWidgets)
        assertTrue(HomeWidgetId.ALL_TOOLS_SHORTCUT in student.dashboardWidgets)
        assertFalse(HomeWidgetId.ACCOUNTS_CAROUSEL in student.dashboardWidgets)

        assertTrue(HomeWidgetId.ACCOUNTS_CAROUSEL in professional.dashboardWidgets)
        assertTrue(HomeWidgetId.SMART_INSIGHT in professional.dashboardWidgets)
        assertFalse(HomeWidgetId.EDUCATION_FOCUS in professional.dashboardWidgets)

        assertTrue(HomeWidgetId.ACCOUNTS_CAROUSEL in personal.dashboardWidgets)
        assertTrue(HomeWidgetId.SAVINGS_GOALS in personal.dashboardWidgets)
        assertFalse(HomeWidgetId.EDUCATION_FOCUS in personal.dashboardWidgets)

        // Insights defaults & compact mode differ
        assertEquals(7, student.defaultOverviewRangeDays)
        assertTrue(student.insightsCompactMode)
        assertFalse(professional.insightsCompactMode)
        assertFalse(personal.insightsCompactMode)

        // Quick actions differ
        assertTrue(HomeQuickActionId.TRANSFER in professional.primaryQuickActions)
        assertNotEquals(student.primaryQuickActions, professional.primaryQuickActions)

        // All core More tools remain accessible in every profile
        val requiredTools = listOf(
            MoreToolId.PLAN_BUDGETS,
            MoreToolId.DUES_DEBTS,
            MoreToolId.RECURRING,
            MoreToolId.JOURNAL,
            MoreToolId.SPLITTER,
        )
        listOf(student, professional, personal).forEach { cfg ->
            assertTrue("Missing tools in ${cfg.profile}", requiredTools.all { it in cfg.moreToolOrder })
        }
        assertNotEquals(student.moreToolOrder, professional.moreToolOrder)
    }

    @Test
    fun categoryPrioritizationOrdersStudentCategoriesFirstWithoutDropsOrDuplicates() {
        val expensePrioritized = ExperienceProfileCatalog.prioritizeCategories(
            categories = sampleCategories.filter { it.kind == "EXPENSE" },
            kind = "EXPENSE",
            profile = ExperienceProfile.STUDENT,
        )
        assertEquals(
            listOf("cat_education", "cat_food", "cat_transport"),
            expensePrioritized.take(3).map { it.id },
        )
        assertEquals(5, expensePrioritized.size)
        assertEquals(5, expensePrioritized.map { it.id }.toSet().size)

        val incomePrioritized = ExperienceProfileCatalog.prioritizeCategories(
            categories = sampleCategories.filter { it.kind == "INCOME" },
            kind = "INCOME",
            profile = ExperienceProfile.STUDENT,
        )
        assertEquals("cat_gift", incomePrioritized.first().id)
        assertEquals(2, incomePrioritized.size)
    }

    @Test
    fun switchingProfilesNeverMutatesFinancialData() {
        val base = buildState(ExperienceProfile.STUDENT)
        val switchedToPro = base.copy(prefs = base.prefs.copy(experienceProfile = ExperienceProfile.PROFESSIONAL))
        val switchedToPersonal = switchedToPro.copy(prefs = switchedToPro.prefs.copy(experienceProfile = ExperienceProfile.PERSONAL))
        val switchedBack = switchedToPersonal.copy(prefs = switchedToPersonal.prefs.copy(experienceProfile = ExperienceProfile.STUDENT))

        listOf(switchedToPro, switchedToPersonal, switchedBack).forEach { s ->
            assertEquals(base.accounts, s.accounts)
            assertEquals(base.accountBalances, s.accountBalances)
            assertEquals(base.liquidBalanceMinor, s.liquidBalanceMinor)
            assertEquals(base.monthIncomeMinor, s.monthIncomeMinor)
            assertEquals(base.monthExpenseMinor, s.monthExpenseMinor)
            assertEquals(base.transactions, s.transactions)
            assertEquals(base.budgets, s.budgets)
            assertEquals(base.goals, s.goals)
        }
    }

    @Test
    fun cloudProfileMergeUsesLastWriteWinsAndRejectsInvalidKeys() = runBlocking {
        val repo = PreferencesRepository(ApplicationProvider.getApplicationContext())

        // Initial local write at t = 1000
        repo.setExperienceProfile(ExperienceProfile.STUDENT, updatedAtMillis = 1000L)
        assertEquals(ExperienceProfile.STUDENT, repo.preferences.first().experienceProfile)

        // Stale remote write at t = 500 must be ignored
        val ignoredStale = repo.mergeCloudExperienceProfile("professional", 500L)
        assertFalse(ignoredStale)
        assertEquals(ExperienceProfile.STUDENT, repo.preferences.first().experienceProfile)

        // Invalid remote key must be ignored even with newer timestamp
        val ignoredInvalid = repo.mergeCloudExperienceProfile("enterprise_fake", 9000L)
        assertFalse(ignoredInvalid)
        assertEquals(ExperienceProfile.STUDENT, repo.preferences.first().experienceProfile)

        // Newer valid remote write at t = 2000 must win
        val merged = repo.mergeCloudExperienceProfile("professional", 2000L)
        assertTrue(merged)
        assertEquals(ExperienceProfile.PROFESSIONAL, repo.preferences.first().experienceProfile)
        assertEquals(2000L, repo.preferences.first().experienceProfileUpdatedAt)
    }

    @Test
    fun onboardingProfileStepDisplaysAllThreeCardsAndReportsSelectionInEnglish() {
        var selected: ExperienceProfile? = null
        composeRule.setContent {
            HisabTheme(isBangla = false, userReducedMotion = true) {
                OnboardingScreen(
                    prefs = UserPreferences(language = AppLanguage.EN, reducedMotion = true),
                    strings = EnglishStrings,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onProfileSelected = { selected = it },
                    onFinish = { _, _ -> },
                    initialStep = 1,
                )
            }
        }

        composeRule.onNodeWithText(EnglishStrings.profileOnboardingTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_profile_card_student").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_profile_card_professional").performClick()
        assertEquals(ExperienceProfile.PROFESSIONAL, selected)
        composeRule.onNodeWithTag("onboarding_profile_card_personal").assertExists()
        composeRule.onNodeWithTag("onboarding_profile_continue_button").assertExists()
    }

    @Test
    fun onboardingProfileStepDisplaysNaturalBanglaCopyOn360dp() {
        composeRule.setContent {
            HisabTheme(isBangla = true, userReducedMotion = true) {
                OnboardingScreen(
                    prefs = UserPreferences(language = AppLanguage.BN, reducedMotion = true),
                    strings = BanglaStrings,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { _, _ -> },
                    initialStep = 1,
                )
            }
        }

        composeRule.onNodeWithText(BanglaStrings.profileOnboardingTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_profile_card_student").assertIsDisplayed()
        composeRule.onNodeWithText(BanglaStrings.profileStudentTitle).assertIsDisplayed()
    }

    @Test
    fun studentDashboardShowsEducationFocusAndHidesAccountsCarousel() {
        val state = buildState(ExperienceProfile.STUDENT, AppLanguage.EN)
        composeRule.setContent {
            HisabTheme(isBangla = false, userReducedMotion = true) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                )
            }
        }

        composeRule.onNodeWithTag("home_header_profile_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("home_hero_profile_badge").assertDoesNotExist()
        composeRule.onNodeWithText(EnglishStrings.profileStudentTitle, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("home_today_date_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("home_partial_month_badge").assertDoesNotExist()
        composeRule.onNodeWithText(EnglishStrings.profileStudentHeroTitle).assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.accountsTitle).assertDoesNotExist()
        composeRule.onNodeWithTag("home_scroll_list")
            .performScrollToNode(hasTestTag("home_education_focus_card"))
        composeRule.onNodeWithTag("home_education_focus_card").assertIsDisplayed()
    }

    @Test
    fun professionalDashboardShowsAccountsCarouselAndMultiAccountContext() {
        val state = buildState(ExperienceProfile.PROFESSIONAL, AppLanguage.EN)
        composeRule.setContent {
            HisabTheme(isBangla = false, userReducedMotion = true) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                )
            }
        }

        composeRule.onNodeWithText(EnglishStrings.profileProfessionalHeroContext).assertIsDisplayed()
        composeRule.onNodeWithTag("quick_transfer_btn").assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.accountsTitle).assertExists()
    }

    @Test
    fun personalDashboardDisplaysBalancedBanglaLayoutOn360dp() {
        val state = buildState(ExperienceProfile.PERSONAL, AppLanguage.BN)
        composeRule.setContent {
            HisabTheme(isBangla = true, userReducedMotion = true) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                )
            }
        }

        composeRule.onNodeWithTag("home_header_profile_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("home_hero_profile_badge").assertDoesNotExist()
        composeRule.onNodeWithText(BanglaStrings.profilePersonalTitle, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("home_today_date_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("home_partial_month_badge").assertDoesNotExist()
        composeRule.onNodeWithText(BanglaStrings.totalBalance).assertIsDisplayed()
        composeRule.onNodeWithText(BanglaStrings.accountsTitle).assertExists()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h640dp-xxhdpi")
    fun headerProfileBadgeUpdatesAcrossModesAndNeverWrapsVerticallyOn320dp() {
        val activeProfile = mutableStateOf(ExperienceProfile.STUDENT)
        composeRule.setContent {
            val state = buildState(activeProfile.value, AppLanguage.EN)
            HisabTheme(isBangla = false, userReducedMotion = true) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                )
            }
        }

        val cases = listOf(
            ExperienceProfile.STUDENT to EnglishStrings.profileStudentTitle,
            ExperienceProfile.PROFESSIONAL to EnglishStrings.profileProfessionalTitle,
            ExperienceProfile.PERSONAL to EnglishStrings.profilePersonalTitle,
        )
        for ((profile, expectedLabel) in cases) {
            composeRule.runOnIdle { activeProfile.value = profile }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("home_hero_profile_badge").assertDoesNotExist()
            composeRule.onNodeWithTag("home_header_profile_badge").assertIsDisplayed()
            val badgeTextNode = composeRule.onNodeWithText(expectedLabel, useUnmergedTree = true)
            badgeTextNode.assertIsDisplayed()
            val layouts = mutableListOf<TextLayoutResult>()
            badgeTextNode.fetchSemanticsNode()
                .config[SemanticsActions.GetTextLayoutResult]
                .action?.invoke(layouts)
            assertEquals("Badge should remain single-line for $profile", 1, layouts.firstOrNull()?.lineCount)
        }
        val expectedDate = FinancialPeriodEngine.formatShortDate(
            buildState(ExperienceProfile.PERSONAL, AppLanguage.EN).clockNowMillis,
            isBangla = false,
            timeZone = java.util.TimeZone.getDefault(),
        )
        composeRule.onNodeWithText(expectedDate, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun moreHubDisplaysActiveProfileBadgeAndAllToolsRemainAccessible() {
        val state = buildState(ExperienceProfile.STUDENT, AppLanguage.EN)
        composeRule.setContent {
            HisabTheme(isBangla = false, userReducedMotion = true) {
                MoreHubScreen(
                    state = state,
                    onOpenPlan = {},
                    onOpenJournal = {},
                    onOpenAccounts = {},
                    onOpenRecurring = {},
                    onOpenSharedSplitter = {},
                    onOpenSettings = {},
                )
            }
        }

        composeRule.onNodeWithTag("more_active_profile_chip").assertIsDisplayed()
        composeRule.onNodeWithTag("more_hub_list")
            .performScrollToNode(hasText(EnglishStrings.sharedSettlement))
        composeRule.onNodeWithText(EnglishStrings.sharedSettlement).assertIsDisplayed()
    }

    @Test
    fun settingsProfileSwitcherOpensPreviewSheetAndConfirmsChange() {
        var changedTo: ExperienceProfile? = null
        val state = buildState(ExperienceProfile.PERSONAL, AppLanguage.EN)
        composeRule.setContent {
            HisabTheme(isBangla = false, userReducedMotion = true) {
                SettingsScreen(
                    state = state,
                    onBack = {},
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeModeChange = {},
                    onAccentChange = {},
                    onBanglaDigitsChange = {},
                    onPrivacyModeChange = {},
                    onSetPin = {},
                    onRemovePin = {},
                    onSaveAccount = {},
                    onGoogleSignedIn = {},
                    onSignOutComplete = {},
                    onSyncNow = {},
                    onDeleteAllData = {},
                    onImportCsv = { _, _ -> },
                    onExportJsonBackup = { "{}" },
                    onChangeExperienceProfile = { changedTo = it },
                )
            }
        }

        composeRule.onNodeWithTag("settings_screen")
            .performScrollToNode(hasTestTag("settings_experience_profile_card"))
        composeRule.onNodeWithTag("settings_experience_profile_card").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_profile_option_student").performClick()

        composeRule.onNodeWithTag("profile_switch_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_live_preview_card").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_confirm_switch_button").performClick()

        assertEquals(ExperienceProfile.STUDENT, changedTo)
    }

    @Test
    fun modeDesignSystemsAreVisuallyDistinctAcrossAllDimensions() {
        val stu = com.zakiahasan.hisab.ui.theme.HisabModeDesignSystems.student
        val per = com.zakiahasan.hisab.ui.theme.HisabModeDesignSystems.personal
        val pro = com.zakiahasan.hisab.ui.theme.HisabModeDesignSystems.professional

        // Distinct corner geometry & density
        assertTrue(stu.cardRadius > per.cardRadius && per.cardRadius > pro.cardRadius)
        assertTrue(stu.heroRadius > per.heroRadius && per.heroRadius > pro.heroRadius)
        assertTrue(stu.cardPadding > per.cardPadding && per.cardPadding > pro.cardPadding)
        assertTrue(stu.sectionGap > per.sectionGap && per.sectionGap > pro.sectionGap)

        // Distinct accents, empty states & chart geometry
        assertEquals(3, setOf(stu.primaryAccent, per.primaryAccent, pro.primaryAccent).size)
        assertEquals(3, setOf(stu.emptyStateStyle, per.emptyStateStyle, pro.emptyStateStyle).size)
        assertTrue(stu.chartBarCornerRadiusDp > per.chartBarCornerRadiusDp && per.chartBarCornerRadiusDp > pro.chartBarCornerRadiusDp)
        assertTrue(stu.chartLineStrokeDp > per.chartLineStrokeDp && per.chartLineStrokeDp > pro.chartLineStrokeDp)

        // Distinct motion personality
        assertTrue(stu.motionDurationMultiplier > per.motionDurationMultiplier && per.motionDurationMultiplier > pro.motionDurationMultiplier)
        assertTrue(stu.springDamping < per.springDamping && per.springDamping < pro.springDamping)
        assertTrue(stu.showBubblyCornerOrbs && !per.showBubblyCornerOrbs && !pro.showBubblyCornerOrbs)
        assertTrue(pro.showSubtleGridOverlay && pro.showTopAccentStripe)
    }

    @Test
    fun companionDialogueHasDistinctTonePerModeInEnglishAndBangla() {
        val topic = com.zakiahasan.hisab.companion.CompanionTopic.BUDGET_ON_TRACK
        val stuEn = com.zakiahasan.hisab.companion.CompanionEngine.pickMessage(topic, isBangla = false, profile = ExperienceProfile.STUDENT)
        val perEn = com.zakiahasan.hisab.companion.CompanionEngine.pickMessage(topic, isBangla = false, profile = ExperienceProfile.PERSONAL)
        val proEn = com.zakiahasan.hisab.companion.CompanionEngine.pickMessage(topic, isBangla = false, profile = ExperienceProfile.PROFESSIONAL)
        assertEquals(3, setOf(stuEn.id, perEn.id, proEn.id).size)
        assertEquals(3, setOf(stuEn.title, perEn.title, proEn.title).size)

        val stuBn = com.zakiahasan.hisab.companion.CompanionEngine.pickMessage(topic, isBangla = true, profile = ExperienceProfile.STUDENT)
        val perBn = com.zakiahasan.hisab.companion.CompanionEngine.pickMessage(topic, isBangla = true, profile = ExperienceProfile.PERSONAL)
        val proBn = com.zakiahasan.hisab.companion.CompanionEngine.pickMessage(topic, isBangla = true, profile = ExperienceProfile.PROFESSIONAL)
        assertEquals(3, setOf(stuBn.title, perBn.title, proBn.title).size)
    }

    @Test
    fun studentHomeRendersPocketMoneyTilesAndHidesAccountsCarousel() {
        val state = buildState(ExperienceProfile.STUDENT, AppLanguage.EN)
        composeRule.setContent {
            HisabTheme(experienceProfile = ExperienceProfile.STUDENT, isBangla = false, userReducedMotion = true) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                )
            }
        }
        composeRule.onNodeWithTag("student_hero_tiles").assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.studentPocketMoneyLabel).assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.accountsTitle).assertDoesNotExist()
    }

    @Test
    fun professionalHomeRendersKpiStripAndCustomizeSheetTogglesWidgets() {
        var toggledWidget: String? = null
        val state = buildState(ExperienceProfile.PROFESSIONAL, AppLanguage.EN)
        composeRule.setContent {
            HisabTheme(experienceProfile = ExperienceProfile.PROFESSIONAL, isBangla = false, userReducedMotion = true) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                    onToggleProWidget = { toggledWidget = it },
                )
            }
        }
        composeRule.onNodeWithTag("pro_hero_kpi_strip").assertIsDisplayed()
        composeRule.onNodeWithTag("pro_customize_dashboard_btn").performClick()
        composeRule.onNodeWithTag("pro_customize_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("pro_widget_toggle_smart_insight").performClick()
        assertEquals(HomeWidgetId.SMART_INSIGHT.name, toggledWidget)
    }

    @Test
    fun insightsScreenShowsDistinctModeTagPerProfile() {
        val proState = buildState(ExperienceProfile.PROFESSIONAL, AppLanguage.EN)
        composeRule.setContent {
            HisabTheme(experienceProfile = ExperienceProfile.PROFESSIONAL, isBangla = false, userReducedMotion = true) {
                com.zakiahasan.hisab.ui.screens.InsightsScreen(
                    state = proState,
                    onExportCsv = { "" },
                    onOpenSplitter = {},
                )
            }
        }
        composeRule.onNodeWithTag("insights_mode_tag").assertIsDisplayed()
        composeRule.onNodeWithText(EnglishStrings.proAnalyticsHeaderTag).assertIsDisplayed()
    }

    @Test
    fun profileTransitionOverlaySkipsUnderReducedMotion() {
        composeRule.setContent {
            HisabTheme(experienceProfile = ExperienceProfile.STUDENT, isBangla = false, userReducedMotion = true) {
                com.zakiahasan.hisab.ui.components.ProfileTransitionOverlay(
                    profile = ExperienceProfile.STUDENT,
                    triggerNonce = 2,
                    strings = EnglishStrings,
                )
            }
        }
        composeRule.onNodeWithTag("profile_transition_identity_badge").assertDoesNotExist()
    }
}
