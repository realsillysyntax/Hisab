package com.zakiahasan.hisab.companion

import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone

data class CompanionDisplayMessage(
    val id: String,
    val topic: CompanionTopic,
    val title: String,
    val body: String,
)

/**
 * Selects contextually relevant, non-repetitive companion messages using persisted rotation history
 * and topic cooldowns so the same message isn't repeated back-to-back.
 */
object CompanionEngine {
    private const val DAY_MS = 86_400_000L
    private const val DEFAULT_COOLDOWN_MS = 6L * 3_600_000L

    data class HistoryEntry(val id: String, val shownAtMillis: Long)

    fun parseHistory(json: String?): Map<String, HistoryEntry> {
        if (json.isNullOrBlank()) return emptyMap()
        return runCatching {
            val arr = JSONArray(json)
            val map = LinkedHashMap<String, HistoryEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val topic = obj.optString("topic")
                val id = obj.optString("id")
                val ts = obj.optLong("ts", 0L)
                if (topic.isNotBlank() && id.isNotBlank()) {
                    map[topic] = HistoryEntry(id, ts)
                }
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun serializeHistory(history: Map<String, HistoryEntry>): String {
        val arr = JSONArray()
        history.forEach { (topic, entry) ->
            arr.put(JSONObject().apply {
                put("topic", topic)
                put("id", entry.id)
                put("ts", entry.shownAtMillis)
            })
        }
        return arr.toString()
    }

    fun pickMessage(
        topic: CompanionTopic,
        isBangla: Boolean,
        historyJson: String = "",
        nowMillis: Long = System.currentTimeMillis(),
        rotationSeed: Int = 0,
        profile: com.zakiahasan.hisab.core.ExperienceProfile = com.zakiahasan.hisab.core.ExperienceProfile.PERSONAL,
    ): CompanionDisplayMessage {
        val pool = CompanionDialogueLibrary.linesFor(topic, profile)
        require(pool.isNotEmpty()) { "Missing companion dialogue pool for $topic" }
        val history = parseHistory(historyJson)
        val lastEntry = history[topic.name]
        val dayIndex = ((nowMillis / DAY_MS) + rotationSeed).toInt().let { if (it < 0) -it else it }

        val chosen = when {
            // Within cooldown, stay on the same message if valid so UI doesn't flicker awkwardly
            lastEntry != null && nowMillis - lastEntry.shownAtMillis < DEFAULT_COOLDOWN_MS ->
                pool.firstOrNull { it.id == lastEntry.id } ?: pool[dayIndex % pool.size]
            // After cooldown, explicitly skip the last shown ID so messages always rotate
            lastEntry != null && pool.size > 1 -> {
                val filtered = pool.filterNot { it.id == lastEntry.id }
                filtered[dayIndex % filtered.size]
            }
            else -> pool[dayIndex % pool.size]
        }

        return CompanionDisplayMessage(
            id = chosen.id,
            topic = chosen.topic,
            title = if (isBangla) chosen.titleBn else chosen.titleEn,
            body = if (isBangla) chosen.bodyBn else chosen.bodyEn,
        )
    }

    fun recordShown(historyJson: String, msg: CompanionDisplayMessage, nowMillis: Long): String {
        val map = parseHistory(historyJson).toMutableMap()
        map[msg.topic.name] = HistoryEntry(msg.id, nowMillis)
        return serializeHistory(map)
    }

    fun topicForBills(bills: List<RecurringBillEntity>, nowMillis: Long): CompanionTopic {
        val upcoming = bills.any { it.active && it.nextDueMillis <= nowMillis + 5L * DAY_MS }
        return if (upcoming) CompanionTopic.BILLS_UPCOMING else CompanionTopic.BILLS_CLEAR
    }

    fun topicForDebts(debts: List<DebtEntity>): CompanionTopic {
        val open = debts.filter { !it.settled && it.remainingMinor > 0L }
        return when {
            open.isEmpty() -> CompanionTopic.DEBTS_CLEAR
            open.any { it.direction.equals("LENT", ignoreCase = true) } -> CompanionTopic.DEBTS_LENT
            else -> CompanionTopic.DEBTS_BORROWED
        }
    }

    fun topicForGoals(goals: List<SavingsGoalEntity>): CompanionTopic {
        val active = goals.filter { it.targetMinor > 0L }
        if (active.isEmpty()) return CompanionTopic.SAVINGS_START
        if (active.all { it.completed || it.savedMinor >= it.targetMinor }) return CompanionTopic.GOALS_COMPLETE
        val avgPct = active.map { ((it.savedMinor * 100L) / it.targetMinor).coerceIn(0L, 100L) }.average()
        return when {
            avgPct >= 75.0 -> CompanionTopic.GOALS_NEARLY
            avgPct >= 30.0 -> CompanionTopic.GOALS_MID
            else -> CompanionTopic.GOALS_EARLY
        }
    }

    fun topicForSavings(goals: List<SavingsGoalEntity>): CompanionTopic {
        val totalSaved = goals.sumOf { it.savedMinor }
        return if (totalSaved > 0L) CompanionTopic.SAVINGS_STEADY else CompanionTopic.SAVINGS_START
    }

    fun topicForBudgets(
        budgets: List<BudgetEntity>,
        transactions: List<TransactionEntity>,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): CompanionTopic {
        val active = budgets.filter { it.limitMinor > 0L }
        if (active.isEmpty()) return CompanionTopic.BUDGET_ON_TRACK
        val monthStart = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val monthExpenses = transactions.filter { it.txType == "EXPENSE" && it.txTimestampMillis >= monthStart }
        val maxRatio = active.maxOf { b ->
            val spent = if (b.categoryId.isNullOrBlank()) {
                monthExpenses.sumOf { it.reportingAmountMinor }
            } else {
                monthExpenses.filter { it.categoryId == b.categoryId }.sumOf { it.reportingAmountMinor }
            }
            (spent.toDouble() / b.limitMinor.toDouble()) * 100.0
        }
        return when {
            maxRatio >= 100.0 -> CompanionTopic.BUDGET_OVER
            maxRatio >= 75.0 -> CompanionTopic.BUDGET_TIGHT
            else -> CompanionTopic.BUDGET_ON_TRACK
        }
    }
}
