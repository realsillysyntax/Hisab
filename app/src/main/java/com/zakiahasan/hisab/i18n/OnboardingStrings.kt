package com.zakiahasan.hisab.i18n

import androidx.compose.runtime.Immutable
import com.zakiahasan.hisab.core.AccountStyleOption
import com.zakiahasan.hisab.core.BudgetStyleOption
import com.zakiahasan.hisab.core.DashboardStyleOption
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.ExpenseFocusOption
import com.zakiahasan.hisab.core.FinancialPriorityOption
import com.zakiahasan.hisab.core.IncomeSourceOption
import com.zakiahasan.hisab.core.MainUseOption
import com.zakiahasan.hisab.core.OnboardingPhase
import com.zakiahasan.hisab.core.RecommendationReasonKey
import com.zakiahasan.hisab.core.ReminderPreferenceOption
import com.zakiahasan.hisab.core.SavingsApproachOption

/**
 * Localized strings for the complete first-launch experience, 3-phase (9-question)
 * questionnaire, searchable currency step, notification pre-permission screen,
 * recommendation view, cinematic letter-fill entry screens, and profile switcher.
 *
 * Bengali copy uses natural, conversational Bangladeshi Bengali with familiar English
 * financial terms where appropriate (Budget, Savings, Account, Reminder, bKash, Nagad).
 */
