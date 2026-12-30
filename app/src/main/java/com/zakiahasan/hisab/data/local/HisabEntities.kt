package com.zakiahasan.hisab.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val accountType: String, // CASH, BANK, BKASH, NAGAD, ROCKET, SAVINGS, CREDIT_CARD, CUSTOM
    val currency: String = "BDT",
    val openingBalanceMinor: Long = 0L,
    val creditLimitMinor: Long = 0L,
    val statementDay: Int = 1,
    val dueDay: Int = 15,
    val archived: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameBn: String,
    val kind: String, // EXPENSE, INCOME
    val iconKey: String,
    val colorHex: Long,
    val parentId: String? = null,
    val isFavorite: Boolean = false,
    val archived: Boolean = false,
)

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["txTimestampMillis"]),
        Index(value = ["accountId"]),
        Index(value = ["categoryId"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val txType: String, // EXPENSE, INCOME, TRANSFER, REFUND, ADJUSTMENT, DEBT_RECEIVED, DEBT_REPAYMENT, CREDIT_CARD_PAYMENT
    val amountMinor: Long,
    val originalCurrency: String = "BDT",
    val reportingAmountMinor: Long,
    val reportingCurrency: String = "BDT",
    val exchangeRate: String = "1.00",
    val exchangeRateDate: String = "",
    val categoryId: String? = null,
    val accountId: String,
    val toAccountId: String? = null,
    val txTimestampMillis: Long = System.currentTimeMillis(),
    val description: String = "",
    val merchant: String = "",
    val notes: String = "",
    val tagsCsv: String = "",
    val attachmentUri: String? = null,
    val status: String = "COMPLETED",
    val syncState: String = "PENDING", // PENDING, SYNCED
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["categoryId"])],
)
data class BudgetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryId: String? = null, // null = overall budget
    val period: String = "MONTHLY", // DAILY, WEEKLY, MONTHLY, CUSTOM
    val limitMinor: Long,
    val assignedMinor: Long = 0L,
    val groupType: String = "FLEXIBLE", // FIXED, FLEXIBLE, NON_MONTHLY
    val rollover: Boolean = false,
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey val id: String,
    val personName: String,
    val direction: String, // LENT, BORROWED
    val originalMinor: Long,
    val remainingMinor: Long,
    val currency: String = "BDT",
    val dueDateMillis: Long? = null,
    val notes: String = "",
    val settled: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "recurring_bills",
    indices = [Index(value = ["nextDueMillis"])],
)
data class RecurringBillEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amountMinor: Long,
    val currency: String = "BDT",
    val accountId: String,
    val categoryId: String? = null,
    val schedule: String = "MONTHLY", // DAILY, WEEKLY, MONTHLY, YEARLY
    val billType: String = "EXPENSE", // EXPENSE, INCOME
    val nextDueMillis: Long,
    val active: Boolean = true,
    val lastPaidMillis: Long? = null,
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetMinor: Long,
    val savedMinor: Long = 0L,
    val currency: String = "BDT",
    val targetDateMillis: Long? = null,
    val categoryLabel: String = "General",
    val completed: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "journal_entries",
    indices = [Index(value = ["entryDateMillis"])],
)
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val mood: String = "CALM", // CALM, MINDFUL, PROUD, CAUTIOUS
    val entryDateMillis: Long = System.currentTimeMillis(),
    val linkedTransactionId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "monthly_report_snapshots",
    indices = [Index(value = ["year", "monthIndex"])],
)
data class MonthlyReportSnapshotEntity(
    @PrimaryKey val monthKey: String, // e.g., "2026-12"
    val year: Int,
    val monthIndex: Int, // 1..12
    val periodStartMillis: Long,
    val periodEndMillis: Long,
    val isPartialInitialMonth: Boolean = false,
    val currency: String = "BDT",
    val incomeMinor: Long = 0L,
    val expenseMinor: Long = 0L,
    val netFlowMinor: Long = 0L,
    val savingsMinor: Long = 0L,
    val budgetLimitMinor: Long = 0L,
    val budgetSpentMinor: Long = 0L,
    val transactionCount: Int = 0,
    val avgDailySpendMinor: Long = 0L,
    val topCategoryId: String? = null,
    val topCategoryNameEn: String = "",
    val topCategoryNameBn: String = "",
    val topCategoryMinor: Long = 0L,
    val categoryBreakdownJson: String = "[]",
    val dailySeriesJson: String = "[]",
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "shared_groups")
data class SharedGroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val currency: String = "BDT",
    val ownerUid: String = "",
    val ownerName: String = "You",
    val isTwoPerson: Boolean = false,
    val memberUidsCsv: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "shared_group_members",
    indices = [Index(value = ["groupId"])],
)
data class SharedGroupMemberEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val memberKey: String,
    val uid: String? = null,
    val displayName: String,
    val hisabId: String = "",
    val role: String = "MEMBER", // OWNER, MEMBER
    val joinedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "shared_group_expenses",
    indices = [Index(value = ["groupId"]), Index(value = ["timestampMillis"])],
)
data class SharedGroupExpenseEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val title: String,
    val paidByMemberKey: String,
    val paidByName: String,
    val amountMinor: Long,
    val splitMode: String = "EQUAL", // EQUAL, CUSTOM
    val sharesJson: String = "[]",
    val notes: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val createdByUid: String = "",
)

@Entity(
    tableName = "shared_group_settlements",
    indices = [Index(value = ["groupId"])],
)
data class SharedGroupSettlementEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val fromMemberKey: String,
    val fromName: String,
    val toMemberKey: String,
    val toName: String,
    val amountMinor: Long,
    val note: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val recordedByUid: String = "",
)

@Entity(
    tableName = "shared_group_adjustments",
    indices = [Index(value = ["groupId"])],
)
data class SharedGroupAdjustmentEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val memberKey: String,
    val memberName: String,
    val amountDeltaMinor: Long,
    val reason: String,
    val actorUid: String = "",
    val actorName: String = "You",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "notification_items",
    indices = [
        Index(value = ["createdAtMillis"]),
        Index(value = ["dedupeKey"], unique = true),
        Index(value = ["isRead"]),
    ],
)
data class NotificationItemEntity(
    @PrimaryKey val id: String,
    val category: String, // DAILY_ENTRY, BILL, DEBT, GOAL, BUDGET, MONTHLY_SUMMARY, FRIEND_REMINDER, SYSTEM
    val title: String,
    val body: String,
    val deepLinkRoute: String = "HOME", // HOME, PLAN_BILLS, PLAN_DEBTS, PLAN_GOALS, PLAN_BUDGETS, INSIGHTS_REPORTS, SPLITTER_GROUPS, SETTINGS_NOTIFICATIONS
    val deepLinkEntityId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val isRead: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val dedupeKey: String,
)

@Entity(tableName = "friend_mutes")
data class FriendMuteEntity(
    @PrimaryKey val senderUid: String,
    val displayName: String = "",
    val mutedAtMillis: Long = System.currentTimeMillis(),
)

