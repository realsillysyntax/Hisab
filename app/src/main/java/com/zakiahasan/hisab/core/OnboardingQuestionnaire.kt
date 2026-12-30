package com.zakiahasan.hisab.core

import org.json.JSONObject

/**
 * Structured 3-phase × 3-question (9 total) personalized onboarding model.
 * Keeps a single shared financial engine while deterministically recommending
 * the best starting [ExperienceProfile] (Student, Personal, or Professional).
 */
enum class OnboardingPhase(val index: Int, val number: Int) {
    PHASE_1(0, 1), // Getting to Know Your Money
    PHASE_2(1, 2), // Your Financial Habits
    PHASE_3(2, 3), // Make Hisab Feel Like Yours
}

enum class MainUseOption(val key: String) {
    DAILY_SPENDING("daily_spending"),
    COMPLETE_MANAGEMENT("complete_management"),
    BILLS_SAVINGS("bills_savings"),
    BUSINESS_WORK("business_work"),
    NOT_SURE("not_sure"),
}

enum class IncomeSourceOption(val key: String) {
    FAMILY_ALLOWANCE("family_allowance"),
    SALARY("salary"),
    FREELANCE_BUSINESS("freelance_business"),
    MIXED("mixed"),
    NOT_SURE("not_sure"),
}

enum class FinancialPriorityOption(val key: String) {
    SIMPLE_TRACKING("simple_tracking"),
    STAY_IN_BUDGET("stay_in_budget"),
    BALANCED_LIFE("balanced_life"),
    DEEP_ANALYTICS("deep_analytics"),
}

enum class ExpenseFocusOption(val key: String) {
    STUDY_DAILY("study_daily"),
    HOUSEHOLD_BILLS("household_bills"),
    WORK_MULTI("work_multi"),
    ALL_CATEGORIES("all_categories"),
}

enum class SavingsApproachOption(val key: String) {
    GOAL_BASED("goal_based"),
    MONTHLY_TARGET("monthly_target"),
    FLEXIBLE("flexible"),
    NOT_SURE("not_sure"),
}

enum class ReminderPreferenceOption(val key: String) {
    IMPORTANT_ONLY("important_only"),
    DAILY("daily"),
    PROGRESS("progress"),
    ALL_CONTROLLED("all_controlled"),
    NONE("none"),
}

enum class BudgetStyleOption(val key: String) {
    MANUAL_CATEGORY("manual_category"),
    SIMPLE_TOTAL("simple_total"),
    FLEXIBLE_TRACK("flexible_track"),
    ADVANCED_RULES("advanced_rules"),
}

enum class AccountStyleOption(val key: String) {
    CASH_MOBILE("cash_mobile"),
    BANK_AND_MOBILE("bank_and_mobile"),
    ADD_AS_NEEDED("add_as_needed"),
    MULTI_PORTFOLIO("multi_portfolio"),
}

enum class DashboardStyleOption(val key: String) {
    CLEAN_ORGANIZED("clean_organized"),
    SIMPLE_FRIENDLY("simple_friendly"),
    BALANCED_HOME("balanced_home"),
    DATA_RICH("data_rich"),
}

enum class CompanionPersonality(val key: String) {
    FRIENDLY_FUNNY("friendly_funny"),
    CALM_PRACTICAL("calm_practical"),
    CRISP_EXECUTIVE("crisp_executive"),
    ;

    companion object {
        fun fromKey(raw: String?): CompanionPersonality =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: FRIENDLY_FUNNY
    }
}

enum class RecommendationReasonKey {
    ALLOWANCE_FRIENDLY,
    GOAL_BASED_SAVINGS,
    MANUAL_BUDGETS,
    CLEAN_DASHBOARD,
    EVERYDAY_BALANCE,
    HOUSEHOLD_BILLS,
    MONTHLY_SAVINGS_HABIT,
    WORK_FINANCES,
    DEEP_ANALYTICS_FOCUS,
    MULTI_ACCOUNT_TRACKING,
    SIMPLE_START,
    FULL_FLEXIBILITY,
}