@Immutable
data class OnboardingStrings(
    val language: AppLanguage,
    // Screen 1: Welcome / Intro
    val welcomeHeadline: String,
    val welcomeSubline: String,
    val welcomeTagline: String,
    val startExperienceCta: String,
    // Screen 2: Intro to Setup
    val setupIntroBadge: String,
    val setupIntroHeadline: String,
    val setupIntroBody: String,
    val letsStartCta: String,
    // Language Step
    val languageStepTitle: String,
    val languageStepSubtitle: String,
    val languageEnSubtitle: String,
    val languageBnSubtitle: String,
    val languageSavedHint: String,
    // Currency Step
    val currencyStepTitle: String,
    val currencyStepSubtitle: String,
    val currencySearchPlaceholder: String,
    val currencyDefaultBadge: String,
    val currencyNoResults: String,
    val currencyNoAccountNote: String,
    // Questionnaire Shell
    val phaseLabelTemplate: String, // e.g. "Phase %d of 3"
    val questionProgressTemplate: String, // e.g. "%d / 3 answered"
    val phase1Title: String,
    val phase1Subtitle: String,
    val phase2Title: String,
    val phase2Subtitle: String,
    val phase3Title: String,
    val phase3Subtitle: String,
    val answerAllToContinueHint: String,
    val privacyReassurance: String,
    // Phase 1 Questions
    val p1q1Title: String,
    val p1q2Title: String,
    val p1q3Title: String,
    // Phase 2 Questions
    val p2q1Title: String,
    val p2q2Title: String,
    val p2q3Title: String,
    // Phase 3 Questions
    val p3q1Title: String,
    val p3q2Title: String,
    val p3q3Title: String,
    // Notification Pre-Permission Step
    val notifStepBadge: String,
    val notifStepTitle: String,
    val notifStepBody: String,
    val notifBenefitBills: String,
    val notifBenefitBudget: String,
    val notifBenefitGoals: String,
    val notifBenefitQuiet: String,
    val notifEnableCta: String,
    val notifContinueWithoutCta: String,
    val notifDeniedHint: String,
    val notifGrantedHint: String,
    // Recommendation Step
    val recommendationBadge: String,
    val recommendationTitleStudent: String,
    val recommendationTitlePersonal: String,
    val recommendationTitlePro: String,
    val recommendationSubtitle: String,
    val recommendedChip: String,
    val recommendationReasonHeader: String,
    val recommendationContinueCta: String,
    val recommendationManualNote: String,
    // Cinematic Letter-Fill Entry Screens
    val cinematicStudentWord: String,
    val cinematicPersonalWord: String,
    val cinematicProWord: String,
    val cinematicStudentMicrocopy: String,
    val cinematicPersonalMicrocopy: String,
    val cinematicProMicrocopy: String,
    val cinematicTapToContinue: String,
    // Profile Loading Status & Honest Initialization Stages
    val loadingTitleStudent: String,
    val loadingTitlePersonal: String,
    val loadingTitlePro: String,
    val loadingStagePrefs: String,
    val loadingStageWorkspace: String,
    val loadingStageInsights: String,
    val loadingStageReady: String,
    // Profile Switching Subtitle Helpers
    val switchingWord: String,
    val switchingSubtitleStudent: String,
    val switchingSubtitlePersonal: String,
    val switchingSubtitlePro: String,
    // Finish Step Header
    val finishStepTitle: String,
    val finishStepSubtitle: String,
) {
    fun phaseLabel(phase: OnboardingPhase): String =
        phaseLabelTemplate.replace("%d", phase.number.toString())

    fun phaseTitle(phase: OnboardingPhase): String = when (phase) {
        OnboardingPhase.PHASE_1 -> phase1Title
        OnboardingPhase.PHASE_2 -> phase2Title
        OnboardingPhase.PHASE_3 -> phase3Title
    }

    fun phaseSubtitle(phase: OnboardingPhase): String = when (phase) {
        OnboardingPhase.PHASE_1 -> phase1Subtitle
        OnboardingPhase.PHASE_2 -> phase2Subtitle
        OnboardingPhase.PHASE_3 -> phase3Subtitle
    }

    fun recommendationHeadline(profile: ExperienceProfile): String = when (profile) {
        ExperienceProfile.STUDENT -> recommendationTitleStudent
        ExperienceProfile.PERSONAL -> recommendationTitlePersonal
        ExperienceProfile.PROFESSIONAL -> recommendationTitlePro
    }

    fun cinematicWord(profile: ExperienceProfile): String = when (profile) {
        ExperienceProfile.STUDENT -> cinematicStudentWord
        ExperienceProfile.PERSONAL -> cinematicPersonalWord
        ExperienceProfile.PROFESSIONAL -> cinematicProWord
    }

    fun cinematicMicrocopy(profile: ExperienceProfile): String = when (profile) {
        ExperienceProfile.STUDENT -> cinematicStudentMicrocopy
        ExperienceProfile.PERSONAL -> cinematicPersonalMicrocopy
        ExperienceProfile.PROFESSIONAL -> cinematicProMicrocopy
    }

    fun loadingTitle(profile: ExperienceProfile): String = when (profile) {
        ExperienceProfile.STUDENT -> loadingTitleStudent
        ExperienceProfile.PERSONAL -> loadingTitlePersonal
        ExperienceProfile.PROFESSIONAL -> loadingTitlePro
    }

    fun loadingStageLabel(stageIndex: Int): String = when (stageIndex) {
        0 -> loadingStagePrefs
        1 -> loadingStageWorkspace
        2 -> loadingStageInsights
        else -> loadingStageReady
    }

    fun switchingSubtitle(profile: ExperienceProfile): String = when (profile) {
        ExperienceProfile.STUDENT -> switchingSubtitleStudent
        ExperienceProfile.PERSONAL -> switchingSubtitlePersonal
        ExperienceProfile.PROFESSIONAL -> switchingSubtitlePro
    }

    fun labelMainUse(option: MainUseOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            MainUseOption.DAILY_SPENDING -> "Everyday spending & allowance"
            MainUseOption.COMPLETE_MANAGEMENT -> "Complete financial management"
            MainUseOption.BILLS_SAVINGS -> "Bills, budgets & savings"
            MainUseOption.BUSINESS_WORK -> "Work, freelance & multi-account"
            MainUseOption.NOT_SURE -> "Not sure yet"
        }
        AppLanguage.BN -> when (option) {
            MainUseOption.DAILY_SPENDING -> "প্রতিদিনের খরচ ও হাতখরচ"
            MainUseOption.COMPLETE_MANAGEMENT -> "সম্পূর্ণ আর্থিক ব্যবস্থাপনা"
            MainUseOption.BILLS_SAVINGS -> "বিল, বাজেট ও সঞ্চয়"
            MainUseOption.BUSINESS_WORK -> "কাজ, ফ্রিল্যান্সিং ও একাধিক অ্যাকাউন্ট"
            MainUseOption.NOT_SURE -> "এখনও নিশ্চিত নই"
        }
    }

    fun labelIncomeSource(option: IncomeSourceOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            IncomeSourceOption.FAMILY_ALLOWANCE -> "Family allowance (no personal income)"
            IncomeSourceOption.SALARY -> "Monthly salary or job"
            IncomeSourceOption.FREELANCE_BUSINESS -> "Freelancing or business"
            IncomeSourceOption.MIXED -> "Mixed sources"
            IncomeSourceOption.NOT_SURE -> "Not sure yet / prefer not to say"
        }
        AppLanguage.BN -> when (option) {
            IncomeSourceOption.FAMILY_ALLOWANCE -> "পরিবারের দেওয়া হাতখরচ (নিজস্ব আয় নেই)"
            IncomeSourceOption.SALARY -> "মাসিক বেতন বা চাকরি"
            IncomeSourceOption.FREELANCE_BUSINESS -> "ফ্রিল্যান্সিং বা ব্যবসা"
            IncomeSourceOption.MIXED -> "একাধিক উৎস থেকে"
            IncomeSourceOption.NOT_SURE -> "এখনও নিশ্চিত নই / বলতে চাই না"
        }
    }

    fun labelPriority(option: FinancialPriorityOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            FinancialPriorityOption.SIMPLE_TRACKING -> "Simple, easy tracking"
            FinancialPriorityOption.STAY_IN_BUDGET -> "Staying in budget & saving for goals"
            FinancialPriorityOption.BALANCED_LIFE -> "Keeping daily life & bills balanced"
            FinancialPriorityOption.DEEP_ANALYTICS -> "Detailed analytics & cash flow"
        }
        AppLanguage.BN -> when (option) {
            FinancialPriorityOption.SIMPLE_TRACKING -> "সহজ ও ঝামেলাহীন হিসাব"
            FinancialPriorityOption.STAY_IN_BUDGET -> "বাজেটের মধ্যে থাকা ও লক্ষ্য অনুযায়ী সঞ্চয়"
            FinancialPriorityOption.BALANCED_LIFE -> "দৈনন্দিন জীবন ও বিলের ভারসাম্য রাখা"
            FinancialPriorityOption.DEEP_ANALYTICS -> "বিস্তারিত অ্যানালিটিক্স ও ক্যাশ ফ্লো"
        }
    }

    fun labelExpenseFocus(option: ExpenseFocusOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            ExpenseFocusOption.STUDY_DAILY -> "Food, transport, education & hangout"
            ExpenseFocusOption.HOUSEHOLD_BILLS -> "Groceries, rent, utilities & family"
            ExpenseFocusOption.WORK_MULTI -> "Work tools, subscriptions & transfers"
            ExpenseFocusOption.ALL_CATEGORIES -> "All categories"
        }
        AppLanguage.BN -> when (option) {
            ExpenseFocusOption.STUDY_DAILY -> "খাবার, যাতায়াত, পড়াশোনা ও আড্ডা"
            ExpenseFocusOption.HOUSEHOLD_BILLS -> "বাজার, বাসাভাড়া, বিল ও পরিবার"
            ExpenseFocusOption.WORK_MULTI -> "কাজের খরচ, সাবস্ক্রিপশন ও ট্রান্সফার"
            ExpenseFocusOption.ALL_CATEGORIES -> "সব ধরনের ক্যাটাগরি"
        }
    }

    fun labelSavingsApproach(option: SavingsApproachOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            SavingsApproachOption.GOAL_BASED -> "Goal-based savings targets"
            SavingsApproachOption.MONTHLY_TARGET -> "A fixed amount every month"
            SavingsApproachOption.FLEXIBLE -> "Save whatever is left over"
            SavingsApproachOption.NOT_SURE -> "Not sure yet"
        }
        AppLanguage.BN -> when (option) {
            SavingsApproachOption.GOAL_BASED -> "লক্ষ্যভিত্তিক Savings (Goal-based)"
            SavingsApproachOption.MONTHLY_TARGET -> "প্রতি মাসে নির্দিষ্ট পরিমাণ জমানো"
            SavingsApproachOption.FLEXIBLE -> "যা বেঁচে যায় তাই জমানো"
            SavingsApproachOption.NOT_SURE -> "এখনও নিশ্চিত নই"
        }
    }

    fun labelReminderPref(option: ReminderPreferenceOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            ReminderPreferenceOption.IMPORTANT_ONLY -> "Important reminders only"
            ReminderPreferenceOption.DAILY -> "Daily expense-entry reminder"
            ReminderPreferenceOption.PROGRESS -> "Budget & savings progress updates"
            ReminderPreferenceOption.ALL_CONTROLLED -> "All smart reminders (controlled)"
            ReminderPreferenceOption.NONE -> "No notifications right now"
        }
        AppLanguage.BN -> when (option) {
            ReminderPreferenceOption.IMPORTANT_ONLY -> "শুধু গুরুত্বপূর্ণ Reminder"
            ReminderPreferenceOption.DAILY -> "প্রতিদিন খরচ লেখার Reminder"
            ReminderPreferenceOption.PROGRESS -> "বাজেট ও সঞ্চয়ের অগ্রগতি আপডেট"
            ReminderPreferenceOption.ALL_CONTROLLED -> "সব স্মার্ট Reminder (নিয়ন্ত্রিতভাবে)"
            ReminderPreferenceOption.NONE -> "এখন কোনো নোটিফিকেশন চাই না"
        }
    }

    fun labelBudgetStyle(option: BudgetStyleOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            BudgetStyleOption.MANUAL_CATEGORY -> "Manual budgets per category"
            BudgetStyleOption.SIMPLE_TOTAL -> "One simple total budget"
            BudgetStyleOption.FLEXIBLE_TRACK -> "Just track first, budget later"
            BudgetStyleOption.ADVANCED_RULES -> "Detailed rules & multiple cycles"
        }
        AppLanguage.BN -> when (option) {
            BudgetStyleOption.MANUAL_CATEGORY -> "প্রতিটি ক্যাটাগরিতে আলাদা ম্যানুয়াল বাজেট"
            BudgetStyleOption.SIMPLE_TOTAL -> "একটি সহজ মোট বাজেট"
            BudgetStyleOption.FLEXIBLE_TRACK -> "আগে হিসাব রাখি, বাজেট পরে করব"
            BudgetStyleOption.ADVANCED_RULES -> "বিস্তারিত নিয়ম ও একাধিক সাইকেল"
        }
    }

    fun labelAccountStyle(option: AccountStyleOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            AccountStyleOption.CASH_MOBILE -> "Cash + bKash, Nagad & Rocket"
            AccountStyleOption.BANK_AND_MOBILE -> "Bank + mobile wallets + cash"
            AccountStyleOption.ADD_AS_NEEDED -> "I'll add all types as needed"
            AccountStyleOption.MULTI_PORTFOLIO -> "Multiple banks, cards & investments"
        }
        AppLanguage.BN -> when (option) {
            AccountStyleOption.CASH_MOBILE -> "ক্যাশ + bKash, Nagad ও Rocket"
            AccountStyleOption.BANK_AND_MOBILE -> "ব্যাংক + মোবাইল ওয়ালেট + ক্যাশ"
            AccountStyleOption.ADD_AS_NEEDED -> "দরকারমতো সব ধরনের Account যোগ করব"
            AccountStyleOption.MULTI_PORTFOLIO -> "একাধিক ব্যাংক, কার্ড ও বিনিয়োগ"
        }
    }

    fun labelDashboardStyle(option: DashboardStyleOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            DashboardStyleOption.CLEAN_ORGANIZED -> "Everything together, clean & organized"
            DashboardStyleOption.SIMPLE_FRIENDLY -> "Light, simple & beginner-friendly"
            DashboardStyleOption.BALANCED_HOME -> "Balanced everyday overview & bills"
            DashboardStyleOption.DATA_RICH -> "Detailed analytics, KPIs & cash flow"
        }
        AppLanguage.BN -> when (option) {
            DashboardStyleOption.CLEAN_ORGANIZED -> "সবকিছু একসাথে, পরিষ্কার ও গোছানো"
            DashboardStyleOption.SIMPLE_FRIENDLY -> "হালকা, সহজ ও বন্ধুত্বপূর্ণ"
            DashboardStyleOption.BALANCED_HOME -> "দৈনন্দিন হিসাব ও বিলের ভারসাম্যপূর্ণ ভিউ"
            DashboardStyleOption.DATA_RICH -> "বিস্তারিত অ্যানালিটিক্স, KPI ও ক্যাশ ফ্লো"
        }
    }

    fun reasonText(key: RecommendationReasonKey): String = when (language) {
        AppLanguage.EN -> when (key) {
            RecommendationReasonKey.ALLOWANCE_FRIENDLY -> "Built smoothly around allowance & everyday student spending."
            RecommendationReasonKey.GOAL_BASED_SAVINGS -> "Keeps your goal-based savings targets front and center."
            RecommendationReasonKey.MANUAL_BUDGETS -> "Supports clean manual budgets for every category you choose."
            RecommendationReasonKey.CLEAN_DASHBOARD -> "Clean, organized home view with zero unnecessary clutter."
            RecommendationReasonKey.EVERYDAY_BALANCE -> "Balanced overview for everyday income, bills, and wallets."
            RecommendationReasonKey.HOUSEHOLD_BILLS -> "Highlights upcoming bills, groceries, and monthly essentials."
            RecommendationReasonKey.MONTHLY_SAVINGS_HABIT -> "Helps you steadily grow your monthly savings target."
            RecommendationReasonKey.WORK_FINANCES -> "Designed for work, freelance, and complete money control."
            RecommendationReasonKey.DEEP_ANALYTICS_FOCUS -> "Puts cash-flow curves, KPIs, and deep reports right up front."
            RecommendationReasonKey.MULTI_ACCOUNT_TRACKING -> "Great for tracking multiple banks, cards, and wallets together."
            RecommendationReasonKey.SIMPLE_START -> "Approachable, lightweight layout so tracking feels effortless."
            RecommendationReasonKey.FULL_FLEXIBILITY -> "Full access to every Hisab tool, filter, and advanced report."
        }
        AppLanguage.BN -> when (key) {
            RecommendationReasonKey.ALLOWANCE_FRIENDLY -> "হাতখরচ ও প্রতিদিনের খরচের হিসাব রাখার জন্য একদম মানানসই।"
            RecommendationReasonKey.GOAL_BASED_SAVINGS -> "তোমার লক্ষ্যভিত্তিক Savings টার্গেট সবসময় চোখের সামনে রাখবে।"
            RecommendationReasonKey.MANUAL_BUDGETS -> "প্রতিটি ক্যাটাগরিতে আলাদা করে ম্যানুয়াল Budget সেট করতে সুবিধা হবে।"
            RecommendationReasonKey.CLEAN_DASHBOARD -> "কোনো জটিলতা ছাড়াই পরিষ্কার ও গোছানো হোম ড্যাশবোর্ড।"
            RecommendationReasonKey.EVERYDAY_BALANCE -> "প্রতিদিনের আয়, বিল ও ওয়ালেটের ভারসাম্যপূর্ণ হিসাব।"
            RecommendationReasonKey.HOUSEHOLD_BILLS -> "আসন্ন বিল, বাজার ও মাসিক দরকারি খরচ সহজে ট্র্যাক করে।"
            RecommendationReasonKey.MONTHLY_SAVINGS_HABIT -> "প্রতি মাসে নিয়মিত Savings বাড়াতে সাহায্য করে।"
            RecommendationReasonKey.WORK_FINANCES -> "কাজ, ফ্রিল্যান্সিং ও পূর্ণাঙ্গ আর্থিক নিয়ন্ত্রণের জন্য তৈরি।"
            RecommendationReasonKey.DEEP_ANALYTICS_FOCUS -> "ক্যাশ ফ্লো, KPI ও বিস্তারিত রিপোর্ট সামনেই পাবে।"
            RecommendationReasonKey.MULTI_ACCOUNT_TRACKING -> "একাধিক ব্যাংক, কার্ড ও ওয়ালেট একসাথে পরিচালনা করা সহজ।"
            RecommendationReasonKey.SIMPLE_START -> "সহজ ও হালকা ডিজাইন—শুরু থেকেই হিসাব রাখা হবে আরামদায়ক।"
            RecommendationReasonKey.FULL_FLEXIBILITY -> "Hisab-এর সব টুল, ফিল্টার ও অ্যাডভান্সড রিপোর্টে পূর্ণ প্রবেশাধিকার।"
        }
    }
}

