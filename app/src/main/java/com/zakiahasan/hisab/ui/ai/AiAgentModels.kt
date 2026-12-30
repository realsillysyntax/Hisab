package com.zakiahasan.hisab.ui.ai

import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity

enum class AiIntent {
    CHAT,
    CREATE_TRANSACTION,
    EDIT_TRANSACTION,
    CREATE_BUDGET,
    ADJUST_BUDGET,
    CREATE_GOAL,
    CREATE_BILL,
    ANALYZE_SPENDING,
    MONTHLY_PLAN,
    ORGANIZE_CATEGORIES,
}

enum class AiActionStatus {
    PENDING,
    SAVING,
    SAVED,
    CANCELLED,
    UNDONE,
    FAILED,
}

data class AiCategorySummaryItem(
    val categoryName: String,
    val amountDisplay: String,
    val note: String = "",
)

sealed interface AiProposedAction {
    data class CreateTransaction(
        val txType: String, // EXPENSE, INCOME, TRANSFER
        val amountMinor: Long,
        val currency: String,
        val categoryId: String?,
        val categoryLabel: String,
        val accountId: String,
        val accountLabel: String,
        val toAccountId: String? = null,
        val toAccountLabel: String? = null,
        val description: String,
        val notes: String,
        val timestampMillis: Long,
        val dateDisplay: String,
    ) : AiProposedAction

    data class EditTransaction(
        val targetTxId: String,
        val previousSummary: String,
        val txType: String,
        val amountMinor: Long,
        val currency: String,
        val categoryId: String?,
        val categoryLabel: String,
        val accountId: String,
        val accountLabel: String,
        val toAccountId: String? = null,
        val toAccountLabel: String? = null,
        val description: String,
        val notes: String,
        val timestampMillis: Long,
        val dateDisplay: String,
    ) : AiProposedAction

    data class CreateBudget(
        val name: String,
        val amountMinor: Long,
        val currency: String,
        val period: String, // DAILY, WEEKLY, MONTHLY
        val categoryId: String?,
        val categoryLabel: String,
        val notes: String = "",
    ) : AiProposedAction

    data class AdjustBudget(
        val targetBudgetId: String,
        val name: String,
        val previousLimitMinor: Long,
        val newLimitMinor: Long,
        val currency: String,
        val period: String,
        val categoryId: String?,
        val categoryLabel: String,
    ) : AiProposedAction

    data class CreateGoal(
        val title: String,
        val targetMinor: Long,
        val savedMinor: Long,
        val currency: String,
        val targetDateMillis: Long?,
        val dateDisplay: String,
        val categoryLabel: String = "Savings",
    ) : AiProposedAction

    data class CreateBill(
        val title: String,
        val amountMinor: Long,
        val currency: String,
        val billType: String, // EXPENSE, INCOME
        val schedule: String, // DAILY, WEEKLY, MONTHLY, YEARLY
        val accountId: String,
        val accountLabel: String,
        val categoryId: String?,
        val categoryLabel: String,
        val nextDueMillis: Long,
        val dateDisplay: String,
    ) : AiProposedAction
}

sealed interface AiUndoRecord {
    data class DeleteCreatedTx(val tx: TransactionEntity) : AiUndoRecord
    data class RestoreEditedTx(val previous: TransactionEntity) : AiUndoRecord
    data class DeleteCreatedBudget(val budgetId: String) : AiUndoRecord
    data class RestoreEditedBudget(val previous: BudgetEntity) : AiUndoRecord
    data class DeleteCreatedGoal(val goalId: String) : AiUndoRecord
    data class DeleteCreatedBill(val billId: String) : AiUndoRecord
}

data class AiPendingActionCard(
    val action: AiProposedAction,
    val status: AiActionStatus = AiActionStatus.PENDING,
    val errorMessage: String? = null,
    val undoRecord: AiUndoRecord? = null,
)

enum class AiRole {
    USER,
    ASSISTANT,
    ERROR,
}

data class AiChatMessage(
    val id: String,
    val role: AiRole,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val intent: AiIntent = AiIntent.CHAT,
    val fromVoice: Boolean = false,
    val isFactGrounded: Boolean = false,
    val isSuggestion: Boolean = false,
    val needsClarification: Boolean = false,
    val highlights: List<String> = emptyList(),
    val categorySummary: List<AiCategorySummaryItem> = emptyList(),
    val pendingAction: AiPendingActionCard? = null,
    val modelUsed: String? = null,
    val retryQuery: String? = null,
)

data class AiAgentSessionState(
    val messages: List<AiChatMessage> = emptyList(),
    val isProcessing: Boolean = false,
    val streamingChars: Int = 0,
    val lastError: String? = null,
)

data class AiParsedTurn(
    val replyText: String,
    val intent: AiIntent,
    val isFactGrounded: Boolean,
    val isSuggestion: Boolean,
    val needsClarification: Boolean,
    val highlights: List<String>,
    val categorySummary: List<AiCategorySummaryItem>,
    val proposedAction: AiProposedAction?,
    val modelUsed: String,
)

data class AiBillDraftRaw(
    val title: String,
    val amountMajor: Double,
    val billType: String,
    val schedule: String,
    val accountHint: String,
    val categoryHint: String,
    val dueDateIso: String,
)

data class AiBudgetDraftRaw(
    val targetBudgetId: String,
    val name: String,
    val amountMajor: Double,
    val period: String,
    val categoryHint: String,
    val notes: String,
)

data class AiGoalDraftRaw(
    val title: String,
    val targetMajor: Double,
    val savedMajor: Double,
    val targetDays: Int,
    val categoryLabel: String,
)

data class AiTransactionDraftRaw(
    val targetTxId: String,
    val txType: String,
    val amountMajor: Double,
    val categoryHint: String,
    val accountHint: String,
    val description: String,
    val notes: String,
    val dateIso: String,
)
