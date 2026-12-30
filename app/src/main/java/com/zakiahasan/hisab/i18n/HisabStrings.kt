package com.zakiahasan.hisab.i18n

import androidx.compose.runtime.Immutable
import com.zakiahasan.hisab.core.MoneyMath

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    BN("bn", "বাংলা"),
}

@Immutable
interface HisabStrings {
    val language: AppLanguage
    // Brand
    val appTitle: String
    val tagline: String
    val creatorBy: String
    val studioName: String
    // Greetings & Notifications
    val greetingMorning: String
    val greetingAfternoon: String
    val greetingEvening: String
    val greetingNight: String
    val notificationsTitle: String
    val noNotifications: String
    // Nav Tabs
    val navHome: String
    val navLedger: String
    val navPlan: String
    val navInsights: String
    val insightsPageTitle: String
    val navJournal: String
    val navMore: String
    // Common
    val save: String
    val cancel: String
    val delete: String
    val edit: String
    val add: String
    val close: String
    val done: String
    val skip: String
    val next: String
    val back: String
    val confirm: String
    val undo: String
    val search: String
    val all: String
    val today: String
    val yesterday: String
    val thisMonth: String
    val reset: String
    val duplicate: String
    val share: String
    val exportCsv: String
    val importCsv: String
    val optional: String
    val loading: String
    val retry: String
    val otherCategory: String
    val perDaySuffix: String
    // Onboarding
    val onboardingTitle1: String
    val onboardingBody1: String
    val onboardingTitle2: String
    val onboardingBody2: String
    val onboardingTitle3: String
    val onboardingBody3: String
    val chooseLanguage: String
    val chooseCurrency: String
    val chooseTheme: String
    val chooseStartingAccount: String
    val continueWithGoogle: String
    val continueAsGuest: String
    val guestModeNote: String
    // Auth
    val signedInAs: String
    val guestModeActive: String
    val signOut: String
    val deleteAccount: String
    val deleteAccountConfirm: String
    val syncNow: String
    val syncedStatus: String
    val offlineOnlyStatus: String
    val migrateGuestData: String
    val migrateGuestSuccess: String
    // Home / Dashboard
    val totalBalance: String
    val combinedContext: String
    val safeToSpendDaily: String
    val safeToSpendTitle: String
    val safeToSpendDisclaimer: String
    val spendingOverview: String
    val weeklyChartTitle: String
    val monthlyBudgetUsage: String
    val income: String
    val expense: String
    val transfer: String
    val transferShort: String
    val netFlow: String
    val quickActions: String
    val quickExpense: String
    val quickIncome: String
    val quickTransfer: String
    val quickScan: String
    val quickVoice: String
    val accountsTitle: String
    val budgetSnapshot: String
    val smartInsights: String
    val recentTransactions: String
    val seeAll: String
    val addFirstTransaction: String
    val noTransactionsTitle: String
    val noTransactionsBody: String
    val privacyHidden: String
    val upcomingBills: String
    val daysLeft: String
    val liquidBalance: String
    val committedBills: String
    val savingsReserved: String
    // Transaction Types
    val txExpense: String
    val txIncome: String
    val txTransfer: String
    val txRefund: String
    val txAdjustment: String
    val txDebtReceived: String
    val txDebtRepayment: String
    val txCardPayment: String
    // Transaction Entry
    val newTransaction: String
    val editTransaction: String
    val amount: String
    val expressionHint: String
    val category: String
    val account: String
    val toAccount: String
    val description: String
    val merchant: String
    val notes: String
    val dateAndTime: String
    val currency: String
    val exchangeRate: String
    val attachReceipt: String
    val receiptAttached: String
    val receiptScanNote: String
    val voiceEntryTitle: String
    val voiceListeningHint: String
    val voiceDraftBanner: String
    val voiceParseButton: String
    val transactionSaved: String
    val transactionDeleted: String
    val invalidAmount: String
    val selectAccount: String
    // Ledger & Calendar
    val listView: String
    val calendarView: String
    val searchTransactions: String
    val filterAllAccounts: String
    val filterAllCategories: String
    val sortNewest: String
    val sortAmountHigh: String
    val noFilterMatches: String
    val clearFilters: String
    // Plan Hub
    val tabBudgets: String
    val tabBills: String
    val tabDebts: String
    val tabGoals: String
    val zeroBasedMode: String
    val assigned: String
    val unassigned: String
    val spent: String
    val remaining: String
    val remainingBalance: String
    val budgetHealthy: String
    val budgetApproaching: String
    val budgetExceeded: String
    val fixedGroup: String
    val flexibleGroup: String
    val nonMonthlyGroup: String
    val addBudget: String
    val budgetLimit: String
    val addBill: String
    val monthlyCost: String
    val annualCost: String
    val markPaid: String
    val paid: String
    val paused: String
    val overdue: String
    val dueDate: String
    val addDebt: String
    val owedToYou: String
    val youOwe: String
    val lent: String
    val borrowed: String
    val recordRepayment: String
    val settled: String
    val personName: String
    val creditCards: String
    val creditLimit: String
    val availableCredit: String
    val outstanding: String
    val addGoal: String
    val targetAmount: String
    val contribute: String
    val withdraw: String
    val completed: String
    // Insights & Analytics
    val timeframeWeek: String
    val timeframeMonth: String
    val timeframe3M: String
    val timeframe6M: String
    val timeframeYear: String
    val incomeVsExpense: String
    val spendingTrend: String
    val categoryBreakdown: String
    val accountDistribution: String
    val tapSegmentHint: String
    val insufficientAnalyticsTitle: String
    val insufficientAnalyticsBody: String
    val cashFlowForecast: String
    val confirmed: String
    val estimated: String
    val forecastDisclaimer: String
    val reportBuilder: String
    val exportStatement: String
    val sharedSettlement: String
    val sharedSettlementSubtitle: String
    val openSplitter: String
    val addMemberExpense: String
    val settlementPlan: String
    val noSettlementNeeded: String
    // Journal
    val journalTitle: String
    val journalSubtitle: String
    val newJournalEntry: String
    val entryTitle: String
    val reflectionHint: String
    val linkTransaction: String
    val monthlyReflections: String
    val emptyJournal: String
    val moodCalm: String
    val moodMindful: String
    val moodProud: String
    val moodCautious: String
    // Settings
    val settings: String
    val appearance: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val themeSystemMode: String
    val themeLightMode: String
    val themeDarkMode: String
    val accentColor: String
    val banglaDigits: String
    val privacySecurity: String
    val privacyMode: String
    val privacyModeDesc: String
    val appLockPin: String
    val setPin: String
    val removePin: String
    val enterPin: String
    val wrongPin: String
    val manageAccounts: String
    val addAccount: String
    val accountName: String
    val openingBalance: String
    val manualTrackingNote: String
    val backupRestore: String
    val exportJsonBackup: String
    val csvImportCenter: String
    val importPreview: String
    val importConfirm: String
    val duplicatesSkipped: String
    val aboutTitle: String
    val aboutDescription: String
    val localOnlyNotice: String
    val rewardsNote: String
    // Editorial Overhaul & More Hub
    val moreHubTitle: String
    val moreHubSubtitle: String
    val moreSectionTools: String
    val moreSectionSystem: String
    val planAndBudgetsDesc: String
    val journalDesc: String
    val accountsAndWalletsDesc: String
    val recurringPaymentsTitle: String
    val recurringPaymentsDesc: String
    val sharedExpensesDesc: String
    val settingsDesc: String
    val vsPreviousPeriod: String
    val budgetPerformance: String
    val tapPointInspect: String
    val noBudgetsTitle: String
    val noBudgetsBody: String
    val noBillsTitle: String
    val noBillsBody: String
    val noDebtsTitle: String
    val noDebtsBody: String
    val noGoalsTitle: String
    val noGoalsBody: String
    val noAccountsTitle: String
    val noAccountsBody: String
    val syncErrorTitle: String
    val syncErrorBody: String
    val saveAndAddAnother: String
    val savedSuccessFeedback: String
    val calculator: String
    val syncSuccessShort: String
    val reducedMotion: String
    val reducedMotionDesc: String
    val biometricLock: String
    val biometricLockDesc: String
    val unlockWithFingerprint: String
    val biometricPromptTitle: String
    val biometricPromptSubtitle: String
    val usePinFallback: String
    val biometricNotEnrolled: String
    val biometricUnavailable: String
    val biometricFailedTryAgain: String
    val allAccountsLabel: String
    val period7Days: String
    val period30Days: String
    val monthlyChartTitle: String
    val toggleTableView: String
    val categoryComparison: String
    val donutView: String
    val barView: String
    // Validation, PIN & Localization parity
    val changePin: String
    val pinFourDigitsError: String
    val accountNameRequired: String
    val pasteCsvRows: String
    val csvFormatPlaceholder: String
    val dataCleared: String
    val membersLabel: String
    val membersPlaceholder: String
    val paidByLabel: String
    val sharedExpenseDefaultTitle: String
    val membersRequiredError: String
    val journalContentRequired: String
    val splitterEmptyHint: String
    val holdToDelete: String
    val holdToConfirmHint: String
    val favorite: String
    val unfavorite: String
    val moreOptions: String
    val viewSafeToSpend: String
    val quickAddForAccount: String
    val savingLabel: String
    val failedRetryLabel: String
    // Theme Studio, Font Library & Rewards Center
    val themeStudioTitle: String
    val themeStudioDesc: String
    val rewardsCenterTitle: String
    val rewardsCenterDesc: String
    val tabThemes: String
    val tabFonts: String
    val tabRewards: String
    val previewLabel: String
    val applyLabel: String
    val appliedLabel: String
    val unlockedLabel: String
    val lockedLabel: String
    val watchAdToUnlock: String
    val resetAppearance: String
    val appearanceResetDone: String
    val livePreviewTitle: String
    val samplePreviewBadge: String
    val previewHome: String
    val previewLedger: String
    val previewAdd: String
    val previewInsights: String
    val previewMore: String
    val fontLibraryTitle: String
    val fontLibrarySubtitle: String
    val fontSampleEn: String
    val fontSampleBn: String
    val fontSampleMoney: String
    val fontResetDefault: String
    val fontAppliedMsg: String
    val themeAppliedMsg: String
    val rewardUnlockedMsg: String
    val rewardCancelledMsg: String
    val rewardDuplicateMsg: String
    val githubFontsNotice: String
    val adStatusReady: String
    val adStatusLoading: String
    val adStatusShowing: String
    val adStatusUnavailable: String
    val adStatusError: String
    val adStatusIdle: String
    val adTestModeBadge: String
    val adPolicyNotice: String
    val unlockedItemsTitle: String
    val lockedItemsTitle: String
    val rewardHistoryTitle: String
    val rewardHistoryEmpty: String
    val openThemeStudio: String
    val openRewardsCenter: String
    val variantLabel: String
    val refreshAdLabel: String
    val oneAdToUnlock: String
    // Theme & Font Preview Samples
    val previewTotalBalanceSample: String
    val previewSampleActivity: String
    val previewGroceriesTitle: String
    val previewGroceriesSub: String
    val previewSalaryTitle: String
    val previewSalarySub: String
    val previewLunchTitle: String
    val previewLunchSub: String
    val previewTransferTitle: String
    val previewTransferSub: String
    val previewFreelanceTitle: String
    val previewFreelanceSub: String
    val previewQuickEntrySample: String
    val previewChartPalette: String
    val previewThemeSignature: String
    val fontPreviewHeroCaption: String
    val fontPreviewIncomeSample: String
    val fontPreviewSpentSample: String
    val fontPreviewRowTitle: String
    val fontPreviewRowSub: String
    val emailSubjectStatement: String
    val emailSubjectBackup: String
    // Dues & Upcoming
    val duesAndDebtsTitle: String
    val duesAndDebtsDesc: String
    val upcomingDuesTitle: String
    val noDuesYet: String
    val noDuesSubtitle: String
    val dueTodayLabel: String
    val dueSoon7Days: String
    val noDueDate: String
    val addDueBill: String
    val addDueDebt: String
    val todayOption: String
    val in7DaysOption: String
    val in14DaysOption: String
    val in30DaysOption: String
    val chooseDate: String
    val onboardingWelcomeBadge: String
    val onboardingSetupTitle: String
    val onboardingSetupSubtitle: String
    val onboardingFeatureDuesTitle: String
    val onboardingFeatureDuesBody: String
    // Centralized formatters
    fun formatDueInDays(days: Int, useBanglaDigits: Boolean): String
    fun formatOverdueDays(days: Int, useBanglaDigits: Boolean): String
    fun formatCardDueDay(day: Int, useBanglaDigits: Boolean): String
    fun formatImportedEntries(count: Int, useBanglaDigits: Boolean): String
    fun formatPaidByMembers(payer: String, memberCount: Int, useBanglaDigits: Boolean): String
    fun formatCollectionUnlocked(unlocked: Int, total: Int, useBanglaDigits: Boolean): String
    fun formatAccountType(accountType: String): String
    fun formatSchedule(schedule: String): String
    fun formatBudgetPeriod(period: String): String
    fun formatAccentPreset(key: String): String
    // Experience Profiles & Dynamic Onboarding
    val profileOnboardingTitle: String
    val profileOnboardingSubtitle: String
    val profileStudentTitle: String
    val profileStudentBadge: String
    val profileStudentShortDesc: String
    val profileStudentBullet1: String
    val profileStudentBullet2: String
    val profileStudentBullet3: String
    val profileStudentBullet4: String
    val profileStudentHeroTitle: String
    val profileStudentHeroContext: String
    val profileStudentTipTitle: String
    val profileStudentTipBody: String
    val profileStudentTipCta: String
    val profileStudentEmptyTitle: String
    val profileStudentEmptyBody: String
    val profileProfessionalTitle: String
    val profileProfessionalBadge: String
    val profileProfessionalShortDesc: String
    val profileProfessionalBullet1: String
    val profileProfessionalBullet2: String
    val profileProfessionalBullet3: String
    val profileProfessionalBullet4: String
    val profileProfessionalBullet5: String
    val profileProfessionalHeroContext: String
    val profileProfessionalTipTitle: String
    val profileProfessionalTipBody: String
    val profileProfessionalTipCta: String
    val profileProfessionalEmptyBody: String
    val profilePersonalTitle: String
    val profilePersonalBadge: String
    val profilePersonalShortDesc: String
    val profilePersonalBullet1: String
    val profilePersonalBullet2: String
    val profilePersonalBullet3: String
    val profilePersonalBullet4: String
    val profilePersonalTipTitle: String
    val profilePersonalTipBody: String
    val profilePersonalTipCta: String
    val profileEducationFocusTitle: String
    val profileEducationFocusSubtitle: String
    val profileGoalsSnapshotTitle: String
    val profileAllToolsTitle: String
    val profileAllToolsDesc: String
    val profileSettingsSectionTitle: String
    val profileCurrentLabel: String
    val profileChangeAction: String
    val profilePreviewAction: String
    val profileSwitchSheetTitle: String
    val profileSwitchSheetSubtitle: String
    val profileConfirmSwitch: String
    val profileDataSafetyNote: String
    val profilePreviewHeader: String
    val profilePreviewWidgetsLabel: String
    val profilePreviewActionsLabel: String
    val profilePreviewCategoriesLabel: String
    val profileAlreadyActive: String
    val profileSwitchedToStudent: String
    val profileSwitchedToProfessional: String
    val profileSwitchedToPersonal: String
    val profileStudentCompactNote: String
    val profileContinueCta: String
    val profileSelectedBadge: String
    val profileWidgetHero: String
    val profileWidgetEducation: String
    val profileWidgetGoals: String
    val profileWidgetAccounts: String
    val profileWidgetDues: String
    val profileWidgetChart: String
    val profileWidgetInsights: String
    val profileWidgetRecent: String
    val profileNoGoalsTitle: String
    val profileNoGoalsCta: String
    // Account Creation & Automatic Naming
    val accountTypeLabel: String
    val customAccountNameRequired: String
    val accountNameDuplicateError: String
    val customAccountPlaceholder: String
    val autoNamedAccountHint: String
    val clearField: String
    // Smart Budget Planning, Daily Safe-to-Spend & AI Analysis
    val budgetPeriodLabel: String
    val budgetScopeLabel: String
    val budgetOverallScope: String
    val budgetStartDateLabel: String
    val budgetEndDateLabel: String
    val budgetTotalDaysLabel: String
    val budgetDaysRemainingLabel: String
    val budgetOnTrackLabel: String
    val budgetWatchPaceLabel: String
    val basicSafeToSpendLabel: String
    val adjustedSafeToSpendLabel: String
    val basicSafeFormulaNote: String
    val adjustedSafeFormulaNote: String
    val scheduledBillsInWindowLabel: String
    val budgetNotesLabel: String
    val budgetDetailsTitle: String
    val editBudgetTitle: String
    val budgetInvalidDatesError: String
    val budgetAmountLabel: String
    val totalBudgetLabel: String
    val aiBudgetAssistantTitle: String
    val aiBudgetAnalyzeCta: String
    val aiBudgetRefreshCta: String
    val aiBudgetConfidenceHigh: String
    val aiBudgetConfidenceMedium: String
    val aiBudgetConfidenceLow: String
    val aiBudgetInsufficientHistoryNote: String
    val aiBudgetStreamingLabel: String
    val aiBudgetCategoryTipsTitle: String
    val aiBudgetAlertsTitle: String
    val aiBudgetExceedRiskTitle: String
    val aiBudgetDailyGuidanceTitle: String
    val aiBudgetEmptyPromptHint: String
    val aiBudgetNoBudgetsHint: String
    // Budget Payday & Financial Cycle
    val budgetPreferencesTitle: String
    val budgetCycleStartDayLabel: String
    val budgetCycleStartDayDesc: String
    val calendarReportsNote: String
    val partialFirstMonthBadge: String
    fun formatBudgetCycleDay(day: Int, useBanglaDigits: Boolean): String
    // Monthly Reports, Comparisons & Permanent Snapshots
    val monthlyReportHubTitle: String
    val monthlyReportHubSubtitle: String
    val avgDailySpendLabel: String
    val highestCategoryLabel: String
    val budgetVsActualLabel: String
    val sharedPersonalShareLabel: String
    val snapshotSavedBadge: String
    val dailySpendingBarsTitle: String
    val periodComparisonTitle: String
    val compareThisVsLast: String
    val comparePrevVsYear: String
    val compareLast3M: String
    val compareLast6M: String
    val compareLast12M: String
    val compareCustomRange: String
    val noComparisonBaselineNote: String
    val categoryChangesTitle: String
    val baselinePeriodLabel: String
    val selectedPeriodLabel: String
    val drilldownTransactionsTitle: String
    val noMatchingTxInDrilldown: String
    val txCountSuffix: String
    val snapshotArchivedNote: String
    // Profile, Hisab ID, Friends, Permissions & 8-Section Settings
    val settingsProfileSection: String
    val settingsFriendsSection: String
    val settingsAppearanceSection: String
    val settingsBudgetSection: String
    val settingsNotificationsSection: String
    val settingsBackupSyncSection: String
    val displayNameLabel: String
    val changePhotoLabel: String
    val removePhotoLabel: String
    val avatarUpdatedMsg: String
    val avatarRemovedMsg: String
    val hisabIdLabel: String
    val copyHisabIdLabel: String
    val hisabIdCopiedMsg: String
    val hisabIdSignInNote: String
    val claimHisabIdAction: String
    val searchHisabIdHint: String
    val findUserAction: String
    val noUserFoundById: String
    val sendFriendRequestLabel: String
    val friendRequestSentMsg: String
    val incomingRequestsTitle: String
    val outgoingRequestsTitle: String
    val friendsListTitle: String
    val noFriendsYet: String
    val acceptLabel: String
    val rejectLabel: String
    val unfriendLabel: String
    val blockUserLabel: String
    val unblockUserLabel: String
    val blockedUsersTitle: String
    val monitoringToggleLabel: String
    val monitoringToggleDesc: String
    val monitoringNeverPrivateNote: String
    val requestMonitoringLabel: String
    val monitoringDisabledByPeer: String
    val monitoringScopesTitle: String
    val scopeSharedGroups: String
    val scopeSharedBudgets: String
    val scopeSharedSummaries: String
    val activeViewersTitle: String
    val revokeAccessLabel: String
    val pendingMonitorRequestsTitle: String
    val sharedWithMeTitle: String
    val viewSharedSummaryLabel: String
    val monitoringAuditLogsTitle: String
    val noAuditLogsYet: String
    val notificationsBillsLabel: String
    val notificationsBudgetsLabel: String
    val notificationsSocialLabel: String
    val notificationsConfigSaved: String
    val refreshSocialAction: String
    val monitoringStatusUpdated: String
    // Advanced Shared Expense & Group Split
    val splitterTabQuick: String
    val splitterTabGroups: String
    val createGroupTitle: String
    val groupNameLabel: String
    val groupNameRequiredError: String
    val twoPersonSplitLabel: String
    val multiMemberGroupLabel: String
    val createGroupAction: String
    val addMemberAction: String
    val memberNameLabel: String
    val memberRoleOwner: String
    val memberRoleMember: String
    val cannotRemoveUnsettledMsg: String
    val splitEqualLabel: String
    val splitCustomLabel: String
    val customSharesMismatchError: String
    val totalPaidLabel: String
    val yourShareLabel: String
    val netBalanceLabel: String
    val unsettledLabel: String
    val recordSettlementAction: String
    val settlementAmountLabel: String
    val settlementNoteLabel: String
    val fromMemberLabel: String
    val toMemberLabel: String
    val balanceAdjustmentAction: String
    val adjustmentReasonLabel: String
    val adjustmentDeltaLabel: String
    val adjustmentAuditTitle: String
    val adjustmentReasonRequiredError: String
    val groupTotalSpendLabel: String
    val groupMembersTitle: String
    val groupExpensesTitle: String
    val groupSettlementsTitle: String
    val noSharedGroupsHint: String
    val addFromFriendsLabel: String
    val memberRemovedMsg: String
    val settlementRecordedMsg: String
    val adjustmentRecordedMsg: String
    val ownerOnlyActionMsg: String
    // Smart Notification & Companion System
    val notificationCenterTitle: String
    val filterAll: String
    val filterUnread: String
    val markRead: String
    val markAllRead: String
    val clearAllNotifications: String
    val clearNotificationsConfirm: String
    val quietHoursActiveBanner: String
    val notifPermissionTitle: String
    val notifPermissionBenefitBody: String
    val enableNotificationsAction: String
    val openSystemSettingsAction: String
    val notifPermissionDeniedNote: String
    val muteSenderAction: String
    val unmuteSenderAction: String
    val senderMutedMsg: String
    val senderUnmutedMsg: String
    val blockSenderAction: String
    val emptyNotificationsHint: String
    val notifCatDailyEntry: String
    val notifCatBills: String
    val notifCatDebts: String
    val notifCatGoals: String
    val notifCatBudgets: String
    val notifCatMonthly: String
    val notifCatFriend: String
    val notifyDailyEntryLabel: String
    val notifyDailyTimeLabel: String
    val notifyDailyFrequencyLabel: String
    val freqDaily: String
    val freqWeekdays: String
    val freqWeekly: String
    val notifyDebtsLabel: String
    val notifyGoalsLabel: String
    val notifyMonthlySummaryLabel: String
    val notifyFriendRemindersLabel: String
    val quietHoursTitle: String
    val quietHoursSubtitle: String
    val quietHoursStartLabel: String
    val quietHoursEndLabel: String
    val sendTestNotificationAction: String
    val testNotificationSentMsg: String
    val testNotificationDeniedMsg: String
    val notifBestEffortNote: String
    val companionNextTip: String
    val companionTitle: String
    val friendlyReminderAction: String
    val reminderToPrefix: String
    val reminderLinkAccountHint: String
    val reminderPreviewLabel: String
    val sendReminderNow: String
    val reminderSentSuccess: String
    val reminderCooldownError: String
    val reminderDailyLimitError: String
    val reminderBlockedError: String
    val reminderSignInRequired: String
    val reminderCustomMessageLabel: String
    val mutedBadgeLabel: String
    val openNotificationCenterAction: String
    val notifTimePickerTitle: String
    val notifPermissionLater: String
    val studentPocketMoneyLabel: String
    val studentDailySpendLabel: String
    val studentRemainingBudgetLabel: String
    val studentSavingsTotalLabel: String
    val proSavingsRateLabel: String
    val proDailyRunRateLabel: String
    val proLiquidityLabel: String
    val proAccountsActiveLabel: String
    val proCustomizeDashboard: String
    val proCustomizeDashboardSubtitle: String
    val proResetLayout: String
    val proAnalyticsHeaderTag: String
    val studentSimpleInsightsTag: String
    val personalOverviewTag: String
    val modeSwitchingToLabel: String
    val modeDataSafeNote: String
}

