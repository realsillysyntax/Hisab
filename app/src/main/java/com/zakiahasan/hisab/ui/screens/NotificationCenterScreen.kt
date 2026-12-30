package com.zakiahasan.hisab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.zakiahasan.hisab.data.local.NotificationItemEntity
import com.zakiahasan.hisab.notifications.HisabNotificationChannels
import com.zakiahasan.hisab.notifications.NotificationConstants
import com.zakiahasan.hisab.notifications.QuietHoursEvaluator
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class NotificationReadFilter { ALL, UNREAD }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationCenterScreen(
    state: HisabUiState,
    hasOsPermission: Boolean? = null,
    onBack: () -> Unit,
    onOpenNotification: (NotificationItemEntity) -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onDeleteNotification: (String) -> Unit,
    onClearAll: () -> Unit,
    onMuteSender: (senderUid: String, senderName: String) -> Unit,
    onUnmuteSender: (senderUid: String) -> Unit,
    onBlockSender: (senderUid: String) -> Unit,
    onRequestEnablePermission: () -> Unit,
    onOpenOsSettings: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val context = LocalContext.current
    val permissionGranted = hasOsPermission ?: remember(context, state.clockNowMillis) {
        HisabNotificationChannels.hasNotificationPermission(context)
    }
    val quietNow = remember(
        state.prefs.quietHoursEnabled,
        state.prefs.quietHoursStartHour,
        state.prefs.quietHoursEndHour,
        state.clockNowMillis,
    ) {
        QuietHoursEvaluator.isQuietNow(
            enabled = state.prefs.quietHoursEnabled,
            startHour = state.prefs.quietHoursStartHour,
            endHour = state.prefs.quietHoursEndHour,
        )
    }

    var readFilter by rememberSaveable { mutableStateOf(NotificationReadFilter.ALL) }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val mutedUids = remember(state.mutedFriends) { state.mutedFriends.map { it.senderUid }.toSet() }
    val filteredItems = remember(state.notifications, readFilter, selectedCategory) {
        state.notifications.filter { item ->
            val matchesRead = readFilter == NotificationReadFilter.ALL || !item.isRead
            val matchesCat = selectedCategory == null || item.category == selectedCategory
            matchesRead && matchesCat
        }
    }

    val categoryOptions = remember(s) {
        listOf(
            null to s.filterAll,
            NotificationConstants.CAT_DAILY_ENTRY to s.notifCatDailyEntry,
            NotificationConstants.CAT_BILL to s.notifCatBills,
            NotificationConstants.CAT_DEBT to s.notifCatDebts,
            NotificationConstants.CAT_GOAL to s.notifCatGoals,
            NotificationConstants.CAT_BUDGET to s.notifCatBudgets,
            NotificationConstants.CAT_MONTHLY_SUMMARY to s.notifCatMonthly,
            NotificationConstants.CAT_FRIEND_REMINDER to s.notifCatFriend,
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("notification_center_screen"),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = 12.dp,
            bottom = 48.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    HisabIconActionButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = s.back,
                        onClick = onBack,
                        tint = extra.textPrimary,
                        modifier = Modifier.testTag("notification_center_back"),
                    )
                    Spacer(Modifier.width(4.dp))
                    HisabText(
                        text = s.notificationCenterTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = extra.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.unreadNotificationCount > 0) {
                        HisabIconActionButton(
                            icon = Icons.Outlined.DoneAll,
                            contentDescription = s.markAllRead,
                            onClick = onMarkAllRead,
                            tint = extra.primary,
                            modifier = Modifier.testTag("notif_mark_all_read"),
                        )
                    }
                    if (state.notifications.isNotEmpty()) {
                        HisabIconActionButton(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = s.clearAllNotifications,
                            onClick = { showClearConfirm = true },
                            tint = extra.textSecondary,
                            modifier = Modifier.testTag("notif_clear_all"),
                        )
                    }
                }
            }
        }

        // Permission Denied Banner
        if (!permissionGranted) {
            item {
                HisabCard(modifier = Modifier.testTag("notif_permission_banner")) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(extra.warning.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsOff,
                                contentDescription = null,
                                tint = extra.warning,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            HisabText(
                                text = s.notifPermissionTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = extra.textPrimary,
                            )
                            Spacer(Modifier.height(4.dp))
                            HisabText(
                                text = s.notifPermissionDeniedNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textSecondary,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HisabPrimaryButton(
                                    text = s.enableNotificationsAction,
                                    onClick = onRequestEnablePermission,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("notif_enable_permission_btn"),
                                )
                                HisabSecondaryButton(
                                    text = s.openSystemSettingsAction,
                                    icon = Icons.Outlined.Settings,
                                    onClick = onOpenOsSettings,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("notif_open_settings_btn"),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quiet Hours Active Indicator
        if (quietNow) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extra.primary.copy(alpha = 0.10f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notif_quiet_hours_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VolumeOff,
                            contentDescription = null,
                            tint = extra.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        HisabText(
                            text = s.quietHoursActiveBanner,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textPrimary,
                        )
                    }
                }
            }
        }

        // Read / Unread Toggle
        item {
            HisabPillGlideGroup(
                options = listOf(
                    NotificationReadFilter.ALL to s.filterAll,
                    NotificationReadFilter.UNREAD to "${s.filterUnread} (${state.unreadNotificationCount})",
                ),
                selected = readFilter,
                onSelect = { readFilter = it },
                compact = true,
            )
        }

        // Category Filter Chips
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                categoryOptions.forEach { (catKey, label) ->
                    FilterChip(
                        selected = selectedCategory == catKey,
                        onClick = { selectedCategory = catKey },
                        label = { HisabText(label, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
        }

        // Notification Items or Empty State
        if (filteredItems.isEmpty()) {
            item {
                HisabCard(modifier = Modifier.testTag("notif_empty_state")) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = extra.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        HisabText(
                            text = s.emptyNotificationsHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textSecondary,
                        )
                    }
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                NotificationRowCard(
                    item = item,
                    isSenderMuted = item.senderUid != null && item.senderUid in mutedUids,
                    strings = s,
                    onOpen = { onOpenNotification(item) },
                    onMarkRead = { onMarkRead(item.id) },
                    onDelete = { onDeleteNotification(item.id) },
                    onMuteSender = {
                        item.senderUid?.let { uid ->
                            onMuteSender(uid, item.senderName ?: "")
                        }
                    },
                    onUnmuteSender = {
                        item.senderUid?.let(onUnmuteSender)
                    },
                    onBlockSender = {
                        item.senderUid?.let(onBlockSender)
                    },
                )
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 480.dp),
            containerColor = extra.elevated,
            title = {
                HisabText(
                    text = s.clearAllNotifications,
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.textPrimary,
                )
            },
            text = {
                HisabText(
                    text = s.clearNotificationsConfirm,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearAll()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("notif_confirm_clear_btn"),
                ) {
                    HisabText(s.clearAllNotifications, color = extra.expense)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirm = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    HisabText(s.cancel, color = extra.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun NotificationRowCard(
    item: NotificationItemEntity,
    isSenderMuted: Boolean,
    strings: com.zakiahasan.hisab.i18n.HisabStrings,
    onOpen: () -> Unit,
    onMarkRead: () -> Unit,
    onDelete: () -> Unit,
    onMuteSender: () -> Unit,
    onUnmuteSender: () -> Unit,
    onBlockSender: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    val (icon, tint, categoryLabel) = remember(item.category, extra, strings) {
        notificationVisuals(item.category, extra.primary, extra.warning, extra.expense, extra.income, strings)
    }
    val formattedTime = remember(item.createdAtMillis) {
        SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(Date(item.createdAtMillis))
    }

    HisabCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("notif_item_${item.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = categoryLabel,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(extra.primary),
                        )
                    }
                    HisabText(
                        text = categoryLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = tint,
                    )
                    if (isSenderMuted) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = extra.border.copy(alpha = 0.4f),
                        ) {
                            HisabText(
                                text = strings.mutedBadgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                HisabText(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (item.isRead) FontWeight.Medium else FontWeight.Bold,
                    ),
                    color = extra.textPrimary,
                )
                Spacer(Modifier.height(2.dp))
                HisabText(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
                Spacer(Modifier.height(6.dp))
                HisabText(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary.copy(alpha = 0.8f),
                )
            }
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("notif_menu_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = strings.moreOptions,
                        tint = extra.textSecondary,
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    if (!item.isRead) {
                        DropdownMenuItem(
                            text = { HisabText(strings.markRead) },
                            leadingIcon = { Icon(Icons.Outlined.DoneAll, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onMarkRead()
                            },
                        )
                    }
                    if ((item.category == NotificationConstants.CAT_FRIEND_REMINDER || item.category == NotificationConstants.CAT_FRIEND_EVENT) && !item.senderUid.isNullOrBlank()) {
                        if (isSenderMuted) {
                            DropdownMenuItem(
                                text = { HisabText(strings.unmuteSenderAction) },
                                leadingIcon = { Icon(Icons.Outlined.VolumeUp, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onUnmuteSender()
                                },
                            )
                        } else {
                            DropdownMenuItem(
                                text = { HisabText(strings.muteSenderAction) },
                                leadingIcon = { Icon(Icons.Outlined.VolumeOff, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onMuteSender()
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { HisabText(strings.blockSenderAction, color = extra.expense) },
                            leadingIcon = { Icon(Icons.Outlined.Block, contentDescription = null, tint = extra.expense) },
                            onClick = {
                                menuExpanded = false
                                onBlockSender()
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { HisabText(strings.delete, color = extra.expense) },
                        leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = extra.expense) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

private fun notificationVisuals(
    category: String,
    primary: Color,
    warning: Color,
    expense: Color,
    income: Color,
    strings: com.zakiahasan.hisab.i18n.HisabStrings,
): Triple<ImageVector, Color, String> = when (category) {
    NotificationConstants.CAT_DAILY_ENTRY -> Triple(Icons.Outlined.EditCalendar, primary, strings.notifCatDailyEntry)
    NotificationConstants.CAT_BILL -> Triple(Icons.Outlined.ReceiptLong, warning, strings.notifCatBills)
    NotificationConstants.CAT_DEBT -> Triple(Icons.Outlined.Handshake, expense, strings.notifCatDebts)
    NotificationConstants.CAT_GOAL -> Triple(Icons.Outlined.Savings, income, strings.notifCatGoals)
    NotificationConstants.CAT_BUDGET -> Triple(Icons.Outlined.AccountBalanceWallet, warning, strings.notifCatBudgets)
    NotificationConstants.CAT_MONTHLY_SUMMARY -> Triple(Icons.Outlined.Assessment, primary, strings.notifCatMonthly)
    NotificationConstants.CAT_FRIEND_REMINDER -> Triple(Icons.Outlined.PeopleOutline, primary, strings.notifCatFriend)
    NotificationConstants.CAT_FRIEND_EVENT -> Triple(Icons.Outlined.PeopleOutline, primary, strings.notifCatFriend)
    else -> Triple(Icons.Outlined.NotificationsActive, primary, strings.notificationsTitle)
}
