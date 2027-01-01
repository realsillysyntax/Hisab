package com.zakiahasan.hisab.data.remote

import android.util.Log
import com.zakiahasan.hisab.core.ConfidenceLevel
import com.zakiahasan.hisab.core.DeterministicBudgetAnalysis
import com.zakiahasan.hisab.core.ExceedRiskLevel
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.i18n.AppLanguage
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "BudgetAiAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

data class BudgetAiAdvice(
    val headline: String,
    val patternSummary: String,
    val exceedRiskSummary: String,
    val dailyAllowanceNote: String,
    val categoryRecommendations: List<String>,
    val highSpendAlerts: List<String>,
    val confidenceExplanation: String,
    val modelUsed: String,
)

sealed interface BudgetAiUiState {
    data object Idle : BudgetAiUiState
    data object Loading : BudgetAiUiState
    data class Streaming(val partialChars: Int) : BudgetAiUiState
    data class Success(val advice: BudgetAiAdvice, val generatedAtMillis: Long) : BudgetAiUiState
    data class Error(val message: String) : BudgetAiUiState
}

object BudgetAiAssistant {

    private val adviceSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "One concise headline summarizing overall budget health."),
            "patternSummary" to Schema.string(description = "2-3 sentence explanation of current spending patterns using only supplied figures."),
            "exceedRiskSummary" to Schema.string(description = "Clear statement of whether budgets are likely to be exceeded and why."),
            "dailyAllowanceNote" to Schema.string(description = "Brief explanation of basic vs adjusted daily allowance."),
            "categoryRecommendations" to Schema.array(
                items = Schema.string(),
                description = "Up to 3 actionable, concrete tips based only on supplied categories.",
            ),
            "highSpendAlerts" to Schema.array(
                items = Schema.string(),
                description = "Any unusually high spending callouts from the supplied anomalies list (empty array if none).",
            ),
            "confidenceExplanation" to Schema.string(description = "Note on data confidence level and any insufficient-history limitation."),
        ),
    )

    private val sharedSystemInstruction = content {
        text(
            "You are a concise personal budget analyst inside Hisab-হিসাব. " +
                "All monetary numbers, totals, remaining days, and risk scores have already been computed deterministically. " +
                "NEVER invent amounts, percentages, or categories not present in the prompt. " +
                "Respond strictly in the user's requested language (standard English or natural Bangladeshi Bengali)."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = adviceSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = sharedSystemInstruction,
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = sharedSystemInstruction,
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (HisabAiAgent.isAppCheckError(e)) {
            return false
        }
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if (NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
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
            Log.w(TAG, "Primary AI model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary AI model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel, "gemini-3.5-flash-lite") }
    }

    fun buildGroundedPrompt(
        analysis: DeterministicBudgetAnalysis,
        currencyCode: String,
        language: AppLanguage,
        useBanglaDigits: Boolean,
    ): String {
        val isBn = language == AppLanguage.BN
        val targetLang = if (isBn) "Bangladeshi Bengali (বাংলাদেশি স্বাভাবিক বাংলা)" else "English"
        fun fmt(minor: Long): String = MoneyMath.formatMoney(minor, currencyCode, useBanglaDigits)

        val sb = StringBuilder()
        sb.appendLine("Respond ONLY in JSON matching the schema. Output language: $targetLang.")
        sb.appendLine("Deterministic facts (do NOT alter or recompute numbers):")
        sb.appendLine("- Confidence: ${analysis.confidence.name} (activeHistoryDays=${analysis.activeHistoryDays}, expenseTransactions=${analysis.totalExpenseCount}, sufficientHistory=${analysis.hasSufficientHistory})")
        sb.appendLine("- Total Budget Limit: ${fmt(analysis.totalBudgetLimitMinor)}")
        sb.appendLine("- Total Spent: ${fmt(analysis.totalBudgetSpentMinor)}")
        sb.appendLine("- Remaining Budget: ${fmt(analysis.totalRemainingMinor)}")
        sb.appendLine("- Basic Daily Safe-to-Spend: ${fmt(analysis.overallBasicDailyMinor)}")
        sb.appendLine("- Upcoming Committed Bills in Window: ${fmt(analysis.upcomingCommittedMinor)}")
        sb.appendLine("- Adjusted Daily Safe-to-Spend (after bills): ${fmt(analysis.overallAdjustedDailyMinor)}")
        sb.appendLine("- Highest Exceed Risk: ${analysis.highestExceedRisk.name} (budgetsAtRisk=${analysis.budgetsAtRiskCount})")

        if (analysis.primaryMetrics.isNotEmpty()) {
            sb.appendLine("- Active Budgets:")
            for (m in analysis.primaryMetrics.take(8)) {
                sb.appendLine(
                    "  * ${m.budget.name} [${m.budget.period}]: limit=${fmt(m.budget.limitMinor)}, spent=${fmt(m.spentMinor)}, " +
                        "remaining=${fmt(m.remainingMinor)}, daysLeft=${m.remainingDays}, " +
                        "basicDaily=${fmt(m.basicDailySafeMinor)}, adjustedDaily=${fmt(m.adjustedDailySafeMinor)}, " +
                        "status=${m.trackStatus.name}, risk=${m.exceedRisk.name}"
                )
            }
        }
        if (analysis.topSpendingCategories.isNotEmpty()) {
            sb.appendLine("- Current Month Top Categories:")
            for ((en, bn, amt) in analysis.topSpendingCategories) {
                val catName = if (isBn) bn else en
                sb.appendLine("  * $catName: ${fmt(amt)}")
            }
        }
        if (analysis.topCategoryAnomalies.isNotEmpty()) {
            sb.appendLine("- Unusually High Spending vs Prior Baseline:")
            for (a in analysis.topCategoryAnomalies) {
                val catName = if (isBn) a.categoryNameBn else a.categoryNameEn
                sb.appendLine("  * $catName: current=${fmt(a.currentMonthMinor)} vs 3-mo avg=${fmt(a.threeMonthAvgMinor)} (+${a.spikePercent}%)")
            }
        }
        if (!analysis.hasSufficientHistory) {
            sb.appendLine("NOTE: History is currently limited (${analysis.activeHistoryDays} days, ${analysis.totalExpenseCount} expenses). Explicitly mention this in confidenceExplanation.")
        }
        return sb.toString()
    }

    suspend fun analyze(
        analysis: DeterministicBudgetAnalysis,
        currencyCode: String,
        language: AppLanguage,
        useBanglaDigits: Boolean,
        onStreamProgress: (Int) -> Unit = {},
    ): BudgetAiAdvice {
        val prompt = buildGroundedPrompt(analysis, currencyCode, language, useBanglaDigits)
        val (jsonString, modelUsed) = runWithFallback { model, name ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamProgress(buffer.length)
                }
            }
            buffer.toString() to name
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }

        return parseAdviceJson(jsonString, analysis.highestExceedRisk, modelUsed)
    }

    internal fun parseAdviceJson(
        jsonString: String,
        fallbackRisk: ExceedRiskLevel,
        modelUsed: String,
    ): BudgetAiAdvice {
        val cleaned = jsonString.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val json = try {
            JSONObject(cleaned)
        } catch (e: org.json.JSONException) {
            throw IllegalStateException("Budget AI returned an unreadable response. Please try again.", e)
        }
        val recsArray = json.optJSONArray("categoryRecommendations")
        val recs = buildList {
            if (recsArray != null) {
                for (i in 0 until recsArray.length()) {
                    val v = recsArray.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }
        val alertsArray = json.optJSONArray("highSpendAlerts")
        val alerts = buildList {
            if (alertsArray != null) {
                for (i in 0 until alertsArray.length()) {
                    val v = alertsArray.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }
        return BudgetAiAdvice(
            headline = json.optString("headline").ifBlank { "Budget status: ${fallbackRisk.name.lowercase()}" },
            patternSummary = json.optString("patternSummary"),
            exceedRiskSummary = json.optString("exceedRiskSummary"),
            dailyAllowanceNote = json.optString("dailyAllowanceNote"),
            categoryRecommendations = recs.take(3),
            highSpendAlerts = alerts.take(3),
            confidenceExplanation = json.optString("confidenceExplanation"),
            modelUsed = modelUsed,
        )
    }
}