fun stringsFor(language: AppLanguage): HisabStrings = if (language == AppLanguage.BN) BanglaStrings else EnglishStrings

object EnglishStrings : HisabStrings {
    override val language = AppLanguage.EN
    override val appTitle = "Hisab-হিসাব"
    override val tagline = "Track Every Taka."
    override val creatorBy = "Edgar"
    override val studioName = "EDGARWORKS"
    override val greetingMorning = "Good morning"
    override val greetingAfternoon = "Good afternoon"
    override val greetingEvening = "Good evening"
    override val greetingNight = "Good night"
    override val notificationsTitle = "Alerts & Reminders"
    override val noNotifications = "All caught up—no overdue bills or budget alerts right now."
    override val navHome = "Home"
    override val navLedger = "Ledger"
    override val navPlan = "Plan"
    override val navInsights = "Insights"
    override val insightsPageTitle = "Financial Insights"
    override val navJournal = "Journal"
    override val navMore = "More"
    override val save = "Save"
    override val cancel = "Cancel"
    override val delete = "Delete"
    override val edit = "Edit"
    override val add = "Add"
    override val close = "Close"
    override val done = "Done"
    override val skip = "Skip"
    override val next = "Next"
    override val back = "Back"
    override val confirm = "Confirm"
    override val undo = "Undo"
    override val search = "Search"
    override val all = "All"
    override val today = "Today"
    override val yesterday = "Yesterday"
    override val thisMonth = "This Month"
    override val reset = "Reset"
    override val duplicate = "Duplicate"
    override val share = "Share"
    override val exportCsv = "Export CSV"
    override val importCsv = "Import CSV"
    override val optional = "Optional"
    override val loading = "Loading..."
    override val retry = "Retry"
    override val otherCategory = "Other"
    override val perDaySuffix = "/day"
    override val onboardingTitle1 = "Instant Financial Clarity"
    override val onboardingBody1 = "Track cash, bKash, Nagad, Rocket, bank accounts, and cards with exact precision."
    override val onboardingTitle2 = "Budgets & Safe to Spend"
    override val onboardingBody2 = "Clear daily spending limits, category alerts, recurring bills, and savings goals."
    override val onboardingTitle3 = "Offline-First & Private"
    override val onboardingBody3 = "Works without internet. Sign in with Google to sync privately or continue as Guest."
    override val chooseLanguage = "Language / ভাষা"
    override val chooseCurrency = "Default Currency"
    override val chooseTheme = "Theme"
    override val chooseStartingAccount = "Primary Account"
    override val continueWithGoogle = "Continue with Google"
    override val continueAsGuest = "Continue as Guest"
    override val guestModeNote = "Guest records stay strictly on this device until you sign in."
    override val signedInAs = "Signed in as"
    override val guestModeActive = "Guest Mode (Device Only)"
    override val signOut = "Sign Out"
    override val deleteAccount = "Delete Account & Data"
    override val deleteAccountConfirm = "This will erase your local records and sign you out. Continue?"
    override val syncNow = "Sync Now"
    override val syncedStatus = "Cloud synced"
    override val offlineOnlyStatus = "Offline on device"
    override val migrateGuestData = "Sync local data to Google"
    override val migrateGuestSuccess = "Local records synced to your Google account."
    override val totalBalance = "Total Balance"
    override val combinedContext = "Combined liquid wallets"
    override val safeToSpendDaily = "Safe to spend daily"
    override val safeToSpendTitle = "Safe to Spend Formula"
    override val safeToSpendDisclaimer = "Estimated daily spending room for the rest of this month based on liquid cash minus 30-day unpaid bills and savings reserves. Not a bank balance guarantee."
    override val spendingOverview = "Spending Overview"
    override val weeklyChartTitle = "7-Day Spending"
    override val monthlyBudgetUsage = "Monthly budget usage"
    override val income = "Income"
    override val expense = "Expense"
    override val transfer = "Transfer"
    override val transferShort = "Transfer"
    override val netFlow = "Net Cash Flow"
    override val quickActions = "Quick Actions"
    override val quickExpense = "Expense"
    override val quickIncome = "Income"
    override val quickTransfer = "Transfer"
    override val quickScan = "Receipt"
    override val quickVoice = "Voice"
    override val accountsTitle = "Accounts & Wallets"
    override val budgetSnapshot = "Monthly Budgets"
    override val smartInsights = "Financial Insights"
    override val recentTransactions = "Recent Transactions"
    override val seeAll = "See all"
    override val addFirstTransaction = "Add First Transaction"
    override val noTransactionsTitle = "No transactions yet"
    override val noTransactionsBody = "Record your first expense, income, or transfer to see live balances and insights."
    override val privacyHidden = "••••••"
    override val upcomingBills = "Upcoming Bills"
    override val daysLeft = "days left"
    override val liquidBalance = "Liquid Cash & Wallets"
    override val committedBills = "Unpaid Bills (30d)"
    override val savingsReserved = "Savings Reserve"
    override val txExpense = "Expense"
    override val txIncome = "Income"
    override val txTransfer = "Transfer"
    override val txRefund = "Refund"
    override val txAdjustment = "Adjustment"
    override val txDebtReceived = "Debt Received"
    override val txDebtRepayment = "Debt Paid"
    override val txCardPayment = "Card Payment"
    override val newTransaction = "New Transaction"
    override val editTransaction = "Edit Transaction"
    override val amount = "Amount"
    override val expressionHint = "0 or 120+85*2"
    override val category = "Category"
    override val account = "Account"
    override val toAccount = "Destination Account"
    override val description = "Description"
    override val merchant = "Merchant / Payee"
    override val notes = "Notes"
    override val dateAndTime = "Date & Time"
    override val currency = "Currency"
    override val exchangeRate = "Exchange Rate"
    override val attachReceipt = "Attach Receipt Photo"
    override val receiptAttached = "Receipt attached on device"
    override val receiptScanNote = "The photo stays private on this device. Enter and verify the exact amount above."
    override val voiceEntryTitle = "Voice Draft Entry"
    override val voiceListeningHint = "Say or type: \"Spent 250 for lunch\""
    override val voiceDraftBanner = "Draft created—verify before saving"
    override val voiceParseButton = "Parse Draft"
    override val transactionSaved = "Transaction saved"
    override val transactionDeleted = "Transaction deleted"
    override val invalidAmount = "Enter a valid positive amount"
    override val selectAccount = "Select an account"
    override val listView = "List"
    override val calendarView = "Calendar"
    override val searchTransactions = "Search merchant, description, or category..."
    override val filterAllAccounts = "All Accounts"
    override val filterAllCategories = "All Categories"
    override val sortNewest = "Newest"
    override val sortAmountHigh = "Highest Amount"
    override val noFilterMatches = "No matching transactions"
    override val clearFilters = "Clear Filters"
    override val tabBudgets = "Budgets"
    override val tabBills = "Bills"
    override val tabDebts = "Debts"
    override val tabGoals = "Savings"
    override val zeroBasedMode = "Zero-Based Allocation"
    override val assigned = "Allocated"
    override val unassigned = "Unallocated"
    override val spent = "Spent"
    override val remaining = "Remaining"
    override val remainingBalance = "Remaining Balance"
    override val budgetHealthy = "On track"
    override val budgetApproaching = "Approaching limit"
    override val budgetExceeded = "Exceeded"
    override val fixedGroup = "Fixed"
    override val flexibleGroup = "Flexible"
    override val nonMonthlyGroup = "Non-Monthly"
    override val addBudget = "Create Budget"
    override val budgetLimit = "Monthly Limit"
    override val addBill = "Add Recurring Bill"
    override val monthlyCost = "Est. monthly"
    override val annualCost = "Est. annual"
    override val markPaid = "Mark Paid"
    override val paid = "Paid"
    override val paused = "Paused"
    override val overdue = "Overdue"
    override val dueDate = "Due Date"
    override val addDebt = "Add Debt Record"
    override val owedToYou = "Owed to you"
    override val youOwe = "You owe"
    override val lent = "Lent"
    override val borrowed = "Borrowed"
    override val recordRepayment = "Repay"
    override val settled = "Settled"
    override val personName = "Person name"
    override val creditCards = "Credit Cards"
    override val creditLimit = "Limit"
    override val availableCredit = "Available"
    override val outstanding = "Outstanding"
    override val addGoal = "New Savings Goal"
    override val targetAmount = "Target Amount"
    override val contribute = "Deposit"
    override val withdraw = "Withdraw"
    override val completed = "Completed"
    override val timeframeWeek = "Week"
    override val timeframeMonth = "Month"
    override val timeframe3M = "3M"
    override val timeframe6M = "6M"
    override val timeframeYear = "Year"
    override val incomeVsExpense = "Income vs. Expense"
    override val spendingTrend = "Spending Trend"
    override val categoryBreakdown = "Spending by Category"
    override val accountDistribution = "Account Distribution"
    override val tapSegmentHint = "Tap any category row to inspect total and share"
    override val insufficientAnalyticsTitle = "Not enough data for this period"
    override val insufficientAnalyticsBody = "Record expenses or income in this period to view cash-flow trends and category breakdowns."
    override val cashFlowForecast = "Cash-Flow Forecast (30d)"
    override val confirmed = "Confirmed"
    override val estimated = "Estimated"
    override val forecastDisclaimer = "Combines scheduled bills with recent spending averages—not guaranteed."
    override val reportBuilder = "Statements & Tools"
    override val exportStatement = "Export Statement (CSV)"
    override val sharedSettlement = "Shared Expense Splitter"
    override val sharedSettlementSubtitle = "Split group trips or household bills and calculate minimum transfers"
    override val openSplitter = "Open Shared Splitter"
    override val addMemberExpense = "Add Group Expense"
    override val settlementPlan = "Recommended Transfers"
    override val noSettlementNeeded = "All balances are settled."
    override val journalTitle = "Financial Journal"
    override val journalSubtitle = "Reflections linked to your daily money choices"
    override val newJournalEntry = "New Note"
    override val entryTitle = "Heading"
    override val reflectionHint = "What shaped your spending or savings today?"
    override val linkTransaction = "Link Transaction (Optional)"
    override val monthlyReflections = "entries"
    override val emptyJournal = "No journal notes yet. Capture reflections alongside your numbers."
    override val moodCalm = "Calm"
    override val moodMindful = "Mindful"
    override val moodProud = "Proud"
    override val moodCautious = "Cautious"
    override val settings = "Settings"
    override val appearance = "Appearance"
    override val themeSystem = "Device"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val themeSystemMode = "System Default"
    override val themeLightMode = "Light Mode"
    override val themeDarkMode = "Dark Mode"
    override val accentColor = "Accent Color"
    override val banglaDigits = "Bangla Numerals (১২৩)"
    override val privacySecurity = "Privacy & Security"
    override val privacyMode = "Hide Balances"
    override val privacyModeDesc = "Mask amounts across screens"
    override val appLockPin = "4-Digit App PIN"
    override val setPin = "Set PIN"
    override val removePin = "Remove PIN"
    override val enterPin = "Enter your 4-digit PIN"
    override val wrongPin = "Incorrect PIN. Try again."
    override val manageAccounts = "Accounts & Wallets"
    override val addAccount = "Add Account"
    override val accountName = "Account Name"
    override val openingBalance = "Opening Balance"
    override val manualTrackingNote = "Manual tracking labels only—never asks for bank passwords or PINs."
    override val backupRestore = "Backup & Import"
    override val exportJsonBackup = "Export Backup (JSON)"
    override val csvImportCenter = "Import Transactions (CSV)"
    override val importPreview = "Import Preview"
    override val importConfirm = "Import Valid Rows"
    override val duplicatesSkipped = "duplicates skipped"
    override val aboutTitle = "About Hisab-হিসাব"
    override val aboutDescription = "A calm, bilingual, offline-first personal expense tracker and financial journal crafted by Edgar under EdgarWorks."
    override val localOnlyNotice = "Core financial features stay completely ad-free and private."
    override val rewardsNote = "Your ledger, budgets, and insights stay synced privately on your terms."
    override val moreHubTitle = "More"
    override val moreHubSubtitle = "Planning, accounts, journal & preferences"
    override val moreSectionTools = "Financial Tools"
    override val moreSectionSystem = "Accounts & Preferences"
    override val planAndBudgetsDesc = "Monthly limits, bills, debts & savings goals"
    override val journalDesc = "Money reflections linked to transactions"
    override val accountsAndWalletsDesc = "Cash, bKash, Nagad, Rocket, bank & cards"
    override val recurringPaymentsTitle = "Recurring Payments"
    override val recurringPaymentsDesc = "Subscriptions, rent & scheduled bills"
    override val sharedExpensesDesc = "Split shared trips & calculate settlements"
    override val settingsDesc = "Theme, Bangla numerals, PIN lock & cloud backup"
    override val vsPreviousPeriod = "vs. previous period"
    override val budgetPerformance = "Budget Performance"
    override val tapPointInspect = "Tap any point or slice to inspect values"
    override val noBudgetsTitle = "No budgets set"
    override val noBudgetsBody = "Create a monthly spending limit to track daily room to spend."
    override val noBillsTitle = "No recurring bills yet"
    override val noBillsBody = "Add rent, internet, or subscriptions so upcoming due dates never surprise you."
    override val noDebtsTitle = "No active debts"
    override val noDebtsBody = "Keep clear records of money lent to or borrowed from others."
    override val noGoalsTitle = "No savings goals yet"
    override val noGoalsBody = "Set a target for emergencies, travel, or major purchases."
    override val noAccountsTitle = "No accounts added"
    override val noAccountsBody = "Add a cash wallet, mobile wallet, or bank account to begin."
    override val syncErrorTitle = "Cloud sync paused"
    override val syncErrorBody = "Your records stay safely saved offline. Retry when connected."
    override val saveAndAddAnother = "Save & Add"
    override val savedSuccessFeedback = "Saved to ledger"
    override val calculator = "Calculator"
    override val syncSuccessShort = "Synced"
    override val reducedMotion = "Reduce Motion"
    override val reducedMotionDesc = "Minimize animations and transitions across the app"
    override val biometricLock = "Fingerprint Lock"
    override val biometricLockDesc = "Unlock Hisab with fingerprint or device biometrics"
    override val unlockWithFingerprint = "Unlock with Fingerprint"
    override val biometricPromptTitle = "Unlock Hisab-হিসাব"
    override val biometricPromptSubtitle = "Verify your fingerprint or biometrics to continue"
    override val usePinFallback = "Use PIN"
    override val biometricNotEnrolled = "No fingerprint enrolled on this device. Set one up in system Security settings."
    override val biometricUnavailable = "Biometric sensor unavailable on this device."
    override val biometricFailedTryAgain = "Biometric check did not complete. Tap to try again."
    override val allAccountsLabel = "All Accounts"
    override val period7Days = "7D"
    override val period30Days = "30D"
    override val monthlyChartTitle = "30-Day Spending"
    override val toggleTableView = "Toggle data table"
    override val categoryComparison = "Category Comparison"
    override val donutView = "Donut"
    override val barView = "Bars"
    override val changePin = "Change PIN"
    override val pinFourDigitsError = "Enter all 4 numeric digits"
    override val accountNameRequired = "Enter an account name"
    override val pasteCsvRows = "Paste CSV rows"
    override val csvFormatPlaceholder = "Date,Type,Amount,Currency,Category,Description,Merchant"
    override val dataCleared = "Data cleared"
    override val membersLabel = "Members (comma-separated)"
    override val membersPlaceholder = "e.g. Rafi, Nadia"
    override val paidByLabel = "Paid by"
    override val sharedExpenseDefaultTitle = "Shared expense"
    override val membersRequiredError = "Add at least 1 member name"
    override val journalContentRequired = "Write a heading or reflection note"
    override val splitterEmptyHint = "Add group members and expenses above to calculate minimum settlement transfers."
    override val holdToDelete = "Hold to delete"
    override val holdToConfirmHint = "Press and hold to confirm. Release early to cancel."
    override val favorite = "Favorite"
    override val unfavorite = "Remove favorite"
    override val moreOptions = "More options"
    override val viewSafeToSpend = "Safe to spend daily"
    override val quickAddForAccount = "Quick add transaction"
    override val savingLabel = "Saving..."
    override val failedRetryLabel = "Try again"
    override val themeStudioTitle = "Appearance & Themes"
    override val themeStudioDesc = "Theme Studio, Font Library & signature transitions"
    override val rewardsCenterTitle = "Rewards Center"
    override val rewardsCenterDesc = "Optional rewarded ads to unlock themes & fonts"
    override val tabThemes = "Themes"
    override val tabFonts = "Fonts"
    override val tabRewards = "Rewards"
    override val previewLabel = "Preview"
    override val applyLabel = "Apply"
    override val appliedLabel = "Applied"
    override val unlockedLabel = "Unlocked"
    override val lockedLabel = "Locked"
    override val watchAdToUnlock = "Watch Ad to Unlock"
    override val resetAppearance = "Reset Default"
    override val appearanceResetDone = "Appearance reset to Hisab Classic"
    override val livePreviewTitle = "Live Theme Preview"
    override val samplePreviewBadge = "Sample Preview · Not Your Data"
    override val previewHome = "Home"
    override val previewLedger = "Ledger"
    override val previewAdd = "Add"
    override val previewInsights = "Insights"
    override val previewMore = "More"
    override val fontLibraryTitle = "Font Library"
    override val fontLibrarySubtitle = "PurnoPran & Playtime stay default. Extra sets use SIL OFL 1.1."
    override val fontSampleEn = "Track every Taka with calm precision."
    override val fontSampleBn = "প্রতিটি টাকার হিসাব রাখুন নির্ভুলভাবে।"
    override val fontSampleMoney = "৳ 12,450.00 · +৳8,500 · −৳640"
    override val fontResetDefault = "Reset Classic"
    override val fontAppliedMsg = "Font pairing applied"
    override val themeAppliedMsg = "Theme applied"
    override val rewardUnlockedMsg = "Unlocked permanently!"
    override val rewardCancelledMsg = "Ad closed before completion. Item remains locked."
    override val rewardDuplicateMsg = "Reward already recorded."
    override val githubFontsNotice = "Verified SIL OFL 1.1 and Apache 2.0 fonts imported from github.com/realsillysyntax/Hisab (Inter, Noto Sans Bengali, Tillana, Architects Daughter, Short Stack, Kavivanar, Pompiere, Just Another Hand, Redressed). Unlicensed or legacy ANSI files were excluded."
    override val adStatusReady = "Rewarded ad ready"
    override val adStatusLoading = "Loading ad..."
    override val adStatusShowing = "Playing ad..."
    override val adStatusUnavailable = "Ad unavailable (offline or none right now)"
    override val adStatusError = "Couldn't load ad"
    override val adStatusIdle = "Tap refresh to check availability"
    override val adTestModeBadge = "AdMob Test Mode"
    override val adPolicyNotice = "Rewarded ads are 100% optional. Zero ads appear during transactions, calculations, or setup, and no core feature is ever locked."
    override val unlockedItemsTitle = "Unlocked Collection"
    override val lockedItemsTitle = "Available to Unlock"
    override val rewardHistoryTitle = "Reward History"
    override val rewardHistoryEmpty = "No reward unlocks yet. Unlocked themes and fonts will appear here."
    override val openThemeStudio = "Open Theme Studio"
    override val openRewardsCenter = "Rewards Center"
    override val variantLabel = "Variant"
    override val refreshAdLabel = "Check Ad"
    override val oneAdToUnlock = "1 ad · Permanent"
    override val previewTotalBalanceSample = "Total Balance (Sample)"
    override val previewSampleActivity = "Sample Activity"
    override val previewGroceriesTitle = "Groceries"
    override val previewGroceriesSub = "bKash · Today"
    override val previewSalaryTitle = "Monthly Salary"
    override val previewSalarySub = "Bank · 1st"
    override val previewLunchTitle = "Lunch Cafe"
    override val previewLunchSub = "Cash · Today"
    override val previewTransferTitle = "Wallet Transfer"
    override val previewTransferSub = "Bank → Nagad"
    override val previewFreelanceTitle = "Freelance Invoice"
    override val previewFreelanceSub = "Bank · Yesterday"
    override val previewQuickEntrySample = "Quick Entry (Sample)"
    override val previewChartPalette = "Sample Chart Palette"
    override val previewThemeSignature = "Theme Signature"
    override val fontPreviewHeroCaption = "Total Balance · মোট ব্যালেন্স"
    override val fontPreviewIncomeSample = "+৳65,000 Income"
    override val fontPreviewSpentSample = "−৳16,500 Spent"
    override val fontPreviewRowTitle = "Bazaar & Groceries · বাজার"
    override val fontPreviewRowSub = "bKash · Today 10:30 AM"
    override val emailSubjectStatement = "Hisab-হিসাব Statement"
    override val emailSubjectBackup = "Hisab-হিসাব Backup"
    override val duesAndDebtsTitle = "Dues & Debts"
    override val duesAndDebtsDesc = "Bills, loans & credit card due dates"
    override val upcomingDuesTitle = "Due & Upcoming"
    override val noDuesYet = "No upcoming dues yet"
    override val noDuesSubtitle = "Add bills, loans, or card due dates to stay ahead."
    override val dueTodayLabel = "Due today"
    override val dueSoon7Days = "Due in 7 days"
    override val noDueDate = "No due date"
    override val addDueBill = "Add Bill"
    override val addDueDebt = "Add Debt"
    override val todayOption = "Today"
    override val in7DaysOption = "+7d"
    override val in14DaysOption = "+14d"
    override val in30DaysOption = "+30d"
    override val chooseDate = "Pick Date"
    override val onboardingWelcomeBadge = "Smart Finance · Offline-First"
    override val onboardingSetupTitle = "Make Hisab Yours"
    override val onboardingSetupSubtitle = "Pick currency, theme & your primary wallet."
    override val onboardingFeatureDuesTitle = "Never Miss a Due Date"
    override val onboardingFeatureDuesBody = "Track upcoming bills, lent or borrowed debts, and card due dates at a glance."

