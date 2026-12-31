package com.zakiahasan.hisab

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.test.core.app.ApplicationProvider
import com.zakiahasan.hisab.core.AppCheckProviderMode
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.FinancialPeriodWindow
import com.zakiahasan.hisab.core.MonthlyReport
import com.zakiahasan.hisab.core.ProfilePictureHelper
import com.zakiahasan.hisab.core.configureAppCheck
import com.zakiahasan.hisab.core.lastAppCheckDiagnostic
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.AiFinancialSnapshot
import com.zakiahasan.hisab.data.remote.HisabAiAgent
import com.zakiahasan.hisab.data.remote.HisabAuthManager
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.stringsFor
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.ai.AiChatMessage
import com.zakiahasan.hisab.ui.ai.AiIntent
import com.zakiahasan.hisab.ui.ai.AiRole
import com.zakiahasan.hisab.ui.components.MonthlyReportHubSection
import com.zakiahasan.hisab.ui.screens.HomeDashboardScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w320dp-h800dp-xxhdpi")
class HisabProductionRepairTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeAppCheckException(message: String) : RuntimeException(message)

    private fun sampleSnapshot(language: AppLanguage = AppLanguage.EN): AiFinancialSnapshot =
        AiFinancialSnapshot(
            currencyCode = "BDT",
            language = language,
            useBanglaDigits = false,
            liquidBalanceMinor = 500_000L,
            monthIncomeMinor = 1_000_000L,
            monthExpenseMinor = 350_000L,
            prevMonthExpenseMinor = 280_000L,
            accounts = emptyList(),
            categories = emptyList(),
            budgets = emptyList(),
            budgetSpentMap = emptyMap(),
            goals = emptyList(),
            bills = emptyList(),
            debts = emptyList(),
            recentTransactions = emptyList(),
            budgetAnalysis = null,
            nowMillis = 1_798_704_000_000L,
            timeZone = TimeZone.getTimeZone("UTC"),
        )

    private fun assertSingleLineText(label: String) {
        val node = composeRule.onNodeWithText(label, useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .fetchSemanticsNode()

        val textLayouts = mutableListOf<TextLayoutResult>()
        val action = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)
        assertTrue("Expected text layout semantics action on '$label'", action?.action != null)
        action!!.action!!.invoke(textLayouts)
        assertTrue("Expected non-empty TextLayoutResult for '$label'", textLayouts.isNotEmpty())
        assertEquals(
            "Expected '$label' to render on 1 line, got ${textLayouts.first().lineCount}",
            1,
            textLayouts.first().lineCount,
        )
    }

    @Test
    fun authCancellationClassificationDistinguishesNormalVsConfigErrors() {
        val normalCancel = HisabAuthManager.classifyCancellationMessage(
            GetCredentialCancellationException("User cancelled the dialog"),
        )
        assertTrue(normalCancel.contains("cancelled", ignoreCase = true))
        assertFalse(normalCancel.contains("SHA-1", ignoreCase = true))

        val configCancel = HisabAuthManager.classifyCancellationMessage(
            GetCredentialCancellationException("[28444] Developer console is not set up correctly"),
        )
        assertTrue(configCancel.contains("SHA-1", ignoreCase = true))
    }

    @Test
    fun credentialPhotoIsolationPreventsCrossAccountLeak() {
        assertNull(HisabAuthManager.lastCredentialPhotoUrlFor("uid_alpha"))
    }

    @Test
    fun shouldRetainCachedPhotoProtectsSameUidAndRejectsDifferentAccount() {
        val url = "https://lh3.googleusercontent.com/a/user1=s96-c"
        assertTrue(ProfilePictureHelper.shouldRetainCachedPhoto("uid_1", url, "uid_1"))
        // Legacy cache written before UID tracking existed is still retained safely on upgrade.
        assertTrue(ProfilePictureHelper.shouldRetainCachedPhoto("", url, "uid_1"))
        // Different account must never inherit previous account's cached photo.
        assertFalse(ProfilePictureHelper.shouldRetainCachedPhoto("uid_1", url, "uid_2"))
        // Blank URL or blank current UID must never retain.
        assertFalse(ProfilePictureHelper.shouldRetainCachedPhoto("uid_1", "", "uid_1"))
        assertFalse(ProfilePictureHelper.shouldRetainCachedPhoto("uid_1", url, ""))
    }

    @Test
    fun isAppCheckErrorWalksNestedCauseChainAndDetectsAppCheckClass() {
        val deep = RuntimeException(
            "Top wrapper",
            IllegalStateException(
                "Middle wrapper",
                IllegalArgumentException("Firebase App Check token is invalid."),
            ),
        )
        assertTrue(HisabAiAgent.isAppCheckError(deep))

        val byClassName = FakeAppCheckException("Forbidden request")
        assertTrue(HisabAiAgent.isAppCheckError(byClassName))

        assertFalse(HisabAiAgent.isAppCheckError(RuntimeException("Socket timeout waiting for server")))
        assertFalse(HisabAiAgent.isAppCheckError(IllegalStateException("Network unavailable")))
    }

    @Test
    fun classifyAiErrorMessageHandlesAllErrorClassesInEnglishAndBangla() {
        val appCheckErr = RuntimeException("Firebase App Check token is invalid.")
        val appCheckEn = HisabAiAgent.classifyAiErrorMessage(appCheckErr, isBn = false, fallback = "fb")
        val appCheckBn = HisabAiAgent.classifyAiErrorMessage(appCheckErr, isBn = true, fallback = "fb")
        assertTrue(appCheckEn.contains("App Check", ignoreCase = true))
        assertTrue(appCheckEn.contains("Manage debug tokens", ignoreCase = true))
        assertTrue(appCheckBn.contains("App Check"))

        val timeoutEn = HisabAiAgent.classifyAiErrorMessage(
            RuntimeException("Request timeout deadline exceeded"),
            isBn = false,
            fallback = "fb",
        )
        assertTrue(timeoutEn.contains("timed out", ignoreCase = true))

        val quotaBn = HisabAiAgent.classifyAiErrorMessage(
            RuntimeException("HTTP 429 RESOURCE_EXHAUSTED quota"),
            isBn = true,
            fallback = "fb",
        )
        assertTrue(quotaBn.contains("সীমা"))

        val netEn = HisabAiAgent.classifyAiErrorMessage(
            RuntimeException("Unable to resolve host generativelanguage.googleapis.com"),
            isBn = false,
            fallback = "fb",
        )
        assertTrue(netEn.contains("Network", ignoreCase = true))

        val deniedEn = HisabAiAgent.classifyAiErrorMessage(
            RuntimeException("HTTP 403 PERMISSION_DENIED"),
            isBn = false,
            fallback = "fb",
        )
        assertTrue(deniedEn.contains("denied", ignoreCase = true))

        assertEquals(
            "Custom fallback",
            HisabAiAgent.classifyAiErrorMessage(RuntimeException("Odd glitch"), isBn = false, fallback = "Custom fallback"),
        )
    }

    @Test
    fun parseAgentResponseJsonHandlesSuccessMalformedAndRetryQuery() {
        val validJson = """
            {
              "replyText": "Your spending this month is 3,500 BDT.",
              "intent": "ANALYZE_SPENDING",
              "isFactGrounded": true,
              "isSuggestion": false,
              "needsClarification": false,
              "highlights": ["Food: 2,000 BDT", "Transport: 1,500 BDT"],
              "categorySummary": []
            }
        """.trimIndent()
        val parsed = HisabAiAgent.parseAgentResponseJson(validJson, sampleSnapshot(), "gemini-4-hydrogen")
        assertEquals(AiIntent.ANALYZE_SPENDING, parsed.intent)
        assertTrue(parsed.isFactGrounded)
        assertEquals(2, parsed.highlights.size)

        var threwCleanly = false
        try {
            HisabAiAgent.parseAgentResponseJson("{not-json", sampleSnapshot(), "gemini-4-hydrogen")
        } catch (e: IllegalStateException) {
            threwCleanly = e.message.orEmpty().contains("unreadable", ignoreCase = true)
        }
        assertTrue(threwCleanly)

        val errMsg = AiChatMessage(
            id = "e1",
            role = AiRole.ERROR,
            text = "Temporary failure",
            retryQuery = "Summarize my spending",
        )
        assertEquals("Summarize my spending", errMsg.retryQuery)
    }

    @Test
    fun configureAppCheckRecordsDiagnosticStateWithoutCrashing() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        configureAppCheck(ctx, Intent())
        val diag = lastAppCheckDiagnostic
        assertEquals(
            if (BuildConfig.DEBUG) AppCheckProviderMode.DEBUG else AppCheckProviderMode.RELEASE,
            diag.mode,
        )
    }

    @Test
    fun dashboardHeaderStudentBadgeRendersOnSingleLineAt320dpWhileSyncing() {
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.EN,
                experienceProfile = ExperienceProfile.STUDENT,
                onboardingCompleted = true,
            ),
            strings = stringsFor(AppLanguage.EN),
            isSyncing = true,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(
                themeMode = ThemeMode.LIGHT,
                experienceProfile = ExperienceProfile.STUDENT,
            ) {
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

        composeRule.onNodeWithTag("home_header_profile_badge", useUnmergedTree = true).assertIsDisplayed()
        assertSingleLineText("Student")
    }

    @Test
    fun dashboardHeaderProfessionalLabelRendersOnSingleLineAt320dp() {
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.EN,
                experienceProfile = ExperienceProfile.PROFESSIONAL,
                onboardingCompleted = true,
            ),
            strings = stringsFor(AppLanguage.EN),
            isSyncing = true,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(
                themeMode = ThemeMode.LIGHT,
                experienceProfile = ExperienceProfile.PROFESSIONAL,
            ) {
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

        composeRule.onNodeWithTag("home_header_profile_badge", useUnmergedTree = true).assertIsDisplayed()
        val expectedTitle = state.profileConfig.title(state.strings)
        assertSingleLineText(expectedTitle)
    }

    @Test
    fun dashboardHeaderBanglaStudentLabelRendersOnSingleLineAt320dp() {
        val bnState = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.BN,
                experienceProfile = ExperienceProfile.STUDENT,
                onboardingCompleted = true,
            ),
            strings = stringsFor(AppLanguage.BN),
            isSyncing = true,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(
                themeMode = ThemeMode.LIGHT,
                isBangla = true,
                experienceProfile = ExperienceProfile.STUDENT,
            ) {
                HomeDashboardScreen(
                    state = bnState,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                )
            }
        }

        composeRule.onNodeWithTag("home_header_profile_badge", useUnmergedTree = true).assertIsDisplayed()
        val expectedBnTitle = bnState.profileConfig.title(bnState.strings)
        assertSingleLineText(expectedBnTitle)
    }

    @Test
    fun monthlyReportPartialFirstMonthBadgeRendersCleanlyAt320dp() {
        val window = FinancialPeriodWindow(
            monthKey = "2026-12",
            year = 2026,
            monthIndex = 12,
            startMillis = 1_797_292_800_000L, // Dec 15 2026 UTC
            endExclusiveMillis = 1_798_761_600_000L, // Jan 1 2027 UTC
            calendarStartMillis = 1_796_083_200_000L,
            calendarEndExclusiveMillis = 1_798_761_600_000L,
            isPartialInitialMonth = true,
            totalDaysInWindow = 17,
            remainingDaysInWindow = 2,
        )
        val report = MonthlyReport(
            monthKey = "2026-12",
            year = 2026,
            monthIndex = 12,
            window = window,
            incomeMinor = 100_000L,
            personalExpenseMinor = 40_000L,
            sharedExpenseShareMinor = 0L,
            totalExpenseMinor = 40_000L,
            netFlowMinor = 60_000L,
            savingsMinor = 60_000L,
            budgetLimitMinor = 80_000L,
            budgetSpentMinor = 40_000L,
            transactionCount = 3,
            avgDailySpendMinor = 2_500L,
            highestCategory = null,
            categoryBreakdown = emptyList(),
            dailySeries = emptyList(),
            matchingTransactions = emptyList(),
            fromPersistedSnapshot = true,
        )
        val s = stringsFor(AppLanguage.EN)
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, onboardingCompleted = true),
            strings = s,
            monthlyReports = listOf(report),
            activePeriodWindow = window,
            clockNowMillis = 1_798_704_000_000L,
            timeZoneId = "UTC",
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                MonthlyReportHubSection(state = state)
            }
        }

        composeRule.onNodeWithText(s.partialFirstMonthBadge, substring = true, useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText(s.snapshotArchivedNote, substring = true, useUnmergedTree = true)
            .assertIsDisplayed()
    }
}
