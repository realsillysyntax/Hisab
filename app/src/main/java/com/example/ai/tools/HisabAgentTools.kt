package com.example.ai.tools
import com.zakiahasan.hisab.R

import com.example.ai.AgentNavDestination
import com.example.ai.ToolPermissionTier
import com.example.core.ExperienceProfile
import com.example.core.MoneyMath
import com.example.core.SharedExpenseEngine
import com.example.core.SupportedCurrency
import com.example.data.local.AccountEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.DebtEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.RecurringBillEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.SharedGroupEntity
import com.example.data.local.SharedGroupMemberEntity
import com.example.data.local.TransactionEntity
import com.example.i18n.AppLanguage
import com.example.ui.HisabUiState
import com.example.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Execution bridge exposing full-access Hisab app capabilities to registered agent tools.
 * Intentionally excludes PIN lock, biometric lock, and raw API vault credentials.
 */
interface HisabAgentActionBridge {
    fun currentState(): HisabUiState

    suspend fun saveTransaction(tx: TransactionEntity)
    suspend fun deleteTransaction(tx: TransactionEntity)

    suspend fun saveAccount(account: AccountEntity)
    suspend fun saveBudget(budget: BudgetEntity)
    suspend fun deleteBudget(id: String)

    suspend fun saveBill(bill: RecurringBillEntity)
    suspend fun markBillPaid(bill: RecurringBillEntity)
    suspend fun deleteBill(id: String)

    suspend fun saveDebt(debt: DebtEntity)
    suspend fun recordDebtRepayment(debt: DebtEntity, repayMinor: Long, accountId: String)
    suspend fun deleteDebt(id: String)

    suspend fun saveGoal(goal: SavingsGoalEntity)
    suspend fun adjustGoal(goal: SavingsGoalEntity, deltaMinor: Long)
    suspend fun deleteGoal(id: String)

    suspend fun saveJournal(entry: JournalEntryEntity)
    suspend fun deleteJournal(id: String)

    suspend fun createSharedGroup(name: String, isTwoPerson: Boolean, otherMemberNames: List<String>): SharedGroupEntity?
    suspend fun addSharedGroupExpense(group: SharedGroupEntity, title: String, paidBy: SharedGroupMemberEntity, amountMinor: Long, notes: String)
    suspend fun recordSharedSettlement(group: SharedGroupEntity, fromMember: SharedGroupMemberEntity, toMember: SharedGroupMemberEntity, amountMinor: Long, note: String)

    suspend fun navigateTo(destination: AgentNavDestination)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setCurrency(currencyCode: String)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setPrivacyMode(enabled: Boolean)
    suspend fun setBanglaDigits(enabled: Boolean)
    suspend fun setExperienceProfile(profile: ExperienceProfile)
}

object HisabAgentToolKit {
    private const val MAX_MONEY_AMOUNT = 1_000_000_000.0
    private val DAY_MS = 86_400_000L

    fun buildRegistry(): AgentToolRegistry = AgentToolRegistry(
        listOf(
            // READ TOOLS (11)
            GetFinancialOverviewTool,
            ListAccountsTool,
            ListCategoriesTool,
            ListTransactionsTool,
            GetSpendingAnalyticsTool,
            ListBudgetsTool,
            ListRecurringBillsTool,
            ListDebtsTool,
            ListSavingsGoalsTool,
            ListJournalEntriesTool,
            ListSharedGroupsTool,
            // WRITE TOOLS (16)
            AddTransactionTool,
            UpdateTransactionTool,
            CreateAccountTool,
            UpsertBudgetTool,
            UpsertRecurringBillTool,
            MarkBillPaidTool,
            AddDebtTool,
            RecordDebtRepaymentTool,
            UpsertSavingsGoalTool,
            AdjustSavingsGoalTool,
            AddJournalEntryTool,
            CreateSharedGroupTool,
            AddSharedGroupExpenseTool,
            RecordSharedSettlementTool,
            NavigateAppTool,
            UpdateAppPreferenceTool,
            // DESTRUCTIVE TOOLS (6)
            DeleteTransactionTool,
            DeleteBudgetTool,
            DeleteBillTool,
            DeleteDebtTool,
            DeleteSavingsGoalTool,
            DeleteJournalEntryTool,
        )
    )

    private fun parseAmountMinor(args: JSONObject, key: String = "amount"): Long? {
        if (!args.has(key) || args.isNull(key)) return null
        val raw = args.get(key).toString()
        return MoneyMath.parseToMinorUnits(raw)
    }