data class OnboardingAnswers(
    // Phase 1
    val mainUse: MainUseOption? = null,
    val incomeSource: IncomeSourceOption? = null,
    val priority: FinancialPriorityOption? = null,
    // Phase 2
    val expenseFocus: ExpenseFocusOption? = null,
    val savingsApproach: SavingsApproachOption? = null,
    val reminderPreference: ReminderPreferenceOption? = null,
    // Phase 3
    val budgetStyle: BudgetStyleOption? = null,
    val accountStyle: AccountStyleOption? = null,
    val dashboardStyle: DashboardStyleOption? = null,
    // Companion tone preference (preserved alongside questionnaire answers)
    val companionPersonality: CompanionPersonality = CompanionPersonality.FRIENDLY_FUNNY,
    val updatedAtMillis: Long = 0L,
) {
    val isPhase1Complete: Boolean
        get() = mainUse != null && incomeSource != null && priority != null

    val isPhase2Complete: Boolean
        get() = expenseFocus != null && savingsApproach != null && reminderPreference != null

    val isPhase3Complete: Boolean
        get() = budgetStyle != null && accountStyle != null && dashboardStyle != null

    val isComplete: Boolean
        get() = isPhase1Complete && isPhase2Complete && isPhase3Complete

    val wantsNotifications: Boolean
        get() = reminderPreference != null && reminderPreference != ReminderPreferenceOption.NONE

    fun answeredCount(): Int {
        var count = 0
        if (mainUse != null) count++
        if (incomeSource != null) count++
        if (priority != null) count++
        if (expenseFocus != null) count++
        if (savingsApproach != null) count++
        if (reminderPreference != null) count++
        if (budgetStyle != null) count++
        if (accountStyle != null) count++
        if (dashboardStyle != null) count++
        return count
    }

    fun isPhaseComplete(phase: OnboardingPhase): Boolean = when (phase) {
        OnboardingPhase.PHASE_1 -> isPhase1Complete
        OnboardingPhase.PHASE_2 -> isPhase2Complete
        OnboardingPhase.PHASE_3 -> isPhase3Complete
    }

    fun toJson(): String = JSONObject().apply {
        mainUse?.let { put("mainUse", it.key) }
        incomeSource?.let { put("incomeSource", it.key) }
        priority?.let { put("priority", it.key) }
        expenseFocus?.let { put("expenseFocus", it.key) }
        savingsApproach?.let { put("savingsApproach", it.key) }
        reminderPreference?.let { put("reminderPreference", it.key) }
        budgetStyle?.let { put("budgetStyle", it.key) }
        accountStyle?.let { put("accountStyle", it.key) }
        dashboardStyle?.let { put("dashboardStyle", it.key) }
        put("companionPersonality", companionPersonality.key)
        put("updatedAtMillis", updatedAtMillis)
    }.toString()

    companion object {
        /** Total number of required questionnaire questions (3 phases × 3 questions). */
        const val TOTAL_QUESTIONS = 9
        const val QUESTIONS_PER_PHASE = 3

        /**
         * Preserves the established owner preferences:
         * complete management, family allowance (no personal income), all expense categories,
         * goal-based savings, important reminders only, friendly & funny companion, manual
         * category budgets, add all account types as needed, and a clean organized dashboard.
         * Deterministically recommends [ExperienceProfile.STUDENT].
         */
        val establishedOwnerDefaults: OnboardingAnswers = OnboardingAnswers(
            mainUse = MainUseOption.COMPLETE_MANAGEMENT,
            incomeSource = IncomeSourceOption.FAMILY_ALLOWANCE,
            priority = FinancialPriorityOption.STAY_IN_BUDGET,
            expenseFocus = ExpenseFocusOption.ALL_CATEGORIES,
            savingsApproach = SavingsApproachOption.GOAL_BASED,
            reminderPreference = ReminderPreferenceOption.IMPORTANT_ONLY,
            budgetStyle = BudgetStyleOption.MANUAL_CATEGORY,
            accountStyle = AccountStyleOption.ADD_AS_NEEDED,
            dashboardStyle = DashboardStyleOption.CLEAN_ORGANIZED,
            companionPersonality = CompanionPersonality.FRIENDLY_FUNNY,
            updatedAtMillis = 0L,
        )

        fun fromJson(raw: String?): OnboardingAnswers? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                OnboardingAnswers(
                    mainUse = obj.optString("mainUse").takeIf { it.isNotBlank() }?.let { k ->
                        MainUseOption.entries.firstOrNull { it.key == k }
                    },
                    incomeSource = obj.optString("incomeSource").takeIf { it.isNotBlank() }?.let { k ->
                        IncomeSourceOption.entries.firstOrNull { it.key == k }
                    },
                    priority = obj.optString("priority").takeIf { it.isNotBlank() }?.let { k ->
                        FinancialPriorityOption.entries.firstOrNull { it.key == k }
                    },
                    expenseFocus = obj.optString("expenseFocus").takeIf { it.isNotBlank() }?.let { k ->
                        ExpenseFocusOption.entries.firstOrNull { it.key == k }
                    },
                    savingsApproach = obj.optString("savingsApproach").takeIf { it.isNotBlank() }?.let { k ->
                        SavingsApproachOption.entries.firstOrNull { it.key == k }
                    },
                    reminderPreference = obj.optString("reminderPreference").takeIf { it.isNotBlank() }?.let { k ->
                        ReminderPreferenceOption.entries.firstOrNull { it.key == k }
                    },
                    budgetStyle = obj.optString("budgetStyle").takeIf { it.isNotBlank() }?.let { k ->
                        BudgetStyleOption.entries.firstOrNull { it.key == k }
                    },
                    accountStyle = obj.optString("accountStyle").takeIf { it.isNotBlank() }?.let { k ->
                        AccountStyleOption.entries.firstOrNull { it.key == k }
                    },
                    dashboardStyle = obj.optString("dashboardStyle").takeIf { it.isNotBlank() }?.let { k ->
                        DashboardStyleOption.entries.firstOrNull { it.key == k }
                    },
                    companionPersonality = CompanionPersonality.fromKey(obj.optString("companionPersonality")),
                    updatedAtMillis = obj.optLong("updatedAtMillis", 0L),
                )
            }.getOrNull()
        }
    }
}

