package com.zakiahasan.hisab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.JournalEntryEntity
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.BrandedEmptyState
import com.zakiahasan.hisab.ui.components.EmptyStateKind
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabLiquidHeartButton
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import androidx.compose.ui.res.painterResource
import com.zakiahasan.hisab.ui.components.HisabIconPack
import com.zakiahasan.hisab.ui.components.HisabSearchField
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.HoldToConfirmButton
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalScreen(
    state: HisabUiState,
    onBack: () -> Unit = {},
    onSaveEntry: (JournalEntryEntity) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onToggleFavorite: (String) -> Unit = {},
) {
    BackHandler(onBack = onBack)

    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode

    var showEditor by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var collapsedIds by remember { mutableStateOf(setOf<String>()) }
    var pendingDeleteEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }

    val txMap = remember(state.transactions) { state.transactions.associateBy { it.id } }

    val filtered = remember(state.journal, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) state.journal
        else state.journal.filter {
            it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
        }
    }

    val monthFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val entryDateFormat = remember { SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()) }
    val grouped = remember(filtered) {
        filtered.groupBy { monthFormat.format(Date(it.entryDateMillis)) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .testTag("journal_screen"),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = 12.dp,
            bottom = 48.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HisabIconActionButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = s.back,
                    onClick = onBack,
                    tint = extra.textPrimary,
                    modifier = Modifier.testTag("journal_back_button"),
                )
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = s.journalTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = extra.textPrimary,
                    )
                    HisabText(
                        text = s.journalSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
            }
        }

        item {
            HisabStaggeredReveal(index = 0) {
            HisabPrimaryButton(
                text = s.newJournalEntry,
                icon = Icons.Outlined.EditNote,
                onClick = { showEditor = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_journal_entry_button"),
            )
            }
        }

        if (state.journal.isNotEmpty()) {
            item {
                HisabStaggeredReveal(index = 1) {
                HisabSearchField(
                    query = search,
                    onQueryChange = { search = it },
                    placeholder = s.search,
                    clearContentDescription = s.close,
                    fieldTestTag = "journal_search_input",
                )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                HisabStaggeredReveal(index = 2) {
                HisabCard {
                    if (state.journal.isEmpty()) {
                        BrandedEmptyState(
                            title = s.journalTitle,
                            body = s.emptyJournal,
                            kind = EmptyStateKind.NO_JOURNAL,
                            ctaLabel = s.newJournalEntry,
                            onCtaClick = { showEditor = true },
                        )
                    } else {
                        BrandedEmptyState(
                            title = s.noFilterMatches,
                            body = s.journalSubtitle,
                            kind = EmptyStateKind.NO_FILTER_MATCHES,
                            ctaLabel = s.clearFilters,
                            onCtaClick = { search = "" },
                        )
                    }
                }
                }
            }
        } else {
            grouped.forEach { (monthTitle, entries) ->
                item(key = "month_$monthTitle") {
                    val countText = if (bnDigits) MoneyMath.toBanglaDigits("${entries.size}") else "${entries.size}"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, start = 2.dp, end = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HisabText(monthTitle, style = MaterialTheme.typography.titleSmall, color = extra.textSecondary)
                        HisabText("$countText ${s.monthlyReflections}", style = MaterialTheme.typography.labelSmall, color = extra.primary)
                    }
                }
                items(entries, key = { it.id }) { entry ->
                    val (moodLabel, moodColor, moodBg) = when (entry.mood) {
                        "MINDFUL" -> Triple(s.moodMindful, extra.transfer, extra.transferSoft)
                        "PROUD" -> Triple(s.moodProud, extra.income, extra.incomeSoft)
                        "CAUTIOUS" -> Triple(s.moodCautious, extra.warning, extra.warningSoft)
                        else -> Triple(s.moodCalm, extra.primary, extra.primarySoft)
                    }
                    val linkedTx = entry.linkedTransactionId?.let { txMap[it] }
                    val isCollapsed = entry.id in collapsedIds

                    HisabCard(
                        modifier = Modifier
                            .animateItem()
                            .animateContentSize(HisabMotion.intSizeTween(reduced)),
                        onClick = if (entry.content.isNotBlank() || linkedTx != null) {
                            {
                                collapsedIds = if (isCollapsed) collapsedIds - entry.id else collapsedIds + entry.id
                            }
                        } else null,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                HisabText(
                                    text = entryDateFormat.format(Date(entry.entryDateMillis)).let {
                                        if (bnDigits) MoneyMath.toBanglaDigits(it) else it
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                                Spacer(Modifier.height(2.dp))
                                HisabText(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = extra.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val isFav = entry.id in state.prefs.favoriteIds
                                HisabLiquidHeartButton(
                                    favorited = isFav,
                                    contentDescription = if (isFav) s.unfavorite else s.favorite,
                                    onToggle = { onToggleFavorite(entry.id) },
                                    modifier = Modifier.testTag("journal_favorite_${entry.id}"),
                                )
                                HisabIconActionButton(
                                    icon = Icons.Outlined.DeleteOutline,
                                    contentDescription = s.delete,
                                    onClick = { pendingDeleteEntry = entry },
                                    tint = extra.expense,
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = !isCollapsed && entry.content.isNotBlank(),
                            enter = HisabMotion.expandableEnter(reduced),
                            exit = HisabMotion.expandableExit(reduced),
                        ) {
                            Column {
                                Spacer(Modifier.height(8.dp))
                                HisabText(
                                    text = entry.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.textPrimary,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = moodBg,
                                border = BorderStroke(1.dp, moodColor.copy(alpha = 0.28f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(HisabIconPack.moodDrawable(entry.mood)),
                                        contentDescription = null,
                                        tint = moodColor,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    HisabText(
                                        text = moodLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = moodColor,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            if (linkedTx != null && !isCollapsed) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = extra.subtleSurface,
                                    border = BorderStroke(1.dp, extra.border),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Outlined.Link, null, tint = extra.primary, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        val txLabel = linkedTx.description.ifBlank { linkedTx.txType }
                                        HisabText(
                                            text = "$txLabel · ${MoneyMath.formatMoney(linkedTx.amountMinor, cur, bnDigits, privacyMasked = masked)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extra.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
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

    if (showEditor) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var mood by remember { mutableStateOf("CALM") }
        var linkedTxId by remember { mutableStateOf<String?>(null) }
        var showEmptyError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditor = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
            containerColor = extra.elevated,
            title = { HisabText(s.newJournalEntry, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (showEmptyError && (it.isNotBlank() || body.isNotBlank())) showEmptyError = false
                        },
                        label = { HisabText(s.entryTitle, style = MaterialTheme.typography.labelMedium) },
                        singleLine = true,
                        isError = showEmptyError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_title_input"),
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = {
                            body = it
                            if (showEmptyError && (it.isNotBlank() || title.isNotBlank())) showEmptyError = false
                        },
                        label = { HisabText(s.reflectionHint, style = MaterialTheme.typography.labelMedium) },
                        minLines = 3,
                        isError = showEmptyError,
                        supportingText = if (showEmptyError) {
                            { HisabText(s.journalContentRequired, style = MaterialTheme.typography.labelSmall, color = extra.expense) }
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_body_input"),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CALM" to s.moodCalm, "MINDFUL" to s.moodMindful, "PROUD" to s.moodProud, "CAUTIOUS" to s.moodCautious).forEach { (k, l) ->
                            FilterChip(
                                selected = mood == k,
                                onClick = { mood = k },
                                label = { HisabText(l, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                    if (state.transactions.isNotEmpty()) {
                        HisabText(s.linkTransaction, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.transactions.take(8), key = { it.id }) { tx ->
                                val label = "${tx.description.ifBlank { tx.txType }} (${MoneyMath.formatMoney(tx.amountMinor, tx.originalCurrency, bnDigits)})"
                                FilterChip(
                                    selected = linkedTxId == tx.id,
                                    onClick = { linkedTxId = if (linkedTxId == tx.id) null else tx.id },
                                    label = { HisabText(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.testTag("journal_save_button"),
                    onClick = {
                        if (title.isBlank() && body.isBlank()) {
                            showEmptyError = true
                            return@TextButton
                        }
                        onSaveEntry(
                            JournalEntryEntity(
                                id = "j_${UUID.randomUUID().toString().take(8)}",
                                title = title.trim().ifBlank { s.journalTitle },
                                content = body.trim(),
                                mood = mood,
                                entryDateMillis = System.currentTimeMillis(),
                                linkedTransactionId = linkedTxId,
                            )
                        )
                        showEditor = false
                    },
                ) { HisabText(s.save, style = MaterialTheme.typography.labelLarge, color = extra.primary) }
            },
            dismissButton = { TextButton({ showEditor = false }) { HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary) } },
        )
    }

    pendingDeleteEntry?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteEntry = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 460.dp),
            containerColor = extra.elevated,
            title = { HisabText(target.title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    HisabText(s.holdToConfirmHint, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                    Spacer(Modifier.height(14.dp))
                    HoldToConfirmButton(
                        text = s.holdToDelete,
                        onConfirmed = {
                            onDeleteEntry(target.id)
                            pendingDeleteEntry = null
                        },
                        testTag = "journal_hold_delete_confirm",
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pendingDeleteEntry = null }) {
                    HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                }
            },
        )
    }
}