    override fun formatDueInDays(days: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$days") else "$days"
        return if (days == 1) "Due tomorrow" else "Due in $num days"
    }

    override fun formatOverdueDays(days: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$days") else "$days"
        return when {
            days <= 0 -> "Due today"
            days == 1 -> "1 day overdue"
            else -> "$num days overdue"
        }
    }

    override fun formatCardDueDay(day: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$day") else "$day"
        return "Due on day $num"
    }

    override fun formatImportedEntries(count: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$count") else "$count"
        return if (count == 1) "Imported $num entry" else "Imported $num entries"
    }

    override fun formatPaidByMembers(payer: String, memberCount: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$memberCount") else "$memberCount"
        return if (memberCount == 1) "Paid by $payer · $num member" else "Paid by $payer · $num members"
    }

    override fun formatCollectionUnlocked(unlocked: Int, total: Int, useBanglaDigits: Boolean): String {
        val u = if (useBanglaDigits) MoneyMath.toBanglaDigits("$unlocked") else "$unlocked"
        val t = if (useBanglaDigits) MoneyMath.toBanglaDigits("$total") else "$total"
        return "Collection unlocked: $u / $t"
    }

    override fun formatAccountType(accountType: String): String = when (accountType.trim().uppercase()) {
        "CASH" -> "Cash"
        "BKASH" -> "bKash"
        "NAGAD" -> "Nagad"
        "ROCKET" -> "Rocket"
        "BANK" -> "Bank"
        "SAVINGS" -> "Savings"
        "CREDIT_CARD" -> "Credit Card"
        "CUSTOM" -> "Custom"
        else -> accountType.trim()
            .replace("_", " ")
            .lowercase()
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
            .ifBlank { "Custom" }
    }

    override fun formatSchedule(schedule: String): String = when (schedule.uppercase()) {
        "DAILY" -> "Daily"
        "WEEKLY" -> "Weekly"
        "MONTHLY" -> "Monthly"
        "QUARTERLY" -> "Quarterly"
        "YEARLY" -> "Yearly"
        else -> schedule.lowercase().replaceFirstChar { it.uppercase() }
    }

    override fun formatBudgetPeriod(period: String): String = when (period.uppercase()) {
        "DAILY" -> "Daily"
        "WEEKLY" -> "Weekly"
        "MONTHLY" -> "Monthly"
        "CUSTOM" -> "Custom"
        else -> period.lowercase().replaceFirstChar { it.uppercase() }
    }

    override fun formatAccentPreset(key: String): String = when (key.lowercase()) {
        "electric" -> "Electric Blue"
        "indigo" -> "Indigo"
        "teal" -> "Cyan Teal"
        "emerald" -> "Emerald"
        else -> key.replaceFirstChar { it.uppercase() }
    }

