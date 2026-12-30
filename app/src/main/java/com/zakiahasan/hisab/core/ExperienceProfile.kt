package com.zakiahasan.hisab.core

import androidx.annotation.DrawableRes
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.i18n.HisabStrings

/**
 * Presentation and personalization profile for Hisab.
 *
 * Switching profiles NEVER modifies, resets, deletes, or duplicates any financial data,
 * accounts, balances, budgets, savings goals, or transactions.
 */
enum class ExperienceProfile(val key: String) {
    STUDENT("student"),
    PROFESSIONAL("professional"),
    PERSONAL("personal");

    companion object {
        fun fromKey(raw: String?): ExperienceProfile =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: PERSONAL
    }
}

enum class HomeWidgetId {
    HERO_BALANCE,
    QUICK_ACTIONS,
    PROFILE_TIP,
    EDUCATION_FOCUS,
    ACCOUNTS_CAROUSEL,
    DUES_AND_UPCOMING,
    SAVINGS_GOALS,
    SPENDING_CHART,
    SMART_INSIGHT,
    RECENT_TRANSACTIONS,
    ALL_TOOLS_SHORTCUT,
}

enum class HomeQuickActionId {
    EXPENSE,
    INCOME,
    TRANSFER,
    SCAN_RECEIPT,
    VOICE,
    BUDGETS,
    GOALS,
    DUES,
}

enum class MoreToolId {
    PLAN_BUDGETS,
    DUES_DEBTS,
    RECURRING,
    JOURNAL,
    SPLITTER,
    ACCOUNTS,
    THEMES,
    REWARDS,
    SETTINGS,
}

data class ExperienceProfileConfig(
    val profile: ExperienceProfile,
    val accentHex: Long,
    val accentSecondaryHex: Long,
    @param:DrawableRes val illustrationRes: Int,
    @param:DrawableRes val iconRes: Int,
    val dashboardWidgets: List<HomeWidgetId>,
    val primaryQuickActions: List<HomeQuickActionId>,
    val secondaryQuickActions: List<HomeQuickActionId>,
    val recentTxLimit: Int,
    val defaultCategoryOrderExpense: List<String>,
    val defaultCategoryOrderIncome: List<String>,
    val defaultOverviewRangeDays: Int,
    val insightsCompactMode: Boolean,
    val moreToolOrder: List<MoreToolId>,
    val recommendedPlanTab: Int,
    val heroShowsSafeSpendPrimary: Boolean,
) {
    fun title(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentTitle
        ExperienceProfile.PROFESSIONAL -> s.profileProfessionalTitle
        ExperienceProfile.PERSONAL -> s.profilePersonalTitle
    }

    fun shortDescription(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentShortDesc
        ExperienceProfile.PROFESSIONAL -> s.profileProfessionalShortDesc
        ExperienceProfile.PERSONAL -> s.profilePersonalShortDesc
    }

    fun badgeLabel(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentBadge
        ExperienceProfile.PROFESSIONAL -> s.profileProfessionalBadge
        ExperienceProfile.PERSONAL -> s.profilePersonalBadge
    }

    fun bullets(s: HisabStrings): List<String> = when (profile) {
        ExperienceProfile.STUDENT -> listOf(
            s.profileStudentBullet1,
            s.profileStudentBullet2,
            s.profileStudentBullet3,
            s.profileStudentBullet4,
        )
        ExperienceProfile.PROFESSIONAL -> listOf(
            s.profileProfessionalBullet1,
            s.profileProfessionalBullet2,
            s.profileProfessionalBullet3,
            s.profileProfessionalBullet4,
            s.profileProfessionalBullet5,
        )
        ExperienceProfile.PERSONAL -> listOf(
            s.profilePersonalBullet1,
            s.profilePersonalBullet2,
            s.profilePersonalBullet3,
            s.profilePersonalBullet4,
        )
    }

    fun heroBalanceTitle(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentHeroTitle
        ExperienceProfile.PROFESSIONAL -> s.totalBalance
        ExperienceProfile.PERSONAL -> s.totalBalance
    }

    fun heroContextLabel(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentHeroContext
        ExperienceProfile.PROFESSIONAL -> s.profileProfessionalHeroContext
        ExperienceProfile.PERSONAL -> s.combinedContext
    }

    fun tipTitle(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentTipTitle
        ExperienceProfile.PROFESSIONAL -> s.profileProfessionalTipTitle
        ExperienceProfile.PERSONAL -> s.profilePersonalTipTitle
    }

    fun tipBody(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentTipBody
        ExperienceProfile.PROFESSIONAL -> s.profileProfessionalTipBody
        ExperienceProfile.PERSONAL -> s.profilePersonalTipBody
    }

    fun tipCtaLabel(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentTipCta
        ExperienceProfile.PROFESSIONAL -> s.profileProfessionalTipCta
        ExperienceProfile.PERSONAL -> s.profilePersonalTipCta
    }

    fun emptyTxTitle(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentEmptyTitle
        ExperienceProfile.PROFESSIONAL -> s.noTransactionsTitle
        ExperienceProfile.PERSONAL -> s.noTransactionsTitle
    }

    fun emptyTxBody(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileStudentEmptyBody
        ExperienceProfile.PROFESSIONAL -> s.profileProfessionalEmptyBody
        ExperienceProfile.PERSONAL -> s.noTransactionsBody
    }

    fun switchDoneMessage(s: HisabStrings): String = when (profile) {
        ExperienceProfile.STUDENT -> s.profileSwitchedToStudent
        ExperienceProfile.PROFESSIONAL -> s.profileSwitchedToProfessional
        ExperienceProfile.PERSONAL -> s.profileSwitchedToPersonal
    }
}

