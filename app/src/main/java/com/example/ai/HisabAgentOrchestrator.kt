package com.example.ai

import com.example.ai.data.AiVaultRepository
import com.example.ai.providers.AiChatProviderClient
import com.example.ai.providers.ProviderChatRequest
import com.example.ai.providers.ProviderMessage
import com.example.ai.providers.ProviderToolCall
import com.example.ai.security.ApiKeySecurity
import com.example.ai.tools.AgentToolRegistry
import com.example.ai.tools.HisabAgentActionBridge
import com.example.ai.tools.SecurityDecision
import com.example.ai.tools.ToolSecurityGuard
import com.example.core.MoneyMath
import com.example.i18n.AppLanguage
import com.example.ui.HisabUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * LangChain-inspired agentic ReAct loop connecting any configured LLM provider (Gemini,
 * ChatGPT, OpenRouter) to Hisab's secured [AgentToolRegistry] and encrypted SQLite [AiVaultRepository].
 */
class HisabAgentOrchestrator(
    private val vaultRepo: AiVaultRepository,
    private val providerClient: AiChatProviderClient,
    private val toolRegistry: AgentToolRegistry,
    private val actionBridge: HisabAgentActionBridge,
) {
    interface TurnListener {
        fun onStreamingDelta(accumulatedText: String)
        fun onToolActivity(toolName: String?)
        suspend fun requestUserApproval(pending: PendingToolApproval): Boolean
    }

    data class TurnResult(
        val assistantMessage: AiChatMessage,
        val executedBadges: List<AiToolCallBadge>,
    )

    companion object {
        fun buildSystemPrompt(state: HisabUiState, isVoiceMode: Boolean): String {
            val isBn = state.prefs.language == AppLanguage.BN
            val langDesc = if (isBn) "Bangladeshi Bengali (স্বাভাবিক বাংলাদেশি বাংলা) unless the user writes/speaks in English" else "English (or Bengali if the user addresses you in Bengali)"
            val nowStr = SimpleDateFormat("yyyy-MM-dd HH:mm (EEEE)", Locale.US).format(Date(state.clockNowMillis))
            val accountsList = state.accounts.filter { !it.archived }.joinToString(", ") { acc ->
                val bal = state.accountBalances[acc.id] ?: acc.openingBalanceMinor
                "${acc.name} [${acc.accountType}]: ${MoneyMath.formatMoney(bal, acc.currency)}"
            }.ifBlank { "None yet" }
            val catsList = state.categories.filter { !it.archived }.take(18).joinToString(", ") {
                if (isBn) "${it.nameBn} (${it.id})" else "${it.nameEn} (${it.id})"
            }

            return buildString {
                appendLine("You are Hisab AI, an intelligent, trustworthy, full-access personal finance agent inside the Hisab-হিসাব Android app.")
                appendLine("Current date/time: $nowStr")
                appendLine("User profile: ${state.effectiveDisplayName} | Mode: ${state.prefs.experienceProfile.name} | Default currency: ${state.prefs.defaultCurrency}")
                appendLine("Response language: $langDesc")
                appendLine("Active accounts snapshot: $accountsList")
                appendLine("Common categories: $catsList")
                appendLine()
                appendLine("STRICT AGENTIC & SECURITY RULES:")
                appendLine("1. ALWAYS use the registered tools to inspect real transactions, budgets, debts, bills, goals, journal notes, or shared groups—NEVER fabricate amounts, balances, dates, or IDs.")
                appendLine("2. You have full-access tools to add/update/delete transactions, budgets, recurring bills, debts, savings goals, journal entries, shared groups, preferences, and app navigation.")
                appendLine("3. For updates or deletions, first call the matching list_* tool if you do not already have the exact entity ID.")
                appendLine("4. Never ask for or output API keys, passwords, PINs, or authentication tokens.")
                appendLine("5. If a tool returns 'approved: false' (user denied a confirmation), politely acknowledge the cancellation without retrying that destructive action.")
                if (isVoiceMode) {
                    appendLine("6. VOICE STYLE: Keep spoken responses concise, warm, natural, and conversational (1-3 short sentences unless asked for detail). Avoid markdown tables or raw JSON in spoken replies.")
                } else {
                    appendLine("6. CHAT STYLE: Be clear, concise, and helpful. Summarize concrete numbers and actions you took.")
                }
            }
        }
    }

    /**
     * Executes a single registered tool call through [ToolSecurityGuard], encrypted SQLite
     * auditing, and optional user confirmation—shared by both Text/Voice Chat AND Real-Time Voice Calls!
     */
    suspend fun executeGuardedToolCall(
        threadId: String,
        provider: AiProviderId,
        call: ProviderToolCall,
        fromRealtime: Boolean,
        requestApproval: suspend (PendingToolApproval) -> Boolean,
    ): Pair<JSONObject, AiToolCallBadge> {
        val policy = vaultRepo.getSafetyPolicyOnce()
        val knownSecrets = vaultRepo.getKnownApiKeysOnce()
        val tool = toolRegistry.find(call.name)
        val decision = ToolSecurityGuard.evaluate(tool, call.name, call.arguments, policy)
        val safeArgsJson = ApiKeySecurity.redactSecrets(call.arguments.toString(), knownSecrets)

        return when (decision) {
            is SecurityDecision.Block -> {
                val errObj = JSONObject().put("ok", false).put("blocked", true).put("reason", decision.reason)
                val auditId = vaultRepo.recordAuditLog(
                    threadId = threadId,
                    provider = provider,
                    toolName = call.name,
                    tier = tool?.spec?.permissionTier ?: ToolPermissionTier.READ,
                    argsJson = safeArgsJson,
                    resultJson = errObj.toString(),
                    status = "BLOCKED",
                )
                errObj to AiToolCallBadge(
                    callId = call.id,
                    toolName = call.name,
                    tier = tool?.spec?.permissionTier ?: ToolPermissionTier.READ,
                    summary = decision.reason,
                    status = "BLOCKED",
                    auditId = auditId,
                    canUndo = false,
                )
            }
            is SecurityDecision.RequireApproval -> {
                val auditId = vaultRepo.recordAuditLog(
                    threadId = threadId,
                    provider = provider,
                    toolName = call.name,
                    tier = decision.tier,
                    argsJson = safeArgsJson,
                    resultJson = "",
                    status = "PENDING_APPROVAL",
                )
                val pending = PendingToolApproval(
                    approvalId = "apr_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                    auditId = auditId,
                    callId = call.id,
                    toolName = call.name,
                    tier = decision.tier,
                    humanSummary = decision.humanSummary,
                    argsJson = safeArgsJson,
                    fromRealtime = fromRealtime,
                )
                val approved = try {
                    requestApproval(pending)
                } catch (e: CancellationException) {
                    vaultRepo.updateAuditOutcome(auditId, "DENIED", JSONObject().put("approved", false).toString())
                    throw e
                }

                if (!approved) {
                    val deniedObj = JSONObject()
                        .put("ok", false)
                        .put("approved", false)
                        .put("message", "User denied this action.")
                    vaultRepo.updateAuditOutcome(auditId, "DENIED", deniedObj.toString())
                    deniedObj to AiToolCallBadge(
                        callId = call.id,
                        toolName = call.name,
                        tier = decision.tier,
                        summary = decision.humanSummary,
                        status = "DENIED",
                        auditId = auditId,
                        canUndo = false,
                    )
                } else {
                    runVerifiedToolAndAudit(
                        tool = tool!!,
                        call = call,
                        threadId = threadId,
                        provider = provider,
                        existingAuditId = auditId,
                        approvedViaPrompt = true,
                        safeArgsJson = safeArgsJson,
                        knownSecrets = knownSecrets,
                    )
                }
            }
            SecurityDecision.Allow -> {
                runVerifiedToolAndAudit(
                    tool = tool!!,
                    call = call,
                    threadId = threadId,
                    provider = provider,
                    existingAuditId = null,
                    approvedViaPrompt = false,
                    safeArgsJson = safeArgsJson,
                    knownSecrets = knownSecrets,
                )
            }
        }
    }

    private suspend fun runVerifiedToolAndAudit(
        tool: com.example.ai.tools.AgentTool,
        call: ProviderToolCall,
        threadId: String,
        provider: AiProviderId,
        existingAuditId: String?,
        approvedViaPrompt: Boolean,
        safeArgsJson: String,
        knownSecrets: List<String>,
    ): Pair<JSONObject, AiToolCallBadge> {
        val outcome = try {
            tool.execute(call.arguments, actionBridge)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val safeMsg = ApiKeySecurity.redactSecrets(e.message ?: "Tool execution failed", knownSecrets)
            com.example.ai.tools.ToolExecutionOutcome(
                ok = false,
                summary = safeMsg,
                resultJson = JSONObject().put("ok", false).put("error", safeMsg),
            )
        }

        val sanitizedResult = ToolSecurityGuard.sanitizeToolOutput(outcome.resultJson, knownSecrets)
        val finalStatus = when {
            !outcome.ok -> "ERROR"
            approvedViaPrompt -> "APPROVED"
            else -> "EXECUTED"
        }
        val undoJson = outcome.undoSnapshot?.toJsonString().orEmpty()
        val auditId = if (existingAuditId != null) {
            vaultRepo.updateAuditOutcome(existingAuditId, finalStatus, sanitizedResult.toString(), undoJson)
            existingAuditId
        } else {
            vaultRepo.recordAuditLog(
                threadId = threadId,
                provider = provider,
                toolName = call.name,
                tier = tool.spec.permissionTier,
                argsJson = safeArgsJson,
                resultJson = sanitizedResult.toString(),
                status = finalStatus,
                undoPayloadJson = undoJson,
            )
        }

        val badge = AiToolCallBadge(
            callId = call.id,
            toolName = call.name,
            tier = tool.spec.permissionTier,
            summary = outcome.summary,
            status = finalStatus,
            auditId = auditId,
            canUndo = undoJson.isNotBlank() && outcome.ok,
        )
        return sanitizedResult to badge
    }

    /**
     * Runs a complete multi-step agentic chat turn (Text or Voice Chat), persisting user and
     * assistant messages encrypted in Room SQLite.
     */
    suspend fun runAgentTurn(
        threadId: String,
        userText: String,
        modality: String,
        isVoiceStyle: Boolean,
        listener: TurnListener,
    ): TurnResult {
        val config = vaultRepo.getActiveProviderConfigOnce()
        if (!config.isConfigured) {
            throw IllegalStateException("Please add your ${config.provider.displayName} API key in the Local AI Vault.")
        }
        val now = System.currentTimeMillis()
        val userMsg = AiChatMessage(
            id = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            threadId = threadId,
            role = "USER",
            content = userText.trim(),
            modality = modality,
            provider = config.provider,
            modelName = config.effectiveChatModel,
            createdAtMillis = now,
        )
        vaultRepo.saveMessage(userMsg)

        // Build bounded history window from encrypted SQLite thread
        val persistedHistory = vaultRepo.getMessagesOnce(threadId)
            .filter { it.role == "USER" || it.role == "ASSISTANT" }
            .takeLast(24)

        val workingMessages = mutableListOf<ProviderMessage>()
        for (m in persistedHistory) {
            workingMessages.add(
                ProviderMessage(
                    role = if (m.role == "USER") "user" else "assistant",
                    content = m.content,
                )
            )
        }

        val allBadges = mutableListOf<AiToolCallBadge>()
        var totalCallsExecuted = 0
        var finalAssistantText = ""

        for (round in 0 until ToolSecurityGuard.MAX_TOOL_ROUNDS_PER_TURN) {
            val systemPrompt = buildSystemPrompt(actionBridge.currentState(), isVoiceMode = isVoiceStyle)
            val roundText = StringBuilder()
            listener.onToolActivity(null)

            val response = providerClient.sendChatTurn(
                request = ProviderChatRequest(
                    config = config,
                    systemPrompt = systemPrompt,
                    messages = workingMessages.toList(),
                    toolRegistry = toolRegistry,
                ),
                onTextDelta = { delta ->
                    roundText.append(delta)
                    listener.onStreamingDelta(roundText.toString())
                },
            )

            if (response.toolCalls.isEmpty()) {
                finalAssistantText = response.text.trim()
                break
            }

            // Record assistant tool-call intent in working memory
            workingMessages.add(
                ProviderMessage(
                    role = "assistant",
                    content = response.text,
                    toolCalls = response.toolCalls,
                )
            )

            for (tc in response.toolCalls) {
                if (totalCallsExecuted >= ToolSecurityGuard.MAX_TOOL_CALLS_PER_TURN) {
                    workingMessages.add(
                        ProviderMessage(
                            role = "tool",
                            toolCallId = tc.id,
                            toolName = tc.name,
                            content = JSONObject().put("error", "Per-turn tool call safety limit reached.").toString(),
                        )
                    )
                    continue
                }
                totalCallsExecuted++
                listener.onToolActivity(tc.name)

                val (resultJson, badge) = executeGuardedToolCall(
                    threadId = threadId,
                    provider = config.provider,
                    call = tc,
                    fromRealtime = false,
                    requestApproval = { pending -> listener.requestUserApproval(pending) },
                )
                allBadges.add(badge)

                workingMessages.add(
                    ProviderMessage(
                        role = "tool",
                        toolCallId = tc.id,
                        toolName = tc.name,
                        content = resultJson.toString(),
                    )
                )
            }

            if (round == ToolSecurityGuard.MAX_TOOL_ROUNDS_PER_TURN - 1) {
                finalAssistantText = response.text.ifBlank {
                    allBadges.joinToString("\n") { "• ${it.summary}" }
                }
            }
        }

        listener.onToolActivity(null)
        val cleanReply = finalAssistantText.ifBlank {
            if (allBadges.isNotEmpty()) allBadges.joinToString("\n") { "• ${it.summary}" }
            else "Done."
        }
        val assistantMsg = AiChatMessage(
            id = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            threadId = threadId,
            role = "ASSISTANT",
            content = cleanReply,
            modality = modality,
            toolBadges = allBadges,
            provider = config.provider,
            modelName = config.effectiveChatModel,
            createdAtMillis = System.currentTimeMillis(),
        )
        vaultRepo.saveMessage(assistantMsg)
        return TurnResult(assistantMessage = assistantMsg, executedBadges = allBadges)
    }
}

/**
 * Helper holding a single pending confirmation request that can be resolved from UI or voice.
 */
class ApprovalCoordinator {
    private val lock = Any()
    private var currentRequest: Pair<String, CompletableDeferred<Boolean>>? = null

    suspend fun awaitDecision(
        approvalId: String,
        onStart: () -> Unit
    ): Boolean {
        require(approvalId.isNotBlank()) { "Approval ID must not be blank" }

        val deferred = CompletableDeferred<Boolean>()
        synchronized(lock) {
            currentRequest?.second?.cancel()
            currentRequest = approvalId to deferred
        }

        try {
            onStart()
            return deferred.await()
        } finally {
            synchronized(lock) {
                if (currentRequest?.second === deferred) {
                    currentRequest = null
                }
            }
        }
    }

    fun resolve(approvalId: String, approved: Boolean): Boolean {
        if (approvalId.isBlank()) return false

        return synchronized(lock) {
            val request = currentRequest
            if (request == null || request.first != approvalId) {
                false
            } else {
                request.second.complete(approved)
            }
        }
    }

    fun cancelAll() {
        synchronized(lock) {
            currentRequest?.second?.cancel()
            currentRequest = null
        }
    }
}