    override val profileOnboardingTitle = "How will you use Hisab?"
    override val profileOnboardingSubtitle = "Choose the experience that fits your lifestyle. You can change it anytime."
    override val profileStudentTitle = "Student"
    override val profileStudentBadge = "Focused"
    override val profileStudentShortDesc = "Manage allowance, education, food, transport & savings goals."
    override val profileStudentBullet1 = "Manage allowance and everyday spending"
    override val profileStudentBullet2 = "Track education, food and transport expenses"
    override val profileStudentBullet3 = "Simple budgets and savings goals"
    override val profileStudentBullet4 = "Clean, beginner-friendly dashboard"
    override val profileStudentHeroTitle = "Allowance & Balance"
    override val profileStudentHeroContext = "Everyday spending overview"
    override val profileStudentTipTitle = "Keep your semester on track"
    override val profileStudentTipBody = "Set a small monthly food or books budget so your allowance lasts all month."
    override val profileStudentTipCta = "Open Budgets"
    override val profileStudentEmptyTitle = "Start tracking your allowance"
    override val profileStudentEmptyBody = "Log your first lunch, bus fare, or stipend to see where your money goes."
    override val profileProfessionalTitle = "Professional"
    override val profileProfessionalBadge = "Full Suite"
    override val profileProfessionalShortDesc = "Full analytics, multiple wallets, filters, debts, recurring bills & exports."
    override val profileProfessionalBullet1 = "Complete financial management dashboard"
    override val profileProfessionalBullet2 = "Detailed analytics and CSV/JSON reports"
    override val profileProfessionalBullet3 = "Multiple accounts, cards and wallets"
    override val profileProfessionalBullet4 = "Advanced filters and shared expenses"
    override val profileProfessionalBullet5 = "Recurring bills, debts and every Hisab tool"
    override val profileProfessionalHeroContext = "Multi-account net liquidity"
    override val profileProfessionalTipTitle = "Review reports & dues"
    override val profileProfessionalTipBody = "Track upcoming bills, lent/borrowed debts, and export monthly statements anytime."
    override val profileProfessionalTipCta = "View Dues & Debts"
    override val profileProfessionalEmptyBody = "Record income, expenses, or account transfers to unlock cash flow analytics."
    override val profilePersonalTitle = "Personal"
    override val profilePersonalBadge = "Balanced"
    override val profilePersonalShortDesc = "Balanced everyday dashboard for wallets, bills, budgets & savings."
    override val profilePersonalBullet1 = "Manage everyday income and expenses"
    override val profilePersonalBullet2 = "Track wallets, bills and monthly budgets"
    override val profilePersonalBullet3 = "Monitor savings and financial progress"
    override val profilePersonalBullet4 = "Balanced, calm personal finance view"
    override val profilePersonalTipTitle = "Stay ahead of monthly bills"
    override val profilePersonalTipBody = "Keep recurring bills and savings goals up to date for an accurate safe-to-spend limit."
    override val profilePersonalTipCta = "Manage Plan"
    override val profileEducationFocusTitle = "Student Essentials"
    override val profileEducationFocusSubtitle = "This month's education, food & transport"
    override val profileGoalsSnapshotTitle = "Savings Goals"
    override val profileAllToolsTitle = "All Financial Tools"
    override val profileAllToolsDesc = "Debts, recurring bills, shared splitter, journal & reports"
    override val profileSettingsSectionTitle = "Experience Profile"
    override val profileCurrentLabel = "Active Experience"
    override val profileChangeAction = "Change Experience"
    override val profilePreviewAction = "Preview"
    override val profileSwitchSheetTitle = "Switch Experience"
    override val profileSwitchSheetSubtitle = "Preview this layout before switching. Change again anytime."
    override val profileConfirmSwitch = "Switch Experience"
    override val profileDataSafetyNote = "Your transactions, wallets, balances, budgets, and savings goals stay 100% safe and untouched."
    override val profilePreviewHeader = "Live Layout Preview"
    override val profilePreviewWidgetsLabel = "Dashboard Priority"
    override val profilePreviewActionsLabel = "Quick Actions"
    override val profilePreviewCategoriesLabel = "Top Suggested Categories"
    override val profileAlreadyActive = "Currently Active"
    override val profileSwitchedToStudent = "Switched to Student experience"
    override val profileSwitchedToProfessional = "Switched to Professional experience"
    override val profileSwitchedToPersonal = "Switched to Personal experience"
    override val profileStudentCompactNote = "Showing a clean overview. All detailed analytics & CSV export remain available below."
    override val profileContinueCta = "Continue"
    override val profileSelectedBadge = "Selected"
    override val profileWidgetHero = "Balance Overview"
    override val profileWidgetEducation = "Student Essentials"
    override val profileWidgetGoals = "Savings Goals"
    override val profileWidgetAccounts = "Wallets"
    override val profileWidgetDues = "Bills & Dues"
    override val profileWidgetChart = "Spending Chart"
    override val profileWidgetInsights = "Smart Insights"
    override val profileWidgetRecent = "Recent Activity"
    override val profileNoGoalsTitle = "Set your first savings goal"
    override val profileNoGoalsCta = "Create Goal"
    override val accountTypeLabel = "Account Type"
    override val customAccountNameRequired = "Enter a custom account name"
    override val accountNameDuplicateError = "An account with this name already exists"
    override val customAccountPlaceholder = "e.g. Upay, Office Wallet, DPS"
    override val autoNamedAccountHint = "Auto-filled from type — edit anytime"
    override val clearField = "Clear"
    override val budgetPeriodLabel = "Budget Period"
    override val budgetScopeLabel = "Scope"
    override val budgetOverallScope = "Overall Budget"
    override val budgetStartDateLabel = "Start Date"
    override val budgetEndDateLabel = "End Date"
    override val budgetTotalDaysLabel = "Total Days"
    override val budgetDaysRemainingLabel = "Remaining Days"
    override val budgetOnTrackLabel = "On Track"
    override val budgetWatchPaceLabel = "Watch Pace"
    override val basicSafeToSpendLabel = "Basic Daily Safe-to-Spend"
    override val adjustedSafeToSpendLabel = "Adjusted Daily Allowance"
    override val basicSafeFormulaNote = "Remaining budget ÷ remaining days"
    override val adjustedSafeFormulaNote = "Adjusted for upcoming bills & commitments"
    override val scheduledBillsInWindowLabel = "Scheduled Bills in Period"
    override val budgetNotesLabel = "Budget Note (Optional)"
    override val budgetDetailsTitle = "Budget Details & Pace"
    override val editBudgetTitle = "Edit Budget"
    override val budgetInvalidDatesError = "End date must be on or after start date"
    override val budgetAmountLabel = "Budget Amount"
    override val totalBudgetLabel = "Total Budget"
    override val aiBudgetAssistantTitle = "Smart Budget Analysis"
    override val aiBudgetAnalyzeCta = "Analyze Budgets"
    override val aiBudgetRefreshCta = "Refresh Analysis"
    override val aiBudgetConfidenceHigh = "High Confidence"
    override val aiBudgetConfidenceMedium = "Moderate Confidence"
    override val aiBudgetConfidenceLow = "Early Estimate"
    override val aiBudgetInsufficientHistoryNote = "Limited transaction history so far—recommendations will grow sharper as more days are recorded."
    override val aiBudgetStreamingLabel = "Analyzing spending patterns..."
    override val aiBudgetCategoryTipsTitle = "Category Recommendations"
    override val aiBudgetAlertsTitle = "Spending Alerts"
    override val aiBudgetExceedRiskTitle = "Exceed Risk Assessment"
    override val aiBudgetDailyGuidanceTitle = "Daily Guidance"
    override val aiBudgetEmptyPromptHint = "Tap Analyze Budgets for AI-explained spending pace, exceed risk, and tailored category tips grounded in your numbers."
    override val aiBudgetNoBudgetsHint = "Create at least one budget above to run Smart Budget Analysis."
    override val budgetPreferencesTitle = "Budget Preferences"
    override val budgetCycleStartDayLabel = "Budget Cycle Start Day"
    override val budgetCycleStartDayDesc = "Set payday start day (1–28) for monthly budgets. Calendar reports remain 1st to month-end."
    override val calendarReportsNote = "Monthly financial reports always follow calendar months."
    override val partialFirstMonthBadge = "First partial month"

    override fun formatBudgetCycleDay(day: Int, useBanglaDigits: Boolean): String {
        val d = if (useBanglaDigits) MoneyMath.toBanglaDigits("$day") else "$day"
        return if (day <= 1) "Day 1 (Calendar month)" else "Starts day $d each month"
    }

    override val monthlyReportHubTitle = "Monthly Reports"
    override val monthlyReportHubSubtitle = "Calendar-month breakdown, daily flow & permanent history"
    override val avgDailySpendLabel = "Avg. Daily Spend"
    override val highestCategoryLabel = "Top Category"
    override val budgetVsActualLabel = "Budget vs. Actual"
    override val sharedPersonalShareLabel = "Your Shared Splits"
    override val snapshotSavedBadge = "Snapshot Saved"
    override val dailySpendingBarsTitle = "Daily Spending (Tap any bar)"
    override val periodComparisonTitle = "Period Comparison"
    override val compareThisVsLast = "This vs Last Month"
    override val comparePrevVsYear = "Same Month Last Year"
    override val compareLast3M = "Last 3M"
    override val compareLast6M = "Last 6M"
    override val compareLast12M = "Last 12M"
    override val compareCustomRange = "Custom Range"
    override val noComparisonBaselineNote = "No baseline data in the prior period for percentage change."
    override val categoryChangesTitle = "Category Deltas"
    override val baselinePeriodLabel = "Baseline"
    override val selectedPeriodLabel = "Current"
    override val drilldownTransactionsTitle = "Matching Transactions"
    override val noMatchingTxInDrilldown = "No transactions recorded in this slice."
    override val txCountSuffix = "txns"
    override val snapshotArchivedNote = "Showing permanent saved snapshot"
    override val settingsProfileSection = "Profile & Hisab ID"
    override val settingsFriendsSection = "Friends & Permissions"
    override val settingsAppearanceSection = "Language & Appearance"
    override val settingsBudgetSection = "Budget Preferences"
    override val settingsNotificationsSection = "Notifications"
    override val settingsBackupSyncSection = "Backup & Sync"
    override val displayNameLabel = "Display Name"
    override val changePhotoLabel = "Change Photo"
    override val removePhotoLabel = "Remove Photo"
    override val avatarUpdatedMsg = "Profile picture updated"
    override val avatarRemovedMsg = "Profile picture removed"
    override val hisabIdLabel = "Hisab ID"
    override val copyHisabIdLabel = "Copy ID"
    override val hisabIdCopiedMsg = "Hisab ID copied"
    override val hisabIdSignInNote = "Sign in with Google to generate and share your unique Hisab ID with friends."
    override val claimHisabIdAction = "Generate Hisab ID"
    override val searchHisabIdHint = "Enter friend's exact Hisab ID"
    override val findUserAction = "Find"
    override val noUserFoundById = "No user found for that Hisab ID (or access blocked)."
    override val sendFriendRequestLabel = "Add Friend"
    override val friendRequestSentMsg = "Friend request sent"
    override val incomingRequestsTitle = "Incoming Requests"
    override val outgoingRequestsTitle = "Sent Requests"
    override val friendsListTitle = "Friends"
    override val noFriendsYet = "No friends added yet. Search by exact Hisab ID to connect."
    override val acceptLabel = "Accept"
    override val rejectLabel = "Decline"
    override val unfriendLabel = "Unfriend"
    override val blockUserLabel = "Block"
    override val unblockUserLabel = "Unblock"
    override val blockedUsersTitle = "Blocked Users"
    override val monitoringToggleLabel = "Allow Friend Monitoring"
    override val monitoringToggleDesc = "Off by default. Lets approved friends view only selected shared scopes."
    override val monitoringNeverPrivateNote = "Private wallets, personal transactions, and income are NEVER shared."
    override val requestMonitoringLabel = "Request Access"
    override val monitoringDisabledByPeer = "Monitoring disabled by this user"
    override val monitoringScopesTitle = "Permitted Read-Only Scopes"
    override val scopeSharedGroups = "Shared Expense Groups"
    override val scopeSharedBudgets = "Shared Budgets"
    override val scopeSharedSummaries = "Selected Period Summaries"
    override val activeViewersTitle = "Friends With Read-Only Access"
    override val revokeAccessLabel = "Revoke"
    override val pendingMonitorRequestsTitle = "Monitoring Access Requests"
    override val sharedWithMeTitle = "Shared With Me"
    override val viewSharedSummaryLabel = "View Shared Data"
    override val monitoringAuditLogsTitle = "Permission Audit Log"
    override val noAuditLogsYet = "No permission or viewing events recorded yet."
    override val notificationsBillsLabel = "Upcoming Bill Reminders"
    override val notificationsBudgetsLabel = "Budget Pace & Limit Alerts"
    override val notificationsSocialLabel = "Friend & Permission Alerts"
    override val notificationsConfigSaved = "Notification preferences saved"
    override val refreshSocialAction = "Refresh"
    override val monitoringStatusUpdated = "Monitoring permissions updated"
    override val splitterTabQuick = "Quick Split"
    override val splitterTabGroups = "Groups"
    override val createGroupTitle = "Create Shared Group"
    override val groupNameLabel = "Group Name"
    override val groupNameRequiredError = "Enter a group name"
    override val twoPersonSplitLabel = "2-Person"
    override val multiMemberGroupLabel = "Group"
    override val createGroupAction = "Create Group"
    override val addMemberAction = "Add Member"
    override val memberNameLabel = "Member Name"
    override val memberRoleOwner = "OWNER"
    override val memberRoleMember = "MEMBER"
    override val cannotRemoveUnsettledMsg = "Settle member's balance before removing"
    override val splitEqualLabel = "Equal"
    override val splitCustomLabel = "Custom Shares"
    override val customSharesMismatchError = "Custom shares must add up to the exact total"
    override val totalPaidLabel = "Paid"
    override val yourShareLabel = "Owed"
    override val netBalanceLabel = "Net"
    override val unsettledLabel = "Unsettled"
    override val recordSettlementAction = "Record Settlement"
    override val settlementAmountLabel = "Settlement Amount"
    override val settlementNoteLabel = "Note (optional)"
    override val fromMemberLabel = "Paid by (From)"
    override val toMemberLabel = "Paid to (To)"
    override val balanceAdjustmentAction = "Adjust Balance"
    override val adjustmentReasonLabel = "Reason (required)"
    override val adjustmentDeltaLabel = "Adjustment (+ / −)"
    override val adjustmentAuditTitle = "Adjustment Audit Log"
    override val adjustmentReasonRequiredError = "Enter a reason for the balance adjustment"
    override val groupTotalSpendLabel = "Group Total"
    override val groupMembersTitle = "Members & Balances"
    override val groupExpensesTitle = "Group Expenses"
    override val groupSettlementsTitle = "Recorded Settlements"
    override val noSharedGroupsHint = "Create a 2-person or multi-member group to track ongoing shared expenses, exact shares, settlements, and audit logs."
    override val addFromFriendsLabel = "Add from Friends"
    override val memberRemovedMsg = "Member removed"
    override val settlementRecordedMsg = "Settlement recorded"
    override val adjustmentRecordedMsg = "Balance adjustment logged"
    override val ownerOnlyActionMsg = "Only the group owner can remove members"
    override val notificationCenterTitle = "Notifications"
    override val filterAll = "All"
    override val filterUnread = "Unread"
    override val markRead = "Mark read"
    override val markAllRead = "Mark all read"
    override val clearAllNotifications = "Clear all"
    override val clearNotificationsConfirm = "Clear all notification history? Your active reminders will stay scheduled."
    override val quietHoursActiveBanner = "Quiet hours are active — non-urgent alerts are held quietly."
    override val notifPermissionTitle = "Stay on top of your money"
    override val notifPermissionBenefitBody = "Allow notifications so Hisab can send your daily logging nudge, upcoming bill alerts, goal milestones, and friendly reminders from friends—even when the app is closed."
    override val enableNotificationsAction = "Enable Notifications"
    override val openSystemSettingsAction = "Open Settings"
    override val notifPermissionDeniedNote = "Notifications are turned off in device settings. Hisab still works normally—turn them on anytime for outside-app reminders."
    override val muteSenderAction = "Mute reminders from sender"
    override val unmuteSenderAction = "Unmute sender"
    override val senderMutedMsg = "Reminders from this friend are muted"
    override val senderUnmutedMsg = "Reminders from this friend are unmuted"
    override val blockSenderAction = "Block sender"
    override val emptyNotificationsHint = "You're all caught up! Smart reminders, milestones, and friend nudges will appear here."
    override val notifCatDailyEntry = "Daily Entry"
    override val notifCatBills = "Bills"
    override val notifCatDebts = "Debts"
    override val notifCatGoals = "Goals"
    override val notifCatBudgets = "Budgets"
    override val notifCatMonthly = "Monthly"
    override val notifCatFriend = "Friends"
    override val notifyDailyEntryLabel = "Daily expense-entry reminder"
    override val notifyDailyTimeLabel = "Daily reminder time"
    override val notifyDailyFrequencyLabel = "Frequency"
    override val freqDaily = "Every day"
    override val freqWeekdays = "Weekdays"
    override val freqWeekly = "Weekly"
    override val notifyDebtsLabel = "Debt & receivable reminders"
    override val notifyGoalsLabel = "Savings goal milestones"
    override val notifyMonthlySummaryLabel = "Monthly closing & summary"
    override val notifyFriendRemindersLabel = "Friend money reminders"
    override val quietHoursTitle = "Quiet hours (Do Not Disturb)"
    override val quietHoursSubtitle = "Pause alert sounds and pop-ups during your chosen sleep or focus hours."
    override val quietHoursStartLabel = "Starts"
    override val quietHoursEndLabel = "Ends"
    override val sendTestNotificationAction = "Send test notification"
    override val testNotificationSentMsg = "Test notification sent"
    override val testNotificationDeniedMsg = "Allow notification permission first to preview alerts outside the app"
    override val notifBestEffortNote = "Delivery timing depends on Android battery optimization and system settings. Cross-device closed-app push delivery requires a deployed server-side Cloud Function."
    override val companionNextTip = "Another tip"
    override val companionTitle = "Hisab Companion"
    override val friendlyReminderAction = "Friendly reminder"
    override val reminderToPrefix = "To:"
    override val reminderLinkAccountHint = "Add this friend using their Hisab ID in Settings → Friends to send an in-app reminder directly."
    override val reminderPreviewLabel = "Message preview"
    override val sendReminderNow = "Send reminder"
    override val reminderSentSuccess = "Friendly reminder sent!"
    override val reminderCooldownError = "You already sent a reminder for this recently. Please wait 24 hours."
    override val reminderDailyLimitError = "Daily limit reached (5 friend reminders per day). Try again tomorrow."
    override val reminderBlockedError = "Unable to send reminder to this user."
    override val reminderSignInRequired = "Sign in with Google to send friend reminders."
    override val reminderCustomMessageLabel = "Add a short friendly note (optional)"
    override val mutedBadgeLabel = "Muted"
    override val openNotificationCenterAction = "Open Notification Center"
    override val notifTimePickerTitle = "Choose daily reminder time"
    override val notifPermissionLater = "Not now"
    override val studentPocketMoneyLabel = "Pocket Money"
    override val studentDailySpendLabel = "Daily Spend"
    override val studentRemainingBudgetLabel = "Left to Spend"
    override val studentSavingsTotalLabel = "Saved So Far"
    override val proSavingsRateLabel = "Savings Rate"
    override val proDailyRunRateLabel = "Daily Run-Rate"
    override val proLiquidityLabel = "Liquid Assets"
    override val proAccountsActiveLabel = "Active Accounts"
    override val proCustomizeDashboard = "Customize layout"
    override val proCustomizeDashboardSubtitle = "Show or hide sections on your Professional dashboard. Your data always stays intact."
    override val proResetLayout = "Reset default"
    override val proAnalyticsHeaderTag = "Executive Analytics"
    override val studentSimpleInsightsTag = "Easy Money Snapshot"
    override val personalOverviewTag = "Monthly Harmony"
    override val modeSwitchingToLabel = "Switching to"
    override val modeDataSafeNote = "All accounts & records preserved"
}

