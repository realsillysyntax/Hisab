package com.zakiahasan.hisab.ui

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zakiahasan.hisab.core.BudgetAnalyticsEngine
import com.zakiahasan.hisab.core.BudgetMetrics
import com.zakiahasan.hisab.core.CsvParsedRow
import com.zakiahasan.hisab.core.DeterministicBudgetAnalysis
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.ExperienceProfileCatalog
import com.zakiahasan.hisab.core.ExperienceProfileConfig
import com.zakiahasan.hisab.core.FinancialInsightsEngine
import com.zakiahasan.hisab.core.FinancialPeriodEngine
import com.zakiahasan.hisab.core.FinancialPeriodWindow
import com.zakiahasan.hisab.core.GreetingEngine
import com.zakiahasan.hisab.core.InsightItem
import com.zakiahasan.hisab.core.MonthlyReport
import com.zakiahasan.hisab.core.MonthlyReportEngine
import com.zakiahasan.hisab.core.ProfilePictureHelper
import com.zakiahasan.hisab.core.SafeToSpendBreakdown
import com.zakiahasan.hisab.core.SafeToSpendEngine
import com.zakiahasan.hisab.core.SharedExpenseEngine
import com.zakiahasan.hisab.core.MemberRemovalError
import com.zakiahasan.hisab.core.ExpenseShareEntry
import com.zakiahasan.hisab.core.TxSnapshot
import com.zakiahasan.hisab.data.HisabRepository
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.HisabDatabase
import com.zakiahasan.hisab.data.local.JournalEntryEntity
import com.zakiahasan.hisab.data.local.MonthlyReportSnapshotEntity
import com.zakiahasan.hisab.data.local.PreferencesRepository
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.SharedGroupAdjustmentEntity
import com.zakiahasan.hisab.data.local.SharedGroupEntity
import com.zakiahasan.hisab.data.local.SharedGroupExpenseEntity
import com.zakiahasan.hisab.data.local.SharedGroupMemberEntity
import com.zakiahasan.hisab.data.local.SharedGroupSettlementEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.AiFinancialSnapshot
import com.zakiahasan.hisab.data.remote.BudgetAiAssistant
import com.zakiahasan.hisab.data.remote.BudgetAiUiState
import com.zakiahasan.hisab.data.remote.HisabAiAgent
import com.zakiahasan.hisab.i18n.aiAgentStringsFor
import com.zakiahasan.hisab.ui.ai.AiActionStatus
import com.zakiahasan.hisab.ui.ai.AiAgentSessionState
import com.zakiahasan.hisab.ui.ai.AiChatMessage
import com.zakiahasan.hisab.ui.ai.AiPendingActionCard
import com.zakiahasan.hisab.ui.ai.AiProposedAction
import com.zakiahasan.hisab.ui.ai.AiRole
import com.zakiahasan.hisab.ui.ai.AiUndoRecord
import com.zakiahasan.hisab.data.remote.AuthSyncTracker
import com.zakiahasan.hisab.data.remote.FirestoreSyncRepository
import com.zakiahasan.hisab.data.remote.FriendRequestDoc
import com.zakiahasan.hisab.data.remote.HisabAuthManager
import com.zakiahasan.hisab.data.remote.MonitoringGrantDoc
import com.zakiahasan.hisab.data.remote.MonitoringRequestDoc
import com.zakiahasan.hisab.data.remote.PublicProfileDoc
import com.zakiahasan.hisab.data.remote.SharedGroupsRemoteRepository
import com.zakiahasan.hisab.data.remote.SharedScopeSnapshot
import com.zakiahasan.hisab.data.remote.SocialRepository
import com.zakiahasan.hisab.companion.CompanionEngine
import com.zakiahasan.hisab.data.local.FriendMuteEntity
import com.zakiahasan.hisab.data.local.NotificationItemEntity
import com.zakiahasan.hisab.data.remote.FriendReminderError
import com.zakiahasan.hisab.data.remote.FriendReminderRepository
import com.zakiahasan.hisab.data.remote.FriendReminderRules
import com.zakiahasan.hisab.data.remote.SocialUiSnapshot
import com.zakiahasan.hisab.notifications.HisabNotificationChannels
import com.zakiahasan.hisab.notifications.HisabNotifier
import com.zakiahasan.hisab.notifications.NotificationConstants
import com.zakiahasan.hisab.notifications.ReminderScheduler
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.i18n.friendsAndTransitionStringsFor
import com.zakiahasan.hisab.i18n.stringsFor
import com.zakiahasan.hisab.data.remote.SocialValidationError
import com.zakiahasan.hisab.monetization.AdAvailabilityStatus
import com.zakiahasan.hisab.monetization.AdMobRewardedAdManager
import com.zakiahasan.hisab.monetization.RewardItemType
import com.zakiahasan.hisab.monetization.RewardUnlockOutcome
import com.zakiahasan.hisab.monetization.RewardedAdController
import com.zakiahasan.hisab.ui.theme.AccentPreset
import com.zakiahasan.hisab.ui.theme.HisabFontId
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.ThemeMode
import com.google.firebase.auth.FirebaseUser
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone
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
    val budgetMetricsMap: Map<String, BudgetMetrics> = emptyMap(),
    val deterministicBudgetAnalysis: DeterministicBudgetAnalysis? = null,
    val budgetAiState: BudgetAiUiState = BudgetAiUiState.Idle,
    val aiAgentState: AiAgentSessionState = AiAgentSessionState(),
    val activePeriodWindow: FinancialPeriodWindow = FinancialPeriodEngine.currentCalendarMonthWindow(),
    val clockNowMillis: Long = System.currentTimeMillis(),
    val timeZoneId: String = TimeZone.getDefault().id,
    val greetingText: String = "",
    val debts: List<DebtEntity> = emptyList(),
    val bills: List<RecurringBillEntity> = emptyList(),
    val annualRecurringMinor: Long = 0L,
    val goals: List<SavingsGoalEntity> = emptyList(),
    val journal: List<JournalEntryEntity> = emptyList(),
    val insights: List<InsightItem> = emptyList(),
    val monthlyReports: List<MonthlyReport> = emptyList(),
    val monthlySnapshots: List<MonthlyReportSnapshotEntity> = emptyList(),
    val currentUser: FirebaseUser? = null,
    val isPinUnlocked: Boolean = false,
    val isSyncing: Boolean = false,
    val syncError: String? = null,
    val statusBanner: String? = null,
    val lastDeletedTx: TransactionEntity? = null,
    val themeSwitchNonce: Int = 0,
    val profileSwitchNonce: Int = 0,
    val previousExperienceProfile: ExperienceProfile = ExperienceProfile.PERSONAL,
    val adAvailability: AdAvailabilityStatus = AdAvailabilityStatus.IDLE,
    val adError: String? = null,
    val isTestAdMode: Boolean = true,
    val socialState: SocialUiSnapshot = SocialUiSnapshot(),
    val lookedUpPeer: PublicProfileDoc? = null,
    val lookupNotFound: Boolean = false,
    val activeSharedView: SharedScopeSnapshot? = null,
    val sharedGroups: List<SharedGroupEntity> = emptyList(),
    val sharedGroupMembers: List<SharedGroupMemberEntity> = emptyList(),
    val sharedGroupExpenses: List<SharedGroupExpenseEntity> = emptyList(),
    val sharedGroupSettlements: List<SharedGroupSettlementEntity> = emptyList(),
    val sharedGroupAdjustments: List<SharedGroupAdjustmentEntity> = emptyList(),
    val notifications: List<NotificationItemEntity> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val mutedFriends: List<FriendMuteEntity> = emptyList(),
    val profileInitState: ProfileInitProgressState = ProfileInitProgressState(),
    val ready: Boolean = false,
) {
    val profileConfig: ExperienceProfileConfig
        get() = ExperienceProfileCatalog.configFor(prefs.experienceProfile)
    val effectiveDisplayName: String
        get() = prefs.displayName.takeIf { it.isNotBlank() }
            ?: currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: currentUser?.email?.substringBefore("@")
            ?: "Hisab User"
    val effectiveGooglePhotoUrl: String?
        get() {
            val user = currentUser ?: return null
            val retainCached = ProfilePictureHelper.shouldRetainCachedPhoto(
                cachedUid = prefs.googlePhotoUid,
                cachedPhotoUrl = prefs.googlePhotoUrl,
                currentUid = user.uid,
            )
            return ProfilePictureHelper.extractGooglePhotoUrl(
                user = user,
                cachedPhotoUrl = if (retainCached) prefs.googlePhotoUrl else null,
            )
        }
}

@androidx.compose.runtime.Immutable
data class ProfileInitProgressState(
    val isRunning: Boolean = false,
    val progress: Float = 0f,
    val stageIndex: Int = 0,
    val activeProfile: ExperienceProfile? = null,
    val isComplete: Boolean = false,
    val errorMessage: String? = null,
)

private data class ClockSnapshot(
    val hourBucketKey: String = "",
    val timeZoneId: String = TimeZone.getDefault().id,
    val nowMillis: Long = System.currentTimeMillis(),
) {
    companion object {
        fun capture(nowMillis: Long = System.currentTimeMillis(), tz: TimeZone = TimeZone.getDefault()): ClockSnapshot {
            val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
            val bucket = GreetingEngine.bucketFor(nowMillis, tz).name
            val key = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}-$bucket-${tz.id}"
            return ClockSnapshot(hourBucketKey = key, timeZoneId = tz.id, nowMillis = nowMillis)
        }
    }
}

/**
 * Subset of [UserPreferences] that actually affects financial projections.
 * Visual-only toggles (theme, privacy mask, reduced motion, font, hidden widgets)
 * bypass expensive balance/budget/insight/report recalculations completely.
 */
data class ProjectionPrefsKey(
    val language: AppLanguage,
    val defaultCurrency: String,
    val useBanglaDigits: Boolean,
    val firstTrackingDateMillis: Long,
    val budgetCycleStartDay: Int,
    val displayName: String,
) {
    companion object {
        fun from(prefs: UserPreferences) = ProjectionPrefsKey(
            language = prefs.language,
            defaultCurrency = prefs.defaultCurrency,
            useBanglaDigits = prefs.useBanglaDigits,
            firstTrackingDateMillis = prefs.firstTrackingDateMillis,
            budgetCycleStartDay = prefs.budgetCycleStartDay,
            displayName = prefs.displayName,
        )
    }
}

private data class BaseDataBundle(
    val prefsKey: ProjectionPrefsKey,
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
    val snapshots: List<MonthlyReportSnapshotEntity> = emptyList(),
    val sharedGroups: List<SharedGroupEntity> = emptyList(),
    val sharedMembers: List<SharedGroupMemberEntity> = emptyList(),
    val sharedExpenses: List<SharedGroupExpenseEntity> = emptyList(),
    val sharedSettlements: List<SharedGroupSettlementEntity> = emptyList(),
    val sharedAdjustments: List<SharedGroupAdjustmentEntity> = emptyList(),
)

private data class MetaState(
    val user: FirebaseUser? = HisabAuthManager.currentUser,
    val pinUnlocked: Boolean = false,
    val isSyncing: Boolean = false,
    val syncError: String? = null,
    val statusBanner: String? = null,
    val lastDeletedTx: TransactionEntity? = null,
    val themeSwitchNonce: Int = 0,
    val profileSwitchNonce: Int = 0,
    val previousExperienceProfile: ExperienceProfile = ExperienceProfile.PERSONAL,
    val adAvailability: AdAvailabilityStatus = AdAvailabilityStatus.IDLE,
    val adError: String? = null,
    val budgetAiState: BudgetAiUiState = BudgetAiUiState.Idle,
    val aiAgentState: AiAgentSessionState = AiAgentSessionState(),
    val socialState: SocialUiSnapshot = SocialUiSnapshot(),
    val lookedUpPeer: PublicProfileDoc? = null,
    val lookupNotFound: Boolean = false,
    val activeSharedView: SharedScopeSnapshot? = null,
    val profileInitState: ProfileInitProgressState = ProfileInitProgressState(),
)