object ExperienceProfileCatalog {
    val STUDENT_FOCUS_CATEGORIES = listOf("cat_education", "cat_food", "cat_transport")

    val student: ExperienceProfileConfig = ExperienceProfileConfig(
        profile = ExperienceProfile.STUDENT,
        accentHex = 0xFF38BDF8,
        accentSecondaryHex = 0xFF34D399,
        illustrationRes = R.drawable.img_profile_student_1798395737776,
        iconRes = R.drawable.ic_cat_education,
        dashboardWidgets = listOf(
            HomeWidgetId.HERO_BALANCE,
            HomeWidgetId.QUICK_ACTIONS,
            HomeWidgetId.EDUCATION_FOCUS,
            HomeWidgetId.SAVINGS_GOALS,
            HomeWidgetId.SPENDING_CHART,
            HomeWidgetId.DUES_AND_UPCOMING,
            HomeWidgetId.RECENT_TRANSACTIONS,
            HomeWidgetId.PROFILE_TIP,
            HomeWidgetId.ALL_TOOLS_SHORTCUT,
        ),
        primaryQuickActions = listOf(
            HomeQuickActionId.EXPENSE,
            HomeQuickActionId.INCOME,
            HomeQuickActionId.GOALS,
        ),
        secondaryQuickActions = listOf(
            HomeQuickActionId.BUDGETS,
            HomeQuickActionId.VOICE,
        ),
        recentTxLimit = 4,
        defaultCategoryOrderExpense = listOf(
            "cat_education",
            "cat_food",
            "cat_transport",
            "cat_mobile",
            "cat_groceries",
            "cat_entertainment",
            "cat_shopping",
            "cat_health",
            "cat_bills",
            "cat_rent",
            "cat_family",
            "cat_other_expense",
        ),
        defaultCategoryOrderIncome = listOf(
            "cat_gift",
            "cat_freelance",
            "cat_other_income",
            "cat_salary",
            "cat_business",
        ),
        defaultOverviewRangeDays = 7,
        insightsCompactMode = true,
        moreToolOrder = listOf(
            MoreToolId.PLAN_BUDGETS,
            MoreToolId.RECURRING,
            MoreToolId.ACCOUNTS,
            MoreToolId.DUES_DEBTS,
            MoreToolId.JOURNAL,
            MoreToolId.SPLITTER,
        ),
        recommendedPlanTab = 3,
        heroShowsSafeSpendPrimary = true,
    )