object BanglaStrings : HisabStrings {
    override val language = AppLanguage.BN
    override val appTitle = "Hisab-হিসাব"
    override val tagline = "প্রতিটি টাকার হিসাব রাখুন।"
    override val creatorBy = "Edgar"
    override val studioName = "EDGARWORKS"
    override val greetingMorning = "শুভ সকাল"
    override val greetingAfternoon = "শুভ দুপুর"
    override val greetingEvening = "শুভ সন্ধ্যা"
    override val greetingNight = "শুভ রাত্রি"
    override val notificationsTitle = "সতর্কতা ও রিমাইন্ডার"
    override val noNotifications = "সব ঠিক আছে—এই মুহূর্তে কোনো বকেয়া বিল বা বাজেট সতর্কতা নেই।"
    override val navHome = "হোম"
    override val navLedger = "লেনদেন"
    override val navPlan = "পরিকল্পনা"
    override val navInsights = "বিশ্লেষণ"
    override val insightsPageTitle = "আর্থিক বিশ্লেষণ"
    override val navJournal = "ডায়েরি"
    override val navMore = "আরও"
    override val save = "সংরক্ষণ"
    override val cancel = "বাতিল"
    override val delete = "মুছুন"
    override val edit = "সম্পাদনা"
    override val add = "যোগ করুন"
    override val close = "বন্ধ"
    override val done = "সম্পন্ন"
    override val skip = "এড়িয়ে যান"
    override val next = "পরবর্তী"
    override val back = "ফিরে যান"
    override val confirm = "নিশ্চিত করুন"
    override val undo = "ফিরিয়ে আনুন"
    override val search = "খুঁজুন"
    override val all = "সব"
    override val today = "আজ"
    override val yesterday = "গতকাল"
    override val thisMonth = "এই মাস"
    override val reset = "রিসেট"
    override val duplicate = "কপি করুন"
    override val share = "শেয়ার"
    override val exportCsv = "CSV এক্সপোর্ট"
    override val importCsv = "CSV ইম্পোর্ট"
    override val optional = "ঐচ্ছিক"
    override val loading = "লোড হচ্ছে..."
    override val retry = "আবার চেষ্টা"
    override val otherCategory = "অন্যান্য"
    override val perDaySuffix = "/দিন"
    override val onboardingTitle1 = "তাৎক্ষণিক আর্থিক স্বচ্ছতা"
    override val onboardingBody1 = "ক্যাশ, bKash, Nagad, Rocket, ব্যাংক ও কার্ডের প্রতিটি টাকার নির্ভুল হিসাব রাখুন।"
    override val onboardingTitle2 = "বাজেট ও খরচের সীমা"
    override val onboardingBody2 = "দৈনিক খরচের জন্য উপলব্ধ টাকা, ক্যাটাগরি সতর্কতা, নিয়মিত পেমেন্ট এবং সঞ্চয়ের লক্ষ্য।"
    override val onboardingTitle3 = "অফলাইন-ফার্স্ট ও সুরক্ষিত"
    override val onboardingBody3 = "ইন্টারনেট ছাড়াই ব্যবহার করুন। Google দিয়ে সিঙ্ক করুন অথবা অতিথি হিসেবে এখনই শুরু করুন।"
    override val chooseLanguage = "ভাষা / Language"
    override val chooseCurrency = "ডিফল্ট মুদ্রা"
    override val chooseTheme = "থিম"
    override val chooseStartingAccount = "প্রাথমিক অ্যাকাউন্ট"
    override val continueWithGoogle = "Google দিয়ে চালিয়ে যান"
    override val continueAsGuest = "অতিথি হিসেবে শুরু করুন"
    override val guestModeNote = "সাইন ইন না করা পর্যন্ত আপনার সব তথ্য শুধু এই ডিভাইসেই থাকবে।"
    override val signedInAs = "সাইন ইন করা অ্যাকাউন্ট"
    override val guestModeActive = "অতিথি মোড (শুধু ডিভাইসে)"
    override val signOut = "সাইন আউট"
    override val deleteAccount = "অ্যাকাউন্ট ও ডেটা মুছুন"
    override val deleteAccountConfirm = "এতে আপনার এই ডিভাইসের সব তথ্য মুছে যাবে এবং আপনি সাইন আউট হয়ে যাবেন। এগোবেন কি?"
    override val syncNow = "সিঙ্ক করুন"
    override val syncedStatus = "ক্লাউডে সিঙ্ক হয়েছে"
    override val offlineOnlyStatus = "অফলাইন মোড (শুধু ডিভাইসে)"
    override val migrateGuestData = "ডিভাইসের হিসাব Google-এ সিঙ্ক করুন"
    override val migrateGuestSuccess = "সব হিসাব আপনার Google অ্যাকাউন্টে সিঙ্ক হয়েছে।"
    override val totalBalance = "মোট ব্যালেন্স"
    override val combinedContext = "সব ক্যাশ ও ওয়ালেটের মোট"
    override val safeToSpendDaily = "খরচের জন্য উপলব্ধ টাকা (দৈনিক)"
    override val safeToSpendTitle = "খরচের জন্য উপলব্ধ টাকার হিসাব"
    override val safeToSpendDisclaimer = "চলতি মাসের বাকি দিনগুলোর জন্য ক্যাশ ও ওয়ালেট ব্যালেন্স থেকে আগামী ৩০ দিনের অপরিশোধিত বিল ও সঞ্চয় বাদ দিয়ে আনুমানিক হিসাব।"
    override val spendingOverview = "খরচের সারসংক্ষেপ"
    override val weeklyChartTitle = "৭ দিনের খরচ"
    override val monthlyBudgetUsage = "মাসিক বাজেটের ব্যবহার"
    override val income = "আয়"
    override val expense = "খরচ"
    override val transfer = "টাকা স্থানান্তর"
    override val transferShort = "স্থানান্তর"
    override val netFlow = "নিট আয়-ব্যয়"
    override val quickActions = "দ্রুত এন্ট্রি"
    override val quickExpense = "খরচ"
    override val quickIncome = "আয়"
    override val quickTransfer = "স্থানান্তর"
    override val quickScan = "রসিদ"
    override val quickVoice = "ভয়েস"
    override val accountsTitle = "অ্যাকাউন্ট ও ওয়ালেট"
    override val budgetSnapshot = "মাসিক বাজেট"
    override val smartInsights = "আর্থিক বিশ্লেষণ"
    override val recentTransactions = "সাম্প্রতিক লেনদেন"
    override val seeAll = "সব দেখুন"
    override val addFirstTransaction = "প্রথম লেনদেন যোগ করুন"
    override val noTransactionsTitle = "এখনো কোনো লেনদেন নেই"
    override val noTransactionsBody = "লাইভ ব্যালেন্স ও বিশ্লেষণ দেখতে আপনার প্রথম খরচ, আয় বা টাকা স্থানান্তর যোগ করুন।"
    override val privacyHidden = "••••••"
    override val upcomingBills = "আসন্ন বিল"
    override val daysLeft = "দিন বাকি"
    override val liquidBalance = "ক্যাশ ও ওয়ালেট ব্যালেন্স"
    override val committedBills = "অপরিশোধিত বিল (৩০ দিন)"
    override val savingsReserved = "সঞ্চয়ের রিজার্ভ"
    override val txExpense = "খরচ"
    override val txIncome = "আয়"
    override val txTransfer = "স্থানান্তর"
    override val txRefund = "রিফান্ড"
    override val txAdjustment = "সমন্বয়"
    override val txDebtReceived = "ধার গ্রহণ"
    override val txDebtRepayment = "ধার পরিশোধ"
    override val txCardPayment = "কার্ড বিল"
    override val newTransaction = "নতুন লেনদেন"
    override val editTransaction = "লেনদেন সম্পাদনা"
    override val amount = "টাকার পরিমাণ"
    override val expressionHint = "০ অথবা 120+85*2"
    override val category = "ক্যাটাগরি"
    override val account = "অ্যাকাউন্ট"
    override val toAccount = "গন্তব্য অ্যাকাউন্ট"
    override val description = "বিবরণ"
    override val merchant = "দোকান / প্রাপক"
    override val notes = "নোট"
    override val dateAndTime = "তারিখ ও সময়"
    override val currency = "মুদ্রা"
    override val exchangeRate = "বিনিময় হার"
    override val attachReceipt = "রসিদের ছবি যুক্ত করুন"
    override val receiptAttached = "রসিদের ছবি ফোনে যুক্ত হয়েছে"
    override val receiptScanNote = "ছবিটি আপনার ফোনেই সুরক্ষিত থাকবে। উপরে রসিদের সঠিক পরিমাণ লিখে মিলিয়ে নিন।"
    override val voiceEntryTitle = "ভয়েস এন্ট্রি"
    override val voiceListeningHint = "বলুন বা লিখুন: \"আজকে খাবারের জন্য ২৫০ টাকা খরচ\""
    override val voiceDraftBanner = "খসড়া তৈরি হয়েছে—সংরক্ষণের আগে মিলিয়ে নিন"
    override val voiceParseButton = "তথ্য সাজান"
    override val transactionSaved = "লেনদেন সংরক্ষিত হয়েছে"
    override val transactionDeleted = "লেনদেন মুছে ফেলা হয়েছে"
    override val invalidAmount = "সঠিক টাকার পরিমাণ লিখুন"
    override val selectAccount = "একটি অ্যাকাউন্ট নির্বাচন করুন"
    override val listView = "তালিকা"
    override val calendarView = "ক্যালেন্ডার"
    override val searchTransactions = "দোকান, বিবরণ বা ক্যাটাগরি খুঁজুন..."
    override val filterAllAccounts = "সব অ্যাকাউন্ট"
    override val filterAllCategories = "সব ক্যাটাগরি"
    override val sortNewest = "সর্বশেষ আগে"
    override val sortAmountHigh = "বেশি থেকে কম"
    override val noFilterMatches = "কোনো লেনদেন পাওয়া যায়নি"
    override val clearFilters = "ফিল্টার মুছুন"
    override val tabBudgets = "বাজেট"
    override val tabBills = "বিল"
    override val tabDebts = "দেনা-পাওনা"
    override val tabGoals = "সঞ্চয়"
    override val zeroBasedMode = "জিরো-বেসড বাজেটিং"
    override val assigned = "বরাদ্দকৃত"
    override val unassigned = "বরাদ্দ হয়নি"
    override val spent = "খরচ"
    override val remaining = "অবশিষ্ট"
    override val remainingBalance = "অবশিষ্ট ব্যালেন্স"
    override val budgetHealthy = "বাজেটের মধ্যে"
    override val budgetApproaching = "সীমার কাছাকাছি"
    override val budgetExceeded = "সীমা ছাড়িয়েছে"
    override val fixedGroup = "স্থায়ী"
    override val flexibleGroup = "পরিবর্তনশীল"
    override val nonMonthlyGroup = "অনিয়মিত"
    override val addBudget = "বাজেট তৈরি করুন"
    override val budgetLimit = "মাসিক সীমা"
    override val addBill = "নিয়মিত বিল যোগ করুন"
    override val monthlyCost = "আনুমানিক মাসিক"
    override val annualCost = "আনুমানিক বার্ষিক"
    override val markPaid = "পরিশোধিত"
    override val paid = "পরিশোধিত"
    override val paused = "স্থগিত"
    override val overdue = "বকেয়া"
    override val dueDate = "পরিশোধের তারিখ"
    override val addDebt = "দেনা-পাওনা যোগ করুন"
    override val owedToYou = "পাওনা"
    override val youOwe = "দেনা"
    override val lent = "দিয়েছি"
    override val borrowed = "নিয়েছি"
    override val recordRepayment = "পরিশোধ করুন"
    override val settled = "নিষ্পত্তি হয়েছে"
    override val personName = "ব্যক্তির নাম"
    override val creditCards = "ক্রেডিট কার্ড"
    override val creditLimit = "সীমা"
    override val availableCredit = "উপলব্ধ"
    override val outstanding = "বকেয়া"
    override val addGoal = "নতুন সঞ্চয়ের লক্ষ্য"
    override val targetAmount = "লক্ষ্যমাত্রা"
    override val contribute = "জমা দিন"
    override val withdraw = "উত্তোলন"
    override val completed = "সম্পন্ন"
    override val timeframeWeek = "সপ্তাহ"
    override val timeframeMonth = "মাস"
    override val timeframe3M = "৩ মাস"
    override val timeframe6M = "৬ মাস"
    override val timeframeYear = "বছর"
    override val incomeVsExpense = "আয় বনাম খরচ"
    override val spendingTrend = "খরচের ধারা"
    override val categoryBreakdown = "ক্যাটাগরি অনুযায়ী খরচ"
    override val accountDistribution = "অ্যাকাউন্ট ভিত্তিক বণ্টন"
    override val tapSegmentHint = "মোট ও শতাংশ দেখতে যেকোনো ক্যাটাগরিতে ট্যাপ করুন"
    override val insufficientAnalyticsTitle = "এই সময়কালে পর্যাপ্ত তথ্য নেই"
    override val insufficientAnalyticsBody = "আয়-ব্যয়ের ধারা ও ক্যাটাগরি বিশ্লেষণ দেখতে এই সময়ে কিছু লেনদেন যোগ করুন।"
    override val cashFlowForecast = "আগামী ৩০ দিনের পূর্বাভাস"
    override val confirmed = "নিশ্চিত"
    override val estimated = "আনুমানিক"
    override val forecastDisclaimer = "নির্ধারিত বিল ও সাম্প্রতিক গড় খরচের ভিত্তিতে তৈরি—এটি নিশ্চিত হিসাব নয়।"
    override val reportBuilder = "স্টেটমেন্ট ও টুলস"
    override val exportStatement = "স্টেটমেন্ট এক্সপোর্ট (CSV)"
    override val sharedSettlement = "যৌথ খরচ বিভাজক"
    override val sharedSettlementSubtitle = "ভ্রমণ বা বাসার যৌথ খরচ ভাগ করে কে কাকে কত দেবেন সহজেই হিসাব করুন"
    override val openSplitter = "যৌথ খরচ বিভাজক খুলুন"
    override val addMemberExpense = "যৌথ খরচ যোগ করুন"
    override val settlementPlan = "হিসাব নিষ্পত্তির পরামর্শ"
    override val noSettlementNeeded = "সবার হিসাব পরিশোধিত রয়েছে।"
    override val journalTitle = "আর্থিক ডায়েরি"
    override val journalSubtitle = "আপনার প্রতিদিনের আর্থিক সিদ্ধান্তের নোট"
    override val newJournalEntry = "নতুন নোট"
    override val entryTitle = "শিরোনাম"
    override val reflectionHint = "আজকের খরচ বা সঞ্চয়ে কী প্রভাব ফেলল?"
    override val linkTransaction = "লেনদেন যুক্ত করুন (ঐচ্ছিক)"
    override val monthlyReflections = "টি নোট"
    override val emptyJournal = "এখনো কোনো নোট নেই। আপনার হিসাবের পাশে প্রতিদিনের ভাবনা লিখে রাখুন।"
    override val moodCalm = "স্বস্তি"
    override val moodMindful = "সচেতন"
    override val moodProud = "গর্বিত"
    override val moodCautious = "সতর্ক"
    override val settings = "সেটিংস"
    override val appearance = "থিম ও চেহারা"
    override val themeSystem = "ডিভাইস"
    override val themeLight = "লাইট"
    override val themeDark = "ডার্ক"
    override val themeSystemMode = "ডিভাইসের সেটিং অনুসরণ করুন"
    override val themeLightMode = "লাইট মোড"
    override val themeDarkMode = "ডার্ক মোড"
    override val accentColor = "প্রধান রঙ"
    override val banglaDigits = "বাংলা সংখ্যা (১২৩)"
    override val privacySecurity = "গোপনীয়তা ও নিরাপত্তা"
    override val privacyMode = "ব্যালেন্স লুকান"
    override val privacyModeDesc = "সব স্ক্রিনে টাকার পরিমাণ আড়াল করুন"
    override val appLockPin = "৪ সংখ্যার অ্যাপ PIN"
    override val setPin = "PIN সেট করুন"
    override val removePin = "PIN মুছুন"
    override val enterPin = "আপনার ৪ সংখ্যার PIN লিখুন"
    override val wrongPin = "ভুল PIN। আবার চেষ্টা করুন।"
    override val manageAccounts = "অ্যাকাউন্ট ও ওয়ালেট"
    override val addAccount = "অ্যাকাউন্ট যোগ করুন"
    override val accountName = "অ্যাকাউন্টের নাম"
    override val openingBalance = "শুরুর ব্যালেন্স"
    override val manualTrackingNote = "এগুলো শুধু হিসাব রাখার নাম—কোনো ব্যাংক পাসওয়ার্ড বা PIN চাওয়া হয় না।"
    override val backupRestore = "ব্যাকআপ ও ইম্পোর্ট"
    override val exportJsonBackup = "ব্যাকআপ এক্সপোর্ট (JSON)"
    override val csvImportCenter = "লেনদেন ইম্পোর্ট (CSV)"
    override val importPreview = "ইম্পোর্ট প্রিভিউ"
    override val importConfirm = "সঠিক তথ্য ইম্পোর্ট করুন"
    override val duplicatesSkipped = "টি ডুপ্লিকেট বাদ দেওয়া হয়েছে"
    override val aboutTitle = "Hisab-হিসাব সম্পর্কে"
    override val aboutDescription = "EdgarWorks-এর নির্মিত একটি সহজ, দ্বিভাষিক ও অফলাইন-ফার্স্ট ব্যক্তিগত হিসাব ও আর্থিক ডায়েরি অ্যাপ।"
    override val localOnlyNotice = "মূল আর্থিক ফিচারগুলো সম্পূর্ণ বিজ্ঞাপনমুক্ত ও ব্যক্তিগত।"
    override val rewardsNote = "আপনার ব্যক্তিগত হিসাব, বাজেট ও আর্থিক বিশ্লেষণ সর্বদা গোপন ও সুরক্ষিত থাকে।"
    override val moreHubTitle = "আরও"
    override val moreHubSubtitle = "পরিকল্পনা, অ্যাকাউন্ট, ডায়েরি ও সেটিংস"
    override val moreSectionTools = "আর্থিক টুলস"
    override val moreSectionSystem = "অ্যাকাউন্ট ও পছন্দসমূহ"
    override val planAndBudgetsDesc = "মাসিক বাজেট, বিল, দেনা-পাওনা ও সঞ্চয়"
    override val journalDesc = "লেনদেনের সাথে যুক্ত ব্যক্তিগত নোট"
    override val accountsAndWalletsDesc = "ক্যাশ, bKash, Nagad, Rocket, ব্যাংক ও কার্ড"
    override val recurringPaymentsTitle = "নিয়মিত পেমেন্ট"
    override val recurringPaymentsDesc = "সাবস্ক্রিপশন, বাসা ভাড়া ও নির্ধারিত বিল"
    override val sharedExpensesDesc = "ভ্রমণ ও বাসার যৌথ খরচ ভাগ করুন"
    override val settingsDesc = "থিম, বাংলা সংখ্যা, PIN লক ও ক্লাউড ব্যাকআপ"
    override val vsPreviousPeriod = "আগের সময়ের তুলনায়"
    override val budgetPerformance = "বাজেটের অগ্রগতি"
    override val tapPointInspect = "বিস্তারিত দেখতে যেকোনো অংশে ট্যাপ করুন"
    override val noBudgetsTitle = "কোনো বাজেট নেই"
    override val noBudgetsBody = "দৈনিক খরচের সীমা জানতে একটি মাসিক বাজেট তৈরি করুন।"
    override val noBillsTitle = "কোনো নিয়মিত বিল নেই"
    override val noBillsBody = "বাসা ভাড়া, ইন্টারনেট বা সাবস্ক্রিপশন যোগ করলে পরিশোধের তারিখ মনে থাকবে।"
    override val noDebtsTitle = "কোনো দেনা-পাওনা নেই"
    override val noDebtsBody = "কাউকে টাকা ধার দিলে বা কারও থেকে নিলে তা পরিষ্কারভাবে লিখে রাখুন।"
    override val noGoalsTitle = "কোনো সঞ্চয়ের লক্ষ্য নেই"
    override val noGoalsBody = "জরুরি তহবিল, ভ্রমণ বা বড় কেনাকাটার জন্য লক্ষ্য নির্ধারণ করুন।"
    override val noAccountsTitle = "কোনো অ্যাকাউন্ট নেই"
    override val noAccountsBody = "হিসাব শুরু করতে ক্যাশ, মোবাইল ওয়ালেট বা ব্যাংক অ্যাকাউন্ট যোগ করুন।"
    override val syncErrorTitle = "ক্লাউড সিঙ্ক স্থগিত"
    override val syncErrorBody = "আপনার তথ্য অফলাইনে নিরাপদ রয়েছে। ইন্টারনেট সংযোগ হলে আবার চেষ্টা করুন।"
    override val saveAndAddAnother = "সংরক্ষণ ও নতুন"
    override val savedSuccessFeedback = "হিসাবে সংরক্ষিত হয়েছে"
    override val calculator = "ক্যালকুলেটর"
    override val syncSuccessShort = "সিঙ্ক হয়েছে"
    override val reducedMotion = "অ্যানিমেশন কমান"
    override val reducedMotionDesc = "অ্যাপজুড়ে অ্যানিমেশন ও ট্রানজিশন সীমিত রাখুন"
    override val biometricLock = "ফিঙ্গারপ্রিন্ট লক"
    override val biometricLockDesc = "ফিঙ্গারপ্রিন্ট বা বায়োমেট্রিক্স দিয়ে অ্যাপ খুলুন"
    override val unlockWithFingerprint = "ফিঙ্গারপ্রিন্ট দিয়ে খুলুন"
    override val biometricPromptTitle = "Hisab-হিসাব আনলক করুন"
    override val biometricPromptSubtitle = "অ্যাপটি খুলতে আপনার ফিঙ্গারপ্রিন্ট যাচাই করুন"
    override val usePinFallback = "PIN ব্যবহার করুন"
    override val biometricNotEnrolled = "এই ডিভাইসে কোনো ফিঙ্গারপ্রিন্ট সেট করা নেই। ফোনের Security সেটিংস থেকে যুক্ত করুন।"
    override val biometricUnavailable = "এই ডিভাইসে ফিঙ্গারপ্রিন্ট সেন্সর নেই।"
    override val biometricFailedTryAgain = "যাচাই সম্পন্ন হয়নি। আবার চেষ্টা করতে ট্যাপ করুন।"
    override val allAccountsLabel = "সব অ্যাকাউন্ট"
    override val period7Days = "৭ দিন"
    override val period30Days = "৩০ দিন"
    override val monthlyChartTitle = "৩০ দিনের খরচ"
    override val toggleTableView = "টেবিল ও চার্ট বদল"
    override val categoryComparison = "ক্যাটাগরি তুলনা"
    override val donutView = "ডোনাট"
    override val barView = "বার"
    override val changePin = "PIN পরিবর্তন"
    override val pinFourDigitsError = "৪ সংখ্যার PIN লিখুন"
    override val accountNameRequired = "অ্যাকাউন্টের নাম লিখুন"
    override val pasteCsvRows = "CSV সারি পেস্ট করুন"
    override val csvFormatPlaceholder = "তারিখ,ধরন,পরিমাণ,মুদ্রা,ক্যাটাগরি,বিবরণ,দোকান"
    override val dataCleared = "সব তথ্য মুছে ফেলা হয়েছে"
    override val membersLabel = "সদস্যদের নাম (কমা দিয়ে)"
    override val membersPlaceholder = "যেমন: রাফি, নাদিয়া"
    override val paidByLabel = "পরিশোধ করেছেন"
    override val sharedExpenseDefaultTitle = "যৌথ খরচ"
    override val membersRequiredError = "অন্তত ১ জন সদস্যের নাম লিখুন"
    override val journalContentRequired = "শিরোনাম বা আপনার ভাবনা লিখুন"
    override val splitterEmptyHint = "কে কাকে কত দেবেন তা হিসাব করতে উপরে সদস্য ও খরচ যোগ করুন।"
    override val holdToDelete = "মুছতে চেপে ধরুন"
    override val holdToConfirmHint = "নিশ্চিত করতে চেপে ধরে রাখুন। আগেই ছাড়লে বাতিল হবে।"
    override val favorite = "প্রিয়তে রাখুন"
    override val unfavorite = "প্রিয় থেকে সরান"
    override val moreOptions = "আরও অপশন"
    override val viewSafeToSpend = "দৈনিক খরচের সীমা"
    override val quickAddForAccount = "দ্রুত লেনদেন যোগ করুন"
    override val savingLabel = "সংরক্ষণ হচ্ছে..."
    override val failedRetryLabel = "আবার চেষ্টা করুন"
    override val themeStudioTitle = "থিম ও ডিজাইন স্টুডিও"
    override val themeStudioDesc = "থিম স্টুডিও, ফন্ট লাইব্রেরি ও সিগনেচার অ্যানিমেশন"
    override val rewardsCenterTitle = "রিওয়ার্ডস সেন্টার"
    override val rewardsCenterDesc = "ঐচ্ছিক বিজ্ঞাপন দেখে থিম ও ফন্ট আনলক করুন"
    override val tabThemes = "থিম"
    override val tabFonts = "ফন্ট"
    override val tabRewards = "রিওয়ার্ড"
    override val previewLabel = "প্রিভিউ"
    override val applyLabel = "চালু করুন"
    override val appliedLabel = "চালু আছে"
    override val unlockedLabel = "আনলক করা"
    override val lockedLabel = "লক করা"
    override val watchAdToUnlock = "বিজ্ঞাপন দেখে আনলক"
    override val resetAppearance = "ডিফল্টে ফিরুন"
    override val appearanceResetDone = "হিসাব ক্লাসিক ডিজাইনে ফিরিয়ে নেওয়া হয়েছে"
    override val livePreviewTitle = "লাইভ থিম প্রিভিউ"
    override val samplePreviewBadge = "নমুনা প্রিভিউ · আপনার আসল ডেটা নয়"
    override val previewHome = "হোম"
    override val previewLedger = "লেনদেন"
    override val previewAdd = "যোগ"
    override val previewInsights = "বিশ্লেষণ"
    override val previewMore = "আরও"
    override val fontLibraryTitle = "ফন্ট লাইব্রেরি"
    override val fontLibrarySubtitle = "PurnoPran ও Playtime ডিফল্ট হিসেবে থাকবে। অতিরিক্ত ফন্টগুলো SIL OFL 1.1 লাইসেন্সপ্রাপ্ত।"
    override val fontSampleEn = "Track every Taka with calm precision."
    override val fontSampleBn = "প্রতিটি টাকার হিসাব রাখুন নির্ভুলভাবে।"
    override val fontSampleMoney = "৳ ১২,৪৫০.০০ · +৳৮,৫০০ · −৳৬৪০"
    override val fontResetDefault = "ডিফল্ট ফন্টে ফিরুন"
    override val fontAppliedMsg = "ফন্ট চালু হয়েছে"
    override val themeAppliedMsg = "থিম চালু হয়েছে"
    override val rewardUnlockedMsg = "স্থায়ীভাবে আনলক হয়েছে!"
    override val rewardCancelledMsg = "বিজ্ঞাপন শেষ হওয়ার আগেই বন্ধ হয়েছে। আইটেমটি লক অবস্থায় আছে।"
    override val rewardDuplicateMsg = "এই রিওয়ার্ডটি আগেই পাওয়া গেছে।"
    override val githubFontsNotice = "github.com/realsillysyntax/Hisab থেকে যাচাইকৃত SIL OFL 1.1 ও Apache 2.0 ফন্টগুলো (Inter, Noto Sans Bengali, Tillana, Architects Daughter, Short Stack, Kavivanar, Pompiere, Just Another Hand, Redressed) যুক্ত করা হয়েছে। লাইসেন্সবিহীন ও পুরোনো ANSI ফন্ট বাদ দেওয়া হয়েছে।"
    override val adStatusReady = "বিজ্ঞাপন দেখার জন্য প্রস্তুত"
    override val adStatusLoading = "বিজ্ঞাপন লোড হচ্ছে..."
    override val adStatusShowing = "বিজ্ঞাপন চলছে..."
    override val adStatusUnavailable = "অফলাইনে আছেন বা এই মুহূর্তে বিজ্ঞাপন নেই"
    override val adStatusError = "বিজ্ঞাপন লোড করা যায়নি"
    override val adStatusIdle = "বিজ্ঞাপন আছে কিনা দেখতে রিফ্রেশ করুন"
    override val adTestModeBadge = "AdMob টেস্ট মোড"
    override val adPolicyNotice = "রিওয়ার্ড বিজ্ঞাপন সম্পূর্ণ ঐচ্ছিক। লেনদেন, হিসাব বা সেটআপের সময় কোনো বিজ্ঞাপন দেখানো হয় না এবং মূল ফিচার কখনোই লক করা হয় না।"
    override val unlockedItemsTitle = "আনলক করা সংগ্রহ"
    override val lockedItemsTitle = "আনলক করার জন্য উপলব্ধ"
    override val rewardHistoryTitle = "রিওয়ার্ড ইতিহাস"
    override val rewardHistoryEmpty = "এখনো কোনো রিওয়ার্ড আনলক করা হয়নি। আনলক করা থিম ও ফন্ট এখানে দেখা যাবে।"
    override val openThemeStudio = "থিম স্টুডিও খুলুন"
    override val openRewardsCenter = "রিওয়ার্ডস সেন্টার"
    override val variantLabel = "মোড"
    override val refreshAdLabel = "যাচাই করুন"
    override val oneAdToUnlock = "১টি বিজ্ঞাপন · স্থায়ী"
    override val previewTotalBalanceSample = "মোট ব্যালেন্স (নমুনা)"
    override val previewSampleActivity = "নমুনা লেনদেন"
    override val previewGroceriesTitle = "বাজার ও মুদি"
    override val previewGroceriesSub = "bKash · আজ"
    override val previewSalaryTitle = "মাসিক বেতন"
    override val previewSalarySub = "ব্যাংক · ১ তারিখ"
    override val previewLunchTitle = "দুপুরের খাবার"
    override val previewLunchSub = "ক্যাশ · আজ"
    override val previewTransferTitle = "ওয়ালেটে টাকা স্থানান্তর"
    override val previewTransferSub = "ব্যাংক → Nagad"
    override val previewFreelanceTitle = "ফ্রিল্যান্স পেমেন্ট"
    override val previewFreelanceSub = "ব্যাংক · গতকাল"
    override val previewQuickEntrySample = "নতুন লেনদেন (নমুনা)"
    override val previewChartPalette = "নমুনা চার্ট প্যালেট"
    override val previewThemeSignature = "থিমের বিশেষত্ব"
    override val fontPreviewHeroCaption = "মোট ব্যালেন্স · Total Balance"
    override val fontPreviewIncomeSample = "+৳৬৫,০০০ আয়"
    override val fontPreviewSpentSample = "−৳১৬,৫০০ খরচ"
    override val fontPreviewRowTitle = "দৈনন্দিন বাজার · Groceries"
    override val fontPreviewRowSub = "bKash · আজ সকাল ১০:৩০"
    override val emailSubjectStatement = "Hisab-হিসাব স্টেটমেন্ট"
    override val emailSubjectBackup = "Hisab-হিসাব ব্যাকআপ"
    override val duesAndDebtsTitle = "বকেয়া ও দেনা-পাওনা"
    override val duesAndDebtsDesc = "বিল, লোন ও ক্রেডিট কার্ডের পরিশোধের তারিখ"
    override val upcomingDuesTitle = "আসন্ন ও বকেয়া বিল"
    override val noDuesYet = "কোনো আসন্ন বিল বা বাকি নেই"
    override val noDuesSubtitle = "বিল, লোন বা কার্ডের পরিশোধের তারিখ যোগ করে নিশ্চিন্ত থাকুন।"
    override val dueTodayLabel = "আজই পরিশোধ"
    override val dueSoon7Days = "৭ দিনের মধ্যে"
    override val noDueDate = "তারিখ নির্ধারিত নেই"
    override val addDueBill = "বিল যোগ"
    override val addDueDebt = "দেনা-পাওনা যোগ"
    override val todayOption = "আজ"
    override val in7DaysOption = "+৭ দিন"
    override val in14DaysOption = "+১৪ দিন"
    override val in30DaysOption = "+৩০ দিন"
    override val chooseDate = "তারিখ নির্বাচন"
    override val onboardingWelcomeBadge = "স্মার্ট হিসাব · ইন্টারনেট ছাড়াই চলে"
    override val onboardingSetupTitle = "নিজের মতো সাজিয়ে নিন"
    override val onboardingSetupSubtitle = "মুদ্রা, থিম ও মূল ওয়ালেট বেছে নিয়ে শুরু করুন।"
    override val onboardingFeatureDuesTitle = "কোনো বিল আর মিস হবে না"
    override val onboardingFeatureDuesBody = "আসন্ন বিল, দেনা-পাওনা ও কার্ডের পরিশোধের তারিখ এক নজরেই দেখুন।"

