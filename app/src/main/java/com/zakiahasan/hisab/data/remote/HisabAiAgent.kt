package com.zakiahasan.hisab.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.zakiahasan.hisab.core.DeterministicBudgetAnalysis
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.ui.ai.AiCategorySummaryItem
import com.zakiahasan.hisab.ui.ai.AiChatMessage
import com.zakiahasan.hisab.ui.ai.AiIntent
import com.zakiahasan.hisab.ui.ai.AiParsedTurn
import com.zakiahasan.hisab.ui.ai.AiProposedAction
import com.zakiahasan.hisab.ui.ai.AiRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

private const val TAG = "HisabAiAgent"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val AGENT_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val AGENT_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val AGENT_TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiFinancialSnapshot(
    val currencyCode: String,
    val language: AppLanguage,
    val useBanglaDigits: Boolean,
    val liquidBalanceMinor: Long,
    val monthIncomeMinor: Long,
    val monthExpenseMinor: Long,
    val prevMonthExpenseMinor: Long,
    val accounts: List<AccountEntity>,
    val categories: List<CategoryEntity>,
    val budgets: List<BudgetEntity>,
    val budgetSpentMap: Map<String, Long>,
    val goals: List<SavingsGoalEntity>,
    val bills: List<RecurringBillEntity>,
    val debts: List<DebtEntity>,
    val recentTransactions: List<TransactionEntity>,
    val budgetAnalysis: DeterministicBudgetAnalysis?,
    val nowMillis: Long = System.currentTimeMillis(),
    val timeZone: TimeZone = TimeZone.getDefault(),
)