class HisabViewModel(
    private val repository: HisabRepository,
    private val prefsRepo: PreferencesRepository,
    private val cloudSync: FirestoreSyncRepository,
    private val rewardedAdController: RewardedAdController? = null,
    private val socialRepo: SocialRepository? = null,
    private val friendReminderRepo: FriendReminderRepository? = null,
    private val appContext: Context? = null,
) : ViewModel() {

    private val metaState = MutableStateFlow(MetaState(user = HisabAuthManager.currentUser))
    private val clockFlow = MutableStateFlow(ClockSnapshot.capture())

    private val projectionPrefsFlow = prefsRepo.preferences
        .map(ProjectionPrefsKey::from)
        .distinctUntilChanged()

    private val baseFlow = combine(
        projectionPrefsFlow,
        repository.accounts,
        repository.categories,
        repository.transactions,
    ) { prefsKey, accounts, cats, txs ->
        BaseDataBundle(prefsKey, accounts, cats, txs)
    }

    private data class SharedGroupBundle(
        val groups: List<SharedGroupEntity> = emptyList(),
        val members: List<SharedGroupMemberEntity> = emptyList(),
        val expenses: List<SharedGroupExpenseEntity> = emptyList(),
        val settlements: List<SharedGroupSettlementEntity> = emptyList(),
        val adjustments: List<SharedGroupAdjustmentEntity> = emptyList(),
    )

    private val sharedGroupFlow = combine(
        repository.sharedGroups,
        repository.sharedGroupMembers,
        repository.sharedGroupExpenses,
        repository.sharedGroupSettlements,
        repository.sharedGroupAdjustments,
    ) { groups, members, expenses, settlements, adjustments ->
        SharedGroupBundle(groups, members, expenses, settlements, adjustments)
    }

    private val planFlow = combine(
        combine(
            repository.budgets,
            repository.debts,
            repository.bills,
            repository.goals,
            repository.journal,
        ) { budgets, debts, bills, goals, journal ->
            PlanDataBundle(budgets, debts, bills, goals, journal)
        },
        repository.monthlySnapshots,
        sharedGroupFlow,
    ) { bundle, snapshots, shared ->
        bundle.copy(
            snapshots = snapshots,
            sharedGroups = shared.groups,
            sharedMembers = shared.members,
            sharedExpenses = shared.expenses,
            sharedSettlements = shared.settlements,
            sharedAdjustments = shared.adjustments,
        )
    }

    private data class FinancialProjection(
        val base: BaseDataBundle,
        val plan: PlanDataBundle,
        val clock: ClockSnapshot,
        val strings: HisabStrings,
        val greetingText: String,
        val activePeriodWindow: FinancialPeriodWindow,
        val balances: Map<String, Long>,
        val liquidBalance: Long,
        val cardDebt: Long,
        val monthIncome: Long,
        val monthExpense: Long,
        val prevMonthExpense: Long,
        val budgetSpentMap: Map<String, Long>,
        val budgetMetricsMap: Map<String, BudgetMetrics>,
        val deterministicBudgetAnalysis: DeterministicBudgetAnalysis,
        val annualRecurring: Long,
        val safeToSpend: SafeToSpendBreakdown,
        val insights: List<InsightItem>,
        val monthlyReports: List<MonthlyReport>,
        val generatedSnapshots: List<MonthlyReportSnapshotEntity>,
    )

    // Share a single projection pipeline across UI state and snapshot persistence so heavy math runs once.
    private val projectionFlow = combine(
        baseFlow,
        planFlow,
        clockFlow,
    ) { base, plan, clock ->
        buildProjection(base, plan, clock)
    }.distinctUntilChanged()
        .flowOn(Dispatchers.Default)
        .shareIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            replay = 1,
        )

    private data class NotificationBundle(
        val items: List<NotificationItemEntity> = emptyList(),
        val unreadCount: Int = 0,
        val muted: List<FriendMuteEntity> = emptyList(),
    )

    private val notificationFlow = combine(
        repository.notifications,
        repository.unreadNotificationCount,
        repository.mutedFriends,
    ) { items, unread, muted ->
        NotificationBundle(items, unread, muted)
    }

    val uiState: StateFlow<HisabUiState> = combine(
        projectionFlow,
        prefsRepo.preferences,
        metaState,
        notificationFlow,
    ) { proj, prefs, meta, notif ->
        val lockRequired = prefs.hasPinLock || prefs.biometricLockEnabled
        val pinOk = !lockRequired || meta.pinUnlocked
        HisabUiState(
            prefs = prefs,
            strings = proj.strings,
            accounts = proj.base.accounts,
            accountBalances = proj.balances,
            liquidBalanceMinor = proj.liquidBalance,
            creditCardDebtMinor = proj.cardDebt,
            categories = proj.base.categories,
            transactions = proj.base.transactions,
            monthIncomeMinor = proj.monthIncome,
            monthExpenseMinor = proj.monthExpense,
            prevMonthExpenseMinor = proj.prevMonthExpense,
            safeToSpend = proj.safeToSpend,
            budgets = proj.plan.budgets,
            budgetSpentMap = proj.budgetSpentMap,
            budgetMetricsMap = proj.budgetMetricsMap,
            deterministicBudgetAnalysis = proj.deterministicBudgetAnalysis,
            budgetAiState = meta.budgetAiState,
            aiAgentState = meta.aiAgentState,
            activePeriodWindow = proj.activePeriodWindow,
            clockNowMillis = proj.clock.nowMillis,
            timeZoneId = proj.clock.timeZoneId,
            greetingText = proj.greetingText,
            debts = proj.plan.debts,
            bills = proj.plan.bills,
            annualRecurringMinor = proj.annualRecurring,
            goals = proj.plan.goals,
            journal = proj.plan.journal,
            insights = proj.insights,
            monthlyReports = proj.monthlyReports,
            monthlySnapshots = proj.plan.snapshots,
            currentUser = meta.user,
            isPinUnlocked = pinOk,
            isSyncing = meta.isSyncing,
            syncError = meta.syncError,
            statusBanner = meta.statusBanner,
            lastDeletedTx = meta.lastDeletedTx,
            themeSwitchNonce = meta.themeSwitchNonce,
            profileSwitchNonce = meta.profileSwitchNonce,
            previousExperienceProfile = meta.previousExperienceProfile,
            adAvailability = meta.adAvailability,
            adError = meta.adError,
            isTestAdMode = rewardedAdController?.isTestMode ?: true,
            socialState = meta.socialState,
            lookedUpPeer = meta.lookedUpPeer,
            lookupNotFound = meta.lookupNotFound,
            activeSharedView = meta.activeSharedView,
            sharedGroups = proj.plan.sharedGroups,
            sharedGroupMembers = proj.plan.sharedMembers,
            sharedGroupExpenses = proj.plan.sharedExpenses,
            sharedGroupSettlements = proj.plan.sharedSettlements,
            sharedGroupAdjustments = proj.plan.sharedAdjustments,
            notifications = notif.items,
            unreadNotificationCount = notif.unreadCount,
            mutedFriends = notif.muted,
            profileInitState = meta.profileInitState,
            ready = true,
        )
    }.distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = HisabUiState(),
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            prefsRepo.ensureFirstTrackingDateInitialized(System.currentTimeMillis())
            prefsRepo.ensureOnboardingSchemaMigrated()
        }
        viewModelScope.launch {
            projectionFlow
                .map { it.generatedSnapshots }
                .distinctUntilChanged()
                .collect { snapshots ->
                    withContext(Dispatchers.IO) {
                        runCatching {
                            repository.syncMonthlySnapshots(snapshots)
                        }
                    }
                }
        }
        rewardedAdController?.let { controller ->
            viewModelScope.launch {
                controller.availability.collect { status ->
                    metaState.value = metaState.value.copy(adAvailability = status)
                }
            }
            viewModelScope.launch {
                controller.lastError.collect { err ->
                    metaState.value = metaState.value.copy(adError = err)
                }
            }
        }
    }

    fun refreshClock(nowMillis: Long = System.currentTimeMillis(), timeZone: TimeZone = TimeZone.getDefault()) {
        val next = ClockSnapshot.capture(nowMillis, timeZone)
        if (next.hourBucketKey != clockFlow.value.hourBucketKey) {
            clockFlow.value = next
        }
    }

    /**
     * Derives immutable dashboard, ledger, budget, and insight projections from Room flows
     * using exact integer minor units and precomputed month timestamp boundaries.
     */
    private fun buildProjection(
        base: BaseDataBundle,
        plan: PlanDataBundle,
        clock: ClockSnapshot,
    ): FinancialProjection {
        val prefs = base.prefsKey
        val strings = stringsFor(prefs.language)
        val catsById = base.categories.associateBy { it.id }
        val tz = TimeZone.getTimeZone(clock.timeZoneId)
        val now = clock.nowMillis

        val earliestTx = base.transactions.minOfOrNull { it.txTimestampMillis }
        val effectiveFirstDate = listOfNotNull(
            prefs.firstTrackingDateMillis.takeIf { it > 0L },
            earliestTx?.takeIf { it > 0L },
        ).minOrNull()

        val activeCalendarPeriod = FinancialPeriodEngine.currentCalendarMonthWindow(
            nowMillis = now,
            firstTrackingDateMillis = effectiveFirstDate,
            timeZone = tz,
        )
        val prevCalendarPeriod = FinancialPeriodEngine.previousCalendarMonthWindow(
            year = activeCalendarPeriod.year,
            monthIndex1Based = activeCalendarPeriod.monthIndex,
            monthsBack = 1,
            firstTrackingDateMillis = effectiveFirstDate,
            nowMillis = now,
            timeZone = tz,
        )
        val curMonthStartMillis = activeCalendarPeriod.startMillis
        val curMonthEndMillis = activeCalendarPeriod.endExclusiveMillis
        val prevMonthStartMillis = prevCalendarPeriod.startMillis
        val prevMonthEndMillis = prevCalendarPeriod.endExclusiveMillis

        val balances = HashMap<String, Long>(base.accounts.size * 2)
        for (acc in base.accounts) {
            balances[acc.id] = acc.openingBalanceMinor
        }
        val currentMonthTxs = ArrayList<TransactionEntity>(base.transactions.size / 2 + 4)
        var monthIncome = 0L
        var monthExpense = 0L
        var prevMonthExpense = 0L

        for (tx in base.transactions) {
            if (tx.status.equals("CANCELLED", ignoreCase = true) ||
                tx.status.equals("DELETED", ignoreCase = true)
            ) continue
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
            val ts = tx.txTimestampMillis
            if (ts in curMonthStartMillis until curMonthEndMillis) {
                currentMonthTxs.add(tx)
                if (tx.txType == "INCOME" || tx.txType == "REFUND") {
                    monthIncome += amt
                } else if (tx.txType == "EXPENSE") {
                    monthExpense += amt
                }
            } else if (ts in prevMonthStartMillis until prevMonthEndMillis && tx.txType == "EXPENSE") {
                prevMonthExpense += amt
            }
        }

        var liquidBalance = 0L
        var cardDebt = 0L
        for (acc in base.accounts) {
            if (!acc.archived) {
                val b = balances[acc.id] ?: 0L
                if (acc.accountType == "CREDIT_CARD") {
                    if (b < 0L) cardDebt += -b
                } else {
                    liquidBalance += b
                }
            }
        }

        val budgetMetricsList = plan.budgets.map { b ->
            BudgetAnalyticsEngine.computeBudgetMetrics(
                budget = b,
                transactions = base.transactions,
                bills = plan.bills,
                paydayStartDay = prefs.budgetCycleStartDay,
                firstTrackingDateMillis = effectiveFirstDate,
                nowMillis = now,
                timeZone = tz,
            )
        }
        val budgetMetricsMap = budgetMetricsList.associateBy { it.budget.id }
        val budgetSpentMap = budgetMetricsList.associate { it.budget.id to it.spentMinor }

        val overallMetric = budgetMetricsList.firstOrNull { it.budget.categoryId == null }
        val overallRemaining = overallMetric?.remainingMinor
        val budgetCyclePeriod = if (prefs.budgetCycleStartDay > 1) {
            FinancialPeriodEngine.paydayBudgetCycleWindow(
                paydayDay = prefs.budgetCycleStartDay,
                nowMillis = now,
                firstTrackingDateMillis = effectiveFirstDate,
                timeZone = tz,
            )
        } else {
            activeCalendarPeriod
        }

        val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000
        val billsInScope = if (overallMetric != null) {
            overallMetric.upcomingBillsInWindow
        } else {
            plan.bills.filter { it.active && it.billType == "EXPENSE" && it.nextDueMillis <= now + thirtyDaysMs }
        }
        val upcomingBillsMinor = billsInScope.sumOf { it.amountMinor }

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
            (it.targetMinor - it.savedMinor).coerceAtLeast(0L) / 6L
        }.coerceAtMost(liquidBalance.coerceAtLeast(0L) / 2L)

        val safeToSpend = SafeToSpendEngine.calculate(
            liquidBalanceMinor = liquidBalance,
            upcomingBillsMinor = upcomingBillsMinor,
            savingsReserveMinor = savingsReserved,
            overallBudgetRemainingMinor = overallRemaining,
            nowMillis = now,
            daysRemainingOverride = overallMetric?.remainingDays?.coerceAtLeast(1) ?: budgetCyclePeriod.remainingDaysInWindow.coerceAtLeast(1),
            totalDaysOverride = overallMetric?.totalDays ?: budgetCyclePeriod.totalDaysInWindow,
            activeBudgetName = overallMetric?.budget?.name,
            upcomingBillsCount = billsInScope.size,
            onTrack = overallMetric?.onTrack ?: true,
            timeZone = tz,
        )

        val deterministicAnalysis = BudgetAnalyticsEngine.buildAnalysisSummary(
            budgets = plan.budgets,
            metrics = budgetMetricsList,
            transactions = base.transactions,
            categories = base.categories,
            nowMillis = now,
            timeZone = tz,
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

        val greetingText = GreetingEngine.greetingFor(strings, nowMillis = now, timeZone = tz)

        val userMemberKeys = buildSet {
            add("self")
            metaState.value.user?.uid?.takeIf { it.isNotBlank() }?.let { add(it) }
            val selfNameKey = SharedExpenseEngine.sanitizeMemberKey(
                prefs.displayName.ifBlank { metaState.value.user?.displayName ?: "You" }
            )
            add(selfNameKey)
            plan.sharedMembers.filter { it.role == SharedExpenseEngine.ROLE_OWNER }.forEach { add(it.memberKey) }
        }
        val monthlyReports = MonthlyReportEngine.computeAllMonthlyReports(
            transactions = base.transactions,
            budgets = plan.budgets,
            categories = base.categories,
            persistedSnapshots = plan.snapshots,
            firstTrackingDateMillis = effectiveFirstDate,
            nowMillis = now,
            timeZone = tz,
            sharedExpenseUserShareInRange = { start, end ->
                SharedExpenseEngine.computePersonalShareInRange(
                    userMemberKeys = userMemberKeys,
                    expenses = plan.sharedExpenses,
                    startMillis = start,
                    endExclusiveMillis = end,
                )
            },
        )
        val generatedSnapshots = monthlyReports.map { report ->
            MonthlyReportEngine.toSnapshotEntity(report, prefs.defaultCurrency)
        }

        return FinancialProjection(
            base = base,
            plan = plan,
            clock = clock,
            strings = strings,
            greetingText = greetingText,
            activePeriodWindow = activeCalendarPeriod,
            balances = balances,
            liquidBalance = liquidBalance,
            cardDebt = cardDebt,
            monthIncome = monthIncome,
            monthExpense = monthExpense,
            prevMonthExpense = prevMonthExpense,
            budgetSpentMap = budgetSpentMap,
            budgetMetricsMap = budgetMetricsMap,
            deterministicBudgetAnalysis = deterministicAnalysis,
            annualRecurring = annualRecurring,
            safeToSpend = safeToSpend,
            insights = insights,
            monthlyReports = monthlyReports,
            generatedSnapshots = generatedSnapshots,
        )
    }

    private val authSyncTracker = AuthSyncTracker()

    // Auth Actions
    fun onAuthStateChanged(
        user: FirebaseUser?,
        freshGooglePhotoUrl: String? = user?.uid?.let { HisabAuthManager.lastCredentialPhotoUrlFor(it) }
            ?: HisabAuthManager.lastCredentialPhotoUrl,
    ) {
        metaState.value = metaState.value.copy(user = user)
        if (user != null) {
            val isNewSession = authSyncTracker.markSyncedIfNew(user.uid)
            viewModelScope.launch {
                val persisted = prefsRepo.preferences.first()
                val retainCached = ProfilePictureHelper.shouldRetainCachedPhoto(
                    cachedUid = persisted.googlePhotoUid,
                    cachedPhotoUrl = persisted.googlePhotoUrl,
                    currentUid = user.uid,
                )
                val resolvedPhotoUrl = ProfilePictureHelper.extractGooglePhotoUrl(
                    user = user,
                    credentialPhotoUrl = freshGooglePhotoUrl,
                    cachedPhotoUrl = if (retainCached) persisted.googlePhotoUrl else null,
                )
                if (resolvedPhotoUrl != null) {
                    if (resolvedPhotoUrl != persisted.googlePhotoUrl || persisted.googlePhotoUid != user.uid) {
                        prefsRepo.setGooglePhoto(resolvedPhotoUrl, user.uid)
                    }
                } else if (!retainCached && (persisted.googlePhotoUrl.isNotBlank() || persisted.googlePhotoUid.isNotBlank())) {
                    // Do not retain a previous account's avatar if the new account has no photo.
                    prefsRepo.setGooglePhoto("", "")
                }
                if (isNewSession) {
                    prefsRepo.setGuestMode(false)
                    ensureHisabIdClaimed()
                    refreshSocialState()
                    syncFcmTokenIfSignedIn()
                    syncIncomingFriendReminders()
                }
            }
        } else {
            authSyncTracker.clear()
            metaState.value = metaState.value.copy(
                socialState = SocialUiSnapshot(),
                lookedUpPeer = null,
                lookupNotFound = false,
                activeSharedView = null,
            )
            viewModelScope.launch {
                prefsRepo.setGooglePhoto("", "")
            }
        }
    }

    private fun currentPublicProfile(): PublicProfileDoc {
        val state = uiState.value
        val uid = state.currentUser?.uid ?: ""
        val hid = state.socialState.myHisabId.ifBlank { state.prefs.hisabId }
        return PublicProfileDoc(
            uid = uid,
            hisabId = hid,
            displayName = state.effectiveDisplayName,
            photoDataUri = state.prefs.customAvatarDataUri,
            monitoringEnabled = state.prefs.monitoringEnabled,
        )
    }

    fun updateDisplayName(name: String) {
        val clean = name.trim().take(60)
        if (clean.isBlank()) return
        viewModelScope.launch {
            prefsRepo.setDisplayName(clean)
            if (metaState.value.user != null) {
                val p = uiState.value.prefs
                socialRepo?.ensureHisabIdAndProfile(
                    displayName = clean,
                    photoDataUri = p.customAvatarDataUri,
                    monitoringEnabled = p.monitoringEnabled,
                    localCachedId = p.hisabId,
                )
            }
        }
    }

    fun updateProfilePhoto(context: Context, uri: android.net.Uri) {
        val appContext = context.applicationContext ?: context
        viewModelScope.launch(Dispatchers.IO) {
            val s = uiState.value.strings
            ProfilePictureHelper.compressUriToDataUri(appContext, uri)
                .onSuccess { dataUri ->
                    prefsRepo.setCustomAvatarDataUri(dataUri)
                    if (metaState.value.user != null) {
                        val st = uiState.value
                        socialRepo?.ensureHisabIdAndProfile(
                            displayName = st.effectiveDisplayName,
                            photoDataUri = dataUri,
                            monitoringEnabled = st.prefs.monitoringEnabled,
                            localCachedId = st.prefs.hisabId,
                        )
                    }
                    metaState.value = metaState.value.copy(statusBanner = s.avatarUpdatedMsg)
                }
                .onFailure { err ->
                    android.util.Log.w("HisabViewModel", "Profile photo update failed for $uri", err)
                    metaState.value = metaState.value.copy(statusBanner = err.localizedMessage ?: s.failedRetryLabel)
                }
        }
    }

    fun removeProfilePhoto() {
        viewModelScope.launch {
            val s = uiState.value.strings
            prefsRepo.setCustomAvatarDataUri("")
            if (metaState.value.user != null) {
                val st = uiState.value
                socialRepo?.ensureHisabIdAndProfile(
                    displayName = st.effectiveDisplayName,
                    photoDataUri = "",
                    monitoringEnabled = st.prefs.monitoringEnabled,
                    localCachedId = st.prefs.hisabId,
                )
            }
            metaState.value = metaState.value.copy(statusBanner = s.avatarRemovedMsg)
        }
    }

    fun ensureHisabIdClaimed() {
        val repo = socialRepo ?: return
        if (metaState.value.user == null) return
        viewModelScope.launch {
            val st = uiState.value
            repo.ensureHisabIdAndProfile(
                displayName = st.effectiveDisplayName,
                photoDataUri = st.prefs.customAvatarDataUri,
                monitoringEnabled = st.prefs.monitoringEnabled,
                localCachedId = st.prefs.hisabId,
            ).onSuccess { claimed ->
                prefsRepo.setHisabId(claimed)
                metaState.value = metaState.value.copy(
                    socialState = metaState.value.socialState.copy(myHisabId = claimed),
                )
            }
        }
    }

    private var seenOutgoingRequestUids: Set<String> = emptySet()

    fun refreshSocialState() {
        val repo = socialRepo ?: return
        val myUid = metaState.value.user?.uid ?: return
        viewModelScope.launch {
            metaState.value = metaState.value.copy(socialState = metaState.value.socialState.copy(isLoading = true))
            val cachedId = uiState.value.prefs.hisabId
            val prevOutgoing = seenOutgoingRequestUids
            repo.loadSocialState(cachedId)
                .onSuccess { snap ->
                    if (snap.myHisabId.isNotBlank() && snap.myHisabId != cachedId) {
                        prefsRepo.setHisabId(snap.myHisabId)
                    }
                    seenOutgoingRequestUids = snap.outgoingFriendRequests.map { it.toUid }.toSet()
                    metaState.value = metaState.value.copy(socialState = snap)
                    syncFriendNotifications(myUid = myUid, snap = snap, prevOutgoingUids = prevOutgoing)
                }
                .onFailure {
                    metaState.value = metaState.value.copy(socialState = metaState.value.socialState.copy(isLoading = false))
                }
        }
    }

    private suspend fun syncFriendNotifications(
        myUid: String,
        snap: SocialUiSnapshot,
        prevOutgoingUids: Set<String>,
    ) {
        val st = uiState.value
        val fs = friendsAndTransitionStringsFor(st.prefs.language)
        val allowOs = st.prefs.notifyFriendRemindersEnabled || st.prefs.notifySocialMonitoringEnabled
        // Incoming pending friend requests — privacy-safe, zero financial details
        for (req in snap.incomingFriendRequests) {
            val senderName = req.fromName.ifBlank { "Hisab User" }
            val entity = NotificationItemEntity(
                id = "friend_req_${req.id}",
                category = NotificationConstants.CAT_FRIEND_EVENT,
                title = fs.notifNewFriendRequestTitle,
                body = String.format(fs.notifNewFriendRequestBodyTemplate, senderName),
                deepLinkRoute = NotificationConstants.ROUTE_FRIENDS,
                deepLinkEntityId = req.id,
                senderUid = req.fromUid,
                senderName = senderName,
                createdAtMillis = req.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                dedupeKey = "friend_req_${req.id}",
            )
            val inserted = repository.insertNotification(entity)
            if (inserted != -1L && allowOs && appContext != null) {
                HisabNotifier.postSystemNotification(
                    context = appContext,
                    item = entity,
                    channelId = NotificationConstants.CH_FRIEND_REMINDERS,
                    notificationOsId = kotlin.math.abs(entity.dedupeKey.hashCode()).coerceAtLeast(4000),
                    prefs = st.prefs,
                )
            }
        }
        // Outgoing requests that turned into friendships — privacy-safe acceptance notice
        if (prevOutgoingUids.isNotEmpty()) {
            for (friend in snap.friends) {
                val peerUid = friend.peerUid(myUid)
                if (peerUid in prevOutgoingUids) {
                    val peerName = friend.peerName(myUid).ifBlank { "Hisab User" }
                    val entity = NotificationItemEntity(
                        id = "friend_acc_${friend.id}",
                        category = NotificationConstants.CAT_FRIEND_EVENT,
                        title = fs.notifFriendAcceptedTitle,
                        body = String.format(fs.notifFriendAcceptedBodyTemplate, peerName),
                        deepLinkRoute = NotificationConstants.ROUTE_FRIENDS,
                        deepLinkEntityId = friend.id,
                        senderUid = peerUid,
                        senderName = peerName,
                        createdAtMillis = System.currentTimeMillis(),
                        dedupeKey = "friend_acc_${friend.id}",
                    )
                    val inserted = repository.insertNotification(entity)
                    if (inserted != -1L && allowOs && appContext != null) {
                        HisabNotifier.postSystemNotification(
                            context = appContext,
                            item = entity,
                            channelId = NotificationConstants.CH_FRIEND_REMINDERS,
                            notificationOsId = kotlin.math.abs(entity.dedupeKey.hashCode()).coerceAtLeast(4000),
                            prefs = st.prefs,
                        )
                    }
                }
            }
        }
    }

    fun showStatusBanner(message: String) {
        metaState.value = metaState.value.copy(statusBanner = message)
    }

    fun lookupFriendByHisabId(rawId: String) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            repo.lookupUserByHisabId(rawId)
                .onSuccess { profile ->
                    metaState.value = metaState.value.copy(
                        lookedUpPeer = profile,
                        lookupNotFound = profile == null,
                    )
                }
                .onFailure {
                    metaState.value = metaState.value.copy(lookedUpPeer = null, lookupNotFound = true)
                }
        }
    }

    fun clearPeerLookup() {
        metaState.value = metaState.value.copy(lookedUpPeer = null, lookupNotFound = false)
    }

    fun sendFriendRequest(target: PublicProfileDoc) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            val st = uiState.value
            val fs = friendsAndTransitionStringsFor(st.prefs.language)
            repo.sendFriendRequest(currentPublicProfile(), target)
                .onSuccess {
                    metaState.value = metaState.value.copy(
                        lookedUpPeer = null,
                        lookupNotFound = false,
                        statusBanner = fs.friendRequestSentMsg,
                    )
                    refreshSocialState()
                }
                .onFailure { err ->
                    val localized = when (err.message) {
                        SocialValidationError.SELF_ACTION.name -> fs.selfLookupError
                        SocialValidationError.BLOCKED.name -> fs.friendRequestBlockedMsg
                        SocialValidationError.ALREADY_FRIENDS.name -> fs.alreadyFriendsLabel
                        SocialValidationError.PENDING_OUTGOING.name,
                        SocialValidationError.PENDING_INCOMING.name -> fs.friendRequestDuplicateMsg
                        SocialValidationError.RATE_LIMITED.name -> fs.friendRequestRateLimitMsg
                        else -> fs.networkRetryHint
                    }
                    metaState.value = metaState.value.copy(statusBanner = localized)
                }
        }
    }

    fun respondFriendRequest(req: FriendRequestDoc, accept: Boolean) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            val fs = friendsAndTransitionStringsFor(uiState.value.prefs.language)
            repo.respondFriendRequest(req, accept)
                .onSuccess {
                    metaState.value = metaState.value.copy(
                        statusBanner = if (accept) fs.friendRequestAcceptedMsg else fs.friendRequestRejectedMsg,
                    )
                    refreshSocialState()
                }
                .onFailure {
                    metaState.value = metaState.value.copy(statusBanner = fs.networkRetryHint)
                }
        }
    }

    fun cancelFriendRequest(reqId: String) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            val fs = friendsAndTransitionStringsFor(uiState.value.prefs.language)
            repo.cancelFriendRequest(reqId)
                .onSuccess {
                    metaState.value = metaState.value.copy(statusBanner = fs.friendRequestCancelledMsg)
                    refreshSocialState()
                }
                .onFailure {
                    metaState.value = metaState.value.copy(statusBanner = fs.networkRetryHint)
                }
        }
    }

    fun unfriend(friendUid: String) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            val fs = friendsAndTransitionStringsFor(uiState.value.prefs.language)
            repo.unfriend(friendUid)
                .onSuccess {
                    metaState.value = metaState.value.copy(statusBanner = fs.friendRemovedMsg)
                    refreshSocialState()
                }
                .onFailure {
                    metaState.value = metaState.value.copy(statusBanner = fs.networkRetryHint)
                }
        }
    }

    fun blockUser(targetUid: String) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            val fs = friendsAndTransitionStringsFor(uiState.value.prefs.language)
            repo.blockUser(targetUid)
                .onSuccess {
                    metaState.value = metaState.value.copy(
                        lookedUpPeer = null,
                        lookupNotFound = false,
                        statusBanner = fs.userBlockedMsg,
                    )
                    refreshSocialState()
                }
                .onFailure {
                    metaState.value = metaState.value.copy(statusBanner = fs.networkRetryHint)
                }
        }
    }

    fun unblockUser(targetUid: String) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            val fs = friendsAndTransitionStringsFor(uiState.value.prefs.language)
            repo.unblockUser(targetUid)
                .onSuccess {
                    metaState.value = metaState.value.copy(statusBanner = fs.userUnblockedMsg)
                    refreshSocialState()
                }
                .onFailure {
                    metaState.value = metaState.value.copy(statusBanner = fs.networkRetryHint)
                }
        }
    }

    fun setMonitoringEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val st = uiState.value
            prefsRepo.setMonitoringEnabled(enabled)
            val repo = socialRepo
            if (repo != null && st.currentUser != null) {
                if (!enabled) {
                    repo.disableMonitoringAndRevokeAll()
                } else {
                    repo.ensureHisabIdAndProfile(
                        displayName = st.effectiveDisplayName,
                        photoDataUri = st.prefs.customAvatarDataUri,
                        monitoringEnabled = true,
                        localCachedId = st.prefs.hisabId,
                    )
                    val curBudgetSummary = if (st.budgets.isEmpty()) {
                        "No active budgets shared"
                    } else {
                        "${st.budgets.size} budget(s) tracked"
                    }
                    val curPeriodSummary = "Period ${st.activePeriodWindow.monthKey}: ${st.monthlyReports.firstOrNull()?.transactionCount ?: 0} entries"
                    repo.publishScopedSharedSummary(
                        groupsSummary = "Shared groups summary active",
                        budgetsSummary = curBudgetSummary,
                        periodSummary = curPeriodSummary,
                    )
                }
                refreshSocialState()
            }
            metaState.value = metaState.value.copy(statusBanner = st.strings.monitoringStatusUpdated)
        }
    }

    fun sendMonitoringRequest(target: PublicProfileDoc, scopes: List<String>) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            repo.sendMonitoringRequest(currentPublicProfile(), target, scopes)
                .onSuccess { refreshSocialState() }
                .onFailure { err ->
                    metaState.value = metaState.value.copy(statusBanner = err.localizedMessage ?: uiState.value.strings.failedRetryLabel)
                }
        }
    }

    fun approveMonitoringRequest(req: MonitoringRequestDoc, scopes: List<String>) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            repo.approveMonitoringRequest(req, scopes)
                .onSuccess {
                    metaState.value = metaState.value.copy(statusBanner = uiState.value.strings.monitoringStatusUpdated)
                    refreshSocialState()
                }
        }
    }

    fun rejectMonitoringRequest(req: MonitoringRequestDoc) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            repo.rejectMonitoringRequest(req)
            refreshSocialState()
        }
    }

    fun updateGrantScopes(grant: MonitoringGrantDoc, scopes: List<String>) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            repo.updateGrantScopes(grant, scopes)
            metaState.value = metaState.value.copy(statusBanner = uiState.value.strings.monitoringStatusUpdated)
            refreshSocialState()
        }
    }

    fun revokeGrant(grant: MonitoringGrantDoc) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            repo.revokeGrant(grant)
            metaState.value = metaState.value.copy(statusBanner = uiState.value.strings.monitoringStatusUpdated)
            refreshSocialState()
        }
    }

    fun openPermittedSharedView(grant: MonitoringGrantDoc) {
        val repo = socialRepo ?: return
        viewModelScope.launch {
            repo.fetchPermittedSharedView(grant)
                .onSuccess { snap ->
                    metaState.value = metaState.value.copy(activeSharedView = snap)
                    refreshSocialState()
                }
                .onFailure { err ->
                    metaState.value = metaState.value.copy(statusBanner = err.localizedMessage ?: uiState.value.strings.failedRetryLabel)
                }
        }
    }

    fun closePermittedSharedView() {
        metaState.value = metaState.value.copy(activeSharedView = null)
    }

    fun setNotificationsConfig(bills: Boolean, budgets: Boolean, social: Boolean) {
        viewModelScope.launch {
            prefsRepo.setNotificationsConfig(bills, budgets, social)
            rescheduleReminders()
            metaState.value = metaState.value.copy(statusBanner = uiState.value.strings.notificationsConfigSaved)
        }
    }

    fun saveFullNotificationPreferences(
        dailyEnabled: Boolean,
        dailyHour: Int,
        dailyMinute: Int,
        dailyFrequency: String,
        bills: Boolean,
        debts: Boolean,
        goals: Boolean,
        budgets: Boolean,
        monthlySummary: Boolean,
        friendReminders: Boolean,
        social: Boolean,
        quietEnabled: Boolean,
        quietStartHour: Int,
        quietEndHour: Int,
    ) {
        viewModelScope.launch {
            prefsRepo.setFullNotificationPreferences(
                dailyEnabled = dailyEnabled,
                dailyHour = dailyHour,
                dailyMinute = dailyMinute,
                dailyFrequency = dailyFrequency,
                bills = bills,
                debts = debts,
                goals = goals,
                budgets = budgets,
                monthlySummary = monthlySummary,
                friendReminders = friendReminders,
                social = social,
                quietEnabled = quietEnabled,
                quietStartHour = quietStartHour,
                quietEndHour = quietEndHour,
            )
            val updated = prefsRepo.preferences.first()
            appContext?.let { ctx ->
                HisabNotificationChannels.ensureCreated(ctx, updated.language == AppLanguage.BN)
                ReminderScheduler.scheduleAll(ctx, updated)
            }
            metaState.value = metaState.value.copy(statusBanner = uiState.value.strings.notificationsConfigSaved)
        }
    }

    fun markNotifPermissionRationaleShown() {
        viewModelScope.launch { prefsRepo.markNotifPermissionRationaleShown() }
    }

    fun rescheduleReminders(enqueueImmediate: Boolean = false) {
        val ctx = appContext ?: return
        viewModelScope.launch {
            val prefs = prefsRepo.preferences.first()
            HisabNotificationChannels.ensureCreated(ctx, prefs.language == AppLanguage.BN)
            ReminderScheduler.scheduleAll(ctx, prefs)
            if (enqueueImmediate) {
                ReminderScheduler.enqueueImmediateCheck(ctx, includeDailyEntry = false)
            }
        }
    }

    fun sendTestNotification() {
        val ctx = appContext ?: return
        viewModelScope.launch {
            val st = uiState.value
            val prefs = prefsRepo.preferences.first()
            val posted = HisabNotifier.sendTestNotification(ctx, prefs)
            metaState.value = metaState.value.copy(
                statusBanner = if (posted) st.strings.testNotificationSentMsg else st.strings.testNotificationDeniedMsg
            )
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch { repository.deleteNotification(id) }
    }

    fun clearAllNotifications() {
        viewModelScope.launch { repository.clearAllNotifications() }
    }

    fun muteSender(senderUid: String, displayName: String) {
        if (senderUid.isBlank()) return
        viewModelScope.launch {
            val st = uiState.value
            repository.muteFriend(senderUid, displayName)
            val myUid = metaState.value.user?.uid
            if (!myUid.isNullOrBlank()) {
                friendReminderRepo?.setSenderMutedOnCloud(myUid, senderUid, true)
            }
            metaState.value = metaState.value.copy(statusBanner = st.strings.senderMutedMsg)
        }
    }

    fun unmuteSender(senderUid: String) {
        if (senderUid.isBlank()) return
        viewModelScope.launch {
            val st = uiState.value
            repository.unmuteFriend(senderUid)
            val myUid = metaState.value.user?.uid
            if (!myUid.isNullOrBlank()) {
                friendReminderRepo?.setSenderMutedOnCloud(myUid, senderUid, false)
            }
            metaState.value = metaState.value.copy(statusBanner = st.strings.senderUnmutedMsg)
        }
    }

    fun recordCompanionShown(messageId: String, topicName: String) {
        if (messageId.isBlank() || topicName.isBlank()) return
        viewModelScope.launch {
            val map = CompanionEngine.parseHistory(uiState.value.prefs.companionHistoryJson).toMutableMap()
            map[topicName] = CompanionEngine.HistoryEntry(messageId, System.currentTimeMillis())
            prefsRepo.saveCompanionHistoryJson(CompanionEngine.serializeHistory(map))
        }
    }

    fun syncFcmTokenIfSignedIn() {
        val uid = metaState.value.user?.uid ?: return
        val repo = friendReminderRepo ?: return
        viewModelScope.launch {
            runCatching {
                val token = FirebaseMessaging.getInstance().token.await()
                if (!token.isNullOrBlank()) {
                    repo.registerFcmToken(uid, token)
                }
            }
        }
    }

    fun syncIncomingFriendReminders() {
        val uid = metaState.value.user?.uid ?: return
        val repo = friendReminderRepo ?: return
        viewModelScope.launch {
            val mutedSet = uiState.value.mutedFriends.map { it.senderUid }.toSet()
            val blockedSet = uiState.value.socialState.blockedUsers.map { it.blockedUid }.toSet()
            val docs = repo.fetchIncomingReminders(uid).getOrNull() ?: return@launch
            for (doc in docs) {
                if (doc.fromUid in mutedSet || doc.fromUid in blockedSet) continue
                val entity = NotificationItemEntity(
                    id = "nf_${doc.id}",
                    category = NotificationConstants.CAT_FRIEND_REMINDER,
                    title = doc.title.ifBlank { doc.fromName },
                    body = doc.messageText,
                    deepLinkRoute = doc.deepLinkRoute.ifBlank { NotificationConstants.ROUTE_SPLITTER_GROUPS },
                    deepLinkEntityId = doc.refEntityId,
                    senderUid = doc.fromUid,
                    senderName = doc.fromName,
                    isRead = doc.status != "SENT",
                    dedupeKey = "frem_${doc.id}",
                    createdAtMillis = doc.createdAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                )
                repository.insertNotification(entity)
            }
        }
    }

    fun sendFriendReminder(
        targetUid: String?,
        targetName: String,
        contextType: String,
        refEntityId: String,
        presetId: String,
        messageText: String,
        deepLinkRoute: String,
        onComplete: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        viewModelScope.launch {
            val st = uiState.value
            val s = st.strings
            val myUid = metaState.value.user?.uid
            val now = System.currentTimeMillis()
            val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
            val cooldownKey = "$targetUid:$contextType:$refEntityId"
            val existingCooldowns = FriendReminderRules.parseCooldowns(prefsRepo.friendReminderCooldownsJson.first())
            val isMutedByMe = targetUid != null && st.mutedFriends.any { it.senderUid == targetUid }
            val isBlocked = targetUid != null && st.socialState.blockedUsers.any { it.blockedUid == targetUid }
            val validation = FriendReminderRules.validateSend(
                senderUid = myUid,
                targetUid = targetUid,
                messageText = messageText,
                blockedEitherWay = isBlocked,
                isMutedByMe = isMutedByMe,
                cooldownKey = cooldownKey,
                cooldowns = existingCooldowns,
                dayKey = dayKey,
                savedDayKey = st.prefs.friendReminderDayKey,
                savedDailyCount = st.prefs.friendReminderDailyCount,
                nowMillis = now,
            )
            if (validation != FriendReminderError.NONE) {
                val msg = when (validation) {
                    FriendReminderError.NOT_SIGNED_IN -> s.reminderSignInRequired
                    FriendReminderError.NO_TARGET_UID -> s.reminderLinkAccountHint
                    FriendReminderError.COOLDOWN_ACTIVE -> s.reminderCooldownError
                    FriendReminderError.DAILY_LIMIT_REACHED -> s.reminderDailyLimitError
                    FriendReminderError.BLOCKED, FriendReminderError.SELF_TARGET, FriendReminderError.MUTED -> s.reminderBlockedError
                    FriendReminderError.EMPTY_MESSAGE -> s.invalidAmount
                    FriendReminderError.NONE -> ""
                }
                metaState.value = metaState.value.copy(statusBanner = msg)
                onComplete(false, msg)
                return@launch
            }
            val repo = friendReminderRepo
            if (repo == null) {
                val msg = s.failedRetryLabel
                onComplete(false, msg)
                return@launch
            }
            val title = if (st.prefs.language == AppLanguage.BN) {
                "${st.effectiveDisplayName} একটি ভদ্র রিমাইন্ডার পাঠিয়েছেন"
            } else {
                "Friendly reminder from ${st.effectiveDisplayName}"
            }
            repo.sendFriendReminder(
                fromName = st.effectiveDisplayName,
                toUid = targetUid!!,
                contextType = contextType,
                refEntityId = refEntityId,
                presetId = presetId,
                title = title,
                messageText = messageText,
                deepLinkRoute = deepLinkRoute,
            ).onSuccess {
                val newCooldowns = existingCooldowns.toMutableMap().apply { put(cooldownKey, now) }
                val newCount = if (st.prefs.friendReminderDayKey == dayKey) st.prefs.friendReminderDailyCount + 1 else 1
                prefsRepo.recordFriendReminderSent(
                    dayKey = dayKey,
                    countForDay = newCount,
                    cooldownsJson = FriendReminderRules.serializeCooldowns(newCooldowns),
                )
                metaState.value = metaState.value.copy(statusBanner = s.reminderSentSuccess)
                onComplete(true, s.reminderSentSuccess)
            }.onFailure {
                val msg = s.reminderBlockedError
                metaState.value = metaState.value.copy(statusBanner = msg)
                onComplete(false, msg)
            }
        }
    }

    private var cloudSyncJob: Job? = null

    fun triggerCloudSync() {
        if (cloudSyncJob?.isActive == true) return
        val state = uiState.value
        val user = metaState.value.user ?: return
        cloudSyncJob = viewModelScope.launch {
            metaState.value = metaState.value.copy(isSyncing = true, syncError = null)
            cloudSync.fetchAppearancePreferences().getOrNull()?.let { remote ->
                prefsRepo.mergeCloudAppearance(
                    remoteAppliedThemeId = remote.appliedThemeId,
                    remoteUnlockedThemes = remote.unlockedThemeIds,
                    remoteSelectedFontId = remote.selectedFontId,
                    remoteUnlockedFonts = remote.unlockedFontIds,
                )
                prefsRepo.mergeCloudExperienceProfile(
                    remoteProfileKey = remote.experienceProfile,
                    remoteUpdatedAtMillis = remote.experienceProfileUpdatedAt,
                )
            }
            val latestPrefs = uiState.value.prefs
            val res = repository.syncAllToCloud(latestPrefs, user.displayName)
            val err = if (res.isFailure) {
                res.exceptionOrNull()?.localizedMessage ?: state.strings.syncErrorBody
            } else null
            val msg = if (res.isSuccess) {
                state.strings.migrateGuestSuccess
            } else {
                state.strings.syncErrorTitle
            }
            metaState.value = metaState.value.copy(
                isSyncing = false,
                syncError = err,
                statusBanner = msg,
            )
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
            metaState.value = metaState.value.copy(statusBanner = uiState.value.strings.dataCleared)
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
    fun setBudgetCycleStartDay(day: Int) = viewModelScope.launch { prefsRepo.setBudgetCycleStartDay(day) }
    fun toggleFavoriteId(id: String) = viewModelScope.launch { prefsRepo.toggleFavoriteId(id) }

    fun analyzeBudgetsWithAi() {
        val current = uiState.value
        val analysis = current.deterministicBudgetAnalysis ?: return
        if (current.budgets.isEmpty()) return
        viewModelScope.launch {
            metaState.value = metaState.value.copy(budgetAiState = BudgetAiUiState.Loading)
            try {
                val advice = BudgetAiAssistant.analyze(
                    analysis = analysis,
                    currencyCode = current.prefs.defaultCurrency,
                    language = current.prefs.language,
                    useBanglaDigits = current.prefs.useBanglaDigits,
                    onStreamProgress = { chars ->
                        metaState.value = metaState.value.copy(
                            budgetAiState = BudgetAiUiState.Streaming(chars)
                        )
                    },
                )
                metaState.value = metaState.value.copy(
                    budgetAiState = BudgetAiUiState.Success(advice, System.currentTimeMillis())
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HisabViewModel", "Budget AI analysis failed [${e.javaClass.simpleName}]", e)
                val isBn = current.prefs.language == AppLanguage.BN
                metaState.value = metaState.value.copy(
                    budgetAiState = BudgetAiUiState.Error(
                        HisabAiAgent.classifyAiErrorMessage(
                            error = e,
                            isBn = isBn,
                            fallback = e.localizedMessage?.takeIf { it.isNotBlank() }
                                ?: "Unable to analyze budgets right now.",
                        )
                    )
                )
            }
        }
    }

    // ---- Hisab AI Agent (Conversational Finance & Confirmation-Gated Actions) ----

    private var aiAgentJob: kotlinx.coroutines.Job? = null

    private fun buildAiSnapshot(current: HisabUiState): AiFinancialSnapshot = AiFinancialSnapshot(
        currencyCode = current.prefs.defaultCurrency,
        language = current.prefs.language,
        useBanglaDigits = current.prefs.useBanglaDigits,
        liquidBalanceMinor = current.liquidBalanceMinor,
        monthIncomeMinor = current.monthIncomeMinor,
        monthExpenseMinor = current.monthExpenseMinor,
        prevMonthExpenseMinor = current.prevMonthExpenseMinor,
        accounts = current.accounts,
        categories = current.categories,
        budgets = current.budgets,
        budgetSpentMap = current.budgetSpentMap,
        goals = current.goals,
        bills = current.bills,
        debts = current.debts,
        recentTransactions = current.transactions,
        budgetAnalysis = current.deterministicBudgetAnalysis,
        nowMillis = current.clockNowMillis,
        timeZone = TimeZone.getTimeZone(current.timeZoneId),
    )

    private var activeAiRequestId: Long = 0L

    fun sendAiAgentMessage(rawText: String, fromVoice: Boolean = false) {
        val clean = rawText.trim()
        if (clean.isEmpty()) return
        val priorState = metaState.value.aiAgentState
        // Guard against duplicate taps or overlapping identical submissions while in flight.
        if (priorState.isProcessing) {
            val lastUser = priorState.messages.lastOrNull { it.role == AiRole.USER }
            if (lastUser != null && lastUser.text.equals(clean, ignoreCase = false)) {
                return
            }
        }
        val userMsg = AiChatMessage(
            id = "ai_u_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            role = AiRole.USER,
            text = clean,
            fromVoice = fromVoice,
        )
        val priorHistory = priorState.messages
        metaState.value = metaState.value.copy(
            aiAgentState = priorState.copy(
                messages = priorHistory + userMsg,
                isProcessing = true,
                streamingChars = 0,
                lastError = null,
            )
        )
        launchAiAgentRequest(clean = clean, priorHistory = priorHistory)
    }

    fun retryAiAgentMessage(messageId: String) {
        val curAi = metaState.value.aiAgentState
        if (curAi.isProcessing) return
        val errIdx = curAi.messages.indexOfFirst { it.id == messageId && it.role == AiRole.ERROR }
        if (errIdx < 0) return
        val errMsg = curAi.messages[errIdx]
        val query = errMsg.retryQuery?.trim().orEmpty()
        if (query.isEmpty()) return
        // Remove the error card WITHOUT duplicating the already-visible user message bubble.
        val withoutError = curAi.messages.filterNot { it.id == messageId }
        val matchingUserIdx = withoutError.indexOfLast { it.role == AiRole.USER && it.text == query }
        val priorHistory = if (matchingUserIdx >= 0) withoutError.take(matchingUserIdx) else withoutError
        val updatedMessages = if (matchingUserIdx >= 0) {
            withoutError
        } else {
            // Only re-add if the user bubble was somehow missing (e.g., cleared/trimmed).
            withoutError + AiChatMessage(
                id = "ai_u_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                role = AiRole.USER,
                text = query,
                fromVoice = errMsg.fromVoice,
            )
        }
        metaState.value = metaState.value.copy(
            aiAgentState = curAi.copy(
                messages = updatedMessages,
                isProcessing = true,
                streamingChars = 0,
                lastError = null,
            )
        )
        launchAiAgentRequest(clean = query, priorHistory = priorHistory)
    }

    private fun launchAiAgentRequest(clean: String, priorHistory: List<AiChatMessage>) {
        val requestId = ++activeAiRequestId
        aiAgentJob?.cancel()
        aiAgentJob = viewModelScope.launch {
            val current = uiState.value
            val aiStrings = aiAgentStringsFor(current.prefs.language)
            val isBn = current.prefs.language == AppLanguage.BN
            try {
                val snapshot = buildAiSnapshot(current)
                val parsed = HisabAiAgent.sendMessage(
                    userMessage = clean,
                    history = priorHistory,
                    snapshot = snapshot,
                    onStreamProgress = { chars ->
                        if (requestId == activeAiRequestId) {
                            val curAi = metaState.value.aiAgentState
                            metaState.value = metaState.value.copy(
                                aiAgentState = curAi.copy(streamingChars = chars)
                            )
                        }
                    },
                )
                if (requestId != activeAiRequestId) return@launch
                val assistantMsg = AiChatMessage(
                    id = "ai_a_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                    role = AiRole.ASSISTANT,
                    text = parsed.replyText,
                    intent = parsed.intent,
                    isFactGrounded = parsed.isFactGrounded,
                    isSuggestion = parsed.isSuggestion,
                    needsClarification = parsed.needsClarification,
                    highlights = parsed.highlights,
                    categorySummary = parsed.categorySummary,
                    pendingAction = parsed.proposedAction?.let { AiPendingActionCard(action = it) },
                    modelUsed = parsed.modelUsed,
                )
                val curAi = metaState.value.aiAgentState
                metaState.value = metaState.value.copy(
                    aiAgentState = curAi.copy(
                        messages = curAi.messages + assistantMsg,
                        isProcessing = false,
                        streamingChars = 0,
                        lastError = null,
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId != activeAiRequestId) return@launch
                Log.e("HisabViewModel", "Hisab AI Agent call failed [${e.javaClass.simpleName}]", e)
                val errorText = HisabAiAgent.classifyAiErrorMessage(
                    error = e,
                    isBn = isBn,
                    fallback = e.localizedMessage?.takeIf { it.isNotBlank() } ?: aiStrings.errorGeneric,
                )
                val errorMsg = AiChatMessage(
                    id = "ai_e_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                    role = AiRole.ERROR,
                    text = errorText,
                    retryQuery = clean,
                )
                val curAi = metaState.value.aiAgentState
                metaState.value = metaState.value.copy(
                    aiAgentState = curAi.copy(
                        messages = curAi.messages + errorMsg,
                        isProcessing = false,
                        streamingChars = 0,
                        lastError = errorText,
                    )
                )
            }
        }
    }

    private val inFlightUndoIds = mutableSetOf<String>()

    fun confirmAiAction(messageId: String) {
        val curAi = metaState.value.aiAgentState
        val targetMsg = curAi.messages.firstOrNull { it.id == messageId } ?: return
        val card = targetMsg.pendingAction ?: return
        if (card.status != AiActionStatus.PENDING && card.status != AiActionStatus.FAILED) return

        updateAiActionCard(messageId) { it.copy(status = AiActionStatus.SAVING, errorMessage = null) }

        viewModelScope.launch {
            val aiStrings = aiAgentStringsFor(uiState.value.prefs.language)
            val reportingCurrency = uiState.value.prefs.defaultCurrency
            val activeAccounts = uiState.value.accounts.filter { !it.archived }.associateBy { it.id }
            try {
                val undo: AiUndoRecord = when (val act = card.action) {
                    is AiProposedAction.CreateTransaction -> {
                        require(act.amountMinor > 0L) { "Amount must be greater than zero." }
                        require(act.accountId in activeAccounts) { "Selected account is unavailable." }
                        if (act.txType == "TRANSFER") {
                            require(!act.toAccountId.isNullOrBlank() && act.toAccountId in activeAccounts && act.toAccountId != act.accountId) {
                                "Please pick a different valid destination account for a transfer."
                            }
                        }
                        val tx = TransactionEntity(
                            id = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                            txType = act.txType,
                            amountMinor = act.amountMinor,
                            originalCurrency = act.currency,
                            reportingAmountMinor = act.amountMinor,
                            reportingCurrency = reportingCurrency,
                            exchangeRate = "1.00",
                            categoryId = if (act.txType == "TRANSFER") null else act.categoryId,
                            accountId = act.accountId,
                            toAccountId = if (act.txType == "TRANSFER") act.toAccountId else null,
                            txTimestampMillis = act.timestampMillis,
                            description = act.description,
                            merchant = act.description,
                            notes = act.notes,
                        )
                        repository.saveTransaction(tx)
                        prefsRepo.rememberLastEntryDefaults(tx.accountId, tx.categoryId)
                        prefsRepo.ensureFirstTrackingDateInitialized(tx.txTimestampMillis)
                        AiUndoRecord.DeleteCreatedTx(tx)
                    }

                    is AiProposedAction.EditTransaction -> {
                        require(act.amountMinor > 0L) { "Amount must be greater than zero." }
                        require(act.accountId in activeAccounts) { "Selected account is unavailable." }
                        if (act.txType == "TRANSFER") {
                            require(!act.toAccountId.isNullOrBlank() && act.toAccountId in activeAccounts && act.toAccountId != act.accountId) {
                                "Please pick a different valid destination account for a transfer."
                            }
                        }
                        val existing = uiState.value.transactions.firstOrNull { it.id == act.targetTxId }
                            ?: throw IllegalStateException("Original transaction no longer exists.")
                        val updated = existing.copy(
                            txType = act.txType,
                            amountMinor = act.amountMinor,
                            reportingAmountMinor = act.amountMinor,
                            categoryId = if (act.txType == "TRANSFER") null else act.categoryId,
                            accountId = act.accountId,
                            toAccountId = if (act.txType == "TRANSFER") act.toAccountId else existing.toAccountId.takeIf { act.txType == "TRANSFER" },
                            txTimestampMillis = act.timestampMillis,
                            description = act.description,
                            notes = act.notes,
                            updatedAtMillis = System.currentTimeMillis(),
                            syncState = "PENDING",
                        )
                        repository.saveTransaction(updated)
                        AiUndoRecord.RestoreEditedTx(existing)
                    }

                    is AiProposedAction.CreateBudget -> {
                        val budget = BudgetEntity(
                            id = "bud_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                            name = act.name,
                            categoryId = act.categoryId,
                            period = act.period,
                            limitMinor = act.amountMinor,
                            notes = act.notes,
                        )
                        repository.saveBudget(budget)
                        AiUndoRecord.DeleteCreatedBudget(budget.id)
                    }

                    is AiProposedAction.AdjustBudget -> {
                        val existing = uiState.value.budgets.firstOrNull { it.id == act.targetBudgetId }
                            ?: throw IllegalStateException("Original budget no longer exists.")
                        val updated = existing.copy(
                            name = act.name,
                            limitMinor = act.newLimitMinor,
                            period = act.period,
                            categoryId = act.categoryId,
                            updatedAtMillis = System.currentTimeMillis(),
                        )
                        repository.saveBudget(updated)
                        AiUndoRecord.RestoreEditedBudget(existing)
                    }

                    is AiProposedAction.CreateGoal -> {
                        val goal = SavingsGoalEntity(
                            id = "goal_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                            title = act.title,
                            targetMinor = act.targetMinor,
                            savedMinor = act.savedMinor,
                            currency = act.currency,
                            targetDateMillis = act.targetDateMillis,
                            categoryLabel = act.categoryLabel,
                            completed = act.savedMinor >= act.targetMinor,
                        )
                        repository.saveGoal(goal)
                        AiUndoRecord.DeleteCreatedGoal(goal.id)
                    }

                    is AiProposedAction.CreateBill -> {
                        val bill = RecurringBillEntity(
                            id = "bill_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                            title = act.title,
                            amountMinor = act.amountMinor,
                            currency = act.currency,
                            accountId = act.accountId,
                            categoryId = act.categoryId,
                            schedule = act.schedule,
                            billType = act.billType,
                            nextDueMillis = act.nextDueMillis,
                            active = true,
                        )
                        repository.saveBill(bill)
                        AiUndoRecord.DeleteCreatedBill(bill.id)
                    }
                }
                updateAiActionCard(messageId) {
                    it.copy(status = AiActionStatus.SAVED, errorMessage = null, undoRecord = undo)
                }
                metaState.value = metaState.value.copy(statusBanner = aiStrings.actionSavedStatus)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HisabViewModel", "Failed to save AI-proposed action", e)
                updateAiActionCard(messageId) {
                    it.copy(
                        status = AiActionStatus.FAILED,
                        errorMessage = e.localizedMessage ?: aiStrings.actionFailedStatus,
                    )
                }
            }
        }
    }

    fun cancelAiAction(messageId: String) {
        updateAiActionCard(messageId) { it.copy(status = AiActionStatus.CANCELLED, errorMessage = null) }
    }

    fun undoAiAction(messageId: String) {
        val curAi = metaState.value.aiAgentState
        val card = curAi.messages.firstOrNull { it.id == messageId }?.pendingAction ?: return
        val undo = card.undoRecord ?: return
        if (card.status != AiActionStatus.SAVED) return
        if (!inFlightUndoIds.add(messageId)) return

        viewModelScope.launch {
            val aiStrings = aiAgentStringsFor(uiState.value.prefs.language)
            try {
                when (undo) {
                    is AiUndoRecord.DeleteCreatedTx -> repository.deleteTransaction(undo.tx)
                    is AiUndoRecord.RestoreEditedTx -> repository.saveTransaction(undo.previous)
                    is AiUndoRecord.DeleteCreatedBudget -> repository.deleteBudget(undo.budgetId)
                    is AiUndoRecord.RestoreEditedBudget -> repository.saveBudget(undo.previous)
                    is AiUndoRecord.DeleteCreatedGoal -> repository.deleteGoal(undo.goalId)
                    is AiUndoRecord.DeleteCreatedBill -> repository.deleteBill(undo.billId)
                }
                updateAiActionCard(messageId) { it.copy(status = AiActionStatus.UNDONE, undoRecord = null) }
                metaState.value = metaState.value.copy(statusBanner = aiStrings.actionUndoneStatus)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HisabViewModel", "Failed to undo AI action", e)
                updateAiActionCard(messageId) {
                    it.copy(errorMessage = e.localizedMessage ?: aiStrings.actionFailedStatus)
                }
            } finally {
                inFlightUndoIds.remove(messageId)
            }
        }
    }

    fun clearAiConversation() {
        activeAiRequestId++
        aiAgentJob?.cancel()
        metaState.value = metaState.value.copy(aiAgentState = AiAgentSessionState())
    }

    private fun updateAiActionCard(
        messageId: String,
        transform: (AiPendingActionCard) -> AiPendingActionCard,
    ) {
        val curAi = metaState.value.aiAgentState
        val nextMsgs = curAi.messages.map { msg ->
            if (msg.id == messageId && msg.pendingAction != null) {
                msg.copy(pendingAction = transform(msg.pendingAction))
            } else {
                msg
            }
        }
        metaState.value = metaState.value.copy(aiAgentState = curAi.copy(messages = nextMsgs))
    }

    @Volatile
    private var lastProfileSwitchAtMillis: Long = 0L

    fun setExperienceProfile(profile: ExperienceProfile, triggerAnimation: Boolean = true) {
        val now = System.currentTimeMillis()
        val prev = uiState.value.prefs.experienceProfile
        // Debounce rapid duplicate taps or bursts that could overlap the 2s experience transition
        if (triggerAnimation && now - lastProfileSwitchAtMillis < 350L && profile == prev) {
            return
        }
        val shouldAnimate = triggerAnimation && prev != profile && (now - lastProfileSwitchAtMillis >= 350L || lastProfileSwitchAtMillis == 0L)
        lastProfileSwitchAtMillis = now
        viewModelScope.launch {
            // Persist selected profile FIRST so destination dashboard state is durable before transition reveal
            prefsRepo.setExperienceProfile(profile, updatedAtMillis = now)
            val cfg = ExperienceProfileCatalog.configFor(profile)
            val curMeta = metaState.value
            metaState.value = curMeta.copy(
                previousExperienceProfile = if (prev != profile) prev else curMeta.previousExperienceProfile,
                profileSwitchNonce = if (shouldAnimate) curMeta.profileSwitchNonce + 1 else curMeta.profileSwitchNonce,
                statusBanner = cfg.switchDoneMessage(uiState.value.strings),
            )
            // Safely sync preference update when signed in without touching any financial records
            val user = metaState.value.user
            if (user != null) {
                runCatching {
                    cloudSync.syncProfile(
                        uiState.value.prefs.copy(
                            experienceProfile = profile,
                            experienceProfileUpdatedAt = now,
                        ),
                        user.displayName,
                    )
                }
            }
        }
    }

    fun saveOnboardingAnswers(
        answers: com.zakiahasan.hisab.core.OnboardingAnswers,
        recommended: ExperienceProfile = com.zakiahasan.hisab.core.ProfileRecommendationEngine.recommend(answers).profile,
    ) {
        viewModelScope.launch {
            prefsRepo.saveOnboardingAnswers(answers, recommended)
        }
    }

    fun saveOnboardingNotificationPref(pref: com.zakiahasan.hisab.core.ReminderPreferenceOption) {
        viewModelScope.launch {
            prefsRepo.saveOnboardingNotificationPref(pref)
        }
    }

    fun recordOsNotificationPermission(granted: Boolean) {
        viewModelScope.launch {
            prefsRepo.recordOsNotificationPermission(granted)
        }
    }

    @Volatile
    private var prepJob: kotlinx.coroutines.Job? = null

    /**
     * Executes honest, idempotent workspace & profile preparation during the cinematic
     * profile loading screen. Emits real monotonic progress tied to DataStore preferences,
     * Room default categories/wallets seeding, reminder channel preparation, and projection sync.
     * Never resets user financial data or triggers duplicate seeding on resume.
     */
    fun prepareOnboardingExperience(
        profile: ExperienceProfile,
        answers: com.zakiahasan.hisab.core.OnboardingAnswers,
    ) {
        val currentPrep = metaState.value.profileInitState
        if ((currentPrep.isRunning || currentPrep.isComplete) && currentPrep.activeProfile == profile) {
            return
        }
        prepJob?.cancel()
        prepJob = viewModelScope.launch {
            try {
                metaState.value = metaState.value.copy(
                    profileInitState = ProfileInitProgressState(
                        isRunning = true,
                        progress = 0.22f,
                        stageIndex = 0,
                        activeProfile = profile,
                        isComplete = false,
                    ),
                )
                val rec = com.zakiahasan.hisab.core.ProfileRecommendationEngine.recommend(answers).profile
                prefsRepo.saveOnboardingAnswers(answers, rec)
                prefsRepo.setExperienceProfile(profile)

                metaState.value = metaState.value.copy(
                    profileInitState = ProfileInitProgressState(
                        isRunning = true,
                        progress = 0.56f,
                        stageIndex = 1,
                        activeProfile = profile,
                        isComplete = false,
                    ),
                )
                val cur = uiState.value
                repository.ensureSeeded(cur.prefs.defaultCurrency, "CASH", cur.strings)
                prefsRepo.ensureFirstTrackingDateInitialized(System.currentTimeMillis())

                metaState.value = metaState.value.copy(
                    profileInitState = ProfileInitProgressState(
                        isRunning = true,
                        progress = 0.86f,
                        stageIndex = 2,
                        activeProfile = profile,
                        isComplete = false,
                    ),
                )
                appContext?.let { ctx ->
                    HisabNotificationChannels.ensureCreated(ctx, cur.prefs.language == AppLanguage.BN)
                    ReminderScheduler.scheduleAll(ctx, cur.prefs.copy(experienceProfile = profile))
                }
                refreshClock()

                metaState.value = metaState.value.copy(
                    profileInitState = ProfileInitProgressState(
                        isRunning = false,
                        progress = 1f,
                        stageIndex = 3,
                        activeProfile = profile,
                        isComplete = true,
                    ),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("HisabViewModel", "Profile workspace preparation encountered error", e)
                metaState.value = metaState.value.copy(
                    profileInitState = ProfileInitProgressState(
                        isRunning = false,
                        progress = 1f,
                        stageIndex = 3,
                        activeProfile = profile,
                        isComplete = true,
                        errorMessage = e.localizedMessage,
                    ),
                )
            }
        }
    }

    fun toggleProWidgetVisibility(widgetKey: String) {
        viewModelScope.launch {
            prefsRepo.toggleProWidgetVisibility(widgetKey)
        }
    }

    fun resetProWidgetVisibility() {
        viewModelScope.launch {
            prefsRepo.resetProWidgetVisibility()
        }
    }

    fun applyTheme(themeId: HisabThemeId, triggerAnimation: Boolean = true) {
        viewModelScope.launch {
            val applied = prefsRepo.setAppliedTheme(themeId)
            if (applied) {
                val cur = metaState.value
                metaState.value = cur.copy(
                    themeSwitchNonce = if (triggerAnimation) cur.themeSwitchNonce + 1 else cur.themeSwitchNonce,
                    statusBanner = uiState.value.strings.themeAppliedMsg,
                )
            }
        }
    }

    fun applyFont(fontId: HisabFontId) {
        viewModelScope.launch {
            if (prefsRepo.setSelectedFont(fontId)) {
                metaState.value = metaState.value.copy(statusBanner = uiState.value.strings.fontAppliedMsg)
            }
        }
    }

    fun resetAppearance() {
        viewModelScope.launch {
            prefsRepo.resetAppearanceToDefault()
            val cur = metaState.value
            metaState.value = cur.copy(
                themeSwitchNonce = cur.themeSwitchNonce + 1,
                statusBanner = uiState.value.strings.appearanceResetDone,
            )
        }
    }

    fun refreshRewardedAd() {
        rewardedAdController?.initializeAndPreload()
    }

    fun requestRewardUnlock(
        activity: Activity?,
        itemType: RewardItemType,
        itemId: String,
        itemLabel: String,
        applyAfterUnlock: Boolean = true,
    ) {
        val controller = rewardedAdController
        if (controller == null) {
            metaState.value = metaState.value.copy(
                adAvailability = AdAvailabilityStatus.UNAVAILABLE,
                statusBanner = uiState.value.strings.adStatusUnavailable,
            )
            return
        }
        controller.showRewardedAd(activity, itemType, itemId) { eventId, earned, errMsg ->
            viewModelScope.launch {
                val s = uiState.value.strings
                if (!earned) {
                    metaState.value = metaState.value.copy(
                        statusBanner = errMsg ?: s.rewardCancelledMsg,
                    )
                    return@launch
                }
                val source = if (controller.isTestMode) "admob_test" else "admob_live"
                when (prefsRepo.grantRewardUnlock(eventId, itemType, itemId, itemLabel, source)) {
                    is RewardUnlockOutcome.Granted -> {
                        if (applyAfterUnlock) {
                            when (itemType) {
                                RewardItemType.THEME -> {
                                    val themeId = HisabThemeId.fromKey(itemId)
                                    prefsRepo.setAppliedTheme(themeId)
                                    metaState.value = metaState.value.copy(
                                        themeSwitchNonce = metaState.value.themeSwitchNonce + 1,
                                        statusBanner = "$itemLabel · ${s.rewardUnlockedMsg}",
                                    )
                                }
                                RewardItemType.FONT -> {
                                    val fontId = HisabFontId.fromKey(itemId)
                                    prefsRepo.setSelectedFont(fontId)
                                    metaState.value = metaState.value.copy(
                                        statusBanner = "$itemLabel · ${s.rewardUnlockedMsg}",
                                    )
                                }
                            }
                        } else {
                            metaState.value = metaState.value.copy(statusBanner = "$itemLabel · ${s.rewardUnlockedMsg}")
                        }
                    }
                    is RewardUnlockOutcome.DuplicateIgnored -> {
                        metaState.value = metaState.value.copy(statusBanner = s.rewardDuplicateMsg)
                    }
                    else -> {
                        metaState.value = metaState.value.copy(statusBanner = s.rewardCancelledMsg)
                    }
                }
            }
        }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setBiometricLock(enabled)
            metaState.value = metaState.value.copy(pinUnlocked = true)
        }
    }

    @Volatile
    private var onboardingCompletionInFlight = false

    fun completeOnboarding(
        guestMode: Boolean,
        startingAccountType: String,
        profile: ExperienceProfile = ExperienceProfile.PERSONAL,
        answers: com.zakiahasan.hisab.core.OnboardingAnswers? = null,
    ) {
        if (onboardingCompletionInFlight) return
        onboardingCompletionInFlight = true
        viewModelScope.launch {
            try {
                val current = uiState.value
                repository.ensureSeeded(current.prefs.defaultCurrency, startingAccountType, current.strings)
                if (answers != null) {
                    prefsRepo.saveOnboardingAnswers(answers)
                }
                prefsRepo.completeOnboarding(guestMode, profile)
            } finally {
                onboardingCompletionInFlight = false
            }
        }
    }

    fun setPinLock(pin: String) {
        val cleaned = pin.filter { it.isDigit() }
        if (cleaned.length != 4) return
        viewModelScope.launch {
            prefsRepo.setPin(cleaned)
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
        if (pin.length != 4 || !pin.all { it.isDigit() }) return false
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
            prefsRepo.ensureFirstTrackingDateInitialized(tx.txTimestampMillis)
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

    // Shared Expense Groups CRUD with role checks & append-only adjustment logs
    fun createSharedGroup(
        name: String,
        isTwoPerson: Boolean,
        otherMemberNames: List<String>,
        linkedFriendUids: Map<String, Pair<String, String>> = emptyMap(), // name -> (uid, hisabId)
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        viewModelScope.launch {
            val st = uiState.value
            val ownerUid = st.currentUser?.uid ?: ""
            val ownerName = st.effectiveDisplayName
            val ownerKey = if (ownerUid.isNotBlank()) ownerUid else "self"
            val groupId = "grp_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val now = System.currentTimeMillis()
            val ownerMember = SharedGroupMemberEntity(
                id = "mem_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                groupId = groupId,
                memberKey = ownerKey,
                uid = ownerUid.takeIf { it.isNotBlank() },
                displayName = ownerName,
                hisabId = st.socialState.myHisabId.ifBlank { st.prefs.hisabId },
                role = SharedExpenseEngine.ROLE_OWNER,
                joinedAtMillis = now,
            )
            val otherMembers = otherMemberNames
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.equals(ownerName, ignoreCase = true) }
                .distinct()
                .let { if (isTwoPerson) it.take(1) else it }
                .mapIndexed { idx, mName ->
                    val friendMeta = linkedFriendUids[mName]
                    val mKey = SharedExpenseEngine.sanitizeMemberKey(mName, friendMeta?.first)
                    SharedGroupMemberEntity(
                        id = "mem_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                        groupId = groupId,
                        memberKey = mKey,
                        uid = friendMeta?.first?.takeIf { it.isNotBlank() },
                        displayName = mName,
                        hisabId = friendMeta?.second.orEmpty(),
                        role = SharedExpenseEngine.ROLE_MEMBER,
                        joinedAtMillis = now + idx + 1,
                    )
                }
            val group = SharedGroupEntity(
                id = groupId,
                name = cleanName,
                currency = st.prefs.defaultCurrency,
                ownerUid = ownerUid,
                ownerName = ownerName,
                isTwoPerson = isTwoPerson,
                createdAtMillis = now,
                updatedAtMillis = now,
            )
            repository.saveSharedGroup(group, listOf(ownerMember) + otherMembers)
        }
    }

    fun addSharedGroupMember(
        group: SharedGroupEntity,
        displayName: String,
        uid: String? = null,
        hisabId: String = "",
    ) {
        val clean = displayName.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val st = uiState.value
            val existing = st.sharedGroupMembers.filter { it.groupId == group.id }
            val memberKey = SharedExpenseEngine.sanitizeMemberKey(clean, uid)
            if (existing.any { it.memberKey == memberKey }) return@launch
            val member = SharedGroupMemberEntity(
                id = "mem_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                groupId = group.id,
                memberKey = memberKey,
                uid = uid?.takeIf { it.isNotBlank() },
                displayName = clean,
                hisabId = hisabId,
                role = SharedExpenseEngine.ROLE_MEMBER,
                joinedAtMillis = System.currentTimeMillis(),
            )
            val allUids = (existing.mapNotNull { it.uid } + listOfNotNull(uid)).filter { it.isNotBlank() }.distinct()
            repository.saveSharedGroupMember(member, group, allUids)
        }
    }

    fun removeSharedGroupMember(group: SharedGroupEntity, member: SharedGroupMemberEntity) {
        viewModelScope.launch {
            val st = uiState.value
            val s = st.strings
            val members = st.sharedGroupMembers.filter { it.groupId == group.id }
            val expenses = st.sharedGroupExpenses.filter { it.groupId == group.id }
            val settlements = st.sharedGroupSettlements.filter { it.groupId == group.id }
            val adjustments = st.sharedGroupAdjustments.filter { it.groupId == group.id }
            val snap = SharedExpenseEngine.computeGroupSummary(group.id, members, expenses, settlements, adjustments)
            val targetBal = snap.memberSummaries.firstOrNull { it.member.id == member.id }
            val myUid = st.currentUser?.uid ?: ""
            val actorRole = if (group.ownerUid.isBlank() || group.ownerUid == myUid) {
                SharedExpenseEngine.ROLE_OWNER
            } else {
                members.firstOrNull { it.uid == myUid }?.role ?: SharedExpenseEngine.ROLE_MEMBER
            }
            when (SharedExpenseEngine.validateRemoveMember(actorRole, member, targetBal)) {
                com.zakiahasan.hisab.core.MemberRemovalError.NOT_OWNER -> {
                    metaState.value = metaState.value.copy(statusBanner = s.ownerOnlyActionMsg)
                }
                com.zakiahasan.hisab.core.MemberRemovalError.CANNOT_REMOVE_OWNER -> {
                    metaState.value = metaState.value.copy(statusBanner = s.ownerOnlyActionMsg)
                }
                com.zakiahasan.hisab.core.MemberRemovalError.UNSETTLED_BALANCE -> {
                    metaState.value = metaState.value.copy(statusBanner = s.cannotRemoveUnsettledMsg)
                }
                com.zakiahasan.hisab.core.MemberRemovalError.NONE -> {
                    val remainingUids = members.filterNot { it.id == member.id }.mapNotNull { it.uid }.filter { it.isNotBlank() }
                    repository.removeSharedGroupMember(member.id, group, remainingUids)
                    metaState.value = metaState.value.copy(statusBanner = s.memberRemovedMsg)
                }
            }
        }
    }

    fun addSharedGroupExpense(
        group: SharedGroupEntity,
        title: String,
        paidBy: SharedGroupMemberEntity,
        amountMinor: Long,
        splitMode: String,
        shares: List<ExpenseShareEntry>,
        notes: String = "",
    ) {
        if (amountMinor <= 0L || shares.isEmpty()) return
        viewModelScope.launch {
            val st = uiState.value
            val validShares = if (splitMode == SharedExpenseEngine.SPLIT_CUSTOM) {
                if (!SharedExpenseEngine.validateCustomShares(amountMinor, shares)) return@launch
                shares
            } else {
                shares
            }
            val exp = SharedGroupExpenseEntity(
                id = "sexp_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                groupId = group.id,
                title = title.trim().ifBlank { st.strings.sharedExpenseDefaultTitle },
                paidByMemberKey = paidBy.memberKey,
                paidByName = paidBy.displayName,
                amountMinor = amountMinor,
                splitMode = splitMode,
                sharesJson = SharedExpenseEngine.serializeShares(validShares),
                notes = notes.trim(),
                timestampMillis = System.currentTimeMillis(),
                createdByUid = st.currentUser?.uid.orEmpty(),
            )
            repository.saveSharedGroupExpense(exp)
        }
    }

    fun deleteSharedGroupExpense(expenseId: String) = viewModelScope.launch {
        repository.deleteSharedGroupExpense(expenseId)
    }

    fun recordSharedSettlement(
        group: SharedGroupEntity,
        fromMember: SharedGroupMemberEntity,
        toMember: SharedGroupMemberEntity,
        amountMinor: Long,
        note: String = "",
    ) {
        if (amountMinor <= 0L || fromMember.memberKey == toMember.memberKey) return
        viewModelScope.launch {
            val st = uiState.value
            val settlement = SharedGroupSettlementEntity(
                id = "set_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                groupId = group.id,
                fromMemberKey = fromMember.memberKey,
                fromName = fromMember.displayName,
                toMemberKey = toMember.memberKey,
                toName = toMember.displayName,
                amountMinor = amountMinor,
                note = note.trim(),
                timestampMillis = System.currentTimeMillis(),
                recordedByUid = st.currentUser?.uid.orEmpty(),
            )
            repository.saveSharedGroupSettlement(settlement)
            metaState.value = metaState.value.copy(statusBanner = st.strings.settlementRecordedMsg)
        }
    }

    fun addSharedBalanceAdjustment(
        group: SharedGroupEntity,
        member: SharedGroupMemberEntity,
        amountDeltaMinor: Long,
        reason: String,
    ) {
        val cleanReason = reason.trim()
        if (amountDeltaMinor == 0L || cleanReason.isBlank()) return
        viewModelScope.launch {
            val st = uiState.value
            val adj = SharedGroupAdjustmentEntity(
                id = "adj_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                groupId = group.id,
                memberKey = member.memberKey,
                memberName = member.displayName,
                amountDeltaMinor = amountDeltaMinor,
                reason = cleanReason,
                actorUid = st.currentUser?.uid.orEmpty(),
                actorName = st.effectiveDisplayName,
                createdAtMillis = System.currentTimeMillis(),
            )
            repository.appendSharedGroupAdjustment(adj)
            metaState.value = metaState.value.copy(statusBanner = st.strings.adjustmentRecordedMsg)
        }
    }

    fun importCsv(rows: List<CsvParsedRow>, accountId: String) {
        viewModelScope.launch {
            val current = uiState.value
            val imported = repository.importCsvRows(rows, accountId, current.prefs.defaultCurrency)
            val msg = current.strings.formatImportedEntries(imported, current.prefs.useBanglaDigits)
            metaState.value = metaState.value.copy(statusBanner = msg)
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
                val sharedRemote = SharedGroupsRemoteRepository(appCtx)
                val repo = HisabRepository(db.hisabDao(), cloud, sharedRemote)
                val prefs = PreferencesRepository(appCtx)
                val adManager = AdMobRewardedAdManager(appCtx)
                val social = SocialRepository(appCtx)
                val friendReminders = FriendReminderRepository(appCtx)
                return HisabViewModel(repo, prefs, cloud, adManager, social, friendReminders, appCtx) as T
            }
        }
    }
}
