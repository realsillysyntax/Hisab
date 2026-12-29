package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import com.example.core.AccountFormController
import com.example.core.HisabAccountType
import com.example.i18n.EnglishStrings
import com.example.i18n.HisabStrings

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        DebtEntity::class,
        RecurringBillEntity::class,
        SavingsGoalEntity::class,
        JournalEntryEntity::class,
        MonthlyReportSnapshotEntity::class,
        SharedGroupEntity::class,
        SharedGroupMemberEntity::class,
        SharedGroupExpenseEntity::class,
        SharedGroupSettlementEntity::class,
        SharedGroupAdjustmentEntity::class,
        NotificationItemEntity::class,
        FriendMuteEntity::class,
        AiProviderConfigEntity::class,
        AiAgentSettingsEntity::class,
        AiChatThreadEntity::class,
        AiChatMessageEntity::class,
        AiToolAuditLogEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class HisabDatabase : RoomDatabase() {
    abstract fun hisabDao(): HisabDao
    abstract fun aiAgentDao(): AiAgentDao

    companion object {
        @Volatile
        private var INSTANCE: HisabDatabase? = null

        /**
         * Preserves all offline ledger records when upgrading from schema v1 by creating
         * covering indices for chronological ledger queries and account/category lookups.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_txTimestampMillis ON transactions(txTimestampMillis)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_accountId ON transactions(accountId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_categoryId ON transactions(categoryId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_budgets_categoryId ON budgets(categoryId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recurring_bills_nextDueMillis ON recurring_bills(nextDueMillis)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_entryDateMillis ON journal_entries(entryDateMillis)")
            }
        }

        /**
         * Upgrades schema v2 to v3 non-destructively:
         * - Adds custom date-range and notes columns to budgets
         * - Creates monthly_report_snapshots table for permanent historical monthly snapshots
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE budgets ADD COLUMN startDateMillis INTEGER")
                db.execSQL("ALTER TABLE budgets ADD COLUMN endDateMillis INTEGER")
                db.execSQL("ALTER TABLE budgets ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS monthly_report_snapshots (
                        monthKey TEXT NOT NULL PRIMARY KEY,
                        year INTEGER NOT NULL,
                        monthIndex INTEGER NOT NULL,
                        periodStartMillis INTEGER NOT NULL,
                        periodEndMillis INTEGER NOT NULL,
                        isPartialInitialMonth INTEGER NOT NULL DEFAULT 0,
                        currency TEXT NOT NULL DEFAULT 'BDT',
                        incomeMinor INTEGER NOT NULL DEFAULT 0,
                        expenseMinor INTEGER NOT NULL DEFAULT 0,
                        netFlowMinor INTEGER NOT NULL DEFAULT 0,
                        savingsMinor INTEGER NOT NULL DEFAULT 0,
                        budgetLimitMinor INTEGER NOT NULL DEFAULT 0,
                        budgetSpentMinor INTEGER NOT NULL DEFAULT 0,
                        transactionCount INTEGER NOT NULL DEFAULT 0,
                        avgDailySpendMinor INTEGER NOT NULL DEFAULT 0,
                        topCategoryId TEXT,
                        topCategoryNameEn TEXT NOT NULL DEFAULT '',
                        topCategoryNameBn TEXT NOT NULL DEFAULT '',
                        topCategoryMinor INTEGER NOT NULL DEFAULT 0,
                        categoryBreakdownJson TEXT NOT NULL DEFAULT '[]',
                        dailySeriesJson TEXT NOT NULL DEFAULT '[]',
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_monthly_report_snapshots_year_monthIndex ON monthly_report_snapshots(year, monthIndex)")
            }
        }

        /**
         * Upgrades schema v3 to v4 non-destructively:
         * adds persistent shared expense groups, members (with roles), expenses (exact minor-unit shares),
         * partial/full settlements, and append-only adjustment audit logs.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS shared_groups (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        currency TEXT NOT NULL DEFAULT 'BDT',
                        ownerUid TEXT NOT NULL DEFAULT '',
                        ownerName TEXT NOT NULL DEFAULT 'You',
                        isTwoPerson INTEGER NOT NULL DEFAULT 0,
                        memberUidsCsv TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS shared_group_members (
                        id TEXT NOT NULL PRIMARY KEY,
                        groupId TEXT NOT NULL,
                        memberKey TEXT NOT NULL,
                        uid TEXT,
                        displayName TEXT NOT NULL,
                        hisabId TEXT NOT NULL DEFAULT '',
                        role TEXT NOT NULL DEFAULT 'MEMBER',
                        joinedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_shared_group_members_groupId ON shared_group_members(groupId)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS shared_group_expenses (
                        id TEXT NOT NULL PRIMARY KEY,
                        groupId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        paidByMemberKey TEXT NOT NULL,
                        paidByName TEXT NOT NULL,
                        amountMinor INTEGER NOT NULL,
                        splitMode TEXT NOT NULL DEFAULT 'EQUAL',
                        sharesJson TEXT NOT NULL DEFAULT '[]',
                        notes TEXT NOT NULL DEFAULT '',
                        timestampMillis INTEGER NOT NULL DEFAULT 0,
                        createdByUid TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_shared_group_expenses_groupId ON shared_group_expenses(groupId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_shared_group_expenses_timestampMillis ON shared_group_expenses(timestampMillis)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS shared_group_settlements (
                        id TEXT NOT NULL PRIMARY KEY,
                        groupId TEXT NOT NULL,
                        fromMemberKey TEXT NOT NULL,
                        fromName TEXT NOT NULL,
                        toMemberKey TEXT NOT NULL,
                        toName TEXT NOT NULL,
                        amountMinor INTEGER NOT NULL,
                        note TEXT NOT NULL DEFAULT '',
                        timestampMillis INTEGER NOT NULL DEFAULT 0,
                        recordedByUid TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_shared_group_settlements_groupId ON shared_group_settlements(groupId)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS shared_group_adjustments (
                        id TEXT NOT NULL PRIMARY KEY,
                        groupId TEXT NOT NULL,
                        memberKey TEXT NOT NULL,
                        memberName TEXT NOT NULL,
                        amountDeltaMinor INTEGER NOT NULL,
                        reason TEXT NOT NULL,
                        actorUid TEXT NOT NULL DEFAULT '',
                        actorName TEXT NOT NULL DEFAULT 'You',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_shared_group_adjustments_groupId ON shared_group_adjustments(groupId)")
            }
        }

        /**
         * Upgrades schema v4 to v5 non-destructively:
         * adds persistent notification_items inbox (with unique dedupeKey) and friend_mutes table.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notification_items (
                        id TEXT NOT NULL PRIMARY KEY,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        body TEXT NOT NULL,
                        deepLinkRoute TEXT NOT NULL DEFAULT 'HOME',
                        deepLinkEntityId TEXT NOT NULL DEFAULT '',
                        senderUid TEXT NOT NULL DEFAULT '',
                        senderName TEXT NOT NULL DEFAULT '',
                        isRead INTEGER NOT NULL DEFAULT 0,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        dedupeKey TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notification_items_createdAtMillis ON notification_items(createdAtMillis)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_notification_items_dedupeKey ON notification_items(dedupeKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notification_items_isRead ON notification_items(isRead)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS friend_mutes (
                        senderUid TEXT NOT NULL PRIMARY KEY,
                        displayName TEXT NOT NULL DEFAULT '',
                        mutedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Upgrades schema v5 to v6 non-destructively:
         * adds local-only encrypted AI Vault & Agentic Chat tables
         * (ai_provider_configs, ai_agent_settings, ai_chat_threads, ai_chat_messages, ai_tool_audit_logs).
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ai_provider_configs (
                        providerId TEXT NOT NULL PRIMARY KEY,
                        encryptedApiKey TEXT NOT NULL,
                        keyPreview TEXT NOT NULL,
                        chatModel TEXT NOT NULL,
                        realtimeModel TEXT NOT NULL,
                        voiceName TEXT NOT NULL,
                        baseUrlOverride TEXT NOT NULL,
                        isActive INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ai_agent_settings (
                        id TEXT NOT NULL PRIMARY KEY,
                        safetyPolicy TEXT NOT NULL,
                        voiceAutoSpeak INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ai_chat_threads (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        providerId TEXT NOT NULL,
                        modelName TEXT NOT NULL,
                        mode TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_chat_threads_updatedAtMillis ON ai_chat_threads(updatedAtMillis)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ai_chat_messages (
                        id TEXT NOT NULL PRIMARY KEY,
                        threadId TEXT NOT NULL,
                        role TEXT NOT NULL,
                        encryptedContent TEXT NOT NULL,
                        modality TEXT NOT NULL,
                        encryptedToolBadgesJson TEXT NOT NULL,
                        toolCallId TEXT NOT NULL,
                        toolName TEXT NOT NULL,
                        providerId TEXT NOT NULL,
                        modelName TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_chat_messages_threadId ON ai_chat_messages(threadId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_chat_messages_createdAtMillis ON ai_chat_messages(createdAtMillis)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ai_tool_audit_logs (
                        id TEXT NOT NULL PRIMARY KEY,
                        threadId TEXT NOT NULL,
                        providerId TEXT NOT NULL,
                        toolName TEXT NOT NULL,
                        permissionTier TEXT NOT NULL,
                        encryptedArgsJson TEXT NOT NULL,
                        encryptedResultJson TEXT NOT NULL,
                        status TEXT NOT NULL,
                        encryptedUndoPayloadJson TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_tool_audit_logs_threadId ON ai_tool_audit_logs(threadId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_tool_audit_logs_createdAtMillis ON ai_tool_audit_logs(createdAtMillis)")
            }
        }

        val ALL_MIGRATIONS = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
        )

        fun getInstance(context: Context): HisabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HisabDatabase::class.java,
                    "hisab_offline_ledger.db",
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object DefaultSeedData {
    fun defaultCategories(): List<CategoryEntity> = listOf(
        // Expense categories
        CategoryEntity("cat_food", "Food & Dining", "খাবার", "EXPENSE", "restaurant", 0xFFB34737, isFavorite = true),
        CategoryEntity("cat_groceries", "Bazaar & Groceries", "বাজার", "EXPENSE", "shopping_basket", 0xFF52796F, isFavorite = true),
        CategoryEntity("cat_transport", "Transport", "যাতায়াত", "EXPENSE", "directions_bus", 0xFF2E5B70, isFavorite = true),
        CategoryEntity("cat_rent", "Home & Rent", "বাড়ি ভাড়া", "EXPENSE", "home", 0xFF6B5344, isFavorite = true),
        CategoryEntity("cat_bills", "Utilities & Bills", "ইউটিলিটি বিল", "EXPENSE", "bolt", 0xFFC6923A, isFavorite = true),
        CategoryEntity("cat_mobile", "Mobile & Internet", "মোবাইল ও ইন্টারনেট", "EXPENSE", "wifi", 0xFF3E6B7B),
        CategoryEntity("cat_health", "Health & Medicine", "স্বাস্থ্য ও ওষুধ", "EXPENSE", "local_hospital", 0xFFA23E48),
        CategoryEntity("cat_education", "Education", "শিক্ষা", "EXPENSE", "school", 0xFF3B5998),
        CategoryEntity("cat_shopping", "Shopping", "কেনাকাটা", "EXPENSE", "shopping_bag", 0xFF8C536A),
        CategoryEntity("cat_family", "Family", "পরিবার", "EXPENSE", "family_restroom", 0xFF5D6E5E),
        CategoryEntity("cat_entertainment", "Leisure", "বিনোদন", "EXPENSE", "movie", 0xFF7B5EA7),
        CategoryEntity("cat_other_expense", "Other Expense", "অন্যান্য খরচ", "EXPENSE", "more_horiz", 0xFF6A706B),
        // Income categories
        CategoryEntity("cat_salary", "Salary", "বেতন", "INCOME", "payments", 0xFF1B6B46, isFavorite = true),
        CategoryEntity("cat_business", "Business", "ব্যবসা", "INCOME", "storefront", 0xFF2D6A4F, isFavorite = true),
        CategoryEntity("cat_freelance", "Freelance", "ফ্রিল্যান্স", "INCOME", "laptop", 0xFF2E6F65),
        CategoryEntity("cat_gift", "Gift & Bonus", "উপহার ও বোনাস", "INCOME", "card_giftcard", 0xFFC6923A),
        CategoryEntity("cat_other_income", "Other Income", "অন্যান্য আয়", "INCOME", "savings", 0xFF4F7D63),
    )

    fun parseCustomAccountName(primaryType: String): String? {
        val trimmed = primaryType.trim()
        if (!trimmed.startsWith("CUSTOM:", ignoreCase = true)) return null
        return trimmed.substringAfter(":").trim().takeIf { it.isNotEmpty() }
    }

    fun startingAccountFor(
        currency: String = "BDT",
        primaryType: String = "CASH",
        strings: HisabStrings = EnglishStrings,
        createdAtMillis: Long = System.currentTimeMillis(),
    ): AccountEntity? {
        val customName = parseCustomAccountName(primaryType)
        if (customName != null) {
            return AccountEntity(
                id = "acc_custom_start",
                name = customName,
                accountType = HisabAccountType.CUSTOM.key,
                currency = currency,
                openingBalanceMinor = 0L,
                createdAtMillis = createdAtMillis,
            )
        }
        return when (HisabAccountType.fromKey(primaryType)) {
            HisabAccountType.ROCKET -> AccountEntity(
                id = "acc_rocket",
                name = AccountFormController.displayNameFor(HisabAccountType.ROCKET, strings),
                accountType = HisabAccountType.ROCKET.key,
                currency = currency,
                openingBalanceMinor = 0L,
                createdAtMillis = createdAtMillis,
            )
            HisabAccountType.SAVINGS -> AccountEntity(
                id = "acc_savings",
                name = AccountFormController.displayNameFor(HisabAccountType.SAVINGS, strings),
                accountType = HisabAccountType.SAVINGS.key,
                currency = currency,
                openingBalanceMinor = 0L,
                createdAtMillis = createdAtMillis,
            )
            HisabAccountType.CREDIT_CARD -> AccountEntity(
                id = "acc_credit_card",
                name = AccountFormController.displayNameFor(HisabAccountType.CREDIT_CARD, strings),
                accountType = HisabAccountType.CREDIT_CARD.key,
                currency = currency,
                openingBalanceMinor = 0L,
                createdAtMillis = createdAtMillis,
            )
            else -> null
        }
    }

    fun defaultAccounts(
        currency: String = "BDT",
        primaryType: String = "CASH",
        strings: HisabStrings = EnglishStrings,
    ): List<AccountEntity> {
        val now = System.currentTimeMillis()
        val accounts = mutableListOf(
            AccountEntity("acc_cash", AccountFormController.displayNameFor(HisabAccountType.CASH, strings), HisabAccountType.CASH.key, currency, openingBalanceMinor = 0L, createdAtMillis = now),
            AccountEntity("acc_bkash", AccountFormController.displayNameFor(HisabAccountType.BKASH, strings), HisabAccountType.BKASH.key, currency, openingBalanceMinor = 0L, createdAtMillis = now + 1),
            AccountEntity("acc_nagad", AccountFormController.displayNameFor(HisabAccountType.NAGAD, strings), HisabAccountType.NAGAD.key, currency, openingBalanceMinor = 0L, createdAtMillis = now + 2),
            AccountEntity("acc_bank", AccountFormController.displayNameFor(HisabAccountType.BANK, strings), HisabAccountType.BANK.key, currency, openingBalanceMinor = 0L, createdAtMillis = now + 3),
        )
        startingAccountFor(
            currency = currency,
            primaryType = primaryType,
            strings = strings,
            createdAtMillis = now + 4,
        )?.let { accounts.add(it) }
        return accounts
    }
}
