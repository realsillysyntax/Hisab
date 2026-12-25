package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.MoneyMath
import com.example.core.SharedExpense
import com.example.core.SmartSettlementEngine
import com.example.ui.HisabUiState
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabIconActionButton
import com.example.ui.components.HisabPrimaryButton
import com.example.ui.components.HisabText
import com.example.ui.components.MoneyText
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SharedSplitterScreen(
    state: HisabUiState,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits

    var membersText by remember { mutableStateOf("") }
    val members = remember(membersText) {
        membersText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }
    var payer by remember(members) { mutableStateOf(members.firstOrNull().orEmpty()) }
    var amountText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var expenses by remember { mutableStateOf(listOf<SharedExpense>()) }
    val transfers = remember(expenses) { SmartSettlementEngine.calculate(expenses) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background),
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
            HisabCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.GroupAdd, null, tint = extra.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    HisabText(s.addMemberExpense, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = membersText,
                    onValueChange = { membersText = it },
                    label = { Text("Members (comma separated)") },
                    placeholder = { Text("e.g. Rafi, Nadia") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (members.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    HisabText("Paid by", style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        members.forEach { m ->
                            FilterChip(
                                selected = payer == m,
                                onClick = { payer = m },
                                label = { Text(m) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text(s.amount) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(s.description) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f),
                    )
                }
                Spacer(Modifier.height(14.dp))
                HisabPrimaryButton(
                    text = s.addMemberExpense,
                    onClick = {
                        val minor = MoneyMath.parseToMinorUnits(amountText) ?: return@HisabPrimaryButton
                        if (members.isEmpty() || minor <= 0L || payer.isBlank()) return@HisabPrimaryButton
                        expenses = expenses + SharedExpense(
                            id = UUID.randomUUID().toString(),
                            title = title.ifBlank { "Shared expense" },
                            paidBy = payer,
                            amountMinor = minor,
                            participants = members,
                        )
                        amountText = ""
                        title = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (expenses.isNotEmpty()) {
            item {
                HisabCard(
                    containerColor = extra.incomeSoft,
                    borderColor = extra.income.copy(alpha = 0.35f),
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

            items(expenses, key = { it.id }) { exp ->
                HisabCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            HisabText(exp.title, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                            HisabText(
                                text = "Paid by ${exp.paidBy} · ${exp.participants.size} members",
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
