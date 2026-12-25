package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.example.core.SafeToSpendBreakdown
import com.example.data.local.AccountEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.ui.HisabUiState
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.PlanHubScreen
import com.example.ui.screens.SharedSplitterScreen
import com.example.ui.screens.TransactionEntrySheet
import com.example.ui.security.PinLockScreen
import com.example.ui.theme.HisabTheme
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.ThemeMode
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
}
