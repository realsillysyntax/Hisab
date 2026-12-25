package com.example.data

import com.example.core.CsvImportExport
import com.example.core.CsvParsedRow
import com.example.core.MoneyMath
import com.example.data.local.AccountEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.DebtEntity
import com.example.data.local.DefaultSeedData
import com.example.data.local.HisabDao
import com.example.data.local.JournalEntryEntity
import com.example.data.local.RecurringBillEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.data.remote.FirestoreSyncRepository
import com.example.data.remote.HisabAuthManager
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class HisabRepository(
    private val dao: HisabDao,
    private val cloudSync: FirestoreSyncRepository,
) {
    val accounts: Flow<List<AccountEntity>> = dao.observeAccounts()
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val budgets: Flow<List<BudgetEntity>> = dao.observeBudgets()
    val debts: Flow<List<DebtEntity>> = dao.observeDebts()
    val bills: Flow<List<RecurringBillEntity>> = dao.observeBills()
    val goals: Flow<List<SavingsGoalEntity>> = dao.observeGoals()
    val journal: Flow<List<JournalEntryEntity>> = dao.observeJournal()

    suspend fun ensureSeeded(currency: String = "BDT", startingAccountType: String = "CASH") {
        if (dao.getAllCategoriesOnce().isEmpty()) {
            dao.upsertCategories(DefaultSeedData.defaultCategories())
        }
        if (dao.getAllAccountsOnce().isEmpty()) {
            dao.upsertAccounts(DefaultSeedData.defaultAccounts(currency, startingAccountType))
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

    suspend fun syncAllToCloud(prefs: UserPreferences, displayName: String?): Result<Int> {
        if (HisabAuthManager.currentUser == null) {
            return Result.failure(IllegalStateException("Not signed in"))
        }
        cloudSync.syncProfile(prefs, displayName)
        dao.getAllAccountsOnce().forEach { cloudSync.pushAccount(it) }
        val localTxs = dao.getAllTransactionsOnce()
        var syncedCount = 0
        for (tx in localTxs) {
            val res = cloudSync.pushTransaction(tx)
            if (res.isSuccess) {
                dao.upsertTransaction(tx.copy(syncState = "SYNCED"))
                syncedCount++
            }
        }
        dao.getAllBudgetsOnce().forEach { cloudSync.pushBudget(it) }
        dao.getAllJournalOnce().forEach { cloudSync.pushJournal(it) }
        // Pull any cloud-only transactions
        cloudSync.fetchTransactions().getOrNull()?.let { remoteTxs ->
            val localIds = localTxs.map { it.id }.toSet()
            val missing = remoteTxs.filter { it.id !in localIds }
            if (missing.isNotEmpty()) dao.upsertTransactions(missing)
        }
        return Result.success(syncedCount)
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
        dao.clearTransactions()
        dao.clearAccounts()
        dao.clearBudgets()
        dao.clearDebts()
        dao.clearBills()
        dao.clearGoals()
        dao.clearJournal()
    }
}