    private fun parseIsoDateMillis(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        val formats = listOf("yyyy-MM-dd HH:mm", "yyyy-MM-dd'T'HH:mm", "yyyy-MM-dd")
        for (pattern in formats) {
            runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
                return fmt.parse(trimmed)?.time
            }
        }
        return null
    }

    private fun formatDate(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(millis))

    private fun formatMoney(minor: Long, state: HisabUiState): String =
        MoneyMath.formatMoney(minor, state.prefs.defaultCurrency, useBanglaDigits = false)

    private fun resolveAccount(state: HisabUiState, query: String?): AccountEntity? {
        val active = state.accounts.filter { !it.archived }
        if (active.isEmpty()) return null
        if (query.isNullOrBlank()) {
            val lastId = state.prefs.lastUsedAccountId
            return active.firstOrNull { it.id == lastId } ?: active.first()
        }
        val q = query.trim()
        return active.firstOrNull { it.id.equals(q, ignoreCase = true) }
            ?: active.firstOrNull { it.name.equals(q, ignoreCase = true) }
            ?: active.firstOrNull { it.accountType.equals(q, ignoreCase = true) }
            ?: active.firstOrNull { it.name.contains(q, ignoreCase = true) || q.contains(it.name, ignoreCase = true) }
            ?: active.firstOrNull { it.accountType.contains(q, ignoreCase = true) }
    }

    private fun resolveCategory(state: HisabUiState, query: String?, txType: String): String? {
        val kind = if (txType == "INCOME" || txType == "REFUND") "INCOME" else "EXPENSE"
        val matchingKind = state.categories.filter { it.kind.equals(kind, ignoreCase = true) && !it.archived }
        if (query.isNullOrBlank()) {
            return if (kind == "INCOME") "cat_other_income" else "cat_other_expense"
        }
        val q = query.trim()
        val all = state.categories.filter { !it.archived }
        return all.firstOrNull { it.id.equals(q, ignoreCase = true) }?.id
            ?: matchingKind.firstOrNull { it.nameEn.equals(q, ignoreCase = true) || it.nameBn.equals(q, ignoreCase = true) }?.id
            ?: matchingKind.firstOrNull { it.nameEn.contains(q, ignoreCase = true) || it.nameBn.contains(q, ignoreCase = true) }?.id
            ?: all.firstOrNull { it.nameEn.contains(q, ignoreCase = true) || it.nameBn.contains(q, ignoreCase = true) }?.id
            ?: if (kind == "INCOME") "cat_other_income" else "cat_other_expense"
    }

    private fun txToJson(tx: TransactionEntity, state: HisabUiState): JSONObject {
        val accName = state.accounts.firstOrNull { it.id == tx.accountId }?.name ?: tx.accountId
        val cat = state.categories.firstOrNull { it.id == tx.categoryId }
        return JSONObject().apply {
            put("id", tx.id)
            put("txType", tx.txType)
            put("amount", MoneyMath.minorToDecimalString(tx.amountMinor))
            put("amountMinor", tx.amountMinor)
            put("currency", tx.originalCurrency)
            put("formatted", formatMoney(tx.reportingAmountMinor, state))
            put("accountId", tx.accountId)
            put("accountName", accName)
            put("toAccountId", tx.toAccountId ?: "")
            put("categoryId", tx.categoryId ?: "")
            put("categoryEn", cat?.nameEn ?: "")
            put("categoryBn", cat?.nameBn ?: "")
            put("description", tx.description)
            put("merchant", tx.merchant)
            put("notes", tx.notes)
            put("txTimestampMillis", tx.txTimestampMillis)
            put("date", formatDate(tx.txTimestampMillis))
        }
    }

    private fun txEntityFromSnapshotJson(raw: String): TransactionEntity? = runCatching {
        val j = JSONObject(raw)
        TransactionEntity(
            id = j.getString("id"),
            txType = j.getString("txType"),
            amountMinor = j.getLong("amountMinor"),
            originalCurrency = j.optString("originalCurrency", "BDT"),
            reportingAmountMinor = j.optLong("reportingAmountMinor", j.getLong("amountMinor")),
            reportingCurrency = j.optString("reportingCurrency", "BDT"),
            exchangeRate = j.optString("exchangeRate", "1.00"),
            categoryId = j.optString("categoryId").takeIf { it.isNotBlank() },
            accountId = j.getString("accountId"),
            toAccountId = j.optString("toAccountId").takeIf { it.isNotBlank() },
            txTimestampMillis = j.optLong("txTimestampMillis", System.currentTimeMillis()),
            description = j.optString("description"),
            merchant = j.optString("merchant"),
            notes = j.optString("notes"),
        )
    }.getOrNull()

    private fun txEntityToSnapshotJson(tx: TransactionEntity): String = JSONObject().apply {
        put("id", tx.id)
        put("txType", tx.txType)
        put("amountMinor", tx.amountMinor)
        put("originalCurrency", tx.originalCurrency)
        put("reportingAmountMinor", tx.reportingAmountMinor)
        put("reportingCurrency", tx.reportingCurrency)
        put("exchangeRate", tx.exchangeRate)
        put("categoryId", tx.categoryId ?: "")
        put("accountId", tx.accountId)
        put("toAccountId", tx.toAccountId ?: "")
        put("txTimestampMillis", tx.txTimestampMillis)
        put("description", tx.description)
        put("merchant", tx.merchant)
        put("notes", tx.notes)
    }.toString()

    // =========================================================================
    // READ TOOLS
    // =========================================================================

    private object GetFinancialOverviewTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "get_financial_overview",
            description = "Returns the user's overall Hisab financial snapshot: liquid balance, credit card debt, current month income, expenses, net flow, daily safe-to-spend, and counts of accounts/budgets/bills/debts/goals.",
            permissionTier = ToolPermissionTier.READ,
        )

        override fun describeIntent(args: JSONObject) = "Inspect overall financial summary"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val netFlow = st.monthIncomeMinor - st.monthExpenseMinor
            val result = JSONObject().apply {
                put("currency", st.prefs.defaultCurrency)
                put("language", st.prefs.language.code)
                put("experienceProfile", st.prefs.experienceProfile.name)
                put("liquidBalance", formatMoney(st.liquidBalanceMinor, st))
                put("creditCardDebt", formatMoney(st.creditCardDebtMinor, st))
                put("monthIncome", formatMoney(st.monthIncomeMinor, st))
                put("monthExpense", formatMoney(st.monthExpenseMinor, st))
                put("prevMonthExpense", formatMoney(st.prevMonthExpenseMinor, st))
                put("monthNetFlow", formatMoney(netFlow, st))
                put("safeToSpendDaily", formatMoney(st.safeToSpend.safePerDayMinor, st))
                put("daysLeftInCycle", st.safeToSpend.daysRemaining)
                put("upcomingBillsTotal", formatMoney(st.safeToSpend.upcomingBillsMinor, st))
                put("accountsCount", st.accounts.count { !it.archived })
                put("transactionsCount", st.transactions.size)
                put("budgetsCount", st.budgets.size)
                put("openDebtsCount", st.debts.count { !it.settled && it.remainingMinor > 0 })
                put("activeBillsCount", st.bills.count { it.active })
                put("goalsCount", st.goals.size)
                put("sharedGroupsCount", st.sharedGroups.size)
            }
            return ToolExecutionOutcome(true, "Loaded financial overview", result)
        }
    }

    private object ListAccountsTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_accounts",
            description = "Lists all accounts/wallets (Cash, bKash, Nagad, Bank, Rocket, Savings, Credit Card) with IDs and live computed balances.",
            permissionTier = ToolPermissionTier.READ,
        )

        override fun describeIntent(args: JSONObject) = "List accounts and balances"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val arr = JSONArray()
            st.accounts.filter { !it.archived }.forEach { acc ->
                val bal = st.accountBalances[acc.id] ?: acc.openingBalanceMinor
                arr.put(JSONObject().apply {
                    put("id", acc.id)
                    put("name", acc.name)
                    put("type", acc.accountType)
                    put("currency", acc.currency)
                    put("balance", MoneyMath.minorToDecimalString(bal))
                    put("formattedBalance", MoneyMath.formatMoney(bal, acc.currency))
                })
            }
            return ToolExecutionOutcome(true, "Listed ${arr.length()} accounts", JSONObject().put("accounts", arr))
        }
    }

    private object ListCategoriesTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_categories",
            description = "Lists all available income and expense categories with their IDs and English/Bangla names.",
            permissionTier = ToolPermissionTier.READ,
            parameters = listOf(
                ToolParameterSpec("kind", JsonParamType.STRING, "Optional filter: EXPENSE or INCOME", enumValues = listOf("EXPENSE", "INCOME")),
            ),
        )

        override fun describeIntent(args: JSONObject) = "List spending & income categories"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val kind = args.optString("kind").trim()
            val cats = st.categories.filter { !it.archived && (kind.isEmpty() || it.kind.equals(kind, ignoreCase = true)) }
            val arr = JSONArray()
            cats.forEach { c ->
                arr.put(JSONObject().apply {
                    put("id", c.id)
                    put("nameEn", c.nameEn)
                    put("nameBn", c.nameBn)
                    put("kind", c.kind)
                })
            }
            return ToolExecutionOutcome(true, "Listed ${arr.length()} categories", JSONObject().put("categories", arr))
        }
    }

    private object ListTransactionsTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_transactions",
            description = "Queries the user's transaction ledger with optional filters by type, category, account, search keyword, recent days, and limit.",
            permissionTier = ToolPermissionTier.READ,
            parameters = listOf(
                ToolParameterSpec("txType", JsonParamType.STRING, "Optional filter by transaction type", enumValues = listOf("EXPENSE", "INCOME", "TRANSFER", "REFUND", "DEBT_RECEIVED", "DEBT_REPAYMENT", "CREDIT_CARD_PAYMENT", "ADJUSTMENT")),
                ToolParameterSpec("category", JsonParamType.STRING, "Optional category ID or name"),
                ToolParameterSpec("account", JsonParamType.STRING, "Optional account ID or name"),
                ToolParameterSpec("query", JsonParamType.STRING, "Optional keyword search in description, merchant, or notes"),
                ToolParameterSpec("days", JsonParamType.INTEGER, "Optional lookback window in days (e.g. 7, 30)", minNumber = 1.0, maxNumber = 3650.0),
                ToolParameterSpec("limit", JsonParamType.INTEGER, "Max transactions to return (default 20, max 50)", minNumber = 1.0, maxNumber = 50.0),
            ),
        )

        override fun describeIntent(args: JSONObject) = "Search transactions"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val txType = args.optString("txType").trim()
            val catQuery = args.optString("category").trim()
            val accQuery = args.optString("account").trim()
            val keyword = args.optString("query").trim()
            val days = if (args.has("days") && !args.isNull("days")) args.optInt("days", 0) else 0
            val limit = args.optInt("limit", 20).coerceIn(1, 50)
            val cutoff = if (days > 0) System.currentTimeMillis() - days * DAY_MS else 0L

            val resolvedAccId = if (accQuery.isNotBlank()) resolveAccount(st, accQuery)?.id else null
            val matchingCatIds = if (catQuery.isNotBlank()) {
                st.categories.filter {
                    it.id.equals(catQuery, ignoreCase = true) ||
                        it.nameEn.contains(catQuery, ignoreCase = true) ||
                        it.nameBn.contains(catQuery, ignoreCase = true)
                }.map { it.id }.toSet()
            } else emptySet()

            val filtered = st.transactions.filter { tx ->
                (txType.isEmpty() || tx.txType.equals(txType, ignoreCase = true)) &&
                    (cutoff == 0L || tx.txTimestampMillis >= cutoff) &&
                    (resolvedAccId == null || tx.accountId == resolvedAccId || tx.toAccountId == resolvedAccId) &&
                    (matchingCatIds.isEmpty() || tx.categoryId in matchingCatIds) &&
                    (keyword.isEmpty() ||
                        tx.description.contains(keyword, ignoreCase = true) ||
                        tx.merchant.contains(keyword, ignoreCase = true) ||
                        tx.notes.contains(keyword, ignoreCase = true))
            }
            val totalMinor = filtered.sumOf { it.reportingAmountMinor }
            val arr = JSONArray()
            filtered.take(limit).forEach { arr.put(txToJson(it, st)) }
            val result = JSONObject().apply {
                put("matchedCount", filtered.size)
                put("returnedCount", arr.length())
                put("matchedTotalFormatted", formatMoney(totalMinor, st))
                put("transactions", arr)
            }
            return ToolExecutionOutcome(true, "Found ${filtered.size} transactions", result)
        }
    }

    private object GetSpendingAnalyticsTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "get_spending_analytics",
            description = "Returns deterministic spending analytics: top categories this month, spending spikes vs 3-month average, budget exceed risks, daily allowance, and monthly report history.",
            permissionTier = ToolPermissionTier.READ,
        )

        override fun describeIntent(args: JSONObject) = "Analyze spending patterns and anomalies"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val analysis = st.deterministicBudgetAnalysis
            val topCats = JSONArray()
            analysis?.topSpendingCategories?.forEach { (en, bn, minor) ->
                topCats.put(JSONObject().apply {
                    put("nameEn", en)
                    put("nameBn", bn)
                    put("amount", formatMoney(minor, st))
                })
            }
            val spikes = JSONArray()
            analysis?.topCategoryAnomalies?.forEach { a ->
                spikes.put(JSONObject().apply {
                    put("categoryEn", a.categoryNameEn)
                    put("categoryBn", a.categoryNameBn)
                    put("currentMonth", formatMoney(a.currentMonthMinor, st))
                    put("threeMonthAvg", formatMoney(a.threeMonthAvgMinor, st))
                    put("spikePercent", a.spikePercent)
                })
            }
            val months = JSONArray()
            st.monthlyReports.take(6).forEach { r ->
                months.put(JSONObject().apply {
                    put("monthKey", r.monthKey)
                    put("income", formatMoney(r.incomeMinor, st))
                    put("expense", formatMoney(r.totalExpenseMinor, st))
                    put("netFlow", formatMoney(r.netFlowMinor, st))
                    put("txCount", r.transactionCount)
                })
            }
            val result = JSONObject().apply {
                put("confidence", analysis?.confidence?.name ?: "LOW")
                put("highestExceedRisk", analysis?.highestExceedRisk?.name ?: "LOW")
                put("budgetsAtRiskCount", analysis?.budgetsAtRiskCount ?: 0)
                put("basicDailyAllowance", formatMoney(analysis?.overallBasicDailyMinor ?: st.safeToSpend.basicSafePerDayMinor, st))
                put("adjustedDailyAllowance", formatMoney(analysis?.overallAdjustedDailyMinor ?: st.safeToSpend.adjustedSafePerDayMinor, st))
                put("topCategories", topCats)
                put("spendingSpikes", spikes)
                put("monthlyHistory", months)
            }
            return ToolExecutionOutcome(true, "Computed spending analytics", result)
        }
    }

    private object ListBudgetsTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_budgets",
            description = "Lists all active budgets with limit, spent, remaining, daily safe limit, and exceed risk.",
            permissionTier = ToolPermissionTier.READ,
        )

        override fun describeIntent(args: JSONObject) = "List budgets and progress"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val arr = JSONArray()
            st.budgets.forEach { b ->
                val m = st.budgetMetricsMap[b.id]
                val spent = m?.spentMinor ?: st.budgetSpentMap[b.id] ?: 0L
                val remaining = (b.limitMinor - spent).coerceAtLeast(0L)
                arr.put(JSONObject().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("period", b.period)
                    put("categoryId", b.categoryId ?: "")
                    put("limit", formatMoney(b.limitMinor, st))
                    put("spent", formatMoney(spent, st))
                    put("remaining", formatMoney(remaining, st))
                    put("remainingDays", m?.remainingDays ?: 0)
                    put("dailySafe", formatMoney(m?.adjustedDailySafeMinor ?: 0L, st))
                    put("status", m?.trackStatus?.name ?: "ON_TRACK")
                    put("exceedRisk", m?.exceedRisk?.name ?: "LOW")
                })
            }
            return ToolExecutionOutcome(true, "Listed ${arr.length()} budgets", JSONObject().put("budgets", arr))
        }
    }

    private object ListRecurringBillsTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_recurring_bills",
            description = "Lists all recurring bills and scheduled income entries with amounts, schedules, and next due dates.",
            permissionTier = ToolPermissionTier.READ,
        )

        override fun describeIntent(args: JSONObject) = "List recurring bills"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val arr = JSONArray()
            st.bills.forEach { b ->
                arr.put(JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("amount", formatMoney(b.amountMinor, st))
                    put("schedule", b.schedule)
                    put("billType", b.billType)
                    put("nextDueDate", formatDate(b.nextDueMillis))
                    put("active", b.active)
                    put("accountId", b.accountId)
                })
            }
            return ToolExecutionOutcome(true, "Listed ${arr.length()} recurring bills", JSONObject().put("bills", arr))
        }
    }

    private object ListDebtsTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_debts",
            description = "Lists all lent and borrowed personal debts with person names, original & remaining amounts, due dates, and settled status.",
            permissionTier = ToolPermissionTier.READ,
        )

        override fun describeIntent(args: JSONObject) = "List debts and dues"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val arr = JSONArray()
            st.debts.forEach { d ->
                arr.put(JSONObject().apply {
                    put("id", d.id)
                    put("personName", d.personName)
                    put("direction", d.direction)
                    put("original", MoneyMath.formatMoney(d.originalMinor, d.currency))
                    put("remaining", MoneyMath.formatMoney(d.remainingMinor, d.currency))
                    put("settled", d.settled)
                    put("dueDate", d.dueDateMillis?.let { formatDate(it) } ?: "")
                    put("notes", d.notes)
                })
            }
            return ToolExecutionOutcome(true, "Listed ${arr.length()} debts", JSONObject().put("debts", arr))
        }
    }

    private object ListSavingsGoalsTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_savings_goals",
            description = "Lists all savings goals with saved vs target amounts, completion percentage, and target dates.",
            permissionTier = ToolPermissionTier.READ,
        )

        override fun describeIntent(args: JSONObject) = "List savings goals"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val arr = JSONArray()
            st.goals.forEach { g ->
                val pct = if (g.targetMinor > 0) ((g.savedMinor * 100L) / g.targetMinor).coerceIn(0L, 100L) else 0L
                arr.put(JSONObject().apply {
                    put("id", g.id)
                    put("title", g.title)
                    put("saved", MoneyMath.formatMoney(g.savedMinor, g.currency))
                    put("target", MoneyMath.formatMoney(g.targetMinor, g.currency))
                    put("progressPercent", pct)
                    put("completed", g.completed)
                    put("categoryLabel", g.categoryLabel)
                    put("targetDate", g.targetDateMillis?.let { formatDate(it) } ?: "")
                })
            }
            return ToolExecutionOutcome(true, "Listed ${arr.length()} savings goals", JSONObject().put("goals", arr))
        }
    }

    private object ListJournalEntriesTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_journal_entries",
            description = "Lists recent financial journal notes with title, content, mood, and date.",
            permissionTier = ToolPermissionTier.READ,
            parameters = listOf(
                ToolParameterSpec("limit", JsonParamType.INTEGER, "Max entries to return (default 10)", minNumber = 1.0, maxNumber = 30.0),
            ),
        )

        override fun describeIntent(args: JSONObject) = "Read financial journal notes"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val limit = args.optInt("limit", 10).coerceIn(1, 30)
            val arr = JSONArray()
            st.journal.take(limit).forEach { j ->
                arr.put(JSONObject().apply {
                    put("id", j.id)
                    put("title", j.title)
                    put("content", j.content)
                    put("mood", j.mood)
                    put("date", formatDate(j.entryDateMillis))
                })
            }
            return ToolExecutionOutcome(true, "Listed ${arr.length()} journal entries", JSONObject().put("entries", arr))
        }
    }

    private object ListSharedGroupsTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "list_shared_groups",
            description = "Lists shared expense splitter groups with members, total shared spend, and net balances.",
            permissionTier = ToolPermissionTier.READ,
        )

        override fun describeIntent(args: JSONObject) = "List shared expense groups"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val arr = JSONArray()
            st.sharedGroups.forEach { g ->
                val members = st.sharedGroupMembers.filter { it.groupId == g.id }
                val expenses = st.sharedGroupExpenses.filter { it.groupId == g.id }
                val settlements = st.sharedGroupSettlements.filter { it.groupId == g.id }
                val adjustments = st.sharedGroupAdjustments.filter { it.groupId == g.id }
                val summary = SharedExpenseEngine.computeGroupSummary(g.id, members, expenses, settlements, adjustments)
                val memArr = JSONArray()
                summary.memberSummaries.forEach { ms ->
                    memArr.put(JSONObject().apply {
                        put("memberKey", ms.member.memberKey)
                        put("name", ms.member.displayName)
                        put("netBalance", MoneyMath.formatMoney(ms.netMinor, g.currency))
                    })
                }
                arr.put(JSONObject().apply {
                    put("id", g.id)
                    put("name", g.name)
                    put("currency", g.currency)
                    put("totalSpent", MoneyMath.formatMoney(summary.totalExpenseMinor, g.currency))
                    put("expenseCount", expenses.size)
                    put("members", memArr)
                })
            }
            return ToolExecutionOutcome(true, "Listed ${arr.length()} shared groups", JSONObject().put("groups", arr))
        }
    }

    // =========================================================================
    // WRITE TOOLS
    // =========================================================================

    private object AddTransactionTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "add_transaction",
            description = "Adds a new financial transaction (expense, income, transfer, refund, etc.) to the user's Hisab ledger using exact MoneyMath precision.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("txType", JsonParamType.STRING, "Transaction type", required = true, enumValues = listOf("EXPENSE", "INCOME", "TRANSFER", "REFUND", "DEBT_RECEIVED", "DEBT_REPAYMENT", "CREDIT_CARD_PAYMENT", "ADJUSTMENT")),
                ToolParameterSpec("amount", JsonParamType.NUMBER, "Positive amount in major currency units (e.g. 350 or 49.50)", required = true, minNumber = 0.01, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("category", JsonParamType.STRING, "Category ID or English/Bangla name (e.g. 'Food & Dining', 'à¦–à¦¾à¦¬à¦¾à¦°', 'Transport', 'Salary')"),
                ToolParameterSpec("account", JsonParamType.STRING, "Source account ID or name (e.g. 'Cash', 'bKash', 'Nagad', 'Bank'). Defaults to last used account."),
                ToolParameterSpec("toAccount", JsonParamType.STRING, "Destination account ID or name (required for TRANSFER or CREDIT_CARD_PAYMENT)"),
                ToolParameterSpec("description", JsonParamType.STRING, "Short human description of the transaction", required = true),
                ToolParameterSpec("merchant", JsonParamType.STRING, "Optional merchant or store name"),
                ToolParameterSpec("notes", JsonParamType.STRING, "Optional extra notes"),
                ToolParameterSpec("dateIso", JsonParamType.STRING, "Optional ISO date 'yyyy-MM-dd' or 'yyyy-MM-dd HH:mm'. Defaults to now."),
            ),
        )

        override fun describeIntent(args: JSONObject): String {
            val type = args.optString("txType", "EXPENSE")
            val amt = args.opt("amount")?.toString() ?: "?"
            val desc = args.optString("description")
            return "Add $type of $amt ($desc)"
        }

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val txType = args.getString("txType").trim().uppercase(Locale.US)
            val amountMinor = parseAmountMinor(args, "amount")
                ?: return ToolExecutionOutcome(false, "Invalid amount", JSONObject().put("error", "Invalid amount"))
            if (amountMinor <= 0L) {
                return ToolExecutionOutcome(false, "Amount must be positive", JSONObject().put("error", "Amount must be positive"))
            }
            val account = resolveAccount(st, args.optString("account"))
                ?: return ToolExecutionOutcome(false, "No active account found", JSONObject().put("error", "No active account found"))
            val toAccount = if (txType == "TRANSFER" || txType == "CREDIT_CARD_PAYMENT") {
                resolveAccount(st, args.optString("toAccount"))
                    ?: return ToolExecutionOutcome(false, "Destination account required for $txType", JSONObject().put("error", "Specify a valid toAccount"))
            } else null

            val categoryId = if (txType == "TRANSFER") null else resolveCategory(st, args.optString("category"), txType)
            val ts = parseIsoDateMillis(args.optString("dateIso")) ?: System.currentTimeMillis()
            val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val tx = TransactionEntity(
                id = txId,
                txType = txType,
                amountMinor = amountMinor,
                originalCurrency = account.currency,
                reportingAmountMinor = amountMinor,
                reportingCurrency = st.prefs.defaultCurrency,
                exchangeRate = "1.00",
                categoryId = categoryId,
                accountId = account.id,
                toAccountId = toAccount?.id,
                txTimestampMillis = ts,
                description = args.optString("description").trim(),
                merchant = args.optString("merchant").trim(),
                notes = args.optString("notes").trim(),
            )
            bridge.saveTransaction(tx)
            val formatted = formatMoney(amountMinor, st)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Added $txType $formatted (${tx.description}) via ${account.name}",
                resultJson = JSONObject().put("saved", true).put("transaction", txToJson(tx, st)),
                undoSnapshot = ToolUndoSnapshot(entityType = "TRANSACTION", operation = "CREATED", createdId = tx.id),
            )
        }
    }

    private object UpdateTransactionTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "update_transaction",
            description = "Updates an existing transaction by its ID. Only provided fields are modified.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("transactionId", JsonParamType.STRING, "Existing transaction ID (from list_transactions)", required = true),
                ToolParameterSpec("amount", JsonParamType.NUMBER, "Optional new amount", minNumber = 0.01, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("category", JsonParamType.STRING, "Optional new category ID or name"),
                ToolParameterSpec("account", JsonParamType.STRING, "Optional new account ID or name"),
                ToolParameterSpec("description", JsonParamType.STRING, "Optional new description"),
                ToolParameterSpec("merchant", JsonParamType.STRING, "Optional new merchant"),
                ToolParameterSpec("notes", JsonParamType.STRING, "Optional new notes"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Update transaction ${args.optString("transactionId")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val id = args.getString("transactionId").trim()
            val existing = st.transactions.firstOrNull { it.id == id }
                ?: return ToolExecutionOutcome(false, "Transaction not found", JSONObject().put("error", "Transaction '$id' not found"))
            val newAmt = if (args.has("amount") && !args.isNull("amount")) parseAmountMinor(args, "amount") ?: existing.amountMinor else existing.amountMinor
            val newAcc = if (args.has("account") && !args.isNull("account")) resolveAccount(st, args.optString("account"))?.id ?: existing.accountId else existing.accountId
            val newCat = if (args.has("category") && !args.isNull("category")) resolveCategory(st, args.optString("category"), existing.txType) else existing.categoryId
            val updated = existing.copy(
                amountMinor = newAmt,
                reportingAmountMinor = newAmt,
                accountId = newAcc,
                categoryId = newCat,
                description = if (args.has("description") && !args.isNull("description")) args.optString("description").trim() else existing.description,
                merchant = if (args.has("merchant") && !args.isNull("merchant")) args.optString("merchant").trim() else existing.merchant,
                notes = if (args.has("notes") && !args.isNull("notes")) args.optString("notes").trim() else existing.notes,
                updatedAtMillis = System.currentTimeMillis(),
            )
            bridge.saveTransaction(updated)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Updated transaction '${updated.description}' (${formatMoney(updated.amountMinor, st)})",
                resultJson = JSONObject().put("updated", true).put("transaction", txToJson(updated, st)),
                undoSnapshot = ToolUndoSnapshot(
                    entityType = "TRANSACTION",
                    operation = "UPDATED",
                    createdId = existing.id,
                    beforeJson = txEntityToSnapshotJson(existing),
                ),
            )
        }
    }

    private object CreateAccountTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "create_account",
            description = "Creates a new financial wallet or account (Cash, Bank, bKash, Nagad, Rocket, Savings, Credit Card, or Custom).",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("name", JsonParamType.STRING, "Display name for the account", required = true),
                ToolParameterSpec("accountType", JsonParamType.STRING, "Account type", required = true, enumValues = listOf("CASH", "BANK", "BKASH", "NAGAD", "ROCKET", "SAVINGS", "CREDIT_CARD", "CUSTOM")),
                ToolParameterSpec("openingBalance", JsonParamType.NUMBER, "Opening balance in major units (default 0)", minNumber = 0.0, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("currency", JsonParamType.STRING, "Optional 3-letter currency code (defaults to app currency)"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Create account '${args.optString("name")}' (${args.optString("accountType")})"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val name = args.getString("name").trim()
            val type = args.getString("accountType").trim().uppercase(Locale.US)
            val openingMinor = parseAmountMinor(args, "openingBalance") ?: 0L
            val cur = args.optString("currency").trim().uppercase(Locale.US).ifBlank { st.prefs.defaultCurrency }
            val acc = AccountEntity(
                id = "acc_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                name = name,
                accountType = type,
                currency = cur,
                openingBalanceMinor = openingMinor,
            )
            bridge.saveAccount(acc)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Created account '$name' ($type)",
                resultJson = JSONObject().put("created", true).put("accountId", acc.id).put("name", acc.name),
            )
        }
    }

    private object UpsertBudgetTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "upsert_budget",
            description = "Creates or updates a spending budget (overall or for a specific category) with DAILY, WEEKLY, or MONTHLY period.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("budgetId", JsonParamType.STRING, "Optional existing budget ID to update"),
                ToolParameterSpec("name", JsonParamType.STRING, "Budget name (e.g. 'Monthly Food Budget')", required = true),
                ToolParameterSpec("limit", JsonParamType.NUMBER, "Spending limit in major units", required = true, minNumber = 1.0, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("period", JsonParamType.STRING, "Budget period", enumValues = listOf("DAILY", "WEEKLY", "MONTHLY")),
                ToolParameterSpec("category", JsonParamType.STRING, "Optional category ID or name; omit for an overall budget"),
                ToolParameterSpec("notes", JsonParamType.STRING, "Optional budget notes"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Save budget '${args.optString("name")}' with limit ${args.opt("limit")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val limitMinor = parseAmountMinor(args, "limit")
                ?: return ToolExecutionOutcome(false, "Invalid limit", JSONObject().put("error", "Invalid limit"))
            val existingId = args.optString("budgetId").trim()
            val existing = existingId.takeIf { it.isNotBlank() }?.let { id -> st.budgets.firstOrNull { it.id == id } }
            val catRaw = args.optString("category").trim()
            val categoryId = if (catRaw.isBlank()) existing?.categoryId else resolveCategory(st, catRaw, "EXPENSE")
            val period = args.optString("period").trim().uppercase(Locale.US).ifBlank { existing?.period ?: "MONTHLY" }
            val budget = BudgetEntity(
                id = existing?.id ?: "bud_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                name = args.getString("name").trim(),
                categoryId = categoryId,
                period = period,
                limitMinor = limitMinor,
                assignedMinor = limitMinor,
                groupType = existing?.groupType ?: "FLEXIBLE",
                notes = args.optString("notes").trim().ifBlank { existing?.notes.orEmpty() },
                createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
                updatedAtMillis = System.currentTimeMillis(),
            )
            bridge.saveBudget(budget)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Saved budget '${budget.name}' (${formatMoney(limitMinor, st)} / $period)",
                resultJson = JSONObject().put("saved", true).put("budgetId", budget.id).put("name", budget.name).put("limit", formatMoney(limitMinor, st)),
                undoSnapshot = if (existing == null) ToolUndoSnapshot("BUDGET", "CREATED", createdId = budget.id) else null,
            )
        }
    }

    private object UpsertRecurringBillTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "upsert_recurring_bill",
            description = "Creates or updates a recurring bill or scheduled income.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("billId", JsonParamType.STRING, "Optional existing bill ID to update"),
                ToolParameterSpec("title", JsonParamType.STRING, "Bill title (e.g. 'Internet Bill', 'House Rent')", required = true),
                ToolParameterSpec("amount", JsonParamType.NUMBER, "Amount in major units", required = true, minNumber = 0.01, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("schedule", JsonParamType.STRING, "Recurrence schedule", enumValues = listOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY")),
                ToolParameterSpec("billType", JsonParamType.STRING, "EXPENSE or INCOME", enumValues = listOf("EXPENSE", "INCOME")),
                ToolParameterSpec("account", JsonParamType.STRING, "Account ID or name"),
                ToolParameterSpec("nextDueDateIso", JsonParamType.STRING, "Next due date 'yyyy-MM-dd' (defaults to 7 days from now)"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Save recurring bill '${args.optString("title")}' (${args.opt("amount")})"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val amountMinor = parseAmountMinor(args, "amount")
                ?: return ToolExecutionOutcome(false, "Invalid amount", JSONObject().put("error", "Invalid amount"))
            val existing = args.optString("billId").trim().takeIf { it.isNotBlank() }?.let { id -> st.bills.firstOrNull { it.id == id } }
            val acc = resolveAccount(st, args.optString("account"))
                ?: return ToolExecutionOutcome(false, "No account found", JSONObject().put("error", "No account found"))
            val billType = args.optString("billType").trim().uppercase(Locale.US).ifBlank { existing?.billType ?: "EXPENSE" }
            val schedule = args.optString("schedule").trim().uppercase(Locale.US).ifBlank { existing?.schedule ?: "MONTHLY" }
            val nextDue = parseIsoDateMillis(args.optString("nextDueDateIso"))
                ?: existing?.nextDueMillis
                ?: (System.currentTimeMillis() + 7 * DAY_MS)
            val bill = RecurringBillEntity(
                id = existing?.id ?: "bill_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                title = args.getString("title").trim(),
                amountMinor = amountMinor,
                currency = st.prefs.defaultCurrency,
                accountId = acc.id,
                categoryId = if (billType == "INCOME") "cat_salary" else "cat_bills",
                schedule = schedule,
                billType = billType,
                nextDueMillis = nextDue,
                active = true,
            )
            bridge.saveBill(bill)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Saved recurring bill '${bill.title}' (${formatMoney(amountMinor, st)}, $schedule)",
                resultJson = JSONObject().put("saved", true).put("billId", bill.id).put("nextDueDate", formatDate(nextDue)),
                undoSnapshot = if (existing == null) ToolUndoSnapshot("BILL", "CREATED", createdId = bill.id) else null,
            )
        }
    }

    private object MarkBillPaidTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "mark_bill_paid",
            description = "Marks an existing recurring bill as paid, logs its transaction in the ledger, and advances its next due date.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("billIdOrTitle", JsonParamType.STRING, "Bill ID or title", required = true),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Mark recurring bill '${args.optString("billIdOrTitle")}' as paid"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val q = args.getString("billIdOrTitle").trim()
            val bill = st.bills.firstOrNull { it.id.equals(q, ignoreCase = true) }
                ?: st.bills.firstOrNull { it.title.equals(q, ignoreCase = true) }
                ?: st.bills.firstOrNull { it.title.contains(q, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Bill not found", JSONObject().put("error", "Bill '$q' not found"))
            bridge.markBillPaid(bill)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Marked bill '${bill.title}' (${formatMoney(bill.amountMinor, st)}) paid",
                resultJson = JSONObject().put("paid", true).put("billId", bill.id).put("title", bill.title),
            )
        }
    }

    private object AddDebtTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "add_debt",
            description = "Records a personal debt (money LENT to someone or BORROWED from someone).",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("personName", JsonParamType.STRING, "Person's name", required = true),
                ToolParameterSpec("direction", JsonParamType.STRING, "LENT (they owe you) or BORROWED (you owe them)", required = true, enumValues = listOf("LENT", "BORROWED")),
                ToolParameterSpec("amount", JsonParamType.NUMBER, "Debt amount in major units", required = true, minNumber = 0.01, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("dueDateIso", JsonParamType.STRING, "Optional due date 'yyyy-MM-dd'"),
                ToolParameterSpec("notes", JsonParamType.STRING, "Optional notes"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Record ${args.optString("direction")} debt of ${args.opt("amount")} with ${args.optString("personName")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val amountMinor = parseAmountMinor(args, "amount")
                ?: return ToolExecutionOutcome(false, "Invalid amount", JSONObject().put("error", "Invalid amount"))
            val debt = DebtEntity(
                id = "debt_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                personName = args.getString("personName").trim(),
                direction = args.getString("direction").trim().uppercase(Locale.US),
                originalMinor = amountMinor,
                remainingMinor = amountMinor,
                currency = st.prefs.defaultCurrency,
                dueDateMillis = parseIsoDateMillis(args.optString("dueDateIso")),
                notes = args.optString("notes").trim(),
            )
            bridge.saveDebt(debt)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Recorded ${debt.direction} ${formatMoney(amountMinor, st)} (${debt.personName})",
                resultJson = JSONObject().put("saved", true).put("debtId", debt.id),
                undoSnapshot = ToolUndoSnapshot("DEBT", "CREATED", createdId = debt.id),
            )
        }
    }

    private object RecordDebtRepaymentTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "record_debt_repayment",
            description = "Records a partial or full repayment against an open debt and logs the linked ledger transaction.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("debtIdOrPerson", JsonParamType.STRING, "Debt ID or person's name", required = true),
                ToolParameterSpec("amount", JsonParamType.NUMBER, "Repayment amount in major units", required = true, minNumber = 0.01, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("account", JsonParamType.STRING, "Optional account ID or name for the repayment"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Record debt repayment of ${args.opt("amount")} for ${args.optString("debtIdOrPerson")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val q = args.getString("debtIdOrPerson").trim()
            val debt = st.debts.firstOrNull { !it.settled && it.id.equals(q, ignoreCase = true) }
                ?: st.debts.firstOrNull { !it.settled && it.personName.equals(q, ignoreCase = true) }
                ?: st.debts.firstOrNull { !it.settled && it.personName.contains(q, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Open debt not found", JSONObject().put("error", "Open debt '$q' not found"))
            val repayMinor = parseAmountMinor(args, "amount")
                ?: return ToolExecutionOutcome(false, "Invalid amount", JSONObject().put("error", "Invalid amount"))
            val acc = resolveAccount(st, args.optString("account"))
                ?: return ToolExecutionOutcome(false, "No account found", JSONObject().put("error", "No account found"))
            bridge.recordDebtRepayment(debt, repayMinor, acc.id)
            val newRemaining = (debt.remainingMinor - repayMinor).coerceAtLeast(0L)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Recorded ${formatMoney(repayMinor, st)} repayment for ${debt.personName}",
                resultJson = JSONObject()
                    .put("repaid", true)
                    .put("debtId", debt.id)
                    .put("newRemaining", formatMoney(newRemaining, st))
                    .put("settled", newRemaining == 0L),
            )
        }
    }

    private object UpsertSavingsGoalTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "upsert_savings_goal",
            description = "Creates or updates a savings goal with target amount and optional initial saved amount & target date.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("goalId", JsonParamType.STRING, "Optional existing goal ID to update"),
                ToolParameterSpec("title", JsonParamType.STRING, "Goal title (e.g. 'Emergency Fund', 'Laptop')", required = true),
                ToolParameterSpec("targetAmount", JsonParamType.NUMBER, "Target amount in major units", required = true, minNumber = 1.0, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("savedAmount", JsonParamType.NUMBER, "Optional currently saved amount", minNumber = 0.0, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("categoryLabel", JsonParamType.STRING, "Optional category label (default General)"),
                ToolParameterSpec("targetDateIso", JsonParamType.STRING, "Optional target date 'yyyy-MM-dd'"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Save savings goal '${args.optString("title")}' (target ${args.opt("targetAmount")})"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val targetMinor = parseAmountMinor(args, "targetAmount")
                ?: return ToolExecutionOutcome(false, "Invalid target amount", JSONObject().put("error", "Invalid targetAmount"))
            val existing = args.optString("goalId").trim().takeIf { it.isNotBlank() }?.let { id -> st.goals.firstOrNull { it.id == id } }
            val savedMinor = parseAmountMinor(args, "savedAmount") ?: existing?.savedMinor ?: 0L
            val goal = SavingsGoalEntity(
                id = existing?.id ?: "goal_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                title = args.getString("title").trim(),
                targetMinor = targetMinor,
                savedMinor = savedMinor,
                currency = st.prefs.defaultCurrency,
                targetDateMillis = parseIsoDateMillis(args.optString("targetDateIso")) ?: existing?.targetDateMillis,
                categoryLabel = args.optString("categoryLabel").trim().ifBlank { existing?.categoryLabel ?: "General" },
                completed = savedMinor >= targetMinor,
            )
            bridge.saveGoal(goal)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Saved goal '${goal.title}' (target ${formatMoney(targetMinor, st)})",
                resultJson = JSONObject().put("saved", true).put("goalId", goal.id),
                undoSnapshot = if (existing == null) ToolUndoSnapshot("GOAL", "CREATED", createdId = goal.id) else null,
            )
        }
    }

    private object AdjustSavingsGoalTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "adjust_savings_goal",
            description = "Adds money to (positive delta) or withdraws money from (negative delta) an existing savings goal.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("goalIdOrTitle", JsonParamType.STRING, "Goal ID or title", required = true),
                ToolParameterSpec("deltaAmount", JsonParamType.NUMBER, "Amount to add (positive) or subtract (negative)", required = true, minNumber = -MAX_MONEY_AMOUNT, maxNumber = MAX_MONEY_AMOUNT),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Adjust savings goal '${args.optString("goalIdOrTitle")}' by ${args.opt("deltaAmount")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val q = args.getString("goalIdOrTitle").trim()
            val goal = st.goals.firstOrNull { it.id.equals(q, ignoreCase = true) }
                ?: st.goals.firstOrNull { it.title.equals(q, ignoreCase = true) }
                ?: st.goals.firstOrNull { it.title.contains(q, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Savings goal not found", JSONObject().put("error", "Goal '$q' not found"))
            val deltaMinor = parseAmountMinor(args, "deltaAmount")
                ?: return ToolExecutionOutcome(false, "Invalid deltaAmount", JSONObject().put("error", "Invalid deltaAmount"))
            bridge.adjustGoal(goal, deltaMinor)
            val nextSaved = (goal.savedMinor + deltaMinor).coerceAtLeast(0L)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Updated '${goal.title}' saved amount to ${formatMoney(nextSaved, st)}",
                resultJson = JSONObject().put("updated", true).put("goalId", goal.id).put("newSaved", formatMoney(nextSaved, st)),
            )
        }
    }

    private object AddJournalEntryTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "add_journal_entry",
            description = "Creates a financial journal note in Hisab with title, body content, and mood.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("title", JsonParamType.STRING, "Journal note title", required = true),
                ToolParameterSpec("content", JsonParamType.STRING, "Journal reflection or money note body", required = true, maxLength = 2000),
                ToolParameterSpec("mood", JsonParamType.STRING, "Mood tag", enumValues = listOf("CALM", "MINDFUL", "PROUD", "CAUTIOUS")),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Write journal entry '${args.optString("title")}'"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val entry = JournalEntryEntity(
                id = "jrn_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                title = args.getString("title").trim(),
                content = args.getString("content").trim(),
                mood = args.optString("mood").trim().uppercase(Locale.US).ifBlank { "MINDFUL" },
            )
            bridge.saveJournal(entry)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Saved journal note '${entry.title}'",
                resultJson = JSONObject().put("saved", true).put("journalId", entry.id),
                undoSnapshot = ToolUndoSnapshot("JOURNAL", "CREATED", createdId = entry.id),
            )
        }
    }

    private object CreateSharedGroupTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "create_shared_group",
            description = "Creates a new shared bill-splitting group with the specified member names.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("name", JsonParamType.STRING, "Group name (e.g. 'Sylhet Trip', 'Flatmates')", required = true),
                ToolParameterSpec("memberNames", JsonParamType.ARRAY_STRING, "Other member names to include in the group", required = true),
                ToolParameterSpec("isTwoPerson", JsonParamType.BOOLEAN, "True for a 2-person split group"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Create shared group '${args.optString("name")}'"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val name = args.getString("name").trim()
            val arr = args.getJSONArray("memberNames")
            val names = buildList {
                for (i in 0 until arr.length()) {
                    val m = arr.optString(i).trim()
                    if (m.isNotBlank()) add(m)
                }
            }
            if (names.isEmpty()) {
                return ToolExecutionOutcome(false, "Provide at least one member name", JSONObject().put("error", "memberNames cannot be empty"))
            }
            val isTwo = args.optBoolean("isTwoPerson", names.size == 1)
            val group = bridge.createSharedGroup(name, isTwo, names)
                ?: return ToolExecutionOutcome(false, "Failed to create shared group", JSONObject().put("error", "Could not create group"))
            return ToolExecutionOutcome(
                ok = true,
                summary = "Created shared group '${group.name}' with ${names.joinToString(", ")}",
                resultJson = JSONObject().put("created", true).put("groupId", group.id).put("name", group.name),
            )
        }
    }

    private object AddSharedGroupExpenseTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "add_shared_group_expense",
            description = "Logs an equal-split shared expense inside an existing shared group.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("groupIdOrName", JsonParamType.STRING, "Group ID or group name", required = true),
                ToolParameterSpec("title", JsonParamType.STRING, "Expense title (e.g. 'Dinner', 'Electricity')", required = true),
                ToolParameterSpec("amount", JsonParamType.NUMBER, "Total shared expense amount", required = true, minNumber = 0.01, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("paidByName", JsonParamType.STRING, "Optional name of member who paid (defaults to group owner / You)"),
                ToolParameterSpec("notes", JsonParamType.STRING, "Optional notes"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Add shared expense '${args.optString("title")}' (${args.opt("amount")}) in ${args.optString("groupIdOrName")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val gq = args.getString("groupIdOrName").trim()
            val group = st.sharedGroups.firstOrNull { it.id.equals(gq, ignoreCase = true) }
                ?: st.sharedGroups.firstOrNull { it.name.equals(gq, ignoreCase = true) }
                ?: st.sharedGroups.firstOrNull { it.name.contains(gq, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Shared group not found", JSONObject().put("error", "Shared group '$gq' not found"))
            val members = st.sharedGroupMembers.filter { it.groupId == group.id }
            if (members.isEmpty()) {
                return ToolExecutionOutcome(false, "Group has no members", JSONObject().put("error", "No members in group"))
            }
            val payerQuery = args.optString("paidByName").trim()
            val payer = if (payerQuery.isBlank()) {
                members.firstOrNull { it.role == SharedExpenseEngine.ROLE_OWNER } ?: members.first()
            } else {
                members.firstOrNull { it.displayName.equals(payerQuery, ignoreCase = true) }
                    ?: members.firstOrNull { it.displayName.contains(payerQuery, ignoreCase = true) }
                    ?: members.first()
            }
            val amountMinor = parseAmountMinor(args, "amount")
                ?: return ToolExecutionOutcome(false, "Invalid amount", JSONObject().put("error", "Invalid amount"))
            val title = args.getString("title").trim()
            bridge.addSharedGroupExpense(group, title, payer, amountMinor, args.optString("notes").trim())
            return ToolExecutionOutcome(
                ok = true,
                summary = "Added shared expense '$title' (${MoneyMath.formatMoney(amountMinor, group.currency)}) in '${group.name}' paid by ${payer.displayName}",
                resultJson = JSONObject().put("added", true).put("groupId", group.id).put("paidBy", payer.displayName),
            )
        }
    }

    private object RecordSharedSettlementTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "record_shared_settlement",
            description = "Records a settlement payment between two members of a shared expense group.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("groupIdOrName", JsonParamType.STRING, "Group ID or name", required = true),
                ToolParameterSpec("fromMemberName", JsonParamType.STRING, "Name of member paying", required = true),
                ToolParameterSpec("toMemberName", JsonParamType.STRING, "Name of member receiving", required = true),
                ToolParameterSpec("amount", JsonParamType.NUMBER, "Settlement amount", required = true, minNumber = 0.01, maxNumber = MAX_MONEY_AMOUNT),
                ToolParameterSpec("note", JsonParamType.STRING, "Optional note"),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Record settlement ${args.opt("amount")} from ${args.optString("fromMemberName")} to ${args.optString("toMemberName")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val gq = args.getString("groupIdOrName").trim()
            val group = st.sharedGroups.firstOrNull { it.id.equals(gq, ignoreCase = true) || it.name.contains(gq, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Shared group not found", JSONObject().put("error", "Group '$gq' not found"))
            val members = st.sharedGroupMembers.filter { it.groupId == group.id }
            val fromQ = args.getString("fromMemberName").trim()
            val toQ = args.getString("toMemberName").trim()
            val fromM = members.firstOrNull { it.displayName.contains(fromQ, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Member '$fromQ' not found", JSONObject().put("error", "Member '$fromQ' not found"))
            val toM = members.firstOrNull { it.displayName.contains(toQ, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Member '$toQ' not found", JSONObject().put("error", "Member '$toQ' not found"))
            if (fromM.memberKey == toM.memberKey) {
                return ToolExecutionOutcome(false, "From and to members must differ", JSONObject().put("error", "Cannot settle with same member"))
            }
            val amountMinor = parseAmountMinor(args, "amount")
                ?: return ToolExecutionOutcome(false, "Invalid amount", JSONObject().put("error", "Invalid amount"))
            bridge.recordSharedSettlement(group, fromM, toM, amountMinor, args.optString("note").trim())
            return ToolExecutionOutcome(
                ok = true,
                summary = "Recorded settlement of ${MoneyMath.formatMoney(amountMinor, group.currency)} from ${fromM.displayName} to ${toM.displayName}",
                resultJson = JSONObject().put("settled", true).put("groupId", group.id),
            )
        }
    }

    private object NavigateAppTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "navigate_app",
            description = "Navigates the user directly to any screen inside the Hisab app.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec(
                    name = "destination",
                    type = JsonParamType.STRING,
                    description = "Target screen route in Hisab",
                    required = true,
                    enumValues = AgentNavDestination.entries.map { it.key },
                ),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Open screen ${args.optString("destination")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val dest = AgentNavDestination.fromKey(args.getString("destination"))
                ?: return ToolExecutionOutcome(false, "Unknown destination", JSONObject().put("error", "Unknown destination"))
            bridge.navigateTo(dest)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Opened ${dest.key}",
                resultJson = JSONObject().put("navigated", true).put("destination", dest.key),
            )
        }
    }

    private object UpdateAppPreferenceTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "update_app_preference",
            description = "Updates safe Hisab app preferences: language (en/bn), currency (BDT/USD/EUR/GBP/INR/SAR), themeMode (dark/light/system), privacyMode (true/false), banglaDigits (true/false), or experienceProfile (STUDENT/PROFESSIONAL/PERSONAL). Security PIN/biometric locks cannot be changed by AI.",
            permissionTier = ToolPermissionTier.WRITE,
            parameters = listOf(
                ToolParameterSpec("language", JsonParamType.STRING, "App language", enumValues = listOf("en", "bn")),
                ToolParameterSpec("currency", JsonParamType.STRING, "Default currency", enumValues = SupportedCurrency.entries.map { it.code }),
                ToolParameterSpec("themeMode", JsonParamType.STRING, "Theme mode", enumValues = listOf("dark", "light", "system")),
                ToolParameterSpec("privacyMode", JsonParamType.BOOLEAN, "Mask balances on dashboard"),
                ToolParameterSpec("banglaDigits", JsonParamType.BOOLEAN, "Render Bengali numerals"),
                ToolParameterSpec("experienceProfile", JsonParamType.STRING, "Experience profile mode", enumValues = listOf("STUDENT", "PROFESSIONAL", "PERSONAL")),
            ),
        )

        override fun describeIntent(args: JSONObject) = "Update app settings"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val changed = mutableListOf<String>()
            if (args.has("language") && !args.isNull("language")) {
                val lang = if (args.optString("language").equals("bn", ignoreCase = true)) AppLanguage.BN else AppLanguage.EN
                bridge.setLanguage(lang)
                changed.add("language=${lang.code}")
            }
            if (args.has("currency") && !args.isNull("currency")) {
                val cur = SupportedCurrency.fromCode(args.optString("currency")).code
                bridge.setCurrency(cur)
                changed.add("currency=$cur")
            }
            if (args.has("themeMode") && !args.isNull("themeMode")) {
                val mode = when (args.optString("themeMode").lowercase(Locale.US)) {
                    "light" -> ThemeMode.LIGHT
                    "system" -> ThemeMode.SYSTEM
                    else -> ThemeMode.DARK
                }
                bridge.setThemeMode(mode)
                changed.add("themeMode=${mode.key}")
            }
            if (args.has("privacyMode") && !args.isNull("privacyMode")) {
                val v = args.optBoolean("privacyMode")
                bridge.setPrivacyMode(v)
                changed.add("privacyMode=$v")
            }
            if (args.has("banglaDigits") && !args.isNull("banglaDigits")) {
                val v = args.optBoolean("banglaDigits")
                bridge.setBanglaDigits(v)
                changed.add("banglaDigits=$v")
            }
            if (args.has("experienceProfile") && !args.isNull("experienceProfile")) {
                val prof = ExperienceProfile.entries.firstOrNull {
                    it.name.equals(args.optString("experienceProfile").trim(), ignoreCase = true)
                } ?: ExperienceProfile.PERSONAL
                bridge.setExperienceProfile(prof)
                changed.add("experienceProfile=${prof.name}")
            }
            if (changed.isEmpty()) {
                return ToolExecutionOutcome(false, "No valid preference specified", JSONObject().put("error", "Specify at least one preference to change"))
            }
            return ToolExecutionOutcome(
                ok = true,
                summary = "Updated preferences: ${changed.joinToString(", ")}",
                resultJson = JSONObject().put("updated", true).put("changes", JSONArray(changed)),
            )
        }
    }

    // =========================================================================
    // DESTRUCTIVE TOOLS (All support Undo snapshots!)
    // =========================================================================

    private object DeleteTransactionTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "delete_transaction",
            description = "Deletes a transaction by its ID. Requires user confirmation under Tiered Safety and supports 1-tap Undo.",
            permissionTier = ToolPermissionTier.DESTRUCTIVE,
            parameters = listOf(
                ToolParameterSpec("transactionId", JsonParamType.STRING, "ID of the transaction to delete", required = true),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Delete transaction ${args.optString("transactionId")}"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val id = args.getString("transactionId").trim()
            val tx = st.transactions.firstOrNull { it.id == id }
                ?: return ToolExecutionOutcome(false, "Transaction not found", JSONObject().put("error", "Transaction '$id' not found"))
            bridge.deleteTransaction(tx)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Deleted transaction '${tx.description}' (${formatMoney(tx.amountMinor, st)})",
                resultJson = JSONObject().put("deleted", true).put("transactionId", tx.id),
                undoSnapshot = ToolUndoSnapshot(
                    entityType = "TRANSACTION",
                    operation = "DELETED",
                    createdId = tx.id,
                    beforeJson = txEntityToSnapshotJson(tx),
                ),
            )
        }
    }

    private object DeleteBudgetTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "delete_budget",
            description = "Deletes a budget by its ID or name.",
            permissionTier = ToolPermissionTier.DESTRUCTIVE,
            parameters = listOf(
                ToolParameterSpec("budgetIdOrName", JsonParamType.STRING, "Budget ID or name", required = true),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Delete budget '${args.optString("budgetIdOrName")}'"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val q = args.getString("budgetIdOrName").trim()
            val b = st.budgets.firstOrNull { it.id.equals(q, ignoreCase = true) || it.name.equals(q, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Budget not found", JSONObject().put("error", "Budget '$q' not found"))
            val snap = JSONObject().apply {
                put("id", b.id); put("name", b.name); put("categoryId", b.categoryId ?: "")
                put("period", b.period); put("limitMinor", b.limitMinor); put("assignedMinor", b.assignedMinor)
                put("groupType", b.groupType); put("notes", b.notes)
            }.toString()
            bridge.deleteBudget(b.id)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Deleted budget '${b.name}'",
                resultJson = JSONObject().put("deleted", true).put("budgetId", b.id),
                undoSnapshot = ToolUndoSnapshot("BUDGET", "DELETED", createdId = b.id, beforeJson = snap),
            )
        }
    }

    private object DeleteBillTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "delete_bill",
            description = "Deletes a recurring bill by its ID or title.",
            permissionTier = ToolPermissionTier.DESTRUCTIVE,
            parameters = listOf(
                ToolParameterSpec("billIdOrTitle", JsonParamType.STRING, "Bill ID or title", required = true),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Delete recurring bill '${args.optString("billIdOrTitle")}'"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val q = args.getString("billIdOrTitle").trim()
            val b = st.bills.firstOrNull { it.id.equals(q, ignoreCase = true) || it.title.equals(q, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Bill not found", JSONObject().put("error", "Bill '$q' not found"))
            val snap = JSONObject().apply {
                put("id", b.id); put("title", b.title); put("amountMinor", b.amountMinor); put("currency", b.currency)
                put("accountId", b.accountId); put("categoryId", b.categoryId ?: ""); put("schedule", b.schedule)
                put("billType", b.billType); put("nextDueMillis", b.nextDueMillis); put("active", b.active)
            }.toString()
            bridge.deleteBill(b.id)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Deleted bill '${b.title}'",
                resultJson = JSONObject().put("deleted", true).put("billId", b.id),
                undoSnapshot = ToolUndoSnapshot("BILL", "DELETED", createdId = b.id, beforeJson = snap),
            )
        }
    }

    private object DeleteDebtTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "delete_debt",
            description = "Deletes a debt record by its ID or person name.",
            permissionTier = ToolPermissionTier.DESTRUCTIVE,
            parameters = listOf(
                ToolParameterSpec("debtIdOrPerson", JsonParamType.STRING, "Debt ID or person name", required = true),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Delete debt '${args.optString("debtIdOrPerson")}'"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val q = args.getString("debtIdOrPerson").trim()
            val d = st.debts.firstOrNull { it.id.equals(q, ignoreCase = true) || it.personName.equals(q, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Debt not found", JSONObject().put("error", "Debt '$q' not found"))
            val snap = JSONObject().apply {
                put("id", d.id); put("personName", d.personName); put("direction", d.direction)
                put("originalMinor", d.originalMinor); put("remainingMinor", d.remainingMinor)
                put("currency", d.currency); put("notes", d.notes); put("settled", d.settled)
            }.toString()
            bridge.deleteDebt(d.id)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Deleted debt for '${d.personName}'",
                resultJson = JSONObject().put("deleted", true).put("debtId", d.id),
                undoSnapshot = ToolUndoSnapshot("DEBT", "DELETED", createdId = d.id, beforeJson = snap),
            )
        }
    }

    private object DeleteSavingsGoalTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "delete_savings_goal",
            description = "Deletes a savings goal by its ID or title.",
            permissionTier = ToolPermissionTier.DESTRUCTIVE,
            parameters = listOf(
                ToolParameterSpec("goalIdOrTitle", JsonParamType.STRING, "Goal ID or title", required = true),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Delete savings goal '${args.optString("goalIdOrTitle")}'"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val q = args.getString("goalIdOrTitle").trim()
            val g = st.goals.firstOrNull { it.id.equals(q, ignoreCase = true) || it.title.equals(q, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Goal not found", JSONObject().put("error", "Goal '$q' not found"))
            val snap = JSONObject().apply {
                put("id", g.id); put("title", g.title); put("targetMinor", g.targetMinor)
                put("savedMinor", g.savedMinor); put("currency", g.currency)
                put("categoryLabel", g.categoryLabel); put("completed", g.completed)
            }.toString()
            bridge.deleteGoal(g.id)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Deleted savings goal '${g.title}'",
                resultJson = JSONObject().put("deleted", true).put("goalId", g.id),
                undoSnapshot = ToolUndoSnapshot("GOAL", "DELETED", createdId = g.id, beforeJson = snap),
            )
        }
    }

    private object DeleteJournalEntryTool : AgentTool {
        override val spec = AgentToolSpec(
            name = "delete_journal_entry",
            description = "Deletes a financial journal note by its ID or title.",
            permissionTier = ToolPermissionTier.DESTRUCTIVE,
            parameters = listOf(
                ToolParameterSpec("journalIdOrTitle", JsonParamType.STRING, "Journal ID or title", required = true),
            ),
        )

        override fun describeIntent(args: JSONObject) =
            "Delete journal entry '${args.optString("journalIdOrTitle")}'"

        override suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome {
            val st = bridge.currentState()
            val q = args.getString("journalIdOrTitle").trim()
            val j = st.journal.firstOrNull { it.id.equals(q, ignoreCase = true) || it.title.equals(q, ignoreCase = true) }
                ?: return ToolExecutionOutcome(false, "Journal entry not found", JSONObject().put("error", "Journal '$q' not found"))
            val snap = JSONObject().apply {
                put("id", j.id); put("title", j.title); put("content", j.content)
                put("mood", j.mood); put("entryDateMillis", j.entryDateMillis)
            }.toString()
            bridge.deleteJournal(j.id)
            return ToolExecutionOutcome(
                ok = true,
                summary = "Deleted journal note '${j.title}'",
                resultJson = JSONObject().put("deleted", true).put("journalId", j.id),
                undoSnapshot = ToolUndoSnapshot("JOURNAL", "DELETED", createdId = j.id, beforeJson = snap),
            )
        }
    }

    /**
     * Reverts a prior agent tool mutation using its encrypted SQLite undo snapshot.
     */
    suspend fun executeUndo(snapshot: ToolUndoSnapshot, bridge: HisabAgentActionBridge): Boolean {
        val st = bridge.currentState()
        return when (snapshot.entityType) {
            "TRANSACTION" -> when (snapshot.operation) {
                "CREATED" -> {
                    val tx = st.transactions.firstOrNull { it.id == snapshot.createdId } ?: return false
                    bridge.deleteTransaction(tx)
                    true
                }
                "UPDATED", "DELETED" -> {
                    val restored = txEntityFromSnapshotJson(snapshot.beforeJson) ?: return false
                    bridge.saveTransaction(restored)
                    true
                }
                else -> false
            }
            "BUDGET" -> when (snapshot.operation) {
                "CREATED" -> { bridge.deleteBudget(snapshot.createdId); true }
                "DELETED" -> runCatching {
                    val j = JSONObject(snapshot.beforeJson)
                    bridge.saveBudget(
                        BudgetEntity(
                            id = j.getString("id"),
                            name = j.getString("name"),
                            categoryId = j.optString("categoryId").takeIf { it.isNotBlank() },
                            period = j.optString("period", "MONTHLY"),
                            limitMinor = j.getLong("limitMinor"),
                            assignedMinor = j.optLong("assignedMinor", j.getLong("limitMinor")),
                            groupType = j.optString("groupType", "FLEXIBLE"),
                            notes = j.optString("notes"),
                        )
                    )
                    true
                }.getOrDefault(false)
                else -> false
            }
            "BILL" -> when (snapshot.operation) {
                "CREATED" -> { bridge.deleteBill(snapshot.createdId); true }
                "DELETED" -> runCatching {
                    val j = JSONObject(snapshot.beforeJson)
                    bridge.saveBill(
                        RecurringBillEntity(
                            id = j.getString("id"),
                            title = j.getString("title"),
                            amountMinor = j.getLong("amountMinor"),
                            currency = j.optString("currency", "BDT"),
                            accountId = j.getString("accountId"),
                            categoryId = j.optString("categoryId").takeIf { it.isNotBlank() },
                            schedule = j.optString("schedule", "MONTHLY"),
                            billType = j.optString("billType", "EXPENSE"),
                            nextDueMillis = j.getLong("nextDueMillis"),
                            active = j.optBoolean("active", true),
                        )
                    )
                    true
                }.getOrDefault(false)
                else -> false
            }
            "DEBT" -> when (snapshot.operation) {
                "CREATED" -> { bridge.deleteDebt(snapshot.createdId); true }
                "DELETED" -> runCatching {
                    val j = JSONObject(snapshot.beforeJson)
                    bridge.saveDebt(
                        DebtEntity(
                            id = j.getString("id"),
                            personName = j.getString("personName"),
                            direction = j.getString("direction"),
                            originalMinor = j.getLong("originalMinor"),
                            remainingMinor = j.getLong("remainingMinor"),
                            currency = j.optString("currency", "BDT"),
                            notes = j.optString("notes"),
                            settled = j.optBoolean("settled", false),
                        )
                    )
                    true
                }.getOrDefault(false)
                else -> false
            }
            "GOAL" -> when (snapshot.operation) {
                "CREATED" -> { bridge.deleteGoal(snapshot.createdId); true }
                "DELETED" -> runCatching {
                    val j = JSONObject(snapshot.beforeJson)
                    bridge.saveGoal(
                        SavingsGoalEntity(
                            id = j.getString("id"),
                            title = j.getString("title"),
                            targetMinor = j.getLong("targetMinor"),
                            savedMinor = j.getLong("savedMinor"),
                            currency = j.optString("currency", "BDT"),
                            categoryLabel = j.optString("categoryLabel", "General"),
                            completed = j.optBoolean("completed", false),
                        )
                    )
                    true
                }.getOrDefault(false)
                else -> false
            }
            "JOURNAL" -> when (snapshot.operation) {
                "CREATED" -> { bridge.deleteJournal(snapshot.createdId); true }
                "DELETED" -> runCatching {
                    val j = JSONObject(snapshot.beforeJson)
                    bridge.saveJournal(
                        JournalEntryEntity(
                            id = j.getString("id"),
                            title = j.getString("title"),
                            content = j.getString("content"),
                            mood = j.optString("mood", "MINDFUL"),
                            entryDateMillis = j.optLong("entryDateMillis", System.currentTimeMillis()),
                        )
                    )
                    true
                }.getOrDefault(false)
                else -> false
            }
            else -> false
        }
    }
}