    override fun formatDueInDays(days: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$days") else "$days"
        return if (days == 1) "আগামীকাল পরিশোধ" else "$num দিন পর পরিশোধ"
    }

    override fun formatOverdueDays(days: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$days") else "$days"
        return if (days <= 0) "আজই পরিশোধের শেষ দিন" else "$num দিন দেরি হয়েছে"
    }

    override fun formatCardDueDay(day: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$day") else "$day"
        return "প্রতি মাসের $num তারিখ"
    }

    override fun formatImportedEntries(count: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$count") else "$count"
        return "${num}টি লেনদেন ইম্পোর্ট হয়েছে"
    }

    override fun formatPaidByMembers(payer: String, memberCount: Int, useBanglaDigits: Boolean): String {
        val num = if (useBanglaDigits) MoneyMath.toBanglaDigits("$memberCount") else "$memberCount"
        return "পরিশোধ করেছেন: $payer · $num জন সদস্য"
    }

    override fun formatCollectionUnlocked(unlocked: Int, total: Int, useBanglaDigits: Boolean): String {
        val u = if (useBanglaDigits) MoneyMath.toBanglaDigits("$unlocked") else "$unlocked"
        val t = if (useBanglaDigits) MoneyMath.toBanglaDigits("$total") else "$total"
        return "আনলক সম্পন্ন: $u / $t"
    }

