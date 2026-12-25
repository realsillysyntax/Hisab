package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.CsvParsedRow
import com.example.core.FinancialInsightsEngine
import com.example.core.InsightItem
import com.example.core.SafeToSpendBreakdown
import com.example.core.SafeToSpendEngine
import com.example.core.TxSnapshot
import com.example.data.HisabRepository
import com.example.data.local.AccountEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.DebtEntity
import com.example.data.local.HisabDatabase
import com.example.data.local.JournalEntryEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.RecurringBillEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.example.data.remote.FirestoreSyncRepository
import com.example.data.remote.HisabAuthManager
import com.example.i18n.AppLanguage
import com.example.i18n.HisabStrings
import com.example.i18n.stringsFor
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemeMode
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

data class HisabUiState(
    val prefs: UserPreferences = UserPreferences(),
    val strings: HisabStrings = stringsFor(AppLanguage.EN),
    val accounts: List<AccountEntity> = emptyList(),
    val accountBalances: Map<String, Long> = emptyMap(),
    val liquidBalanceMinor: Long = 0L,
    val creditCardDebtMinor: Long = 0L,
    val categories: List<CategoryEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val monthIncomeMinor: Long = 0L,
    val monthExpenseMinor: Long = 0L,
    val prevMonthExpenseMinor: Long = 0L,
    val safeToSpend: SafeToSpendBreakdown = SafeToSpendBreakdown(0, 0, 0, null, 30, 0),
    val budgets: List<BudgetEntity> = emptyList(),
    val budgetSpentMap: Map<String, Long> = emptyMap(),
    val debts: List<DebtEntity> = emptyList(),
    val bills: List<RecurringBillEntity> = emptyList(),
    val annualRecurringMinor: Long = 0L,
    val goals: List<SavingsGoalEntity> = emptyList(),
    val journal: List<JournalEntryEntity> = emptyList(),
    val insights: List<InsightItem> = emptyList(),
    val currentUser: FirebaseUser? = null,
    val isPinUnlocked: Boolean = false,
    val isSyncing: Boolean = false,
    val statusBanner: String? = null,
    val lastDeletedTx: TransactionEntity? = null,
    val ready: Boolean = false,
)

private data class BaseDataBundle(
    val prefs: UserPreferences,
    val accounts: List<AccountEntity>,
    val categories: List<CategoryEntity>,
    val transactions: List<TransactionEntity>,
)

private data class PlanDataBundle(
    val budgets: List<BudgetEntity>,
    val debts: List<DebtEntity>,
    val bills: List<RecurringBillEntity>,
    val goals: List<SavingsGoalEntity>,
    val journal: List<JournalEntryEntity>,
)

private data class MetaState(
    val user: FirebaseUser? = HisabAuthManager.currentUser,
    val pinUnlocked: Boolean = false,
    val isSyncing: Boolean = false,
    val statusBanner: String? = null,
    val lastDeletedTx: TransactionEntity? = null,
)

