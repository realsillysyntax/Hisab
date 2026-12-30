package com.example.ui.components
import com.zakiahasan.hisab.R

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centralized bespoke duotone icon & multi-color wallet emblem registry for Hisab-à¦¹à¦¿à¦¸à¦¾à¦¬.
 *
 * All icons are 100% original bundled Android Vector Drawables (`res/drawable/ic_*.xml`)
 * crafted with cohesive optical weight, rounded geometry, and two-tone alpha depth so they
 * adapt seamlessly to every Theme Studio preset (Light & Dark) at any DPI.
 */
object HisabIconPack {

    val allCategoryKeys: List<String> = listOf(
        "restaurant",
        "shopping_basket",
        "directions_bus",
        "home",
        "bolt",
        "wifi",
        "local_hospital",
        "school",
        "shopping_bag",
        "family_restroom",
        "movie",
        "payments",
        "storefront",
        "laptop",
        "card_giftcard",
        "savings",
        "more_horiz",
    )

    val allAccountTypes: List<String> = listOf(
        "CASH",
        "BANK",
        "BKASH",
        "NAGAD",
        "ROCKET",
        "SAVINGS",
        "CREDIT_CARD",
        "CUSTOM",
    )

    val allToolKeys: List<String> = listOf(
        "plan",
        "recurring",
        "debts",
        "goals",
        "journal",
        "splitter",
        "accounts",
        "themes",
        "rewards",
        "settings",
    )

    val allMoodKeys: List<String> = listOf("CALM", "MINDFUL", "PROUD", "CAUTIOUS")

    @DrawableRes
    fun categoryDrawable(key: String): Int = when (key) {
        "restaurant" -> R.drawable.ic_cat_restaurant
        "shopping_basket" -> R.drawable.ic_cat_grocery
        "directions_bus" -> R.drawable.ic_cat_transport
        "home" -> R.drawable.ic_cat_home
        "bolt" -> R.drawable.ic_cat_electricity
        "wifi" -> R.drawable.ic_cat_internet
        "local_hospital" -> R.drawable.ic_cat_health
        "school" -> R.drawable.ic_cat_education
        "shopping_bag" -> R.drawable.ic_cat_shopping
        "family_restroom" -> R.drawable.ic_cat_family
        "movie" -> R.drawable.ic_cat_entertainment
        "payments" -> R.drawable.ic_cat_salary
        "storefront" -> R.drawable.ic_cat_business
        "laptop" -> R.drawable.ic_cat_freelance
        "card_giftcard" -> R.drawable.ic_cat_gift
        "savings" -> R.drawable.ic_cat_savings
        else -> R.drawable.ic_cat_other
    }

    @DrawableRes
    fun accountDrawable(type: String): Int = when (type.uppercase()) {
        "CASH" -> R.drawable.ic_acc_cash
        "BANK" -> R.drawable.ic_acc_bank
        "BKASH" -> R.drawable.ic_acc_bkash
        "NAGAD" -> R.drawable.ic_acc_nagad
        "ROCKET" -> R.drawable.ic_acc_rocket
        "SAVINGS" -> R.drawable.ic_acc_savings
        "CREDIT_CARD" -> R.drawable.ic_acc_credit_card
        else -> R.drawable.ic_acc_custom
    }

    fun accountAccentColor(type: String): Color = when (type.uppercase()) {
        "CASH" -> Color(0xFF10B981)
        "BANK" -> Color(0xFF1E40AF)
        "BKASH" -> Color(0xFFE2136E)
        "NAGAD" -> Color(0xFFF15A24)
        "ROCKET" -> Color(0xFF8C3494)
        "SAVINGS" -> Color(0xFF0D9488)
        "CREDIT_CARD" -> Color(0xFF334155)
        else -> Color(0xFF2563EB)
    }

    @DrawableRes
    fun navDrawable(route: String, selected: Boolean): Int = when (route) {
        "home" -> if (selected) R.drawable.ic_nav_home_active else R.drawable.ic_nav_home
        "ledger" -> if (selected) R.drawable.ic_nav_ledger_active else R.drawable.ic_nav_ledger
        "insights" -> if (selected) R.drawable.ic_nav_insights_active else R.drawable.ic_nav_insights
        "more" -> if (selected) R.drawable.ic_nav_more_active else R.drawable.ic_nav_more
        else -> R.drawable.ic_nav_add
    }

