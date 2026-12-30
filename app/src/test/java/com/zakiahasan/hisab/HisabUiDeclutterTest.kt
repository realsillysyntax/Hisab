package com.zakiahasan.hisab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.stringsFor
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.onboarding.OnboardingScreen
import com.zakiahasan.hisab.ui.onboarding.OnboardingStep
import com.zakiahasan.hisab.ui.screens.HomeDashboardScreen
import com.zakiahasan.hisab.ui.screens.MoreHubScreen
import com.zakiahasan.hisab.ui.screens.SettingsScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HisabUiDeclutterTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleAccounts(): List<AccountEntity> = listOf(
        AccountEntity(id = "acc_cash", name = "Cash", accountType = "CASH", openingBalanceMinor = 500000L),
    )

    @Test
    fun homeDashboardHidesOfflineOnlyPillWhenIdleInBangla() {
        val bn = stringsFor(AppLanguage.BN)
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.BN,
                themeMode = ThemeMode.DARK,
                useBanglaDigits = true,
            ),
            strings = bn,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 500000L),
            liquidBalanceMinor = 500000L,
            isSyncing = false,
            syncError = null,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onOpenAccounts = {},
                    onRetrySync = {},
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_sync_status_chip").assertDoesNotExist()
        composeRule.onNodeWithText(bn.offlineOnlyStatus).assertDoesNotExist()
    }

    @Test
    fun homeDashboardHidesOfflineOnlyPillWhenIdleInEnglish() {
        val en = stringsFor(AppLanguage.EN)
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.EN,
                themeMode = ThemeMode.DARK,
            ),
            strings = en,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 500000L),
            liquidBalanceMinor = 500000L,
            isSyncing = false,
            syncError = null,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onOpenAccounts = {},
                    onRetrySync = {},
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_sync_status_chip").assertDoesNotExist()
        composeRule.onNodeWithText(en.offlineOnlyStatus).assertDoesNotExist()
    }

    @Test
    fun moreHubOmitsGuestAndOfflineDeviceOnlyBanners() {
        val bn = stringsFor(AppLanguage.BN)
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.BN,
                themeMode = ThemeMode.DARK,
                guestModeEnabled = true,
                useBanglaDigits = true,
            ),
            strings = bn,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 500000L),
            liquidBalanceMinor = 500000L,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true) {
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
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("more_sync_summary_card").assertIsDisplayed()
        composeRule.onNodeWithText(bn.offlineOnlyStatus).assertDoesNotExist()
        composeRule.onNodeWithText(bn.guestModeActive).assertDoesNotExist()
        composeRule.onNodeWithText(bn.moreHubSubtitle).assertDoesNotExist()
    }

    @Test
    fun settingsScreenOmitsVerboseGuestOfflineAndDisclaimerCopy() {
        val en = stringsFor(AppLanguage.EN)
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.EN,
                themeMode = ThemeMode.DARK,
                guestModeEnabled = true,
            ),
            strings = en,
            accounts = sampleAccounts(),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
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
                    onExportJsonBackup = { "" },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(en.offlineOnlyStatus).assertDoesNotExist()
        composeRule.onNodeWithText(en.guestModeActive).assertDoesNotExist()
        composeRule.onNodeWithText(en.guestModeNote).assertDoesNotExist()
        composeRule.onNodeWithText(en.hisabIdSignInNote).assertDoesNotExist()
        composeRule.onNodeWithText(en.manualTrackingNote).assertDoesNotExist()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_section_about"))
        composeRule.onNodeWithTag("settings_section_about").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(en.aboutDescription))
        composeRule.onNodeWithText(en.aboutDescription).assertIsDisplayed()
        composeRule.onNodeWithText(en.rewardsNote).assertDoesNotExist()
        composeRule.onNodeWithText(en.localOnlyNotice).assertDoesNotExist()
    }

    @Test
    fun onboardingFinishStepOmitsGuestModeNote() {
        val en = stringsFor(AppLanguage.EN)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                OnboardingScreen(
                    prefs = UserPreferences(language = AppLanguage.EN, themeMode = ThemeMode.DARK),
                    strings = en,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { _, _ -> },
                    initialOnboardingStep = OnboardingStep.SIGN_IN_FINISH,
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("continue_guest_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(en.guestModeNote).assertDoesNotExist()
    }
}
