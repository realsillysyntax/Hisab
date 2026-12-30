package com.zakiahasan.hisab.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.core.ExperienceProfileCatalog
import com.zakiahasan.hisab.core.ExperienceProfileConfig
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors

/**
 * Student-focused card showing real current-month spending in Education, Food & Dining, and Transport.
 */
@Composable
fun EducationFocusCard(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    monthStartMillis: Long,
    currency: String,
    isBangla: Boolean,
    bnDigits: Boolean,
    masked: Boolean,
    accent: Color,
    s: HisabStrings,
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val catMap = categories.associateBy { it.id }
    val focusIds = ExperienceProfileCatalog.STUDENT_FOCUS_CATEGORIES

    val totals = focusIds.map { id ->
        val sum = transactions
            .filter { it.txType == "EXPENSE" && it.categoryId == id && it.txTimestampMillis >= monthStartMillis }
            .sumOf { it.reportingAmountMinor }
        Triple(id, catMap[id], sum)
    }

    PremiumCard(
        borderColor = extra.border,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_education_focus_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                HisabToolBadge(
                    iconRes = R.drawable.ic_cat_education,
                    iconTint = accent,
                    iconBg = accent.copy(alpha = 0.14f),
                    size = 38.dp,
                    contentDescription = s.profileEducationFocusTitle,
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    HisabText(
                        text = s.profileEducationFocusTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    HisabText(
                        text = s.profileEducationFocusSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            TextButton(
                onClick = onAddExpense,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                HisabText(s.add, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            totals.forEach { (id, cat, amount) ->
                val catColor = Color(cat?.colorHex ?: 0xFF607D69)
                val label = when {
                    cat != null && isBangla -> cat.nameBn
                    cat != null -> cat.nameEn
                    else -> id
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extra.subtleSurface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(catColor),
                            )
                            HisabText(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        MoneyText(
                            text = MoneyMath.formatMoney(amount, currency, bnDigits, privacyMasked = masked),
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.textPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact savings goals progress card shown on Student and Personal home dashboards.
 */
@Composable
fun SavingsGoalsSnapshotCard(
    goals: List<SavingsGoalEntity>,
    currency: String,
    bnDigits: Boolean,
    masked: Boolean,
    accent: Color,
    s: HisabStrings,
    onOpenGoals: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val activeGoals = goals.filter { !it.completed }.ifEmpty { goals }.take(2)

    HisabCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_savings_goals_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                HisabToolBadge(
                    iconRes = R.drawable.ic_tool_goals,
                    iconTint = accent,
                    iconBg = accent.copy(alpha = 0.14f),
                    size = 36.dp,
                    contentDescription = s.profileGoalsSnapshotTitle,
                )
                Spacer(Modifier.width(10.dp))
                HisabText(
                    text = s.profileGoalsSnapshotTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(
                onClick = onOpenGoals,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                HisabText(
                    text = if (goals.isEmpty()) s.profileNoGoalsCta else s.seeAll,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        if (activeGoals.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            HisabText(
                text = s.profileNoGoalsTitle,
                style = MaterialTheme.typography.bodySmall,
                color = extra.textSecondary,
            )
        } else {
            Spacer(Modifier.height(10.dp))
            activeGoals.forEachIndexed { idx, g ->
                if (idx > 0) {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = extra.border.copy(alpha = 0.55f))
                    Spacer(Modifier.height(10.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HisabText(
                            text = g.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = extra.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        MoneyText(
                            text = "${MoneyMath.formatMoney(g.savedMinor, currency, bnDigits, privacyMasked = masked)} / ${MoneyMath.formatMoney(g.targetMinor, currency, bnDigits, privacyMasked = masked)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textSecondary,
                        )
                    }
                    HisabBudgetProgressBar(
                        spentMinor = g.savedMinor,
                        limitMinor = g.targetMinor.coerceAtLeast(1L),
                        healthyLabel = "",
                        approachingLabel = "",
                        exceededLabel = "",
                    )
                }
            }
        }
    }
}

/**
 * Contextual tip card tailored to the active Experience Profile with a single clear CTA.
 */
@Composable
fun ProfileTipCard(
    config: ExperienceProfileConfig,
    s: HisabStrings,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val accent = Color(config.accentHex)

    PremiumCard(
        borderColor = extra.border,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_profile_tip_card"),
    ) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ui_sparkle),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HisabText(
                    text = config.tipTitle(s),
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                HisabText(
                    text = config.tipBody(s),
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
                TextButton(
                    onClick = onActionClick,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    HisabText(
                        text = config.tipCtaLabel(s),
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * Clean shortcut card giving Student users effortless access to every advanced Hisab tool.
 */
@Composable
fun AllToolsShortcutCard(
    s: HisabStrings,
    onOpenAllTools: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    HisabCard(
        onClick = onOpenAllTools,
        contentPadding = 14.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_all_tools_shortcut"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                HisabToolBadge(
                    iconRes = R.drawable.ic_nav_more_active,
                    iconTint = extra.primary,
                    iconBg = extra.primarySoft,
                    size = 40.dp,
                    contentDescription = s.profileAllToolsTitle,
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    HisabText(
                        text = s.profileAllToolsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    HisabText(
                        text = s.profileAllToolsDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = s.profileAllToolsTitle,
                tint = extra.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
