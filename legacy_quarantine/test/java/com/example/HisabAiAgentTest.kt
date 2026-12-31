package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AgentNavDestination
import com.example.ai.AiAgentUiState
import com.example.ai.AiChatMode
import com.example.ai.AiProviderConfig
import com.example.ai.AiProviderId
import com.example.ai.HisabAgentOrchestrator
import com.example.ai.PendingToolApproval
import com.example.ai.ToolPermissionTier
import com.example.ai.ToolSafetyPolicy
import com.example.ai.data.AiVaultRepository
import com.example.ai.providers.AiChatProviderClient
import com.example.ai.providers.GeminiRestChatClient
import com.example.ai.providers.HisabAiHttp
import com.example.ai.providers.OpenAiCompatibleChatClient
import com.example.ai.providers.ProviderChatRequest
import com.example.ai.providers.ProviderChatResponse
import com.example.ai.providers.ProviderMessage
import com.example.ai.providers.ProviderToolCall
import com.example.ai.security.ApiKeySecurity
import com.example.ai.security.InMemoryAesGcmCipher
import com.example.ai.tools.HisabAgentActionBridge
import com.example.ai.tools.HisabAgentToolKit
import com.example.ai.tools.SecurityDecision
import com.example.ai.tools.ToolSecurityGuard
import com.example.ai.tools.ToolUndoSnapshot
import com.example.ai.voice.RealtimeProtocolCodec
import com.example.ai.voice.VoiceSpeechController
import com.example.core.ExperienceProfile
import com.example.data.local.AccountEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.DebtEntity
import com.example.data.local.HisabDatabase
import com.example.data.local.JournalEntryEntity
import com.example.data.local.RecurringBillEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.SharedGroupEntity
import com.example.data.local.SharedGroupMemberEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.aiAgentStringsFor
import com.example.i18n.stringsFor
import com.example.ui.HisabUiState
import com.example.ui.screens.AiAgentScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.theme.HisabTheme
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.BufferedReader
import java.io.StringReader

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class HisabAiAgentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeActionBridge(initialState: HisabUiState) : HisabAgentActionBridge {
        var state: HisabUiState = initialState
        val navigatedTo = mutableListOf<AgentNavDestination>()

        override fun currentState(): HisabUiState = state

        override suspend fun saveTransaction(tx: TransactionEntity) {
            val rest = state.transactions.filterNot { it.id == tx.id }
            state = state.copy(transactions = listOf(tx) + rest)
        }

        override suspend fun deleteTransaction(tx: TransactionEntity) {
            state = state.copy(transactions = state.transactions.filterNot { it.id == tx.id })
        }

        override suspend fun saveAccount(account: AccountEntity) {
            state = state.copy(accounts = state.accounts.filterNot { it.id == account.id } + account)
        }

        override suspend fun saveBudget(budget: BudgetEntity) {
            state = state.copy(budgets = state.budgets.filterNot { it.id == budget.id } + budget)
        }

        override suspend fun deleteBudget(id: String) {
            state = state.copy(budgets = state.budgets.filterNot { it.id == id })
        }

        override suspend fun saveBill(bill: RecurringBillEntity) {
            state = state.copy(bills = state.bills.filterNot { it.id == bill.id } + bill)
        }

        override suspend fun markBillPaid(bill: RecurringBillEntity) {
            state = state.copy(bills = state.bills.map { if (it.id == bill.id) it.copy(lastPaidMillis = System.currentTimeMillis()) else it })
        }

        override suspend fun deleteBill(id: String) {
            state = state.copy(bills = state.bills.filterNot { it.id == id })
        }

        override suspend fun saveDebt(debt: DebtEntity) {
            state = state.copy(debts = state.debts.filterNot { it.id == debt.id } + debt)
        }

        override suspend fun recordDebtRepayment(debt: DebtEntity, repayMinor: Long, accountId: String) {
            val rem = (debt.remainingMinor - repayMinor).coerceAtLeast(0L)
            state = state.copy(debts = state.debts.map { if (it.id == debt.id) it.copy(remainingMinor = rem, settled = rem == 0L) else it })
        }

        override suspend fun deleteDebt(id: String) {
            state = state.copy(debts = state.debts.filterNot { it.id == id })
        }

        override suspend fun saveGoal(goal: SavingsGoalEntity) {
            state = state.copy(goals = state.goals.filterNot { it.id == goal.id } + goal)
        }

        override suspend fun adjustGoal(goal: SavingsGoalEntity, deltaMinor: Long) {
            val next = (goal.savedMinor + deltaMinor).coerceAtLeast(0L)
            state = state.copy(goals = state.goals.map { if (it.id == goal.id) it.copy(savedMinor = next) else it })
        }

        override suspend fun deleteGoal(id: String) {
            state = state.copy(goals = state.goals.filterNot { it.id == id })
        }

        override suspend fun saveJournal(entry: JournalEntryEntity) {
            state = state.copy(journal = state.journal.filterNot { it.id == entry.id } + entry)
        }

        override suspend fun deleteJournal(id: String) {
            state = state.copy(journal = state.journal.filterNot { it.id == id })
        }

        override suspend fun createSharedGroup(name: String, isTwoPerson: Boolean, otherMemberNames: List<String>): SharedGroupEntity {
            val grp = SharedGroupEntity(id = "grp_test_1", name = name, isTwoPerson = isTwoPerson)
            state = state.copy(sharedGroups = state.sharedGroups + grp)
            return grp
        }

        override suspend fun addSharedGroupExpense(group: SharedGroupEntity, title: String, paidBy: SharedGroupMemberEntity, amountMinor: Long, notes: String) = Unit
        override suspend fun recordSharedSettlement(group: SharedGroupEntity, fromMember: SharedGroupMemberEntity, toMember: SharedGroupMemberEntity, amountMinor: Long, note: String) = Unit

        override suspend fun navigateTo(destination: AgentNavDestination) {
            navigatedTo.add(destination)
        }

        override suspend fun setLanguage(language: AppLanguage) {
            state = state.copy(prefs = state.prefs.copy(language = language))
        }

        override suspend fun setCurrency(currencyCode: String) {
            state = state.copy(prefs = state.prefs.copy(defaultCurrency = currencyCode))
        }

        override suspend fun setThemeMode(mode: ThemeMode) {
            state = state.copy(prefs = state.prefs.copy(themeMode = mode))
        }

        override suspend fun setPrivacyMode(enabled: Boolean) {
            state = state.copy(prefs = state.prefs.copy(privacyMode = enabled))
        }

        override suspend fun setBanglaDigits(enabled: Boolean) {
            state = state.copy(prefs = state.prefs.copy(useBanglaDigits = enabled))
        }

        override suspend fun setExperienceProfile(profile: ExperienceProfile) {
            state = state.copy(prefs = state.prefs.copy(experienceProfile = profile))
        }
    }

    private fun baseState(): HisabUiState = HisabUiState(
        prefs = UserPreferences(language = AppLanguage.EN, defaultCurrency = "BDT"),
        strings = stringsFor(AppLanguage.EN),
        accounts = listOf(
            AccountEntity("acc_cash", "Cash", "CASH", "BDT", 100000L),
            AccountEntity("acc_bkash", "bKash", "BKASH", "BDT", 250000L),
        ),
        accountBalances = mapOf("acc_cash" to 100000L, "acc_bkash" to 250000L),
        liquidBalanceMinor = 350000L,
        categories = listOf(
            CategoryEntity("cat_food", "Food & Dining", "খাবার", "EXPENSE", "restaurant", 0xFFB34737),
            CategoryEntity("cat_salary", "Salary", "বেতন", "INCOME", "payments", 0xFF1B6B46),
        ),
        ready = true,
    )

    @Test
    fun aesGcmVaultEncryptsUniquelyRejectsTamperingAndRedactsSecrets() {
        val cipher = InMemoryAesGcmCipher()
        val secret = "sk-proj-superSecretKeyValue1234567890"
        val enc1 = cipher.encrypt(secret)
        val enc2 = cipher.encrypt(secret)

        assertTrue(enc1.startsWith("v1:"))
        assertNotEquals("Randomized IV must produce unique ciphertexts", enc1, enc2)
        assertFalse("Ciphertext must never contain plaintext", enc1.contains("superSecret"))
        assertEquals(secret, cipher.decrypt(enc1))
        assertEquals(secret, cipher.decrypt(enc2))

        // Tamper detection
        val tampered = enc1.dropLast(2) + "AA"
        try {
            cipher.decrypt(tampered)
            fail("Expected tampered GCM ciphertext to fail authentication")
        } catch (_: Exception) {
            // expected
        }

        // Masking & redaction
        assertEquals("sk-proj-••••7890", ApiKeySecurity.maskKey(secret))
        val errorMsg = "Auth failed for key $secret and AIzaSyDummyKey12345678901234567890"
        val redacted = ApiKeySecurity.redactSecrets(errorMsg, listOf(secret))
        assertFalse(redacted.contains(secret))
        assertFalse(redacted.contains("AIzaSyDummy"))

        // HTTPS URL enforcement
        assertTrue(ApiKeySecurity.isSafeHttpsBaseUrl(""))
        assertTrue(ApiKeySecurity.isSafeHttpsBaseUrl("https://openrouter.ai/api/v1"))
        assertFalse(ApiKeySecurity.isSafeHttpsBaseUrl("http://insecure.example.com/v1"))
    }

    @Test
    fun roomMigration5To6PreservesExistingDataAndStoresAiVaultEncryptedInSqlite() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "hisab_migration_5_6_${System.nanoTime()}.db"

        // Create a real v5 SQLite database
        val v5Config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `accounts` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `accountType` TEXT NOT NULL, `currency` TEXT NOT NULL, `openingBalanceMinor` INTEGER NOT NULL, `creditLimitMinor` INTEGER NOT NULL, `statementDay` INTEGER NOT NULL, `dueDay` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` TEXT NOT NULL, `nameEn` TEXT NOT NULL, `nameBn` TEXT NOT NULL, `kind` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `colorHex` INTEGER NOT NULL, `parentId` TEXT, `isFavorite` INTEGER NOT NULL, `archived` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `transactions` (`id` TEXT NOT NULL, `txType` TEXT NOT NULL, `amountMinor` INTEGER NOT NULL, `originalCurrency` TEXT NOT NULL, `reportingAmountMinor` INTEGER NOT NULL, `reportingCurrency` TEXT NOT NULL, `exchangeRate` TEXT NOT NULL, `exchangeRateDate` TEXT NOT NULL, `categoryId` TEXT, `accountId` TEXT NOT NULL, `toAccountId` TEXT, `txTimestampMillis` INTEGER NOT NULL, `description` TEXT NOT NULL, `merchant` TEXT NOT NULL, `notes` TEXT NOT NULL, `tagsCsv` TEXT NOT NULL, `attachmentUri` TEXT, `status` TEXT NOT NULL, `syncState` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_txTimestampMillis` ON `transactions` (`txTimestampMillis`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_accountId` ON `transactions` (`accountId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_categoryId` ON `transactions` (`categoryId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `budgets` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `categoryId` TEXT, `period` TEXT NOT NULL, `limitMinor` INTEGER NOT NULL, `assignedMinor` INTEGER NOT NULL, `groupType` TEXT NOT NULL, `rollover` INTEGER NOT NULL, `startDateMillis` INTEGER, `endDateMillis` INTEGER, `notes` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_budgets_categoryId` ON `budgets` (`categoryId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `debts` (`id` TEXT NOT NULL, `personName` TEXT NOT NULL, `direction` TEXT NOT NULL, `originalMinor` INTEGER NOT NULL, `remainingMinor` INTEGER NOT NULL, `currency` TEXT NOT NULL, `dueDateMillis` INTEGER, `notes` TEXT NOT NULL, `settled` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `recurring_bills` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `amountMinor` INTEGER NOT NULL, `currency` TEXT NOT NULL, `accountId` TEXT NOT NULL, `categoryId` TEXT, `schedule` TEXT NOT NULL, `billType` TEXT NOT NULL, `nextDueMillis` INTEGER NOT NULL, `active` INTEGER NOT NULL, `lastPaidMillis` INTEGER, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_recurring_bills_nextDueMillis` ON `recurring_bills` (`nextDueMillis`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `savings_goals` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `targetMinor` INTEGER NOT NULL, `savedMinor` INTEGER NOT NULL, `currency` TEXT NOT NULL, `targetDateMillis` INTEGER, `categoryLabel` TEXT NOT NULL, `completed` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `journal_entries` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `mood` TEXT NOT NULL, `entryDateMillis` INTEGER NOT NULL, `linkedTransactionId` TEXT, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_journal_entries_entryDateMillis` ON `journal_entries` (`entryDateMillis`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `monthly_report_snapshots` (`monthKey` TEXT NOT NULL, `year` INTEGER NOT NULL, `monthIndex` INTEGER NOT NULL, `periodStartMillis` INTEGER NOT NULL, `periodEndMillis` INTEGER NOT NULL, `isPartialInitialMonth` INTEGER NOT NULL, `currency` TEXT NOT NULL, `incomeMinor` INTEGER NOT NULL, `expenseMinor` INTEGER NOT NULL, `netFlowMinor` INTEGER NOT NULL, `savingsMinor` INTEGER NOT NULL, `budgetLimitMinor` INTEGER NOT NULL, `budgetSpentMinor` INTEGER NOT NULL, `transactionCount` INTEGER NOT NULL, `avgDailySpendMinor` INTEGER NOT NULL, `topCategoryId` TEXT, `topCategoryNameEn` TEXT NOT NULL, `topCategoryNameBn` TEXT NOT NULL, `topCategoryMinor` INTEGER NOT NULL, `categoryBreakdownJson` TEXT NOT NULL, `dailySeriesJson` TEXT NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`monthKey`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_report_snapshots_year_monthIndex` ON `monthly_report_snapshots` (`year`, `monthIndex`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `shared_groups` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `currency` TEXT NOT NULL, `ownerUid` TEXT NOT NULL, `ownerName` TEXT NOT NULL, `isTwoPerson` INTEGER NOT NULL, `memberUidsCsv` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `shared_group_members` (`id` TEXT NOT NULL, `groupId` TEXT NOT NULL, `memberKey` TEXT NOT NULL, `uid` TEXT, `displayName` TEXT NOT NULL, `hisabId` TEXT NOT NULL, `role` TEXT NOT NULL, `joinedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_shared_group_members_groupId` ON `shared_group_members` (`groupId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `shared_group_expenses` (`id` TEXT NOT NULL, `groupId` TEXT NOT NULL, `title` TEXT NOT NULL, `paidByMemberKey` TEXT NOT NULL, `paidByName` TEXT NOT NULL, `amountMinor` INTEGER NOT NULL, `splitMode` TEXT NOT NULL, `sharesJson` TEXT NOT NULL, `notes` TEXT NOT NULL, `timestampMillis` INTEGER NOT NULL, `createdByUid` TEXT NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_shared_group_expenses_groupId` ON `shared_group_expenses` (`groupId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_shared_group_expenses_timestampMillis` ON `shared_group_expenses` (`timestampMillis`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `shared_group_settlements` (`id` TEXT NOT NULL, `groupId` TEXT NOT NULL, `fromMemberKey` TEXT NOT NULL, `fromName` TEXT NOT NULL, `toMemberKey` TEXT NOT NULL, `toName` TEXT NOT NULL, `amountMinor` INTEGER NOT NULL, `note` TEXT NOT NULL, `timestampMillis` INTEGER NOT NULL, `recordedByUid` TEXT NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_shared_group_settlements_groupId` ON `shared_group_settlements` (`groupId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `shared_group_adjustments` (`id` TEXT NOT NULL, `groupId` TEXT NOT NULL, `memberKey` TEXT NOT NULL, `memberName` TEXT NOT NULL, `amountDeltaMinor` INTEGER NOT NULL, `reason` TEXT NOT NULL, `actorUid` TEXT NOT NULL, `actorName` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_shared_group_adjustments_groupId` ON `shared_group_adjustments` (`groupId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `notification_items` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `title` TEXT NOT NULL, `body` TEXT NOT NULL, `deepLinkRoute` TEXT NOT NULL, `deepLinkEntityId` TEXT NOT NULL, `senderUid` TEXT NOT NULL, `senderName` TEXT NOT NULL, `isRead` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL, `dedupeKey` TEXT NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_items_createdAtMillis` ON `notification_items` (`createdAtMillis`)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_notification_items_dedupeKey` ON `notification_items` (`dedupeKey`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_items_isRead` ON `notification_items` (`isRead`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `friend_mutes` (`senderUid` TEXT NOT NULL, `displayName` TEXT NOT NULL, `mutedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`senderUid`))")

                    db.execSQL("INSERT INTO `accounts` VALUES ('acc_v5', 'bKash Main', 'BKASH', 'BDT', 75000, 0, 1, 15, 0, 1700000000000)")
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        FrameworkSQLiteOpenHelperFactory().create(v5Config).use { it.writableDatabase.close() }

        val migratedDb = Room.databaseBuilder(context, HisabDatabase::class.java, dbName)
            .addMigrations(*HisabDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        try {
            // Existing v5 account preserved
            val accounts = migratedDb.hisabDao().getAllAccountsOnce()
            assertEquals(1, accounts.size)
            assertEquals("bKash Main", accounts.first().name)

            // Save API keys for all 3 providers via encrypted vault
            val vault = AiVaultRepository(migratedDb.aiAgentDao(), InMemoryAesGcmCipher())
            val rawOpenAiKey = "sk-proj-openaiSecretTestKey9988"
            val rawGeminiKey = "AIzaSyGeminiSecretTestKey1234567890"
            val rawOpenRouterKey = "sk-or-v1-openrouterSecretKey7766"

            assertTrue(vault.saveProviderConfig(AiProviderId.OPENAI, rawOpenAiKey, "gpt-4.1-mini", "gpt-realtime", "alloy", "", true).isSuccess)
            assertTrue(vault.saveProviderConfig(AiProviderId.GEMINI, rawGeminiKey, "gemini-helium", "gemini-live-1", "Fola", "", false).isSuccess)
            assertTrue(vault.saveProviderConfig(AiProviderId.OPENROUTER, rawOpenRouterKey, "openai/gpt-4.1-mini", "", "System Voice", "", false).isSuccess)

            // Inspect raw SQLite rows directly to guarantee zero plaintext leakage at rest!
            val rawRows = migratedDb.aiAgentDao().getAllProviderConfigsOnce()
            assertEquals(3, rawRows.size)
            for (row in rawRows) {
                assertTrue("SQLite stored key must be AES-GCM v1 ciphertext", row.encryptedApiKey.startsWith("v1:"))
                assertFalse(row.encryptedApiKey.contains("Secret"))
                assertFalse(row.encryptedApiKey.contains("sk-"))
                assertFalse(row.encryptedApiKey.contains("AIza"))
            }

            // Decrypted read matches original keys
            val active = vault.getActiveProviderConfigOnce()
            assertEquals(AiProviderId.OPENAI, active.provider)
            assertEquals(rawOpenAiKey, active.apiKey)
            assertFalse("toString() must mask API key", active.toString().contains(rawOpenAiKey))
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun langchainSecurityGuardAndAgentOrchestratorExecuteApproveDenyAndUndo() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, HisabDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val vault = AiVaultRepository(db.aiAgentDao(), InMemoryAesGcmCipher())
            vault.saveProviderConfig(AiProviderId.GEMINI, "AIzaSyValidTestKey1234567890123", "gemini-helium", "gemini-live-1", "Fola", "", true)
            val registry = HisabAgentToolKit.buildRegistry()
            assertTrue("Expected full-access tool suite (>= 30 tools)", registry.allSpecs.size >= 30)

            // Security guard blocks unknown tools, bad bounds, and forbidden pin/key args
            assertTrue(ToolSecurityGuard.evaluate(null, "shell_exec", JSONObject(), ToolSafetyPolicy.FULL_AUTO) is SecurityDecision.Block)
            val addTool = registry.find("add_transaction")
            assertTrue(
                ToolSecurityGuard.evaluate(
                    addTool,
                    "add_transaction",
                    JSONObject().put("txType", "EXPENSE").put("amount", -50).put("description", "bad"),
                    ToolSafetyPolicy.TIERED_SAFETY,
                ) is SecurityDecision.Block
            )
            assertTrue(
                ToolSecurityGuard.evaluate(
                    registry.find("update_app_preference"),
                    "update_app_preference",
                    JSONObject().put("remove_pin", true),
                    ToolSafetyPolicy.FULL_AUTO,
                ) is SecurityDecision.Block
            )

            // End-to-end ReAct loop: Round 1 calls add_transaction -> Round 2 calls delete_transaction (paused for approval) -> Round 3 final reply
            val bridge = FakeActionBridge(baseState())
            var round = 0
            val fakeProvider = object : AiChatProviderClient {
                override suspend fun sendChatTurn(request: ProviderChatRequest, onTextDelta: (String) -> Unit): ProviderChatResponse {
                    round++
                    return when (round) {
                        1 -> ProviderChatResponse(
                            text = "",
                            toolCalls = listOf(
                                ProviderToolCall(
                                    id = "tc_1",
                                    name = "add_transaction",
                                    arguments = JSONObject()
                                        .put("txType", "EXPENSE")
                                        .put("amount", 350.50)
                                        .put("category", "খাবার")
                                        .put("account", "bKash")
                                        .put("description", "Kacchi Lunch"),
                                ),
                                ProviderToolCall(
                                    id = "tc_2",
                                    name = "navigate_app",
                                    arguments = JSONObject().put("destination", "LEDGER"),
                                ),
                            ),
                        )
                        else -> {
                            onTextDelta("Added ৳350.50 for Kacchi Lunch from bKash and opened Ledger.")
                            ProviderChatResponse("Added ৳350.50 for Kacchi Lunch from bKash and opened Ledger.", emptyList())
                        }
                    }
                }
            }

            val orchestrator = HisabAgentOrchestrator(vault, fakeProvider, registry, bridge)
            val thread = vault.createThread("Lunch", AiProviderId.GEMINI, "gemini-helium", AiChatMode.TEXT)
            val result = orchestrator.runAgentTurn(
                threadId = thread.id,
                userText = "Add 350.50 lunch from bKash and open ledger",
                modality = "TEXT",
                isVoiceStyle = false,
                listener = object : HisabAgentOrchestrator.TurnListener {
                    override fun onStreamingDelta(accumulatedText: String) = Unit
                    override fun onToolActivity(toolName: String?) = Unit
                    override suspend fun requestUserApproval(pending: PendingToolApproval): Boolean = true
                },
            )

            // Verify exact MoneyMath integer minor units (350.50 -> 35050 minor units) and navigation
            assertEquals(1, bridge.state.transactions.size)
            val savedTx = bridge.state.transactions.first()
            assertEquals(35050L, savedTx.amountMinor)
            assertEquals("acc_bkash", savedTx.accountId)
            assertEquals("cat_food", savedTx.categoryId)
            assertEquals(listOf(AgentNavDestination.LEDGER), bridge.navigatedTo)
            assertEquals(2, result.executedBadges.size)

            // Verify raw chat message in SQLite is encrypted
            val rawMsgs = db.aiAgentDao().getMessagesOnce(thread.id)
            assertEquals(2, rawMsgs.size)
            assertTrue(rawMsgs.all { it.encryptedContent.startsWith("v1:") })
            assertFalse(rawMsgs.any { it.encryptedContent.contains("Kacchi Lunch") })

            // Destructive tool under TIERED_SAFETY pauses for confirmation; test Deny then Approve + Undo!
            var approvalPrompts = 0
            val (deniedRes, deniedBadge) = orchestrator.executeGuardedToolCall(
                threadId = thread.id,
                provider = AiProviderId.GEMINI,
                call = ProviderToolCall("tc_del_1", "delete_transaction", JSONObject().put("transactionId", savedTx.id)),
                fromRealtime = false,
                requestApproval = { approvalPrompts++; false },
            )
            assertEquals(1, approvalPrompts)
            assertEquals("DENIED", deniedBadge.status)
            assertFalse(deniedRes.optBoolean("approved", true))
            assertEquals("Denied deletion must keep transaction intact", 1, bridge.state.transactions.size)

            val (_, approvedBadge) = orchestrator.executeGuardedToolCall(
                threadId = thread.id,
                provider = AiProviderId.GEMINI,
                call = ProviderToolCall("tc_del_2", "delete_transaction", JSONObject().put("transactionId", savedTx.id)),
                fromRealtime = false,
                requestApproval = { approvalPrompts++; true },
            )
            assertEquals("APPROVED", approvedBadge.status)
            assertTrue(approvedBadge.canUndo)
            assertEquals(0, bridge.state.transactions.size)

            // Undo restores deleted transaction cleanly!
            val undoPair = vault.getDecryptedUndoPayloadOnce(approvedBadge.auditId)
            assertNotNull(undoPair)
            val snap = ToolUndoSnapshot.fromJsonString(undoPair!!.second)!!
            assertTrue(HisabAgentToolKit.executeUndo(snap, bridge))
            assertEquals(1, bridge.state.transactions.size)
            assertEquals(35050L, bridge.state.transactions.first().amountMinor)
        } finally {
            db.close()
        }
    }

    @Test
    fun providerSseStreamsAndRealtimeWebSocketProtocolsParseCorrectly() = runBlocking {
        val registry = HisabAgentToolKit.buildRegistry()
        val openAiClient = OpenAiCompatibleChatClient(HisabAiHttp.sharedClient)
        val openAiSse = """
            data: {"choices":[{"delta":{"content":"Checking "},"finish_reason":null}]}
            data: {"choices":[{"delta":{"tool_calls":[{"index":0,"id":"call_abc","function":{"name":"list_accounts","arguments":"{"}}]},"finish_reason":null}]}
            data: {"choices":[{"delta":{"tool_calls":[{"index":0,"function":{"arguments":"}"}}]},"finish_reason":"tool_calls"}]}
            data: [DONE]
        """.trimIndent()
        val parsedOpenAi = openAiClient.parseOpenAiSseStream(BufferedReader(StringReader(openAiSse))) {}
        assertEquals("Checking ", parsedOpenAi.text)
        assertEquals(1, parsedOpenAi.toolCalls.size)
        assertEquals("call_abc", parsedOpenAi.toolCalls.first().id)
        assertEquals("list_accounts", parsedOpenAi.toolCalls.first().name)

        val geminiClient = GeminiRestChatClient(HisabAiHttp.sharedClient)
        val geminiSse = """
            data: {"candidates":[{"content":{"parts":[{"text":"Internal reasoning","thought":true},{"text":"On it! "},{"functionCall":{"name":"get_financial_overview","args":{}},"thoughtSignature":"SIG_ABC_123"}]},"finishReason":"STOP"}]}
        """.trimIndent()
        val parsedGemini = geminiClient.parseGeminiSseStream(BufferedReader(StringReader(geminiSse))) {}
        assertEquals("On it! ", parsedGemini.text)
        assertEquals(1, parsedGemini.toolCalls.size)
        assertEquals("get_financial_overview", parsedGemini.toolCalls.first().name)
        assertEquals("SIG_ABC_123", parsedGemini.toolCalls.first().thoughtSignature)

        // Verify thoughtSignature is preserved when echoing the model's functionCall turn back to Gemini
        val replayReq = geminiClient.buildRequestPayload(
            ProviderChatRequest(
                config = AiProviderConfig(provider = AiProviderId.GEMINI, apiKey = "test"),
                systemPrompt = "System",
                messages = listOf(
                    ProviderMessage(role = "user", content = "Check my accounts"),
                    ProviderMessage(role = "assistant", content = "", toolCalls = parsedGemini.toolCalls),
                    ProviderMessage(role = "tool", toolCallId = parsedGemini.toolCalls.first().id, toolName = "get_financial_overview", content = """{"ok":true}"""),
                ),
                toolRegistry = registry,
            )
        )
        val replayedModelPart = replayReq.getJSONArray("contents").getJSONObject(1).getJSONArray("parts").getJSONObject(0)
        assertEquals("SIG_ABC_123", replayedModelPart.getString("thoughtSignature"))
        assertEquals("get_financial_overview", replayedModelPart.getJSONObject("functionCall").getString("name"))

        // Gemini Live BidiGenerateContent setup + server event parsing
        val setup = RealtimeProtocolCodec.buildGeminiSetupJson("gemini-live-1", "Fola", "System prompt", registry)
        assertEquals("models/gemini-live-1", setup.getJSONObject("setup").getString("model"))
        val audioBytes = byteArrayOf(10, 20, 30, 40, 50, 60)
        val b64 = RealtimeProtocolCodec.encodeBase64(audioBytes)
        val serverMsg = """
            {
              "serverContent": {
                "interrupted": false,
                "turnComplete": true,
                "inputTranscription": { "text": "What is my balance?" },
                "outputTranscription": { "text": "Your balance is 3,500 Taka." },
                "modelTurn": { "parts": [ { "inlineData": { "mimeType": "audio/pcm;rate=24000", "data": "$b64" } } ] }
              },
              "toolCall": {
                "functionCalls": [ { "id": "gl_1", "name": "get_financial_overview", "args": {} } ]
              }
            }
        """.trimIndent()
        val liveEvent = RealtimeProtocolCodec.parseGeminiServerEvent(serverMsg)
        assertEquals("What is my balance?", liveEvent.inputTranscript)
        assertEquals("Your balance is 3,500 Taka.", liveEvent.outputTranscript)
        assertEquals(1, liveEvent.audioChunks24k.size)
        assertEquals(6, liveEvent.audioChunks24k.first().size)
        assertEquals(1, liveEvent.toolCalls.size)
        assertEquals("get_financial_overview", liveEvent.toolCalls.first().name)

        // OpenAI Realtime session.update schema
        val oaiSession = RealtimeProtocolCodec.buildOpenAiSessionUpdateJson("alloy", "System prompt", registry)
        assertEquals("session.update", oaiSession.getString("type"))
        assertTrue(oaiSession.getJSONObject("session").getJSONArray("tools").length() >= 30)

        // Speech sanitizer strips markdown symbols cleanly
        assertEquals("Hello world 500 Taka", VoiceSpeechController.sanitizeForSpeech("**Hello** `world` # 500 Taka"))
    }

    @Test
    fun aiAgentScreenRendersAllThreeModesApprovalCardAndBanglaStrings() {
        var approvedClicked = false
        var approvedApprovalId: String? = null
        var selectedMode = AiChatMode.TEXT
        val pending = PendingToolApproval(
            approvalId = "apr_1",
            auditId = "aud_1",
            callId = "call_1",
            toolName = "delete_transaction",
            tier = ToolPermissionTier.DESTRUCTIVE,
            humanSummary = "Delete transaction tx_1",
            argsJson = """{"transactionId":"tx_1"}""",
        )

        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = false) {
                AiAgentScreen(
                    language = AppLanguage.EN,
                    aiState = AiAgentUiState(
                        mode = selectedMode,
                        pendingApproval = pending,
                    ),
                    onBack = {},
                    onSetMode = { selectedMode = it },
                    onSendMessage = {},
                    onStopGeneration = {},
                    onToggleVoiceChat = {},
                    onStopSpeaking = {},
                    onSetAutoSpeak = {},
                    onStartRealtimeCall = {},
                    onStopRealtimeCall = {},
                    onToggleRealtimeMute = {},
                    onSendRealtimeText = {},
                    onResolveApproval = { approvalId, approved ->
                        approvedApprovalId = approvalId
                        approvedClicked = approved
                    },
                    onUndoTool = {},
                    onNewThread = {},
                    onSelectThread = {},
                    onDeleteThread = {},
                    onSaveProvider = { _, _, _, _, _, _, _ -> },
                    onSetActiveProvider = {},
                    onRemoveKey = {},
                    onSafetyPolicyChange = {},
                    onClearChatsAndLogs = {},
                    onClearError = {},
                )
            }
        }

        composeRule.onNodeWithTag("ai_agent_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_chat_input").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_voice_ptt_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_realtime_call_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_quick_action_voice").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_quick_action_live").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_tool_approval_card").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_approve_tool_btn").performClick()
        assertTrue(approvedClicked)
        assertTrue(approvedApprovalId == "apr_1")

        // Verify Bangla localization parity
        val bn = aiAgentStringsFor(AppLanguage.BN)
        assertTrue(bn.screenTitle.contains("AI"))
        assertTrue(bn.vaultSecurityBadge.contains("SQLite"))
    }

    @Test
    fun homeAndMoreHubDisplayAiAgentEntryPoints() {
        var homeOpenedAi = false
        val st = baseState()
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = false) {
                HomeDashboardScreen(
                    state = st,
                    onTogglePrivacy = {},
                    onOpenSettings = {},
                    onQuickAdd = { _, _, _ -> },
                    onOpenLedger = {},
                    onOpenBudgets = {},
                    onEditTransaction = {},
                    onOpenAiAgent = { homeOpenedAi = true },
                )
            }
        }
        composeRule.onNodeWithTag("home_ai_agent_btn").assertIsDisplayed().performClick()
        assertTrue(homeOpenedAi)
    }

    @Test
    fun moreHubDisplaysAiAgentCardInBanglaAndTriggersNavigation() {
        var moreOpenedAi = false
        val st = baseState().copy(
            prefs = UserPreferences(language = AppLanguage.BN, defaultCurrency = "BDT"),
            strings = stringsFor(AppLanguage.BN),
        )
        composeRule.setContent {
            HisabTheme(themeMode = ThemeMode.DARK, isBangla = true) {
                MoreHubScreen(
                    state = st,
                    onOpenPlan = {},
                    onOpenJournal = {},
                    onOpenAccounts = {},
                    onOpenRecurring = {},
                    onOpenSharedSplitter = {},
                    onOpenSettings = {},
                    onOpenAiAgent = { moreOpenedAi = true },
                )
            }
        }
        composeRule.onNodeWithTag("more_ai_agent_card").assertIsDisplayed().performClick()
        assertTrue(moreOpenedAi)
    }
}