    @DrawableRes
    fun toolDrawable(key: String): Int = when (key) {
        "plan", "budget" -> R.drawable.ic_tool_budget
        "recurring", "bills" -> R.drawable.ic_tool_bills
        "debts" -> R.drawable.ic_tool_debts
        "goals" -> R.drawable.ic_tool_goals
        "journal" -> R.drawable.ic_tool_journal
        "splitter" -> R.drawable.ic_tool_splitter
        "accounts" -> R.drawable.ic_tool_accounts
        "themes" -> R.drawable.ic_tool_themes
        "rewards" -> R.drawable.ic_tool_rewards
        "settings" -> R.drawable.ic_tool_settings
        else -> R.drawable.ic_cat_other
    }

    @DrawableRes
    fun actionDrawable(key: String): Int = when (key) {
        "expense" -> R.drawable.ic_action_expense
        "income" -> R.drawable.ic_action_income
        "transfer" -> R.drawable.ic_action_transfer
        "receipt" -> R.drawable.ic_action_receipt
        "voice" -> R.drawable.ic_action_voice
        else -> R.drawable.ic_nav_add
    }

    @DrawableRes
    fun moodDrawable(mood: String): Int = when (mood.uppercase()) {
        "MINDFUL" -> R.drawable.ic_mood_mindful
        "PROUD" -> R.drawable.ic_mood_proud
        "CAUTIOUS" -> R.drawable.ic_mood_cautious
        else -> R.drawable.ic_mood_calm
    }

    @DrawableRes
    fun emptyStateDrawable(kind: EmptyStateKind): Int = when (kind) {
        EmptyStateKind.NO_TRANSACTIONS -> R.drawable.ic_action_receipt
        EmptyStateKind.NO_FILTER_MATCHES -> R.drawable.ic_ui_search_off
        EmptyStateKind.INSUFFICIENT_ANALYTICS -> R.drawable.ic_nav_insights_active
        EmptyStateKind.NO_BUDGETS -> R.drawable.ic_tool_budget
        EmptyStateKind.NO_BILLS -> R.drawable.ic_tool_bills
        EmptyStateKind.NO_DEBTS -> R.drawable.ic_tool_debts
        EmptyStateKind.NO_GOALS -> R.drawable.ic_tool_goals
        EmptyStateKind.NO_JOURNAL -> R.drawable.ic_tool_journal
        EmptyStateKind.NO_ACCOUNTS -> R.drawable.ic_tool_accounts
        EmptyStateKind.SYNC_ERROR -> R.drawable.ic_status_offline
    }
}

/**
 * Multi-color bespoke wallet emblem badge for Cash, Bank, bKash, Nagad, Rocket,
 * Savings, Credit Card, and custom accounts. No tint applied so original multi-tone
 * depth shines clearly on both light and dark surfaces.
 */
@Composable
fun HisabAccountBadge(
    accountType: String,
    size: Dp = 40.dp,
    contentDescription: String? = accountType,
    modifier: Modifier = Modifier,
) {
    val corner = (size.value * 0.28f).dp
    val accent = HisabIconPack.accountAccentColor(accountType)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(corner),
                ambientColor = accent.copy(alpha = 0.28f),
                spotColor = accent.copy(alpha = 0.28f),
            )
            .clip(RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(HisabIconPack.accountDrawable(accountType)),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size),
        )
    }
}

/**
 * Glossy duotone badge container for tools, More Hub destinations, Journal moods,
 * and feature headers. Harmonizes automatically with any Theme Studio accent color.
 */
@Composable
fun HisabToolBadge(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    iconBg: Color,
    size: Dp = 42.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    val corner = (size.value * 0.29f).dp
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        iconTint.copy(alpha = 0.22f),
                        iconBg,
                    ),
                ),
            )
            .border(
                width = 1.dp,
                color = iconTint.copy(alpha = 0.28f),
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}

/**
 * Compact duotone badge for quick action triggers and inline feature accents.
 */
@Composable
fun HisabDuotoneIcon(
    @DrawableRes iconRes: Int,
    tint: Color,
    size: Dp = 22.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size),
    )
}