object HisabAiAgent {

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "replyText" to Schema.string(
                description = "Helpful, concise response in requested language. Clearly separate recorded facts from estimates/suggestions."
            ),
            "intent" to Schema.enumeration(
                values = listOf(
                    "CHAT",
                    "CREATE_TRANSACTION",
                    "EDIT_TRANSACTION",
                    "CREATE_BUDGET",
                    "ADJUST_BUDGET",
                    "CREATE_GOAL",
                    "CREATE_BILL",
                    "ANALYZE_SPENDING",
                    "MONTHLY_PLAN",
                    "ORGANIZE_CATEGORIES",
                ),
                description = "Detected primary intent.",
            ),
            "isFactGrounded" to Schema.boolean(
                description = "True when numbers in replyText come directly from supplied user records."
            ),
            "isSuggestion" to Schema.boolean(
                description = "True when replyText includes advice, budget estimates, or forward-looking plans."
            ),
            "needsClarification" to Schema.boolean(
                description = "True if critical info (e.g., amount, income vs expense, target item) is missing or ambiguous."
            ),
            "highlights" to Schema.array(
                items = Schema.string(),
                description = "Up to 5 concise factual bullets or actionable plan steps (empty if simple ack).",
            ),
            "categorySummary" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "categoryName" to Schema.string(),
                        "amountDisplay" to Schema.string(),
                        "note" to Schema.string(),
                    ),
                ),
                description = "Optional sorted category spending summary when analyzing or organizing expenses.",
            ),
            "proposedTransaction" to Schema.obj(
                properties = mapOf(
                    "targetTxId" to Schema.string(description = "Existing tx id when EDIT_TRANSACTION, else empty."),
                    "txType" to Schema.string(description = "EXPENSE, INCOME, or TRANSFER."),
                    "amountMajor" to Schema.double(description = "Positive major currency amount, e.g. 200.0."),
                    "categoryId" to Schema.string(description = "Matching category id or name hint from context."),
                    "accountId" to Schema.string(description = "Matching source account id or name hint from context."),
                    "toAccountId" to Schema.string(description = "Matching destination account id or name hint ONLY for TRANSFER, else empty."),
                    "description" to Schema.string(description = "Short clean title/merchant."),
                    "notes" to Schema.string(description = "Optional short note."),
                    "dateIso" to Schema.string(description = "YYYY-MM-DD date (defaults to today if omitted)."),
                ),
                description = "Include ONLY when intent is CREATE_TRANSACTION or EDIT_TRANSACTION and amount > 0.",
            ),
            "proposedBudget" to Schema.obj(
                properties = mapOf(
                    "targetBudgetId" to Schema.string(description = "Existing budget id when ADJUST_BUDGET, else empty."),
                    "name" to Schema.string(description = "Short budget name."),
                    "amountMajor" to Schema.double(description = "Positive monthly/weekly/daily limit in major units."),
                    "period" to Schema.string(description = "DAILY, WEEKLY, or MONTHLY."),
                    "categoryId" to Schema.string(description = "Matching expense category id or empty for overall budget."),
                    "notes" to Schema.string(),
                ),
                description = "Include ONLY when intent is CREATE_BUDGET or ADJUST_BUDGET and amount > 0.",
            ),
            "proposedGoal" to Schema.obj(
                properties = mapOf(
                    "title" to Schema.string(description = "Goal title."),
                    "targetMajor" to Schema.double(description = "Target amount in major units."),
                    "savedMajor" to Schema.double(description = "Already saved amount in major units (0 if none)."),
                    "targetDays" to Schema.integer(description = "Estimated days to reach goal, e.g. 90."),
                    "categoryLabel" to Schema.string(description = "Short label like Emergency, Travel, Tech."),
                ),
                description = "Include ONLY when intent is CREATE_GOAL and targetMajor > 0.",
            ),
            "proposedBill" to Schema.obj(
                properties = mapOf(
                    "title" to Schema.string(description = "Recurring bill or reminder title."),
                    "amountMajor" to Schema.double(description = "Amount in major units."),
                    "billType" to Schema.string(description = "EXPENSE or INCOME."),
                    "schedule" to Schema.string(description = "DAILY, WEEKLY, MONTHLY, or YEARLY."),
                    "accountId" to Schema.string(description = "Matching account id or name hint."),
                    "categoryId" to Schema.string(description = "Matching category id or name hint."),
                    "dueDateIso" to Schema.string(description = "YYYY-MM-DD next due date."),
                ),
                description = "Include ONLY when intent is CREATE_BILL and amountMajor > 0.",
            ),
        ),
        optionalProperties = listOf(
            "proposedTransaction",
            "proposedBudget",
            "proposedGoal",
            "proposedBill",
        ),
    )

    private val systemInstruction = content {
        text(
            "You are Hisab AI (হিসাব AI), the primary personal finance assistant inside the Hisab Android app. " +
                "Your role is to understand natural Bangla and English requests about transactions, budgets, savings goals, " +
                "recurring bills/reminders, spending analysis, category organization, and monthly financial plans. " +
                "STRICT RULES: " +
                "1) NEVER invent, guess, or fabricate financial totals, balances, or transaction history not present in the context. " +
                "2) Clearly distinguish recorded facts (from context) from suggestions/estimates. " +
                "3) If the user asks to log/edit a transaction, create/adjust a budget, create a savings goal, or set up a recurring bill, " +
                "populate the matching proposed* object ONLY when amount > 0 is clear. Never say it is already saved; say you prepared a confirmation card for them to review and save. " +
                "4) If critical info is missing (e.g. amount or goal target), set needsClarification=true and ask one short, helpful question. " +
                "5) Keep replies concise, warm, clear, and suited for mobile chat and voice playback (avoid markdown tables or long walls of text). " +
                "6) Reply in natural Bangladeshi Bengali when the user writes in Bengali (or app language is Bengali), otherwise clear English."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = responseSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemInstruction,
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemInstruction,
        )
    }

    fun isAppCheckError(error: Throwable): Boolean {
        var cur: Throwable? = error
        var depth = 0
        while (cur != null && depth < 6) {
            val cls = cur.javaClass.name.lowercase(Locale.US)
            val msg = cur.message.orEmpty().lowercase(Locale.US)
            if ("appcheck" in cls || "app check" in msg || "appcheck" in msg ||
                "attestation" in msg || ("unauthenticated" in msg && "token" in msg)
            ) {
                return true
            }
            cur = cur.cause
            depth++
        }
        return false
    }

    fun classifyAiErrorMessage(
        error: Throwable,
        isBn: Boolean,
        fallback: String,
    ): String {
        if (isAppCheckError(error)) {
            return if (isBn) {
                "Firebase App Check টোকেন যাচাই করা যায়নি। ডিবাগ বিল্ডে Firebase Console (App Check → Manage debug tokens)-এ এই ডিভাইসের debug secret নিবন্ধন করুন এবং Firebase AI Logic চালু আছে কিনা নিশ্চিত করে আবার চেষ্টা করুন।"
            } else {
                "Firebase App Check token is invalid. Ensure Firebase AI Logic is provisioned and this device's debug token is registered in Firebase Console (App Check → Manage debug tokens), then retry."
            }
        }
        val combinedMsg = buildString {
            var cur: Throwable? = error
            var depth = 0
            while (cur != null && depth < 4) {
                append(cur.message.orEmpty()).append(' ')
                cur = cur.cause
                depth++
            }
        }.lowercase(Locale.US)

        return when {
            error is RequestTimeoutException || error is TimeoutCancellationException ||
                "timeout" in combinedMsg || "deadline exceeded" in combinedMsg -> {
                if (isBn) "হিসাব AI থেকে উত্তর আসতে বেশি সময় লাগছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
                else "Hisab AI timed out waiting for a response. Please try again."
            }
            error is QuotaExceededException || "quota" in combinedMsg || "resource_exhausted" in combinedMsg ||
                "429" in combinedMsg || "rate limit" in combinedMsg -> {
                if (isBn) "এই মুহূর্তে AI ব্যবহারের সীমা পূর্ণ হয়েছে। কিছুক্ষণ পরে আবার চেষ্টা করুন।"
                else "AI request quota is temporarily reached. Please wait a moment and try again."
            }
            "unable to resolve host" in combinedMsg || "unknownhost" in combinedMsg ||
                "failed to connect" in combinedMsg || "network" in combinedMsg -> {
                if (isBn) "ইন্টারনেট সংযোগে সমস্যা হচ্ছে। সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
                else "Network connection unavailable. Please check your internet and try again."
            }
            "403" in combinedMsg || "401" in combinedMsg || "permission_denied" in combinedMsg -> {
                if (isBn) "Firebase AI অ্যাক্সেস অনুমোদিত হয়নি। App Check ও AI Logic সেটআপ পরীক্ষা করুন।"
                else "Firebase AI access was denied. Verify App Check and AI Logic setup in Firebase Console."
            }
            else -> fallback
        }
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (isAppCheckError(e)) return false
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if (AGENT_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return AGENT_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                AGENT_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel, String) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel, "gemini-4-hydrogen") }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI agent model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary AI agent model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel, "gemini-3.5-flash-lite") }
    }

    /**
     * Builds a compact, privacy-safe financial snapshot from real stored records only.
     * Deliberately excludes emails, UIDs, phone numbers, and friend identifiers.
     */
    fun buildFinancialContext(snapshot: AiFinancialSnapshot): String {
        val isBn = snapshot.language == AppLanguage.BN
        val cur = snapshot.currencyCode
        val bn = snapshot.useBanglaDigits
        fun fmt(minor: Long): String = MoneyMath.formatMoney(minor, cur, bn)
        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = snapshot.timeZone }
        val todayIso = isoFmt.format(Date(snapshot.nowMillis))

        val sb = StringBuilder()
        sb.appendLine("Today: $todayIso | Currency: $cur | Preferred language: ${if (isBn) "Bangladeshi Bengali (বাংলা)" else "English"}")
        sb.appendLine("Recorded Totals (deterministic facts):")
        sb.appendLine("- Liquid balance: ${fmt(snapshot.liquidBalanceMinor)}")
        sb.appendLine("- This month income: ${fmt(snapshot.monthIncomeMinor)}")
        sb.appendLine("- This month expense: ${fmt(snapshot.monthExpenseMinor)}")
        sb.appendLine("- This month net: ${fmt(snapshot.monthIncomeMinor - snapshot.monthExpenseMinor)}")
        sb.appendLine("- Previous month expense: ${fmt(snapshot.prevMonthExpenseMinor)}")

        val activeAccounts = snapshot.accounts.filter { !it.archived }
        if (activeAccounts.isNotEmpty()) {
            sb.appendLine("Accounts (id | name | type):")
            activeAccounts.take(12).forEach { acc ->
                sb.appendLine("- ${acc.id} | ${acc.name} | ${acc.accountType}")
            }
        }

        val activeCats = snapshot.categories.filter { !it.archived }
        if (activeCats.isNotEmpty()) {
            sb.appendLine("Categories (id | kind | en | bn):")
            activeCats.take(24).forEach { c ->
                sb.appendLine("- ${c.id} | ${c.kind} | ${c.nameEn} | ${c.nameBn}")
            }
        }

        if (snapshot.budgets.isNotEmpty()) {
            sb.appendLine("Active Budgets (id | name | period | limit | spent):")
            snapshot.budgets.take(12).forEach { b ->
                val spent = snapshot.budgetSpentMap[b.id] ?: 0L
                sb.appendLine("- ${b.id} | ${b.name} | ${b.period} | ${fmt(b.limitMinor)} | spent ${fmt(spent)}")
            }
        }

        val analysis = snapshot.budgetAnalysis
        if (analysis != null && analysis.topSpendingCategories.isNotEmpty()) {
            sb.appendLine("Top spending categories this month:")
            analysis.topSpendingCategories.forEach { (en, bnName, amt) ->
                sb.appendLine("- $en ($bnName): ${fmt(amt)}")
            }
            if (analysis.topCategoryAnomalies.isNotEmpty()) {
                sb.appendLine("Spending spikes vs 3-month average:")
                analysis.topCategoryAnomalies.forEach { a ->
                    sb.appendLine("- ${a.categoryNameEn}: ${fmt(a.currentMonthMinor)} vs avg ${fmt(a.threeMonthAvgMinor)} (+${a.spikePercent}%)")
                }
            }
            if (!analysis.hasSufficientHistory) {
                sb.appendLine("Data note: limited history (${analysis.activeHistoryDays} days, ${analysis.totalExpenseCount} expenses).")
            }
        }

        // Deterministic category spend rollup strictly bounded within the current calendar month
        val catLookup = snapshot.categories.associateBy { it.id }
        val startOfMonthCal = Calendar.getInstance(snapshot.timeZone).apply {
            timeInMillis = snapshot.nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfMonth = startOfMonthCal.timeInMillis
        val endOfMonthExclusive = (startOfMonthCal.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }.timeInMillis
        val validTransactions = snapshot.recentTransactions.filter {
            !it.status.equals("CANCELLED", ignoreCase = true) &&
                !it.status.equals("DELETED", ignoreCase = true)
        }
        val monthExpensesByCat = validTransactions
            .filter { it.txType == "EXPENSE" && it.txTimestampMillis in startOfMonth until endOfMonthExclusive }
            .groupBy { it.categoryId ?: "other" }
            .mapValues { (_, list) -> list.sumOf { it.reportingAmountMinor } }
            .entries.sortedByDescending { it.value }
        if (monthExpensesByCat.isNotEmpty()) {
            sb.appendLine("Category breakdown (current month expenses):")
            monthExpensesByCat.take(10).forEach { (catId, amt) ->
                val cat = catLookup[catId]
                val label = cat?.let { "${it.nameEn} / ${it.nameBn}" } ?: catId
                sb.appendLine("- $label: ${fmt(amt)}")
            }
        }

        if (snapshot.goals.isNotEmpty()) {
            sb.appendLine("Savings Goals:")
            snapshot.goals.take(8).forEach { g ->
                sb.appendLine("- ${g.title}: saved ${fmt(g.savedMinor)} / target ${fmt(g.targetMinor)}${if (g.completed) " (done)" else ""}")
            }
        }

        val activeBills = snapshot.bills.filter { it.active }
        if (activeBills.isNotEmpty()) {
            sb.appendLine("Recurring Bills (active only):")
            activeBills.take(8).forEach { bill ->
                val statusTag = if (bill.nextDueMillis < snapshot.nowMillis) "overdue" else "upcoming"
                sb.appendLine("- ${bill.title} [${bill.billType}/${bill.schedule}/$statusTag]: ${fmt(bill.amountMinor)}, nextDue=${isoFmt.format(Date(bill.nextDueMillis))}")
            }
        }

        val openDebts = snapshot.debts.filter { !it.settled && it.remainingMinor > 0L }
        if (openDebts.isNotEmpty()) {
            val totalLent = openDebts.filter { it.direction == "LENT" }.sumOf { it.remainingMinor }
            val totalBorrowed = openDebts.filter { it.direction == "BORROWED" }.sumOf { it.remainingMinor }
            sb.appendLine("Open Dues totals (no personal contact details):")
            if (totalLent > 0L) sb.appendLine("- Total LENT (receivable): ${fmt(totalLent)}")
            if (totalBorrowed > 0L) sb.appendLine("- Total BORROWED (payable): ${fmt(totalBorrowed)}")
        }

        val recent = validTransactions.sortedByDescending { it.txTimestampMillis }.take(12)
        if (recent.isNotEmpty()) {
            sb.appendLine("Recent Transactions (id | date | type | amount | category | note):")
            recent.forEach { tx ->
                val catName = tx.categoryId?.let { catLookup[it]?.nameEn } ?: "Other"
                val desc = tx.description.ifBlank { tx.merchant }.ifBlank { "-" }.take(40)
                sb.appendLine("- ${tx.id} | ${isoFmt.format(Date(tx.txTimestampMillis))} | ${tx.txType} | ${fmt(tx.amountMinor)} | $catName | $desc")
            }
        }
        return sb.toString()
    }

    suspend fun sendMessage(
        userMessage: String,
        history: List<AiChatMessage>,
        snapshot: AiFinancialSnapshot,
        onStreamProgress: (Int) -> Unit = {},
    ): AiParsedTurn {
        val cleanInput = userMessage.trim().take(1200)
        if (cleanInput.isEmpty()) {
            throw IllegalArgumentException("Message cannot be empty.")
        }

        val contextBlock = buildFinancialContext(snapshot)
        val recentTurns = history
            .filter { it.role == AiRole.USER || it.role == AiRole.ASSISTANT }
            .takeLast(6)
            .joinToString("\n") { msg ->
                val who = if (msg.role == AiRole.USER) "User" else "HisabAI"
                "$who: ${msg.text.take(280)}"
            }

        val prompt = buildString {
            appendLine("=== USER FINANCIAL CONTEXT ===")
            appendLine(contextBlock)
            if (recentTurns.isNotBlank()) {
                appendLine("=== RECENT CONVERSATION ===")
                appendLine(recentTurns)
            }
            appendLine("=== NEW USER MESSAGE ===")
            appendLine(cleanInput)
            appendLine("Respond ONLY with valid JSON matching the schema.")
        }

        val (jsonText, modelUsed) = runWithFallback { model, name ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buf.append(delta)
                    onStreamProgress(buf.length)
                }
            }
            buf.toString() to name
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }

        return parseAgentResponseJson(jsonText, snapshot, modelUsed)
    }

    fun parseAgentResponseJson(
        jsonString: String,
        snapshot: AiFinancialSnapshot,
        modelUsed: String,
    ): AiParsedTurn {
        val cleaned = jsonString.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val json = try {
            JSONObject(cleaned)
        } catch (e: org.json.JSONException) {
            val isBn = snapshot.language == AppLanguage.BN
            throw IllegalStateException(
                if (isBn) {
                    "হিসাব AI-এর উত্তরটি সঠিকভাবে পড়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
                } else {
                    "Hisab AI returned an unreadable response. Please try again."
                },
                e,
            )
        }

        val intentName = json.optString("intent", "CHAT").uppercase(Locale.US)
        val intent = runCatching { AiIntent.valueOf(intentName) }.getOrDefault(AiIntent.CHAT)
        val replyText = json.optString("replyText").trim()
        val isFactGrounded = json.optBoolean("isFactGrounded", false)
        val isSuggestion = json.optBoolean("isSuggestion", false)
        val needsClarification = json.optBoolean("needsClarification", false)

        val highlights = buildList {
            val arr = json.optJSONArray("highlights")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }.take(5)

        val categorySummary = buildList {
            val arr = json.optJSONArray("categorySummary")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("categoryName").trim()
                    val amt = obj.optString("amountDisplay").trim()
                    val note = obj.optString("note").trim()
                    if (name.isNotEmpty()) add(AiCategorySummaryItem(name, amt, note))
                }
            }
        }.take(10)

        val isBn = snapshot.language == AppLanguage.BN
        val proposedAction = if (needsClarification) {
            null
        } else {
            parseProposedAction(json, intent, snapshot, isBn)
        }

        return AiParsedTurn(
            replyText = replyText.ifBlank {
                if (isBn) "আমি আপনার অনুরোধটি দেখেছি। আরও একটু স্পষ্ট করে বলবেন?" else "I got your request. Could you share a bit more detail?"
            },
            intent = intent,
            isFactGrounded = isFactGrounded,
            isSuggestion = isSuggestion,
            needsClarification = needsClarification,
            highlights = highlights,
            categorySummary = categorySummary,
            proposedAction = proposedAction,
            modelUsed = modelUsed,
        )
    }

    private fun parseProposedAction(
        json: JSONObject,
        intent: AiIntent,
        snapshot: AiFinancialSnapshot,
        isBn: Boolean,
    ): AiProposedAction? {
        val cur = snapshot.currencyCode
        val displayFmt = SimpleDateFormat("dd MMM yyyy", Locale.US).apply { timeZone = snapshot.timeZone }

        when (intent) {
            AiIntent.CREATE_TRANSACTION, AiIntent.EDIT_TRANSACTION -> {
                val obj = json.optJSONObject("proposedTransaction") ?: return null
                val major = obj.optDouble("amountMajor", 0.0)
                if (!major.isFinite() || major <= 0.0) return null
                val minor = majorToMinor(major)
                val txType = obj.optString("txType", "EXPENSE").uppercase(Locale.US).let {
                    if (it in setOf("EXPENSE", "INCOME", "TRANSFER")) it else "EXPENSE"
                }
                val kind = if (txType == "INCOME") "INCOME" else "EXPENSE"
                val cat = resolveCategory(obj.optString("categoryId"), kind, snapshot.categories)
                val catLabel = cat?.let { if (isBn) it.nameBn else it.nameEn }
                    ?: obj.optString("categoryId").ifBlank { if (isBn) "অন্যান্য" else "Other" }
                val acc = resolveAccount(obj.optString("accountId"), snapshot.accounts)
                    ?: return null
                var toAcc: AccountEntity? = null
                if (txType == "TRANSFER") {
                    val toHint = obj.optString("toAccountId").trim()
                    if (toHint.isEmpty()) return null
                    toAcc = resolveAccount(toHint, snapshot.accounts) ?: return null
                    if (toAcc.id == acc.id) return null
                }
                val ts = parseDateIsoToMillis(obj.optString("dateIso"), snapshot.nowMillis, snapshot.timeZone)
                val desc = obj.optString("description").trim()
                    .ifBlank { if (txType == "TRANSFER" && toAcc != null) "${acc.name} → ${toAcc.name}" else catLabel }
                val notes = obj.optString("notes").trim()
                val targetTxId = obj.optString("targetTxId").trim()

                if (intent == AiIntent.EDIT_TRANSACTION && targetTxId.isNotEmpty()) {
                    val existing = snapshot.recentTransactions.firstOrNull { it.id == targetTxId }
                    if (existing != null) {
                        val prevAmt = MoneyMath.formatMoney(existing.amountMinor, cur, snapshot.useBanglaDigits)
                        val prevLabel = "${existing.description.ifBlank { existing.txType }} · $prevAmt"
                        return AiProposedAction.EditTransaction(
                            targetTxId = existing.id,
                            previousSummary = prevLabel,
                            txType = txType,
                            amountMinor = minor,
                            currency = cur,
                            categoryId = if (txType == "TRANSFER") null else (cat?.id ?: existing.categoryId),
                            categoryLabel = if (txType == "TRANSFER") (if (isBn) "ট্রান্সফার" else "Transfer") else catLabel,
                            accountId = acc.id,
                            accountLabel = acc.name,
                            toAccountId = toAcc?.id,
                            toAccountLabel = toAcc?.name,
                            description = desc,
                            notes = notes.ifBlank { existing.notes },
                            timestampMillis = ts,
                            dateDisplay = displayFmt.format(Date(ts)),
                        )
                    }
                }
                return AiProposedAction.CreateTransaction(
                    txType = txType,
                    amountMinor = minor,
                    currency = cur,
                    categoryId = if (txType == "TRANSFER") null else cat?.id,
                    categoryLabel = if (txType == "TRANSFER") (if (isBn) "ট্রান্সফার" else "Transfer") else catLabel,
                    accountId = acc.id,
                    accountLabel = acc.name,
                    toAccountId = toAcc?.id,
                    toAccountLabel = toAcc?.name,
                    description = desc,
                    notes = notes,
                    timestampMillis = ts,
                    dateDisplay = displayFmt.format(Date(ts)),
                )
            }

            AiIntent.CREATE_BUDGET, AiIntent.ADJUST_BUDGET -> {
                val obj = json.optJSONObject("proposedBudget") ?: return null
                val major = obj.optDouble("amountMajor", 0.0)
                if (!major.isFinite() || major <= 0.0) return null
                val minor = majorToMinor(major)
                val period = obj.optString("period", "MONTHLY").uppercase(Locale.US).let {
                    if (it in setOf("DAILY", "WEEKLY", "MONTHLY")) it else "MONTHLY"
                }
                val catHint = obj.optString("categoryId").trim()
                val cat = if (catHint.isNotBlank()) resolveCategory(catHint, "EXPENSE", snapshot.categories) else null
                val catLabel = cat?.let { if (isBn) it.nameBn else it.nameEn }
                    ?: if (isBn) "সামগ্রিক বাজেট" else "Overall"
                val name = obj.optString("name").trim().ifBlank {
                    if (isBn) "$catLabel বাজেট" else "$catLabel Budget"
                }
                val notes = obj.optString("notes").trim()
                val targetId = obj.optString("targetBudgetId").trim()

                if (intent == AiIntent.ADJUST_BUDGET && targetId.isNotEmpty()) {
                    val existing = snapshot.budgets.firstOrNull { it.id == targetId }
                    if (existing != null) {
                        return AiProposedAction.AdjustBudget(
                            targetBudgetId = existing.id,
                            name = name.ifBlank { existing.name },
                            previousLimitMinor = existing.limitMinor,
                            newLimitMinor = minor,
                            currency = cur,
                            period = period,
                            categoryId = cat?.id ?: existing.categoryId,
                            categoryLabel = catLabel,
                        )
                    }
                }
                return AiProposedAction.CreateBudget(
                    name = name,
                    amountMinor = minor,
                    currency = cur,
                    period = period,
                    categoryId = cat?.id,
                    categoryLabel = catLabel,
                    notes = notes,
                )
            }

            AiIntent.CREATE_GOAL -> {
                val obj = json.optJSONObject("proposedGoal") ?: return null
                val targetMajor = obj.optDouble("targetMajor", 0.0)
                if (!targetMajor.isFinite() || targetMajor <= 0.0) return null
                val savedMajor = obj.optDouble("savedMajor", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                val targetDays = obj.optInt("targetDays", 90).coerceIn(1, 3650)
                val targetDate = snapshot.nowMillis + targetDays * 86_400_000L
                val title = obj.optString("title").trim().ifBlank {
                    if (isBn) "সেভিংস গোল" else "Savings Goal"
                }
                return AiProposedAction.CreateGoal(
                    title = title,
                    targetMinor = majorToMinor(targetMajor),
                    savedMinor = majorToMinorNonNegative(savedMajor),
                    currency = cur,
                    targetDateMillis = targetDate,
                    dateDisplay = displayFmt.format(Date(targetDate)),
                    categoryLabel = obj.optString("categoryLabel").trim().ifBlank { "Savings" },
                )
            }

            AiIntent.CREATE_BILL -> {
                val obj = json.optJSONObject("proposedBill") ?: return null
                val major = obj.optDouble("amountMajor", 0.0)
                if (!major.isFinite() || major <= 0.0) return null
                val billType = obj.optString("billType", "EXPENSE").uppercase(Locale.US).let {
                    if (it == "INCOME") "INCOME" else "EXPENSE"
                }
                val schedule = obj.optString("schedule", "MONTHLY").uppercase(Locale.US).let {
                    if (it in setOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY")) it else "MONTHLY"
                }
                val acc = resolveAccount(obj.optString("accountId"), snapshot.accounts)
                    ?: return null
                val cat = resolveCategory(obj.optString("categoryId"), billType, snapshot.categories)
                val catLabel = cat?.let { if (isBn) it.nameBn else it.nameEn }
                    ?: if (isBn) "বিল" else "Bills"
                val dueTs = parseDateIsoToMillis(
                    obj.optString("dueDateIso"),
                    snapshot.nowMillis + 30L * 86_400_000L,
                    snapshot.timeZone,
                )
                val title = obj.optString("title").trim().ifBlank {
                    if (isBn) "রিকারিং বিল" else "Recurring Bill"
                }
                return AiProposedAction.CreateBill(
                    title = title,
                    amountMinor = majorToMinor(major),
                    currency = cur,
                    billType = billType,
                    schedule = schedule,
                    accountId = acc.id,
                    accountLabel = acc.name,
                    categoryId = cat?.id,
                    categoryLabel = catLabel,
                    nextDueMillis = dueTs,
                    dateDisplay = displayFmt.format(Date(dueTs)),
                )
            }

            else -> return null
        }
    }

    internal fun majorToMinor(amountMajor: Double): Long = (amountMajor * 100.0).roundToLong().coerceAtLeast(1L)

    internal fun majorToMinorNonNegative(amountMajor: Double): Long = (amountMajor * 100.0).roundToLong().coerceAtLeast(0L)

    internal fun resolveCategory(
        hint: String?,
        preferredKind: String,
        categories: List<CategoryEntity>,
    ): CategoryEntity? {
        val active = categories.filter { !it.archived }
        if (active.isEmpty()) return null
        val h = hint.orEmpty().trim().lowercase(Locale.US)
        if (h.isNotEmpty()) {
            active.firstOrNull { it.id.lowercase(Locale.US) == h }?.let { return it }
            active.firstOrNull {
                it.nameEn.lowercase(Locale.US) == h || it.nameBn.lowercase(Locale.US) == h
            }?.let { return it }
            active.firstOrNull {
                it.nameEn.lowercase(Locale.US).contains(h) ||
                    h.contains(it.nameEn.lowercase(Locale.US)) ||
                    it.nameBn.lowercase(Locale.US).contains(h) ||
                    h.contains(it.nameBn.lowercase(Locale.US))
            }?.let { return it }
        }
        return active.firstOrNull { it.kind.equals(preferredKind, ignoreCase = true) }
            ?: active.firstOrNull()
    }

    internal fun resolveAccount(
        hint: String?,
        accounts: List<AccountEntity>,
    ): AccountEntity? {
        val active = accounts.filter { !it.archived }
        if (active.isEmpty()) return null
        val h = hint.orEmpty().trim().lowercase(Locale.US)
        if (h.isNotEmpty()) {
            active.firstOrNull { it.id.lowercase(Locale.US) == h }?.let { return it }
            active.firstOrNull { it.name.lowercase(Locale.US) == h }?.let { return it }
            active.firstOrNull {
                it.name.lowercase(Locale.US).contains(h) ||
                    it.accountType.lowercase(Locale.US).contains(h) ||
                    h.contains(it.name.lowercase(Locale.US))
            }?.let { return it }
        }
        return active.firstOrNull { it.accountType == "CASH" } ?: active.firstOrNull()
    }

    internal fun parseDateIsoToMillis(
        dateIso: String?,
        fallbackMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val clean = dateIso.orEmpty().trim()
        if (clean.length < 10) return fallbackMillis
        return runCatching {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                this.timeZone = timeZone
                isLenient = false
            }
            val parsed = fmt.parse(clean.take(10)) ?: return fallbackMillis
            // Preserve current time-of-day on parsed date for chronological sorting
            val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = fallbackMillis }
            val targetCal = Calendar.getInstance(timeZone).apply {
                timeInMillis = parsed.time
                set(Calendar.HOUR_OF_DAY, nowCal.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, nowCal.get(Calendar.MINUTE))
                set(Calendar.SECOND, nowCal.get(Calendar.SECOND))
            }
            targetCal.timeInMillis
        }.getOrDefault(fallbackMillis)
    }
}
