package com.zakiahasan.hisab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.DueUrgency
import com.zakiahasan.hisab.ui.components.HisabDueCalculator
import com.zakiahasan.hisab.ui.components.HisabHeroGlassCard
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.onboarding.OnboardingScreen
import com.zakiahasan.hisab.ui.screens.HomeDashboardScreen
import com.zakiahasan.hisab.ui.screens.MoreHubScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabDuesAndOnboardingRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dueCalculatorOrdersOverdueTodaySoonUpcomingAndNoDate() {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        val bills = listOf(
            RecurringBillEntity("b_soon", "Internet", 120_000L, "BDT", "acc_cash", "cat_bills", "MONTHLY", "EXPENSE", now + 4 * day),
            RecurringBillEntity("b_late", "Rent", 1_500_000L, "BDT", "acc_cash", "cat_bills", "MONTHLY", "EXPENSE", now - 2 * day),
        )
        val debts = listOf(
            DebtEntity("d_nodate", "Rafiq", "LENT", 50_000L, 50_000L, "BDT", dueDateMillis = null),
            DebtEntity("d_today", "Karim", "BORROWED", 80_000L, 80_000L, "BDT", dueDateMillis = now),
        )
        val cards = listOf(
            AccountEntity("acc_cc", "City Amex", "CREDIT_CARD", "BDT", 0L, creditLimitMinor = 10_000_000L, dueDay = 25),
        )

        val result = HisabDueCalculator.buildDueItems(
            bills = bills,
            debts = debts,
            accounts = cards,
            accountBalances = mapOf("acc_cc" to -200_000L),
            nowMillis = now,
        )

        assertEquals(DueUrgency.OVERDUE, result[0].urgency)
        assertEquals("Rent", result[0].title)
        assertEquals(DueUrgency.TODAY, result[1].urgency)
        assertEquals("Karim", result[1].title)
        assertEquals(DueUrgency.NO_DATE, result.last().urgency)
        assertEquals("Rafiq", result.last().title)
        assertTrue(HisabDueCalculator.activeUrgentCount(result) >= 3)
    }

    @Test
    fun homeDashboardShowsDuesCardAndAllowsMarkBillPaid() {
        val now = System.currentTimeMillis()
        val overdueBill = RecurringBillEntity(
            id = "bill_rent",
            title = "House Rent",
            amountMinor = 1_500_000L,
            currency = "BDT",
            accountId = "acc_cash",
            categoryId = "cat_bills",
            schedule = "MONTHLY",
            billType = "EXPENSE",
            nextDueMillis = now - 2L * 86_400_000L,
        )
        var paidBillId: String? = null
        val uiState = HisabUiState(
            ready = true,
            prefs = UserPreferences(themeMode = ThemeMode.DARK, reducedMotion = true),
            accounts = listOf(AccountEntity("acc_cash", "Cash", "CASH", "BDT", 0L)),
            bills = listOf(overdueBill),
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                HomeDashboardScreen(
                    state = uiState,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onMarkBillPaid = { paidBillId = it.id },
                    onEditTransaction = {},
                )
            }
        }

        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("home_dues_card"))
        composeRule.onNodeWithTag("home_dues_card").assertIsDisplayed()
        composeRule.onNodeWithText("House Rent").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_due_pay_bill_rent").performScrollTo().performClick()
        assertEquals("bill_rent", paidBillId)
    }

    @Test
    fun moreHubDisplaysDuesAndDebtsEntryOpeningTabTwo() {
        var openedTab: Int? = null
        val uiState = HisabUiState(
            ready = true,
            prefs = UserPreferences(themeMode = ThemeMode.DARK, reducedMotion = true),
            debts = listOf(DebtEntity("d1", "Nadia", "BORROWED", 100_000L, 100_000L, "BDT")),
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                MoreHubScreen(
                    state = uiState,
                    onOpenPlan = { openedTab = it },
                    onOpenJournal = {},
                    onOpenAccounts = {},
                    onOpenRecurring = {},
                    onOpenSharedSplitter = {},
                    onOpenSettings = {},
                )
            }
        }

        composeRule.onNodeWithTag("more_item_dues").assertIsDisplayed().performClick()
        assertEquals(2, openedTab)
    }

    @Test
    fun onboardingHeroAndWalletSelectionWorkCleanly() {
        var finishedAccount: String? = null
        var finishedGuest: Boolean? = null

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                OnboardingScreen(
                    prefs = UserPreferences(themeMode = ThemeMode.DARK, reducedMotion = true),
                    strings = EnglishStrings,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { guest, acc ->
                        finishedGuest = guest
                        finishedAccount = acc
                    },
                    initialStep = 1,
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_recommendation_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_profile_continue_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("cinematic_entry_screen").performClick()
        composeRule.onNodeWithTag("onboarding_wallet_BKASH").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("continue_guest_button").performScrollTo().performClick()

        assertEquals(true, finishedGuest)
        assertEquals("BKASH", finishedAccount)
    }

    @Test
    fun onboardingLiveAnimationsTransitionAndPreviewWorkWithMotionEnabled() {
        var finishedAccount: String? = null
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                OnboardingScreen(
                    prefs = UserPreferences(themeMode = ThemeMode.DARK, reducedMotion = false),
                    strings = EnglishStrings,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { _, acc -> finishedAccount = acc },
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("onboarding_hero_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_next_button").performClick()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("onboarding_lets_start_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("onboarding_lang_en").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("onboarding_lang_continue_button").performClick()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("onboarding_currency_BDT").assertIsDisplayed()
        assertEquals(null, finishedAccount)
    }

    @Test
    fun heroGlassCardAndBottomBarComposeCleanlyWithAmbientMotionEnabled() {
        var selectedTab: HisabTab? = null
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = false) {
                androidx.compose.foundation.layout.Column {
                    HisabHeroGlassCard {
                        HisabText("Balance")
                    }
                    HisabBottomBar(
                        currentTab = HisabTab.HOME,
                        tabLabels = mapOf(
                            HisabTab.HOME to "Home",
                            HisabTab.LEDGER to "Ledger",
                            HisabTab.INSIGHTS to "Insights",
                            HisabTab.MORE to "More",
                        ),
                        addContentDescription = "Add",
                        sheetOpen = false,
                        onSelectTab = { selectedTab = it },
                        onAddClick = {},
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.onNodeWithText("Balance").assertIsDisplayed()
        composeRule.onNodeWithTag("fab_quick_add").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_ledger").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        assertEquals(HisabTab.LEDGER, selectedTab)
    }
}
