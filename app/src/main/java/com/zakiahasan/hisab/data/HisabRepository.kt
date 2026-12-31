package com.zakiahasan.hisab.data

import com.zakiahasan.hisab.core.CsvImportExport
import com.zakiahasan.hisab.core.CsvParsedRow
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.core.MonthlyReportEngine
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.DefaultSeedData
import com.zakiahasan.hisab.data.local.FriendMuteEntity
import com.zakiahasan.hisab.data.local.HisabDao
import com.zakiahasan.hisab.data.local.JournalEntryEntity
import com.zakiahasan.hisab.data.local.MonthlyReportSnapshotEntity
import com.zakiahasan.hisab.data.local.NotificationItemEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.SharedGroupAdjustmentEntity
import com.zakiahasan.hisab.data.local.SharedGroupEntity
import com.zakiahasan.hisab.data.local.SharedGroupExpenseEntity
import com.zakiahasan.hisab.data.local.SharedGroupMemberEntity
import com.zakiahasan.hisab.data.local.SharedGroupSettlementEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.FirestoreSyncRepository
import com.zakiahasan.hisab.data.remote.HisabAuthManager
import com.zakiahasan.hisab.data.remote.SharedGroupsRemoteRepository
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.i18n.HisabStrings
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class HisabRepository(
    private val dao: HisabDao,
    private val cloudSync: FirestoreSyncRepository,
    private val sharedGroupsRemote: SharedGroupsRemoteRepository? = null,
) {
    val accounts: Flow<List<AccountEntity>> = dao.observeAccounts()
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val budgets: Flow<List<BudgetEntity>> = dao.observeBudgets()
    val debts: Flow<List<DebtEntity>> = dao.observeDebts()
    val bills: Flow<List<RecurringBillEntity>> = dao.observeBills()
    val goals: Flow<List<SavingsGoalEntity>> = dao.observeGoals()
    val journal: Flow<List<JournalEntryEntity>> = dao.observeJournal()
    val monthlySnapshots: Flow<List<MonthlyReportSnapshotEntity>> = dao.observeMonthlySnapshots()
    val sharedGroups: Flow<List<SharedGroupEntity>> = dao.observeSharedGroups()
    val sharedGroupMembers: Flow<List<SharedGroupMemberEntity>> = dao.observeAllSharedGroupMembers()
    val sharedGroupExpenses: Flow<List<SharedGroupExpenseEntity>> = dao.observeAllSharedGroupExpenses()
    val sharedGroupSettlements: Flow<List<SharedGroupSettlementEntity>> = dao.observeAllSharedGroupSettlements()
    val sharedGroupAdjustments: Flow<List<SharedGroupAdjustmentEntity>> = dao.observeAllSharedGroupAdjustments()
    val notifications: Flow<List<NotificationItemEntity>> = dao.observeNotifications()
    val unreadNotificationCount: Flow<Int> = dao.observeUnreadNotificationCount()
    val mutedFriends: Flow<List<FriendMuteEntity>> = dao.observeMutedFriends()

    suspend fun insertNotification(item: NotificationItemEntity): Long = dao.insertNotificationIgnore(item)
    suspend fun markNotificationRead(id: String) = dao.markNotificationRead(id)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()
    suspend fun deleteNotification(id: String) = dao.deleteNotificationById(id)
    suspend fun clearAllNotifications() = dao.clearNotifications()
    suspend fun muteFriend(uid: String, displayName: String) = dao.upsertMutedFriend(
        FriendMuteEntity(senderUid = uid, displayName = displayName, mutedAtMillis = System.currentTimeMillis())
    )
    suspend fun unmuteFriend(uid: String) = dao.deleteMutedFriend(uid)

    suspend fun syncMonthlySnapshots(snapshots: List<MonthlyReportSnapshotEntity>) {
        if (snapshots.isEmpty()) return
        val existingByKey = dao.getAllMonthlySnapshotsOnce().associateBy { it.monthKey }
        val changed = snapshots.filter { candidate ->
            MonthlyReportEngine.snapshotsDiffer(existingByKey[candidate.monthKey], candidate)
        }
        if (changed.isNotEmpty()) {
            dao.upsertMonthlySnapshots(changed)
        }
    }

    suspend fun ensureSeeded(
        currency: String = "BDT",
        startingAccountType: String = "CASH",
        strings: HisabStrings = EnglishStrings,
    ) {
        dao.seedDefaultsIfEmpty(
            categories = DefaultSeedData.defaultCategories(),
            accounts = DefaultSeedData.defaultAccounts(currency, startingAccountType, strings),
        )
        val extraStarting = DefaultSeedData.startingAccountFor(currency, startingAccountType, strings)
        if (extraStarting != null) {
            val existing = dao.getAllAccountsOnce()
            val alreadyPresent = existing.any {
                it.id == extraStarting.id ||
                    (it.accountType.equals(extraStarting.accountType, ignoreCase = true) &&
                        it.name.trim().equals(extraStarting.name.trim(), ignoreCase = true))
            }
            if (!alreadyPresent) {
                dao.upsertAccount(extraStarting)
            }
        }
    }

    suspend fun saveAccount(account: AccountEntity) {
        dao.upsertAccount(account)
        if (HisabAuthManager.currentUser != null) {
            cloudSync.pushAccount(account)
        }
    }

    suspend fun saveCategory(category: CategoryEntity) {
        dao.upsertCategory(category)
    }

    suspend fun saveTransaction(tx: TransactionEntity) {
        val stamped = tx.copy(updatedAtMillis = System.currentTimeMillis(), syncState = "PENDING")
        dao.upsertTransaction(stamped)
        if (HisabAuthManager.currentUser != null) {
            val res = cloudSync.pushTransaction(stamped)
            if (res.isSuccess) {
                dao.upsertTransaction(stamped.copy(syncState = "SYNCED"))
            }
        }
    }

    suspend fun deleteTransaction(tx: TransactionEntity) {
        dao.deleteTransaction(tx)
        if (HisabAuthManager.currentUser != null) {
            cloudSync.deleteTransaction(tx.id)
        }
    }

    suspend fun saveBudget(budget: BudgetEntity) {
        dao.upsertBudget(budget)
        if (HisabAuthManager.currentUser != null) {
            cloudSync.pushBudget(budget)
        }
    }

    suspend fun deleteBudget(id: String) = dao.deleteBudgetById(id)

    suspend fun saveDebt(debt: DebtEntity) = dao.upsertDebt(debt)
    suspend fun deleteDebt(id: String) = dao.deleteDebtById(id)

    suspend fun saveBill(bill: RecurringBillEntity) = dao.upsertBill(bill)
    suspend fun deleteBill(id: String) = dao.deleteBillById(id)

    suspend fun saveGoal(goal: SavingsGoalEntity) = dao.upsertGoal(goal)
    suspend fun deleteGoal(id: String) = dao.deleteGoalById(id)

    suspend fun saveJournal(entry: JournalEntryEntity) {
        dao.upsertJournalEntry(entry)
        if (HisabAuthManager.currentUser != null) {
            cloudSync.pushJournal(entry)
        }
    }

    suspend fun deleteJournal(id: String) = dao.deleteJournalById(id)

    // Shared Expense Groups
    suspend fun saveSharedGroup(group: SharedGroupEntity, initialMembers: List<SharedGroupMemberEntity>) {
        val memberUids = initialMembers.mapNotNull { it.uid?.takeIf { u -> u.isNotBlank() } }.distinct()
        val stamped = group.copy(
            memberUidsCsv = memberUids.joinToString(","),
            updatedAtMillis = System.currentTimeMillis(),
        )
        dao.upsertSharedGroup(stamped)
        if (initialMembers.isNotEmpty()) {
            dao.upsertSharedGroupMembers(initialMembers)
        }
        if (HisabAuthManager.currentUser != null) {
            sharedGroupsRemote?.pushGroup(stamped, memberUids)
        }
    }

    suspend fun deleteSharedGroup(groupId: String) {
        dao.deleteAdjustmentsByGroup(groupId)
        dao.deleteSettlementsByGroup(groupId)
        dao.deleteExpensesByGroup(groupId)
        dao.deleteMembersByGroup(groupId)
        dao.deleteSharedGroupById(groupId)
    }

    suspend fun saveSharedGroupMember(member: SharedGroupMemberEntity, group: SharedGroupEntity, allUids: List<String>) {
        dao.upsertSharedGroupMember(member)
        val stamped = group.copy(
            memberUidsCsv = allUids.distinct().joinToString(","),
            updatedAtMillis = System.currentTimeMillis(),
        )
        dao.upsertSharedGroup(stamped)
        if (HisabAuthManager.currentUser != null) {
            sharedGroupsRemote?.pushGroup(stamped, allUids)
        }
    }

    suspend fun removeSharedGroupMember(memberId: String, group: SharedGroupEntity, remainingUids: List<String>) {
        dao.deleteSharedGroupMemberById(memberId)
        val stamped = group.copy(
            memberUidsCsv = remainingUids.distinct().joinToString(","),
            updatedAtMillis = System.currentTimeMillis(),
        )
        dao.upsertSharedGroup(stamped)
        if (HisabAuthManager.currentUser != null) {
            sharedGroupsRemote?.pushGroup(stamped, remainingUids)
        }
    }

    suspend fun saveSharedGroupExpense(expense: SharedGroupExpenseEntity) {
        dao.upsertSharedGroupExpense(expense)
        if (HisabAuthManager.currentUser != null) {
            sharedGroupsRemote?.pushExpense(expense)
        }
    }

    suspend fun deleteSharedGroupExpense(expenseId: String) {
        dao.deleteSharedGroupExpenseById(expenseId)
    }

    suspend fun saveSharedGroupSettlement(settlement: SharedGroupSettlementEntity) {
        dao.upsertSharedGroupSettlement(settlement)
        if (HisabAuthManager.currentUser != null) {
            sharedGroupsRemote?.pushSettlement(settlement)
        }
    }

    suspend fun appendSharedGroupAdjustment(adjustment: SharedGroupAdjustmentEntity) {
        dao.upsertSharedGroupAdjustment(adjustment)
        if (HisabAuthManager.currentUser != null) {
            sharedGroupsRemote?.pushAdjustment(adjustment)
        }
    }

    suspend fun syncAllToCloud(prefs: UserPreferences, displayName: String?): Result<Int> {
        if (HisabAuthManager.currentUser == null) {
            return Result.failure(IllegalStateException("Not signed in"))
        }
        cloudSync.syncProfile(prefs, displayName)
        dao.getAllAccountsOnce().forEach { cloudSync.pushAccount(it) }
        val localTxs = dao.getAllTransactionsOnce()
        val pendingTxs = selectPendingTransactionsForSync(localTxs)
        val syncedBatch = ArrayList<TransactionEntity>(pendingTxs.size)
        for (tx in pendingTxs) {
            val res = cloudSync.pushTransaction(tx)
            if (res.isSuccess) {
                syncedBatch.add(tx.copy(syncState = "SYNCED"))
            }
        }
        // Single batch write triggers one Room Flow emission instead of one per transaction.
        if (syncedBatch.isNotEmpty()) {
            dao.upsertTransactions(syncedBatch)
        }
        dao.getAllBudgetsOnce().forEach { cloudSync.pushBudget(it) }
        dao.getAllJournalOnce().forEach { cloudSync.pushJournal(it) }
        // Pull any cloud-only transactions
        cloudSync.fetchTransactions().getOrNull()?.let { remoteTxs ->
            val localIds = localTxs.mapTo(HashSet(localTxs.size * 2)) { it.id }
            val missing = remoteTxs.filter { it.id !in localIds }
            if (missing.isNotEmpty()) dao.upsertTransactions(missing)
        }
        return Result.success(syncedBatch.size)
    }

    internal companion object {
        fun selectPendingTransactionsForSync(localTxs: List<TransactionEntity>): List<TransactionEntity> =
            localTxs.filter { it.syncState != "SYNCED" }
    }

    suspend fun importCsvRows(rows: List<CsvParsedRow>, targetAccountId: String, reportingCurrency: String): Int {
        var count = 0
        for (row in rows.filter { !it.isDuplicate }) {
            val tx = TransactionEntity(
                id = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                txType = row.type,
                amountMinor = row.amountMinor,
                originalCurrency = row.currency,
                reportingAmountMinor = row.amountMinor,
                reportingCurrency = reportingCurrency,
                exchangeRate = "1.00",
                categoryId = if (row.type == "INCOME") "cat_other_income" else "cat_other_expense",
                accountId = targetAccountId,
                txTimestampMillis = System.currentTimeMillis(),
                description = row.description.ifBlank { row.categoryName },
                merchant = row.merchant,
            )
            saveTransaction(tx)
            count++
        }
        return count
    }

    suspend fun buildCsvStatement(): String {
        val txs = dao.getAllTransactionsOnce()
        val accountsMap = dao.getAllAccountsOnce().associateBy { it.id }
        val catsMap = dao.getAllCategoriesOnce().associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine("Date,Type,Amount,Currency,Category,Account,Merchant,Description,Notes")
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
        for (tx in txs) {
            val dateStr = fmt.format(java.util.Date(tx.txTimestampMillis))
            val amtStr = MoneyMath.minorToDecimalString(tx.amountMinor)
            val cat = catsMap[tx.categoryId]?.nameEn ?: ""
            val acc = accountsMap[tx.accountId]?.name ?: tx.accountId
            sb.appendLine(
                listOf(
                    CsvImportExport.escapeCsv(dateStr),
                    CsvImportExport.escapeCsv(tx.txType),
                    CsvImportExport.escapeCsv(amtStr),
                    CsvImportExport.escapeCsv(tx.originalCurrency),
                    CsvImportExport.escapeCsv(cat),
                    CsvImportExport.escapeCsv(acc),
                    CsvImportExport.escapeCsv(tx.merchant),
                    CsvImportExport.escapeCsv(tx.description),
                    CsvImportExport.escapeCsv(tx.notes),
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    suspend fun buildJsonBackup(): String {
        val root = JSONObject()
        root.put("app", "Hisab-হিসাব")
        root.put("developer", "EdgarWorks")
        root.put("schemaVersion", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val txArray = JSONArray()
        for (tx in dao.getAllTransactionsOnce()) {
            txArray.put(JSONObject().apply {
                put("id", tx.id)
                put("txType", tx.txType)
                put("amountMinor", tx.amountMinor)
                put("originalCurrency", tx.originalCurrency)
                put("reportingAmountMinor", tx.reportingAmountMinor)
                put("reportingCurrency", tx.reportingCurrency)
                put("exchangeRate", tx.exchangeRate)
                put("categoryId", tx.categoryId)
                put("accountId", tx.accountId)
                put("toAccountId", tx.toAccountId)
                put("txTimestampMillis", tx.txTimestampMillis)
                put("description", tx.description)
                put("merchant", tx.merchant)
                put("notes", tx.notes)
            })
        }
        root.put("transactions", txArray)

        val accArray = JSONArray()
        for (acc in dao.getAllAccountsOnce()) {
            accArray.put(JSONObject().apply {
                put("id", acc.id)
                put("name", acc.name)
                put("accountType", acc.accountType)
                put("currency", acc.currency)
                put("openingBalanceMinor", acc.openingBalanceMinor)
            })
        }
        root.put("accounts", accArray)
        return root.toString(2)
    }

    suspend fun clearAllLocalData() {
        dao.clearAllUserTables()
    }
}
