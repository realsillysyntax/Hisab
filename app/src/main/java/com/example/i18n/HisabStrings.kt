package com.example.i18n

import androidx.compose.runtime.Immutable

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
    val notificationsTitle: String
    val noNotifications: String
    // Nav Tabs
    val navHome: String
    val navLedger: String
    val navPlan: String
    val navInsights: String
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
    override val notificationsTitle = "Alerts & Reminders"
    override val noNotifications = "All caught up—no overdue bills or budget alerts right now."
    override val navHome = "Home"
    override val navLedger = "Ledger"
    override val navPlan = "Plan"
    override val navInsights = "Insights"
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
    override val onboardingTitle1 = "Immediate Financial Clarity"
    override val onboardingBody1 = "Track cash, bKash, Nagad, Rocket, bank accounts, and cards with exact BDT precision."
    override val onboardingTitle2 = "Budgets & Safe-to-Spend"
    override val onboardingBody2 = "Transparent daily spending limits, category alerts, recurring bills, and savings goals."
    override val onboardingTitle3 = "Offline-First & Private"
    override val onboardingBody3 = "Works without internet. Sign in with Google to sync privately or continue instantly as Guest."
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
    override val offlineOnlyStatus = "Offline device"
    override val migrateGuestData = "Sync local data to Google"
    override val migrateGuestSuccess = "Records synced to private cloud"
    override val totalBalance = "Total Balance"
    override val combinedContext = "Combined liquid wallets"
    override val safeToSpendDaily = "Safe to spend / day"
    override val safeToSpendTitle = "Safe-to-Spend Formula"
    override val safeToSpendDisclaimer = "Estimate for the remaining days of the current month based on liquid cash minus 30-day unpaid bills and goal reserves. Not guaranteed bank availability."
    override val spendingOverview = "Spending Overview"
    override val weeklyChartTitle = "7-Day Spending"
    override val monthlyBudgetUsage = "Monthly budget usage"
    override val income = "Income"
    override val expense = "Expense"
    override val transfer = "Transfer"
    override val netFlow = "Net Cash Flow"
    override val quickActions = "Quick Actions"
    override val quickExpense = "Expense"
    override val quickIncome = "Income"
    override val quickTransfer = "Transfer"
    override val quickScan = "Receipt"
    override val quickVoice = "Voice"
    override val accountsTitle = "Accounts & Wallets"
    override val budgetSnapshot = "Monthly Budgets"
    override val smartInsights = "Explainable Insights"
    override val recentTransactions = "Recent Transactions"
    override val seeAll = "See all"
    override val addFirstTransaction = "Add First Transaction"
    override val noTransactionsTitle = "No entries recorded yet"
    override val noTransactionsBody = "Record your first expense, income, or wallet transfer to unlock live balances and analytics."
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
    override val txDebtReceived = "Debt In"
    override val txDebtRepayment = "Debt Out"
    override val txCardPayment = "Card Pay"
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
    override val receiptAttached = "Receipt attached locally"
    override val receiptScanNote = "Photo stays private on device. Enter and verify the exact receipt amount above."
    override val voiceEntryTitle = "Voice Draft Entry"
    override val voiceListeningHint = "Speak or type: \"spent 250 for lunch\" or \"আজকে খাবারের জন্য ২৫০ টাকা খরচ\""
    override val voiceDraftBanner = "Draft parsed—verify before saving"
    override val voiceParseButton = "Parse Draft"
    override val transactionSaved = "Transaction saved"
    override val transactionDeleted = "Transaction deleted"
    override val invalidAmount = "Enter a valid positive amount"
    override val selectAccount = "Select an account"
    override val listView = "List"
    override val calendarView = "Calendar"
    override val searchTransactions = "Search merchant, description, category..."
    override val filterAllAccounts = "All Accounts"
    override val filterAllCategories = "All Categories"
    override val sortNewest = "Newest"
    override val sortAmountHigh = "Highest"
    override val noFilterMatches = "No matching transactions"
    override val clearFilters = "Clear Filters"
    override val tabBudgets = "Budgets"
    override val tabBills = "Bills"
    override val tabDebts = "Debts"
    override val tabGoals = "Goals"
    override val zeroBasedMode = "Zero-Based Allocation"
    override val assigned = "Assigned"
    override val unassigned = "Unassigned"
    override val spent = "Spent"
    override val remaining = "Remaining"
    override val budgetHealthy = "On track"
    override val budgetApproaching = "Approaching limit"
    override val budgetExceeded = "Exceeded"
    override val fixedGroup = "Fixed"
    override val flexibleGroup = "Flexible"
    override val nonMonthlyGroup = "Non-Monthly"
    override val addBudget = "Create Budget"
    override val budgetLimit = "Monthly Limit"
    override val addBill = "Add Bill / Subscription"
    override val monthlyCost = "Monthly est."
    override val annualCost = "Annual est."
    override val markPaid = "Mark Paid"
    override val paid = "Paid"
    override val paused = "Paused"
    override val overdue = "Overdue"
    override val dueDate = "Due"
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
    override val incomeVsExpense = "Income vs Expense"
    override val spendingTrend = "Spending Trend"
    override val categoryBreakdown = "Spending by Category"
    override val accountDistribution = "Account Distribution"
    override val tapSegmentHint = "Tap any category row to inspect total & share"
    override val insufficientAnalyticsTitle = "Not enough data for this timeframe"
    override val insufficientAnalyticsBody = "Record expenses or income in this period to view live cash-flow trends and category breakdowns."
    override val cashFlowForecast = "Cash-Flow Forecast (30d)"
    override val confirmed = "Confirmed"
    override val estimated = "Estimated"
    override val forecastDisclaimer = "Combines scheduled bills with recent spending averages—not guaranteed."
    override val reportBuilder = "Statement & Tools"
    override val exportStatement = "Export CSV Statement"
    override val sharedSettlement = "Shared Expense Splitter"
    override val sharedSettlementSubtitle = "Split group trips, household bills, and calculate minimum transfers"
    override val openSplitter = "Open Shared Splitter"
    override val addMemberExpense = "Add Group Expense"
    override val settlementPlan = "Recommended Transfers"
    override val noSettlementNeeded = "All balances are settled."
    override val journalTitle = "Financial Journal"
    override val journalSubtitle = "Reflections linked to your daily money choices"
    override val newJournalEntry = "New Note"
    override val entryTitle = "Heading"
    override val reflectionHint = "What shaped your spending or savings?"
    override val linkTransaction = "Link Transaction (Optional)"
    override val monthlyReflections = "entries logged"
    override val emptyJournal = "No journal notes yet. Capture reflections beside your numbers."
    override val moodCalm = "Calm"
    override val moodMindful = "Mindful"
    override val moodProud = "Proud"
    override val moodCautious = "Cautious"
    override val settings = "Settings"
    override val appearance = "Appearance"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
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
    override val manualTrackingNote = "Manual tracking labels only—never requests bank passwords."
    override val backupRestore = "Backup & Import"
    override val exportJsonBackup = "Export JSON Backup"
    override val csvImportCenter = "Import CSV Transactions"
    override val importPreview = "Import Preview"
    override val importConfirm = "Import Valid Rows"
    override val duplicatesSkipped = "duplicates skipped"
    override val aboutTitle = "About Hisab-হিসাব"
    override val aboutDescription = "A calm, bilingual, offline-first personal expense tracker and financial journal crafted by Edgar under EdgarWorks."
    override val localOnlyNotice = "Core financial features stay completely ad-free and private."
    override val rewardsNote = "Personal ledger, budgets, and insights synced seamlessly on your terms."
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
    override val vsPreviousPeriod = "vs previous period"
    override val budgetPerformance = "Budget Performance"
    override val tapPointInspect = "Tap any point or slice to inspect values"
    override val noBudgetsTitle = "No budgets set"
    override val noBudgetsBody = "Create a monthly spending limit to track daily room to spend."
    override val noBillsTitle = "No recurring bills yet"
    override val noBillsBody = "Add rent, internet, or subscriptions so upcoming dues never surprise you."
    override val noDebtsTitle = "No active debts"
    override val noDebtsBody = "Keep clear records of money lent to friends or borrowed."
    override val noGoalsTitle = "No savings goals yet"
    override val noGoalsBody = "Set a target for emergencies, travel, or major purchases."
    override val noAccountsTitle = "No accounts added"
    override val noAccountsBody = "Add a cash wallet, mobile wallet, or bank account to begin."
    override val syncErrorTitle = "Cloud sync paused"
    override val syncErrorBody = "Your entries stay safely saved offline. Retry when connected."
    override val saveAndAddAnother = "Save & Add"
    override val savedSuccessFeedback = "Recorded in ledger"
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
}

