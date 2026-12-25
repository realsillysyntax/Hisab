package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.MoneyMath
import com.example.data.local.AccountEntity
import com.example.ui.HisabUiState
import com.example.ui.components.BrandedEmptyState
import com.example.ui.components.EmptyStateKind
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabIconActionButton
import com.example.ui.components.HisabPrimaryButton
import com.example.ui.components.HisabText
import com.example.ui.components.MoneyText
import com.example.ui.components.accountIconFor
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountsScreen(
    state: HisabUiState,
    onBack: () -> Unit,
    onSaveAccount: (AccountEntity) -> Unit,
) {
    BackHandler(onBack = onBack)

    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode
    var showAddDialog by remember { mutableStateOf(false) }

    val activeAccounts = remember(state.accounts) { state.accounts.filter { !it.archived } }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HisabIconActionButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = s.back,
                        onClick = onBack,
                        tint = extra.textPrimary,
                        modifier = Modifier.testTag("accounts_back_button"),
                    )
                    Spacer(Modifier.width(4.dp))
                    HisabText(
                        text = s.accountsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = extra.textPrimary,
                    )
                }
            }
        }

        // Total Liquid Balance Summary
        item {
            HisabCard(elevated = true) {
                HisabText(
                    text = s.liquidBalance,
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textSecondary,
                )
                Spacer(Modifier.height(6.dp))
                MoneyText(
                    text = MoneyMath.formatMoney(state.liquidBalanceMinor, cur, bnDigits, privacyMasked = masked),
                    style = MaterialTheme.typography.displayMedium,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
                if (state.creditCardDebtMinor > 0L) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HisabText(s.creditCards, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                        MoneyText(
                            text = MoneyMath.formatMoney(-state.creditCardDebtMinor, cur, bnDigits, privacyMasked = masked),
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.expense,
                        )
                    }
                }
            }
        }

        item {
            HisabPrimaryButton(
                text = s.addAccount,
                icon = Icons.Outlined.Add,
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (activeAccounts.isEmpty()) {
            item {
                HisabCard {
                    BrandedEmptyState(
                        title = s.noAccountsTitle,
                        body = s.noAccountsBody,
                        kind = EmptyStateKind.NO_ACCOUNTS,
                        ctaLabel = s.addAccount,
                        onCtaClick = { showAddDialog = true },
                    )
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = extra.surface,
                    border = if (extra.isDark) null else BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        activeAccounts.forEachIndexed { idx, acc ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = extra.border.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                            val bal = state.accountBalances[acc.id] ?: 0L
                            val isCard = acc.accountType == "CREDIT_CARD"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(extra.primarySoft),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            accountIconFor(acc.accountType),
                                            contentDescription = acc.name,
                                            tint = extra.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        HisabText(
                                            text = acc.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extra.textPrimary,
                                        )
                                        HisabText(
                                            text = acc.accountType.replace("_", " "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.textSecondary,
                                        )
                                    }
                                }
                                MoneyText(
                                    text = MoneyMath.formatMoney(bal, acc.currency, bnDigits, privacyMasked = masked),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isCard && bal < 0L) extra.expense else extra.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("BANK") }
        var openBal by remember { mutableStateOf("0") }
        var limitText by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = extra.surface,
            title = { HisabText(s.addAccount, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text(s.accountName) }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CASH", "BKASH", "NAGAD", "ROCKET", "BANK", "SAVINGS", "CREDIT_CARD").forEach { t ->
                            FilterChip(type == t, { type = t }, { Text(t) })
                        }
                    }
                    OutlinedTextField(openBal, { openBal = it }, label = { Text(s.openingBalance) }, singleLine = true)
                    if (type == "CREDIT_CARD") {
                        OutlinedTextField(limitText, { limitText = it }, label = { Text(s.creditLimit) }, singleLine = true)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isBlank()) return@TextButton
                    onSaveAccount(
                        AccountEntity(
                            id = "acc_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            accountType = type,
                            currency = state.prefs.defaultCurrency,
                            openingBalanceMinor = MoneyMath.parseToMinorUnits(openBal) ?: 0L,
                            creditLimitMinor = MoneyMath.parseToMinorUnits(limitText) ?: 0L,
                        )
                    )
                    showAddDialog = false
                }) { Text(s.save) }
            },
            dismissButton = { TextButton({ showAddDialog = false }) { Text(s.cancel) } },
        )
    }
}
