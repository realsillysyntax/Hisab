package com.zakiahasan.hisab.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.zakiahasan.hisab.companion.CompanionDialogueLibrary
import com.zakiahasan.hisab.companion.CompanionEngine
import com.zakiahasan.hisab.companion.CompanionTopic
import com.zakiahasan.hisab.i18n.HisabStrings
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion

/**
 * Calm, non-judgmental bilingual financial companion card used across Bills, Debts, Goals, Savings, and Budgets.
 * Rotates messages cleanly without flicker and respects Reduced Motion.
 */
@Composable
fun CompanionBannerCard(
    topic: CompanionTopic,
    isBangla: Boolean,
    historyJson: String,
    strings: HisabStrings,
    onMessageDisplayed: (messageId: String, topicName: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    profile: com.zakiahasan.hisab.core.ExperienceProfile = com.zakiahasan.hisab.core.ExperienceProfile.PERSONAL,
) {
    val extra = LocalHisabExtraColors.current
    val mode = com.zakiahasan.hisab.ui.theme.LocalHisabModeDesignSystem.current
    val reduced = LocalReducedMotion.current
    var manualShuffle by remember { mutableIntStateOf(0) }
    val msg = remember(topic, isBangla, historyJson, manualShuffle, profile) {
        CompanionEngine.pickMessage(
            topic = topic,
            isBangla = isBangla,
            historyJson = if (manualShuffle > 0) "" else historyJson,
            rotationSeed = manualShuffle,
            profile = profile,
        )
    }

    LaunchedEffect(msg.id) {
        onMessageDisplayed(msg.id, msg.topic.name)
    }

    val bannerShape = RoundedCornerShape(mode.controlRadius)
    val bannerAccent = mode.primaryAccent

    Surface(
        shape = bannerShape,
        color = bannerAccent.copy(alpha = 0.08f),
        border = BorderStroke(mode.borderWidth, bannerAccent.copy(alpha = 0.26f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("companion_banner_${topic.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = if (profile == com.zakiahasan.hisab.core.ExperienceProfile.STUDENT) androidx.compose.foundation.shape.CircleShape else RoundedCornerShape((mode.controlRadius - 2.dp).coerceAtLeast(6.dp)),
                color = bannerAccent.copy(alpha = 0.16f),
                modifier = Modifier.size(36.dp),
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (profile) {
                            com.zakiahasan.hisab.core.ExperienceProfile.STUDENT -> Icons.Outlined.AutoAwesome
                            com.zakiahasan.hisab.core.ExperienceProfile.PROFESSIONAL -> Icons.Outlined.NotificationsActive
                            com.zakiahasan.hisab.core.ExperienceProfile.PERSONAL -> Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = null,
                        tint = bannerAccent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            AnimatedContent(
                targetState = msg,
                transitionSpec = {
                    if (reduced) fadeIn() togetherWith fadeOut()
                    else fadeIn(mode.modeTween(HisabMotion.FAST_MS, reduced)) togetherWith fadeOut(mode.modeTween(HisabMotion.FAST_MS, reduced))
                },
                label = "companion_msg",
                modifier = Modifier.weight(1f),
            ) { current ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    HisabText(
                        text = current.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = extra.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    HisabText(
                        text = current.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textPrimary,
                    )
                }
            }
            IconButton(
                onClick = { manualShuffle += 1 },
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("companion_refresh_${topic.name.lowercase()}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = strings.companionNextTip,
                    tint = extra.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Dialog letting a user pick a lighthearted, tasteful preset message and EXPLICITLY send
 * a friend-to-friend money reminder. Never auto-sends.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FriendReminderDialog(
    targetName: String,
    targetUid: String?,
    senderName: String,
    amountFormatted: String,
    contextTitle: String,
    isBangla: Boolean,
    strings: HisabStrings,
    onDismiss: () -> Unit,
    onSendExplicitly: (presetId: String, title: String, body: String) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val presets = CompanionDialogueLibrary.friendReminderPresets
    var selectedId by remember { mutableStateOf(presets.first().id) }
    val activePreset = presets.firstOrNull { it.id == selectedId } ?: presets.first()
    val effectiveSender = senderName.ifBlank { if (isBangla) "আপনার বন্ধু" else "Your friend" }
    val previewBody = if (isBangla) {
        activePreset.messageBn(effectiveSender, amountFormatted, contextTitle)
    } else {
        activePreset.messageEn(effectiveSender, amountFormatted, contextTitle)
    }
    val hasCloudTarget = !targetUid.isNullOrBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 480.dp)
            .testTag("friend_reminder_dialog"),
        containerColor = extra.elevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.NotificationsActive, null, tint = extra.primary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                HisabText(strings.friendlyReminderAction, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HisabText(
                    text = if (hasCloudTarget) {
                        "${strings.reminderToPrefix} $targetName · $amountFormatted"
                    } else {
                        strings.reminderLinkAccountHint
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasCloudTarget) extra.textSecondary else extra.warning,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = preset.id == selectedId,
                            onClick = { selectedId = preset.id },
                            label = {
                                HisabText(
                                    text = if (isBangla) preset.labelBn else preset.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("reminder_preset_${preset.id}"),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extra.subtleSurface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, null, tint = extra.primary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            HisabText(strings.reminderPreviewLabel, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                        }
                        Spacer(Modifier.height(4.dp))
                        HisabText(previewBody, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                    }
                }
            }
        },
        confirmButton = {
            HisabPrimaryButton(
                text = strings.sendReminderNow,
                icon = Icons.Outlined.Send,
                enabled = hasCloudTarget,
                onClick = {
                    val title = if (isBangla) "$effectiveSender-এর মিষ্টি রিমাইন্ডার" else "Friendly nudge from $effectiveSender"
                    onSendExplicitly(activePreset.id, title, previewBody)
                },
                modifier = Modifier.testTag("confirm_send_friend_reminder"),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                HisabText(strings.cancel)
            }
        },
    )
}
