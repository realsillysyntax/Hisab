package com.zakiahasan.hisab.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.core.ExpenseShareEntry
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.core.SharedExpenseEngine
import com.zakiahasan.hisab.data.local.SharedGroupEntity
import com.zakiahasan.hisab.data.local.SharedGroupMemberEntity
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SharedGroupsWorkspace(
    state: HisabUiState,
    onCreateGroup: (name: String, isTwoPerson: Boolean, otherNames: List<String>, linkedFriendUids: Map<String, Pair<String, String>>) -> Unit,
    onAddGroupMember: (group: SharedGroupEntity, displayName: String, uid: String?, hisabId: String) -> Unit,
    onRemoveGroupMember: (group: SharedGroupEntity, member: SharedGroupMemberEntity) -> Unit,
    onAddGroupExpense: (group: SharedGroupEntity, title: String, paidBy: SharedGroupMemberEntity, amountMinor: Long, splitMode: String, shares: List<ExpenseShareEntry>, notes: String) -> Unit,
    onDeleteGroupExpense: (expenseId: String) -> Unit,
    onRecordSettlement: (group: SharedGroupEntity, fromMember: SharedGroupMemberEntity, toMember: SharedGroupMemberEntity, amountMinor: Long, note: String) -> Unit,
    onAddBalanceAdjustment: (group: SharedGroupEntity, member: SharedGroupMemberEntity, deltaMinor: Long, reason: String) -> Unit,
    onSendFriendReminder: (
        targetUid: String?,
        targetName: String,
        contextType: String,
        refEntityId: String,
        presetId: String,
        messageText: String,
        deepLinkRoute: String,
    ) -> Unit = { _, _, _, _, _, _, _ -> },
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val myUid = state.currentUser?.uid.orEmpty()

    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var selectedGroupId by remember(state.sharedGroups) {
        mutableStateOf(state.sharedGroups.firstOrNull()?.id)
    }
    val activeGroup = state.sharedGroups.firstOrNull { it.id == selectedGroupId } ?: state.sharedGroups.firstOrNull()

    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showSettlementDialog by remember { mutableStateOf(false) }
    var showAdjustmentDialog by remember { mutableStateOf(false) }
    var reminderMemberTarget by remember { mutableStateOf<Pair<SharedGroupMemberEntity, Long>?>(null) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.testTag("shared_groups_workspace"),
    ) {
        // Group Selector & Create Button
        HisabCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HisabText(
                    text = s.splitterTabGroups,
                    style = MaterialTheme.typography.titleMedium,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                HisabPrimaryButton(
                    text = s.createGroupAction,
                    icon = Icons.Outlined.GroupAdd,
                    onClick = { showCreateGroupDialog = true },
                    modifier = Modifier.testTag("splitter_create_group_button"),
                )
            }
            if (state.sharedGroups.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.sharedGroups.forEach { grp ->
                        FilterChip(
                            selected = activeGroup?.id == grp.id,
                            onClick = { selectedGroupId = grp.id },
                            label = {
                                HisabText(
                                    text = "${grp.name} · ${if (grp.isTwoPerson) s.twoPersonSplitLabel else s.multiMemberGroupLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("splitter_group_chip_${grp.id}"),
                        )
                    }
                }
            }
        }

        if (activeGroup == null) {
            HisabCard {
                HisabText(
                    text = s.noSharedGroupsHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
        } else {
            val members = state.sharedGroupMembers.filter { it.groupId == activeGroup.id }
            val expenses = state.sharedGroupExpenses.filter { it.groupId == activeGroup.id }
            val settlements = state.sharedGroupSettlements.filter { it.groupId == activeGroup.id }
            val adjustments = state.sharedGroupAdjustments.filter { it.groupId == activeGroup.id }
            val snapshot = remember(activeGroup.id, members, expenses, settlements, adjustments) {
                SharedExpenseEngine.computeGroupSummary(activeGroup.id, members, expenses, settlements, adjustments)
            }
            val canManageMembers = activeGroup.ownerUid.isBlank() || activeGroup.ownerUid == myUid

            // Group Action Bar & Total
            HisabCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        HisabText(activeGroup.name, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary, fontWeight = FontWeight.Bold)
                        HisabText(s.groupTotalSpendLabel, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                    }
                    MoneyText(
                        text = MoneyMath.formatMoney(snapshot.totalExpenseMinor, activeGroup.currency, bnDigits),
                        style = MaterialTheme.typography.titleLarge,
                        color = extra.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HisabPrimaryButton(
                        text = s.addMemberExpense,
                        icon = Icons.Outlined.Add,
                        onClick = { showAddExpenseDialog = true },
                        modifier = Modifier.testTag("group_add_expense_button"),
                    )
                    HisabSecondaryButton(
                        text = s.recordSettlementAction,
                        icon = Icons.Outlined.Payments,
                        onClick = { showSettlementDialog = true },
                        modifier = Modifier.testTag("group_record_settlement_button"),
                    )
                    HisabSecondaryButton(
                        text = s.balanceAdjustmentAction,
                        icon = Icons.Outlined.Balance,
                        onClick = { showAdjustmentDialog = true },
                        modifier = Modifier.testTag("group_adjust_balance_button"),
                    )
                    if (canManageMembers && !activeGroup.isTwoPerson) {
                        HisabTertiaryButton(
                            text = s.addMemberAction,
                            icon = Icons.Outlined.GroupAdd,
                            onClick = { showAddMemberDialog = true },
                            modifier = Modifier.testTag("group_add_member_button"),
                        )
                    }
                }
            }

            // Members & Per-Member Balances (Paid / Owed / Net / Unsettled)
            HisabCard {
                HisabText(s.groupMembersTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                snapshot.memberSummaries.forEachIndexed { idx, summary ->
                    if (idx > 0) HorizontalDivider(color = extra.border.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                HisabAvatar(displayName = summary.member.displayName, size = 28.dp)
                                HisabText(summary.member.displayName, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (summary.member.role == SharedExpenseEngine.ROLE_OWNER) extra.primarySoft else extra.subtleSurface,
                                ) {
                                    HisabText(
                                        text = if (summary.member.role == SharedExpenseEngine.ROLE_OWNER) s.memberRoleOwner else s.memberRoleMember,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (summary.member.role == SharedExpenseEngine.ROLE_OWNER) extra.primary else extra.textSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            HisabText(
                                text = "${s.totalPaidLabel}: ${MoneyMath.formatMoney(summary.paidMinor, cur, bnDigits)} · ${s.yourShareLabel}: ${MoneyMath.formatMoney(summary.owedMinor, cur, bnDigits)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val netColor = when {
                                summary.netMinor > 0L -> extra.income
                                summary.netMinor < 0L -> extra.expense
                                else -> extra.textSecondary
                            }
                            val prefix = if (summary.netMinor > 0L) "+" else ""
                            MoneyText(
                                text = "$prefix${MoneyMath.formatMoney(summary.netMinor, cur, bnDigits)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = netColor,
                                fontWeight = FontWeight.Bold,
                            )
                            HisabText(
                                text = if (summary.isSettled) s.settled else s.unsettledLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = netColor,
                            )
                        }
                        if (summary.netMinor < 0L && (summary.member.uid.isNullOrBlank() || summary.member.uid != myUid)) {
                            HisabIconActionButton(
                                icon = Icons.Outlined.NotificationsActive,
                                contentDescription = s.friendlyReminderAction,
                                tint = extra.primary,
                                onClick = { reminderMemberTarget = summary.member to (-summary.netMinor) },
                                modifier = Modifier.testTag("remind_member_${summary.member.memberKey}"),
                            )
                        }
                        if (canManageMembers && summary.member.role != SharedExpenseEngine.ROLE_OWNER) {
                            HisabIconActionButton(
                                icon = Icons.Outlined.PersonRemove,
                                contentDescription = s.delete,
                                tint = if (summary.isSettled) extra.expense else extra.textSecondary,
                                onClick = { onRemoveGroupMember(activeGroup, summary.member) },
                                modifier = Modifier.testTag("remove_member_${summary.member.memberKey}"),
                            )
                        }
                    }
                }
            }

            // Greedy Min-Cash-Flow Recommended Transfers
            HisabCard(
                containerColor = extra.incomeSoft,
                borderColor = extra.income.copy(alpha = 0.35f),
            ) {
                HisabText(s.settlementPlan, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                Spacer(Modifier.height(8.dp))
                if (snapshot.transfers.isEmpty()) {
                    HisabText(s.noSettlementNeeded, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                } else {
                    snapshot.transfers.forEach { tr ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HisabText(tr.from, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = extra.income, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                HisabText(tr.to, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                            }
                            MoneyText(
                                text = MoneyMath.formatMoney(tr.amountMinor, cur, bnDigits),
                                style = MaterialTheme.typography.titleSmall,
                                color = extra.income,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Group Expenses List
            if (expenses.isNotEmpty()) {
                HisabCard {
                    HisabText(s.groupExpensesTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    expenses.forEachIndexed { idx, exp ->
                        if (idx > 0) HorizontalDivider(color = extra.border.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                HisabText(exp.title, style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                                HisabText(
                                    text = "${s.paidByLabel}: ${exp.paidByName} · ${if (exp.splitMode == SharedExpenseEngine.SPLIT_CUSTOM) s.splitCustomLabel else s.splitEqualLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                            }
                            MoneyText(
                                text = MoneyMath.formatMoney(exp.amountMinor, cur, bnDigits),
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textPrimary,
                            )
                            HisabIconActionButton(
                                icon = Icons.Outlined.DeleteOutline,
                                contentDescription = s.delete,
                                tint = extra.expense,
                                onClick = { onDeleteGroupExpense(exp.id) },
                            )
                        }
                    }
                }
            }

            // Recorded Partial/Full Settlements
            if (settlements.isNotEmpty()) {
                HisabCard {
                    HisabText(s.groupSettlementsTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    settlements.forEach { st ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                HisabText("${st.fromName} → ${st.toName}", style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                                if (st.note.isNotBlank()) {
                                    HisabText(st.note, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                }
                            }
                            MoneyText(
                                text = MoneyMath.formatMoney(st.amountMinor, cur, bnDigits),
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.income,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Append-Only Balance Adjustment Audit Log
            if (adjustments.isNotEmpty()) {
                HisabCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.History, contentDescription = null, tint = extra.primary, modifier = Modifier.size(18.dp))
                        HisabText(s.adjustmentAuditTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                    }
                    Spacer(Modifier.height(8.dp))
                    adjustments.forEachIndexed { idx, adj ->
                        if (idx > 0) HorizontalDivider(color = extra.border.copy(alpha = 0.5f))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extra.subtleSurface,
                            border = BorderStroke(1.dp, extra.border.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    HisabText("${adj.memberName}: ${adj.reason}", style = MaterialTheme.typography.bodySmall, color = extra.textPrimary, fontWeight = FontWeight.SemiBold)
                                    HisabText(adj.actorName, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                }
                                val sign = if (adj.amountDeltaMinor > 0L) "+" else ""
                                MoneyText(
                                    text = "$sign${MoneyMath.formatMoney(adj.amountDeltaMinor, cur, bnDigits)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (adj.amountDeltaMinor >= 0L) extra.income else extra.expense,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // Dialogs
            reminderMemberTarget?.let { (member, owedMinor) ->
                FriendReminderDialog(
                    targetName = member.displayName,
                    targetUid = member.uid,
                    senderName = state.effectiveDisplayName,
                    amountFormatted = MoneyMath.formatMoney(owedMinor, cur, bnDigits),
                    contextTitle = activeGroup.name,
                    isBangla = state.prefs.language == com.zakiahasan.hisab.i18n.AppLanguage.BN,
                    strings = s,
                    onDismiss = { reminderMemberTarget = null },
                    onSendExplicitly = { presetId, _, body ->
                        reminderMemberTarget = null
                        onSendFriendReminder(
                            member.uid,
                            member.displayName,
                            "SHARED_GROUP",
                            activeGroup.id,
                            presetId,
                            body,
                            com.zakiahasan.hisab.notifications.NotificationConstants.ROUTE_SPLITTER_GROUPS,
                        )
                    },
                )
            }

            if (showAddMemberDialog) {
                var newMemberName by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showAddMemberDialog = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false),
                    modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 480.dp),
                    containerColor = extra.elevated,
                    title = { HisabText(s.addMemberAction) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newMemberName,
                                onValueChange = { newMemberName = it },
                                label = { HisabText(s.memberNameLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            val friends = state.socialState.friends
                            if (friends.isNotEmpty()) {
                                HisabText(s.addFromFriendsLabel, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    friends.forEach { f ->
                                        val pUid = f.peerUid(myUid)
                                        val pName = f.peerName(myUid)
                                        val pId = f.peerHisabId(myUid)
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                onAddGroupMember(activeGroup, pName, pUid, pId)
                                                showAddMemberDialog = false
                                            },
                                            label = { HisabText(pName) },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (newMemberName.isNotBlank()) {
                                onAddGroupMember(activeGroup, newMemberName.trim(), null, "")
                                showAddMemberDialog = false
                            }
                        }) { HisabText(s.save) }
                    },
                    dismissButton = { TextButton(onClick = { showAddMemberDialog = false }) { HisabText(s.cancel) } },
                )
            }

            if (showAddExpenseDialog && members.isNotEmpty()) {
                var expTitle by remember { mutableStateOf("") }
                var expAmtText by remember { mutableStateOf("") }
                var payerKey by remember { mutableStateOf(members.first().memberKey) }
                var splitMode by remember { mutableStateOf(SharedExpenseEngine.SPLIT_EQUAL) }
                var customShareInputs by remember { mutableStateOf(members.associate { it.memberKey to "" }) }
                var validationErr by remember { mutableStateOf<String?>(null) }

                AlertDialog(
                    onDismissRequest = { showAddExpenseDialog = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false),
                    modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 480.dp),
                    containerColor = extra.elevated,
                    title = { HisabText(s.addMemberExpense) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = expTitle,
                                onValueChange = { expTitle = it },
                                label = { HisabText(s.description) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = expAmtText,
                                onValueChange = { expAmtText = it; validationErr = null },
                                label = { HisabText(s.amount) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("group_expense_amount_input"),
                            )
                            HisabText(s.paidByLabel, style = MaterialTheme.typography.labelSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                members.forEach { m ->
                                    FilterChip(
                                        selected = payerKey == m.memberKey,
                                        onClick = { payerKey = m.memberKey },
                                        label = { HisabText(m.displayName) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = splitMode == SharedExpenseEngine.SPLIT_EQUAL,
                                    onClick = { splitMode = SharedExpenseEngine.SPLIT_EQUAL; validationErr = null },
                                    label = { HisabText(s.splitEqualLabel) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                )
                                FilterChip(
                                    selected = splitMode == SharedExpenseEngine.SPLIT_CUSTOM,
                                    onClick = { splitMode = SharedExpenseEngine.SPLIT_CUSTOM; validationErr = null },
                                    label = { HisabText(s.splitCustomLabel) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                )
                            }
                            if (splitMode == SharedExpenseEngine.SPLIT_CUSTOM) {
                                members.forEach { m ->
                                    OutlinedTextField(
                                        value = customShareInputs[m.memberKey].orEmpty(),
                                        onValueChange = { v ->
                                            customShareInputs = customShareInputs.toMutableMap().apply { put(m.memberKey, v) }
                                            validationErr = null
                                        },
                                        label = { HisabText(m.displayName) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            validationErr?.let {
                                HisabText(it, style = MaterialTheme.typography.labelSmall, color = extra.expense)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val totalMinor = MoneyMath.parseToMinorUnits(expAmtText) ?: 0L
                            if (totalMinor <= 0L) {
                                validationErr = s.invalidAmount
                                return@TextButton
                            }
                            val payer = members.firstOrNull { it.memberKey == payerKey } ?: members.first()
                            val shares = if (splitMode == SharedExpenseEngine.SPLIT_EQUAL) {
                                SharedExpenseEngine.splitEqually(totalMinor, members.map { it.memberKey to it.displayName })
                            } else {
                                val parsed = members.map { m ->
                                    val shMinor = MoneyMath.parseToMinorUnits(customShareInputs[m.memberKey].orEmpty()) ?: 0L
                                    ExpenseShareEntry(m.memberKey, m.displayName, shMinor)
                                }
                                if (!SharedExpenseEngine.validateCustomShares(totalMinor, parsed)) {
                                    validationErr = s.customSharesMismatchError
                                    return@TextButton
                                }
                                parsed
                            }
                            onAddGroupExpense(activeGroup, expTitle, payer, totalMinor, splitMode, shares, "")
                            showAddExpenseDialog = false
                        }) { HisabText(s.save) }
                    },
                    dismissButton = { TextButton(onClick = { showAddExpenseDialog = false }) { HisabText(s.cancel) } },
                )
            }

            if (showSettlementDialog && members.size >= 2) {
                var fromKey by remember { mutableStateOf(members.first().memberKey) }
                var toKey by remember { mutableStateOf(members[1].memberKey) }
                var amtText by remember { mutableStateOf("") }
                var note by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showSettlementDialog = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false),
                    modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 480.dp),
                    containerColor = extra.elevated,
                    title = { HisabText(s.recordSettlementAction) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HisabText(s.fromMemberLabel, style = MaterialTheme.typography.labelSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                members.forEach { m ->
                                    FilterChip(
                                        selected = fromKey == m.memberKey,
                                        onClick = { fromKey = m.memberKey },
                                        label = { HisabText(m.displayName) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    )
                                }
                            }
                            HisabText(s.toMemberLabel, style = MaterialTheme.typography.labelSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                members.forEach { m ->
                                    FilterChip(
                                        selected = toKey == m.memberKey,
                                        onClick = { toKey = m.memberKey },
                                        label = { HisabText(m.displayName) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = amtText,
                                onValueChange = { amtText = it },
                                label = { HisabText(s.settlementAmountLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { HisabText(s.settlementNoteLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val amtMinor = MoneyMath.parseToMinorUnits(amtText) ?: 0L
                            val fromM = members.firstOrNull { it.memberKey == fromKey }
                            val toM = members.firstOrNull { it.memberKey == toKey }
                            if (amtMinor > 0L && fromM != null && toM != null && fromM.memberKey != toM.memberKey) {
                                onRecordSettlement(activeGroup, fromM, toM, amtMinor, note)
                                showSettlementDialog = false
                            }
                        }) { HisabText(s.save) }
                    },
                    dismissButton = { TextButton(onClick = { showSettlementDialog = false }) { HisabText(s.cancel) } },
                )
            }

            if (showAdjustmentDialog && members.isNotEmpty()) {
                var targetKey by remember { mutableStateOf(members.first().memberKey) }
                var deltaText by remember { mutableStateOf("") }
                var reasonText by remember { mutableStateOf("") }
                var err by remember { mutableStateOf<String?>(null) }
                AlertDialog(
                    onDismissRequest = { showAdjustmentDialog = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false),
                    modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 480.dp),
                    containerColor = extra.elevated,
                    title = { HisabText(s.balanceAdjustmentAction) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                members.forEach { m ->
                                    FilterChip(
                                        selected = targetKey == m.memberKey,
                                        onClick = { targetKey = m.memberKey },
                                        label = { HisabText(m.displayName) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = deltaText,
                                onValueChange = { deltaText = it; err = null },
                                label = { HisabText(s.adjustmentDeltaLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = reasonText,
                                onValueChange = { reasonText = it; err = null },
                                label = { HisabText(s.adjustmentReasonLabel) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            err?.let { HisabText(it, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (reasonText.isBlank()) {
                                err = s.adjustmentReasonRequiredError
                                return@TextButton
                            }
                            val isNeg = deltaText.trim().startsWith("-")
                            val absMinor = MoneyMath.parseToMinorUnits(deltaText.trim().removePrefix("-").removePrefix("+")) ?: 0L
                            val signed = if (isNeg) -absMinor else absMinor
                            val m = members.firstOrNull { it.memberKey == targetKey }
                            if (signed == 0L || m == null) {
                                err = s.invalidAmount
                                return@TextButton
                            }
                            onAddBalanceAdjustment(activeGroup, m, signed, reasonText.trim())
                            showAdjustmentDialog = false
                        }) { HisabText(s.save) }
                    },
                    dismissButton = { TextButton(onClick = { showAdjustmentDialog = false }) { HisabText(s.cancel) } },
                )
            }
        }
    }

    if (showCreateGroupDialog) {
        var grpName by remember { mutableStateOf("") }
        var isTwoPerson by remember { mutableStateOf(false) }
        var membersCsv by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCreateGroupDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 480.dp),
            containerColor = extra.elevated,
            title = { HisabText(s.createGroupTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = grpName,
                        onValueChange = { grpName = it; err = null },
                        label = { HisabText(s.groupNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("create_group_name_input"),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(
                            selected = isTwoPerson,
                            onClick = { isTwoPerson = true },
                            label = { HisabText(s.twoPersonSplitLabel) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                        FilterChip(
                            selected = !isTwoPerson,
                            onClick = { isTwoPerson = false },
                            label = { HisabText(s.multiMemberGroupLabel) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        )
                    }
                    OutlinedTextField(
                        value = membersCsv,
                        onValueChange = { membersCsv = it },
                        label = { HisabText(s.membersLabel) },
                        placeholder = { HisabText(s.membersPlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    err?.let { HisabText(it, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (grpName.isBlank()) {
                            err = s.groupNameRequiredError
                            return@TextButton
                        }
                        val names = membersCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        onCreateGroup(grpName.trim(), isTwoPerson, names, emptyMap())
                        showCreateGroupDialog = false
                    },
                    modifier = Modifier.testTag("confirm_create_group_button"),
                ) { HisabText(s.createGroupAction) }
            },
            dismissButton = { TextButton(onClick = { showCreateGroupDialog = false }) { HisabText(s.cancel) } },
        )
    }
}
