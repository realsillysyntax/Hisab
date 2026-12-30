package com.zakiahasan.hisab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.AccountEntity
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.BalanceDisplay
import com.zakiahasan.hisab.ui.components.BrandedEmptyState
import com.zakiahasan.hisab.ui.components.EmptyStateKind
import com.zakiahasan.hisab.ui.components.HisabAccountsSkeleton
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabOriginMenu
import com.zakiahasan.hisab.ui.components.HisabOriginMenuItem
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabSkeletonHandoff
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.HoldToConfirmButton
import com.zakiahasan.hisab.ui.components.MoneyText
import com.zakiahasan.hisab.ui.components.HisabAccountBadge
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.velocityTilt
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion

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
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var openMenuAccountId by remember { mutableStateOf<String?>(null) }
    var archiveTarget by remember { mutableStateOf<AccountEntity?>(null) }

    val activeAccounts = remember(state.accounts) { state.accounts.filter { !it.archived } }

    HisabSkeletonHandoff(
        isLoading = !state.ready,
        skeleton = { HisabAccountsSkeleton() },
    ) {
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

        // Total Liquid Balance Hero Card
        item {
            HisabStaggeredReveal(index = 0) {
            PremiumCard(
                contentPadding = 20.dp,
                modifier = Modifier.velocityTilt(),
            ) {
                BalanceDisplay(
                    label = s.liquidBalance,
                    formattedAmount = MoneyMath.formatMoney(state.liquidBalanceMinor, cur, bnDigits, privacyMasked = masked),
                    currencyCode = cur,
                )
                if (state.creditCardDebtMinor > 0L) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(extra.subtleSurface)
                            .border(1.dp, extra.border, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HisabText(s.creditCards, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                        MoneyText(
                            text = MoneyMath.formatMoney(-state.creditCardDebtMinor, cur, bnDigits, privacyMasked = masked),
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.expense,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            }
        }

        item {
            HisabStaggeredReveal(index = 1) {
            HisabPrimaryButton(
                text = s.addAccount,
                icon = Icons.Outlined.Add,
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_account_button"),
            )
            }
        }

        if (activeAccounts.isEmpty()) {
            item {
                HisabStaggeredReveal(index = 2) {
                PremiumCard {
                    BrandedEmptyState(
                        title = s.noAccountsTitle,
                        body = s.noAccountsBody,
                        kind = EmptyStateKind.NO_ACCOUNTS,
                        ctaLabel = s.addAccount,
                        onCtaClick = { showAddDialog = true },
                    )
                }
                }
            }
        } else {
            item {
                HisabStaggeredReveal(index = 2) {
                PremiumCard(
                    contentPadding = 0.dp,
                    modifier = Modifier
                        .animateItem()
                        .animateContentSize(HisabMotion.intSizeTween(reduced)),
                ) {
                    Column {
                        activeAccounts.forEachIndexed { idx, acc ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = extra.border.copy(alpha = 0.75f),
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
                                    HisabAccountBadge(
                                        accountType = acc.accountType,
                                        size = 44.dp,
                                        contentDescription = acc.name,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        HisabText(
                                            text = acc.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extra.textPrimary,
                                        )
                                        HisabText(
                                            text = s.formatAccountType(acc.accountType),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.textSecondary,
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MoneyText(
                                        text = MoneyMath.formatMoney(bal, acc.currency, bnDigits, privacyMasked = masked),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isCard && bal < 0L) extra.expense else extra.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Box {
                                        HisabIconActionButton(
                                            icon = Icons.Outlined.MoreVert,
                                            contentDescription = s.moreOptions,
                                            onClick = { openMenuAccountId = acc.id },
                                            tint = extra.textSecondary,
                                            modifier = Modifier.testTag("account_menu_${acc.id}"),
                                        )
                                        HisabOriginMenu(
                                            expanded = openMenuAccountId == acc.id,
                                            onDismissRequest = { openMenuAccountId = null },
                                            items = listOf(
                                                HisabOriginMenuItem(
                                                    label = "${acc.name}: ${MoneyMath.formatMoney(bal, acc.currency, bnDigits, privacyMasked = false)}",
                                                    icon = Icons.Outlined.ContentCopy,
                                                    onClick = {
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                        cm?.setPrimaryClip(
                                                            ClipData.newPlainText(
                                                                acc.name,
                                                                MoneyMath.formatMoney(bal, acc.currency, useBanglaDigits = false, privacyMasked = false),
                                                            ),
                                                        )
                                                    },
                                                ),
                                                HisabOriginMenuItem(
                                                    label = s.delete,
                                                    icon = Icons.Outlined.Archive,
                                                    isDestructive = true,
                                                    onClick = { archiveTarget = acc },
                                                ),
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
    }

    if (showAddDialog) {
        AddAccountDialog(
            strings = s,
            defaultCurrency = cur,
            existingAccounts = state.accounts,
            useBanglaDigits = bnDigits,
            onDismiss = { showAddDialog = false },
            onSaveAccount = onSaveAccount,
        )
    }

    archiveTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { archiveTarget = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
            containerColor = extra.elevated,
            title = { HisabText(target.name, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    HisabText(s.holdToConfirmHint, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    Spacer(Modifier.height(14.dp))
                    HoldToConfirmButton(
                        text = s.holdToDelete,
                        onConfirmed = {
                            onSaveAccount(target.copy(archived = true))
                            archiveTarget = null
                        },
                        testTag = "account_archive_hold_confirm",
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { archiveTarget = null }) {
                    HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                }
            },
        )
    }
}
