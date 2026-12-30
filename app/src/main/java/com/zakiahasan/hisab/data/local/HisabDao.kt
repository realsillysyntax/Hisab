package com.zakiahasan.hisab.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HisabDao {
    // Accounts
    @Query("SELECT * FROM accounts ORDER BY archived ASC, createdAtMillis ASC")
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts")
    suspend fun getAllAccountsOnce(): List<AccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: AccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccounts(accounts: List<AccountEntity>)

    // Categories
    @Query("SELECT * FROM categories WHERE archived = 0 ORDER BY isFavorite DESC, nameEn ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories")
    suspend fun getAllCategoriesOnce(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY txTimestampMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY txTimestampMillis DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransactions(txs: List<TransactionEntity>)

    @Delete
    suspend fun deleteTransaction(tx: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: String)

    // Budgets
    @Query("SELECT * FROM budgets ORDER BY createdAtMillis ASC")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets")
    suspend fun getAllBudgetsOnce(): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudgetById(id: String)

    // Debts
    @Query("SELECT * FROM debts ORDER BY settled ASC, createdAtMillis DESC")
    fun observeDebts(): Flow<List<DebtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDebt(debt: DebtEntity)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteDebtById(id: String)

    // Recurring Bills
    @Query("SELECT * FROM recurring_bills ORDER BY active DESC, nextDueMillis ASC")
    fun observeBills(): Flow<List<RecurringBillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBill(bill: RecurringBillEntity)

    @Query("DELETE FROM recurring_bills WHERE id = :id")
    suspend fun deleteBillById(id: String)

    // Savings Goals
    @Query("SELECT * FROM savings_goals ORDER BY completed ASC, createdAtMillis ASC")
    fun observeGoals(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteGoalById(id: String)

    // Financial Journal
    @Query("SELECT * FROM journal_entries ORDER BY entryDateMillis DESC")
    fun observeJournal(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries ORDER BY entryDateMillis DESC")
    suspend fun getAllJournalOnce(): List<JournalEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteJournalById(id: String)

    // Monthly Report Snapshots (preserved permanently unless user explicitly deletes all data)
    @Query("SELECT * FROM monthly_report_snapshots ORDER BY year DESC, monthIndex DESC")
    fun observeMonthlySnapshots(): Flow<List<MonthlyReportSnapshotEntity>>

    @Query("SELECT * FROM monthly_report_snapshots ORDER BY year DESC, monthIndex DESC")
    suspend fun getAllMonthlySnapshotsOnce(): List<MonthlyReportSnapshotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonthlySnapshots(snapshots: List<MonthlyReportSnapshotEntity>)

    // Shared Expense Groups (v4)
    @Query("SELECT * FROM shared_groups ORDER BY updatedAtMillis DESC")
    fun observeSharedGroups(): Flow<List<SharedGroupEntity>>

    @Query("SELECT * FROM shared_groups ORDER BY updatedAtMillis DESC")
    suspend fun getAllSharedGroupsOnce(): List<SharedGroupEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSharedGroup(group: SharedGroupEntity)

    @Query("DELETE FROM shared_groups WHERE id = :groupId")
    suspend fun deleteSharedGroupById(groupId: String)

    @Query("SELECT * FROM shared_group_members ORDER BY joinedAtMillis ASC")
    fun observeAllSharedGroupMembers(): Flow<List<SharedGroupMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSharedGroupMember(member: SharedGroupMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSharedGroupMembers(members: List<SharedGroupMemberEntity>)

    @Query("DELETE FROM shared_group_members WHERE id = :memberId")
    suspend fun deleteSharedGroupMemberById(memberId: String)

    @Query("DELETE FROM shared_group_members WHERE groupId = :groupId")
    suspend fun deleteMembersByGroup(groupId: String)

    @Query("SELECT * FROM shared_group_expenses ORDER BY timestampMillis DESC")
    fun observeAllSharedGroupExpenses(): Flow<List<SharedGroupExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSharedGroupExpense(expense: SharedGroupExpenseEntity)

    @Query("DELETE FROM shared_group_expenses WHERE id = :expenseId")
    suspend fun deleteSharedGroupExpenseById(expenseId: String)

    @Query("DELETE FROM shared_group_expenses WHERE groupId = :groupId")
    suspend fun deleteExpensesByGroup(groupId: String)

    @Query("SELECT * FROM shared_group_settlements ORDER BY timestampMillis DESC")
    fun observeAllSharedGroupSettlements(): Flow<List<SharedGroupSettlementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSharedGroupSettlement(settlement: SharedGroupSettlementEntity)

    @Query("DELETE FROM shared_group_settlements WHERE groupId = :groupId")
    suspend fun deleteSettlementsByGroup(groupId: String)

    @Query("SELECT * FROM shared_group_adjustments ORDER BY createdAtMillis DESC")
    fun observeAllSharedGroupAdjustments(): Flow<List<SharedGroupAdjustmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSharedGroupAdjustment(adjustment: SharedGroupAdjustmentEntity)

    @Query("DELETE FROM shared_group_adjustments WHERE groupId = :groupId")
    suspend fun deleteAdjustmentsByGroup(groupId: String)

    // Notifications & Companion (v5)
    @Query("SELECT * FROM notification_items ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<NotificationItemEntity>>

    @Query("SELECT * FROM notification_items ORDER BY createdAtMillis DESC")
    suspend fun getAllNotificationsOnce(): List<NotificationItemEntity>

    @Query("SELECT COUNT(*) FROM notification_items WHERE isRead = 0")
    fun observeUnreadNotificationCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM notification_items WHERE dedupeKey = :dedupeKey)")
    suspend fun hasNotificationDedupeKey(dedupeKey: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNotificationIgnore(item: NotificationItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(item: NotificationItemEntity)

    @Query("UPDATE notification_items SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE notification_items SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM notification_items WHERE id = :id")
    suspend fun deleteNotificationById(id: String)

    @Query("DELETE FROM notification_items")
    suspend fun clearNotifications()

    @Query("SELECT * FROM friend_mutes ORDER BY mutedAtMillis DESC")
    fun observeMutedFriends(): Flow<List<FriendMuteEntity>>

    @Query("SELECT * FROM friend_mutes")
    suspend fun getAllMutedFriendsOnce(): List<FriendMuteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMutedFriend(mute: FriendMuteEntity)

    @Query("DELETE FROM friend_mutes WHERE senderUid = :senderUid")
    suspend fun deleteMutedFriend(senderUid: String)

    @Query("DELETE FROM friend_mutes")
    suspend fun clearMutedFriends()

    // Reset all user tables on account deletion
    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM accounts")
    suspend fun clearAccounts()

    @Query("DELETE FROM budgets")
    suspend fun clearBudgets()

    @Query("DELETE FROM debts")
    suspend fun clearDebts()

    @Query("DELETE FROM recurring_bills")
    suspend fun clearBills()

    @Query("DELETE FROM savings_goals")
    suspend fun clearGoals()

    @Query("DELETE FROM journal_entries")
    suspend fun clearJournal()

    @Query("DELETE FROM monthly_report_snapshots")
    suspend fun clearMonthlySnapshots()

    @Query("DELETE FROM shared_group_adjustments")
    suspend fun clearSharedAdjustments()

    @Query("DELETE FROM shared_group_settlements")
    suspend fun clearSharedSettlements()

    @Query("DELETE FROM shared_group_expenses")
    suspend fun clearSharedExpenses()

    @Query("DELETE FROM shared_group_members")
    suspend fun clearSharedMembers()

    @Query("DELETE FROM shared_groups")
    suspend fun clearSharedGroups()

    @Transaction
    suspend fun seedDefaultsIfEmpty(
        categories: List<CategoryEntity>,
        accounts: List<AccountEntity>,
    ) {
        if (getAllCategoriesOnce().isEmpty()) {
            upsertCategories(categories)
        }
        if (getAllAccountsOnce().isEmpty()) {
            upsertAccounts(accounts)
        }
    }

    @Transaction
    suspend fun clearAllUserTables() {
        clearTransactions()
        clearAccounts()
        clearBudgets()
        clearDebts()
        clearBills()
        clearGoals()
        clearJournal()
        clearMonthlySnapshots()
        clearSharedAdjustments()
        clearSharedSettlements()
        clearSharedExpenses()
        clearSharedMembers()
        clearSharedGroups()
        clearNotifications()
        clearMutedFriends()
    }
}
