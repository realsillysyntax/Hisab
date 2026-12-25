package com.example.data.local

import androidx.room.Entity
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

@Entity(tableName = "transactions")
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

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryId: String? = null, // null = overall monthly budget
    val period: String = "MONTHLY", // MONTHLY, WEEKLY, CUSTOM
    val limitMinor: Long,
    val assignedMinor: Long = 0L,
    val groupType: String = "FLEXIBLE", // FIXED, FLEXIBLE, NON_MONTHLY
    val rollover: Boolean = false,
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

@Entity(tableName = "recurring_bills")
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

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val mood: String = "CALM", // CALM, MINDFUL, PROUD, CAUTIOUS
    val entryDateMillis: Long = System.currentTimeMillis(),
    val linkedTransactionId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
