package com.zakiahasan.hisab.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.core.AccountStyleOption
import com.zakiahasan.hisab.core.BudgetStyleOption
import com.zakiahasan.hisab.core.DashboardStyleOption
import com.zakiahasan.hisab.core.ExpenseFocusOption
import com.zakiahasan.hisab.core.FinancialPriorityOption
import com.zakiahasan.hisab.core.IncomeSourceOption
import com.zakiahasan.hisab.core.MainUseOption
import com.zakiahasan.hisab.core.OnboardingAnswers
import com.zakiahasan.hisab.core.OnboardingPhase
import com.zakiahasan.hisab.core.ReminderPreferenceOption
import com.zakiahasan.hisab.core.SavingsApproachOption
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.i18n.OnboardingStrings
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion

/**
 * Renders one phase (EXACTLY 3 questions) of the 3-phase (9-question)
 * personalized Hisab questionnaire. Preserves every selected answer when
 * navigating Back or forward.
 */
@Composable
fun QuestionnairePhaseStep(
    phase: OnboardingPhase,
    answers: OnboardingAnswers,
    onboardingStrings: OnboardingStrings,
    strings: HisabStrings,
    onUpdateAnswers: (OnboardingAnswers) -> Unit,
    onContinue: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current

    val answeredInPhase = when (phase) {
        OnboardingPhase.PHASE_1 -> listOfNotNull(answers.mainUse, answers.incomeSource, answers.priority).size
        OnboardingPhase.PHASE_2 -> listOfNotNull(answers.expenseFocus, answers.savingsApproach, answers.reminderPreference).size
        OnboardingPhase.PHASE_3 -> listOfNotNull(answers.budgetStyle, answers.accountStyle, answers.dashboardStyle).size
    }
    val phaseComplete = answeredInPhase == OnboardingAnswers.QUESTIONS_PER_PHASE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_phase_${phase.number}"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Phase header & segmented progress
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = extra.primarySoft,
                ) {
                    HisabText(
                        text = onboardingStrings.phaseLabel(phase),
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
                HisabText(
                    text = onboardingStrings.questionProgressTemplate.replace("%d", answeredInPhase.toString()),
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // 3-phase progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OnboardingPhase.entries.forEach { p ->
                    val targetFill = when {
                        p.index < phase.index -> 1f
                        p.index == phase.index -> (answeredInPhase / 3f).coerceIn(0.18f, 1f)
                        else -> 0f
                    }
                    val animatedFill by animateFloatAsState(
                        targetValue = targetFill,
                        animationSpec = tween(if (reduced) 0 else HisabMotion.FAST_MS),
                        label = "phase_bar_${p.number}",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(extra.border),
                    ) {
                        if (animatedFill > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedFill)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(extra.primary),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            HisabText(
                text = onboardingStrings.phaseTitle(phase),
                style = MaterialTheme.typography.headlineSmall,
                color = extra.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            HisabText(
                text = onboardingStrings.phaseSubtitle(phase),
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textSecondary,
            )
        }

        // Exactly 3 questions for the active phase
        when (phase) {
            OnboardingPhase.PHASE_1 -> {
                QuestionCardGroup(
                    title = onboardingStrings.p1q1Title,
                    options = MainUseOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelMainUse(opt), opt == answers.mainUse) {
                            onUpdateAnswers(answers.copy(mainUse = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
                QuestionCardGroup(
                    title = onboardingStrings.p1q2Title,
                    options = IncomeSourceOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelIncomeSource(opt), opt == answers.incomeSource) {
                            onUpdateAnswers(answers.copy(incomeSource = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
                QuestionCardGroup(
                    title = onboardingStrings.p1q3Title,
                    options = FinancialPriorityOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelPriority(opt), opt == answers.priority) {
                            onUpdateAnswers(answers.copy(priority = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
            }
            OnboardingPhase.PHASE_2 -> {
                QuestionCardGroup(
                    title = onboardingStrings.p2q1Title,
                    options = ExpenseFocusOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelExpenseFocus(opt), opt == answers.expenseFocus) {
                            onUpdateAnswers(answers.copy(expenseFocus = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
                QuestionCardGroup(
                    title = onboardingStrings.p2q2Title,
                    options = SavingsApproachOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelSavingsApproach(opt), opt == answers.savingsApproach) {
                            onUpdateAnswers(answers.copy(savingsApproach = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
                QuestionCardGroup(
                    title = onboardingStrings.p2q3Title,
                    options = ReminderPreferenceOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelReminderPref(opt), opt == answers.reminderPreference) {
                            onUpdateAnswers(answers.copy(reminderPreference = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
            }
            OnboardingPhase.PHASE_3 -> {
                QuestionCardGroup(
                    title = onboardingStrings.p3q1Title,
                    options = BudgetStyleOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelBudgetStyle(opt), opt == answers.budgetStyle) {
                            onUpdateAnswers(answers.copy(budgetStyle = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
                QuestionCardGroup(
                    title = onboardingStrings.p3q2Title,
                    options = AccountStyleOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelAccountStyle(opt), opt == answers.accountStyle) {
                            onUpdateAnswers(answers.copy(accountStyle = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
                QuestionCardGroup(
                    title = onboardingStrings.p3q3Title,
                    options = DashboardStyleOption.entries.map { opt ->
                        QuestionOption(opt.key, onboardingStrings.labelDashboardStyle(opt), opt == answers.dashboardStyle) {
                            onUpdateAnswers(answers.copy(dashboardStyle = opt, updatedAtMillis = System.currentTimeMillis()))
                        }
                    },
                )
            }
        }

        if (!phaseComplete) {
            HisabText(
                text = onboardingStrings.answerAllToContinueHint,
                style = MaterialTheme.typography.labelSmall,
                color = extra.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        HisabPrimaryButton(
            text = strings.next,
            enabled = phaseComplete,
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_phase_continue_button"),
        )
    }
}

private data class QuestionOption(
    val key: String,
    val label: String,
    val selected: Boolean,
    val onSelect: () -> Unit,
)

@Composable
private fun QuestionCardGroup(
    title: String,
    options: List<QuestionOption>,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    PremiumCard(contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HisabText(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = extra.textPrimary,
                fontWeight = FontWeight.Bold,
            )
            options.forEach { opt ->
                val borderColor by animateColorAsState(
                    targetValue = if (opt.selected) extra.primary else extra.border,
                    animationSpec = tween(if (reduced) 0 else HisabMotion.FAST_MS),
                    label = "q_border_${opt.key}",
                )
                val bgColor by animateColorAsState(
                    targetValue = if (opt.selected) extra.primarySoft.copy(alpha = 0.65f) else extra.surface,
                    animationSpec = tween(if (reduced) 0 else HisabMotion.FAST_MS),
                    label = "q_bg_${opt.key}",
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    border = BorderStroke(if (opt.selected) 1.6.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = opt.onSelect)
                        .testTag("onboarding_q_option_${opt.key}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HisabText(
                            text = opt.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (opt.selected) extra.textPrimary else extra.textSecondary,
                            fontWeight = if (opt.selected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (opt.selected) extra.primary else Color.Transparent)
                                .then(
                                    if (!opt.selected) Modifier else Modifier,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (opt.selected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = opt.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    border = BorderStroke(1.5.dp, extra.border),
                                    modifier = Modifier.size(18.dp),
                                ) {}
                            }
                        }
                    }
                }
            }
        }
    }
}