data class ProfileRecommendation(
    val profile: ExperienceProfile,
    val studentScore: Int,
    val personalScore: Int,
    val professionalScore: Int,
    val reasons: List<RecommendationReasonKey>,
) {
    fun scoreFor(p: ExperienceProfile): Int = when (p) {
        ExperienceProfile.STUDENT -> studentScore
        ExperienceProfile.PERSONAL -> personalScore
        ExperienceProfile.PROFESSIONAL -> professionalScore
    }
}

/**
 * Transparent deterministic weighted recommendation engine across all 9 onboarding answers.
 * Income source alone never forces a profile—goals, habits, account needs, and dashboard
 * preferences all participate in scoring.
 */
object ProfileRecommendationEngine {

    fun recommend(answers: OnboardingAnswers): ProfileRecommendation {
        var student = 0
        var personal = 0
        var pro = 0

        // Phase 1 Q1 — Main use
        when (answers.mainUse) {
            MainUseOption.DAILY_SPENDING -> { student += 3; personal += 1 }
            MainUseOption.COMPLETE_MANAGEMENT -> { pro += 2; personal += 1 }
            MainUseOption.BILLS_SAVINGS -> { personal += 3; student += 1 }
            MainUseOption.BUSINESS_WORK -> { pro += 4 }
            MainUseOption.NOT_SURE, null -> { personal += 1; student += 1 }
        }

        // Phase 1 Q2 — Income source (strong context signal, never sole decider)
        when (answers.incomeSource) {
            IncomeSourceOption.FAMILY_ALLOWANCE -> { student += 5 }
            IncomeSourceOption.SALARY -> { personal += 4; pro += 1 }
            IncomeSourceOption.FREELANCE_BUSINESS -> { pro += 4; personal += 1 }
            IncomeSourceOption.MIXED -> { personal += 2; pro += 2 }
            IncomeSourceOption.NOT_SURE, null -> { personal += 1; student += 1 }
        }

        // Phase 1 Q3 — What matters most
        when (answers.priority) {
            FinancialPriorityOption.SIMPLE_TRACKING -> { student += 3; personal += 1 }
            FinancialPriorityOption.STAY_IN_BUDGET -> { student += 2; personal += 2; pro += 1 }
            FinancialPriorityOption.BALANCED_LIFE -> { personal += 3; student += 1 }
            FinancialPriorityOption.DEEP_ANALYTICS -> { pro += 4 }
            null -> Unit
        }

        // Phase 2 Q1 — Expense types
        when (answers.expenseFocus) {
            ExpenseFocusOption.STUDY_DAILY -> { student += 3; personal += 1 }
            ExpenseFocusOption.HOUSEHOLD_BILLS -> { personal += 3; pro += 1 }
            ExpenseFocusOption.WORK_MULTI -> { pro += 3 }
            ExpenseFocusOption.ALL_CATEGORIES -> { student += 1; personal += 1; pro += 1 }
            null -> Unit
        }

        // Phase 2 Q2 — Savings approach
        when (answers.savingsApproach) {
            SavingsApproachOption.GOAL_BASED -> { student += 2; personal += 1 }
            SavingsApproachOption.MONTHLY_TARGET -> { personal += 2; pro += 2 }
            SavingsApproachOption.FLEXIBLE -> { student += 2; personal += 1 }
            SavingsApproachOption.NOT_SURE, null -> { student += 1; personal += 1 }
        }

        // Phase 2 Q3 — Reminders preference
        when (answers.reminderPreference) {
            ReminderPreferenceOption.IMPORTANT_ONLY -> { student += 1; personal += 1; pro += 1 }
            ReminderPreferenceOption.DAILY -> { student += 2; personal += 1 }
            ReminderPreferenceOption.PROGRESS -> { personal += 2; pro += 1 }
            ReminderPreferenceOption.ALL_CONTROLLED -> { pro += 2; personal += 1 }
            ReminderPreferenceOption.NONE, null -> Unit
        }

        // Phase 3 Q1 — Budget style
        when (answers.budgetStyle) {
            BudgetStyleOption.MANUAL_CATEGORY -> { student += 2; personal += 2; pro += 1 }
            BudgetStyleOption.SIMPLE_TOTAL -> { student += 3; personal += 1 }
            BudgetStyleOption.FLEXIBLE_TRACK -> { student += 2; personal += 1 }
            BudgetStyleOption.ADVANCED_RULES -> { pro += 3; personal += 1 }
            null -> Unit
        }

        // Phase 3 Q2 — Account style
        when (answers.accountStyle) {
            AccountStyleOption.CASH_MOBILE -> { student += 3; personal += 1 }
            AccountStyleOption.BANK_AND_MOBILE -> { personal += 3; pro += 1 }
            AccountStyleOption.ADD_AS_NEEDED -> { student += 2; personal += 1; pro += 1 }
            AccountStyleOption.MULTI_PORTFOLIO -> { pro += 4 }
            null -> Unit
        }

        // Phase 3 Q3 — Dashboard view
        when (answers.dashboardStyle) {
            DashboardStyleOption.CLEAN_ORGANIZED -> { student += 2; personal += 2 }
            DashboardStyleOption.SIMPLE_FRIENDLY -> { student += 3; personal += 1 }
            DashboardStyleOption.BALANCED_HOME -> { personal += 3 }
            DashboardStyleOption.DATA_RICH -> { pro += 4 }
            null -> Unit
        }

        val winner = when {
            student >= personal && student >= pro && student > 0 -> ExperienceProfile.STUDENT
            pro > personal && pro > student -> ExperienceProfile.PROFESSIONAL
            else -> ExperienceProfile.PERSONAL
        }

        val reasons = buildReasons(winner, answers)
        return ProfileRecommendation(
            profile = winner,
            studentScore = student,
            personalScore = personal,
            professionalScore = pro,
            reasons = reasons,
        )
    }

