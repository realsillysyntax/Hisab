package com.zakiahasan.hisab.notifications

import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.NotificationItemEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.BanglaStrings
import com.zakiahasan.hisab.i18n.EnglishStrings
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

object NotificationConstants {
    // Channels
    const val CH_DAILY_ENTRY = "hisab_daily_entry"
    const val CH_BILLS = "hisab_bills_due"
    const val CH_DEBTS = "hisab_debts_due"
    const val CH_GOALS_BUDGETS = "hisab_goals_budgets"
    const val CH_MONTHLY_SUMMARY = "hisab_monthly_summary"
    const val CH_FRIEND_REMINDERS = "hisab_friend_reminders"

    // Categories
    const val CAT_DAILY_ENTRY = "DAILY_ENTRY"
    const val CAT_BILL = "BILL"
    const val CAT_DEBT = "DEBT"
    const val CAT_GOAL = "GOAL"
    const val CAT_BUDGET = "BUDGET"
    const val CAT_MONTHLY_SUMMARY = "MONTHLY_SUMMARY"
    const val CAT_FRIEND_REMINDER = "FRIEND_REMINDER"
    const val CAT_FRIEND_EVENT = "FRIEND_EVENT"
    const val CAT_SYSTEM = "SYSTEM"

    // Deep-link routes
    const val ROUTE_HOME = "HOME"
    const val ROUTE_PLAN_BILLS = "PLAN_BILLS"
    const val ROUTE_PLAN_DEBTS = "PLAN_DEBTS"
    const val ROUTE_PLAN_GOALS = "PLAN_GOALS"
    const val ROUTE_PLAN_BUDGETS = "PLAN_BUDGETS"
    const val ROUTE_INSIGHTS_REPORTS = "INSIGHTS_REPORTS"
    const val ROUTE_SPLITTER_GROUPS = "SPLITTER_GROUPS"
    const val ROUTE_FRIENDS = "FRIENDS"
    const val ROUTE_SETTINGS_NOTIFICATIONS = "SETTINGS_NOTIFICATIONS"

    // Intent extras
    const val EXTRA_ROUTE = "hisab_extra_notif_route"
    const val EXTRA_ENTITY_ID = "hisab_extra_notif_entity_id"
    const val EXTRA_NOTIF_ID = "hisab_extra_notif_id"

    // Frequencies
    const val FREQ_DAILY = "DAILY"
    const val FREQ_WEEKDAYS = "WEEKDAYS"
    const val FREQ_WEEKLY = "WEEKLY"

    // Work & Alarm IDs
    const val ALARM_REQ_DAILY_ENTRY = 7101
    const val WORK_PERIODIC_REMINDERS = "hisab_periodic_smart_reminders"
    const val WORK_IMMEDIATE_REMINDERS = "hisab_immediate_smart_reminders"
    const val ACTION_DAILY_ALARM = "com.zakiahasan.hisab.ACTION_DAILY_REMINDER"
}

object QuietHoursEvaluator {
    /**
     * Returns true when [nowMillis] falls inside [startHour, endHour) in [timeZone].
     * Properly handles overnight windows like 22:00 -> 07:00 as well as daytime windows.
     */
    fun isQuietNow(
        enabled: Boolean,
        startHour: Int,
        endHour: Int,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Boolean {
        if (!enabled) return false
        val start = startHour.coerceIn(0, 23)
        val end = endHour.coerceIn(0, 23)
        if (start == end) return false
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return if (start < end) {
            hour in start until end
        } else {
            hour >= start || hour < end
        }
    }
}

object DailyReminderScheduleCalculator {
    /**
     * Computes the next valid trigger timestamp strictly after [nowMillis] for the user's
     * configured local hour/minute and frequency in [timeZone].
     */
    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        frequency: String,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis + 1_000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        when (frequency) {
            NotificationConstants.FREQ_WEEKDAYS -> {
                var guard = 0
                while (guard < 8) {
                    val dow = cal.get(Calendar.DAY_OF_WEEK)
                    // Bangladesh workweek is typically Sun-Thu, while international is Mon-Fri.
                    // Excluding Saturday gives universal gentle coverage without weekend spam; actually Mon-Fri is standard Android WEEKDAYS.
                    if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY) break
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    guard++
                }
            }
            NotificationConstants.FREQ_WEEKLY -> {
                // Weekly fires on Sunday (start of week in BD/US) at user's chosen time
                var guard = 0
                while (guard < 8 && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    guard++
                }
            }
        }
        return cal.timeInMillis
    }

    fun dayKey(nowMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun monthKey(nowMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        return "%04d-%02d".format(y, m)
    }

    fun shouldTriggerDailyToday(
        frequency: String,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Boolean {
        val dow = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }.get(Calendar.DAY_OF_WEEK)
        return when (frequency) {
            NotificationConstants.FREQ_WEEKDAYS -> dow != Calendar.SATURDAY && dow != Calendar.SUNDAY
            NotificationConstants.FREQ_WEEKLY -> dow == Calendar.SUNDAY
            else -> true
        }
    }
}

