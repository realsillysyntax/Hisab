package com.zakiahasan.hisab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.BanglaStrings
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.i18n.stringsFor
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.onboarding.OnboardingScreen
import com.zakiahasan.hisab.ui.screens.HomeDashboardScreen
import com.zakiahasan.hisab.ui.screens.PlanHubScreen
import com.zakiahasan.hisab.ui.screens.SettingsScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabLocalizationQaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun extractStringProperties(target: HisabStrings): Map<String, String> {
        val out = linkedMapOf<String, String>()
        val methods = HisabStrings::class.java.declaredMethods
            .filter { it.parameterCount == 0 && it.returnType == String::class.java && it.name.startsWith("get") }
            .sortedBy { it.name }
        for (m in methods) {
            val value = m.invoke(target) as String
            out[m.name] = value
        }
        return out
    }

    @Test
    fun allEnglishAndBanglaStringsAreNonBlankAndInParity() {
        val enProps = extractStringProperties(EnglishStrings)
        val bnProps = extractStringProperties(BanglaStrings)

        assertTrue("Expected substantial HisabStrings catalog", enProps.size > 200)
        assertEquals("EN and BN string property counts must match", enProps.keys, bnProps.keys)

        val blankEn = enProps.filterValues { it.isBlank() }.keys
        val blankBn = bnProps.filterValues { it.isBlank() }.keys
        assertTrue("Blank English keys found: $blankEn", blankEn.isEmpty())
        assertTrue("Blank Bangla keys found: $blankBn", blankBn.isEmpty())
    }

    @Test
    fun banglaStringsRejectBannedLiteralAndAwkwardTerms() {
        val bnProps = extractStringProperties(BanglaStrings)
        val bannedSubstrings = listOf(
            "গাঢ়",
            "গাঢ়",
            "বাকি গেছে",
            "নগদ, বিকাশ, নগদ",
            "ট্রান্সফার",
            "ব্যাংক → নগদ",
        )
        for ((key, value) in bnProps) {
            for (bad in bannedSubstrings) {
                assertFalse("Banned awkward term '$bad' found in BanglaStrings.$key = \"$value\"", value.contains(bad))
            }
        }
        assertFalse("Preview subtitle should not mix English 'AM'", BanglaStrings.fontPreviewRowSub.contains("AM"))
    }

    @Test
    fun approvedTerminologyAndProperBrandNamesArePreserved() {
        assertEquals("ডার্ক মোড", BanglaStrings.themeDarkMode)
        assertEquals("লাইট মোড", BanglaStrings.themeLightMode)
        assertEquals("ডিভাইসের সেটিং অনুসরণ করুন", BanglaStrings.themeSystemMode)
        assertEquals("আয়", BanglaStrings.income)
        assertEquals("খরচ", BanglaStrings.expense)
        assertEquals("টাকা স্থানান্তর", BanglaStrings.transfer)
        assertEquals("মোট ব্যালেন্স", BanglaStrings.totalBalance)
        assertEquals("সাম্প্রতিক লেনদেন", BanglaStrings.recentTransactions)
        assertEquals("আর্থিক বিশ্লেষণ", BanglaStrings.insightsPageTitle)
        assertEquals("পরিশোধের তারিখ", BanglaStrings.dueDate)
        assertEquals("অবশিষ্ট ব্যালেন্স", BanglaStrings.remainingBalance)

        // Brand / technical term preservation
        assertTrue(BanglaStrings.accountsAndWalletsDesc.contains("bKash"))
        assertTrue(BanglaStrings.accountsAndWalletsDesc.contains("Nagad"))
        assertTrue(BanglaStrings.accountsAndWalletsDesc.contains("Rocket"))
        assertTrue(BanglaStrings.appLockPin.contains("PIN"))
        assertTrue(BanglaStrings.fontPreviewRowSub.contains("bKash"))

        // Language switcher helper
        assertEquals(EnglishStrings, stringsFor(AppLanguage.EN))
        assertEquals(BanglaStrings, stringsFor(AppLanguage.BN))
    }

    @Test
    fun formattersProduceNaturalOutputInBothLanguages() {
        // Account types (no Cash/Nagad collision in BN)
        assertEquals("ক্যাশ", BanglaStrings.formatAccountType("CASH"))
        assertEquals("Nagad", BanglaStrings.formatAccountType("NAGAD"))
        assertEquals("bKash", BanglaStrings.formatAccountType("BKASH"))
        assertEquals("Rocket", BanglaStrings.formatAccountType("ROCKET"))
        assertEquals("ক্রেডিট কার্ড", BanglaStrings.formatAccountType("CREDIT_CARD"))
        assertEquals("Credit Card", EnglishStrings.formatAccountType("CREDIT_CARD"))

        // Schedules & budget periods & accent presets
        assertEquals("মাসিক", BanglaStrings.formatSchedule("MONTHLY"))
        assertEquals("Weekly", EnglishStrings.formatSchedule("WEEKLY"))
        assertEquals("বার্ষিক", BanglaStrings.formatSchedule("YEARLY"))
        assertEquals("সাপ্তাহিক", BanglaStrings.formatBudgetPeriod("WEEKLY"))
        assertEquals("Monthly", EnglishStrings.formatBudgetPeriod("MONTHLY"))
        assertEquals("ইলেকট্রিক ব্লু", BanglaStrings.formatAccentPreset("electric"))
        assertEquals("Cyan Teal", EnglishStrings.formatAccentPreset("teal"))

        // Due / Overdue / Card Due / Import / Split / Collection
        assertEquals("Due tomorrow", EnglishStrings.formatDueInDays(1, false))
        assertEquals("Due in 3 days", EnglishStrings.formatDueInDays(3, false))
        assertEquals("আগামীকাল পরিশোধ", BanglaStrings.formatDueInDays(1, true))
        assertEquals("৩ দিন পর পরিশোধ", BanglaStrings.formatDueInDays(3, true))

        assertEquals("Due today", EnglishStrings.formatOverdueDays(0, false))
        assertEquals("1 day overdue", EnglishStrings.formatOverdueDays(1, false))
        assertEquals("4 days overdue", EnglishStrings.formatOverdueDays(4, false))
        assertEquals("আজই পরিশোধের শেষ দিন", BanglaStrings.formatOverdueDays(0, true))
        assertEquals("৪ দিন দেরি হয়েছে", BanglaStrings.formatOverdueDays(4, true))

        assertEquals("প্রতি মাসের ২৫ তারিখ", BanglaStrings.formatCardDueDay(25, true))
        assertEquals("Due on day 25", EnglishStrings.formatCardDueDay(25, false))

        assertEquals("Imported 1 entry", EnglishStrings.formatImportedEntries(1, false))
        assertEquals("Imported 5 entries", EnglishStrings.formatImportedEntries(5, false))
        assertEquals("৫টি লেনদেন ইম্পোর্ট হয়েছে", BanglaStrings.formatImportedEntries(5, true))

        assertEquals("Paid by Rafiq · 1 member", EnglishStrings.formatPaidByMembers("Rafiq", 1, false))
        assertEquals("Paid by Rafiq · 3 members", EnglishStrings.formatPaidByMembers("Rafiq", 3, false))
        assertEquals("পরিশোধ করেছেন: Rafiq · ৩ জন সদস্য", BanglaStrings.formatPaidByMembers("Rafiq", 3, true))

        assertEquals("Collection unlocked: 2 / 6", EnglishStrings.formatCollectionUnlocked(2, 6, false))
        assertEquals("আনলক সম্পন্ন: ২ / ৬", BanglaStrings.formatCollectionUnlocked(2, 6, true))
    }

    @Test
    fun onboardingRendersNaturalBanglaOn360dp() {
        val prefs = UserPreferences(
            language = AppLanguage.BN,
            themeMode = ThemeMode.DARK,
            reducedMotion = true,
            useBanglaDigits = true,
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                OnboardingScreen(
                    prefs = prefs,
                    strings = BanglaStrings,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(com.zakiahasan.hisab.i18n.BanglaOnboardingStrings.welcomeHeadline).assertIsDisplayed()
        composeRule.onNodeWithText(com.zakiahasan.hisab.i18n.BanglaOnboardingStrings.startExperienceCta).assertIsDisplayed()
    }

    @Test
    fun homeDashboardRendersNaturalBanglaOn360dp() {
        val state = HisabUiState(
            ready = true,
            strings = BanglaStrings,
            prefs = UserPreferences(
                language = AppLanguage.BN,
                themeMode = ThemeMode.DARK,
                reducedMotion = true,
                useBanglaDigits = true,
            ),
            accounts = listOf(
                AccountEntity("acc_cash", "Cash", "CASH", "BDT", 0L),
                AccountEntity("acc_bkash", "bKash", "BKASH", "BDT", 0L),
            ),
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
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
        composeRule.waitForIdle()
        composeRule.onNodeWithText(BanglaStrings.totalBalance).assertIsDisplayed()
        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasText(BanglaStrings.recentTransactions))
        composeRule.onNodeWithText(BanglaStrings.recentTransactions).assertIsDisplayed()
    }

    @Test
    fun planHubRendersNaturalBanglaTabsOn360dp() {
        val state = HisabUiState(
            ready = true,
            strings = BanglaStrings,
            prefs = UserPreferences(
                language = AppLanguage.BN,
                themeMode = ThemeMode.DARK,
                reducedMotion = true,
                useBanglaDigits = true,
            ),
            accounts = listOf(AccountEntity("acc_cash", "Cash", "CASH", "BDT", 0L)),
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                PlanHubScreen(
                    state = state,
                    onToggleZeroBased = {},
                    onSaveBudget = {},
                    onDeleteBudget = {},
                    onSaveBill = {},
                    onMarkBillPaid = {},
                    onDeleteBill = {},
                    onSaveDebt = {},
                    onRepayDebt = { _, _, _ -> },
                    onDeleteDebt = {},
                    onSaveGoal = {},
                    onAdjustGoal = { _, _ -> },
                    onDeleteGoal = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(BanglaStrings.tabBudgets).assertIsDisplayed()
        composeRule.onNodeWithText(BanglaStrings.tabBills).assertIsDisplayed()
        composeRule.onNodeWithText(BanglaStrings.tabDebts).assertIsDisplayed()
        composeRule.onNodeWithText(BanglaStrings.tabGoals).assertIsDisplayed()
    }

    @Test
    fun settingsRendersNaturalBanglaWithPinAndThemeLabelsOn360dp() {
        val state = HisabUiState(
            ready = true,
            strings = BanglaStrings,
            prefs = UserPreferences(
                language = AppLanguage.BN,
                themeMode = ThemeMode.DARK,
                reducedMotion = true,
                useBanglaDigits = true,
            ),
            accounts = listOf(
                AccountEntity("acc_cash", "Cash", "CASH", "BDT", 0L),
                AccountEntity("acc_nagad", "Nagad", "NAGAD", "BDT", 0L),
            ),
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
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
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_experience_profile_card").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasText(BanglaStrings.themeDark))
        composeRule.onNodeWithText(BanglaStrings.appearance).assertIsDisplayed()
        composeRule.onNodeWithText(BanglaStrings.themeDark).assertIsDisplayed()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasText(BanglaStrings.setPin))
        composeRule.onNodeWithText(BanglaStrings.setPin).assertIsDisplayed()
    }
}