val EnglishOnboardingStrings = OnboardingStrings(
    language = AppLanguage.EN,
    welcomeHeadline = "Hisab — হিসাব",
    welcomeSubline = "Your money has a story. Let's understand it together.",
    welcomeTagline = "Track Every Taka",
    startExperienceCta = "Start Experience",
    setupIntroBadge = "Quick Personalization",
    setupIntroHeadline = "Let's shape Hisab around you",
    setupIntroBody = "Before we begin, let's learn a few important things so Hisab can feel right for you.",
    letsStartCta = "Let's Start",
    languageStepTitle = "Choose your language",
    languageStepSubtitle = "Every question and screen ahead will follow your choice. You can change it anytime in Settings.",
    languageEnSubtitle = "Friendly, clear US English",
    languageBnSubtitle = "সহজ ও স্বাভাবিক বাংলাদেশের বাংলা",
    languageSavedHint = "Saved instantly",
    currencyStepTitle = "Pick your main currency",
    currencyStepSubtitle = "Search or choose below. This only sets your display currency — no account is created yet.",
    currencySearchPlaceholder = "Search code, symbol or name…",
    currencyDefaultBadge = "Default",
    currencyNoResults = "No matching currency found",
    currencyNoAccountNote = "You can change this anytime in Settings.",
    phaseLabelTemplate = "Phase %d of 3",
    questionProgressTemplate = "%d / 3 answered",
    phase1Title = "Getting to know your money",
    phase1Subtitle = "Three quick taps to understand how you use money day to day.",
    phase2Title = "Your financial habits",
    phase2Subtitle = "Tell us what you track, how you save, and how we should remind you.",
    phase3Title = "Make Hisab feel like yours",
    phase3Subtitle = "Pick how budgets, accounts, and your Home view should feel.",
    answerAllToContinueHint = "Pick one option for each question to continue.",
    privacyReassurance = "No bank details, passwords, or sensitive info asked.",
    p1q1Title = "1. What will you mainly use Hisab for?",
    p1q2Title = "2. Where does most of your money come from?",
    p1q3Title = "3. What matters most to you right now?",
    p2q1Title = "1. Which expenses do you track most often?",
    p2q2Title = "2. How do you like to approach savings?",
    p2q3Title = "3. How would you like reminders?",
    p3q1Title = "1. How do you prefer to set up budgets?",
    p3q2Title = "2. Which accounts or wallets do you plan to track?",
    p3q3Title = "3. How should your Home dashboard feel?",
    notifStepBadge = "Smart Reminders",
    notifStepTitle = "Stay gently on top of your money",
    notifStepBody = "Enable notifications so Hisab can send only the reminders you asked for — no spam, ever.",
    notifBenefitBills = "Upcoming bills and due dates before they slip by",
    notifBenefitBudget = "Helpful heads-up when a category budget runs low",
    notifBenefitGoals = "Encouraging check-ins for your savings goals",
    notifBenefitQuiet = "Respects your quiet hours and Settings anytime",
    notifEnableCta = "Enable Notifications",
    notifContinueWithoutCta = "Continue without notifications",
    notifDeniedHint = "No problem! Notifications stay off for now, and you can enable them anytime in Settings.",
    notifGrantedHint = "Notifications are enabled. You're all set!",
    recommendationBadge = "Your Match",
    recommendationTitleStudent = "We think Student Profile is a great match for you!",
    recommendationTitlePersonal = "We think Personal Profile is a great match for you!",
    recommendationTitlePro = "We think Professional Profile is a great match for you!",
    recommendationSubtitle = "Based on your 9 answers. You're always free to pick any mode below — all core features stay available.",
    recommendedChip = "Recommended",
    recommendationReasonHeader = "Why this fits you",
    recommendationContinueCta = "Continue to My Experience",
    recommendationManualNote = "You can switch modes anytime in Settings with zero data loss.",
    cinematicStudentWord = "STUDENT",
    cinematicPersonalWord = "PERSONAL",
    cinematicProWord = "PROFESSIONAL",
    cinematicStudentMicrocopy = "Your money journey, your way.",
    cinematicPersonalMicrocopy = "Your everyday finances, beautifully organized.",
    cinematicProMicrocopy = "See the bigger picture. Take control.",
    cinematicTapToContinue = "Tap anywhere to continue",
    loadingTitleStudent = "Preparing your Student experience...",
    loadingTitlePersonal = "Preparing your Personal experience...",
    loadingTitlePro = "Preparing your Professional experience...",
    loadingStagePrefs = "Applying your preferences & palette…",
    loadingStageWorkspace = "Configuring wallets & categories…",
    loadingStageInsights = "Calibrating budgets & insights…",
    loadingStageReady = "Everything is ready",
    switchingWord = "SWITCHING",
    switchingSubtitleStudent = "Loading your Student experience…",
    switchingSubtitlePersonal = "Loading your Personal experience…",
    switchingSubtitlePro = "Loading your Professional experience…",
    finishStepTitle = "One last step to begin",
    finishStepSubtitle = "Sign in to sync securely or continue offline as a guest, and pick your first wallet.",
)

