package com.zakiahasan.hisab.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import com.zakiahasan.hisab.core.ProfilePictureHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.zakiahasan.hisab.core.ExperienceProfileCatalog
import com.zakiahasan.hisab.core.ExpressionEvaluator
import com.zakiahasan.hisab.core.MoneyMath
import com.zakiahasan.hisab.core.SupportedCurrency
import com.zakiahasan.hisab.core.VoiceDraftParser
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.CategoryIconBadge
import com.zakiahasan.hisab.ui.components.HisabButtonState
import com.zakiahasan.hisab.ui.components.HisabCard
import com.zakiahasan.hisab.ui.components.HisabIconActionButton
import com.zakiahasan.hisab.ui.components.HisabPrimaryButton
import com.zakiahasan.hisab.ui.components.HisabProgressButton
import com.zakiahasan.hisab.ui.components.HisabSecondaryButton
import com.zakiahasan.hisab.ui.components.HisabSegmentedSelector
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.MoneyText
import com.zakiahasan.hisab.ui.components.HisabAccountBadge
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.components.rememberPressScale
import com.zakiahasan.hisab.ui.theme.HisabMotion
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors
import com.zakiahasan.hisab.ui.theme.LocalReducedMotion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEntrySheet(
    state: HisabUiState,
    initialTx: TransactionEntity? = null,
    initialType: String = "EXPENSE",
    startVoiceExpanded: Boolean = false,
    startReceiptPicker: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit,
) {
    val s = state.strings
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current
    val haptics = LocalHapticFeedback.current
    val isBn = state.prefs.language == AppLanguage.BN
    val bnDigits = state.prefs.useBanglaDigits
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val activeAccounts = remember(state.accounts) { state.accounts.filter { !it.archived } }

    var txType by remember { mutableStateOf(initialTx?.txType ?: initialType) }
    var showMoreTypes by remember {
        mutableStateOf(initialTx?.txType !in listOf(null, "EXPENSE", "INCOME", "TRANSFER"))
    }
    var expr by remember {
        mutableStateOf(initialTx?.let { MoneyMath.minorToDecimalString(it.amountMinor) } ?: "")
    }
    var currency by remember { mutableStateOf(initialTx?.originalCurrency ?: state.prefs.defaultCurrency) }
    var exchangeRate by remember {
        mutableStateOf(initialTx?.exchangeRate ?: SupportedCurrency.fromCode(currency).defaultRateToBdt)
    }

    val defaultAccId = remember(initialTx, state.prefs.lastUsedAccountId, activeAccounts) {
        initialTx?.accountId
            ?: state.prefs.lastUsedAccountId?.takeIf { id -> activeAccounts.any { it.id == id } }
            ?: activeAccounts.firstOrNull()?.id.orEmpty()
    }
    var accountId by remember { mutableStateOf(defaultAccId) }
    var toAccountId by remember {
        mutableStateOf(initialTx?.toAccountId ?: activeAccounts.firstOrNull { it.id != defaultAccId }?.id)
    }

    val catKind = if (txType == "INCOME" || txType == "REFUND") "INCOME" else "EXPENSE"
    val filteredCategories = remember(state.categories, catKind, state.prefs.experienceProfile) {
        ExperienceProfileCatalog.prioritizeCategories(
            categories = state.categories.filter { it.kind == catKind && !it.archived },
            kind = catKind,
            profile = state.prefs.experienceProfile,
        )
    }
    var categoryId by remember {
        val preferred = initialTx?.categoryId
            ?: state.prefs.lastUsedCategoryId?.takeIf { id -> filteredCategories.any { it.id == id } }
            ?: filteredCategories.firstOrNull()?.id
        mutableStateOf(preferred)
    }

    LaunchedEffect(catKind) {
        if (filteredCategories.none { it.id == categoryId }) {
            categoryId = filteredCategories.firstOrNull()?.id
        }
    }

    var txTimestampMillis by remember {
        mutableLongStateOf(initialTx?.txTimestampMillis ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    var description by remember { mutableStateOf(initialTx?.description.orEmpty()) }
    var merchant by remember { mutableStateOf(initialTx?.merchant.orEmpty()) }
    var notes by remember { mutableStateOf(initialTx?.notes.orEmpty()) }
    var attachmentUri by remember { mutableStateOf(initialTx?.attachmentUri) }
    var showCalcPad by remember { mutableStateOf(false) }
    var showVoiceBox by remember { mutableStateOf(startVoiceExpanded) }
    var voiceInput by remember { mutableStateOf("") }
    var draftParsedNotice by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var errorShakePulse by remember { mutableIntStateOf(0) }
    var isSaving by remember { mutableStateOf(false) }
    var justSaved by remember { mutableStateOf(false) }

    val amountShakeOffset = remember { Animatable(0f) }
    LaunchedEffect(errorShakePulse) {
        if (errorShakePulse > 0 && !reduced) {
            listOf(-12f, 12f, -8f, 8f, -4f, 0f).forEach { target ->
                amountShakeOffset.animateTo(target, tween(40))
            }
        }
    }

    val evaluatedMinor = remember(expr) { ExpressionEvaluator.evaluateToMinor(expr) }
    val sheetContext = LocalContext.current
    val sheetScope = rememberCoroutineScope()

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            sheetScope.launch {
                val persisted = withContext(Dispatchers.IO) {
                    ProfilePictureHelper.persistReceiptImage(sheetContext.applicationContext, uri).getOrNull()
                }
                attachmentUri = persisted ?: uri.toString()
            }
        }
    }

    LaunchedEffect(startReceiptPicker) {
        if (startReceiptPicker) {
            runCatching {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                voiceInput = spoken
                val draft = VoiceDraftParser.parse(spoken)
                txType = draft.txType
                draft.amountMinor?.let { expr = MoneyMath.minorToDecimalString(it) }
                draft.suggestedCategoryKey?.let { key ->
                    if (state.categories.any { it.id == key }) categoryId = key
                }
                description = draft.description
                draftParsedNotice = true
            }
        }
    }

    val dateFormatter = remember { SimpleDateFormat("EEE, dd MMM yyyy · hh:mm a", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (extra.isDark) extra.elevated else extra.background,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Scrollable form body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .animateContentSize(HisabMotion.intSizeTween(reduced))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = HisabSpacing.screenHorizontal)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(
                        text = if (initialTx == null) s.newTransaction else s.editTransaction,
                        style = MaterialTheme.typography.headlineMedium,
                        color = extra.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        HisabIconActionButton(
                            icon = Icons.Outlined.Mic,
                            contentDescription = s.voiceEntryTitle,
                            selected = showVoiceBox,
                            onClick = { showVoiceBox = !showVoiceBox },
                        )
                        HisabIconActionButton(
                            icon = Icons.Outlined.Calculate,
                            contentDescription = s.calculator,
                            selected = showCalcPad,
                            onClick = { showCalcPad = !showCalcPad },
                        )
                        HisabIconActionButton(
                            icon = Icons.Outlined.MoreHoriz,
                            contentDescription = s.optional,
                            selected = showMoreTypes,
                            onClick = { showMoreTypes = !showMoreTypes },
                        )
                    }
                }

                // Segmented Type Selector
                HisabSegmentedSelector(
                    options = listOf(
                        "EXPENSE" to s.txExpense,
                        "INCOME" to s.txIncome,
                        "TRANSFER" to s.txTransfer,
                    ),
                    selected = if (txType in listOf("EXPENSE", "INCOME", "TRANSFER")) txType else "",
                    onSelect = { txType = it },
                )

                AnimatedVisibility(
                    visible = showMoreTypes,
                    enter = HisabMotion.expandableEnter(reduced),
                    exit = HisabMotion.expandableExit(reduced),
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "REFUND" to s.txRefund,
                            "DEBT_RECEIVED" to s.txDebtReceived,
                            "DEBT_REPAYMENT" to s.txDebtRepayment,
                            "CREDIT_CARD_PAYMENT" to s.txCardPayment,
                            "ADJUSTMENT" to s.txAdjustment,
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = txType == key,
                                onClick = { txType = key },
                                label = { HisabText(label, style = MaterialTheme.typography.labelMedium) },
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = draftParsedNotice,
                    enter = HisabMotion.expandableEnter(reduced),
                    exit = HisabMotion.expandableExit(reduced),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extra.warningSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, null, tint = extra.warning, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            HisabText(s.voiceDraftBanner, style = MaterialTheme.typography.labelMedium, color = extra.textPrimary)
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showVoiceBox,
                    enter = HisabMotion.expandableEnter(reduced),
                    exit = HisabMotion.expandableExit(reduced),
                ) {
                    HisabCard(elevated = true, contentPadding = 14.dp) {
                        HisabText(s.voiceEntryTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = voiceInput,
                            onValueChange = { voiceInput = it },
                            placeholder = { HisabText(s.voiceListeningHint, style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HisabSecondaryButton(
                                text = s.quickVoice,
                                icon = Icons.Outlined.Mic,
                                onClick = {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isBn) "bn-BD" else "en-US")
                                    }
                                    runCatching { speechLauncher.launch(intent) }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            HisabPrimaryButton(
                                text = s.voiceParseButton,
                                enabled = voiceInput.isNotBlank(),
                                onClick = {
                                    val draft = VoiceDraftParser.parse(voiceInput)
                                    txType = draft.txType
                                    draft.amountMinor?.let { expr = MoneyMath.minorToDecimalString(it) }
                                    draft.suggestedCategoryKey?.let { key ->
                                        if (state.categories.any { it.id == key }) categoryId = key
                                    }
                                    description = draft.description
                                    draftParsedNotice = true
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Hero Amount Entry Surface
                val targetAccentBorder = when (txType) {
                    "INCOME", "REFUND", "DEBT_RECEIVED" -> extra.income.copy(alpha = 0.55f)
                    "TRANSFER", "CREDIT_CARD_PAYMENT" -> extra.transfer.copy(alpha = 0.55f)
                    else -> extra.expense.copy(alpha = 0.5f)
                }
                val accentBorder by animateColorAsState(
                    targetValue = targetAccentBorder,
                    animationSpec = HisabMotion.smallStateTween(reduced),
                    label = "tx_hero_border",
                )
                PremiumCard(
                    elevated = true,
                    borderColor = accentBorder,
                    contentPadding = 16.dp,
                    modifier = Modifier.offset { IntOffset(amountShakeOffset.value.roundToInt(), 0) },
                ) {
                    OutlinedTextField(
                        value = expr,
                        onValueChange = { expr = it; errorMsg = null },
                        label = { HisabText("${s.amount} ($currency)", style = MaterialTheme.typography.labelMedium) },
                        placeholder = { HisabText(s.expressionHint, style = MaterialTheme.typography.bodyMedium) },
                        textStyle = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        trailingIcon = {
                            if (evaluatedMinor != null && (expr.contains('+') || expr.contains('-') || expr.contains('*') || expr.contains('/'))) {
                                MoneyText(
                                    text = "= ${MoneyMath.formatMoney(evaluatedMinor, currency, bnDigits)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extra.primary,
                                    modifier = Modifier.padding(end = 10.dp),
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tx_amount_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SupportedCurrency.entries) { cur ->
                            FilterChip(
                                selected = currency == cur.code,
                                onClick = {
                                    currency = cur.code
                                    exchangeRate = if (cur.code == state.prefs.defaultCurrency) "1.00" else cur.defaultRateToBdt
                                },
                                label = { HisabText("${cur.symbol} ${cur.code}", style = MaterialTheme.typography.labelMedium) },
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = currency != state.prefs.defaultCurrency,
                        enter = HisabMotion.expandableEnter(reduced),
                        exit = HisabMotion.expandableExit(reduced),
                    ) {
                        Column {
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = exchangeRate,
                                onValueChange = { exchangeRate = it },
                                label = { HisabText("${s.exchangeRate} (1 $currency → ${state.prefs.defaultCurrency})", style = MaterialTheme.typography.labelMedium) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                // Integrated Calculator Keypad
                AnimatedVisibility(
                    visible = showCalcPad,
                    enter = HisabMotion.expandableEnter(reduced),
                    exit = HisabMotion.expandableExit(reduced),
                ) {
                    val keys = listOf(
                        listOf("7", "8", "9", "+"),
                        listOf("4", "5", "6", "-"),
                        listOf("1", "2", "3", "*"),
                        listOf(".", "0", "⌫", "C"),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        keys.forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { k ->
                                    val isOp = k in listOf("+", "-", "*", "C", "⌫")
                                    val (keyInteraction, keyScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_FAB)
                                    Surface(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            errorMsg = null
                                            expr = when (k) {
                                                "C" -> ""
                                                "⌫" -> if (expr.isNotEmpty()) expr.dropLast(1) else ""
                                                else -> expr + k
                                            }
                                        },
                                        interactionSource = keyInteraction,
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isOp) extra.primarySoft else extra.surface,
                                        border = BorderStroke(1.dp, if (isOp) extra.primary.copy(alpha = 0.35f) else extra.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .scale(keyScale)
                                            .testTag("calc_key_$k"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            HisabText(
                                                text = k,
                                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isOp) extra.primary else extra.textPrimary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Category Icon Grid (hidden for transfers)
                AnimatedVisibility(
                    visible = txType != "TRANSFER" && txType != "CREDIT_CARD_PAYMENT",
                    enter = HisabMotion.expandableEnter(reduced),
                    exit = HisabMotion.expandableExit(reduced),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HisabText(s.category, style = MaterialTheme.typography.titleSmall, color = extra.textSecondary)
                        val rows = remember(filteredCategories) { filteredCategories.chunked(4) }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { rowCats ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowCats.forEach { cat ->
                                        val selected = categoryId == cat.id
                                        val catColor = Color(cat.colorHex)
                                        val (catInteraction, catPressScale) = rememberPressScale(targetScale = HisabMotion.PRESS_SCALE_CARD)
                                        val catSelectScale by animateFloatAsState(
                                            targetValue = if (selected && !reduced) 1.04f else 1f,
                                            animationSpec = HisabMotion.bouncySpringOrSnap(reduced),
                                            label = "cat_sel_scale",
                                        )
                                        val catBg by animateColorAsState(
                                            targetValue = if (selected) catColor.copy(alpha = 0.14f) else extra.surface,
                                            animationSpec = HisabMotion.smallStateTween(reduced),
                                            label = "cat_bg",
                                        )
                                        val catBorder by animateColorAsState(
                                            targetValue = if (selected) catColor else extra.border,
                                            animationSpec = HisabMotion.smallStateTween(reduced),
                                            label = "cat_border",
                                        )
                                        Surface(
                                            onClick = { categoryId = cat.id },
                                            interactionSource = catInteraction,
                                            modifier = Modifier
                                                .weight(1f)
                                                .scale(catPressScale * catSelectScale)
                                                .testTag("cat_tile_${cat.id}"),
                                            shape = RoundedCornerShape(14.dp),
                                            color = catBg,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = catBorder,
                                            ),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                            ) {
                                                CategoryIconBadge(iconKey = cat.iconKey, colorHex = cat.colorHex, size = 34.dp)
                                                Spacer(Modifier.height(6.dp))
                                                HisabText(
                                                    text = if (isBn) cat.nameBn else cat.nameEn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) extra.textPrimary else extra.textSecondary,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center,
                                                )
                                            }
                                        }
                                    }
                                    repeat(4 - rowCats.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Account Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HisabText(s.account, style = MaterialTheme.typography.titleSmall, color = extra.textSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activeAccounts, key = { it.id }) { acc ->
                            val selected = accountId == acc.id
                            FilterChip(
                                selected = selected,
                                onClick = { accountId = acc.id },
                                leadingIcon = {
                                    HisabAccountBadge(accountType = acc.accountType, size = 20.dp, contentDescription = null)
                                },
                                label = { HisabText(acc.name, style = MaterialTheme.typography.labelMedium) },
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = txType == "TRANSFER" || txType == "CREDIT_CARD_PAYMENT",
                    enter = HisabMotion.expandableEnter(reduced),
                    exit = HisabMotion.expandableExit(reduced),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HisabText(s.toAccount, style = MaterialTheme.typography.titleSmall, color = extra.textSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(activeAccounts.filter { it.id != accountId }, key = { it.id }) { acc ->
                                FilterChip(
                                    selected = toAccountId == acc.id,
                                    onClick = { toAccountId = acc.id },
                                    leadingIcon = {
                                        HisabAccountBadge(accountType = acc.accountType, size = 20.dp, contentDescription = null)
                                    },
                                    label = { HisabText(acc.name, style = MaterialTheme.typography.labelMedium) },
                                )
                            }
                        }
                    }
                }

                // Date & Time Picker Row
                Surface(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    color = extra.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CalendarToday, null, tint = extra.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                HisabText(s.dateAndTime, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                HisabText(
                                    text = dateFormatter.format(Date(txTimestampMillis)).let {
                                        if (bnDigits) MoneyMath.toBanglaDigits(it) else it
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.textPrimary,
                                )
                            }
                        }
                        HisabText(s.edit, style = MaterialTheme.typography.labelLarge, color = extra.primary)
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { HisabText("${s.description} (${s.optional})", style = MaterialTheme.typography.labelMedium) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = merchant,
                    onValueChange = { merchant = it },
                    label = { HisabText("${s.merchant} (${s.optional})", style = MaterialTheme.typography.labelMedium) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { HisabText("${s.notes} (${s.optional})", style = MaterialTheme.typography.labelMedium) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )

                // Private Photo Picker Receipt Attachment
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HisabSecondaryButton(
                        text = if (attachmentUri != null) s.receiptAttached else s.attachReceipt,
                        icon = Icons.Outlined.Image,
                        onClick = {
                            runCatching {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

            }

            // Pinned Sticky Bottom Action Bar (ALWAYS above navigation bar & IME)
            Surface(
                color = extra.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                Column {
                    HorizontalDivider(color = extra.border)
                    AnimatedVisibility(
                        visible = errorMsg != null,
                        enter = HisabMotion.expandableEnter(reduced),
                        exit = HisabMotion.expandableExit(reduced),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extra.expenseSoft,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = HisabSpacing.screenHorizontal)
                                .padding(top = 10.dp),
                        ) {
                            HisabText(
                                text = errorMsg.orEmpty(),
                                color = extra.expense,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = HisabSpacing.screenHorizontal, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HisabSecondaryButton(
                            text = s.cancel,
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                        )
                        AnimatedContent(
                            targetState = justSaved,
                            transitionSpec = {
                                if (reduced) {
                                    HisabMotion.tabCrossfade(reduced = true)
                                } else {
                                    HisabMotion.popConfirmEnter(reduced = false) togetherWith
                                        fadeOut(HisabMotion.fastTween(reduced = false))
                                }
                            },
                            modifier = Modifier.weight(1.3f),
                            label = "tx_save_confirm",
                        ) { saved ->
                            if (saved) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = extra.incomeSoft,
                                    border = BorderStroke(1.dp, extra.income.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 50.dp)
                                        .testTag("tx_saved_confirmation"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = s.transactionSaved,
                                            tint = extra.income,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        HisabText(
                                            text = s.transactionSaved,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = extra.income,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            } else {
                                HisabProgressButton(
                                    text = s.save,
                                    state = if (isSaving) HisabButtonState.LOADING else HisabButtonState.IDLE,
                                    loadingText = s.savingLabel,
                                    onClick = {
                                        if (isSaving || justSaved) return@HisabProgressButton
                                        val minor = evaluatedMinor
                                        if (minor == null || minor <= 0L) {
                                            errorMsg = s.invalidAmount
                                            errorShakePulse++
                                            return@HisabProgressButton
                                        }
                                        if (accountId.isBlank()) {
                                            errorMsg = s.selectAccount
                                            return@HisabProgressButton
                                        }
                                        isSaving = true
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val repMinor = if (currency == state.prefs.defaultCurrency) {
                                            minor
                                        } else {
                                            MoneyMath.convertMinorUnits(minor, exchangeRate)
                                        }
                                        val rateDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(txTimestampMillis))
                                        val tx = TransactionEntity(
                                            id = initialTx?.id ?: "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                                            txType = txType,
                                            amountMinor = minor,
                                            originalCurrency = currency,
                                            reportingAmountMinor = repMinor,
                                            reportingCurrency = state.prefs.defaultCurrency,
                                            exchangeRate = if (currency == state.prefs.defaultCurrency) "1.00" else exchangeRate,
                                            exchangeRateDate = rateDate,
                                            categoryId = if (txType in listOf("TRANSFER", "CREDIT_CARD_PAYMENT")) null else categoryId,
                                            accountId = accountId,
                                            toAccountId = if (txType in listOf("TRANSFER", "CREDIT_CARD_PAYMENT")) toAccountId else null,
                                            txTimestampMillis = txTimestampMillis,
                                            description = description.trim(),
                                            merchant = merchant.trim(),
                                            notes = notes.trim(),
                                            attachmentUri = attachmentUri,
                                            createdAtMillis = initialTx?.createdAtMillis ?: System.currentTimeMillis(),
                                            updatedAtMillis = System.currentTimeMillis(),
                                        )
                                        isSaving = false
                                        justSaved = true
                                        onSave(tx)
                                    },
                                    testTag = "save_tx_button",
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = txTimestampMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val picked = datePickerState.selectedDateMillis
                    if (picked != null) {
                        val oldCal = Calendar.getInstance().apply { timeInMillis = txTimestampMillis }
                        val newCal = Calendar.getInstance().apply {
                            timeInMillis = picked
                            set(Calendar.HOUR_OF_DAY, oldCal.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, oldCal.get(Calendar.MINUTE))
                        }
                        txTimestampMillis = newCal.timeInMillis
                    }
                    showDatePicker = false
                }) {
                    HisabText(s.confirm, style = MaterialTheme.typography.labelLarge, color = extra.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    HisabText(s.cancel, style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
