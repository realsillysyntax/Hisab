package com.zakiahasan.hisab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.i18n.AiAgentStrings
import com.zakiahasan.hisab.ui.ai.AiActionStatus
import com.zakiahasan.hisab.ui.ai.AiCategorySummaryItem
import com.zakiahasan.hisab.ui.ai.AiPendingActionCard
import com.zakiahasan.hisab.ui.ai.AiProposedAction
import com.zakiahasan.hisab.ui.ai.VoiceState
import com.zakiahasan.hisab.ui.ai.VoiceUiSnapshot
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.MoneyText
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion

@Composable
internal fun AiBadgePill(
    label: String,
    ink: Color,
    background: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = background,
        border = BorderStroke(1.dp, ink.copy(alpha = 0.2f)),
        modifier = modifier,
    ) {
        HisabText(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ink,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
internal fun AiHighlightsBlock(
    title: String,
    items: List<String>,
) {
    val extra = LocalHisabExtraColors.current
    if (items.isEmpty()) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(extra.subtleSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HisabText(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = extra.textSecondary,
            fontWeight = FontWeight.SemiBold,
        )
        items.forEach { bullet ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(extra.primary),
                )
                HisabText(
                    text = bullet,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textPrimary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
internal fun AiCategorySummaryBlock(
    title: String,
    items: List<AiCategorySummaryItem>,
) {
    val extra = LocalHisabExtraColors.current
    if (items.isEmpty()) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(extra.subtleSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HisabText(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = extra.textSecondary,
            fontWeight = FontWeight.SemiBold,
        )
        items.forEachIndexed { idx, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = row.categoryName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (row.note.isNotBlank()) {
                        HisabText(
                            text = row.note,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                MoneyText(
                    text = row.amountDisplay,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (idx < items.lastIndex) {
                HorizontalDivider(color = extra.border, thickness = 0.8.dp)
            }
        }
    }
}

@Composable
internal fun AiActionConfirmationCard(
    messageId: String,
    card: AiPendingActionCard,
    strings: AiAgentStrings,
    useBanglaDigits: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onUndo: () -> Unit,
    onOpenManual: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val act = card.action
    val header = when (act) {
        is AiProposedAction.CreateTransaction -> strings.confirmActionTitleCreateTx
        is AiProposedAction.EditTransaction -> strings.confirmActionTitleEditTx
        is AiProposedAction.CreateBudget -> strings.confirmActionTitleCreateBudget
        is AiProposedAction.AdjustBudget -> strings.confirmActionTitleAdjustBudget
        is AiProposedAction.CreateGoal -> strings.confirmActionTitleCreateGoal
        is AiProposedAction.CreateBill -> strings.confirmActionTitleCreateBill
    }
    val statusColor = when (card.status) {
        AiActionStatus.SAVED -> extra.income
        AiActionStatus.FAILED -> extra.expense
        AiActionStatus.CANCELLED, AiActionStatus.UNDONE -> extra.textSecondary
        else -> extra.primary
    }

    PremiumCard(
        contentPadding = 14.dp,
        cornerRadius = 18.dp,
        borderColor = statusColor.copy(alpha = 0.28f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_action_card_$messageId"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = when (card.status) {
                            AiActionStatus.SAVED -> Icons.Outlined.CheckCircle
                            AiActionStatus.FAILED -> Icons.Outlined.ErrorOutline
                            else -> Icons.Outlined.AutoAwesome
                        },
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp),
                    )
                    HisabText(
                        text = header,
                        style = MaterialTheme.typography.titleSmall,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (card.status == AiActionStatus.SAVED) {
                    AiBadgePill(strings.actionSavedStatus, extra.income, extra.incomeSoft)
                } else if (card.status == AiActionStatus.CANCELLED) {
                    AiBadgePill(strings.actionCancelledStatus, extra.textSecondary, extra.subtleSurface)
                } else if (card.status == AiActionStatus.UNDONE) {
                    AiBadgePill(strings.actionUndoneStatus, extra.textSecondary, extra.subtleSurface)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(extra.subtleSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                when (act) {
                    is AiProposedAction.CreateTransaction -> {
                        DetailRow(strings.fieldType, act.txType)
                        DetailRow(strings.fieldAmount, MoneyMath.formatMoney(act.amountMinor, act.currency, useBanglaDigits), highlight = true)
                        if (act.txType != "TRANSFER") DetailRow(strings.fieldCategory, act.categoryLabel)
                        val accText = if (!act.toAccountLabel.isNullOrBlank()) "${act.accountLabel} → ${act.toAccountLabel}" else act.accountLabel
                        DetailRow(strings.fieldAccount, accText)
                        DetailRow(strings.fieldDate, act.dateDisplay)
                        if (act.description.isNotBlank()) DetailRow(strings.fieldNote, act.description)
                    }
                    is AiProposedAction.EditTransaction -> {
                        DetailRow(strings.fieldPrevious, act.previousSummary)
                        DetailRow(strings.fieldType, act.txType)
                        DetailRow(strings.fieldAmount, MoneyMath.formatMoney(act.amountMinor, act.currency, useBanglaDigits), highlight = true)
                        if (act.txType != "TRANSFER") DetailRow(strings.fieldCategory, act.categoryLabel)
                        val accText = if (!act.toAccountLabel.isNullOrBlank()) "${act.accountLabel} → ${act.toAccountLabel}" else act.accountLabel
                        DetailRow(strings.fieldAccount, accText)
                        DetailRow(strings.fieldDate, act.dateDisplay)
                    }
                    is AiProposedAction.CreateBudget -> {
                        DetailRow(strings.fieldNote, act.name)
                        DetailRow(strings.fieldAmount, MoneyMath.formatMoney(act.amountMinor, act.currency, useBanglaDigits), highlight = true)
                        DetailRow(strings.fieldPeriod, act.period)
                        DetailRow(strings.fieldCategory, act.categoryLabel)
                    }
                    is AiProposedAction.AdjustBudget -> {
                        DetailRow(strings.fieldNote, act.name)
                        DetailRow(strings.fieldPrevious, MoneyMath.formatMoney(act.previousLimitMinor, act.currency, useBanglaDigits))
                        DetailRow(strings.fieldAmount, MoneyMath.formatMoney(act.newLimitMinor, act.currency, useBanglaDigits), highlight = true)
                        DetailRow(strings.fieldPeriod, act.period)
                    }
                    is AiProposedAction.CreateGoal -> {
                        DetailRow(strings.fieldNote, act.title)
                        DetailRow(strings.fieldTarget, MoneyMath.formatMoney(act.targetMinor, act.currency, useBanglaDigits), highlight = true)
                        if (act.savedMinor > 0L) {
                            DetailRow(strings.fieldSaved, MoneyMath.formatMoney(act.savedMinor, act.currency, useBanglaDigits))
                        }
                        DetailRow(strings.fieldDate, act.dateDisplay)
                    }
                    is AiProposedAction.CreateBill -> {
                        DetailRow(strings.fieldNote, act.title)
                        DetailRow(strings.fieldAmount, MoneyMath.formatMoney(act.amountMinor, act.currency, useBanglaDigits), highlight = true)
                        DetailRow(strings.fieldType, act.billType)
                        DetailRow(strings.fieldSchedule, act.schedule)
                        DetailRow(strings.fieldAccount, act.accountLabel)
                        DetailRow(strings.fieldDate, act.dateDisplay)
                    }
                }
            }

            if (!card.errorMessage.isNullOrBlank()) {
                HisabText(
                    text = card.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.expense,
                )
            }

            when (card.status) {
                AiActionStatus.PENDING, AiActionStatus.FAILED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = onConfirm,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extra.primary,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ai_confirm_btn_$messageId"),
                        ) {
                            HisabText(
                                text = strings.confirmAndSave,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ai_cancel_btn_$messageId"),
                        ) {
                            HisabText(
                                text = strings.cancelLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = extra.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                    if (act is AiProposedAction.CreateTransaction) {
                        TextButton(
                            onClick = onOpenManual,
                            modifier = Modifier
                                .align(Alignment.End)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ai_manual_shortcut_$messageId"),
                        ) {
                            HisabText(
                                text = strings.editManuallyLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.primary,
                            )
                        }
                    }
                }
                AiActionStatus.SAVING -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = extra.primary,
                        )
                    }
                }
                AiActionStatus.SAVED -> {
                    if (card.undoRecord != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = onUndo,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ai_undo_btn_$messageId"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Undo,
                                    contentDescription = strings.undoLabel,
                                    tint = extra.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                HisabText(
                                    text = strings.undoLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extra.primary,
                                )
                            }
                        }
                    }
                }
                AiActionStatus.CANCELLED, AiActionStatus.UNDONE -> Unit
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, highlight: Boolean = false) {
    val extra = LocalHisabExtraColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HisabText(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = extra.textSecondary,
        )
        Spacer(Modifier.width(12.dp))
        HisabText(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = if (highlight) extra.primary else extra.textPrimary,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun AiVoiceModePanel(
    visible: Boolean,
    voice: VoiceUiSnapshot,
    strings: AiAgentStrings,
    hasMicPermission: Boolean,
    onRequestPermission: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onToggleMute: () -> Unit,
    onLaunchSystemFallback: () -> Unit,
    onEndVoice: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    AnimatedVisibility(visible = visible) {
        val idlePulse = if (!reduced && voice.state == VoiceState.SPEAKING) {
            val infinite = rememberInfiniteTransition(label = "ai_voice_pulse")
            val pulse by infinite.animateFloat(
                initialValue = 1f,
                targetValue = 1.08f,
                animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                label = "ai_voice_ring",
            )
            pulse
        } else {
            1f
        }
        val ringScale = when {
            reduced -> 1f
            voice.state == VoiceState.LISTENING -> 1f + voice.rmsNormalized * 0.25f
            voice.state == VoiceState.SPEAKING -> idlePulse
            else -> 1f
        }
        val stateLabel = when {
            !hasMicPermission -> strings.voicePermissionTitle
            voice.state == VoiceState.LISTENING -> strings.voiceListening
            voice.state == VoiceState.PROCESSING -> strings.voiceProcessing
            voice.state == VoiceState.SPEAKING -> strings.voiceSpeaking
            voice.isMuted -> strings.voiceMuted
            else -> strings.voiceIdle
        }

        PremiumCard(
            contentPadding = 16.dp,
            cornerRadius = 22.dp,
            borderColor = extra.primary.copy(alpha = 0.28f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_voice_panel"),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(
                        text = strings.voiceModeTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier.testTag("ai_voice_mute_btn"),
                        ) {
                            Icon(
                                imageVector = if (voice.isMuted) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                                contentDescription = if (voice.isMuted) strings.voiceUnmuteLabel else strings.voiceMuteLabel,
                                tint = if (voice.isMuted) extra.textSecondary else extra.primary,
                            )
                        }
                        IconButton(
                            onClick = onEndVoice,
                            modifier = Modifier.testTag("ai_voice_end_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = strings.voiceEndSession,
                                tint = extra.textSecondary,
                            )
                        }
                    }
                }

                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .scale(ringScale)
                            .clip(CircleShape)
                            .background(extra.primarySoft),
                    )
                    Surface(
                        onClick = {
                            when {
                                !hasMicPermission -> onRequestPermission()
                                voice.state == VoiceState.LISTENING -> onStopListening()
                                else -> onStartListening()
                            }
                        },
                        shape = CircleShape,
                        color = if (voice.state == VoiceState.LISTENING) extra.expense else extra.primary,
                        modifier = Modifier
                            .size(64.dp)
                            .testTag("ai_voice_mic_btn"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (voice.state == VoiceState.PROCESSING) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(26.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color.White,
                                )
                            } else {
                                Icon(
                                    imageVector = if (voice.state == VoiceState.LISTENING) Icons.Outlined.Stop else Icons.Outlined.Mic,
                                    contentDescription = if (voice.state == VoiceState.LISTENING) strings.voiceTapToStop else strings.voiceTapToSpeak,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                }

                HisabText(
                    text = stateLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )

                if (!hasMicPermission) {
                    HisabText(
                        text = strings.voicePermissionBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = onRequestPermission,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = extra.primary, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ai_voice_permission_btn"),
                    ) {
                        HisabText(strings.voicePermissionGrant, style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                } else {
                    if (voice.partialTranscript.isNotBlank()) {
                        HisabText(
                            text = "\"${voice.partialTranscript}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.primary,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!voice.errorMessage.isNullOrBlank()) {
                        HisabText(
                            text = voice.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.expense,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (!voice.recognizerAvailable || voice.state == VoiceState.ERROR) {
                        OutlinedButton(
                            onClick = onLaunchSystemFallback,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ai_voice_system_fallback_btn"),
                        ) {
                            HisabText(strings.voiceSystemFallback, style = MaterialTheme.typography.labelMedium, color = extra.primary)
                        }
                    }
                }
            }
        }
    }
}