val BanglaOnboardingStrings = OnboardingStrings(
    language = AppLanguage.BN,
    welcomeHeadline = "Hisab — হিসাব",
    welcomeSubline = "তোমার প্রতিটি টাকার হিসাব থাকুক তোমার হাতেই। চলো, শুরু করি!",
    welcomeTagline = "Track Every Taka",
    startExperienceCta = "Experience শুরু করি",
    setupIntroBadge = "সহজ সাজানো",
    setupIntroHeadline = "Hisab সাজিয়ে নিই তোমার মতো করে",
    setupIntroBody = "অভিজ্ঞতা শুরু করার আগে তোমার সম্পর্কে কয়েকটি গুরুত্বপূর্ণ বিষয় জেনে নিই। এতে Hisab তোমার পছন্দমতো সাজানো যাবে।",
    letsStartCta = "চলো শুরু করি",
    languageStepTitle = "তোমার ভাষা বেছে নাও",
    languageStepSubtitle = "পরের সব প্রশ্ন ও স্ক্রিন তোমার বেছে নেওয়া ভাষায় দেখাবে। Settings থেকে যেকোনো সময় বদলানো যাবে।",
    languageEnSubtitle = "Friendly, clear US English",
    languageBnSubtitle = "সহজ ও স্বাভাবিক বাংলাদেশের বাংলা",
    languageSavedHint = "সাথে সাথেই সেভ হয়েছে",
    currencyStepTitle = "তোমার মূল কারেন্সি বেছে নাও",
    currencyStepSubtitle = "সার্চ করে বা নিচ থেকে বেছে নাও। এতে এখনই কোনো Account তৈরি হবে না।",
    currencySearchPlaceholder = "কোড, চিহ্ন বা নাম লিখে খুঁজো…",
    currencyDefaultBadge = "ডিফল্ট",
    currencyNoResults = "কোনো মিল পাওয়া যায়নি",
    currencyNoAccountNote = "Settings থেকে যেকোনো সময় পরিবর্তন করা যাবে।",
    phaseLabelTemplate = "ধাপ %d / ৩",
    questionProgressTemplate = "%d / ৩ টি উত্তর দেওয়া হয়েছে",
    phase1Title = "তোমার টাকা-পয়সা সম্পর্কে জানি",
    phase1Subtitle = "প্রতিদিন তুমি কীভাবে হিসাব রাখো, জানতে মাত্র ৩টি সহজ প্রশ্ন।",
    phase2Title = "তোমার খরচের ও সঞ্চয়ের অভ্যাস",
    phase2Subtitle = "কোন খরচ ট্র্যাক করো, কীভাবে জমাও আর কেমন Reminder চাও জানাও।",
    phase3Title = "Hisab হোক একদম তোমার মতো",
    phase3Subtitle = "বাজেট, অ্যাকাউন্ট ও হোম স্ক্রিন কেমন দেখতে চাও বেছে নাও।",
    answerAllToContinueHint = "পরের ধাপে যেতে প্রতিটি প্রশ্নের একটি উত্তর দাও।",
    privacyReassurance = "কোনো ব্যাংক তথ্য, পাসওয়ার্ড বা গোপন তথ্য চাওয়া হয় না।",
    p1q1Title = "১. মূলত কোন কাজে Hisab ব্যবহার করবে?",
    p1q2Title = "২. তোমার টাকার মূল উৎস কোনটি?",
    p1q3Title = "৩. এই মুহূর্তে তোমার কাছে সবচেয়ে জরুরি কী?",
    p2q1Title = "১. কোন ধরনের খরচ সবচেয়ে বেশি ট্র্যাক করো?",
    p2q2Title = "২. তুমি কীভাবে Savings করতে পছন্দ করো?",
    p2q3Title = "৩. কেমন Reminder পেতে চাও?",
    p3q1Title = "১. কীভাবে Budget সেট করতে পছন্দ করো?",
    p3q2Title = "২. কোন Account বা ওয়ালেট ব্যবহার করতে চাও?",
    p3q3Title = "৩. হোম ড্যাশবোর্ড কেমন দেখতে চাও?",
    notifStepBadge = "স্মার্ট Reminder",
    notifStepTitle = "সময়মতো থাকো নিশ্চিন্তে",
    notifStepBody = "নোটিফিকেশন চালু করলে শুধু তোমার পছন্দের দরকারি Reminder পাঠানো হবে — কোনো অপ্রয়োজনীয় মেসেজ নয়।",
    notifBenefitBills = "আসন্ন বিল ও পাওনার তারিখ ভুলে যাওয়ার আগেই জানাবে",
    notifBenefitBudget = "কোনো ক্যাটাগরির Budget শেষের দিকে হলে সতর্ক করবে",
    notifBenefitGoals = "Savings লক্ষ্য পূরণে উৎসাহ দেবে",
    notifBenefitQuiet = "নিরব সময় (Quiet Hours) মেনে চলবে, Settings-এ নিয়ন্ত্রণ থাকবে",
    notifEnableCta = "নোটিফিকেশন চালু করো",
    notifContinueWithoutCta = "নোটিফিকেশন ছাড়াই এগিয়ে যাই",
    notifDeniedHint = "কোনো সমস্যা নেই! আপাতত নোটিফিকেশন বন্ধ থাকছে, Settings থেকে যেকোনো সময় চালু করতে পারবে।",
    notifGrantedHint = "নোটিফিকেশন চালু হয়েছে। সব তৈরি!",
    recommendationBadge = "তোমার জন্য সেরা মিল",
    recommendationTitleStudent = "আমাদের মনে হয় Student Profile তোমার জন্য ভালো হবে!",
    recommendationTitlePersonal = "আমাদের মনে হয় Personal Profile তোমার জন্য ভালো হবে!",
    recommendationTitlePro = "আমাদের মনে হয় Professional Profile তোমার জন্য ভালো হবে!",
    recommendationSubtitle = "তোমার ৯টি উত্তরের ভিত্তিতে সাজানো। চাইলে নিচ থেকে অন্য যেকোনো Profile বেছে নিতে পারবে।",
    recommendedChip = "প্রস্তাবিত",
    recommendationReasonHeader = "কেন এটি তোমার জন্য মানানসই",
    recommendationContinueCta = "আমার Experience শুরু করি",
    recommendationManualNote = "যেকোনো সময় Settings থেকে Profile বদলানো যাবে — কোনো তথ্য হারাবে না।",
    cinematicStudentWord = "STUDENT",
    cinematicPersonalWord = "PERSONAL",
    cinematicProWord = "PROFESSIONAL",
    cinematicStudentMicrocopy = "তোমার প্রতিটি টাকার হিসাব, এবার আরও সহজ।",
    cinematicPersonalMicrocopy = "প্রতিদিনের আর্থিক জীবন, এবার আরও গোছানো।",
    cinematicProMicrocopy = "বিস্তারিত হিসাব, পরিষ্কার সিদ্ধান্ত।",
    cinematicTapToContinue = "এগিয়ে যেতে যেকোনো জায়গায় ট্যাপ করো",
    loadingTitleStudent = "স্টুডেন্ট মোড প্রস্তুত হচ্ছে...",
    loadingTitlePersonal = "পার্সোনাল মোড প্রস্তুত হচ্ছে...",
    loadingTitlePro = "প্রফেশনাল মোড প্রস্তুত হচ্ছে...",
    loadingStagePrefs = "তোমার পছন্দ ও থিম সাজানো হচ্ছে…",
    loadingStageWorkspace = "ওয়ালেট ও ক্যাটাগরি প্রস্তুত হচ্ছে…",
    loadingStageInsights = "বাজেট ও হিসাব সাজানো হচ্ছে…",
    loadingStageReady = "সবকিছু প্রস্তুত",
    switchingWord = "পরিবর্তন হচ্ছে",
    switchingSubtitleStudent = "Student মোড সাজানো হচ্ছে…",
    switchingSubtitlePersonal = "Personal মোড সাজানো হচ্ছে…",
    switchingSubtitlePro = "Professional মোড সাজানো হচ্ছে…",
    finishStepTitle = "শুরু করার শেষ ধাপ",
    finishStepSubtitle = "ক্লাউডে সিঙ্ক করতে সাইন-ইন করো অথবা অফলাইনে গেস্ট হিসেবে এগিয়ে যাও।",
)

fun onboardingStringsFor(language: AppLanguage): OnboardingStrings = when (language) {
    AppLanguage.EN -> EnglishOnboardingStrings
    AppLanguage.BN -> BanglaOnboardingStrings
}
