package com.zakiahasan.hisab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.AiFinancialSnapshot
import com.zakiahasan.hisab.data.remote.HisabAiAgent
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.aiAgentStringsFor
import com.zakiahasan.hisab.i18n.stringsFor
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.ai.AiActionStatus
import com.zakiahasan.hisab.ui.ai.AiAgentSessionState
import com.zakiahasan.hisab.ui.ai.AiCategorySummaryItem
import com.zakiahasan.hisab.ui.ai.AiChatMessage
import com.zakiahasan.hisab.ui.ai.AiIntent
import com.zakiahasan.hisab.ui.ai.AiPendingActionCard
import com.zakiahasan.hisab.ui.ai.AiProposedAction
import com.zakiahasan.hisab.ui.ai.AiRole
import com.zakiahasan.hisab.ui.ai.AiUndoRecord
import com.zakiahasan.hisab.ui.screens.HisabAiAgentScreen
import com.zakiahasan.hisab.ui.screens.HomeDashboardScreen
import com.zakiahasan.hisab.ui.screens.MoreHubScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import com.zakiahasan.hisab.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HisabAiAgentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleAccounts = listOf(
        AccountEntity(id = "acc_cash", name = "Cash Wallet", accountType = "CASH", currency = "BDT"),
        AccountEntity(id = "acc_bkash", name = "bKash", accountType = "BKASH", currency = "BDT"),
    )

    private val sampleCategories = listOf(
        CategoryEntity(id = "cat_food", nameEn = "Food & Dining", nameBn = "খাবার", kind = "EXPENSE", iconKey = "restaurant", colorHex = 0xFF2D5A45),
        CategoryEntity(id = "cat_transport", nameEn = "Transport", nameBn = "যাতায়াত", kind = "EXPENSE", iconKey = "directions_bus", colorHex = 0xFF396B7D),
        CategoryEntity(id = "cat_salary", nameEn = "Salary", nameBn = "বেতন", kind = "INCOME", iconKey = "payments", colorHex = 0xFF277B5A),
    )

    private val sampleTx = TransactionEntity(
        id = "tx_existing_1",
        txType = "EXPENSE",
        amountMinor = 25000L,
        reportingAmountMinor = 25000L,
        categoryId = "cat_food",
        accountId = "acc_cash",
        description = "Lunch",
        txTimestampMillis = 1_767_000_000_000L,
    )

    private val sampleBudget = BudgetEntity(
        id = "bud_food",
        name = "Monthly Food",
        categoryId = "cat_food",
        period = "MONTHLY",
        limitMinor = 500000L,
    )

    private fun baseSnapshot(language: AppLanguage = AppLanguage.EN) = AiFinancialSnapshot(
        currencyCode = "BDT",
        language = language,
        useBanglaDigits = false,
        liquidBalanceMinor = 854000L,
        monthIncomeMinor = 1500000L,
        monthExpenseMinor = 646000L,
        prevMonthExpenseMinor = 500000L,
        accounts = sampleAccounts,
        categories = sampleCategories,
        budgets = listOf(sampleBudget),
        budgetSpentMap = mapOf("bud_food" to 250000L),
        goals = emptyList(),
        bills = emptyList(),
        debts = listOf(
            DebtEntity(
                id = "d1",
                personName = "SecretFriendName",
                direction = "LENT",
                originalMinor = 100000L,
                remainingMinor = 100000L,
            )
        ),
        recentTransactions = listOf(sampleTx),
        budgetAnalysis = null,
        nowMillis = 1_767_000_000_000L,
        timeZone = TimeZone.getTimeZone("Asia/Dhaka"),
    )

    @Test
    fun financialContext_includesRealTotalsAndOmitsPersonalNames() {
        val ctx = HisabAiAgent.buildFinancialContext(baseSnapshot())
        assertTrue(ctx.contains("Cash Wallet"))
        assertTrue(ctx.contains("Monthly Food"))
        assertTrue(ctx.contains("tx_existing_1"))
        assertTrue(ctx.contains("LENT"))
        assertFalse("PII debt personName must not be sent to LLM", ctx.contains("SecretFriendName"))
    }

    @Test
    fun parseAgentResponseJson_createsConfirmationDraftForBanglaExpense() {
        val rawJson = """
            {
              "replyText": "আমি ২০০ টাকার খাবার খরচের একটি নিশ্চিতকরণ কার্ড তৈরি করেছি।",
              "intent": "CREATE_TRANSACTION",
              "isFactGrounded": false,
              "isSuggestion": false,
              "needsClarification": false,
              "highlights": [],
              "categorySummary": [],
              "proposedTransaction": {
                "targetTxId": "",
                "txType": "EXPENSE",
                "amountMajor": 200.0,
                "categoryId": "খাবার",
                "accountId": "bKash",
                "description": "দুপুরের খাবার",
                "notes": "আজকের খরচ",
                "dateIso": "2026-12-30"
              }
            }
        """.trimIndent()

        val parsed = HisabAiAgent.parseAgentResponseJson(rawJson, baseSnapshot(AppLanguage.BN), "gemini-4-hydrogen")
        assertEquals(AiIntent.CREATE_TRANSACTION, parsed.intent)
        val act = parsed.proposedAction as? AiProposedAction.CreateTransaction
        assertNotNull(act)
        assertEquals(20000L, act!!.amountMinor)
        assertEquals("cat_food", act.categoryId)
        assertEquals("acc_bkash", act.accountId)
        assertEquals("EXPENSE", act.txType)
    }

    @Test
    fun parseAgentResponseJson_supportsEditTransactionBudgetGoalBillAndCategorySummary() {
        val editJson = """
            {
              "replyText": "Updated draft ready.",
              "intent": "EDIT_TRANSACTION",
              "isFactGrounded": true,
              "isSuggestion": false,
              "needsClarification": false,
              "highlights": [],
              "categorySummary": [],
              "proposedTransaction": {
                "targetTxId": "tx_existing_1",
                "txType": "EXPENSE",
                "amountMajor": 300.0,
                "categoryId": "cat_food",
                "accountId": "acc_cash",
                "description": "Lunch updated",
                "notes": "",
                "dateIso": "2026-12-30"
              }
            }
        """.trimIndent()
        val editParsed = HisabAiAgent.parseAgentResponseJson(editJson, baseSnapshot(), "gemini-4-hydrogen")
        val editAct = editParsed.proposedAction as? AiProposedAction.EditTransaction
        assertNotNull(editAct)
        assertEquals("tx_existing_1", editAct!!.targetTxId)
        assertEquals(30000L, editAct.amountMinor)

        val goalJson = """
            {
              "replyText": "Here is your goal draft.",
              "intent": "CREATE_GOAL",
              "isFactGrounded": false,
              "isSuggestion": true,
              "needsClarification": false,
              "highlights": ["Save 500 per week"],
              "categorySummary": [{"categoryName": "Food", "amountDisplay": "৳250", "note": "Top category"}],
              "proposedGoal": {
                "title": "Emergency Fund",
                "targetMajor": 50000.0,
                "savedMajor": 5000.0,
                "targetDays": 180,
                "categoryLabel": "Emergency"
              }
            }
        """.trimIndent()
        val goalParsed = HisabAiAgent.parseAgentResponseJson(goalJson, baseSnapshot(), "gemini-4-hydrogen")
        val goalAct = goalParsed.proposedAction as? AiProposedAction.CreateGoal
        assertNotNull(goalAct)
        assertEquals(5000000L, goalAct!!.targetMinor)
        assertEquals(500000L, goalAct.savedMinor)
        assertEquals(1, goalParsed.highlights.size)
        assertEquals(1, goalParsed.categorySummary.size)

        val billJson = """
            {
              "replyText": "Bill draft prepared.",
              "intent": "CREATE_BILL",
              "isFactGrounded": false,
              "isSuggestion": false,
              "needsClarification": false,
              "highlights": [],
              "categorySummary": [],
              "proposedBill": {
                "title": "Internet Bill",
                "amountMajor": 1200.0,
                "billType": "EXPENSE",
                "schedule": "MONTHLY",
                "accountId": "bKash",
                "categoryId": "cat_food",
                "dueDateIso": "2027-01-05"
              }
            }
        """.trimIndent()
        val billAct = HisabAiAgent.parseAgentResponseJson(billJson, baseSnapshot(), "gemini-4-hydrogen")
            .proposedAction as? AiProposedAction.CreateBill
        assertNotNull(billAct)
        assertEquals("MONTHLY", billAct!!.schedule)
        assertEquals(120000L, billAct.amountMinor)
    }

    @Test
    fun parseAgentResponseJson_suppressesActionWhenClarificationNeededOrAmountInvalid() {
        val clarifyJson = """
            {
              "replyText": "How much did you spend?",
              "intent": "CREATE_TRANSACTION",
              "isFactGrounded": false,
              "isSuggestion": false,
              "needsClarification": true,
              "highlights": [],
              "categorySummary": [],
              "proposedTransaction": {
                "targetTxId": "",
                "txType": "EXPENSE",
                "amountMajor": 200.0,
                "categoryId": "Food",
                "accountId": "Cash",
                "description": "Food",
                "notes": "",
                "dateIso": "2026-12-30"
              }
            }
        """.trimIndent()
        val clarifyParsed = HisabAiAgent.parseAgentResponseJson(clarifyJson, baseSnapshot(), "gemini-4-hydrogen")
        assertTrue(clarifyParsed.needsClarification)
        assertNull(clarifyParsed.proposedAction)

        val zeroAmtJson = """
            {
              "replyText": "Invalid amount.",
              "intent": "CREATE_BUDGET",
              "isFactGrounded": false,
              "isSuggestion": false,
              "needsClarification": false,
              "highlights": [],
              "categorySummary": [],
              "proposedBudget": {
                "targetBudgetId": "",
                "name": "Food",
                "amountMajor": 0.0,
                "period": "MONTHLY",
                "categoryId": "cat_food",
                "notes": ""
              }
            }
        """.trimIndent()
        val zeroParsed = HisabAiAgent.parseAgentResponseJson(zeroAmtJson, baseSnapshot(), "gemini-4-hydrogen")
        assertNull(zeroParsed.proposedAction)
    }

    @Test
    fun homeDashboard_displaysProminentAiEntryAndVoiceButtonWhileKeepingManualQuickActions() {
        var openedChat = false
        var openedVoice = false
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, onboardingCompleted = true),
            strings = stringsFor(AppLanguage.EN),
            accounts = sampleAccounts,
            categories = sampleCategories,
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                HomeDashboardScreen(
                    state = state,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                    onOpenAiAgent = { voice ->
                        if (voice) openedVoice = true else openedChat = true
                    },
                )
            }
        }

        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("home_ai_agent_card"))
        composeRule.onNodeWithTag("home_ai_agent_card").assertIsDisplayed().performClick()
        assertTrue(openedChat)

        composeRule.onNodeWithTag("home_ai_voice_button").assertIsDisplayed().performClick()
        assertTrue(openedVoice)

        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("home_hero_card"))
        composeRule.onNodeWithTag("home_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("quick_expense_btn"))
        composeRule.onNodeWithTag("quick_expense_btn").assertIsDisplayed()
    }

    @Test
    fun aiAgentScreen_rendersPromptsConfirmationUndoAndErrorStates() {
        var confirmedId: String? = null
        var cancelledId: String? = null
        var undoneId: String? = null
        var retriedId: String? = null
        var manualOpened = false

        val pendingMsg = AiChatMessage(
            id = "m_pending",
            role = AiRole.ASSISTANT,
            text = "Prepared an expense card for you.",
            intent = AiIntent.CREATE_TRANSACTION,
            isFactGrounded = true,
            categorySummary = listOf(AiCategorySummaryItem("Food", "৳200", "Today")),
            pendingAction = AiPendingActionCard(
                action = AiProposedAction.CreateTransaction(
                    txType = "EXPENSE",
                    amountMinor = 20000L,
                    currency = "BDT",
                    categoryId = "cat_food",
                    categoryLabel = "Food",
                    accountId = "acc_cash",
                    accountLabel = "Cash Wallet",
                    description = "Lunch",
                    notes = "",
                    timestampMillis = 1_767_000_000_000L,
                    dateDisplay = "30 Dec 2026",
                ),
                status = AiActionStatus.PENDING,
            ),
        )
        val savedMsg = AiChatMessage(
            id = "m_saved",
            role = AiRole.ASSISTANT,
            text = "Saved entry.",
            pendingAction = AiPendingActionCard(
                action = AiProposedAction.CreateBudget(
                    name = "Food Budget",
                    amountMinor = 500000L,
                    currency = "BDT",
                    period = "MONTHLY",
                    categoryId = "cat_food",
                    categoryLabel = "Food",
                ),
                status = AiActionStatus.SAVED,
                undoRecord = AiUndoRecord.DeleteCreatedBudget("bud_1"),
            ),
        )
        val errMsg = AiChatMessage(
            id = "m_err",
            role = AiRole.ERROR,
            text = "Network error",
            retryQuery = "How much did I spend?",
        )

        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.BN, onboardingCompleted = true),
            strings = stringsFor(AppLanguage.BN),
            aiAgentState = AiAgentSessionState(messages = listOf(pendingMsg, savedMsg, errMsg)),
            ready = true,
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                HisabAiAgentScreen(
                    state = state,
                    initialVoiceMode = false,
                    onBack = {},
                    onSendMessage = { _, _ -> },
                    onRetryMessage = { retriedId = it },
                    onConfirmAction = { confirmedId = it },
                    onCancelAction = { cancelledId = it },
                    onUndoAction = { undoneId = it },
                    onClearConversation = {},
                    onOpenManualEntry = { manualOpened = true },
                )
            }
        }

        composeRule.onNodeWithTag("ai_chat_list").performScrollToNode(hasTestTag("ai_action_card_m_pending"))
        composeRule.onNodeWithTag("ai_confirm_btn_m_pending").performScrollTo().assertIsDisplayed().performClick()
        assertEquals("m_pending", confirmedId)

        composeRule.onNodeWithTag("ai_cancel_btn_m_pending").performScrollTo().assertIsDisplayed().performClick()
        assertEquals("m_pending", cancelledId)

        composeRule.onNodeWithTag("ai_chat_list").performScrollToNode(hasTestTag("ai_action_card_m_saved"))
        composeRule.onNodeWithTag("ai_undo_btn_m_saved").performScrollTo().performClick()
        assertEquals("m_saved", undoneId)

        composeRule.onNodeWithTag("ai_chat_list").performScrollToNode(hasTestTag("ai_error_card_m_err"))
        composeRule.onNodeWithTag("ai_retry_btn_m_err").performScrollTo().performClick()
        assertEquals("m_err", retriedId)

        composeRule.onNodeWithTag("ai_open_manual_entry_btn").assertIsDisplayed().performClick()
        assertTrue(manualOpened)

        // Check Bangla AI-first prompt strings exist cleanly
        val bnStrings = aiAgentStringsFor(AppLanguage.BN)
        assertTrue(bnStrings.quickPrompts.any { it.contains("২০০") })
        assertTrue(bnStrings.onboardingTipBody.contains("Hisab"))
    }

    @Test
    fun moreHub_exposesProminentAiAssistantRow() {
        var opened = false
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.EN, onboardingCompleted = true),
            strings = stringsFor(AppLanguage.EN),
            ready = true,
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
                MoreHubScreen(
                    state = state,
                    onOpenPlan = {},
                    onOpenJournal = {},
                    onOpenAccounts = {},
                    onOpenRecurring = {},
                    onOpenSharedSplitter = {},
                    onOpenSettings = {},
                    onOpenAiAgent = { opened = true },
                )
            }
        }
        composeRule.onNodeWithTag("more_item_ai_agent").assertIsDisplayed().performClick()
        assertTrue(opened)
    }

    @Test
    fun savingsGoalZeroSaved_keepsZeroMinorInsteadOfOnePaisa() {
        val goalJson = """
            {
              "replyText": "Created goal draft.",
              "intent": "CREATE_GOAL",
              "isFactGrounded": false,
              "isSuggestion": true,
              "needsClarification": false,
              "highlights": [],
              "categorySummary": [],
              "proposedGoal": {
                "title": "Laptop Fund",
                "targetMajor": 80000.0,
                "savedMajor": 0.0,
                "targetDays": 120,
                "categoryLabel": "Tech"
              }
            }
        """.trimIndent()
        val act = HisabAiAgent.parseAgentResponseJson(goalJson, baseSnapshot(), "gemini-4-hydrogen")
            .proposedAction as? AiProposedAction.CreateGoal
        assertNotNull(act)
        assertEquals(8_000_000L, act!!.targetMinor)
        assertEquals(0L, act.savedMinor)
    }

    @Test
    fun transferValidation_requiresDistinctDestinationAccount() {
        val validTransfer = """
            {
              "replyText": "Transfer draft ready.",
              "intent": "CREATE_TRANSACTION",
              "isFactGrounded": false,
              "isSuggestion": false,
              "needsClarification": false,
              "highlights": [],
              "categorySummary": [],
              "proposedTransaction": {
                "targetTxId": "",
                "txType": "TRANSFER",
                "amountMajor": 1000.0,
                "categoryId": "",
                "accountId": "bKash",
                "toAccountId": "Cash Wallet",
                "description": "",
                "notes": "",
                "dateIso": "2026-12-30"
              }
            }
        """.trimIndent()
        val validAct = HisabAiAgent.parseAgentResponseJson(validTransfer, baseSnapshot(), "gemini-4-hydrogen")
            .proposedAction as? AiProposedAction.CreateTransaction
        assertNotNull(validAct)
        assertEquals("acc_bkash", validAct!!.accountId)
        assertEquals("acc_cash", validAct.toAccountId)
        assertNull(validAct.categoryId)

        val missingDest = validTransfer.replace("\"Cash Wallet\"", "\"\"")
        assertNull(
            HisabAiAgent.parseAgentResponseJson(missingDest, baseSnapshot(), "gemini-4-hydrogen").proposedAction
        )

        val sameAccount = validTransfer.replace("\"Cash Wallet\"", "\"bKash\"")
        assertNull(
            HisabAiAgent.parseAgentResponseJson(sameAccount, baseSnapshot(), "gemini-4-hydrogen").proposedAction
        )
    }

    @Test
    fun financialContext_excludesCancelledAndFutureExpensesAndSumsDebtsDeterministically() {
        val futureTx = sampleTx.copy(
            id = "tx_future",
            txTimestampMillis = 1_767_000_000_000L + 60L * 86_400_000L,
            categoryId = "cat_transport",
            amountMinor = 999900L,
            reportingAmountMinor = 999900L,
        )
        val cancelledTx = sampleTx.copy(
            id = "tx_cancelled",
            status = "CANCELLED",
            categoryId = "cat_transport",
            amountMinor = 888800L,
            reportingAmountMinor = 888800L,
        )
        val snap = baseSnapshot().copy(
            recentTransactions = listOf(sampleTx, futureTx, cancelledTx),
            debts = listOf(
                DebtEntity("d1", "PrivatePersonA", "LENT", 200000L, 150000L),
                DebtEntity("d2", "PrivatePersonB", "LENT", 50000L, 50000L),
                DebtEntity("d3", "PrivatePersonC", "BORROWED", 100000L, 100000L),
            ),
        )
        val ctx = HisabAiAgent.buildFinancialContext(snap)
        assertFalse(ctx.contains("PrivatePersonA"))
        assertFalse(ctx.contains("PrivatePersonB"))
        assertFalse(ctx.contains("PrivatePersonC"))
        assertTrue(ctx.contains("Total LENT (receivable):"))
        assertTrue(ctx.contains("2,000"))
        assertTrue(ctx.contains("Total BORROWED (payable):"))
        assertTrue(ctx.contains("1,000"))
        // Cancelled/future Transport expenses must not appear in current-month category breakdown
        val breakdownSection = ctx.substringAfter("Category breakdown (current month expenses):", missingDelimiterValue = "")
            .substringBefore("Open Dues totals")
        assertFalse(breakdownSection.contains("Transport"))
        assertFalse("Cancelled tx must not appear in Recent Transactions", ctx.contains("tx_cancelled"))
    }

    @Test
    fun parseAgentResponseJson_throwsLocalizedErrorOnMalformedJson() {
        val enEx = runCatching {
            HisabAiAgent.parseAgentResponseJson("{not-json", baseSnapshot(AppLanguage.EN), "gemini-4-hydrogen")
        }.exceptionOrNull()
        assertTrue(enEx is IllegalStateException)
        assertTrue(enEx!!.message!!.contains("unreadable response"))

        val bnEx = runCatching {
            HisabAiAgent.parseAgentResponseJson("{not-json", baseSnapshot(AppLanguage.BN), "gemini-4-hydrogen")
        }.exceptionOrNull()
        assertTrue(bnEx is IllegalStateException)
        assertTrue(bnEx!!.message!!.any { it in '\u0980'..'\u09FF' })
    }

    @Test
    @Config(sdk = [34], qualifiers = "w320dp-h640dp-mdpi")
    fun homeAiCard_rendersCleanlyOnNarrow320dpScreen() {
        val state = HisabUiState(
            prefs = UserPreferences(language = AppLanguage.BN, onboardingCompleted = true),
            strings = stringsFor(AppLanguage.BN),
            accounts = sampleAccounts,
            categories = sampleCategories,
            ready = true,
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.LIGHT) {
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
        composeRule.onNodeWithTag("home_scroll_list").performScrollToNode(hasTestTag("home_ai_agent_card"))
        composeRule.onNodeWithTag("home_ai_agent_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_ai_voice_button").assertIsDisplayed()
    }

    @Test
    fun isAppCheckError_detectsDirectAndNestedAppCheckFailuresOnly() {
        assertTrue(HisabAiAgent.isAppCheckError(RuntimeException("Firebase App Check token is invalid.")))
        assertTrue(HisabAiAgent.isAppCheckError(RuntimeException("HTTP 403 appcheck rejected")))
        assertTrue(
            HisabAiAgent.isAppCheckError(
                IllegalStateException("Request failed", RuntimeException("Missing App Check token"))
            )
        )
        assertFalse(HisabAiAgent.isAppCheckError(RuntimeException("Socket timeout")))
        assertFalse(HisabAiAgent.isAppCheckError(IllegalStateException("Quota exceeded")))
        assertFalse(HisabAiAgent.isAppCheckError(RuntimeException()))
    }
}