class HisabViewModel(
    private val repository: HisabRepository,
    private val prefsRepo: PreferencesRepository,
    private val cloudSync: FirestoreSyncRepository,
) : ViewModel() {

    private val metaState = MutableStateFlow(MetaState(user = HisabAuthManager.currentUser))

    private val baseFlow = combine(
        prefsRepo.preferences,
        repository.accounts,
        repository.categories,
        repository.transactions,
    ) { prefs, accounts, cats, txs ->
        BaseDataBundle(prefs, accounts, cats, txs)
    }

    private val planFlow = combine(
        repository.budgets,
        repository.debts,
        repository.bills,
        repository.goals,
        repository.journal,
    ) { budgets, debts, bills, goals, journal ->
        PlanDataBundle(budgets, debts, bills, goals, journal)
    }

    val uiState: StateFlow<HisabUiState> = combine(
        baseFlow,
        planFlow,
        metaState,
    ) { base, plan, meta ->
        buildUiState(base, plan, meta)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HisabUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private fun buildUiState(base: BaseDataBundle, plan: PlanDataBundle, meta: MetaState): HisabUiState {
        val prefs = base.prefs
        val strings = stringsFor(prefs.language)
        val catsById = base.categories.associateBy { it.id }
        val accountsById = base.accounts.associateBy { it.id }

        // Exact integer minor-unit balances per account
        val balances = base.accounts.associate { it.id to it.openingBalanceMinor }.toMutableMap()
        for (tx in base.transactions) {
            val amt = tx.reportingAmountMinor
            when (tx.txType) {
                "INCOME", "REFUND", "DEBT_RECEIVED" -> {
                    balances[tx.accountId] = (balances[tx.accountId] ?: 0L) + amt
                }
                "EXPENSE", "DEBT_REPAYMENT" -> {
                    balances[tx.accountId] = (balances[tx.accountId] ?: 0L) - amt
                }
                "TRANSFER", "CREDIT_CARD_PAYMENT" -> {
                    balances[tx.accountId] = (balances[tx.accountId] ?: 0L) - amt
                    val dest = tx.toAccountId
                    if (!dest.isNullOrBlank()) {
                        balances[dest] = (balances[dest] ?: 0L) + amt
                    }
                }
                "ADJUSTMENT" -> {
                    balances[tx.accountId] = (balances[tx.accountId] ?: 0L) + amt
                }
            }
        }

        val liquidBalance = base.accounts
            .filter { !it.archived && it.accountType != "CREDIT_CARD" }
            .sumOf { balances[it.id] ?: 0L }
        val cardDebt = base.accounts
            .filter { !it.archived && it.accountType == "CREDIT_CARD" }
            .sumOf { (-(balances[it.id] ?: 0L)).coerceAtLeast(0L) }

        val cal = Calendar.getInstance()
        val curYear = cal.get(Calendar.YEAR)
        val curMonth = cal.get(Calendar.MONTH)
        val prevCal = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
        val prevYear = prevCal.get(Calendar.YEAR)
        val prevMonth = prevCal.get(Calendar.MONTH)

        val currentMonthTxs = base.transactions.filter { tx ->
            val tc = Calendar.getInstance().apply { timeInMillis = tx.txTimestampMillis }
            tc.get(Calendar.YEAR) == curYear && tc.get(Calendar.MONTH) == curMonth
        }
        val prevMonthTxs = base.transactions.filter { tx ->
            val tc = Calendar.getInstance().apply { timeInMillis = tx.txTimestampMillis }
            tc.get(Calendar.YEAR) == prevYear && tc.get(Calendar.MONTH) == prevMonth
        }

        // Exclude transfers & card repayments from income/expense totals to prevent double-counting
        val monthIncome = currentMonthTxs
            .filter { it.txType == "INCOME" || it.txType == "REFUND" }
            .sumOf { it.reportingAmountMinor }
        val monthExpense = currentMonthTxs
            .filter { it.txType == "EXPENSE" }
            .sumOf { it.reportingAmountMinor }
        val prevMonthExpense = prevMonthTxs
            .filter { it.txType == "EXPENSE" }
            .sumOf { it.reportingAmountMinor }

        val budgetSpentMap = plan.budgets.associate { b ->
            val spent = currentMonthTxs
                .filter { tx ->
                    tx.txType == "EXPENSE" && (b.categoryId == null || tx.categoryId == b.categoryId)
                }
                .sumOf { it.reportingAmountMinor }
            b.id to spent
        }

        val overallBudget = plan.budgets.firstOrNull { it.categoryId == null }
        val overallRemaining = overallBudget?.let { (it.limitMinor - (budgetSpentMap[it.id] ?: 0L)) }

        val now = System.currentTimeMillis()
        val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000
        val upcomingBillsMinor = plan.bills
            .filter { it.active && it.billType == "EXPENSE" && it.nextDueMillis <= now + thirtyDaysMs }
            .sumOf { it.amountMinor }

        val annualRecurring = plan.bills
            .filter { it.active && it.billType == "EXPENSE" }
            .sumOf { bill ->
                when (bill.schedule) {
                    "DAILY" -> bill.amountMinor * 365L
                    "WEEKLY" -> bill.amountMinor * 52L
                    "YEARLY" -> bill.amountMinor
                    else -> bill.amountMinor * 12L
                }
            }

        val savingsReserved = plan.goals.filter { !it.completed }.sumOf {
            (it.targetMinor - it.savedMinor).coerceAtLeast(0L) / 6L // gentle monthly reserve estimate
        }.coerceAtMost(liquidBalance.coerceAtLeast(0L) / 2L)

        val safeToSpend = SafeToSpendEngine.calculate(
            liquidBalanceMinor = liquidBalance,
            upcomingBillsMinor = upcomingBillsMinor,
            savingsReserveMinor = savingsReserved,
            overallBudgetRemainingMinor = overallRemaining,
            nowMillis = now,
        )

        val txSnapshots = currentMonthTxs.map { tx ->
            val c = catsById[tx.categoryId]
            TxSnapshot(
                id = tx.id,
                txType = tx.txType,
                reportingAmountMinor = tx.reportingAmountMinor,
                categoryNameEn = c?.nameEn ?: "Other",
                categoryNameBn = c?.nameBn ?: "অন্যান্য",
                timestampMillis = tx.txTimestampMillis,
            )
        }
        val budgetTriples = plan.budgets.map { b ->
            Triple(b.name, budgetSpentMap[b.id] ?: 0L, b.limitMinor)
        }
        val insights = FinancialInsightsEngine.generate(
            currentMonthTxs = txSnapshots,
            previousMonthExpenseMinor = prevMonthExpense,
            currencyCode = prefs.defaultCurrency,
            useBanglaDigits = prefs.useBanglaDigits,
            budgetUtilizations = budgetTriples,
            annualRecurringMinor = annualRecurring,
        )

        val lockRequired = prefs.hasPinLock || prefs.biometricLockEnabled
        val pinOk = !lockRequired || meta.pinUnlocked
        return HisabUiState(
            prefs = prefs,
            strings = strings,
            accounts = base.accounts,
            accountBalances = balances,
            liquidBalanceMinor = liquidBalance,
            creditCardDebtMinor = cardDebt,
            categories = base.categories,
            transactions = base.transactions,
            monthIncomeMinor = monthIncome,
            monthExpenseMinor = monthExpense,
            prevMonthExpenseMinor = prevMonthExpense,
            safeToSpend = safeToSpend,
            budgets = plan.budgets,
            budgetSpentMap = budgetSpentMap,
            debts = plan.debts,
            bills = plan.bills,
            annualRecurringMinor = annualRecurring,
            goals = plan.goals,
            journal = plan.journal,
            insights = insights,
            currentUser = meta.user,
            isPinUnlocked = pinOk,
            isSyncing = meta.isSyncing,
            statusBanner = meta.statusBanner,
            lastDeletedTx = meta.lastDeletedTx,
            ready = true,
        )
    }

    // Auth Actions
    fun onAuthStateChanged(user: FirebaseUser?) {
        metaState.value = metaState.value.copy(user = user)
        if (user != null) {
            viewModelScope.launch {
                prefsRepo.setGuestMode(false)
            }
        }
    }

    fun triggerCloudSync() {
        val state = uiState.value
        val user = metaState.value.user ?: return
        viewModelScope.launch {
            metaState.value = metaState.value.copy(isSyncing = true)
            val res = repository.syncAllToCloud(state.prefs, user.displayName)
            val msg = if (res.isSuccess) {
                state.strings.migrateGuestSuccess
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Sync failed"
            }
            metaState.value = metaState.value.copy(isSyncing = false, statusBanner = msg)
        }
    }

    fun clearStatusBanner() {
        metaState.value = metaState.value.copy(statusBanner = null)
    }

    fun deleteAccountDataAndReset() {
        viewModelScope.launch {
            if (HisabAuthManager.currentUser != null) {
                cloudSync.deleteUserCloudRoot()
            }
            repository.clearAllLocalData()
            repository.ensureSeeded()
            metaState.value = metaState.value.copy(statusBanner = "Data cleared")
        }
    }

    // Preferences
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(lang) }
    fun setCurrency(code: String) = viewModelScope.launch { prefsRepo.setCurrency(code) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    fun setAccentPreset(preset: AccentPreset) = viewModelScope.launch { prefsRepo.setAccentPreset(preset) }
    fun setBanglaDigits(enabled: Boolean) = viewModelScope.launch { prefsRepo.setBanglaDigits(enabled) }
    fun setPrivacyMode(enabled: Boolean) = viewModelScope.launch { prefsRepo.setPrivacyMode(enabled) }
    fun setZeroBased(enabled: Boolean) = viewModelScope.launch { prefsRepo.setZeroBasedBudgeting(enabled) }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { prefsRepo.setReducedMotion(enabled) }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setBiometricLock(enabled)
            metaState.value = metaState.value.copy(pinUnlocked = true)
        }
    }

    fun completeOnboarding(guestMode: Boolean, startingAccountType: String) {
        viewModelScope.launch {
            val cur = uiState.value.prefs.defaultCurrency
            repository.ensureSeeded(cur, startingAccountType)
            prefsRepo.completeOnboarding(guestMode)
        }
    }

    fun setPinLock(pin: String) {
        viewModelScope.launch {
            prefsRepo.setPin(pin)
            metaState.value = metaState.value.copy(pinUnlocked = true)
        }
    }

    fun removePinLock() {
        viewModelScope.launch {
            prefsRepo.clearPin()
            metaState.value = metaState.value.copy(pinUnlocked = true)
        }
    }

    fun attemptUnlockPin(pin: String): Boolean {
        val ok = prefsRepo.verifyPin(pin, uiState.value.prefs)
        if (ok) metaState.value = metaState.value.copy(pinUnlocked = true)
        return ok
    }

    fun unlockWithBiometric() {
        metaState.value = metaState.value.copy(pinUnlocked = true)
    }

    // CRUD
    fun saveTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.saveTransaction(tx)
            prefsRepo.rememberLastEntryDefaults(tx.accountId, tx.categoryId)
            metaState.value = metaState.value.copy(statusBanner = uiState.value.strings.transactionSaved)
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
            metaState.value = metaState.value.copy(lastDeletedTx = tx, statusBanner = uiState.value.strings.transactionDeleted)
        }
    }

    fun undoLastDelete() {
        val tx = metaState.value.lastDeletedTx ?: return
        viewModelScope.launch {
            repository.saveTransaction(tx)
            metaState.value = metaState.value.copy(lastDeletedTx = null)
        }
    }

    fun duplicateTransaction(tx: TransactionEntity) {
        val copy = tx.copy(
            id = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            txTimestampMillis = System.currentTimeMillis(),
            createdAtMillis = System.currentTimeMillis(),
            updatedAtMillis = System.currentTimeMillis(),
            syncState = "PENDING",
        )
        saveTransaction(copy)
    }

    fun saveAccount(account: AccountEntity) = viewModelScope.launch { repository.saveAccount(account) }
    fun saveCategory(cat: CategoryEntity) = viewModelScope.launch { repository.saveCategory(cat) }
    fun saveBudget(budget: BudgetEntity) = viewModelScope.launch { repository.saveBudget(budget) }
    fun deleteBudget(id: String) = viewModelScope.launch { repository.deleteBudget(id) }
    fun saveDebt(debt: DebtEntity) = viewModelScope.launch { repository.saveDebt(debt) }
    fun deleteDebt(id: String) = viewModelScope.launch { repository.deleteDebt(id) }

    fun recordDebtRepayment(debt: DebtEntity, repayMinor: Long, accountId: String) {
        viewModelScope.launch {
            val newRemaining = (debt.remainingMinor - repayMinor).coerceAtLeast(0L)
            repository.saveDebt(debt.copy(remainingMinor = newRemaining, settled = newRemaining == 0L))
            val txType = if (debt.direction == "LENT") "DEBT_RECEIVED" else "DEBT_REPAYMENT"
            repository.saveTransaction(
                TransactionEntity(
                    id = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                    txType = txType,
                    amountMinor = repayMinor,
                    originalCurrency = debt.currency,
                    reportingAmountMinor = repayMinor,
                    reportingCurrency = uiState.value.prefs.defaultCurrency,
                    exchangeRate = "1.00",
                    accountId = accountId,
                    description = "${debt.personName} (${debt.direction})",
                    notes = "Debt repayment linked to ${debt.personName}",
                )
            )
        }
    }

    fun saveBill(bill: RecurringBillEntity) = viewModelScope.launch { repository.saveBill(bill) }
    fun deleteBill(id: String) = viewModelScope.launch { repository.deleteBill(id) }

    fun markBillPaid(bill: RecurringBillEntity) {
        viewModelScope.launch {
            val cal = Calendar.getInstance().apply { timeInMillis = bill.nextDueMillis }
            when (bill.schedule) {
                "DAILY" -> cal.add(Calendar.DAY_OF_YEAR, 1)
                "WEEKLY" -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                "YEARLY" -> cal.add(Calendar.YEAR, 1)
                else -> cal.add(Calendar.MONTH, 1)
            }
            repository.saveBill(bill.copy(nextDueMillis = cal.timeInMillis, lastPaidMillis = System.currentTimeMillis()))
            repository.saveTransaction(
                TransactionEntity(
                    id = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                    txType = bill.billType,
                    amountMinor = bill.amountMinor,
                    originalCurrency = bill.currency,
                    reportingAmountMinor = bill.amountMinor,
                    reportingCurrency = uiState.value.prefs.defaultCurrency,
                    exchangeRate = "1.00",
                    categoryId = bill.categoryId ?: if (bill.billType == "INCOME") "cat_salary" else "cat_bills",
                    accountId = bill.accountId,
                    description = bill.title,
                    merchant = bill.title,
                )
            )
        }
    }

    fun saveGoal(goal: SavingsGoalEntity) = viewModelScope.launch { repository.saveGoal(goal) }
    fun deleteGoal(id: String) = viewModelScope.launch { repository.deleteGoal(id) }

    fun adjustGoal(goal: SavingsGoalEntity, deltaMinor: Long) {
        viewModelScope.launch {
            val next = (goal.savedMinor + deltaMinor).coerceAtLeast(0L)
            repository.saveGoal(goal.copy(savedMinor = next, completed = next >= goal.targetMinor))
        }
    }

    fun saveJournal(entry: JournalEntryEntity) = viewModelScope.launch { repository.saveJournal(entry) }
    fun deleteJournal(id: String) = viewModelScope.launch { repository.deleteJournal(id) }

    fun importCsv(rows: List<CsvParsedRow>, accountId: String) {
        viewModelScope.launch {
            val imported = repository.importCsvRows(rows, accountId, uiState.value.prefs.defaultCurrency)
            metaState.value = metaState.value.copy(statusBanner = "Imported $imported entries")
        }
    }

    suspend fun exportCsvString(): String = repository.buildCsvStatement()
    suspend fun exportJsonBackup(): String = repository.buildJsonBackup()

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appCtx = context.applicationContext
                val db = HisabDatabase.getInstance(appCtx)
                val cloud = FirestoreSyncRepository(appCtx)
                val repo = HisabRepository(db.hisabDao(), cloud)
                val prefs = PreferencesRepository(appCtx)
                return HisabViewModel(repo, prefs, cloud) as T
            }
        }
    }
}