object BanglaStrings : HisabStrings {
    override val language = AppLanguage.BN
    override val appTitle = "Hisab-হিসাব"
    override val tagline = "প্রতিটি টাকার হিসাব রাখুন।"
    override val creatorBy = "Edgar"
    override val studioName = "EDGARWORKS"
    override val greetingMorning = "শুভ সকাল"
    override val greetingAfternoon = "শুভ অপরাহ্ন"
    override val greetingEvening = "শুভ সন্ধ্যা"
    override val notificationsTitle = "সতর্কতা ও রিমাইন্ডার"
    override val noNotifications = "সব ঠিক আছে—এই মুহূর্তে কোনো বকেয়া বিল বা বাজেট সতর্কতা নেই।"
    override val navHome = "হোম"
    override val navLedger = "লেনদেন"
    override val navPlan = "পরিকল্পনা"
    override val navInsights = "বিশ্লেষণ"
    override val navJournal = "ডায়েরি"
    override val navMore = "আরও"
    override val save = "সংরক্ষণ"
    override val cancel = "বাতিল"
    override val delete = "মুছুন"
    override val edit = "সম্পাদনা"
    override val add = "যোগ"
    override val close = "বন্ধ"
    override val done = "সম্পন্ন"
    override val skip = "এড়িয়ে যান"
    override val next = "পরবর্তী"
    override val back = "পিছনে"
    override val confirm = "নিশ্চিত"
    override val undo = "ফিরিয়ে আনুন"
    override val search = "খুঁজুন"
    override val all = "সব"
    override val today = "আজ"
    override val yesterday = "গতকাল"
    override val thisMonth = "এই মাস"
    override val reset = "রিসেট"
    override val duplicate = "কপি"
    override val share = "শেয়ার"
    override val exportCsv = "CSV এক্সপোর্ট"
    override val importCsv = "CSV ইম্পোর্ট"
    override val optional = "ঐচ্ছিক"
    override val loading = "লোড হচ্ছে..."
    override val retry = "আবার চেষ্টা"
    override val onboardingTitle1 = "তাৎক্ষণিক আর্থিক স্বচ্ছতা"
    override val onboardingBody1 = "নগদ, বিকাশ, নগদ, রকেট, ব্যাংক ও কার্ডের প্রতিটি টাকার নির্ভুল হিসাব রাখুন।"
    override val onboardingTitle2 = "বাজেট ও নিরাপদ খরচ"
    override val onboardingBody2 = "দৈনিক নিরাপদ খরচের সীমা, ক্যাটাগরি সতর্কতা, নিয়মিত বিল এবং সঞ্চয়ের লক্ষ্য।"
    override val onboardingTitle3 = "অফলাইন-ফার্স্ট ও ব্যক্তিগত"
    override val onboardingBody3 = "ইন্টারনেট ছাড়াই চলে। গুগলে সিঙ্ক করুন অথবা অতিথি হিসেবে এখনই শুরু করুন।"
    override val chooseLanguage = "ভাষা / Language"
    override val chooseCurrency = "ডিফল্ট মুদ্রা"
    override val chooseTheme = "থিম"
    override val chooseStartingAccount = "প্রাথমিক অ্যাকাউন্ট"
    override val continueWithGoogle = "Google দিয়ে চালিয়ে যান"
    override val continueAsGuest = "অতিথি হিসেবে শুরু করুন"
    override val guestModeNote = "সাইন-ইন না করা পর্যন্ত আপনার তথ্য শুধু এই ডিভাইসেই থাকবে।"
    override val signedInAs = "সাইন ইন করা হয়েছে"
    override val guestModeActive = "অতিথি মোড (শুধু ডিভাইস)"
    override val signOut = "সাইন আউট"
    override val deleteAccount = "অ্যাকাউন্ট ও ডেটা মুছুন"
    override val deleteAccountConfirm = "এটি আপনার লোকাল তথ্য মুছে ফেলবে এবং সাইন আউট করবে। নিশ্চিত?"
    override val syncNow = "সিঙ্ক করুন"
    override val syncedStatus = "ক্লাউডে সিঙ্কড"
    override val offlineOnlyStatus = "অফলাইন ডিভাইস"
    override val migrateGuestData = "লোকাল হিসাব Google-এ সিঙ্ক করুন"
    override val migrateGuestSuccess = "সব হিসাব ব্যক্তিগত ক্লাউডে সিঙ্ক হয়েছে"
    override val totalBalance = "মোট ব্যালেন্স"
    override val combinedContext = "সমন্বিত নগদ ও ওয়ালেট"
    override val safeToSpendDaily = "আজকের নিরাপদ খরচ"
    override val safeToSpendTitle = "নিরাপদ খরচের হিসাব"
    override val safeToSpendDisclaimer = "বর্তমান মাসের বাকি দিনের জন্য নগদ ব্যালেন্স থেকে ৩০ দিনের অপরিশোধিত বিল ও সঞ্চয় বাদ দিয়ে আনুমানিক হিসাব।"
    override val spendingOverview = "খরচের সারসংক্ষেপ"
    override val weeklyChartTitle = "৭ দিনের খরচ"
    override val monthlyBudgetUsage = "মাসিক বাজেট ব্যবহার"
    override val income = "আয়"
    override val expense = "খরচ"
    override val transfer = "ট্রান্সফার"
    override val netFlow = "নিট প্রবাহ"
    override val quickActions = "দ্রুত কাজ"
    override val quickExpense = "খরচ"
    override val quickIncome = "আয়"
    override val quickTransfer = "ট্রান্সফার"
    override val quickScan = "রসিদ"
    override val quickVoice = "ভয়েস"
    override val accountsTitle = "অ্যাকাউন্ট ও ওয়ালেট"
    override val budgetSnapshot = "মাসিক বাজেট"
    override val smartInsights = "ব্যাখ্যাসহ পরামর্শ"
    override val recentTransactions = "সাম্প্রতিক লেনদেন"
    override val seeAll = "সব দেখুন"
    override val addFirstTransaction = "প্রথম লেনদেন যোগ করুন"
    override val noTransactionsTitle = "এখনো কোনো লেনদেন নেই"
    override val noTransactionsBody = "লাইভ ব্যালেন্স ও বিশ্লেষণ দেখতে আপনার প্রথম খরচ, আয় বা ট্রান্সফার লিখুন।"
    override val privacyHidden = "••••••"
    override val upcomingBills = "আসন্ন বিল"
    override val daysLeft = "দিন বাকি"
    override val liquidBalance = "নগদ ও ওয়ালেট ব্যালেন্স"
    override val committedBills = "অপরিশোধিত বিল (৩০ দিন)"
    override val savingsReserved = "সঞ্চয় রিজার্ভ"
    override val txExpense = "খরচ"
    override val txIncome = "আয়"
    override val txTransfer = "ট্রান্সফার"
    override val txRefund = "রিফান্ড"
    override val txAdjustment = "সমন্বয়"
    override val txDebtReceived = "ধার গ্রহণ"
    override val txDebtRepayment = "ধার পরিশোধ"
    override val txCardPayment = "কার্ড পেমেন্ট"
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
    override val receiptAttached = "রসিদ ডিভাইসে যুক্ত হয়েছে"
    override val receiptScanNote = "ছবি ফোনে গোপন থাকবে। অনুগ্রহ করে রসিদের সঠিক পরিমাণ উপরে লিখে যাচাই করুন।"
    override val voiceEntryTitle = "ভয়েস খসড়া এন্ট্রি"
    override val voiceListeningHint = "বলুন বা লিখুন: \"আজকে খাবারের জন্য ২৫০ টাকা খরচ\""
    override val voiceDraftBanner = "খসড়া তৈরি হয়েছে—সংরক্ষণের আগে যাচাই করুন"
    override val voiceParseButton = "খসড়া তৈরি"
    override val transactionSaved = "লেনদেন সংরক্ষিত হয়েছে"
    override val transactionDeleted = "লেনদেন মুছে ফেলা হয়েছে"
    override val invalidAmount = "সঠিক ধনাত্মক পরিমাণ লিখুন"
    override val selectAccount = "একটি অ্যাকাউন্ট নির্বাচন করুন"
    override val listView = "তালিকা"
    override val calendarView = "ক্যালেন্ডার"
    override val searchTransactions = "দোকান, বিবরণ বা ক্যাটাগরি খুঁজুন..."
    override val filterAllAccounts = "সব অ্যাকাউন্ট"
    override val filterAllCategories = "সব ক্যাটাগরি"
    override val sortNewest = "নতুন আগে"
    override val sortAmountHigh = "বেশি টাকা"
    override val noFilterMatches = "কোনো মিল পাওয়া যায়নি"
    override val clearFilters = "ফিল্টার মুছুন"
    override val tabBudgets = "বাজেট"
    override val tabBills = "বিল"
    override val tabDebts = "ধার"
    override val tabGoals = "সঞ্চয়"
    override val zeroBasedMode = "জিরো-বেসড বরাদ্দ"
    override val assigned = "বরাদ্দ"
    override val unassigned = "অবরাদ্দকৃত"
    override val spent = "খরচ"
    override val remaining = "বাকি"
    override val budgetHealthy = "স্বাভাবিক"
    override val budgetApproaching = "সীমার কাছাকাছি"
    override val budgetExceeded = "সীমা অতিক্রম"
    override val fixedGroup = "স্থায়ী"
    override val flexibleGroup = "পরিবর্তনশীল"
    override val nonMonthlyGroup = "অনিয়মিত"
    override val addBudget = "বাজেট তৈরি"
    override val budgetLimit = "মাসিক সীমা"
    override val addBill = "বিল / সাবস্ক্রিপশন যোগ"
    override val monthlyCost = "মাসিক আনুমানিক"
    override val annualCost = "বার্ষিক আনুমানিক"
    override val markPaid = "পরিশোধিত"
    override val paid = "পরিশোধিত"
    override val paused = "বিরতি"
    override val overdue = "মেয়াদোত্তীর্ণ"
    override val dueDate = "তারিখ"
    override val addDebt = "ধারের হিসাব যোগ"
    override val owedToYou = "পাওনা"
    override val youOwe = "দেনা"
    override val lent = "দিয়েছি"
    override val borrowed = "নিয়েছি"
    override val recordRepayment = "পরিশোধ"
    override val settled = "মিটেছে"
    override val personName = "ব্যক্তির নাম"
    override val creditCards = "ক্রেডিট কার্ড"
    override val creditLimit = "সীমা"
    override val availableCredit = "উপলব্ধ"
    override val outstanding = "বকেয়া"
    override val addGoal = "নতুন সঞ্চয় লক্ষ্য"
    override val targetAmount = "লক্ষ্যমাত্রা"
    override val contribute = "জমা"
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
    override val tapSegmentHint = "বিস্তারিত দেখতে যেকোনো ক্যাটাগরিতে ট্যাপ করুন"
    override val insufficientAnalyticsTitle = "এই সময়কালে পর্যাপ্ত তথ্য নেই"
    override val insufficientAnalyticsBody = "লাইভ চার্ট ও ক্যাটাগরি বিশ্লেষণ দেখতে এই সময়ে কিছু লেনদেন যোগ করুন।"
    override val cashFlowForecast = "নগদ প্রবাহ পূর্বাভাস (৩০ দিন)"
    override val confirmed = "নিশ্চিত"
    override val estimated = "আনুমানিক"
    override val forecastDisclaimer = "সাম্প্রতিক গড় ও নির্ধারিত বিলের ভিত্তিতে তৈরি—নিশ্চিত নয়।"
    override val reportBuilder = "স্টেটমেন্ট ও টুলস"
    override val exportStatement = "CSV স্টেটমেন্ট এক্সপোর্ট"
    override val sharedSettlement = "যৌথ খরচ বিভাজক"
    override val sharedSettlementSubtitle = "ভ্রমণ বা বাসার খরচ ভাগ করুন এবং সহজ নিষ্পত্তি হিসাব দেখুন"
    override val openSplitter = "যৌথ খরচ বিভাজক খুলুন"
    override val addMemberExpense = "যৌথ খরচ যোগ"
    override val settlementPlan = "সুপারিশকৃত পরিশোধ"
    override val noSettlementNeeded = "সবার হিসাব সমান রয়েছে।"
    override val journalTitle = "আর্থিক ডায়েরি"
    override val journalSubtitle = "আপনার দৈনিক আর্থিক সিদ্ধান্তের নোট"
    override val newJournalEntry = "নতুন নোট"
    override val entryTitle = "শিরোনাম"
    override val reflectionHint = "আজকের খরচ বা সঞ্চয়ে কী প্রভাব ফেলল?"
    override val linkTransaction = "লেনদেন যুক্ত করুন (ঐচ্ছিক)"
    override val monthlyReflections = "টি নোট লেখা হয়েছে"
    override val emptyJournal = "এখনো কোনো ডায়েরি নোট নেই। হিসাবের পাশে আপনার ভাবনা লিখে রাখুন।"
    override val moodCalm = "স্বস্তি"
    override val moodMindful = "সচেতন"
    override val moodProud = "গর্বিত"
    override val moodCautious = "সতর্ক"
    override val settings = "সেটিংস"
    override val appearance = "ডিজাইন ও থিম"
    override val themeSystem = "সিস্টেম"
    override val themeLight = "হালকা"
    override val themeDark = "গাঢ়"
    override val accentColor = "অ্যাকসেন্ট রঙ"
    override val banglaDigits = "বাংলা সংখ্যা (১২৩)"
    override val privacySecurity = "গোপনীয়তা ও নিরাপত্তা"
    override val privacyMode = "ব্যালেন্স লুকান"
    override val privacyModeDesc = "সব স্ক্রিনে টাকার পরিমাণ আড়াল করুন"
    override val appLockPin = "৪-সংখ্যার অ্যাপ পিন"
    override val setPin = "পিন সেট করুন"
    override val removePin = "পিন মুছুন"
    override val enterPin = "আপনার ৪-সংখ্যার পিন লিখুন"
    override val wrongPin = "ভুল পিন। আবার চেষ্টা করুন।"
    override val manageAccounts = "অ্যাকাউন্ট ও ওয়ালেট"
    override val addAccount = "অ্যাকাউন্ট যোগ"
    override val accountName = "অ্যাকাউন্টের নাম"
    override val openingBalance = "শুরুর ব্যালেন্স"
    override val manualTrackingNote = "এগুলো শুধু হিসাব রাখার নাম—ব্যাংক পাসওয়ার্ড নেওয়া হয় না।"
    override val backupRestore = "ব্যাকআপ ও ইম্পোর্ট"
    override val exportJsonBackup = "JSON ব্যাকআপ শেয়ার"
    override val csvImportCenter = "CSV লেনদেন ইম্পোর্ট"
    override val importPreview = "ইম্পোর্ট প্রিভিউ"
    override val importConfirm = "সঠিক সারি ইম্পোর্ট করুন"
    override val duplicatesSkipped = "ডুপ্লিকেট বাদ দেওয়া হয়েছে"
    override val aboutTitle = "Hisab-হিসাব সম্পর্কে"
    override val aboutDescription = "EdgarWorks-এর অধীনে Edgar কর্তৃক নির্মিত একটি আধুনিক, দ্বিভাষিক, অফলাইন-ফার্স্ট ব্যক্তিগত খরচ ও আর্থিক ডায়েরি অ্যাপ।"
    override val localOnlyNotice = "মূল আর্থিক ফিচারগুলো সম্পূর্ণ বিজ্ঞাপনমুক্ত ও ব্যক্তিগত।"
    override val rewardsNote = "আপনার ব্যক্তিগত হিসাব, বাজেট ও বিশ্লেষণ সর্বদা গোপন ও সুরক্ষিত থাকে।"
    override val moreHubTitle = "আরও"
    override val moreHubSubtitle = "পরিকল্পনা, অ্যাকাউন্ট, ডায়েরি ও সেটিংস"
    override val moreSectionTools = "আর্থিক টুলস"
    override val moreSectionSystem = "অ্যাকাউন্ট ও পছন্দসমূহ"
    override val planAndBudgetsDesc = "মাসিক বাজেট, বিল, ধার ও সঞ্চয় লক্ষ্য"
    override val journalDesc = "লেনদেনের সাথে যুক্ত ব্যক্তিগত নোট"
    override val accountsAndWalletsDesc = "নগদ, বিকাশ, নগদ, রকেট, ব্যাংক ও কার্ড"
    override val recurringPaymentsTitle = "নিয়মিত পেমেন্ট"
    override val recurringPaymentsDesc = "সাবস্ক্রিপশন, ভাড়া ও নির্ধারিত বিল"
    override val sharedExpensesDesc = "ভ্রমণ ও বাসার যৌথ খরচ ভাগ করুন"
    override val settingsDesc = "থিম, বাংলা সংখ্যা, পিন লক ও ক্লাউড ব্যাকআপ"
    override val vsPreviousPeriod = "আগের সময়ের তুলনায়"
    override val budgetPerformance = "বাজেটের অগ্রগতি"
    override val tapPointInspect = "বিস্তারিত দেখতে যেকোনো অংশে ট্যাপ করুন"
    override val noBudgetsTitle = "কোনো বাজেট নেই"
    override val noBudgetsBody = "দৈনিক নিরাপদ খরচের হিসাব পেতে একটি মাসিক বাজেট তৈরি করুন।"
    override val noBillsTitle = "কোনো নিয়মিত বিল নেই"
    override val noBillsBody = "বাসা ভাড়া, ইন্টারনেট বা সাবস্ক্রিপশন যোগ করে সময়মতো মনে রাখুন।"
    override val noDebtsTitle = "কোনো ধারের হিসাব নেই"
    override val noDebtsBody = "কাউকে টাকা ধার দিলে বা কারও থেকে নিলে তা পরিষ্কারভাবে লিখে রাখুন।"
    override val noGoalsTitle = "কোনো সঞ্চয় লক্ষ্য নেই"
    override val noGoalsBody = "জরুরি তহবিল, ভ্রমণ বা বড় কেনাকাটার জন্য লক্ষ্য নির্ধারণ করুন।"
    override val noAccountsTitle = "কোনো অ্যাকাউন্ট নেই"
    override val noAccountsBody = "হিসাব শুরু করতে নগদ, মোবাইল ওয়ালেট বা ব্যাংক অ্যাকাউন্ট যোগ করুন।"
    override val syncErrorTitle = "ক্লাউড সিঙ্ক স্থগিত"
    override val syncErrorBody = "আপনার তথ্য অফলাইনে নিরাপদ রয়েছে। সংযোগ ফিরে এলে আবার চেষ্টা করুন।"
    override val saveAndAddAnother = "সংরক্ষণ ও নতুন"
    override val savedSuccessFeedback = "হিসাবে যুক্ত হয়েছে"
    override val calculator = "ক্যালকুলেটর"
    override val syncSuccessShort = "সিঙ্কড"
    override val reducedMotion = "অ্যানিমেশন কমান"
    override val reducedMotionDesc = "অ্যাপজুড়ে অ্যানিমেশন ও ট্রানজিশন সীমিত রাখুন"
    override val biometricLock = "ফিঙ্গারপ্রিন্ট লক"
    override val biometricLockDesc = "ফিঙ্গারপ্রিন্ট বা বায়োমেট্রিক্স দিয়ে অ্যাপ আনলক করুন"
    override val unlockWithFingerprint = "ফিঙ্গারপ্রিন্ট দিয়ে আনলক করুন"
    override val biometricPromptTitle = "Hisab-হিসাব আনলক করুন"
    override val biometricPromptSubtitle = "চালিয়ে যেতে আপনার ফিঙ্গারপ্রিন্ট যাচাই করুন"
    override val usePinFallback = "পিন ব্যবহার করুন"
    override val biometricNotEnrolled = "এই ডিভাইসে কোনো ফিঙ্গারপ্রিন্ট যুক্ত নেই। সিস্টেম সেটিংস থেকে সেট করুন।"
    override val biometricUnavailable = "এই ডিভাইসে ফিঙ্গারপ্রিন্ট সেন্সর উপলব্ধ নয়।"
    override val biometricFailedTryAgain = "যাচাই সম্পন্ন হয়নি। আবার চেষ্টা করতে ট্যাপ করুন।"
}