    private fun buildReasons(
        profile: ExperienceProfile,
        answers: OnboardingAnswers,
    ): List<RecommendationReasonKey> {
        val list = mutableListOf<RecommendationReasonKey>()
        when (profile) {
            ExperienceProfile.STUDENT -> {
                if (answers.incomeSource == IncomeSourceOption.FAMILY_ALLOWANCE) {
                    list += RecommendationReasonKey.ALLOWANCE_FRIENDLY
                }
                if (answers.savingsApproach == SavingsApproachOption.GOAL_BASED) {
                    list += RecommendationReasonKey.GOAL_BASED_SAVINGS
                }
                if (answers.budgetStyle == BudgetStyleOption.MANUAL_CATEGORY) {
                    list += RecommendationReasonKey.MANUAL_BUDGETS
                } else if (answers.priority == FinancialPriorityOption.SIMPLE_TRACKING ||
                    answers.dashboardStyle == DashboardStyleOption.SIMPLE_FRIENDLY
                ) {
                    list += RecommendationReasonKey.SIMPLE_START
                }
                if (answers.dashboardStyle == DashboardStyleOption.CLEAN_ORGANIZED || list.size < 3) {
                    list += RecommendationReasonKey.CLEAN_DASHBOARD
                }
            }
            ExperienceProfile.PERSONAL -> {
                list += RecommendationReasonKey.EVERYDAY_BALANCE
                if (answers.expenseFocus == ExpenseFocusOption.HOUSEHOLD_BILLS ||
                    answers.mainUse == MainUseOption.BILLS_SAVINGS
                ) {
                    list += RecommendationReasonKey.HOUSEHOLD_BILLS
                }
                if (answers.savingsApproach == SavingsApproachOption.MONTHLY_TARGET) {
                    list += RecommendationReasonKey.MONTHLY_SAVINGS_HABIT
                }
                if (list.size < 3) list += RecommendationReasonKey.CLEAN_DASHBOARD
            }
            ExperienceProfile.PROFESSIONAL -> {
                if (answers.mainUse == MainUseOption.BUSINESS_WORK ||
                    answers.incomeSource == IncomeSourceOption.FREELANCE_BUSINESS
                ) {
                    list += RecommendationReasonKey.WORK_FINANCES
                }
                if (answers.priority == FinancialPriorityOption.DEEP_ANALYTICS ||
                    answers.dashboardStyle == DashboardStyleOption.DATA_RICH
                ) {
                    list += RecommendationReasonKey.DEEP_ANALYTICS_FOCUS
                }
                if (answers.accountStyle == AccountStyleOption.MULTI_PORTFOLIO) {
                    list += RecommendationReasonKey.MULTI_ACCOUNT_TRACKING
                }
                if (list.size < 3) list += RecommendationReasonKey.FULL_FLEXIBILITY
            }
        }
        return list.distinct().take(3)
    }

