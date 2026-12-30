package com.zakiahasan.hisab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.zakiahasan.hisab.core.SharedExpense
import com.zakiahasan.hisab.core.SmartSettlementEngine
import com.zakiahasan.hisab.data.local.SharedGroupEntity
import com.zakiahasan.hisab.data.local.SharedGroupMemberEntity
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabPillGlideGroup
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.MoneyText
import com.zakiahasan.hisab.ui.components.SharedGroupsWorkspace
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SharedSplitterScreen(
    state: HisabUiState,
    onBack: () -> Unit,
    onCreateGroup: (name: String, isTwoPerson: Boolean, otherNames: List<String>, linkedFriendUids: Map<String, Pair<String, String>>) -> Unit = { _, _, _, _ -> },
    onAddGroupMember: (group: SharedGroupEntity, displayName: String, uid: String?, hisabId: String) -> Unit = { _, _, _, _ -> },
    onRemoveGroupMember: (group: SharedGroupEntity, member: SharedGroupMemberEntity) -> Unit = { _, _ -> },
    onAddGroupExpense: (group: SharedGroupEntity, title: String, paidBy: SharedGroupMemberEntity, amountMinor: Long, splitMode: String, shares: List<ExpenseShareEntry>, notes: String) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteGroupExpense: (expenseId: String) -> Unit = {},
    onRecordSettlement: (group: SharedGroupEntity, fromMember: SharedGroupMemberEntity, toMember: SharedGroupMemberEntity, amountMinor: Long, note: String) -> Unit = { _, _, _, _, _ -> },
    onAddBalanceAdjustment: (group: SharedGroupEntity, member: SharedGroupMemberEntity, deltaMinor: Long, reason: String) -> Unit = { _, _, _, _ -> },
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
    BackHandler(onBack = onBack)

    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits

    var activeTab by remember { mutableStateOf(0) } // 0 = Quick Split, 1 = Persistent Groups
    var membersText by remember { mutableStateOf("") }
    val members = remember(membersText) {
        membersText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }
    var payer by remember(members) { mutableStateOf(members.firstOrNull().orEmpty()) }
    var amountText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var showMembersError by remember { mutableStateOf(false) }
    var showAmountError by remember { mutableStateOf(false) }
    var expenses by remember { mutableStateOf(listOf<SharedExpense>()) }
    val transfers = remember(expenses) { SmartSettlementEngine.calculate(expenses) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("shared_splitter_screen"),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = 12.dp,
            bottom = 48.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HisabIconActionButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = s.back,
                    onClick = onBack,
                    tint = extra.textPrimary,
                    modifier = Modifier.testTag("splitter_back_button"),
                )
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = s.sharedSettlement,
                        style = MaterialTheme.typography.headlineSmall,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    HisabText(
                        text = s.sharedSettlementSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
            }
        }

        item {
            HisabPillGlideGroup(
                options = listOf(0 to s.splitterTabQuick, 1 to s.splitterTabGroups),
                selected = activeTab,
                onSelect = { activeTab = it },
                modifier = Modifier.testTag("splitter_mode_tabs"),
            )
        }

        if (activeTab == 1) {
            item(key = "persistent_groups_workspace") {
                SharedGroupsWorkspace(
                    state = state,
                    onCreateGroup = onCreateGroup,
                    onAddGroupMember = onAddGroupMember,
                    onRemoveGroupMember = onRemoveGroupMember,
                    onAddGroupExpense = onAddGroupExpense,
                    onDeleteGroupExpense = onDeleteGroupExpense,
                    onRecordSettlement = onRecordSettlement,
                    onAddBalanceAdjustment = onAddBalanceAdjustment,
                    onSendFriendReminder = onSendFriendReminder,
                )
            }
        } else {

        item {
            HisabStaggeredReveal(index = 0) {
            HisabCard(modifier = Modifier.animateContentSize(HisabMotion.intSizeTween(reduced))) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.GroupAdd, null, tint = extra.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    HisabText(s.addMemberExpense, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = membersText,
                    onValueChange = {
                        membersText = it
                        if (showMembersError && it.isNotBlank()) showMembersError = false
                    },
                    label = { HisabText(s.membersLabel, style = MaterialTheme.typography.bodySmall) },
                    placeholder = { HisabText(s.membersPlaceholder, style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    isError = showMembersError,
                    supportingText = if (showMembersError) {
                        { HisabText(s.membersRequiredError, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                    } else null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("splitter_members_input"),
                )
                if (members.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    HisabText(s.paidByLabel, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        members.forEach { m ->
                            FilterChip(
                                selected = payer == m,
                                onClick = { payer = m },
                                label = { HisabText(m, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            if (showAmountError) showAmountError = false
                        },
                        label = { HisabText(s.amount, style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        isError = showAmountError,
                        supportingText = if (showAmountError) {
                            { HisabText(s.invalidAmount, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("splitter_amount_input"),
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { HisabText(s.description, style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f),
                    )
                }
                Spacer(Modifier.height(14.dp))
                HisabPrimaryButton(
                    text = s.addMemberExpense,
                    onClick = {
                        val minor = MoneyMath.parseToMinorUnits(amountText)
                        val missingMembers = members.isEmpty() || payer.isBlank()
                        val badAmount = minor == null || minor <= 0L
                        showMembersError = missingMembers
                        showAmountError = badAmount
                        if (missingMembers || badAmount) return@HisabPrimaryButton

                        expenses = expenses + SharedExpense(
                            id = UUID.randomUUID().toString(),
                            title = title.trim().ifBlank { s.sharedExpenseDefaultTitle },
                            paidBy = payer,
                            amountMinor = minor,
                            participants = members,
                        )
                        amountText = ""
                        title = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("splitter_add_button"),
                )
            }
            }
        }

        if (expenses.isEmpty()) {
            item(key = "splitter_empty_hint") {
                HisabStaggeredReveal(index = 1) {
                    HisabCard(modifier = Modifier.testTag("splitter_empty_hint")) {
                        HisabText(
                            text = s.splitterEmptyHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                        )
                    }
                }
            }
        } else {
            item(key = "settlement_plan_card") {
                HisabStaggeredReveal(index = 1) {
                HisabCard(
                    containerColor = extra.incomeSoft,
                    borderColor = extra.income.copy(alpha = 0.35f),
                    modifier = Modifier
                        .animateItem()
                        .animateContentSize(HisabMotion.intSizeTween(reduced)),
                ) {
                    HisabText(s.settlementPlan, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    if (transfers.isEmpty()) {
                        HisabText(s.noSettlementNeeded, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                    } else {
                        transfers.forEach { t ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    HisabText(t.from, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = extra.textPrimary)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = extra.income, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    HisabText(t.to, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = extra.textPrimary)
                                }
                                MoneyText(
                                    MoneyMath.formatMoney(t.amountMinor, cur, bnDigits),
                                    color = extra.income,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
                }
            }

            items(expenses, key = { it.id }) { exp ->
                HisabCard(
                    contentPadding = 14.dp,
                    modifier = Modifier.animateItem(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            HisabText(exp.title, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                            HisabText(
                                text = s.formatPaidByMembers(exp.paidBy, exp.participants.size, bnDigits),
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                        MoneyText(
                            text = MoneyMath.formatMoney(exp.amountMinor, cur, bnDigits),
                            style = MaterialTheme.typography.titleSmall,
                            color = extra.textPrimary,
                        )
                        HisabIconActionButton(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = s.delete,
                            onClick = { expenses = expenses.filterNot { it.id == exp.id } },
                            tint = extra.expense,
                        )
                    }
                }
            }
        }
        }
    }
}