data class PendingLocalNotification(
    val entity: NotificationItemEntity,
    val channelId: String,
    val notificationOsId: Int,
)

/**
 * Pure, deterministic evaluator that scans bills, debts, goals, budgets, and monthly cycle dates
 * to produce relevant, non-duplicate, encouraging local reminders in the user's selected language.
 */
object ReminderEvaluationEngine {
    private const val DAY_MS = 86_400_000L

    fun evaluate(
        prefs: UserPreferences,
        bills: List<RecurringBillEntity>,
        debts: List<DebtEntity>,
        goals: List<SavingsGoalEntity>,
        budgets: List<BudgetEntity>,
        transactions: List<TransactionEntity>,
        existingDedupeKeys: Set<String>,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
        includeDailyEntryCheck: Boolean = false,
    ): List<PendingLocalNotification> {
        val bn = prefs.language == AppLanguage.BN
        val s = if (bn) BanglaStrings else EnglishStrings
        val cur = prefs.defaultCurrency
        val bnDigits = prefs.useBanglaDigits
        val today = DailyReminderScheduleCalculator.dayKey(nowMillis, timeZone)
        val thisMonth = DailyReminderScheduleCalculator.monthKey(nowMillis, timeZone)
        val results = mutableListOf<PendingLocalNotification>()

        fun emit(
            category: String,
            dedupeKey: String,
            title: String,
            body: String,
            route: String,
            entityId: String,
            channelId: String,
        ) {
            if (dedupeKey in existingDedupeKeys) return
            val id = "notif_${abs(dedupeKey.hashCode())}_${dedupeKey.takeLast(10).replace(Regex("[^a-zA-Z0-9_]"), "")}"
            results.add(
                PendingLocalNotification(
                    entity = NotificationItemEntity(
                        id = id,
                        category = category,
                        title = title,
                        body = body,
                        deepLinkRoute = route,
                        deepLinkEntityId = entityId,
                        isRead = false,
                        createdAtMillis = nowMillis,
                        dedupeKey = dedupeKey,
                    ),
                    channelId = channelId,
                    notificationOsId = abs(dedupeKey.hashCode()).coerceAtLeast(1000),
                )
            )
        }

        // 1. Daily expense-entry reminder (when triggered by alarm or overdue evening check)
        if (includeDailyEntryCheck && prefs.notifyDailyEntryEnabled &&
            DailyReminderScheduleCalculator.shouldTriggerDailyToday(prefs.notifyDailyEntryFrequency, nowMillis, timeZone)
        ) {
            val todayStart = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val loggedToday = transactions.any { it.txTimestampMillis >= todayStart }
            val title = if (bn) "আজকের হিসাব লিখে রাখার সময়" else "Quick daily check-in"
            val body = if (loggedToday) {
                if (bn) "দারুণ! আজকের খরচ যোগ করেছেন। আর কিছু বাকি থাকলে এখনই টুকে রাখুন।"
                else "Nice work logging today! Got one more quick receipt to add?"
            } else {
                if (bn) "দুই মিনিটে আজকের আয়-খরচ লিখে রাখলে পুরো মাসের হিসাব পরিষ্কার থাকে।"
                else "A quick 1-minute log keeps your whole month clear and stress-free."
            }
            emit(
                category = NotificationConstants.CAT_DAILY_ENTRY,
                dedupeKey = "daily_entry:$today",
                title = title,
                body = body,
                route = NotificationConstants.ROUTE_HOME,
                entityId = "",
                channelId = NotificationConstants.CH_DAILY_ENTRY,
            )
        }

        // 2. Upcoming & overdue bills / recurring payments (max 3 per pass to prevent spam)
        if (prefs.notifyBillsEnabled) {
            bills.filter { it.active && it.nextDueMillis <= nowMillis + 3L * DAY_MS }
                .sortedBy { it.nextDueMillis }
                .take(3)
                .forEach { bill ->
                    val diffDays = ((bill.nextDueMillis - nowMillis) / DAY_MS).toInt()
                    val amt = MoneyMath.formatMoney(bill.amountMinor, bill.currency.ifBlank { cur }, bnDigits)
                    val title = when {
                        bill.nextDueMillis < nowMillis ->
                            if (bn) "বিল পরিশোধের তারিখ পেরিয়েছে: ${bill.title}" else "Overdue bill: ${bill.title}"
                        diffDays == 0 ->
                            if (bn) "আজকের বিল: ${bill.title}" else "Bill due today: ${bill.title}"
                        else ->
                            if (bn) "আসন্ন বিল: ${bill.title}" else "Upcoming bill: ${bill.title}"
                    }
                    val body = when {
                        bill.nextDueMillis < nowMillis ->
                            if (bn) "$amt পরিশোধের কথা ছিল। হয়ে গেলে চিহ্নিত করে রাখুন।"
                            else "$amt was due. Mark it paid whenever you're done."
                        diffDays == 0 ->
                            if (bn) "আজ $amt পরিশোধ করার দিন—হিসাবে মনে করিয়ে দিলাম।"
                            else "$amt is due today. Friendly heads-up so it stays easy."
                        else ->
                            if (bn) "আর মাত্র ${if (bnDigits) MoneyMath.toBanglaDigits(diffDays.toString()) else diffDays} দিনের মধ্যে $amt দিতে হবে।"
                            else "$amt is coming up in $diffDays day${if (diffDays == 1) "" else "s"}."
                    }
                    emit(
                        category = NotificationConstants.CAT_BILL,
                        dedupeKey = "bill:${bill.id}:${DailyReminderScheduleCalculator.dayKey(bill.nextDueMillis, timeZone)}:$today",
                        title = title,
                        body = body,
                        route = NotificationConstants.ROUTE_PLAN_BILLS,
                        entityId = bill.id,
                        channelId = NotificationConstants.CH_BILLS,
                    )
                }
        }

        // 3. Debt repayments & receivables (due within 3 days or overdue; max 3)
        if (prefs.notifyDebtsEnabled) {
            debts.filter { !it.settled && it.remainingMinor > 0L && it.dueDateMillis != null && it.dueDateMillis <= nowMillis + 3L * DAY_MS }
                .sortedBy { it.dueDateMillis }
                .take(3)
                .forEach { debt ->
                    val amt = MoneyMath.formatMoney(debt.remainingMinor, debt.currency.ifBlank { cur }, bnDigits)
                    val isLent = debt.direction.equals("LENT", ignoreCase = true)
                    val title = if (isLent) {
                        if (bn) "পাওনা টাকার মনে করিয়ে দেওয়া: ${debt.personName}" else "Money to receive: ${debt.personName}"
                    } else {
                        if (bn) "পরিশোধের সময় আসছে: ${debt.personName}" else "Repayment coming up: ${debt.personName}"
                    }
                    val body = if (isLent) {
                        if (bn) "${debt.personName}-এর কাছে $amt পাওনা আছে। চাইলে মিষ্টি একটা রিমাইন্ডার পাঠাতে পারেন।"
                        else "$amt receivable from ${debt.personName}. Send a friendly nudge anytime."
                    } else {
                        if (bn) "${debt.personName}-কে $amt দেওয়ার তারিখ কাছাকাছি। ধীরেসুস্থে প্ল্যান করে নিন।"
                        else "$amt repayment to ${debt.personName} is coming up soon."
                    }
                    emit(
                        category = NotificationConstants.CAT_DEBT,
                        dedupeKey = "debt:${debt.id}:$today",
                        title = title,
                        body = body,
                        route = NotificationConstants.ROUTE_PLAN_DEBTS,
                        entityId = debt.id,
                        channelId = NotificationConstants.CH_DEBTS,
                    )
                }
        }

        // 4. Savings goal milestones (50%, 80%, 100%)
        if (prefs.notifyGoalsEnabled) {
            goals.filter { it.targetMinor > 0L }.forEach { goal ->
                val pct = ((goal.savedMinor * 100L) / goal.targetMinor).toInt()
                val milestone = when {
                    pct >= 100 -> 100
                    pct >= 80 -> 80
                    pct >= 50 -> 50
                    else -> null
                }
                if (milestone != null) {
                    val title = if (milestone == 100) {
                        if (bn) "লক্ষ্য পূরণ হয়েছে! ${goal.title}" else "Goal reached! ${goal.title}"
                    } else {
                        if (bn) "চমৎকার অগ্রগতি: ${goal.title}" else "Nice milestone: ${goal.title}"
                    }
                    val pctTxt = if (bnDigits) MoneyMath.toBanglaDigits("$milestone") else "$milestone"
                    val body = if (milestone == 100) {
                        if (bn) "অভিনন্দন! আপনার সঞ্চয়ের লক্ষ্য পুরোপুরি সম্পন্ন হয়েছে।"
                        else "Congratulations! You've hit 100% of this savings target."
                    } else {
                        if (bn) "ইতিমধ্যে $pctTxt% সঞ্চয় হয়ে গেছে—এভাবেই এগিয়ে যান।"
                        else "You're already $pctTxt% of the way there. Steady progress!"
                    }
                    emit(
                        category = NotificationConstants.CAT_GOAL,
                        dedupeKey = "goal:${goal.id}:$milestone",
                        title = title,
                        body = body,
                        route = NotificationConstants.ROUTE_PLAN_GOALS,
                        entityId = goal.id,
                        channelId = NotificationConstants.CH_GOALS_BUDGETS,
                    )
                }
            }
        }

        // 5. Budget alerts (80% warning & 100% reached)
        if (prefs.notifyBudgetAlertsEnabled) {
            val monthStart = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val monthExpenses = transactions.filter {
                it.txType == "EXPENSE" && it.txTimestampMillis >= monthStart && it.txTimestampMillis <= nowMillis
            }
            budgets.filter { it.limitMinor > 0L }.take(3).forEach { b ->
                val start = b.startDateMillis ?: monthStart
                val end = b.endDateMillis ?: nowMillis
                val spent = if (b.categoryId.isNullOrBlank()) {
                    transactions.filter { it.txType == "EXPENSE" && it.txTimestampMillis in start..end }.sumOf { it.reportingAmountMinor }
                } else {
                    monthExpenses.filter { it.categoryId == b.categoryId }.sumOf { it.reportingAmountMinor }
                }
                val pct = ((spent * 100L) / b.limitMinor).toInt()
                val threshold = when {
                    pct >= 100 -> 100
                    pct >= 80 -> 80
                    else -> null
                }
                if (threshold != null) {
                    val amtLeft = (b.limitMinor - spent).coerceAtLeast(0L)
                    val title = if (threshold == 100) {
                        if (bn) "বাজেট সীমা পূর্ণ: ${b.name}" else "Budget reached: ${b.name}"
                    } else {
                        if (bn) "বাজেটের ৮০% ব্যবহৃত: ${b.name}" else "Budget heads-up: ${b.name}"
                    }
                    val body = if (threshold == 100) {
                        if (bn) "কোনো চিন্তা নেই—এখন প্ল্যানটা একটু দেখে নিয়ে পরের দিনগুলো সাজাতে পারেন।"
                        else "No stress—take a quick look to rebalance the rest of the period."
                    } else {
                        val leftStr = MoneyMath.formatMoney(amtLeft, cur, bnDigits)
                        if (bn) "এখনও $leftStr বাকি আছে। বাকি দিনগুলোর জন্য হাতটা একটু হিসাব করে রাখলে ভালো হবে।"
                        else "$leftStr remaining for this period. Plenty of time to pace comfortably."
                    }
                    emit(
                        category = NotificationConstants.CAT_BUDGET,
                        dedupeKey = "budget:${b.id}:$thisMonth:$threshold",
                        title = title,
                        body = body,
                        route = NotificationConstants.ROUTE_PLAN_BUDGETS,
                        entityId = b.id,
                        channelId = NotificationConstants.CH_GOALS_BUDGETS,
                    )
                }
            }
        }

        // 6. Monthly closing (last 2 days of month) & monthly summary (1st–3rd of month)
        if (prefs.notifyMonthlySummaryEnabled) {
            val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
            val dom = cal.get(Calendar.DAY_OF_MONTH)
            val maxDom = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            if (dom >= maxDom - 1) {
                emit(
                    category = NotificationConstants.CAT_MONTHLY_SUMMARY,
                    dedupeKey = "monthly_close:$thisMonth",
                    title = if (bn) "মাস শেষ হতে চলেছে" else "Month wrapping up",
                    body = if (bn) "বাকি খরচ বা বিলগুলো মিলিয়ে নিলে মাসের রিপোর্ট একদম নিখুঁত হবে।"
                    else "Double-check any final receipts so your monthly report is crystal clear.",
                    route = NotificationConstants.ROUTE_INSIGHTS_REPORTS,
                    entityId = thisMonth,
                    channelId = NotificationConstants.CH_MONTHLY_SUMMARY,
                )
            } else if (dom <= 2 && transactions.isNotEmpty()) {
                val prevCal = Calendar.getInstance(timeZone).apply {
                    timeInMillis = nowMillis
                    add(Calendar.MONTH, -1)
                }
                val prevMonthKey = DailyReminderScheduleCalculator.monthKey(prevCal.timeInMillis, timeZone)
                emit(
                    category = NotificationConstants.CAT_MONTHLY_SUMMARY,
                    dedupeKey = "monthly_summary:$prevMonthKey",
                    title = if (bn) "গত মাসের হিসাব তৈরি!" else "Last month's summary is ready",
                    body = if (bn) "এক নজরে দেখে নিন গত মাসের আয়, খরচ ও সঞ্চয়ের চিত্র।"
                    else "Take a calm look back at your income, spending, and savings trend.",
                    route = NotificationConstants.ROUTE_INSIGHTS_REPORTS,
                    entityId = prevMonthKey,
                    channelId = NotificationConstants.CH_MONTHLY_SUMMARY,
                )
            }
        }

        // Ensure unused string ref keeps EN/BN parity visible if extended later
        if (s === EnglishStrings && bn) return emptyList()
        return results
    }
}
