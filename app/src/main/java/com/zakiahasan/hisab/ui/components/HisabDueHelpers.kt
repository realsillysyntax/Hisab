package com.zakiahasan.hisab.ui.components

import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import java.util.Calendar
import java.util.concurrent.TimeUnit

enum class DueUrgency {
    OVERDUE,
    TODAY,
    SOON,
    UPCOMING,
    NO_DATE,
}

enum class DueItemKind {
    BILL,
    DEBT_LENT,
    DEBT_BORROWED,
    CREDIT_CARD,
}

data class HisabDueSummaryItem(
    val id: String,
    val title: String,
    val amountMinor: Long,
    val currency: String,
    val kind: DueItemKind,
    val dueMillis: Long?,
    val daysDelta: Int?,
    val urgency: DueUrgency,
    val cardDueDay: Int? = null,
    val billRef: RecurringBillEntity? = null,
    val debtRef: DebtEntity? = null,
)

object HisabDueCalculator {
    private fun startOfDayMillis(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun daysFromToday(dueMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        val diff = startOfDayMillis(dueMillis) - startOfDayMillis(nowMillis)
        return TimeUnit.MILLISECONDS.toDays(diff).toInt()
    }

    fun urgencyFor(daysDelta: Int?): DueUrgency = when {
        daysDelta == null -> DueUrgency.NO_DATE
        daysDelta < 0 -> DueUrgency.OVERDUE
        daysDelta == 0 -> DueUrgency.TODAY
        daysDelta <= 7 -> DueUrgency.SOON
        else -> DueUrgency.UPCOMING
    }

    private fun nextCardDueMillis(dueDay: Int, nowMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, dueDay.coerceIn(1, maxDay))
        }
        if (startOfDayMillis(cal.timeInMillis) < startOfDayMillis(nowMillis)) {
            cal.add(Calendar.MONTH, 1)
            val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            cal.set(Calendar.DAY_OF_MONTH, dueDay.coerceIn(1, maxDay))
        }
        return cal.timeInMillis
    }

    fun buildDueItems(
        bills: List<RecurringBillEntity>,
        debts: List<DebtEntity>,
        accounts: List<AccountEntity>,
        accountBalances: Map<String, Long>,
        nowMillis: Long = System.currentTimeMillis(),
    ): List<HisabDueSummaryItem> {
        val items = mutableListOf<HisabDueSummaryItem>()

        bills.filter { it.active }.forEach { bill ->
            val delta = daysFromToday(bill.nextDueMillis, nowMillis)
            items += HisabDueSummaryItem(
                id = "due_bill_${bill.id}",
                title = bill.title,
                amountMinor = bill.amountMinor,
                currency = bill.currency,
                kind = DueItemKind.BILL,
                dueMillis = bill.nextDueMillis,
                daysDelta = delta,
                urgency = urgencyFor(delta),
                billRef = bill,
            )
        }

        debts.filter { !it.settled }.forEach { debt ->
            val delta = debt.dueDateMillis?.let { daysFromToday(it, nowMillis) }
            items += HisabDueSummaryItem(
                id = "due_debt_${debt.id}",
                title = debt.personName,
                amountMinor = debt.remainingMinor,
                currency = debt.currency,
                kind = if (debt.direction == "LENT") DueItemKind.DEBT_LENT else DueItemKind.DEBT_BORROWED,
                dueMillis = debt.dueDateMillis,
                daysDelta = delta,
                urgency = urgencyFor(delta),
                debtRef = debt,
            )
        }

        accounts.filter { it.accountType == "CREDIT_CARD" && !it.archived }.forEach { card ->
            val bal = accountBalances[card.id] ?: 0L
            val outstanding = (-bal).coerceAtLeast(0L)
            if (outstanding > 0L || card.dueDay != null) {
                val dueDay = card.dueDay ?: 15
                val dueMillis = nextCardDueMillis(dueDay, nowMillis)
                val delta = daysFromToday(dueMillis, nowMillis)
                items += HisabDueSummaryItem(
                    id = "due_card_${card.id}",
                    title = card.name,
                    amountMinor = outstanding,
                    currency = card.currency,
                    kind = DueItemKind.CREDIT_CARD,
                    dueMillis = dueMillis,
                    daysDelta = delta,
                    urgency = urgencyFor(delta),
                    cardDueDay = dueDay,
                )
            }
        }

        return items.sortedWith(
            compareBy<HisabDueSummaryItem>(
                { it.urgency.ordinal },
                { it.daysDelta ?: Int.MAX_VALUE },
                { -it.amountMinor },
            ),
        )
    }

    fun activeUrgentCount(items: List<HisabDueSummaryItem>): Int =
        items.count { it.urgency == DueUrgency.OVERDUE || it.urgency == DueUrgency.TODAY || it.urgency == DueUrgency.SOON }
}