    override fun formatAccountType(accountType: String): String = when (accountType.trim().uppercase()) {
        "CASH" -> "ক্যাশ"
        "BKASH" -> "bKash"
        "NAGAD" -> "Nagad"
        "ROCKET" -> "Rocket"
        "BANK" -> "ব্যাংক"
        "SAVINGS" -> "সঞ্চয়ী হিসাব"
        "CREDIT_CARD" -> "ক্রেডিট কার্ড"
        "CUSTOM" -> "কাস্টম"
        else -> accountType.trim()
            .replace("_", " ")
            .lowercase()
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
            .ifBlank { "কাস্টম" }
    }

    override fun formatSchedule(schedule: String): String = when (schedule.uppercase()) {
        "DAILY" -> "দৈনিক"
        "WEEKLY" -> "সাপ্তাহিক"
        "MONTHLY" -> "মাসিক"
        "QUARTERLY" -> "ত্রৈমাসিক"
        "YEARLY" -> "বার্ষিক"
        else -> schedule
    }

    override fun formatBudgetPeriod(period: String): String = when (period.uppercase()) {
        "DAILY" -> "দৈনিক"
        "WEEKLY" -> "সাপ্তাহিক"
        "MONTHLY" -> "মাসিক"
        "CUSTOM" -> "কাস্টম"
        else -> period
    }

    override fun formatAccentPreset(key: String): String = when (key.lowercase()) {
        "electric" -> "ইলেকট্রিক ব্লু"
        "indigo" -> "ইন্ডিগো"
        "teal" -> "সায়ান টিল"
        "emerald" -> "এমেরাল্ড"
        else -> key
    }

    override val profileOnboardingTitle = "আপনি কীভাবে হিসাব ব্যবহার করবেন?"
    override val profileOnboardingSubtitle = "আপনার জীবনধারার সাথে মানানসই অভিজ্ঞতা বেছে নিন। যেকোনো সময় পরিবর্তন করতে পারবেন।"
    override val profileStudentTitle = "শিক্ষার্থী"
    override val profileStudentBadge = "সহজ ও গোছানো"
    override val profileStudentShortDesc = "পকেট খরচ, পড়াশোনা, খাবার, যাতায়াত ও সঞ্চয়ের লক্ষ্য সহজেই সামলান।"
    override val profileStudentBullet1 = "মাসিক হাতখরচ ও প্রতিদিনের খরচ নিয়ন্ত্রণ"
    override val profileStudentBullet2 = "পড়াশোনা, খাবার ও যাতায়াতের হিসাব"
    override val profileStudentBullet3 = "সহজ বাজেট ও সঞ্চয়ের লক্ষ্য"
    override val profileStudentBullet4 = "নতুনদের জন্য পরিষ্কার ও সহজ ড্যাশবোর্ড"
    override val profileStudentHeroTitle = "হাতখরচ ও ব্যালেন্স"
    override val profileStudentHeroContext = "প্রতিদিনের খরচের সহজ হিসাব"
    override val profileStudentTipTitle = "পুরো মাস নিশ্চিন্তে কাটান"
    override val profileStudentTipBody = "খাবার বা বইয়ের জন্য ছোট একটি মাসিক বাজেট রাখলে হাতখরচ পুরো মাস ভালোভাবে চলবে।"
    override val profileStudentTipCta = "বাজেট দেখুন"
    override val profileStudentEmptyTitle = "আপনার হাতখরচের হিসাব শুরু করুন"
    override val profileStudentEmptyBody = "প্রথম নাস্তা, বাস ভাড়া বা প্রাপ্ত টাকা যোগ করলেই খরচ কোথায় হচ্ছে তা দেখতে পাবেন।"
    override val profileProfessionalTitle = "পেশাজীবী"
    override val profileProfessionalBadge = "সম্পূর্ণ সুবিধা"
    override val profileProfessionalShortDesc = "বিস্তারিত আর্থিক বিশ্লেষণ, একাধিক ওয়ালেট, ফিল্টার, দেনা-পাওনা, বিল ও এক্সপোর্ট।"
    override val profileProfessionalBullet1 = "সম্পূর্ণ আর্থিক ব্যবস্থাপনা ড্যাশবোর্ড"
    override val profileProfessionalBullet2 = "বিস্তারিত বিশ্লেষণ ও CSV/JSON রিপোর্ট"
    override val profileProfessionalBullet3 = "একাধিক ব্যাংক, কার্ড ও মোবাইল ওয়ালেট"
    override val profileProfessionalBullet4 = "উন্নত ফিল্টার ও যৌথ খরচের হিসাব"
    override val profileProfessionalBullet5 = "নিয়মিত পেমেন্ট, দেনা-পাওনা ও সব টুলস"
    override val profileProfessionalHeroContext = "সব অ্যাকাউন্টের মোট উপলব্ধ টাকা"
    override val profileProfessionalTipTitle = "রিপোর্ট ও বকেয়া নিয়মিত দেখুন"
    override val profileProfessionalTipBody = "আসন্ন বিল, দেনা-পাওনা ও মাসিক স্টেটমেন্ট যেকোনো সময় পর্যালোচনা ও এক্সপোর্ট করুন।"
    override val profileProfessionalTipCta = "বকেয়া ও দেনা-পাওনা"
    override val profileProfessionalEmptyBody = "আয়, খরচ বা টাকা স্থানান্তর যোগ করলেই বিস্তারিত আর্থিক বিশ্লেষণ চালু হবে।"
    override val profilePersonalTitle = "ব্যক্তিগত"
    override val profilePersonalBadge = "ভারসাম্যপূর্ণ"
    override val profilePersonalShortDesc = "ওয়ালেট, বিল, মাসিক বাজেট ও সঞ্চয়ের জন্য ভারসাম্যপূর্ণ দৈনন্দিন হিসাব।"
    override val profilePersonalBullet1 = "প্রতিদিনের আয় ও খরচের সহজ হিসাব"
    override val profilePersonalBullet2 = "ওয়ালেট, বিল ও মাসিক বাজেট পরিচালনা"
    override val profilePersonalBullet3 = "সঞ্চয় ও আর্থিক অগ্রগতির খোঁজ"
    override val profilePersonalBullet4 = "সহজ ও ভারসাম্যপূর্ণ ব্যক্তিগত ড্যাশবোর্ড"
    override val profilePersonalTipTitle = "মাসিক বিলের আগে প্রস্তুত থাকুন"
    override val profilePersonalTipBody = "নিয়মিত বিল ও সঞ্চয়ের লক্ষ্য হালনাগাদ রাখলে দৈনিক খরচের সঠিক সীমা জানা যাবে।"
    override val profilePersonalTipCta = "প্ল্যান দেখুন"
    override val profileEducationFocusTitle = "শিক্ষার্থীর প্রয়োজনীয় খরচ"
    override val profileEducationFocusSubtitle = "চলতি মাসের শিক্ষা, খাবার ও যাতায়াত"
    override val profileGoalsSnapshotTitle = "সঞ্চয়ের লক্ষ্য"
    override val profileAllToolsTitle = "সব আর্থিক টুলস"
    override val profileAllToolsDesc = "দেনা-পাওনা, নিয়মিত বিল, যৌথ খরচ, জার্নাল ও রিপোর্ট"
    override val profileSettingsSectionTitle = "ব্যবহারের ধরন (প্রোফাইল)"
    override val profileCurrentLabel = "বর্তমান অভিজ্ঞতা"
    override val profileChangeAction = "পরিবর্তন করুন"
    override val profilePreviewAction = "প্রিভিউ"
    override val profileSwitchSheetTitle = "ব্যবহারের ধরন পরিবর্তন"
    override val profileSwitchSheetSubtitle = "চালু করার আগে এই লেআউটটি দেখে নিন। যেকোনো সময় আবার বদলাতে পারবেন।"
    override val profileConfirmSwitch = "এই মোড চালু করুন"
    override val profileDataSafetyNote = "আপনার কোনো লেনদেন, ওয়ালেট, ব্যালেন্স, বাজেট বা সঞ্চয়ের লক্ষ্য পরিবর্তন বা মুছে যাবে না।"
    override val profilePreviewHeader = "ড্যাশবোর্ডের লাইভ প্রিভিউ"
    override val profilePreviewWidgetsLabel = "ড্যাশবোর্ডে যা আগে থাকবে"
    override val profilePreviewActionsLabel = "দ্রুত কাজ"
    override val profilePreviewCategoriesLabel = "প্রাধান্যপ্রাপ্ত ক্যাটাগরি"
    override val profileAlreadyActive = "এটি চালু আছে"
    override val profileSwitchedToStudent = "শিক্ষার্থী মোড চালু করা হয়েছে"
    override val profileSwitchedToProfessional = "পেশাজীবী মোড চালু করা হয়েছে"
    override val profileSwitchedToPersonal = "ব্যক্তিগত মোড চালু করা হয়েছে"
    override val profileStudentCompactNote = "সহজ সারাংশ দেখানো হচ্ছে। বিস্তারিত বিশ্লেষণ ও CSV এক্সপোর্ট নিচেই পাওয়া যাবে।"
    override val profileContinueCta = "এগিয়ে যান"
    override val profileSelectedBadge = "নির্বাচিত"
    override val profileWidgetHero = "ব্যালেন্স সারাংশ"
    override val profileWidgetEducation = "পড়াশোনা ও খাবার"
    override val profileWidgetGoals = "সঞ্চয়ের লক্ষ্য"
    override val profileWidgetAccounts = "ওয়ালেট"
    override val profileWidgetDues = "বিল ও বকেয়া"
    override val profileWidgetChart = "খরচের চার্ট"
    override val profileWidgetInsights = "স্মার্ট পরামর্শ"
    override val profileWidgetRecent = "সাম্প্রতিক লেনদেন"
    override val profileNoGoalsTitle = "প্রথম সঞ্চয়ের লক্ষ্য ঠিক করুন"
    override val profileNoGoalsCta = "লক্ষ্য যোগ করুন"
    override val accountTypeLabel = "অ্যাকাউন্টের ধরন"
    override val customAccountNameRequired = "কাস্টম অ্যাকাউন্টের নাম লিখুন"
    override val accountNameDuplicateError = "এই নামে একটি অ্যাকাউন্ট ইতিমধ্যেই রয়েছে"
    override val customAccountPlaceholder = "যেমন: উপায়, অফিস ওয়ালেট, ডিপিএস"
    override val autoNamedAccountHint = "ধরন অনুযায়ী নাম দেওয়া হয়েছে — চাইলে বদলাতে পারেন"
    override val clearField = "মুছুন"
    override val budgetPeriodLabel = "বাজেটের মেয়াদ"
    override val budgetScopeLabel = "বাজেটের ধরন"
    override val budgetOverallScope = "সামগ্রিক বাজেট"
    override val budgetStartDateLabel = "শুরুর তারিখ"
    override val budgetEndDateLabel = "শেষের তারিখ"
    override val budgetTotalDaysLabel = "মোট দিন"
    override val budgetDaysRemainingLabel = "বাকি দিন"
    override val budgetOnTrackLabel = "সঠিক পথে"
    override val budgetWatchPaceLabel = "খরচ বাড়ছে"
    override val basicSafeToSpendLabel = "মৌলিক দৈনিক খরচের সীমা"
    override val adjustedSafeToSpendLabel = "সমন্বিত দৈনিক সীমা"
    override val basicSafeFormulaNote = "অবশিষ্ট বাজেট ÷ বাকি দিন"
    override val adjustedSafeFormulaNote = "আসন্ন বিল ও নির্ধারিত পেমেন্ট বাদ দিয়ে হিসাব"
    override val scheduledBillsInWindowLabel = "এই সময়ে নির্ধারিত বিল"
    override val budgetNotesLabel = "বাজেট নোট (ঐচ্ছিক)"
    override val budgetDetailsTitle = "বাজেটের বিস্তারিত ও গতি"
    override val editBudgetTitle = "বাজেট সম্পাদনা"
    override val budgetInvalidDatesError = "শেষের তারিখ অবশ্যই শুরুর তারিখের সমান বা পরের হতে হবে"
    override val budgetAmountLabel = "বাজেটের পরিমাণ"
    override val totalBudgetLabel = "মোট বাজেট"
    override val aiBudgetAssistantTitle = "স্মার্ট বাজেট বিশ্লেষণ"
    override val aiBudgetAnalyzeCta = "বাজেট বিশ্লেষণ করুন"
    override val aiBudgetRefreshCta = "আবার বিশ্লেষণ করুন"
    override val aiBudgetConfidenceHigh = "উচ্চ নির্ভরযোগ্যতা"
    override val aiBudgetConfidenceMedium = "মাঝারি নির্ভরযোগ্যতা"
    override val aiBudgetConfidenceLow = "প্রাথমিক ধারণা"
    override val aiBudgetInsufficientHistoryNote = "এখনো লেনদেনের ইতিহাস কম—আরও কয়েকদিনের হিসাব যোগ হলে পরামর্শ আরও নিখুঁত হবে।"
    override val aiBudgetStreamingLabel = "আপনার খরচের ধারা বিশ্লেষণ হচ্ছে..."
    override val aiBudgetCategoryTipsTitle = "ক্যাটাগরিভিত্তিক পরামর্শ"
    override val aiBudgetAlertsTitle = "খরচের সতর্কতা"
    override val aiBudgetExceedRiskTitle = "বাজেট ছাড়ানোর ঝুঁকি"
    override val aiBudgetDailyGuidanceTitle = "দৈনিক পরামর্শ"
    override val aiBudgetEmptyPromptHint = "আপনার প্রকৃত হিসাবের ওপর ভিত্তি করে খরচের গতি, ঝুঁকি ও ক্যাটাগরি পরামর্শ পেতে বিশ্লেষণ শুরু করুন।"
    override val aiBudgetNoBudgetsHint = "স্মার্ট বাজেট বিশ্লেষণ চালাতে উপরে অন্তত একটি বাজেট তৈরি করুন।"
    override val budgetPreferencesTitle = "বাজেটের পছন্দসমূহ"
    override val budgetCycleStartDayLabel = "বাজেট চক্র শুরুর দিন"
    override val budgetCycleStartDayDesc = "বেতন বা আয়ের দিন অনুযায়ী মাসিক বাজেটের শুরুর তারিখ (১–২৮) ঠিক করুন। মাসিক রিপোর্ট সবসময় ১ তারিখ থেকে হিসাব হবে।"
    override val calendarReportsNote = "মাসিক আর্থিক রিপোর্ট সবসময় ক্যালেন্ডার মাস অনুযায়ী তৈরি হয়।"
    override val partialFirstMonthBadge = "প্রথম আংশিক মাস"

    override fun formatBudgetCycleDay(day: Int, useBanglaDigits: Boolean): String {
        val d = if (useBanglaDigits) MoneyMath.toBanglaDigits("$day") else "$day"
        return if (day <= 1) "প্রতি মাসের ১ তারিখ (ক্যালেন্ডার)" else "প্রতি মাসের $d তারিখ থেকে"
    }

