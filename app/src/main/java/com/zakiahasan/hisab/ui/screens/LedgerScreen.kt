package com.zakiahasan.hisab.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.data.local.CategoryEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.BrandedEmptyState
import com.zakiahasan.hisab.ui.components.EmptyStateKind
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabLedgerSkeleton
import com.zakiahasan.hisab.ui.components.HisabOriginMenu
import com.zakiahasan.hisab.ui.components.HisabOriginMenuItem
import com.zakiahasan.hisab.ui.components.HisabScrollablePillStrip
import com.zakiahasan.hisab.ui.components.HisabSearchField
import com.zakiahasan.hisab.ui.components.HisabSkeletonHandoff
import com.zakiahasan.hisab.ui.components.HisabStaggeredReveal
import com.zakiahasan.hisab.ui.components.HisabTertiaryButton
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.MoneyText
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.TransactionRowCard
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalHisabModeDesignSystem
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class LedgerDayGroup(
    val dayKey: Long,
    val label: String,
    val netMinor: Long,
    val transactions: List<TransactionEntity>,
)

@Composable
fun LedgerScreen(
    state: HisabUiState,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onDuplicateTransaction: (TransactionEntity) -> Unit,
    onAddTransaction: () -> Unit = {},
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val mode = LocalHisabModeDesignSystem.current
    val reduced = LocalReducedMotion.current
    val cur = state.prefs.defaultCurrency
    val isBn = state.prefs.language == AppLanguage.BN
    val bnDigits = state.prefs.useBanglaDigits
    val masked = state.prefs.privacyMode

    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("ALL") }
    var accountFilter by remember { mutableStateOf<String?>(null) }
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var sortHigh by remember { mutableStateOf(false) }
    var calendarMode by remember { mutableStateOf(false) }
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableStateOf<Int?>(null) }
    var expandedTxId by remember { mutableStateOf<String?>(null) }

    val catsMap = remember(state.categories) { state.categories.associateBy { it.id } }
    val accMap = remember(state.accounts) { state.accounts.associateBy { it.id } }

    val cal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val curYear = cal.get(Calendar.YEAR)
    val curMonth = cal.get(Calendar.MONTH)
    val monthLabel = remember(curYear, curMonth, isBn) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    val filtered = remember(
        state.transactions,
        catsMap,
        query,
        typeFilter,
        accountFilter,
        categoryFilter,
        sortHigh,
        calendarMode,
        selectedDay,
        curYear,
        curMonth,
    ) {
        val q = query.trim().lowercase()
        val hasSelectedDayRange = calendarMode && selectedDay != null
        val (dayStartMs, dayEndMs) = if (hasSelectedDayRange) {
            val dayCal = Calendar.getInstance().apply {
                set(curYear, curMonth, selectedDay!!, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = dayCal.timeInMillis
            dayCal.add(Calendar.DAY_OF_MONTH, 1)
            start to dayCal.timeInMillis
        } else {
            0L to Long.MAX_VALUE
        }
        val base = state.transactions.filter { tx ->
            val typeOk = when (typeFilter) {
                "ALL" -> true
                "EXPENSE" -> tx.txType == "EXPENSE"
                "INCOME" -> tx.txType == "INCOME" || tx.txType == "REFUND"
                "TRANSFER" -> tx.txType == "TRANSFER" || tx.txType == "CREDIT_CARD_PAYMENT"
                else -> true
            }
            val accOk = accountFilter == null || tx.accountId == accountFilter || tx.toAccountId == accountFilter
            val catOk = categoryFilter == null || tx.categoryId == categoryFilter
            val cat = if (q.isNotEmpty()) catsMap[tx.categoryId] else null
            val qOk = q.isEmpty() ||
                tx.description.lowercase().contains(q) ||
                tx.merchant.lowercase().contains(q) ||
                tx.notes.lowercase().contains(q) ||
                (cat?.nameEn?.lowercase()?.contains(q) == true) ||
                (cat?.nameBn?.contains(q) == true)
            val dateOk = !hasSelectedDayRange || tx.txTimestampMillis in dayStartMs until dayEndMs
            typeOk && accOk && catOk && qOk && dateOk
        }
        if (sortHigh) base.sortedByDescending { it.reportingAmountMinor } else base.sortedByDescending { it.txTimestampMillis }
    }

    val hasFilters = query.isNotBlank() || typeFilter != "ALL" || accountFilter != null || categoryFilter != null || selectedDay != null

    val filteredIncomeMinor = remember(filtered) {
        var total = 0L
        for (tx in filtered) {
            if (tx.txType == "INCOME" || tx.txType == "REFUND") total += tx.reportingAmountMinor
        }
        total
    }
    val filteredExpenseMinor = remember(filtered) {
        var total = 0L
        for (tx in filtered) {
            if (tx.txType == "EXPENSE") total += tx.reportingAmountMinor
        }
        total
    }

    val dayGroups = remember(filtered, sortHigh, isBn, bnDigits, s.today, s.yesterday) {
        if (sortHigh) return@remember emptyList<LedgerDayGroup>()
        val reusableCal = Calendar.getInstance()
        reusableCal.set(Calendar.HOUR_OF_DAY, 0)
        reusableCal.set(Calendar.MINUTE, 0)
        reusableCal.set(Calendar.SECOND, 0)
        reusableCal.set(Calendar.MILLISECOND, 0)
        val todayStart = reusableCal.timeInMillis
        val yesterdayStart = todayStart - 24L * 60 * 60 * 1000
        val fmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())

        filtered.groupBy { tx ->
            reusableCal.timeInMillis = tx.txTimestampMillis
            reusableCal.set(Calendar.HOUR_OF_DAY, 0)
            reusableCal.set(Calendar.MINUTE, 0)
            reusableCal.set(Calendar.SECOND, 0)
            reusableCal.set(Calendar.MILLISECOND, 0)
            reusableCal.timeInMillis
        }.entries.sortedByDescending { it.key }.map { (dayKey, list) ->
            val label = when (dayKey) {
                todayStart -> s.today
                yesterdayStart -> s.yesterday
                else -> fmt.format(Date(dayKey)).let { if (bnDigits) MoneyMath.toBanglaDigits(it) else it }
            }
            var inc = 0L
            var exp = 0L
            for (tx in list) {
                when (tx.txType) {
                    "INCOME", "REFUND" -> inc += tx.reportingAmountMinor
                    "EXPENSE" -> exp += tx.reportingAmountMinor
                }
            }
            LedgerDayGroup(dayKey = dayKey, label = label, netMinor = inc - exp, transactions = list)
        }
    }

    HisabSkeletonHandoff(
        isLoading = !state.ready,
        skeleton = { HisabLedgerSkeleton() },
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background),
        contentPadding = PaddingValues(
            start = HisabSpacing.screenHorizontal,
            end = HisabSpacing.screenHorizontal,
            top = 16.dp,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(mode.itemSpacing),
    ) {
        // Editorial Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HisabText(s.navLedger, style = MaterialTheme.typography.headlineLarge, color = extra.textPrimary)
                Row {
                    HisabIconActionButton(
                        icon = Icons.AutoMirrored.Outlined.Sort,
                        contentDescription = if (sortHigh) s.sortAmountHigh else s.sortNewest,
                        selected = sortHigh,
                        onClick = { sortHigh = !sortHigh },
                    )
                    HisabIconActionButton(
                        icon = if (calendarMode) Icons.AutoMirrored.Outlined.FormatListBulleted else Icons.Outlined.CalendarMonth,
                        contentDescription = if (calendarMode) s.listView else s.calendarView,
                        selected = calendarMode,
                        onClick = {
                            calendarMode = !calendarMode
                            if (!calendarMode) selectedDay = null
                        },
                        modifier = Modifier.testTag("ledger_calendar_toggle"),
                    )
                }
            }
        }

        // Compact Summary Strip
        if (state.transactions.isNotEmpty()) {
            item {
                val net = filteredIncomeMinor - filteredExpenseMinor
                val netColor by animateColorAsState(
                    targetValue = if (net >= 0) extra.income else extra.expense,
                    animationSpec = HisabMotion.smallStateTween(reduced),
                    label = "ledger_net_color",
                )
                HisabStaggeredReveal(index = 0) {
                PremiumCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            HisabText("↑ ${s.income}", style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                            Spacer(Modifier.height(2.dp))
                            MoneyText(
                                text = MoneyMath.formatMoney(filteredIncomeMinor, cur, bnDigits, privacyMasked = masked),
                                color = extra.income,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        VerticalDivider(
                            modifier = Modifier.height(28.dp),
                            color = extra.border,
                        )
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            HisabText("↓ ${s.expense}", style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                            Spacer(Modifier.height(2.dp))
                            MoneyText(
                                text = MoneyMath.formatMoney(filteredExpenseMinor, cur, bnDigits, privacyMasked = masked),
                                color = extra.expense,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        VerticalDivider(
                            modifier = Modifier.height(28.dp),
                            color = extra.border,
                        )
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            HisabText(s.netFlow, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                            Spacer(Modifier.height(2.dp))
                            MoneyText(
                                text = MoneyMath.formatMoney(net, cur, bnDigits, showPlus = true, privacyMasked = masked),
                                color = netColor,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                }
            }
        }

        // Standardized Search Field
        item {
            HisabStaggeredReveal(index = 1) {
                HisabSearchField(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = s.searchTransactions,
                    clearContentDescription = s.close,
                    fieldTestTag = "ledger_search_input",
                )
            }
        }

        // Type + Account + Category Filter Strips (Tap Pill Glide)
        item {
            HisabStaggeredReveal(index = 2) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HisabScrollablePillStrip(
                    options = listOf(
                        "ALL" to s.all,
                        "EXPENSE" to s.expense,
                        "INCOME" to s.income,
                        "TRANSFER" to s.transfer,
                    ),
                    selected = typeFilter,
                    onSelect = { typeFilter = it },
                    trailingAction = if (hasFilters) {
                        {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    query = ""
                                    typeFilter = "ALL"
                                    accountFilter = null
                                    categoryFilter = null
                                    selectedDay = null
                                },
                                label = { HisabText(s.clearFilters, style = MaterialTheme.typography.labelMedium, color = extra.expense) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    } else null,
                )
                if (state.accounts.isNotEmpty()) {
                    val accountOptions = remember(state.accounts, s.filterAllAccounts) {
                        listOf<Pair<String?, String>>(null to s.filterAllAccounts) +
                            state.accounts.filter { !it.archived }.map { it.id to it.name }
                    }
                    HisabScrollablePillStrip(
                        options = accountOptions,
                        selected = accountFilter,
                        onSelect = { accountFilter = it },
                    )
                }
                if (state.categories.isNotEmpty()) {
                    val catOptions = remember(state.categories, s.filterAllCategories, isBn) {
                        listOf<Pair<String?, String>>(null to s.filterAllCategories) +
                            state.categories.filter { !it.archived }.map { it.id to (if (isBn) it.nameBn else it.nameEn) }
                    }
                    HisabScrollablePillStrip(
                        options = catOptions,
                        selected = categoryFilter,
                        onSelect = { categoryFilter = it },
                    )
                }
            }
            }
        }

        // Calendar Grid Mode (Animated expand + month slide transition)
        item {
            AnimatedVisibility(
                visible = calendarMode,
                enter = HisabMotion.expandableEnter(reduced),
                exit = HisabMotion.expandableExit(reduced),
            ) {
                PremiumCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { monthOffset--; selectedDay = null }) {
                            Icon(Icons.Outlined.ChevronLeft, s.back)
                        }
                        AnimatedContent(
                            targetState = monthLabel,
                            transitionSpec = { HisabMotion.tabCrossfade(reduced) },
                            label = "ledger_month_label",
                        ) { label ->
                            HisabText(label, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                        }
                        IconButton(onClick = { monthOffset++; selectedDay = null }) {
                            Icon(Icons.Outlined.ChevronRight, s.next)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            HisabText(
                                text = d,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    AnimatedContent(
                        targetState = monthOffset,
                        transitionSpec = {
                            if (reduced) {
                                HisabMotion.tabCrossfade(reduced = true)
                            } else {
                                val dir = if (targetState > initialState) 1 else -1
                                (slideInHorizontally(HisabMotion.navTween(reduced = false)) { dir * it / 4 } +
                                    fadeIn(HisabMotion.navTween(reduced = false))) togetherWith
                                    (slideOutHorizontally(HisabMotion.fastTween(reduced = false)) { -dir * it / 4 } +
                                        fadeOut(HisabMotion.fastTween(reduced = false)))
                            }
                        },
                        label = "ledger_calendar_month",
                    ) { offsetVal ->
                        val offsetCal = remember(offsetVal) {
                            Calendar.getInstance().apply {
                                set(Calendar.DAY_OF_MONTH, 1)
                                add(Calendar.MONTH, offsetVal)
                            }
                        }
                        val yr = offsetCal.get(Calendar.YEAR)
                        val mo = offsetCal.get(Calendar.MONTH)
                        val daysInMonth = offsetCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                        val firstDayOfWeek = offsetCal.get(Calendar.DAY_OF_WEEK) - 1
                        val dayMarks = remember(state.transactions, yr, mo) {
                            val map = mutableMapOf<Int, Pair<Boolean, Boolean>>()
                            for (tx in state.transactions) {
                                val tc = Calendar.getInstance().apply { timeInMillis = tx.txTimestampMillis }
                                if (tc.get(Calendar.YEAR) == yr && tc.get(Calendar.MONTH) == mo) {
                                    val d = tc.get(Calendar.DAY_OF_MONTH)
                                    val prev = map[d] ?: (false to false)
                                    val inc = prev.first || tx.txType in listOf("INCOME", "REFUND")
                                    val exp = prev.second || tx.txType == "EXPENSE"
                                    map[d] = inc to exp
                                }
                            }
                            map
                        }

                        Column {
                            val totalCells = firstDayOfWeek + daysInMonth
                            val rows = (totalCells + 6) / 7
                            for (r in 0 until rows) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    for (c in 0..6) {
                                        val cellIdx = r * 7 + c
                                        val dayNum = cellIdx - firstDayOfWeek + 1
                                        if (dayNum in 1..daysInMonth) {
                                            val isSelected = selectedDay == dayNum
                                            val nowCal = remember { Calendar.getInstance() }
                                            val isToday = yr == nowCal.get(Calendar.YEAR) &&
                                                mo == nowCal.get(Calendar.MONTH) &&
                                                dayNum == nowCal.get(Calendar.DAY_OF_MONTH)
                                            val mark = dayMarks[dayNum]
                                            val cellBg by animateColorAsState(
                                                targetValue = if (isSelected) extra.brandPrimary else Color.Transparent,
                                                animationSpec = HisabMotion.fastTween(reduced),
                                                label = "cal_day_bg",
                                            )
                                            val cellScale by animateFloatAsState(
                                                targetValue = if (isSelected && !reduced) 1.08f else 1f,
                                                animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
                                                label = "cal_day_scale",
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .padding(2.dp)
                                                    .scale(cellScale)
                                                    .clip(CircleShape)
                                                    .background(cellBg)
                                                    .then(
                                                        if (isToday && !isSelected) {
                                                            Modifier.border(1.dp, extra.secondary.copy(alpha = 0.7f), CircleShape)
                                                        } else Modifier
                                                    )
                                                    .clickable { selectedDay = if (isSelected) null else dayNum },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    HisabText(
                                                        text = if (bnDigits) MoneyMath.toBanglaDigits("$dayNum") else "$dayNum",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (isSelected) Color.White else extra.textPrimary,
                                                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    )
                                                    if (mark != null) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                            if (mark.first) Box(Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) Color.White else extra.income))
                                                            if (mark.second) Box(Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) Color.White.copy(alpha = 0.85f) else extra.expense))
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(Modifier.weight(1f).aspectRatio(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Empty or Filtered Results
        if (filtered.isEmpty()) {
            item {
                PremiumCard {
                    BrandedEmptyState(
                        title = if (state.transactions.isEmpty()) s.noTransactionsTitle else s.noFilterMatches,
                        body = if (state.transactions.isEmpty()) s.noTransactionsBody else s.searchTransactions,
                        kind = if (state.transactions.isEmpty()) EmptyStateKind.NO_TRANSACTIONS else EmptyStateKind.NO_FILTER_MATCHES,
                        ctaLabel = if (state.transactions.isEmpty()) s.addFirstTransaction else s.clearFilters,
                        onCtaClick = {
                            if (state.transactions.isEmpty()) {
                                onAddTransaction()
                            } else {
                                query = ""
                                typeFilter = "ALL"
                                accountFilter = null
                                categoryFilter = null
                                selectedDay = null
                            }
                        },
                    )
                }
            }
        } else if (sortHigh) {
            item(key = "sorted_high_list") {
                PremiumCard(
                    contentPadding = 0.dp,
                    modifier = Modifier
                        .animateItem()
                        .animateContentSize(HisabMotion.intSizeTween(reduced)),
                ) {
                    Column {
                        filtered.forEachIndexed { idx, tx ->
                            if (idx > 0) {
                                HorizontalDivider(color = extra.border.copy(alpha = 0.75f), modifier = Modifier.padding(horizontal = 16.dp))
                            }
                            LedgerOverflowRow(
                                tx = tx,
                                category = catsMap[tx.categoryId],
                                accountName = accMap[tx.accountId]?.name ?: tx.accountId,
                                toAccountName = tx.toAccountId?.let { accMap[it]?.name },
                                expanded = expandedTxId == tx.id,
                                onToggleExpand = {
                                    expandedTxId = if (expandedTxId == tx.id) null else tx.id
                                },
                                isBangla = isBn,
                                useBanglaDigits = bnDigits,
                                privacyMasked = masked,
                                editLabel = s.edit,
                                duplicateLabel = s.duplicate,
                                deleteLabel = s.delete,
                                notesLabel = s.notes,
                                merchantLabel = s.merchant,
                                onEdit = { onEditTransaction(tx) },
                                onDuplicate = { onDuplicateTransaction(tx) },
                                onDelete = { onDeleteTransaction(tx) },
                            )
                        }
                    }
                }
            }
        } else {
            dayGroups.forEach { group ->
                item(key = "header_${group.dayKey}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .padding(top = 6.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HisabText(
                            text = group.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = extra.textSecondary,
                        )
                        if (group.netMinor != 0L) {
                            MoneyText(
                                text = MoneyMath.formatMoney(group.netMinor, cur, bnDigits, showPlus = true, privacyMasked = masked),
                                color = if (group.netMinor >= 0) extra.income else extra.expense,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
                item(key = "group_${group.dayKey}") {
                    PremiumCard(
                        contentPadding = 0.dp,
                        modifier = Modifier
                            .animateItem()
                            .animateContentSize(HisabMotion.intSizeTween(reduced)),
                    ) {
                        Column {
                            group.transactions.forEachIndexed { idx, tx ->
                                if (idx > 0) {
                                    HorizontalDivider(color = extra.border.copy(alpha = 0.75f), modifier = Modifier.padding(horizontal = 16.dp))
                                }
                                LedgerOverflowRow(
                                    tx = tx,
                                    category = catsMap[tx.categoryId],
                                    accountName = accMap[tx.accountId]?.name ?: tx.accountId,
                                    toAccountName = tx.toAccountId?.let { accMap[it]?.name },
                                    expanded = expandedTxId == tx.id,
                                    onToggleExpand = {
                                        expandedTxId = if (expandedTxId == tx.id) null else tx.id
                                    },
                                    isBangla = isBn,
                                    useBanglaDigits = bnDigits,
                                    privacyMasked = masked,
                                    editLabel = s.edit,
                                    duplicateLabel = s.duplicate,
                                    deleteLabel = s.delete,
                                    notesLabel = s.notes,
                                    merchantLabel = s.merchant,
                                    onEdit = { onEditTransaction(tx) },
                                    onDuplicate = { onDuplicateTransaction(tx) },
                                    onDelete = { onDeleteTransaction(tx) },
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

@Composable
private fun LedgerOverflowRow(
    tx: TransactionEntity,
    category: CategoryEntity?,
    accountName: String,
    toAccountName: String?,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    isBangla: Boolean,
    useBanglaDigits: Boolean,
    privacyMasked: Boolean,
    editLabel: String,
    duplicateLabel: String,
    deleteLabel: String,
    notesLabel: String,
    merchantLabel: String,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ledger_row_${tx.id}"),
    ) {
        TransactionRowCard(
            tx = tx,
            category = category,
            accountName = accountName,
            toAccountName = toAccountName,
            isBangla = isBangla,
            useBanglaDigits = useBanglaDigits,
            privacyMasked = privacyMasked,
            onClick = onToggleExpand,
            trailingAccessory = {
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = editLabel,
                            tint = extra.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    HisabOriginMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        items = listOf(
                            HisabOriginMenuItem(
                                label = editLabel,
                                icon = Icons.Outlined.Edit,
                                onClick = onEdit,
                            ),
                            HisabOriginMenuItem(
                                label = duplicateLabel,
                                icon = Icons.Outlined.ContentCopy,
                                onClick = onDuplicate,
                            ),
                            HisabOriginMenuItem(
                                label = deleteLabel,
                                icon = Icons.Outlined.DeleteOutline,
                                isDestructive = true,
                                onClick = onDelete,
                            ),
                        ),
                    )
                }
            },
        )

        AnimatedVisibility(
            visible = expanded,
            enter = HisabMotion.expandableEnter(reduced),
            exit = HisabMotion.expandableExit(reduced),
        ) {
            Surface(
                color = extra.subtleSurface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, extra.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    .testTag("ledger_expanded_${tx.id}"),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (tx.merchant.isNotBlank()) {
                        HisabText(
                            text = "$merchantLabel: ${tx.merchant}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textPrimary,
                        )
                    }
                    if (tx.notes.isNotBlank()) {
                        HisabText(
                            text = "$notesLabel: ${tx.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        HisabTertiaryButton(
                            text = editLabel,
                            icon = Icons.Outlined.Edit,
                            onClick = onEdit,
                            modifier = Modifier.weight(1f),
                        )
                        HisabTertiaryButton(
                            text = duplicateLabel,
                            icon = Icons.Outlined.ContentCopy,
                            onClick = onDuplicate,
                            modifier = Modifier.weight(1f),
                        )
                        HisabTertiaryButton(
                            text = deleteLabel,
                            icon = Icons.Outlined.DeleteOutline,
                            color = extra.expense,
                            onClick = onDelete,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