    /**
     * Maps the user's onboarding notification preference into notification toggle flags.
     * Does NOT grant OS permission—that is always checked separately from Android.
     */
    fun applyReminderFlags(pref: ReminderPreferenceOption): ReminderFlags = when (pref) {
        ReminderPreferenceOption.IMPORTANT_ONLY -> ReminderFlags(
            dailyEnabled = false,
            billsEnabled = true,
            debtsEnabled = true,
            goalsEnabled = true,
            budgetsEnabled = true,
            monthlySummaryEnabled = false,
            friendRemindersEnabled = true,
        )
        ReminderPreferenceOption.DAILY -> ReminderFlags(
            dailyEnabled = true,
            billsEnabled = true,
            debtsEnabled = true,
            goalsEnabled = false,
            budgetsEnabled = true,
            monthlySummaryEnabled = false,
            friendRemindersEnabled = true,
        )
        ReminderPreferenceOption.PROGRESS -> ReminderFlags(
            dailyEnabled = false,
            billsEnabled = true,
            debtsEnabled = true,
            goalsEnabled = true,
            budgetsEnabled = true,
            monthlySummaryEnabled = true,
            friendRemindersEnabled = false,
        )
        ReminderPreferenceOption.ALL_CONTROLLED -> ReminderFlags(
            dailyEnabled = true,
            billsEnabled = true,
            debtsEnabled = true,
            goalsEnabled = true,
            budgetsEnabled = true,
            monthlySummaryEnabled = true,
            friendRemindersEnabled = true,
        )
        ReminderPreferenceOption.NONE -> ReminderFlags(
            dailyEnabled = false,
            billsEnabled = false,
            debtsEnabled = false,
            goalsEnabled = false,
            budgetsEnabled = false,
            monthlySummaryEnabled = false,
            friendRemindersEnabled = false,
        )
    }

    data class ReminderFlags(
        val dailyEnabled: Boolean,
        val billsEnabled: Boolean,
        val debtsEnabled: Boolean,
        val goalsEnabled: Boolean,
        val budgetsEnabled: Boolean,
        val monthlySummaryEnabled: Boolean,
        val friendRemindersEnabled: Boolean,
    )
}