    override val monthlyReportHubTitle = "মাসিক আর্থিক রিপোর্ট"
    override val monthlyReportHubSubtitle = "ক্যালেন্ডার মাসভিত্তিক আয়-ব্যয়, দৈনিক খরচ ও স্থায়ী ইতিহাস"
    override val avgDailySpendLabel = "গড় দৈনিক খরচ"
    override val highestCategoryLabel = "সর্বোচ্চ খরচের খাত"
    override val budgetVsActualLabel = "বাজেট বনাম প্রকৃত খরচ"
    override val sharedPersonalShareLabel = "যৌথ খরচে আপনার অংশ"
    override val snapshotSavedBadge = "স্ন্যাপশট সংরক্ষিত"
    override val dailySpendingBarsTitle = "দৈনিক খরচ (যেকোনো দিনে ট্যাপ করুন)"
    override val periodComparisonTitle = "সময়কাল তুলনা"
    override val compareThisVsLast = "এই মাস বনাম গত মাস"
    override val comparePrevVsYear = "গত বছরের একই মাস"
    override val compareLast3M = "গত ৩ মাস"
    override val compareLast6M = "গত ৬ মাস"
    override val compareLast12M = "গত ১২ মাস"
    override val compareCustomRange = "নির্দিষ্ট সময়কাল"
    override val noComparisonBaselineNote = "শতাংশ তুলনার জন্য পূর্ববর্তী সময়ে পর্যাপ্ত তথ্য নেই।"
    override val categoryChangesTitle = "খাতভিত্তিক পরিবর্তন"
    override val baselinePeriodLabel = "পূর্ববর্তী সময়"
    override val selectedPeriodLabel = "নির্বাচিত সময়"
    override val drilldownTransactionsTitle = "সংশ্লিষ্ট লেনদেন"
    override val noMatchingTxInDrilldown = "এই অংশে কোনো লেনদেন পাওয়া যায়নি।"
    override val txCountSuffix = "টি লেনদেন"
    override val snapshotArchivedNote = "সংরক্ষিত মাসিক স্ন্যাপশট থেকে দেখানো হচ্ছে"
    override val settingsProfileSection = "প্রোফাইল ও হিসাব আইডি"
    override val settingsFriendsSection = "বন্ধু ও অনুমতি"
    override val settingsAppearanceSection = "ভাষা ও ডিজাইন"
    override val settingsBudgetSection = "বাজেটের পছন্দসমূহ"
    override val settingsNotificationsSection = "বিজ্ঞপ্তি ও সতর্কতা"
    override val settingsBackupSyncSection = "ব্যাকআপ ও সিঙ্ক"
    override val displayNameLabel = "প্রদর্শিত নাম"
    override val changePhotoLabel = "ছবি পরিবর্তন"
    override val removePhotoLabel = "ছবি সরান"
    override val avatarUpdatedMsg = "প্রোফাইল ছবি হালনাগাদ হয়েছে"
    override val avatarRemovedMsg = "প্রোফাইল ছবি সরানো হয়েছে"
    override val hisabIdLabel = "হিসাব আইডি"
    override val copyHisabIdLabel = "আইডি কপি"
    override val hisabIdCopiedMsg = "হিসাব আইডি কপি করা হয়েছে"
    override val hisabIdSignInNote = "আপনার স্বতন্ত্র হিসাব আইডি তৈরি ও বন্ধুদের সাথে শেয়ার করতে Google দিয়ে সাইন ইন করুন।"
    override val claimHisabIdAction = "হিসাব আইডি তৈরি করুন"
    override val searchHisabIdHint = "বন্ধুর সঠিক হিসাব আইডি লিখুন"
    override val findUserAction = "খুঁজুন"
    override val noUserFoundById = "এই হিসাব আইডিতে কোনো ব্যবহারকারী পাওয়া যায়নি।"
    override val sendFriendRequestLabel = "বন্ধু হিসেবে যোগ"
    override val friendRequestSentMsg = "বন্ধুত্বের অনুরোধ পাঠানো হয়েছে"
    override val incomingRequestsTitle = "প্রাপ্ত অনুরোধ"
    override val outgoingRequestsTitle = "পাঠানো অনুরোধ"
    override val friendsListTitle = "বন্ধু তালিকা"
    override val noFriendsYet = "এখনো কোনো বন্ধু যুক্ত হয়নি। সঠিক হিসাব আইডি দিয়ে খুঁজুন।"
    override val acceptLabel = "গ্রহণ"
    override val rejectLabel = "বাতিল"
    override val unfriendLabel = "বন্ধুত্ব বাতিল"
    override val blockUserLabel = "ব্লক"
    override val unblockUserLabel = "আনব্লক"
    override val blockedUsersTitle = "ব্লক করা তালিকা"
    override val monitoringToggleLabel = "বন্ধুদের দেখার অনুমতি"
    override val monitoringToggleDesc = "ডিফল্টভাবে বন্ধ থাকে। চালু ও অনুমোদন করলে কেবল নির্বাচিত যৌথ তথ্য দেখা যাবে।"
    override val monitoringNeverPrivateNote = "ব্যক্তিগত ওয়ালেট, নিজস্ব লেনদেন ও আয়ের তথ্য কখনোই শেয়ার করা হয় না।"
    override val requestMonitoringLabel = "দেখার অনুরোধ"
    override val monitoringDisabledByPeer = "ব্যবহারকারী শেয়ারিং বন্ধ রেখেছেন"
    override val monitoringScopesTitle = "অনুমোদিত তথ্যের সীমা (শুধু পড়া)"
    override val scopeSharedGroups = "যৌথ খরচের গ্রুপ"
    override val scopeSharedBudgets = "যৌথ বাজেট"
    override val scopeSharedSummaries = "নির্বাচিত সময়ের সারাংশ"
    override val activeViewersTitle = "যাদের দেখার অনুমতি আছে"
    override val revokeAccessLabel = "অনুমতি প্রত্যাহার"
    override val pendingMonitorRequestsTitle = "তথ্য দেখার অনুরোধ"
    override val sharedWithMeTitle = "আমার সাথে শেয়ার করা"
    override val viewSharedSummaryLabel = "শেয়ার করা তথ্য দেখুন"
    override val monitoringAuditLogsTitle = "অনুমতি ও অডিট লগ"
    override val noAuditLogsYet = "এখনো কোনো অনুমতি বা দেখার তথ্য লগ হয়নি।"
    override val notificationsBillsLabel = "আসন্ন বিলের রিমাইন্ডার"
    override val notificationsBudgetsLabel = "বাজেট গতি ও সীমা সতর্কতা"
    override val notificationsSocialLabel = "বন্ধু ও অনুমতির বিজ্ঞপ্তি"
    override val notificationsConfigSaved = "বিজ্ঞপ্তি সেটিংস সংরক্ষিত হয়েছে"
    override val refreshSocialAction = "রিফ্রেশ"
    override val monitoringStatusUpdated = "পর্যবেক্ষণ অনুমতি হালনাগাদ হয়েছে"
    override val splitterTabQuick = "দ্রুত ভাগ"
    override val splitterTabGroups = "গ্রুপ হিসাব"
    override val createGroupTitle = "যৌথ গ্রুপ তৈরি করুন"
    override val groupNameLabel = "গ্রুপের নাম"
    override val groupNameRequiredError = "গ্রুপের একটি নাম লিখুন"
    override val twoPersonSplitLabel = "২ জন"
    override val multiMemberGroupLabel = "গ্রুপ"
    override val createGroupAction = "গ্রুপ তৈরি করুন"
    override val addMemberAction = "সদস্য যোগ"
    override val memberNameLabel = "সদস্যের নাম"
    override val memberRoleOwner = "মালিক"
    override val memberRoleMember = "সদস্য"
    override val cannotRemoveUnsettledMsg = "সরানোর আগে সদস্যের বকেয়া হিসাব পরিশোধ করুন"
    override val splitEqualLabel = "সমান ভাগ"
    override val splitCustomLabel = "নিজস্ব অংশ"
    override val customSharesMismatchError = "সবাইকে দেওয়া অংশের যোগফল মোট টাকার সমান হতে হবে"
    override val totalPaidLabel = "দিয়েছেন"
    override val yourShareLabel = "অংশ"
    override val netBalanceLabel = "নিট"
    override val unsettledLabel = "বকেয়া"
    override val recordSettlementAction = "হিসাব পরিশোধ"
    override val settlementAmountLabel = "পরিশোধের পরিমাণ"
    override val settlementNoteLabel = "নোট (ঐচ্ছিক)"
    override val fromMemberLabel = "যিনি দিয়েছেন"
    override val toMemberLabel = "যিনি পেয়েছেন"
    override val balanceAdjustmentAction = "ব্যালেন্স সমন্বয়"
    override val adjustmentReasonLabel = "কারণ (বাধ্যতামূলক)"
    override val adjustmentDeltaLabel = "সমন্বয় (+ / −)"
    override val adjustmentAuditTitle = "সমন্বয় অডিট লগ"
    override val adjustmentReasonRequiredError = "ব্যালেন্স সমন্বয়ের কারণ লিখুন"
    override val groupTotalSpendLabel = "মোট গ্রুপ খরচ"
    override val groupMembersTitle = "সদস্য ও ব্যালেন্স"
    override val groupExpensesTitle = "গ্রুপের খরচসমূহ"
    override val groupSettlementsTitle = "পরিশোধিত হিসাব"
    override val noSharedGroupsHint = "চলমান যৌথ খরচ, নিজস্ব অংশ, আংশিক পরিশোধ ও অডিট লগ রাখতে একটি ২ জনের বা গ্রুপ হিসাব তৈরি করুন।"
    override val addFromFriendsLabel = "বন্ধু থেকে যোগ"
    override val memberRemovedMsg = "সদস্য সরানো হয়েছে"
    override val settlementRecordedMsg = "পরিশোধ সংরক্ষিত হয়েছে"
    override val adjustmentRecordedMsg = "সমন্বয় লগে যুক্ত হয়েছে"
    override val ownerOnlyActionMsg = "শুধুমাত্র গ্রুপের মালিক সদস্য সরাতে পারবেন"
    override val notificationCenterTitle = "নোটিফিকেশন সেন্টার"
    override val filterAll = "সব"
    override val filterUnread = "অপঠিত"
    override val markRead = "পঠিত করুন"
    override val markAllRead = "সব পঠিত করুন"
    override val clearAllNotifications = "সব মুছুন"
    override val clearNotificationsConfirm = "সব নোটিফিকেশনের তালিকা মুছে ফেলতে চান? আপনার চালু থাকা রিমাইন্ডারগুলো ঠিকই চালু থাকবে।"
    override val quietHoursActiveBanner = "কোয়ায়েট আওয়ার চালু আছে — এখন সাধারণ সতর্কতাগুলো নীরবে জমা থাকবে।"
    override val notifPermissionTitle = "সময়মতো হিসাব রাখুন"
    override val notifPermissionBenefitBody = "নোটিফিকেশন চালু করলে অ্যাপ বন্ধ থাকলেও প্রতিদিনের হিসাব লেখার রিমাইন্ডার, বকেয়া বিলের সতর্কতা, সঞ্চয়ের মাইলফলক ও বন্ধুর ভদ্র রিমাইন্ডার পেয়ে যাবেন।"
    override val enableNotificationsAction = "নোটিফিকেশন চালু করুন"
    override val openSystemSettingsAction = "সেটিংস খুলুন"
    override val notifPermissionDeniedNote = "ফোনের সেটিংসে নোটিফিকেশন বন্ধ আছে। অ্যাপ স্বাভাবিকভাবেই চলবে—বাহিরের রিমাইন্ডার পেতে চাইলে যেকোনো সময় চালু করতে পারেন।"
    override val muteSenderAction = "এই বন্ধুর রিমাইন্ডার মিউট করুন"
    override val unmuteSenderAction = "আনমিউট করুন"
    override val senderMutedMsg = "এই বন্ধুর রিমাইন্ডার মিউট করা হয়েছে"
    override val senderUnmutedMsg = "এই বন্ধুর রিমাইন্ডার আবার চালু হয়েছে"
    override val blockSenderAction = "ব্লক করুন"
    override val emptyNotificationsHint = "সব কিছু আপ-টু-ডেট! রিমাইন্ডার, মাইলফলক ও বন্ধুর মেসেজ এখানে দেখা যাবে।"
    override val notifCatDailyEntry = "দৈনিক হিসাব"
    override val notifCatBills = "বিল"
    override val notifCatDebts = "দেনা-পাওনা"
    override val notifCatGoals = "লক্ষ্য"
    override val notifCatBudgets = "বাজেট"
    override val notifCatMonthly = "মাসিক"
    override val notifCatFriend = "বন্ধু"
    override val notifyDailyEntryLabel = "প্রতিদিনের খরচ লেখার রিমাইন্ডার"
    override val notifyDailyTimeLabel = "দৈনিক রিমাইন্ডারের সময়"
    override val notifyDailyFrequencyLabel = "কতবার পাঠাবে"
    override val freqDaily = "প্রতিদিন"
    override val freqWeekdays = "কর্মদিবসে"
    override val freqWeekly = "সাপ্তাহিক"
    override val notifyDebtsLabel = "দেনা ও পাওনা রিমাইন্ডার"
    override val notifyGoalsLabel = "সঞ্চয়ের লক্ষ্যের মাইলফলক"
    override val notifyMonthlySummaryLabel = "মাস শেষের সারসংক্ষেপ"
    override val notifyFriendRemindersLabel = "বন্ধুদের টাকার রিমাইন্ডার"
    override val quietHoursTitle = "কোয়ায়েট আওয়ার (নীরব সময়)"
    override val quietHoursSubtitle = "ঘুম বা কাজের সময়ে নোটিফিকেশনের শব্দ ও পপ-আপ বন্ধ রাখুন।"
    override val quietHoursStartLabel = "শুরু"
    override val quietHoursEndLabel = "শেষ"
    override val sendTestNotificationAction = "টেস্ট নোটিফিকেশন পাঠান"
    override val testNotificationSentMsg = "টেস্ট নোটিফিকেশন পাঠানো হয়েছে"
    override val testNotificationDeniedMsg = "বাইরে নোটিফিকেশন দেখতে আগে অনুমতি চালু করুন"
    override val notifBestEffortNote = "ফোনের ব্যাটারি সেভার ও সিস্টেম সেটিংসের ওপর নোটিফিকেশন পৌঁছানোর সময় নির্ভর করে। অ্যাপ বন্ধ থাকা অবস্থায় অন্য ডিভাইসে তাৎক্ষণিক পুশ পাঠাতে সার্ভার-সাইড ক্লাউড ফাংশন প্রয়োজন।"
    override val companionNextTip = "আরেকটি টিপস"
    override val companionTitle = "হিসাব সঙ্গী"
    override val friendlyReminderAction = "ভদ্র রিমাইন্ডার"
    override val reminderToPrefix = "প্রাপক:"
    override val reminderLinkAccountHint = "সরাসরি ইন-অ্যাপ রিমাইন্ডার পাঠাতে সেটিংস → বন্ধু অংশে তাঁর Hisab ID দিয়ে যুক্ত করুন।"
    override val reminderPreviewLabel = "মেসেজ প্রিভিউ"
    override val sendReminderNow = "রিমাইন্ডার পাঠান"
    override val reminderSentSuccess = "ভদ্র রিমাইন্ডার পাঠানো হয়েছে!"
    override val reminderCooldownError = "কিছুক্ষণ আগেই রিমাইন্ডার পাঠানো হয়েছে। ২৪ ঘণ্টা পরে আবার চেষ্টা করুন।"
    override val reminderDailyLimitError = "আজকের সীমা পূর্ণ হয়েছে (দিনে সর্বোচ্চ ৫টি)। আগামীকাল চেষ্টা করুন।"
    override val reminderBlockedError = "এই ব্যবহারকারীকে রিমাইন্ডার পাঠানো যাচ্ছে না।"
    override val reminderSignInRequired = "বন্ধুকে রিমাইন্ডার পাঠাতে গুগল দিয়ে সাইন ইন করুন।"
    override val reminderCustomMessageLabel = "ছোট একটি নোট যোগ করুন (ঐচ্ছিক)"
    override val mutedBadgeLabel = "মিউট"
    override val openNotificationCenterAction = "নোটিফিকেশন সেন্টার খুলুন"
    override val notifTimePickerTitle = "দৈনিক রিমাইন্ডারের সময় বেছে নিন"
    override val notifPermissionLater = "এখন নয়"
    override val studentPocketMoneyLabel = "হাতখরচ"
    override val studentDailySpendLabel = "আজকের খরচ"
    override val studentRemainingBudgetLabel = "বাকি বাজেট"
    override val studentSavingsTotalLabel = "মোট জমানো"
    override val proSavingsRateLabel = "সঞ্চয়ের হার"
    override val proDailyRunRateLabel = "দৈনিক ব্যয়ের হার"
    override val proLiquidityLabel = "নগদ তারল্য"
    override val proAccountsActiveLabel = "সক্রিয় অ্যাকাউন্ট"
    override val proCustomizeDashboard = "লেআউট সাজান"
    override val proCustomizeDashboardSubtitle = "প্রফেশনাল ড্যাশবোর্ডে কোন অংশগুলো দেখবেন তা ঠিক করুন। আপনার কোনো ডেটা পরিবর্তন হবে না।"
    override val proResetLayout = "ডিফল্টে ফিরুন"
    override val proAnalyticsHeaderTag = "বিস্তারিত আর্থিক বিশ্লেষণ"
    override val studentSimpleInsightsTag = "সহজ হিসাব সারসংক্ষেপ"
    override val personalOverviewTag = "মাসিক ভারসাম্য"
    override val modeSwitchingToLabel = "চালু হচ্ছে"
    override val modeDataSafeNote = "সব অ্যাকাউন্ট ও লেনদেন সুরক্ষিত আছে"
}
