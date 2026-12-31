package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiAgentUiState
import com.example.ai.AiChatMode
import com.example.ai.AiChatThread
import com.example.ai.AiProviderId
import com.example.ai.AiToolAuditRecord
import com.example.ai.ToolPermissionTier
import com.example.ai.ToolSafetyPolicy
import com.example.ai.security.ApiKeySecurity
import com.example.i18n.AiAgentStrings
import com.example.ui.components.HisabCard
import com.example.ui.components.HisabDestructiveButton
import com.example.ui.components.HisabPrimaryButton
import com.example.ui.components.HisabSecondaryButton
import com.example.ui.components.HisabText
import com.example.ui.theme.HisabSpacing
import com.example.ui.theme.LocalHisabExtraColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiVaultSettingsSheet(
    aiState: AiAgentUiState,
    strings: AiAgentStrings,
    onDismiss: () -> Unit,
    onSaveProvider: (
        provider: AiProviderId,
        rawApiKey: String?,
        chatModel: String,
        realtimeModel: String,
        voiceName: String,
        baseUrlOverride: String,
        makeActive: Boolean,
    ) -> Unit,
    onSetActiveProvider: (AiProviderId) -> Unit,
    onRemoveKey: (AiProviderId) -> Unit,
    onSafetyPolicyChange: (ToolSafetyPolicy) -> Unit,
    onOpenAuditLog: () -> Unit,
    onClearChatsAndLogs: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedProvider by remember { mutableStateOf(aiState.activeProvider) }
    val selectedCfg = remember(selectedProvider, aiState.providerConfigs) {
        aiState.providerConfigs.firstOrNull { it.provider == selectedProvider }
            ?: aiState.activeConfig
    }

    var apiKeyInput by remember(selectedProvider) { mutableStateOf("") }
    var showApiKey by remember(selectedProvider) { mutableStateOf(false) }
    var chatModelInput by remember(selectedProvider, selectedCfg.effectiveChatModel) {
        mutableStateOf(selectedCfg.effectiveChatModel)
    }
    var realtimeModelInput by remember(selectedProvider, selectedCfg.effectiveRealtimeModel) {
        mutableStateOf(selectedCfg.effectiveRealtimeModel)
    }
    var voiceInput by remember(selectedProvider, selectedCfg.effectiveVoice) {
        mutableStateOf(selectedCfg.effectiveVoice)
    }
    var customUrlInput by remember(selectedProvider, selectedCfg.baseUrlOverride) {
        mutableStateOf(selectedCfg.baseUrlOverride)
    }
    var urlError by remember(selectedProvider) { mutableStateOf<String?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (extra.isDark) extra.elevated else extra.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = HisabSpacing.screenHorizontal)
                .padding(bottom = 28.dp)
                .testTag("ai_vault_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(extra.primarySoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Lock, null, tint = extra.primary, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    HisabText(strings.vaultTitle, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary)
                    HisabText(strings.vaultSubtitle, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                }
            }

            // Security Guarantee Pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = extra.incomeSoft,
                border = BorderStroke(1.dp, extra.income.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Outlined.Shield, null, tint = extra.income, modifier = Modifier.size(16.dp))
                    HisabText(
                        text = strings.vaultSecurityBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // Provider Switcher Cards (Gemini, ChatGPT, OpenRouter)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AiProviderId.entries.forEach { provider ->
                    val cfg = aiState.providerConfigs.firstOrNull { it.provider == provider }
                    val isSelected = selectedProvider == provider
                    val isActive = aiState.activeProvider == provider
                    Surface(
                        onClick = { selectedProvider = provider },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) extra.primarySoft else extra.surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) extra.primary else extra.border,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 68.dp)
                            .testTag("ai_vault_provider_${provider.id.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                HisabText(
                                    text = provider.shortBadge,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) extra.primary else extra.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(extra.income)
                                    )
                                }
                            }
                            HisabText(
                                text = if (cfg?.isConfigured == true) strings.encryptedSavedBadge else strings.notConfiguredBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cfg?.isConfigured == true) extra.income else extra.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Selected Provider Configuration Card
            HisabCard(elevated = true, contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        HisabText(
                            text = selectedProvider.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.textPrimary,
                        )
                        if (selectedCfg.isConfigured) {
                            HisabText(
                                text = "${strings.encryptedSavedBadge} · ${selectedCfg.keyPreview}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.income,
                            )
                        }
                    }
                    if (aiState.activeProvider != selectedProvider) {
                        TextButton(
                            onClick = { onSetActiveProvider(selectedProvider) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) {
                            HisabText(strings.setActiveAction, color = extra.primary, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = extra.incomeSoft,
                        ) {
                            HisabText(
                                text = strings.activeBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.income,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    label = { HisabText(strings.apiKeyLabel) },
                    placeholder = {
                        HisabText(
                            if (selectedCfg.isConfigured) "${selectedCfg.keyPreview} (leave blank to keep)"
                            else strings.apiKeyHint,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    singleLine = true,
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Outlined.Key, null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_vault_key_input"),
                )

                Spacer(Modifier.height(12.dp))
                HisabText(strings.chatModelLabel, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    selectedProvider.presetChatModels.forEach { preset ->
                        FilterChip(
                            selected = chatModelInput == preset,
                            onClick = { chatModelInput = preset },
                            label = { HisabText(preset, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = chatModelInput,
                    onValueChange = { chatModelInput = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (selectedProvider.supportsNativeRealtimeAudio) {
                    Spacer(Modifier.height(12.dp))
                    HisabText(strings.realtimeModelLabel, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        selectedProvider.presetRealtimeModels.forEach { rt ->
                            FilterChip(
                                selected = realtimeModelInput == rt,
                                onClick = { realtimeModelInput = rt },
                                label = { HisabText(rt, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    HisabText(strings.voiceLabel, style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        selectedProvider.presetVoices.forEach { v ->
                            FilterChip(
                                selected = voiceInput == v,
                                onClick = { voiceInput = v },
                                label = { HisabText(v, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = customUrlInput,
                    onValueChange = {
                        customUrlInput = it
                        urlError = null
                    },
                    label = { HisabText(strings.customBaseUrlLabel) },
                    placeholder = { HisabText(selectedProvider.defaultBaseUrl, style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    isError = urlError != null,
                    supportingText = urlError?.let { err -> { HisabText(err, color = extra.expense, style = MaterialTheme.typography.labelSmall) } },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HisabPrimaryButton(
                        text = strings.saveKeyAction,
                        onClick = {
                            if (!ApiKeySecurity.isSafeHttpsBaseUrl(customUrlInput)) {
                                urlError = strings.invalidUrlError
                                return@HisabPrimaryButton
                            }
                            onSaveProvider(
                                selectedProvider,
                                apiKeyInput.takeIf { it.isNotBlank() },
                                chatModelInput,
                                realtimeModelInput,
                                voiceInput,
                                customUrlInput,
                                true,
                            )
                            apiKeyInput = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_vault_save_btn"),
                    )
                    if (selectedCfg.isConfigured) {
                        HisabSecondaryButton(
                            text = strings.removeKeyAction,
                            onClick = { onRemoveKey(selectedProvider) },
                        )
                    }
                }
            }

            // Agent Tool Safety Policy Card
            HisabCard(contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Security, null, tint = extra.primary, modifier = Modifier.size(18.dp))
                    HisabText(strings.safetyPolicyTitle, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                }
                Spacer(Modifier.height(8.dp))
                listOf(
                    Triple(ToolSafetyPolicy.TIERED_SAFETY, strings.policyTieredTitle, strings.policyTieredDesc),
                    Triple(ToolSafetyPolicy.CONFIRM_ALL_WRITES, strings.policyConfirmAllTitle, strings.policyConfirmAllDesc),
                    Triple(ToolSafetyPolicy.FULL_AUTO, strings.policyFullAutoTitle, strings.policyFullAutoDesc),
                ).forEach { (policy, title, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSafetyPolicyChange(policy) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        RadioButton(
                            selected = aiState.safetyPolicy == policy,
                            onClick = { onSafetyPolicyChange(policy) },
                        )
                        Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
                            HisabText(title, style = MaterialTheme.typography.labelLarge, color = extra.textPrimary)
                            HisabText(desc, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                        }
                    }
                }
            }

            // Audit Log & Clear Data Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HisabSecondaryButton(
                    text = strings.auditLogTitle,
                    icon = Icons.Outlined.History,
                    onClick = onOpenAuditLog,
                    modifier = Modifier.weight(1f),
                )
                HisabDestructiveButton(
                    text = strings.clearAiDataAction,
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = extra.elevated,
            title = { HisabText(strings.clearAiDataAction, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary) },
            text = { HisabText(strings.clearAiDataConfirm, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearChatsAndLogs()
                    },
                ) {
                    HisabText(strings.clearAiDataAction, color = extra.expense, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    HisabText(strings.closeLabel, color = extra.textSecondary)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAuditLogSheet(
    logs: List<AiToolAuditRecord>,
    strings: AiAgentStrings,
    onUndoTool: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val timeFmt = remember { SimpleDateFormat("dd MMM · HH:mm:ss", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (extra.isDark) extra.elevated else extra.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HisabSpacing.screenHorizontal)
                .padding(bottom = 24.dp)
                .testTag("ai_audit_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HisabText(strings.auditLogTitle, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary)
            HisabText(strings.auditLogSubtitle, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)

            if (logs.isEmpty()) {
                HisabCard(contentPadding = 18.dp) {
                    HisabText(strings.noAuditLogs, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(logs, key = { it.id }) { log ->
                        val tierColor = when (log.tier) {
                            ToolPermissionTier.READ -> extra.primary
                            ToolPermissionTier.WRITE -> extra.warning
                            ToolPermissionTier.DESTRUCTIVE -> extra.expense
                        }
                        HisabCard(contentPadding = 12.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = tierColor.copy(alpha = 0.16f),
                                    ) {
                                        HisabText(
                                            text = log.tier.key,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tierColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    HisabText(
                                        text = log.toolName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = extra.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                HisabText(
                                    text = log.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (log.status in setOf("EXECUTED", "APPROVED")) extra.income else extra.textSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            HisabText(
                                text = "${log.provider.shortBadge} · ${timeFmt.format(Date(log.createdAtMillis))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                            if (log.argsJson.isNotBlank() && log.argsJson != "{}") {
                                Spacer(Modifier.height(4.dp))
                                HisabText(
                                    text = log.argsJson.take(160),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (log.canUndo) {
                                Spacer(Modifier.height(6.dp))
                                TextButton(
                                    onClick = { onUndoTool(log.id) },
                                    modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                ) {
                                    Icon(Icons.Outlined.Undo, null, tint = extra.primary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    HisabText(strings.undoToolAction, color = extra.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiThreadsSheet(
    threads: List<AiChatThread>,
    activeThreadId: String?,
    strings: AiAgentStrings,
    onNewThread: () -> Unit,
    onSelectThread: (String) -> Unit,
    onDeleteThread: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val extra = LocalHisabExtraColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFmt = remember { SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (extra.isDark) extra.elevated else extra.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HisabSpacing.screenHorizontal)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HisabText(strings.threadsTitle, style = MaterialTheme.typography.titleLarge, color = extra.textPrimary)
                HisabPrimaryButton(
                    text = strings.newChatAction,
                    icon = Icons.Outlined.Add,
                    onClick = {
                        onNewThread()
                        onDismiss()
                    },
                )
            }

            if (threads.isEmpty()) {
                HisabCard(contentPadding = 16.dp) {
                    HisabText(strings.noThreadsYet, style = MaterialTheme.typography.bodyMedium, color = extra.textSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(threads, key = { it.id }) { thread ->
                        val selected = thread.id == activeThreadId
                        Surface(
                            onClick = {
                                onSelectThread(thread.id)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) extra.primarySoft else extra.surface,
                            border = BorderStroke(1.dp, if (selected) extra.primary else extra.border),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = when (thread.mode) {
                                        AiChatMode.REALTIME -> Icons.Outlined.GraphicEq
                                        AiChatMode.VOICE -> Icons.Outlined.Mic
                                        AiChatMode.TEXT -> Icons.Outlined.ChatBubbleOutline
                                    },
                                    contentDescription = null,
                                    tint = if (selected) extra.primary else extra.textSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    HisabText(
                                        text = thread.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = extra.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    HisabText(
                                        text = "${thread.provider.shortBadge} · ${dateFmt.format(Date(thread.updatedAtMillis))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.textSecondary,
                                    )
                                }
                                if (selected) {
                                    Icon(Icons.Outlined.CheckCircle, null, tint = extra.primary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteThread(thread.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, strings.deleteThreadAction, tint = extra.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = extra.border)
        }
    }
}
