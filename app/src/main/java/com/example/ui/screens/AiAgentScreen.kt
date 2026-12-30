package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CallEnd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.AiAgentUiState
import com.example.ai.AiChatMessage
import com.example.ai.AiChatMode
import com.example.ai.AiProviderId
import com.example.ai.AiToolCallBadge
import com.example.ai.PendingToolApproval
import com.example.ai.RealtimeCallStatus
import com.example.ai.ToolPermissionTier
import com.example.ai.ToolSafetyPolicy
import com.example.i18n.AiAgentStrings
import com.example.i18n.AppLanguage
import com.example.i18n.aiAgentStringsFor
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabHeroGlassCard
import com.example.ui.components.HisabIconActionButton
import com.example.ui.components.HisabPrimaryButton
import com.example.ui.components.HisabSecondaryButton
import com.example.ui.components.HisabText
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import com.example.ui.theme.LocalReducedMotion

/**
 * Single-page, one-click Hisab AI workspace combining:
 * - Instant Text Chat composer
 * - 1-Click Voice Chat (push-to-talk STT + TTS reply)
 * - 1-Click Real-Time Live Call (inline animated orb + Mute + End Call + live captions)
 * - Inline tool badges with 1-tap Undo, approval cards, encrypted key vault & audit log sheets
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAgentScreen(
    language: AppLanguage,
    aiState: AiAgentUiState,
    onBack: () -> Unit,
    onSetMode: (AiChatMode) -> Unit,
    onSendMessage: (String) -> Unit,
    onStopGeneration: () -> Unit,
    onToggleVoiceChat: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSetAutoSpeak: (Boolean) -> Unit,
    onStartRealtimeCall: () -> Unit,
    onStopRealtimeCall: () -> Unit,
    onToggleRealtimeMute: () -> Unit,
    onSendRealtimeText: (String) -> Unit,
    onResolveApproval: (String, Boolean) -> Unit,
    onUndoTool: (String) -> Unit,
    onNewThread: () -> Unit,
    onSelectThread: (String) -> Unit,
    onDeleteThread: (String) -> Unit,
    onSaveProvider: (AiProviderId, String?, String, String, String, String, Boolean) -> Unit,
    onSetActiveProvider: (AiProviderId) -> Unit,
    onRemoveKey: (AiProviderId) -> Unit,
    onSafetyPolicyChange: (ToolSafetyPolicy) -> Unit,
    onClearChatsAndLogs: () -> Unit,
    onClearError: () -> Unit,
) {
    BackHandler {
        if (aiState.realtimeStatus != RealtimeCallStatus.IDLE) {
            onStopRealtimeCall()
        }
        onBack()
    }

    val strings = remember(language) { aiAgentStringsFor(language) }
    val extra = LocalHisabExtraColors.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var showVaultSheet by remember { mutableStateOf(false) }
    var showAuditSheet by remember { mutableStateOf(false) }
    var showThreadsSheet by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf("") }
    var pendingMicAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val isLiveCallActive = aiState.realtimeStatus != RealtimeCallStatus.IDLE &&
        aiState.realtimeStatus != RealtimeCallStatus.ERROR

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            pendingMicAction?.invoke()
        }
        pendingMicAction = null
    }

    fun requireMicAndRun(action: () -> Unit) {
        val grantedNow = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        hasMicPermission = grantedNow
        if (grantedNow) {
            action()
        } else {
            pendingMicAction = action
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun triggerVoiceChat() {
        onSetMode(AiChatMode.VOICE)
        requireMicAndRun(onToggleVoiceChat)
    }

    fun triggerLiveCallToggle() {
        if (isLiveCallActive) {
            onStopRealtimeCall()
            onSetMode(AiChatMode.TEXT)
        } else {
            if (!aiState.isActiveProviderReady) {
                showVaultSheet = true
                return
            }
            onSetMode(AiChatMode.REALTIME)
            requireMicAndRun(onStartRealtimeCall)
        }
    }

    fun submitComposer() {
        val text = draftText.trim()
        if (text.isEmpty()) return
        if (isLiveCallActive) {
            onSendRealtimeText(text)
        } else {
            onSetMode(AiChatMode.TEXT)
            onSendMessage(text)
        }
        draftText = ""
    }

    LaunchedEffect(
        aiState.messages.size,
        aiState.streamingText.length,
        aiState.isGenerating,
        aiState.realtimeCaptions.size,
    ) {
        val total = aiState.messages.size +
            (if (aiState.isGenerating) 1 else 0) +
            aiState.realtimeCaptions.size
        if (total > 0) {
            runCatching { listState.animateScrollToItem(total - 1) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.background)
            .imePadding()
            .testTag("ai_agent_screen"),
    ) {
        // 1. Compact Top Bar: Back | Title + Provider Pill | Threads | Audit | Vault
        Surface(
            color = extra.glassSurface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        HisabIconActionButton(
                            icon = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            onClick = {
                                if (isLiveCallActive) onStopRealtimeCall()
                                onBack()
                            },
                            modifier = Modifier.testTag("ai_agent_back_button"),
                        )
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            HisabText(
                                text = strings.screenTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = extra.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                onClick = { showVaultSheet = true },
                                shape = RoundedCornerShape(99.dp),
                                color = if (aiState.isActiveProviderReady) extra.primarySoft else extra.warningSoft,
                                modifier = Modifier.testTag("ai_provider_pill"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (aiState.isActiveProviderReady) extra.income else extra.warning)
                                    )
                                    HisabText(
                                        text = "${aiState.activeProvider.shortBadge} · ${aiState.activeConfig.effectiveChatModel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HisabIconActionButton(
                            icon = Icons.Outlined.Forum,
                            contentDescription = strings.threadsTitle,
                            onClick = { showThreadsSheet = true },
                            modifier = Modifier.testTag("ai_threads_btn"),
                        )
                        HisabIconActionButton(
                            icon = Icons.Outlined.History,
                            contentDescription = strings.auditLogTitle,
                            onClick = { showAuditSheet = true },
                            modifier = Modifier.testTag("ai_audit_btn"),
                        )
                        HisabIconActionButton(
                            icon = Icons.Outlined.Key,
                            contentDescription = strings.vaultTitle,
                            onClick = { showVaultSheet = true },
                            modifier = Modifier.testTag("ai_vault_btn"),
                        )
                    }
                }
                HorizontalDivider(color = extra.glassBorder, thickness = 1.dp)
            }
        }

        // 2. Inline Real-Time Live Call Panel (expands smoothly on the SAME page when live)
        AnimatedVisibility(
            visible = isLiveCallActive,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            InlineLiveCallBanner(
                aiState = aiState,
                strings = strings,
                onToggleMute = onToggleRealtimeMute,
                onEndCall = { triggerLiveCallToggle() },
            )
        }

        // 3. Error Banner
        AnimatedVisibility(visible = !aiState.errorMessage.isNullOrBlank()) {
            Surface(
                color = extra.expenseSoft,
                border = BorderStroke(1.dp, extra.expense.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HisabSpacing.screenHorizontal, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HisabText(
                        text = aiState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onClearError, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.Close, null, tint = extra.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // 4. Inline Tool Security Approval Card (Approve / Deny)
        aiState.pendingApproval?.let { pending ->
            ToolApprovalCard(
                pending = pending,
                strings = strings,
                onApprove = { onResolveApproval(pending.approvalId, true) },
                onDeny = { onResolveApproval(pending.approvalId, false) },
                modifier = Modifier.padding(horizontal = HisabSpacing.screenHorizontal, vertical = 8.dp),
            )
        }

        // 5. Unified Conversation Feed (Text + Voice Notes + Live Call Captions + Hero Quick Actions)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("ai_chat_message_list"),
            contentPadding = PaddingValues(
                horizontal = HisabSpacing.screenHorizontal,
                vertical = 14.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!aiState.isActiveProviderReady) {
                item(key = "vault_setup_banner") {
                    HisabHeroGlassCard(contentPadding = 18.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.Key, null, tint = extra.primary, modifier = Modifier.size(22.dp))
                            HisabText(strings.providerNotConfiguredTitle, style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                        }
                        Spacer(Modifier.height(8.dp))
                        HisabText(strings.providerNotConfiguredBody, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                        Spacer(Modifier.height(14.dp))
                        HisabPrimaryButton(
                            text = strings.configureProviderCta,
                            icon = Icons.Outlined.Key,
                            onClick = { showVaultSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_configure_key_cta"),
                        )
                    }
                }
            }

            if (aiState.messages.isEmpty() && !aiState.isGenerating && aiState.realtimeCaptions.isEmpty()) {
                item(key = "empty_one_click_hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(extra.primary.copy(alpha = 0.28f), extra.secondary.copy(alpha = 0.28f))
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, null, tint = extra.primary, modifier = Modifier.size(28.dp))
                        }
                        HisabText(
                            text = strings.emptyHeroTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = extra.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                        HisabText(
                            text = strings.emptyHeroSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                            textAlign = TextAlign.Center,
                        )

                        // One-click action chips directly inside the page
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OneClickActionPill(
                                label = strings.modeVoice,
                                icon = Icons.Outlined.Mic,
                                accent = extra.primary,
                                onClick = { triggerVoiceChat() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_quick_action_voice"),
                            )
                            OneClickActionPill(
                                label = strings.modeRealtime,
                                icon = Icons.Outlined.GraphicEq,
                                accent = extra.income,
                                onClick = { triggerLiveCallToggle() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_quick_action_live"),
                            )
                            OneClickActionPill(
                                label = strings.threadsTitle.substringBefore(" "),
                                icon = Icons.Outlined.Key,
                                accent = extra.warning,
                                onClick = { showVaultSheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_quick_action_keys"),
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                strings.quickPrompt1,
                                strings.quickPrompt2,
                                strings.quickPrompt3,
                                strings.quickPrompt4,
                            ).forEach { prompt ->
                                Surface(
                                    onClick = {
                                        onSetMode(AiChatMode.TEXT)
                                        onSendMessage(prompt)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = extra.surface,
                                    border = BorderStroke(1.dp, extra.border),
                                ) {
                                    HisabText(
                                        text = prompt,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extra.textPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(aiState.messages, key = { it.id }) { msg ->
                ChatMessageBubble(
                    message = msg,
                    strings = strings,
                    onUndoTool = onUndoTool,
                )
            }

            if (isLiveCallActive && aiState.realtimeCaptions.isNotEmpty()) {
                items(aiState.realtimeCaptions, key = { it.id }) { cap ->
                    if (cap.toolBadge != null) {
                        ToolCallBadgePill(badge = cap.toolBadge, strings = strings, onUndo = onUndoTool)
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (cap.isUser) extra.primarySoft else extra.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            HisabText(
                                text = (if (cap.isUser) "You: " else "Hisab AI: ") + cap.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            if (aiState.isGenerating) {
                item(key = "streaming_bubble") {
                    HisabCard(glass = true, contentPadding = 14.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = extra.primary,
                            )
                            val statusLabel = aiState.activeToolStatus?.let { "${strings.runningToolPrefix} $it" }
                                ?: strings.thinkingStatus
                            HisabText(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (aiState.streamingText.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            HisabText(
                                text = aiState.streamingText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textPrimary,
                            )
                        }
                    }
                }
            }
        }

        // 6. Unified One-Click Bottom Composer Dock
        //    [ Mic (Voice Chat) ] [ Input field ] [ Send / Stop ] [ Live Call ]
        Surface(
            color = extra.glassSurface,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column {
                HorizontalDivider(color = extra.glassBorder, thickness = 1.dp)

                // Slim contextual strip when listening or speaking aloud
                AnimatedVisibility(visible = aiState.voiceChatListening || aiState.voiceChatSpeaking) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (aiState.voiceChatListening) extra.expenseSoft else extra.primarySoft)
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = if (aiState.voiceChatListening) Icons.Outlined.Mic else Icons.Outlined.VolumeUp,
                                contentDescription = null,
                                tint = if (aiState.voiceChatListening) extra.expense else extra.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            HisabText(
                                text = when {
                                    aiState.voiceChatListening -> aiState.voiceChatPartialTranscript.ifBlank { strings.listeningNow }
                                    else -> strings.liveStatusSpeaking
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (aiState.voiceChatSpeaking) {
                            TextButton(onClick = onStopSpeaking) {
                                HisabText(strings.stopSpeaking, color = extra.expense, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Slim 1-click Auto-Speak toggle row right under/inside composer only when desired? Keep dock tight:
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // 1-Click Voice Chat (Push-to-talk)
                    IconButton(
                        onClick = { triggerVoiceChat() },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (aiState.voiceChatListening) extra.expense else extra.primarySoft)
                            .testTag("ai_voice_ptt_btn"),
                    ) {
                        Icon(
                            imageVector = if (aiState.voiceChatListening) Icons.Outlined.Stop else Icons.Outlined.Mic,
                            contentDescription = strings.tapToSpeak,
                            tint = if (aiState.voiceChatListening) Color.White else extra.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    // Text Chat / Mid-Call Text Input
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = {
                            HisabText(
                                text = when {
                                    isLiveCallActive -> strings.liveTextFallbackHint
                                    aiState.voiceChatListening -> strings.listeningNow
                                    else -> strings.inputPlaceholder
                                },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input"),
                    )

                    // 1-Click Send or Stop Generation
                    if (aiState.isGenerating && !isLiveCallActive) {
                        IconButton(
                            onClick = onStopGeneration,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(extra.expense)
                                .testTag("ai_stop_btn"),
                        ) {
                            Icon(Icons.Outlined.Stop, strings.stopAction, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    } else if (draftText.isNotBlank()) {
                        IconButton(
                            onClick = { submitComposer() },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(extra.primary)
                                .testTag("ai_chat_send_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                contentDescription = strings.sendAction,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    // 1-Click Real-Time Live Call Toggle (always accessible on this page!)
                    IconButton(
                        onClick = { triggerLiveCallToggle() },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (isLiveCallActive) extra.expense else extra.incomeSoft)
                            .testTag("ai_realtime_call_btn"),
                    ) {
                        Icon(
                            imageVector = if (isLiveCallActive) Icons.Outlined.CallEnd else Icons.Outlined.GraphicEq,
                            contentDescription = if (isLiveCallActive) strings.endLiveCall else strings.startLiveCall,
                            tint = if (isLiveCallActive) Color.White else extra.income,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    // 1-Click Auto-Speak Toggle (compact icon when input is empty)
                    if (draftText.isBlank() && !isLiveCallActive) {
                        IconButton(
                            onClick = { onSetAutoSpeak(!aiState.voiceChatAutoSpeak) },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (aiState.voiceChatAutoSpeak) extra.surface else Color.Transparent)
                                .testTag("ai_auto_speak_toggle"),
                        ) {
                            Icon(
                                imageVector = if (aiState.voiceChatAutoSpeak) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                contentDescription = strings.autoSpeakLabel,
                                tint = if (aiState.voiceChatAutoSpeak) extra.primary else extra.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showVaultSheet) {
        AiVaultSettingsSheet(
            aiState = aiState,
            strings = strings,
            onDismiss = { showVaultSheet = false },
            onSaveProvider = onSaveProvider,
            onSetActiveProvider = onSetActiveProvider,
            onRemoveKey = onRemoveKey,
            onSafetyPolicyChange = onSafetyPolicyChange,
            onOpenAuditLog = {
                showVaultSheet = false
                showAuditSheet = true
            },
            onClearChatsAndLogs = onClearChatsAndLogs,
        )
    }

    if (showAuditSheet) {
        AiAuditLogSheet(
            logs = aiState.auditLogs,
            strings = strings,
            onUndoTool = onUndoTool,
            onDismiss = { showAuditSheet = false },
        )
    }

    if (showThreadsSheet) {
        AiThreadsSheet(
            threads = aiState.threads,
            activeThreadId = aiState.activeThreadId,
            strings = strings,
            onNewThread = onNewThread,
            onSelectThread = onSelectThread,
            onDeleteThread = onDeleteThread,
            onDismiss = { showThreadsSheet = false },
        )
    }
}

@Composable
private fun OneClickActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.defaultMinSize(minHeight = 52.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            HisabText(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun InlineLiveCallBanner(
    aiState: AiAgentUiState,
    strings: AiAgentStrings,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val reduced = LocalReducedMotion.current

    val statusText = when (aiState.realtimeStatus) {
        RealtimeCallStatus.CONNECTING -> strings.liveStatusConnecting
        RealtimeCallStatus.LISTENING -> strings.liveStatusListening
        RealtimeCallStatus.THINKING -> strings.liveStatusThinking
        RealtimeCallStatus.RUNNING_TOOL -> "${strings.runningToolPrefix} ${aiState.realtimeActiveToolName.orEmpty()}"
        RealtimeCallStatus.SPEAKING -> strings.liveStatusSpeaking
        RealtimeCallStatus.AWAITING_APPROVAL -> strings.liveStatusAwaitingApproval
        RealtimeCallStatus.IDLE, RealtimeCallStatus.ERROR -> strings.liveStatusIdle
    }

    val orbColor = when (aiState.realtimeStatus) {
        RealtimeCallStatus.LISTENING -> extra.income
        RealtimeCallStatus.SPEAKING -> extra.primary
        RealtimeCallStatus.THINKING, RealtimeCallStatus.RUNNING_TOOL, RealtimeCallStatus.CONNECTING -> extra.warning
        RealtimeCallStatus.AWAITING_APPROVAL, RealtimeCallStatus.ERROR -> extra.expense
        RealtimeCallStatus.IDLE -> extra.secondary
    }

    val breathe = if (reduced) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "inline_live_orb")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "inline_orb_breathe",
        )
        p
    }
    val smoothAmp by animateFloatAsState(targetValue = aiState.voiceAmplitude, label = "inline_orb_amp")

    Surface(
        color = orbColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, orbColor.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HisabSpacing.screenHorizontal, vertical = 8.dp)
            .testTag("ai_inline_live_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Compact animated audio-reactive orb
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_realtime_orb"),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseR = size.minDimension * 0.34f
                    val outerScale = 1.0f + 0.12f * breathe + 0.30f * smoothAmp
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orbColor.copy(alpha = 0.38f), Color.Transparent),
                            center = center,
                            radius = baseR * 1.45f * outerScale,
                        ),
                        radius = baseR * 1.45f * outerScale,
                        center = center,
                    )
                    drawCircle(
                        color = orbColor,
                        radius = baseR * (0.85f + 0.10f * smoothAmp),
                        center = center,
                    )
                }
                Icon(
                    imageVector = if (aiState.realtimeMuted) Icons.Outlined.MicOff else Icons.Outlined.GraphicEq,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                HisabText(
                    text = statusText,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                HisabText(
                    text = aiState.realtimeTransportLabel.ifBlank {
                        if (aiState.activeProvider.supportsNativeRealtimeAudio) strings.liveNativeBadge else strings.liveLoopBadge
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (aiState.realtimeMuted) extra.warningSoft else extra.surface)
                    .testTag("ai_realtime_mute_btn"),
            ) {
                Icon(
                    imageVector = if (aiState.realtimeMuted) Icons.Outlined.MicOff else Icons.Outlined.Mic,
                    contentDescription = if (aiState.realtimeMuted) strings.unmuteMic else strings.muteMic,
                    tint = if (aiState.realtimeMuted) extra.warning else extra.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            IconButton(
                onClick = onEndCall,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(extra.expense),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CallEnd,
                    contentDescription = strings.endLiveCall,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: AiChatMessage,
    strings: AiAgentStrings,
    onUndoTool: (String) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val isUser = message.role == "USER"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!isUser && message.toolBadges.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(0.94f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                message.toolBadges.forEach { badge ->
                    ToolCallBadgePill(badge = badge, strings = strings, onUndo = onUndoTool)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp,
            ),
            color = if (isUser) extra.primary else extra.surface,
            border = if (isUser) null else BorderStroke(1.dp, extra.border),
            modifier = Modifier.fillMaxWidth(0.90f),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (message.modality != "TEXT") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(bottom = 4.dp),
                    ) {
                        Icon(
                            imageVector = if (message.modality == "REALTIME_AUDIO") Icons.Outlined.GraphicEq else Icons.Outlined.Mic,
                            contentDescription = null,
                            tint = if (isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else extra.primary,
                            modifier = Modifier.size(13.dp),
                        )
                        HisabText(
                            text = if (message.modality == "REALTIME_AUDIO") strings.modeRealtime else strings.modeVoice,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else extra.textSecondary,
                        )
                    }
                }
                HisabText(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) MaterialTheme.colorScheme.onPrimary else extra.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun ToolCallBadgePill(
    badge: AiToolCallBadge,
    strings: AiAgentStrings,
    onUndo: (String) -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val accent = when (badge.tier) {
        ToolPermissionTier.READ -> extra.primary
        ToolPermissionTier.WRITE -> extra.income
        ToolPermissionTier.DESTRUCTIVE -> extra.expense
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Security, null, tint = accent, modifier = Modifier.size(13.dp))
                    HisabText(
                        text = badge.toolName,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
                HisabText(
                    text = badge.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (badge.canUndo && badge.auditId.isNotBlank()) {
                Surface(
                    onClick = { onUndo(badge.auditId) },
                    shape = RoundedCornerShape(8.dp),
                    color = extra.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.testTag("ai_undo_tool_btn"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Outlined.Undo, null, tint = extra.primary, modifier = Modifier.size(13.dp))
                        HisabText(strings.undoToolAction, style = MaterialTheme.typography.labelSmall, color = extra.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolApprovalCard(
    pending: PendingToolApproval,
    strings: AiAgentStrings,
    onApprove: () -> Unit,
    onDeny: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalHisabExtraColors.current
    val isDestructive = pending.tier == ToolPermissionTier.DESTRUCTIVE
    val accent = if (isDestructive) extra.expense else extra.warning
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_tool_approval_card"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HisabText(
                    text = strings.approvalRequiredTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accent.copy(alpha = 0.22f),
                ) {
                    HisabText(
                        text = if (isDestructive) strings.approvalDestructiveTag else strings.approvalWriteTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            HisabText(
                text = "${pending.toolName}: ${pending.humanSummary}",
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textPrimary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HisabSecondaryButton(
                    text = strings.denyAction,
                    onClick = onDeny,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_deny_tool_btn"),
                )
                HisabPrimaryButton(
                    text = strings.approveAction,
                    onClick = onApprove,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_approve_tool_btn"),
                )
            }
        }
    }
}