    val professional: ExperienceProfileConfig = ExperienceProfileConfig(
        profile = ExperienceProfile.PROFESSIONAL,
        accentHex = 0xFF6366F1,
        accentSecondaryHex = 0xFFFBBF24,
        illustrationRes = R.drawable.img_profile_professional_1798395738476,
        iconRes = R.drawable.ic_cat_business,
        dashboardWidgets = listOf(
            HomeWidgetId.HERO_BALANCE,
            HomeWidgetId.QUICK_ACTIONS,
            HomeWidgetId.ACCOUNTS_CAROUSEL,
            HomeWidgetId.DUES_AND_UPCOMING,
            HomeWidgetId.SPENDING_CHART,
            HomeWidgetId.SMART_INSIGHT,
            HomeWidgetId.RECENT_TRANSACTIONS,
            HomeWidgetId.PROFILE_TIP,
        ),
        primaryQuickActions = listOf(
            HomeQuickActionId.EXPENSE,
            HomeQuickActionId.INCOME,
            HomeQuickActionId.TRANSFER,
        ),
        secondaryQuickActions = listOf(
            HomeQuickActionId.SCAN_RECEIPT,
            HomeQuickActionId.VOICE,
        ),
        recentTxLimit = 6,
        defaultCategoryOrderExpense = listOf(
            "cat_bills",
            "cat_rent",
            "cat_transport",
            "cat_food",
            "cat_groceries",
            "cat_mobile",
            "cat_family",
            "cat_health",
            "cat_shopping",
            "cat_education",
            "cat_entertainment",
            "cat_other_expense",
        ),
        defaultCategoryOrderIncome = listOf(
            "cat_salary",
            "cat_business",
            "cat_freelance",
            "cat_gift",
            "cat_other_income",
        ),
        defaultOverviewRangeDays = 30,
        insightsCompactMode = false,
        moreToolOrder = listOf(
            MoreToolId.ACCOUNTS,
            MoreToolId.DUES_DEBTS,
            MoreToolId.RECURRING,
            MoreToolId.PLAN_BUDGETS,
            MoreToolId.SPLITTER,
            MoreToolId.JOURNAL,
        ),
        recommendedPlanTab = 2,
        heroShowsSafeSpendPrimary = false,
    )

    val personal: ExperienceProfileConfig = ExperienceProfileConfig(
        profile = ExperienceProfile.PERSONAL,
        accentHex = 0xFF10B981,
        accentSecondaryHex = 0xFF2DD4BF,
        illustrationRes = R.drawable.img_profile_personal_1798395739134,
        iconRes = R.drawable.ic_cat_home,
        dashboardWidgets = listOf(
            HomeWidgetId.HERO_BALANCE,
            HomeWidgetId.QUICK_ACTIONS,
            HomeWidgetId.ACCOUNTS_CAROUSEL,
            HomeWidgetId.SPENDING_CHART,
            HomeWidgetId.DUES_AND_UPCOMING,
            HomeWidgetId.SAVINGS_GOALS,
            HomeWidgetId.SMART_INSIGHT,
            HomeWidgetId.RECENT_TRANSACTIONS,
            HomeWidgetId.PROFILE_TIP,
        ),
        primaryQuickActions = listOf(
            HomeQuickActionId.EXPENSE,
            HomeQuickActionId.INCOME,
            HomeQuickActionId.TRANSFER,
        ),
        secondaryQuickActions = listOf(
            HomeQuickActionId.SCAN_RECEIPT,
            HomeQuickActionId.VOICE,
        ),
        recentTxLimit = 5,
        defaultCategoryOrderExpense = listOf(
            "cat_food",
            "cat_groceries",
            "cat_transport",
            "cat_rent",
            "cat_bills",
            "cat_mobile",
            "cat_health",
            "cat_family",
            "cat_shopping",
            "cat_education",
            "cat_entertainment",
            "cat_other_expense",
        ),
        defaultCategoryOrderIncome = listOf(
            "cat_salary",
            "cat_freelance",
            "cat_business",
            "cat_gift",
            "cat_other_income",
        ),
        defaultOverviewRangeDays = 7,
        insightsCompactMode = false,
        moreToolOrder = listOf(
            MoreToolId.PLAN_BUDGETS,
            MoreToolId.ACCOUNTS,
            MoreToolId.RECURRING,
            MoreToolId.DUES_DEBTS,
            MoreToolId.JOURNAL,
            MoreToolId.SPLITTER,
        ),
        recommendedPlanTab = 0,
        heroShowsSafeSpendPrimary = true,
    )

    val all: List<ExperienceProfileConfig> = listOf(student, professional, personal)

    fun configFor(profile: ExperienceProfile): ExperienceProfileConfig = when (profile) {
        ExperienceProfile.STUDENT -> student
        ExperienceProfile.PROFESSIONAL -> professional
        ExperienceProfile.PERSONAL -> personal
    }

    /**
     * Orders categories according to the active profile's suggestion order without removing any category.
     */
    fun prioritizeCategories(
        categories: List<CategoryEntity>,
        kind: String,
        profile: ExperienceProfile,
    ): List<CategoryEntity> {
        val cfg = configFor(profile)
        val priority = if (kind == "INCOME") cfg.defaultCategoryOrderIncome else cfg.defaultCategoryOrderExpense
        val rankMap = priority.withIndex().associate { (idx, id) -> id to idx }
        return categories.sortedBy { cat -> rankMap[cat.id] ?: (priority.size + 100) }
    }
}
