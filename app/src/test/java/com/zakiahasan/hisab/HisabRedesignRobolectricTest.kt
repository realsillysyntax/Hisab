package com.zakiahasan.hisab

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.zakiahasan.hisab.data.local.HisabDatabase
import com.zakiahasan.hisab.data.local.PreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.security.MessageDigest
import com.zakiahasan.hisab.core.SafeToSpendBreakdown
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.JournalEntryEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.stringsFor
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.screens.AccountsScreen
import com.zakiahasan.hisab.ui.screens.HomeDashboardScreen
import com.zakiahasan.hisab.ui.screens.InsightsScreen
import com.zakiahasan.hisab.ui.screens.JournalScreen
import com.zakiahasan.hisab.ui.screens.LedgerScreen
import com.zakiahasan.hisab.ui.screens.MoreHubScreen
import com.zakiahasan.hisab.ui.screens.PlanHubScreen
import com.zakiahasan.hisab.ui.screens.SettingsScreen
import com.zakiahasan.hisab.ui.screens.SharedSplitterScreen
import com.zakiahasan.hisab.ui.screens.TransactionEntrySheet
import com.zakiahasan.hisab.ui.components.HisabSegmentedSelector
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.onboarding.OnboardingScreen
import com.zakiahasan.hisab.ui.security.PinLockScreen
import com.zakiahasan.hisab.ui.splash.BrandedSplashScreen
import androidx.compose.ui.graphics.Color
import com.zakiahasan.hisab.ui.components.HisabChartContainer
import com.zakiahasan.hisab.ui.components.HisabChartTableRow
import com.zakiahasan.hisab.ui.components.HisabErrorState
import com.zakiahasan.hisab.ui.components.HisabHeroGlassCard
import com.zakiahasan.hisab.ui.components.HisabMetricBadge
import com.zakiahasan.hisab.ui.components.HisabSearchField
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.MetricTone
import com.zakiahasan.hisab.ui.theme.DarkBackground
import com.zakiahasan.hisab.ui.theme.DarkSurface
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.LightBackground
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import com.zakiahasan.hisab.ui.theme.PlaytimeFontFamily
import com.zakiahasan.hisab.ui.theme.PurnoPranFontFamily
import com.zakiahasan.hisab.ui.theme.SymbolFallbackFontFamily
import com.zakiahasan.hisab.ui.theme.ThemeMode
import com.zakiahasan.hisab.ui.theme.hisabMixedScriptString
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
class HisabRedesignRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleCategories() = listOf(
        CategoryEntity("cat_food", "Food", "খাবার", "EXPENSE", "restaurant", 0xFFFF786E),
        CategoryEntity("cat_salary", "Salary", "বেতন", "INCOME", "payments", 0xFF35D6A1),
    )

    private fun sampleAccounts() = listOf(
        AccountEntity("acc_cash", "Cash Wallet", "CASH", "BDT", 5000000L),
        AccountEntity("acc_bkash", "bKash Personal", "BKASH", "BDT", 1200000L),
    )

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun bottomBarHasZeroOverlapAndMinimum48dpTargetsAt360dpEnglish() {
        val en = stringsFor(AppLanguage.EN)
        val labels = mapOf(
            HisabTab.HOME to en.navHome,
            HisabTab.LEDGER to en.navLedger,
            HisabTab.INSIGHTS to en.navInsights,
            HisabTab.MORE to en.navMore,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = false) {
                HisabBottomBar(
                    currentTab = HisabTab.HOME,
                    tabLabels = labels,
                    addContentDescription = en.newTransaction,
                    onSelectTab = {},
                    onAddClick = {},
                )
            }
        }
        composeRule.waitForIdle()

        val homeBounds = composeRule.onNodeWithTag("nav_home").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val ledgerBounds = composeRule.onNodeWithTag("nav_ledger").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val fabBounds = composeRule.onNodeWithTag("fab_quick_add").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val insightsBounds = composeRule.onNodeWithTag("nav_insights").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val moreBounds = composeRule.onNodeWithTag("nav_more").assertIsDisplayed().fetchSemanticsNode().boundsInRoot

        assertTrue("Home must end before Ledger starts", homeBounds.right <= ledgerBounds.left + 0.5f)
        assertTrue("Ledger must NOT overlap centered Add button", ledgerBounds.right <= fabBounds.left + 0.5f)
        assertTrue("Centered Add button must NOT overlap Insights", fabBounds.right <= insightsBounds.left + 0.5f)
        assertTrue("Insights must end before More starts", insightsBounds.right <= moreBounds.left + 0.5f)

        val minTargetPx = with(composeRule.density) { 48.dp.toPx() }
        listOf(homeBounds, ledgerBounds, fabBounds, insightsBounds, moreBounds).forEach { b ->
            assertTrue("Touch target height ${b.height} < 48dp ($minTargetPx px)", b.height >= minTargetPx - 0.5f)
            assertTrue("Touch target width ${b.width} < 48dp ($minTargetPx px)", b.width >= minTargetPx - 0.5f)
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun bottomBarHasZeroOverlapAt360dpBangla() {
        val bn = stringsFor(AppLanguage.BN)
        val labels = mapOf(
            HisabTab.HOME to bn.navHome,
            HisabTab.LEDGER to bn.navLedger,
            HisabTab.INSIGHTS to bn.navInsights,
            HisabTab.MORE to bn.navMore,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT, isBangla = true) {
                HisabBottomBar(
                    currentTab = HisabTab.INSIGHTS,
                    tabLabels = labels,
                    addContentDescription = bn.newTransaction,
                    onSelectTab = {},
                    onAddClick = {},
                )
            }
        }
        composeRule.waitForIdle()

        val ledgerBounds = composeRule.onNodeWithTag("nav_ledger").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val fabBounds = composeRule.onNodeWithTag("fab_quick_add").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val insightsBounds = composeRule.onNodeWithTag("nav_insights").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val moreBounds = composeRule.onNodeWithTag("nav_more").assertIsDisplayed().fetchSemanticsNode().boundsInRoot

        assertTrue(ledgerBounds.right <= fabBounds.left + 0.5f)
        assertTrue(fabBounds.right <= insightsBounds.left + 0.5f)
        assertTrue(insightsBounds.right <= moreBounds.left + 0.5f)
    }

    @Test
    @Config(qualifiers = "w393dp-h851dp-xxhdpi")
    fun bottomBarFitsCleanlyAt393dp() {
        val en = stringsFor(AppLanguage.EN)
        val labels = mapOf(
            HisabTab.HOME to en.navHome,
            HisabTab.LEDGER to en.navLedger,
            HisabTab.INSIGHTS to en.navInsights,
            HisabTab.MORE to en.navMore,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                HisabBottomBar(
                    currentTab = HisabTab.MORE,
                    tabLabels = labels,
                    addContentDescription = en.newTransaction,
                    onSelectTab = {},
                    onAddClick = {},
                )
            }
        }
        composeRule.waitForIdle()

        val ledgerBounds = composeRule.onNodeWithTag("nav_ledger").fetchSemanticsNode().boundsInRoot
        val fabBounds = composeRule.onNodeWithTag("fab_quick_add").fetchSemanticsNode().boundsInRoot
        val insightsBounds = composeRule.onNodeWithTag("nav_insights").fetchSemanticsNode().boundsInRoot
        assertTrue(ledgerBounds.right <= fabBounds.left + 0.5f)
        assertTrue(fabBounds.right <= insightsBounds.left + 0.5f)
    }

    @Test
    fun homeDashboardRendersEmptyStateAndBanglaNotifications() {
        val bnStrings = stringsFor(AppLanguage.BN)
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.BN, themeMode = ThemeMode.DARK, useBanglaDigits = true),
            strings = bnStrings,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 5000000L, "acc_bkash" to 1200000L),
            liquidBalanceMinor = 6200000L,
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
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(bnStrings.appTitle).assertIsDisplayed()
        composeRule.onNodeWithText("৳৬২,০০০").assertIsDisplayed()
        composeRule.onNodeWithTag("safe_to_spend_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("notifications_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(bnStrings.noNotifications).assertIsDisplayed()
    }

    @Test
    fun homeDashboardRendersAllFiveQuickActionsAndBalanceInLightTheme() {
        val enStrings = stringsFor(AppLanguage.EN)
        var privacyToggled = false
        var observedDarkFlag = true
        var observedBackground = LightBackground
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, themeMode = ThemeMode.LIGHT),
            strings = enStrings,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 4000000L, "acc_bkash" to 1000000L),
            liquidBalanceMinor = 5000000L,
            monthIncomeMinor = 6000000L,
            monthExpenseMinor = 1000000L,
            safeToSpend = SafeToSpendBreakdown(5000000L, 0L, 0L, null, 10, 500000L),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                val extra = LocalHisabExtraColors.current
                observedDarkFlag = extra.isDark
                observedBackground = extra.background
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = { privacyToggled = true },
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        assertFalse(observedDarkFlag)
        assertEquals(LightBackground, observedBackground)
        composeRule.onNodeWithText("৳50,000").assertIsDisplayed()
        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("quick_expense_btn"))
        composeRule.onNodeWithTag("quick_expense_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_income_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_transfer_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_receipt_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_voice_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("toggle_privacy_button").performClick()
        composeRule.waitForIdle()
        assertTrue(privacyToggled)
    }

    @Test
    fun ledgerScreenGroupsByDayAndFiltersSearch() {
        val s = stringsFor(AppLanguage.EN)
        val now = System.currentTimeMillis()
        val txs = listOf(
            TransactionEntity(
                id = "tx1",
                txType = "EXPENSE",
                amountMinor = 25000L,
                reportingAmountMinor = 25000L,
                categoryId = "cat_food",
                accountId = "acc_cash",
                txTimestampMillis = now,
                description = "Kacchi Lunch",
                merchant = "Sultan Dine",
            ),
            TransactionEntity(
                id = "tx2",
                txType = "INCOME",
                amountMinor = 500000L,
                reportingAmountMinor = 500000L,
                categoryId = "cat_salary",
                accountId = "acc_bkash",
                txTimestampMillis = now,
                description = "Client Retainer",
            ),
        )
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            categories = sampleCategories(),
            transactions = txs,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                LedgerScreen(
                    state = state,
                    onEditTransaction = {},
                    onDeleteTransaction = {},
                    onDuplicateTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(s.today).assertIsDisplayed()
        composeRule.onNodeWithText("Kacchi Lunch").assertIsDisplayed()
        composeRule.onNodeWithText("Client Retainer").assertIsDisplayed()

        composeRule.onNodeWithTag("ledger_search_input").performTextInput("Kacchi")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Kacchi Lunch").assertIsDisplayed()
        composeRule.onNodeWithText("Client Retainer").assertDoesNotExist()
    }

    @Test
    fun planHubShowsDistinctBudgetStatusesAndBackAction() {
        val s = stringsFor(AppLanguage.EN)
        var backed = false
        val budgets = listOf(
            BudgetEntity("b1", "Groceries", "cat_food", "MONTHLY", 100000L),
            BudgetEntity("b2", "Dining", "cat_food", "MONTHLY", 100000L),
            BudgetEntity("b3", "Transport", "cat_food", "MONTHLY", 100000L),
        )
        val state = HisabUiState(
            strings = s,
            budgets = budgets,
            budgetSpentMap = mapOf("b1" to 30000L, "b2" to 85000L, "b3" to 115000L),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                PlanHubScreen(
                    state = state,
                    onBack = { backed = true },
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

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(s.budgetHealthy))
        composeRule.onNodeWithText(s.budgetHealthy).assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(s.budgetApproaching))
        composeRule.onNodeWithText(s.budgetApproaching).assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(s.budgetExceeded))
        composeRule.onNodeWithText(s.budgetExceeded).assertIsDisplayed()

        composeRule.onNodeWithTag("plan_back_button").performClick()
        assertTrue(backed)
    }

    @Test
    fun insightsScreenSeparatesSplitterAndShowsInsufficientDataNotice() {
        val s = stringsFor(AppLanguage.EN)
        var openedSplitter = false
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            transactions = emptyList(),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                InsightsScreen(
                    state = state,
                    onExportCsv = { "" },
                    onOpenSplitter = { openedSplitter = true },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(s.insufficientAnalyticsTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("open_splitter_button"))
        composeRule.onNodeWithTag("open_splitter_button").performClick()
        composeRule.waitForIdle()
        assertTrue(openedSplitter)
    }

    @Test
    fun moreHubRoutesToAllSecondaryDestinations() {
        val s = stringsFor(AppLanguage.EN)
        val visited = mutableListOf<String>()
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                MoreHubScreen(
                    state = state,
                    onOpenPlan = { visited.add("plan_$it") },
                    onOpenJournal = { visited.add("journal") },
                    onOpenAccounts = { visited.add("accounts") },
                    onOpenRecurring = { visited.add("recurring") },
                    onOpenSharedSplitter = { visited.add("splitter") },
                    onOpenSettings = { visited.add("settings") },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("more_item_plan").performClick()
        composeRule.onNodeWithTag("more_item_recurring").performClick()
        composeRule.onNodeWithTag("more_item_journal").performClick()
        composeRule.onNodeWithTag("more_item_splitter").performClick()
        composeRule.onNodeWithTag("more_hub_list").performScrollToNode(hasTestTag("more_item_settings"))
        composeRule.onNodeWithTag("more_item_accounts").performClick()
        composeRule.onNodeWithTag("more_item_settings").performClick()
        composeRule.waitForIdle()

        assertEquals(listOf("plan_0", "recurring", "journal", "splitter", "accounts", "settings"), visited)
    }

    @Test
    fun journalAndAccountsScreensSupportBackAndRenderEntries() {
        val s = stringsFor(AppLanguage.EN)
        var backedJournal = false
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 5000000L, "acc_bkash" to 1200000L),
            journal = listOf(
                JournalEntryEntity("j1", "Monthly Review", "Kept food spending steady.", "MINDFUL", System.currentTimeMillis()),
            ),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                JournalScreen(
                    state = state,
                    onBack = { backedJournal = true },
                    onSaveEntry = {},
                    onDeleteEntry = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Monthly Review").assertIsDisplayed()
        composeRule.onNodeWithTag("journal_back_button").performClick()
        assertTrue(backedJournal)
    }

    @Test
    fun accountsScreenDisplaysWalletsAndBackButton() {
        val s = stringsFor(AppLanguage.EN)
        var backedAccounts = false
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 5000000L, "acc_bkash" to 1200000L),
            liquidBalanceMinor = 6200000L,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                AccountsScreen(
                    state = state,
                    onBack = { backedAccounts = true },
                    onSaveAccount = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Cash Wallet").assertIsDisplayed()
        composeRule.onNodeWithText("bKash Personal").assertIsDisplayed()
        composeRule.onNodeWithTag("accounts_back_button").performClick()
        assertTrue(backedAccounts)
    }

    @Test
    fun transactionEntrySheetKeepsSaveButtonPinnedAndEvaluatesAmount() {
        val s = stringsFor(AppLanguage.EN)
        var savedTx: TransactionEntity? = null
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            categories = sampleCategories(),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                TransactionEntrySheet(
                    state = state,
                    onDismiss = {},
                    onSave = { savedTx = it },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("save_tx_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tx_amount_input").performTextInput("120+80")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_tx_button").performClick()
        composeRule.waitForIdle()

        assertNotNull(savedTx)
        assertEquals(20000L, savedTx?.amountMinor)
    }

    @Test
    fun sharedSplitterScreenRendersStandalone() {
        val s = stringsFor(AppLanguage.EN)
        val state = HisabUiState(strings = s, ready = true)

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                SharedSplitterScreen(state = state, onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(s.sharedSettlement).assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText(s.addMemberExpense).fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun pinLockScreenAcceptsFourDigitsAndShowsErrorOnFailure() {
        val s = stringsFor(AppLanguage.EN)
        var attemptCount = 0
        var lastPin = ""

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                PinLockScreen(
                    strings = s,
                    onUnlockAttempt = { pin ->
                        attemptCount++
                        lastPin = pin
                        pin == "2468"
                    },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pin_key_1").performClick()
        composeRule.onNodeWithTag("pin_key_2").performClick()
        composeRule.onNodeWithTag("pin_key_3").performClick()
        composeRule.onNodeWithTag("pin_key_4").performClick()
        composeRule.waitForIdle()

        assertEquals(1, attemptCount)
        assertEquals("1234", lastPin)
        composeRule.onNodeWithText(s.wrongPin).assertIsDisplayed()
    }

    @Test
    fun customFontsLoadFromResourcesAndScriptAwareTypographyWorksInBothLanguages() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        val playtimeTf = ResourcesCompat.getFont(context, R.font.playtime_oblique)
        val purnoPranTf = ResourcesCompat.getFont(context, R.font.li_purno_pran_unicode)
        val purnoPranItalicTf = ResourcesCompat.getFont(context, R.font.li_purno_pran_unicode_italic)
        assertNotNull("PlaytimeOblique.ttf must load from res/font", playtimeTf)
        assertNotNull("Li Purno Pran Unicode.ttf must load from res/font", purnoPranTf)
        assertNotNull("Li Purno Pran Unicode Italic.ttf must load from res/font", purnoPranItalicTf)

        // Verify distinct loaded Typeface instances & raw TTF header magic bytes (0x00010000)
        assertTrue(playtimeTf != purnoPranTf)
        assertTrue(playtimeTf != android.graphics.Typeface.DEFAULT)
        assertTrue(purnoPranTf != android.graphics.Typeface.DEFAULT)
        listOf(
            R.font.playtime_oblique,
            R.font.li_purno_pran_unicode,
            R.font.li_purno_pran_unicode_italic,
        ).forEach { resId ->
            context.resources.openRawResource(resId).use { stream ->
                val header = ByteArray(4)
                assertEquals(4, stream.read(header))
                assertTrue(
                    "Invalid TTF sfnt header for $resId",
                    header.contentEquals(byteArrayOf(0x00, 0x01, 0x00, 0x00)),
                )
            }
        }

        // Verify script-aware AnnotatedString routing for mixed Bangla-English strings
        val mixedText = "Hisab-হিসাব · ৳৫০,০০০ − €10"
        val annotated = hisabMixedScriptString(mixedText)
        val spans = annotated.spanStyles
        assertTrue(
            "English Latin spans must use PlaytimeFontFamily",
            spans.any { annotated.text.substring(it.start, it.end) == "Hisab" && it.item.fontFamily == PlaytimeFontFamily }
        )
        assertTrue(
            "Bangla script spans must use PurnoPranFontFamily",
            spans.any { annotated.text.substring(it.start, it.end) == "হিসাব" && it.item.fontFamily == PurnoPranFontFamily }
        )
        assertTrue(
            "Taka symbol & Bangla digits must use PurnoPranFontFamily",
            spans.any { annotated.text.substring(it.start, it.end) == "৳৫০" && it.item.fontFamily == PurnoPranFontFamily }
        )
        assertTrue(
            "Missing math/currency symbols must use SymbolFallbackFontFamily",
            spans.any { annotated.text.substring(it.start, it.end) == "−" && it.item.fontFamily == SymbolFallbackFontFamily }
        )

        // Verify MaterialTheme.typography switches primary font between English & Bangla while rendering mixed text
        var englishBodyFamily: androidx.compose.ui.text.font.FontFamily? = null
        var banglaBodyFamily: androidx.compose.ui.text.font.FontFamily? = null
        val isBanglaState = androidx.compose.runtime.mutableStateOf(false)

        composeRule.setContent {
            val isBn = isBanglaState.value
            HisabTheme(
                themeMode = if (isBn) ThemeMode.LIGHT else ThemeMode.DARK,
                isBangla = isBn,
            ) {
                if (isBn) {
                    banglaBodyFamily = MaterialTheme.typography.bodyLarge.fontFamily
                    HisabText(text = "Hisab-হিসাব · ৳৫০,০০০")
                } else {
                    englishBodyFamily = MaterialTheme.typography.bodyLarge.fontFamily
                    HisabText(text = "Hisab-হিসাব · ৳50,000")
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(PlaytimeFontFamily, englishBodyFamily)
        composeRule.onNodeWithText("Hisab-হিসাব · ৳50,000").assertIsDisplayed()

        isBanglaState.value = true
        composeRule.waitForIdle()
        assertEquals(PurnoPranFontFamily, banglaBodyFamily)
        composeRule.onNodeWithText("Hisab-হিসাব · ৳৫০,০০০").assertIsDisplayed()
    }

    @Test
    fun motionDesignSystemTargetsAndUserReducedMotionPropagateCorrectly() {
        assertTrue(HisabMotion.FAST_MS in 120..160)
        assertTrue(HisabMotion.SMALL_STATE_MS in 150..200)
        assertTrue(HisabMotion.NAV_MS in 180..240)
        assertTrue(HisabMotion.ENTRANCE_MS in 250..350)
        assertTrue(HisabMotion.SHEET_MS in 280..350)
        assertTrue(HisabMotion.CHART_MS in 500..700)
        assertEquals(0, HisabMotion.duration(HisabMotion.CHART_MS, reduced = true))
        assertEquals(HisabMotion.CHART_MS, HisabMotion.duration(HisabMotion.CHART_MS, reduced = false))

        var observedNormal = true
        var observedReduced = false
        val userReducedState = androidx.compose.runtime.mutableStateOf(false)

        composeRule.setContent {
            val userReduced = userReducedState.value
            HisabTheme(userReducedMotion = userReduced) {
                if (userReduced) {
                    observedReduced = LocalReducedMotion.current
                } else {
                    observedNormal = LocalReducedMotion.current
                }
            }
        }
        composeRule.waitForIdle()
        assertFalse(observedNormal)

        userReducedState.value = true
        composeRule.waitForIdle()
        assertTrue(observedReduced)
    }

    @Test
    fun segmentedSelectorMeets48dpTouchTargetsAndSwitchesSelection() {
        val selected = androidx.compose.runtime.mutableStateOf("A")
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                HisabSegmentedSelector(
                    options = listOf("A" to "Expense", "B" to "Income", "C" to "Transfer"),
                    selected = selected.value,
                    onSelect = { selected.value = it },
                )
            }
        }
        composeRule.waitForIdle()

        val minTargetPx = with(composeRule.density) { 48.dp.toPx() }
        val expenseBounds = composeRule.onNodeWithText("Expense").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Segmented selector height must be >= 48dp", expenseBounds.height >= minTargetPx - 1f)

        composeRule.onNodeWithText("Income").performClick()
        composeRule.waitForIdle()
        assertEquals("B", selected.value)
    }

    @Test
    fun brandedSplashWaitsOnlyUntilAppReadyAndFinishesPromptly() {
        val readyState = androidx.compose.runtime.mutableStateOf(false)
        var finished = false
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                BrandedSplashScreen(
                    appReady = readyState.value,
                    onFinished = { finished = true },
                )
            }
        }
        composeRule.waitForIdle()
        assertFalse("Splash must wait while appReady is false", finished)

        readyState.value = true
        composeRule.waitForIdle()
        assertTrue("Splash must finish immediately once appReady becomes true", finished)
    }

    @Test
    fun onboardingTransitionsBetweenStepsCleanly() {
        val s = stringsFor(AppLanguage.EN)
        var finishedGuest: Boolean? = null
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = true) {
                OnboardingScreen(
                    prefs = UserPreferences(reducedMotion = true),
                    strings = s,
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeChange = {},
                    onGoogleSignedIn = {},
                    onFinish = { guest, _ -> finishedGuest = guest },
                    initialStep = 1,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_profile_continue_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cinematic_entry_screen").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("continue_guest_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(true, finishedGuest)
    }

    @Test
    fun pinLockSupportsCombinedPinAndFingerprintAndFingerprintOnlyModes() {
        val s = stringsFor(AppLanguage.EN)
        val pinAndBioMode = androidx.compose.runtime.mutableStateOf(true)

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                PinLockScreen(
                    strings = s,
                    hasPinLock = pinAndBioMode.value,
                    biometricEnabled = true,
                    onUnlockAttempt = { false },
                    onBiometricSuccess = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pin_key_1").assertIsDisplayed()
        composeRule.onNodeWithTag("biometric_unlock_button").assertIsDisplayed()

        // Switch to Fingerprint-only mode (no 4-digit PIN set)
        pinAndBioMode.value = false
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("biometric_unlock_button").assertIsDisplayed()
        composeRule.onNodeWithTag("pin_key_1").assertDoesNotExist()
    }

    @Test
    fun settingsShowsFingerprintLockToggleAndDisablesCleanly() {
        val s = stringsFor(AppLanguage.EN)
        var biometricSet: Boolean? = null
        val state = HisabUiState(
            prefs = UserPreferences(biometricLockEnabled = true),
            strings = s,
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
                    onBiometricLockChange = { biometricSet = it },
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

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("biometric_lock_switch"))
        composeRule.onNodeWithTag("biometric_lock_switch").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(false, biometricSet)
    }

    @Test
    fun homeDashboardRendersWeeklyChartAndTransitionsPrivacySmoothly() {
        val s = stringsFor(AppLanguage.EN)
        val now = System.currentTimeMillis()
        val txs = listOf(
            TransactionEntity(
                id = "tx_w1",
                txType = "EXPENSE",
                amountMinor = 35000L,
                reportingAmountMinor = 35000L,
                categoryId = "cat_food",
                accountId = "acc_cash",
                txTimestampMillis = now,
                description = "Dinner",
            )
        )
        val maskedState = androidx.compose.runtime.mutableStateOf(false)

        composeRule.setContent {
            val prefs = UserPreferences(
                language = AppLanguage.EN,
                themeMode = ThemeMode.DARK,
                privacyMode = maskedState.value,
            )
            val uiState = HisabUiState(
                prefs = prefs,
                strings = s,
                accounts = sampleAccounts(),
                categories = sampleCategories(),
                transactions = txs,
                accountBalances = mapOf("acc_cash" to 4650000L, "acc_bkash" to 1200000L),
                liquidBalanceMinor = 5850000L,
                monthIncomeMinor = 6000000L,
                monthExpenseMinor = 35000L,
                ready = true,
            )
            HisabTheme(themeMode = ThemeMode.DARK) {
                HomeDashboardScreen(
                    state = uiState,
                    onTogglePrivacy = { maskedState.value = !maskedState.value },
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onOpenAccounts = {},
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("৳58,500").assertIsDisplayed()
        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasText(s.weeklyChartTitle))
        composeRule.onNodeWithText(s.weeklyChartTitle).assertIsDisplayed()
        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasText("Dinner"))
        composeRule.onNodeWithText("Dinner").assertIsDisplayed()

        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("toggle_privacy_button"))
        composeRule.onNodeWithTag("toggle_privacy_button").performClick()
        composeRule.waitForIdle()
        assertTrue(maskedState.value)
        assertTrue(composeRule.onAllNodesWithText("৳ ••••").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun transactionEntrySheetAnimatesCalculatorCategoryValidationAndSaveConfirmation() {
        val s = stringsFor(AppLanguage.EN)
        var savedTx: TransactionEntity? = null
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            categories = sampleCategories(),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                TransactionEntrySheet(
                    state = state,
                    onDismiss = {},
                    onSave = { savedTx = it },
                )
            }
        }
        composeRule.waitForIdle()

        // Tapping Save without an amount shows validation feedback
        composeRule.onNodeWithTag("save_tx_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(s.invalidAmount).assertIsDisplayed()

        // Toggle integrated calculator pad and enter 250
        composeRule.onNodeWithContentDescription(s.calculator).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("calc_key_2").performClick()
        composeRule.onNodeWithTag("calc_key_5").performClick()
        composeRule.onNodeWithTag("calc_key_0").performClick()
        composeRule.waitForIdle()

        // Select category tile and save
        composeRule.onNodeWithTag("cat_tile_cat_food").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_tx_button").performClick()
        composeRule.waitForIdle()

        assertNotNull(savedTx)
        assertEquals(25000L, savedTx?.amountMinor)
        assertEquals("cat_food", savedTx?.categoryId)
        composeRule.onNodeWithTag("tx_saved_confirmation").assertIsDisplayed()
    }

    @Test
    fun ledgerScreenExpandsTransactionDetailAndTogglesCalendarMode() {
        val s = stringsFor(AppLanguage.EN)
        val now = System.currentTimeMillis()
        var editedId: String? = null
        val txs = listOf(
            TransactionEntity(
                id = "tx_expand",
                txType = "EXPENSE",
                amountMinor = 45000L,
                reportingAmountMinor = 45000L,
                categoryId = "cat_food",
                accountId = "acc_cash",
                txTimestampMillis = now,
                description = "Friday Dinner",
                merchant = "Star Kabab",
                notes = "With friends",
            ),
        )
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            categories = sampleCategories(),
            transactions = txs,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                LedgerScreen(
                    state = state,
                    onEditTransaction = { editedId = it.id },
                    onDeleteTransaction = {},
                    onDuplicateTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("ledger_expanded_tx_expand").assertDoesNotExist()
        composeRule.onNodeWithText("Friday Dinner").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ledger_expanded_tx_expand").assertIsDisplayed()
        composeRule.onNodeWithText("${s.merchant}: Star Kabab").assertIsDisplayed()

        // Tap inline Edit action inside expanded drawer
        composeRule.onNodeWithText(s.edit).performClick()
        assertEquals("tx_expand", editedId)

        // Toggle calendar mode cleanly
        composeRule.onNodeWithTag("ledger_calendar_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(s.next).assertIsDisplayed()
    }

    @Test
    fun insightsScreenAnimatesChartsAndInteractiveTooltips() {
        val s = stringsFor(AppLanguage.EN)
        val now = System.currentTimeMillis()
        val txs = listOf(
            TransactionEntity(
                id = "tx_i1",
                txType = "EXPENSE",
                amountMinor = 120000L,
                reportingAmountMinor = 120000L,
                categoryId = "cat_food",
                accountId = "acc_cash",
                txTimestampMillis = now,
                description = "Groceries",
            ),
            TransactionEntity(
                id = "tx_i2",
                txType = "INCOME",
                amountMinor = 500000L,
                reportingAmountMinor = 500000L,
                categoryId = "cat_salary",
                accountId = "acc_bkash",
                txTimestampMillis = now,
                description = "Salary",
            ),
        )
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            categories = sampleCategories(),
            transactions = txs,
            accountBalances = mapOf("acc_cash" to 5000000L, "acc_bkash" to 1200000L),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                InsightsScreen(
                    state = state,
                    onExportCsv = { "" },
                    onOpenSplitter = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("trend_point_5"))
        composeRule.onNodeWithTag("trend_point_5").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("trend_tooltip").assertIsDisplayed()

        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("cat_breakdown_row_cat_food"))
        composeRule.onNodeWithTag("cat_breakdown_row_cat_food").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("donut_selected_detail"))
        composeRule.onNodeWithTag("donut_selected_detail").assertIsDisplayed()
    }

    @Test
    fun planHubTabsAndAnimatedTransitionsWorkAcrossBudgetsBillsDebtsGoals() {
        val s = stringsFor(AppLanguage.EN)
        var zeroBasedToggled = false
        var depositedGoalDelta = 0L
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            budgets = listOf(BudgetEntity("b1", "Food", "cat_food", "MONTHLY", 50000L)),
            budgetSpentMap = mapOf("b1" to 20000L),
            bills = listOf(
                RecurringBillEntity(
                    id = "bill1",
                    title = "Fiber Internet",
                    amountMinor = 120000L,
                    schedule = "MONTHLY",
                    nextDueMillis = System.currentTimeMillis() - 86_400_000L,
                    accountId = "acc_cash",
                )
            ),
            debts = listOf(
                DebtEntity("d1", "Rafi", "LENT", 200000L, 100000L)
            ),
            goals = listOf(
                SavingsGoalEntity("g1", "Emergency Fund", 1000000L, 400000L)
            ),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                PlanHubScreen(
                    state = state,
                    onBack = {},
                    onToggleZeroBased = { zeroBasedToggled = it },
                    onSaveBudget = {},
                    onDeleteBudget = {},
                    onSaveBill = {},
                    onMarkBillPaid = {},
                    onDeleteBill = {},
                    onSaveDebt = {},
                    onRepayDebt = { _, _, _ -> },
                    onDeleteDebt = {},
                    onSaveGoal = {},
                    onAdjustGoal = { _, delta -> depositedGoalDelta = delta },
                    onDeleteGoal = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Budgets tab: Zero-based switch
        composeRule.onNodeWithText(s.zeroBasedMode).assertIsDisplayed()
        composeRule.onNodeWithText(s.tabBills).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Fiber Internet").assertIsDisplayed()
        composeRule.onNodeWithText(s.overdue).assertIsDisplayed()

        // Debts tab
        composeRule.onNodeWithText(s.tabDebts).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Rafi").assertIsDisplayed()

        // Goals tab + deposit action
        composeRule.onNodeWithText(s.tabGoals).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Emergency Fund").assertIsDisplayed()
        composeRule.onNodeWithText("+৳500").performClick()
        composeRule.waitForIdle()
        assertEquals(50000L, depositedGoalDelta)
        assertFalse(zeroBasedToggled)
    }

    @Test
    fun journalScreenSupportsSearchFilteringAndExpandCollapse() {
        val s = stringsFor(AppLanguage.EN)
        val now = System.currentTimeMillis()
        val state = HisabUiState(
            strings = s,
            journal = listOf(
                JournalEntryEntity("j1", "Grocery Reflection", "Cooked more meals at home.", "PROUD", now),
                JournalEntryEntity("j2", "Weekend Trip", "Shared transport saved money.", "CALM", now - 86_400_000L),
            ),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                JournalScreen(
                    state = state,
                    onBack = {},
                    onSaveEntry = {},
                    onDeleteEntry = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Cooked more meals at home.").assertIsDisplayed()
        // Collapse first journal entry card
        composeRule.onNodeWithText("Grocery Reflection").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cooked more meals at home.").assertDoesNotExist()

        // Re-expand first journal entry card
        composeRule.onNodeWithText("Grocery Reflection").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cooked more meals at home.").assertIsDisplayed()

        // Filter using journal search input
        composeRule.onNodeWithTag("journal_search_input").performTextInput("Trip")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Weekend Trip").assertIsDisplayed()
        composeRule.onNodeWithText("Grocery Reflection").assertDoesNotExist()
    }

    @Test
    fun settingsSupportsReducedMotionAndExpandableSections() {
        val s = stringsFor(AppLanguage.EN)
        var reducedMotionSet: Boolean? = null
        val state = HisabUiState(
            prefs = UserPreferences(reducedMotion = false),
            strings = s,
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
                    onReducedMotionChange = { reducedMotionSet = it },
                    onBiometricLockChange = {},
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

        // Toggle in-app Reduced Motion switch
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("reduced_motion_switch"))
        composeRule.onNodeWithTag("reduced_motion_switch").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(true, reducedMotionSet)

        // Expand collapsed Backup & About sections
        composeRule.onNodeWithText(s.csvImportCenter).assertDoesNotExist()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_section_backup"))
        composeRule.onNodeWithTag("settings_section_backup").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(s.csvImportCenter))
        composeRule.onNodeWithText(s.csvImportCenter).assertIsDisplayed()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_section_about"))
        composeRule.onNodeWithTag("settings_section_about").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(s.aboutDescription))
        composeRule.onNodeWithText(s.aboutDescription).assertIsDisplayed()
    }

    @Test
    fun homeDashboardSyncChipAndErrorRetryBannerEnforce48dpTouchTargets() {
        val s = stringsFor(AppLanguage.EN)
        var retried = false
        val state = HisabUiState(
            strings = s,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 5000000L, "acc_bkash" to 1200000L),
            liquidBalanceMinor = 6200000L,
            syncError = s.syncErrorBody,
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
                    onRetrySync = { retried = true },
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        val minTargetPx = with(composeRule.density) { 48.dp.toPx() }
        val syncChipBounds = composeRule.onNodeWithTag("home_sync_status_chip").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val safePillBounds = composeRule.onNodeWithTag("safe_to_spend_pill").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(syncChipBounds.width >= minTargetPx - 0.5f && syncChipBounds.height >= minTargetPx - 0.5f)
        assertTrue(safePillBounds.width >= minTargetPx - 0.5f && safePillBounds.height >= minTargetPx - 0.5f)

        composeRule.onNodeWithTag("home_sync_error_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("home_sync_retry_button").performClick()
        composeRule.waitForIdle()
        assertTrue(retried)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun syncStatesAndReducedMotionRenderCleanlyInBanglaOn360dpScreen() {
        val bn = stringsFor(AppLanguage.BN)
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.BN,
                themeMode = ThemeMode.DARK,
                useBanglaDigits = true,
                reducedMotion = true,
            ),
            strings = bn,
            accounts = sampleAccounts(),
            accountBalances = mapOf("acc_cash" to 5000000L, "acc_bkash" to 1200000L),
            liquidBalanceMinor = 6200000L,
            isSyncing = true,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true, userReducedMotion = true) {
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
        composeRule.onNodeWithText(bn.loading).assertIsDisplayed()
        composeRule.onNodeWithText(bn.navPlan).assertIsDisplayed()
    }

    @Test
    fun milestone1And2DesignTokensAndPlaytimeRegularFontAreConfigured() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val playtimeRegular = ResourcesCompat.getFont(context, R.font.playtime_regular)
        assertNotNull("playtime_regular.ttf must resolve from res/font", playtimeRegular)

        var darkBg = Color.Transparent
        var darkCard = Color.Transparent
        var darkBrand = Color.Transparent
        var darkIncome = Color.Transparent
        var lightBg = Color.Transparent
        var lightIncome = Color.Transparent
        var lightExpense = Color.Transparent

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                val extra = LocalHisabExtraColors.current
                darkBg = extra.background
                darkCard = extra.surface
                darkBrand = extra.brandPrimary
                darkIncome = extra.income
            }
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                val extra = LocalHisabExtraColors.current
                lightBg = extra.background
                lightIncome = extra.income
                lightExpense = extra.expense
            }
        }
        composeRule.waitForIdle()

        assertEquals(DarkBackground, darkBg)
        assertEquals(Color(0xFF0C120F), darkBg)
        assertEquals(DarkSurface, darkCard)
        assertEquals(Color(0xFF141D18), darkCard)
        assertEquals(Color(0xFF2F6B4E), darkBrand)
        assertEquals(Color(0xFF48C78E), darkIncome)

        assertEquals(LightBackground, lightBg)
        assertEquals(Color(0xFFF4F6F1), lightBg)
        assertEquals(Color(0xFF277B5A), lightIncome)
        assertEquals(Color(0xFFBA4E47), lightExpense)
    }

    @Test
    fun milestone2ComponentsGlassHeroSearchErrorAndChartTableToggleWork() {
        var searchVal = ""
        var retried = false
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                androidx.compose.foundation.layout.Column {
                    HisabHeroGlassCard {
                        HisabText("Hisab-হিসাব Hero", color = Color.White)
                        HisabMetricBadge(label = "+৳12,500", tone = MetricTone.INCOME)
                    }
                    HisabSearchField(
                        query = searchVal,
                        onQueryChange = { searchVal = it },
                        placeholder = "Search ledger",
                        clearContentDescription = "Clear",
                        fieldTestTag = "test_search_field",
                    )
                    HisabErrorState(
                        title = "Sync failed",
                        message = "Check network",
                        retryLabel = "Retry",
                        onRetry = { retried = true },
                    )
                    HisabChartContainer(
                        title = "Category Breakdown",
                        subtitle = "This month",
                        tableRows = listOf(
                            HisabChartTableRow("Food", "৳4,500", "45%", Color(0xFFEF4444)),
                        ),
                        toggleContentDescription = "Toggle table view",
                    ) {
                        HisabText("Chart canvas view")
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Hisab-হিসাব Hero").assertIsDisplayed()
        composeRule.onNodeWithText("+৳12,500").assertIsDisplayed()
        composeRule.onNodeWithTag("test_search_field").performTextInput("Bazar")
        assertEquals("Bazar", searchVal)

        composeRule.onNodeWithText("Retry").performClick()
        assertTrue(retried)

        composeRule.onNodeWithText("Chart canvas view").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Toggle table view").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Food").assertIsDisplayed()
        composeRule.onNodeWithText("৳4,500").assertIsDisplayed()
    }

    @Test
    fun homeDashboardFiltersByAccountCardAndSwitches7d30dSpendingView() {
        val s = stringsFor(AppLanguage.EN)
        val now = System.currentTimeMillis()
        val txs = listOf(
            TransactionEntity(
                id = "tx_home_1",
                txType = "EXPENSE",
                amountMinor = 45000L,
                reportingAmountMinor = 45000L,
                categoryId = "cat_food",
                accountId = "acc_cash",
                txTimestampMillis = now,
                description = "Grocery Run",
            ),
        )
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, themeMode = ThemeMode.DARK),
            strings = s,
            accounts = sampleAccounts(),
            categories = sampleCategories(),
            transactions = txs,
            accountBalances = mapOf("acc_cash" to 5000000L, "acc_bkash" to 1200000L),
            liquidBalanceMinor = 6200000L,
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
                    onEditTransaction = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("৳62,000").assertIsDisplayed()
        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("home_account_card_acc_bkash"))
        composeRule.onNodeWithTag("home_account_card_acc_bkash").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("home_reset_account_filter"))
        composeRule.onNode(hasText("৳12,000") and hasAnyAncestor(hasTestTag("home_hero_card"))).assertIsDisplayed()
        composeRule.onNodeWithTag("home_reset_account_filter").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("৳62,000").assertIsDisplayed()

        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("home_range_30d"))
        composeRule.onNodeWithTag("home_range_30d").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(s.monthlyChartTitle).assertIsDisplayed()
    }

    @Test
    fun insightsScreenSupportsBarToggleAndAutoFallsBackAboveSixCategories() {
        val s = stringsFor(AppLanguage.EN)
        val now = System.currentTimeMillis()
        val fewTxs = listOf(
            TransactionEntity(
                id = "t1",
                txType = "EXPENSE",
                amountMinor = 50000L,
                reportingAmountMinor = 50000L,
                categoryId = "cat_food",
                accountId = "acc_cash",
                txTimestampMillis = now,
                description = "Lunch",
            ),
        )
        val manyCats = (1..7).map { idx ->
            CategoryEntity("cat_$idx", "Category $idx", "ক্যাটাগরি $idx", "EXPENSE", "shopping_bag", 0xFF3B82F6)
        }
        val manyTxs = (1..7).map { idx ->
            TransactionEntity(
                id = "tx_m_$idx",
                txType = "EXPENSE",
                amountMinor = idx * 10000L,
                reportingAmountMinor = idx * 10000L,
                categoryId = "cat_$idx",
                accountId = "acc_cash",
                txTimestampMillis = now,
                description = "Item $idx",
            )
        }
        val useManyState = androidx.compose.runtime.mutableStateOf(false)

        composeRule.setContent {
            val isMany = useManyState.value
            val uiState = HisabUiState(
                strings = s,
                accounts = sampleAccounts(),
                categories = if (isMany) manyCats else sampleCategories(),
                transactions = if (isMany) manyTxs else fewTxs,
                accountBalances = mapOf("acc_cash" to 5000000L),
                ready = true,
            )
            HisabTheme(themeMode = ThemeMode.DARK) {
                InsightsScreen(
                    state = uiState,
                    onExportCsv = { "" },
                    onOpenSplitter = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Toggle Donut -> Bars manually when <= 6 categories
        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("cat_chart_mode_bars"))
        composeRule.onNodeWithTag("cat_chart_mode_bars").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(s.categoryComparison).assertIsDisplayed()
        composeRule.onNodeWithTag("cat_breakdown_row_cat_food").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("donut_selected_detail"))
        composeRule.onNodeWithTag("donut_selected_detail").assertIsDisplayed()

        // Switch to 7 categories -> automatically forces horizontal Category Comparison bars without Donut toggle
        useManyState.value = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("insights_scroll_list").performScrollToNode(hasTestTag("cat_breakdown_row_cat_7"))
        composeRule.onNodeWithText(s.categoryComparison).assertIsDisplayed()
        composeRule.onNodeWithTag("cat_chart_mode_donut").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun ledgerAndAccountsRenderBanglaGlassCardsAt360dp() {
        val bn = stringsFor(AppLanguage.BN)
        val now = System.currentTimeMillis()
        val txs = listOf(
            TransactionEntity(
                id = "tb1",
                txType = "EXPENSE",
                amountMinor = 15000L,
                reportingAmountMinor = 15000L,
                categoryId = "cat_food",
                accountId = "acc_cash",
                txTimestampMillis = now,
                description = "দুপুরের খাবার",
            ),
        )
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.BN, themeMode = ThemeMode.DARK, useBanglaDigits = true),
            strings = bn,
            accounts = sampleAccounts(),
            categories = sampleCategories(),
            transactions = txs,
            accountBalances = mapOf("acc_cash" to 5000000L, "acc_bkash" to 1200000L),
            liquidBalanceMinor = 6200000L,
            ready = true,
        )

        val showAccounts = androidx.compose.runtime.mutableStateOf(false)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true) {
                if (showAccounts.value) {
                    AccountsScreen(state = state, onBack = {}, onSaveAccount = {})
                } else {
                    LedgerScreen(
                        state = state,
                        onEditTransaction = {},
                        onDeleteTransaction = {},
                        onDuplicateTransaction = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("ledger_search_input").assertIsDisplayed()
        composeRule.onNodeWithText("দুপুরের খাবার").assertIsDisplayed()

        showAccounts.value = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("৳৬২,০০০").assertIsDisplayed()
        composeRule.onNodeWithText("Cash Wallet").assertIsDisplayed()
    }

    @Test
    fun staggeredRevealAndDirectionalTransitionsHonorNormalAndReducedMotion() {
        val reducedState = androidx.compose.runtime.mutableStateOf(false)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, userReducedMotion = reducedState.value) {
                HisabHeroGlassCard {
                    HisabStaggeredReveal(index = 2) {
                        HisabText("Animated Section Content")
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Animated Section Content").assertIsDisplayed()

        reducedState.value = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Animated Section Content").assertIsDisplayed()

        assertNotNull(HisabMotion.tabDirectionalTransition(forward = true, reduced = false))
        assertNotNull(HisabMotion.tabDirectionalTransition(forward = false, reduced = true))
        assertNotNull(HisabMotion.rootStageTransition(reduced = false))
        assertNotNull(HisabMotion.rootStageTransition(reduced = true))
        assertNotNull(HisabMotion.popConfirmEnter(reduced = false))
        assertNotNull(HisabMotion.bouncySpringOrSnap(reduced = false))
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun bottomBarAnimatesSheetOpenStateWithoutOverlap() {
        val en = stringsFor(AppLanguage.EN)
        val labels = mapOf(
            HisabTab.HOME to en.navHome,
            HisabTab.LEDGER to en.navLedger,
            HisabTab.INSIGHTS to en.navInsights,
            HisabTab.MORE to en.navMore,
        )
        val sheetOpenState = androidx.compose.runtime.mutableStateOf(false)
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK) {
                HisabBottomBar(
                    currentTab = HisabTab.LEDGER,
                    tabLabels = labels,
                    addContentDescription = en.newTransaction,
                    sheetOpen = sheetOpenState.value,
                    onSelectTab = {},
                    onAddClick = { sheetOpenState.value = !sheetOpenState.value },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fab_quick_add").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(sheetOpenState.value)

        val ledgerBounds = composeRule.onNodeWithTag("nav_ledger").fetchSemanticsNode().boundsInRoot
        val fabBounds = composeRule.onNodeWithTag("fab_quick_add").fetchSemanticsNode().boundsInRoot
        val insightsBounds = composeRule.onNodeWithTag("nav_insights").fetchSemanticsNode().boundsInRoot
        assertTrue(ledgerBounds.right <= fabBounds.left + 0.5f)
        assertTrue(fabBounds.right <= insightsBounds.left + 0.5f)
    }

    @Test
    fun settingsPinDialogMasksInputAndValidatesFourDigitsInBangla() {
        val bn = stringsFor(AppLanguage.BN)
        var savedPin: String? = null
        val state = HisabUiState(
            prefs = UserPreferences(
                language = AppLanguage.BN,
                pinHash = "existing_hash",
                pinSalt = "existing_salt",
            ),
            strings = bn,
            accounts = sampleAccounts(),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true) {
                SettingsScreen(
                    state = state,
                    onBack = {},
                    onLanguageChange = {},
                    onCurrencyChange = {},
                    onThemeModeChange = {},
                    onAccentChange = {},
                    onBanglaDigitsChange = {},
                    onPrivacyModeChange = {},
                    onSetPin = { savedPin = it },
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

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_set_pin_button"))
        composeRule.onNodeWithText(bn.changePin).assertIsDisplayed()
        composeRule.onNodeWithTag("settings_set_pin_button").performClick()
        composeRule.waitForIdle()

        // Verify masked PasswordVisualTransformation semantics on PIN field
        composeRule.onNodeWithTag("settings_pin_input")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))

        // Submitting fewer than 4 digits reveals localized inline validation error
        composeRule.onNodeWithTag("settings_pin_input").performTextInput("48")
        composeRule.onNodeWithTag("settings_pin_save_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(bn.pinFourDigitsError).assertIsDisplayed()

        // Complete 4 digits and save
        composeRule.onNodeWithTag("settings_pin_input").performTextInput("29")
        composeRule.onNodeWithTag("settings_pin_save_button").performClick()
        composeRule.waitForIdle()
        assertEquals("4829", savedPin)
    }

    @Test
    fun accountsJournalAndSplitterShowInlineValidationAndBanglaCopy() {
        val bn = stringsFor(AppLanguage.BN)
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.BN, useBanglaDigits = true),
            strings = bn,
            accounts = sampleAccounts(),
            ready = true,
        )
        val screenMode = androidx.compose.runtime.mutableIntStateOf(0)

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true, userReducedMotion = true) {
                when (screenMode.intValue) {
                    0 -> AccountsScreen(state = state, onBack = {}, onSaveAccount = {})
                    1 -> JournalScreen(state = state, onBack = {}, onSaveEntry = {}, onDeleteEntry = {})
                    else -> SharedSplitterScreen(state = state, onBack = {})
                }
            }
        }
        composeRule.waitForIdle()

        // Accounts: selecting Custom with blank name shows inline custom-name error
        composeRule.onNodeWithTag("add_account_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_type_chip_CUSTOM").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_account_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(bn.customAccountNameRequired).assertIsDisplayed()

        // Journal: empty entry shows inline error
        screenMode.intValue = 1
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("new_journal_entry_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("journal_save_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(bn.journalContentRequired).assertIsDisplayed()

        // Shared Splitter: renders Bangla copy, empty hint, validation, and calculated transfer
        screenMode.intValue = 2
        composeRule.waitForIdle()
        composeRule.onNodeWithText(bn.splitterEmptyHint).assertIsDisplayed()
        composeRule.onNodeWithTag("splitter_add_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(bn.membersRequiredError).assertIsDisplayed()
        composeRule.onNodeWithText(bn.invalidAmount).assertIsDisplayed()

        composeRule.onNodeWithTag("splitter_members_input").performTextInput("Rafi, Nadia")
        composeRule.onNodeWithTag("splitter_amount_input").performTextInput("600")
        composeRule.onNodeWithTag("splitter_add_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(bn.formatPaidByMembers("Rafi", 2, useBanglaDigits = true)).assertIsDisplayed()
    }

    @Test
    fun preferencesRepositoryUsesPbkdf2AndSupportsLegacyPinAndRoomMigration() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefsRepo = PreferencesRepository(context)

        prefsRepo.setPin("4829")
        val updated = prefsRepo.preferences.first()
        assertTrue("Stored PIN hash must use PBKDF2 prefix", updated.pinHash?.startsWith("pbkdf2\$10000\$") == true)
        assertTrue(prefsRepo.verifyPin("4829", updated))
        assertFalse(prefsRepo.verifyPin("0000", updated))
        assertFalse(prefsRepo.verifyPin("482", updated))

        // Verify legacy v1 SHA-256 hash compatibility
        val salt = "abc123salt"
        val legacyDigest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:1357".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val legacyPrefs = UserPreferences(pinSalt = salt, pinHash = legacyDigest)
        assertTrue(prefsRepo.verifyPin("1357", legacyPrefs))
        assertFalse(prefsRepo.verifyPin("9999", legacyPrefs))

        // Verify Room v1 -> v2 migration preserves tables & creates covering indices
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null) // in-memory SQLite
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS transactions (id TEXT PRIMARY KEY NOT NULL, txTimestampMillis INTEGER NOT NULL, accountId TEXT NOT NULL, categoryId TEXT)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS budgets (id TEXT PRIMARY KEY NOT NULL, categoryId TEXT)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS recurring_bills (id TEXT PRIMARY KEY NOT NULL, nextDueMillis INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS journal_entries (id TEXT PRIMARY KEY NOT NULL, entryDateMillis INTEGER NOT NULL)")
                    db.execSQL("INSERT INTO transactions (id, txTimestampMillis, accountId, categoryId) VALUES ('t1', 1000, 'acc_cash', 'cat_food')")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase.use { sqliteDb ->
            HisabDatabase.MIGRATION_1_2.migrate(sqliteDb)
            sqliteDb.query("SELECT id FROM transactions WHERE id = 't1'").use { cursor ->
                assertTrue("Existing transaction row must survive migration", cursor.moveToFirst())
                assertEquals("t1", cursor.getString(0))
            }
            sqliteDb.query("SELECT name FROM sqlite_master WHERE type = 'index' AND tbl_name = 'transactions'").use { cursor ->
                val indices = mutableListOf<String>()
                while (cursor.moveToNext()) indices.add(cursor.getString(0))
                assertTrue(indices.contains("index_transactions_txTimestampMillis"))
                assertTrue(indices.contains("index_transactions_accountId"))
                assertTrue(indices.contains("index_transactions_categoryId"))
            }
        }
    }
}
