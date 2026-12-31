package com.zakiahasan.hisab.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.aiAgentStringsFor
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.ai.AiChatMessage
import com.zakiahasan.hisab.ui.ai.AiRole
import com.zakiahasan.hisab.ui.ai.HisabVoiceController
import com.zakiahasan.hisab.ui.ai.VoiceState
import com.zakiahasan.hisab.ui.components.HisabText
import com.zakiahasan.hisab.ui.components.PremiumCard
import com.zakiahasan.hisab.ui.theme.HisabSpacing
import com.zakiahasan.hisab.ui.theme.LocalHisabExtraColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HisabAiAgentScreen(
    state: HisabUiState,
    initialVoiceMode: Boolean = false,
    onBack: () -> Unit,
    onSendMessage: (text: String, fromVoice: Boolean) -> Unit,
    onRetryMessage: (messageId: String) -> Unit,
    onConfirmAction: (messageId: String) -> Unit,
    onCancelAction: (messageId: String) -> Unit,
    onUndoAction: (messageId: String) -> Unit,
    onClearConversation: () -> Unit,
    onOpenManualEntry: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val extra = LocalHisabExtraColors.current
    val lang = state.prefs.language
    val aiStrings = remember(lang) { aiAgentStringsFor(lang) }
    val session = state.aiAgentState

    var draftText by remember { mutableStateOf("") }
    var voicePanelOpen by remember { mutableStateOf(initialVoiceMode) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var lastSpokenMsgId by remember {
        mutableStateOf(session.messages.lastOrNull { it.role == AiRole.ASSISTANT }?.id)
    }

    val voiceController = remember(context) {
        HisabVoiceController(
            context = context,
            onFinalTranscript = { transcript ->
                if (transcript.isNotBlank()) {
                    onSendMessage(transcript, true)
                }
            },
        )
    }
    val voiceState by voiceController.state.collectAsState()

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(voiceController, lifecycleOwner, context) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                    hasMicPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                }
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE,
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> {
                    voiceController.cancelListening()
                    voiceController.stopSpeaking()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            voiceController.release()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPermission = granted
        if (granted && voicePanelOpen) {
            voiceController.startListening(lang, aiStrings)
        } else if (!granted) {
            voiceController.markError(aiStrings.voicePermissionBody)
        }
    }

    val systemVoiceFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = matches?.firstOrNull()?.trim().orEmpty()
            if (text.isNotEmpty()) {
                onSendMessage(text, true)
            }
        }
    }

    fun startVoiceCapture() {
        voicePanelOpen = true
        if (!hasMicPermission) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        voiceController.startListening(lang, aiStrings)
    }

    fun launchSystemRecognizer() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (lang == AppLanguage.BN) "bn-BD" else "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, aiStrings.voiceTapToSpeak)
        }
        runCatching { systemVoiceFallbackLauncher.launch(intent) }
    }

    // Start listening automatically when launched directly via the Home "Speak" button
    LaunchedEffect(initialVoiceMode) {
        if (initialVoiceMode) {
            startVoiceCapture()
        }
    }

    // Mirror AI processing & speak fresh replies when Voice Mode is active
    LaunchedEffect(session.isProcessing) {
        if (session.isProcessing && voicePanelOpen) {
            voiceController.markProcessing()
        } else if (!session.isProcessing && voiceState.state == VoiceState.PROCESSING) {
            voiceController.markIdle()
        }
    }

    LaunchedEffect(session.messages.lastOrNull()?.id, voicePanelOpen) {
        val latest = session.messages.lastOrNull() ?: return@LaunchedEffect
        if (voicePanelOpen && latest.role == AiRole.ASSISTANT && latest.id != lastSpokenMsgId) {
            lastSpokenMsgId = latest.id
            voiceController.speak(latest.text, lang)
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(session.messages.size, session.isProcessing) {
        if (session.messages.isNotEmpty()) {
            listState.animateScrollToItem(session.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .imePadding()
            .testTag("hisab_ai_screen"),
    ) {
        // Top Header
        Surface(
            color = extra.surface,
            border = BorderStroke(1.dp, extra.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("ai_back_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = aiStrings.backLabel,
                        tint = extra.textPrimary,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(extra.primarySoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = extra.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(
                        text = aiStrings.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    HisabText(
                        text = aiStrings.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = {
                        if (voicePanelOpen) {
                            voiceController.cancelListening()
                            voiceController.stopSpeaking()
                            voicePanelOpen = false
                        } else {
                            startVoiceCapture()
                        }
                    },
                    modifier = Modifier.testTag("ai_voice_mode_toggle"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = aiStrings.voiceModeTitle,
                        tint = if (voicePanelOpen) extra.primary else extra.textSecondary,
                    )
                }
                if (session.messages.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            voiceController.stopSpeaking()
                            onClearConversation()
                        },
                        modifier = Modifier.testTag("ai_clear_chat_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = aiStrings.clearChatLabel,
                            tint = extra.textSecondary,
                        )
                    }
                }
            }
        }

        // Scrollable conversation / empty state
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .testTag("ai_chat_list"),
                contentPadding = PaddingValues(
                    horizontal = HisabSpacing.screenHorizontal,
                    vertical = 14.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (session.messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(extra.primarySoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = aiStrings.title,
                                    tint = extra.primary,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                            HisabText(
                                text = aiStrings.emptyTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = extra.textPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                            HisabText(
                                text = aiStrings.emptySubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(4.dp))
                            HisabText(
                                text = aiStrings.quickPromptsHeader,
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textSecondary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                aiStrings.quickPrompts.forEachIndexed { idx, prompt ->
                                    Surface(
                                        onClick = {
                                            if (!session.isProcessing) onSendMessage(prompt, false)
                                        },
                                        enabled = !session.isProcessing,
                                        shape = RoundedCornerShape(14.dp),
                                        color = extra.surface,
                                        border = BorderStroke(1.dp, extra.border),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("ai_prompt_chip_$idx"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.CenterStart,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        ) {
                                            HisabText(
                                                text = prompt,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = extra.textPrimary,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            HisabText(
                                text = aiStrings.privacyNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    items(session.messages, key = { it.id }) { msg ->
                        AiMessageBubble(
                            msg = msg,
                            strings = aiStrings,
                            useBanglaDigits = state.prefs.useBanglaDigits,
                            retryEnabled = !session.isProcessing,
                            onRetry = { onRetryMessage(msg.id) },
                            onConfirm = { onConfirmAction(msg.id) },
                            onCancel = { onCancelAction(msg.id) },
                            onUndo = { onUndoAction(msg.id) },
                            onOpenManual = onOpenManualEntry,
                        )
                    }
                }

                if (session.isProcessing) {
                    item {
                        PremiumCard(
                            contentPadding = 14.dp,
                            cornerRadius = 18.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_thinking_indicator"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = extra.primary,
                                )
                                HisabText(
                                    text = aiStrings.thinkingStatus,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Voice Mode Overlay Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HisabSpacing.screenHorizontal, vertical = 6.dp),
        ) {
            AiVoiceModePanel(
                visible = voicePanelOpen,
                voice = voiceState,
                strings = aiStrings,
                hasMicPermission = hasMicPermission,
                onRequestPermission = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                onStartListening = { voiceController.startListening(lang, aiStrings) },
                onStopListening = { voiceController.stopListening() },
                onToggleMute = { voiceController.toggleMute() },
                onLaunchSystemFallback = { launchSystemRecognizer() },
                onEndVoice = {
                    voiceController.cancelListening()
                    voiceController.stopSpeaking()
                    voicePanelOpen = false
                },
            )
        }

        // Bottom Composer + Manual Fallback Shortcut
        Surface(
            color = extra.surface,
            border = BorderStroke(1.dp, extra.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = {
                            HisabText(
                                text = aiStrings.inputPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = extra.primary,
                            unfocusedBorderColor = extra.border,
                            focusedContainerColor = extra.subtleSurface,
                            unfocusedContainerColor = extra.subtleSurface,
                            focusedTextColor = extra.textPrimary,
                            unfocusedTextColor = extra.textPrimary,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (draftText.isNotBlank() && !session.isProcessing) {
                                    onSendMessage(draftText, false)
                                    draftText = ""
                                }
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_input_field"),
                    )

                    Surface(
                        onClick = {
                            if (voiceState.state == VoiceState.LISTENING) {
                                voiceController.stopListening()
                            } else {
                                startVoiceCapture()
                            }
                        },
                        shape = CircleShape,
                        color = if (voiceState.state == VoiceState.LISTENING) extra.expenseSoft else extra.primarySoft,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_composer_mic_btn"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Mic,
                                contentDescription = if (voiceState.state == VoiceState.LISTENING) aiStrings.voiceTapToStop else aiStrings.speakButton,
                                tint = if (voiceState.state == VoiceState.LISTENING) extra.expense else extra.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    val canSend = draftText.isNotBlank() && !session.isProcessing
                    Surface(
                        onClick = {
                            if (canSend) {
                                onSendMessage(draftText, false)
                                draftText = ""
                            }
                        },
                        enabled = canSend,
                        shape = CircleShape,
                        color = if (canSend) extra.primary else extra.subtleSurface,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_send_btn"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                contentDescription = aiStrings.sendLabel,
                                tint = if (canSend) Color.White else extra.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onOpenManualEntry,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ai_open_manual_entry_btn"),
                    ) {
                        HisabText(
                            text = aiStrings.manualEntryShortcut,
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiMessageBubble(
    msg: AiChatMessage,
    strings: com.zakiahasan.hisab.i18n.AiAgentStrings,
    useBanglaDigits: Boolean,
    retryEnabled: Boolean,
    onRetry: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onUndo: () -> Unit,
    onOpenManual: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    when (msg.role) {
        AiRole.USER -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 6.dp),
                    color = extra.primary,
                    modifier = Modifier.widthIn(max = 300.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (msg.fromVoice) {
                            Icon(
                                imageVector = Icons.Outlined.Mic,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        HisabText(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        AiRole.ASSISTANT -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PremiumCard(
                    contentPadding = 14.dp,
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (msg.isFactGrounded || msg.isSuggestion || msg.needsClarification) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (msg.isFactGrounded) {
                                    AiBadgePill(strings.factBadge, extra.income, extra.incomeSoft)
                                }
                                if (msg.isSuggestion) {
                                    AiBadgePill(strings.suggestionBadge, extra.warning, extra.warningSoft)
                                }
                                if (msg.needsClarification) {
                                    AiBadgePill(strings.needsClarificationBadge, extra.primary, extra.primarySoft)
                                }
                            }
                        }

                        HisabText(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textPrimary,
                        )

                        AiHighlightsBlock(strings.highlightsTitle, msg.highlights)
                        AiCategorySummaryBlock(strings.categoryBreakdownTitle, msg.categorySummary)

                        if (!msg.modelUsed.isNullOrBlank()) {
                            HisabText(
                                text = "${strings.modelAttributionPrefix}: ${msg.modelUsed}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                        }
                    }
                }

                msg.pendingAction?.let { card ->
                    AiActionConfirmationCard(
                        messageId = msg.id,
                        card = card,
                        strings = strings,
                        useBanglaDigits = useBanglaDigits,
                        onConfirm = onConfirm,
                        onCancel = onCancel,
                        onUndo = onUndo,
                        onOpenManual = onOpenManual,
                    )
                }
            }
        }

        AiRole.ERROR -> {
            PremiumCard(
                contentPadding = 14.dp,
                cornerRadius = 18.dp,
                borderColor = extra.expense.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_error_card_${msg.id}"),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = extra.expense,
                            modifier = Modifier.size(18.dp),
                        )
                        HisabText(
                            text = msg.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.expense,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (!msg.retryQuery.isNullOrBlank()) {
                        TextButton(
                            onClick = onRetry,
                            enabled = retryEnabled,
                            modifier = Modifier
                                .align(Alignment.End)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ai_retry_btn_${msg.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = strings.retryLabel,
                                tint = if (retryEnabled) extra.primary else extra.textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            HisabText(
                                text = strings.retryLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (retryEnabled) extra.primary else extra.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
