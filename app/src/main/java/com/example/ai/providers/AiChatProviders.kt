package com.example.ai.providers

import com.example.ai.AiProviderConfig
import com.example.ai.AiProviderId
import com.example.ai.security.ApiKeySecurity
import com.example.ai.tools.AgentToolRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ProviderToolCall(
    val id: String,
    val name: String,
    val arguments: JSONObject,
    val thoughtSignature: String? = null,
)

data class ProviderMessage(
    val role: String, // "user", "assistant", "tool"
    val content: String = "",
    val toolCalls: List<ProviderToolCall> = emptyList(),
    val toolCallId: String = "",
    val toolName: String = "",
)

data class ProviderChatRequest(
    val config: AiProviderConfig,
    val systemPrompt: String,
    val messages: List<ProviderMessage>,
    val toolRegistry: AgentToolRegistry,
)

data class ProviderChatResponse(
    val text: String,
    val toolCalls: List<ProviderToolCall>,
    val finishReason: String = "stop",
)

interface AiChatProviderClient {
    suspend fun sendChatTurn(
        request: ProviderChatRequest,
        onTextDelta: (String) -> Unit = {},
    ): ProviderChatResponse
}

object HisabAiHttp {
    val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

    val sharedClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .pingInterval(25, TimeUnit.SECONDS)
            .build()
    }
}

/**
 * Multi-provider router dispatching to Gemini REST API, ChatGPT (OpenAI), or OpenRouter.
 */
class MultiProviderChatRouter(
    private val openAiClient: AiChatProviderClient = OpenAiCompatibleChatClient(HisabAiHttp.sharedClient),
    private val geminiClient: AiChatProviderClient = GeminiRestChatClient(HisabAiHttp.sharedClient),
) : AiChatProviderClient {
    override suspend fun sendChatTurn(
        request: ProviderChatRequest,
        onTextDelta: (String) -> Unit,
    ): ProviderChatResponse {
        if (request.config.apiKey.isBlank()) {
            throw IllegalStateException("${request.config.provider.displayName} API key is not configured.")
        }
        if (!ApiKeySecurity.isSafeHttpsBaseUrl(request.config.baseUrlOverride)) {
            throw SecurityException("Refusing to send API key to non-HTTPS custom endpoint.")
        }
        return when (request.config.provider) {
            AiProviderId.GEMINI -> geminiClient.sendChatTurn(request, onTextDelta)
            AiProviderId.OPENAI, AiProviderId.OPENROUTER -> openAiClient.sendChatTurn(request, onTextDelta)
        }
    }
}

/**
 * OpenAI-compatible SSE streaming + function-calling client supporting both ChatGPT (OpenAI)
 * and OpenRouter APIs.
 */
class OpenAiCompatibleChatClient(
    private val client: OkHttpClient,
) : AiChatProviderClient {

    internal fun buildRequestPayload(request: ProviderChatRequest, stream: Boolean = true): JSONObject {
        val messagesArr = JSONArray()
        messagesArr.put(JSONObject().put("role", "system").put("content", request.systemPrompt))

        for (m in request.messages) {
            when (m.role) {
                "user" -> messagesArr.put(
                    JSONObject().put("role", "user").put("content", m.content)
                )
                "assistant" -> {
                    val obj = JSONObject().put("role", "assistant")
                    if (m.content.isNotBlank()) obj.put("content", m.content)
                    else obj.put("content", JSONObject.NULL)
                    if (m.toolCalls.isNotEmpty()) {
                        val tcArr = JSONArray()
                        for (tc in m.toolCalls) {
                            tcArr.put(JSONObject().apply {
                                put("id", tc.id)
                                put("type", "function")
                                put("function", JSONObject().apply {
                                    put("name", tc.name)
                                    put("arguments", tc.arguments.toString())
                                })
                            })
                        }
                        obj.put("tool_calls", tcArr)
                    }
                    messagesArr.put(obj)
                }
                "tool" -> messagesArr.put(
                    JSONObject().apply {
                        put("role", "tool")
                        put("tool_call_id", m.toolCallId)
                        put("name", m.toolName)
                        put("content", m.content)
                    }
                )
            }
        }

        return JSONObject().apply {
            put("model", request.config.effectiveChatModel)
            put("messages", messagesArr)
            put("tools", request.toolRegistry.openAiChatToolsArray())
            put("tool_choice", "auto")
            put("stream", stream)
        }
    }

    override suspend fun sendChatTurn(
        request: ProviderChatRequest,
        onTextDelta: (String) -> Unit,
    ): ProviderChatResponse = withContext(Dispatchers.IO) {
        val url = "${request.config.effectiveBaseUrl}/chat/completions"
        val payload = buildRequestPayload(request, stream = true)
        val reqBuilder = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${request.config.apiKey.trim()}")
            .header("Content-Type", "application/json")
            .header("Accept", "text/event-stream, application/json")
            .post(payload.toString().toRequestBody(HisabAiHttp.JSON_MEDIA))

        if (request.config.provider == AiProviderId.OPENROUTER) {
            reqBuilder.header("HTTP-Referer", "https://hisab.edgarworks.app")
            reqBuilder.header("X-Title", "Hisab AI Agent")
        }

        val call = client.newCall(reqBuilder.build())
        val response = try {
            call.execute()
        } catch (e: Exception) {
            throw IOException(ApiKeySecurity.redactSecrets(e.message ?: "Network error", listOf(request.config.apiKey)), e)
        }

        response.use { res ->
            if (!res.isSuccessful) {
                val errBody = runCatching { res.body?.string().orEmpty() }.getOrDefault("")
                val safeErr = ApiKeySecurity.redactSecrets(errBody.take(400), listOf(request.config.apiKey))
                throw IOException("${request.config.provider.displayName} HTTP ${res.code}: $safeErr")
            }

            val contentType = res.header("Content-Type").orEmpty().lowercase()
            val body = res.body ?: throw IOException("Empty response body from ${request.config.provider.displayName}")

            if ("text/event-stream" in contentType) {
                parseOpenAiSseStream(body.charStream().buffered(), onTextDelta)
            } else {
                val raw = body.string()
                val parsed = parseOpenAiNonStreamingJson(raw)
                if (parsed.text.isNotEmpty()) onTextDelta(parsed.text)
                parsed
            }
        }
    }

    internal suspend fun parseOpenAiSseStream(
        reader: BufferedReader,
        onTextDelta: (String) -> Unit,
    ): ProviderChatResponse {
        val textBuf = StringBuilder()
        val toolCallIds = linkedMapOf<Int, String>()
        val toolCallNames = linkedMapOf<Int, String>()
        val toolCallArgs = linkedMapOf<Int, StringBuilder>()
        var finishReason = "stop"

        while (true) {
            currentCoroutineContext().ensureActive()
            val line = reader.readLine() ?: break
            val trimmed = line.trim()
            if (!trimmed.startsWith("data:")) continue
            val data = trimmed.removePrefix("data:").trim()
            if (data == "[DONE]") break
            if (data.isEmpty()) continue

            val json = runCatching { JSONObject(data) }.getOrNull() ?: continue
            val choices = json.optJSONArray("choices") ?: continue
            if (choices.length() == 0) continue
            val choice = choices.optJSONObject(0) ?: continue
            val fr = choice.optString("finish_reason")
            if (fr.isNotBlank() && fr != "null") finishReason = fr

            val delta = choice.optJSONObject("delta") ?: continue
            val contentDelta = if (delta.has("content") && !delta.isNull("content")) delta.optString("content") else ""
            if (contentDelta.isNotEmpty()) {
                textBuf.append(contentDelta)
                onTextDelta(contentDelta)
            }

            val tcDeltas = delta.optJSONArray("tool_calls") ?: continue
            for (i in 0 until tcDeltas.length()) {
                val tc = tcDeltas.optJSONObject(i) ?: continue
                val idx = tc.optInt("index", i)
                val id = tc.optString("id")
                if (id.isNotBlank()) toolCallIds[idx] = id
                val fn = tc.optJSONObject("function")
                if (fn != null) {
                    val fnName = fn.optString("name")
                    if (fnName.isNotBlank()) {
                        toolCallNames[idx] = (toolCallNames[idx].orEmpty()) + fnName
                    }
                    val fnArgs = fn.optString("arguments")
                    if (fnArgs.isNotEmpty()) {
                        toolCallArgs.getOrPut(idx) { StringBuilder() }.append(fnArgs)
                    }
                }
            }
        }

        val calls = toolCallNames.keys.sorted().map { idx ->
            val rawArgs = toolCallArgs[idx]?.toString().orEmpty().trim()
            val parsedArgs = if (rawArgs.isBlank()) JSONObject()
            else runCatching { JSONObject(rawArgs) }.getOrElse { JSONObject() }
            ProviderToolCall(
                id = toolCallIds[idx]?.takeIf { it.isNotBlank() } ?: "call_${UUID.randomUUID().toString().take(8)}",
                name = toolCallNames[idx].orEmpty(),
                arguments = parsedArgs,
            )
        }.filter { it.name.isNotBlank() }

        return ProviderChatResponse(
            text = textBuf.toString(),
            toolCalls = calls,
            finishReason = finishReason,
        )
    }

    internal fun parseOpenAiNonStreamingJson(rawJson: String): ProviderChatResponse {
        val root = JSONObject(rawJson)
        val choice = root.optJSONArray("choices")?.optJSONObject(0)
            ?: return ProviderChatResponse("", emptyList())
        val msg = choice.optJSONObject("message") ?: return ProviderChatResponse("", emptyList())
        val text = if (msg.has("content") && !msg.isNull("content")) msg.optString("content") else ""
        val calls = mutableListOf<ProviderToolCall>()
        val tcArr = msg.optJSONArray("tool_calls")
        if (tcArr != null) {
            for (i in 0 until tcArr.length()) {
                val tc = tcArr.optJSONObject(i) ?: continue
                val fn = tc.optJSONObject("function") ?: continue
                val rawArgs = fn.optString("arguments", "{}")
                val parsedArgs = runCatching { JSONObject(rawArgs) }.getOrElse { JSONObject() }
                calls.add(
                    ProviderToolCall(
                        id = tc.optString("id").ifBlank { "call_${UUID.randomUUID().toString().take(8)}" },
                        name = fn.optString("name"),
                        arguments = parsedArgs,
                    )
                )
            }
        }
        return ProviderChatResponse(
            text = text,
            toolCalls = calls.filter { it.name.isNotBlank() },
            finishReason = choice.optString("finish_reason", "stop"),
        )
    }
}

/**
 * Direct Google Gemini REST API client (v1beta streamGenerateContent + Function Calling)
 * authenticated via the `x-goog-api-key` HTTP header (never putting API keys in query strings).
 */
class GeminiRestChatClient(
    private val client: OkHttpClient,
) : AiChatProviderClient {

    internal fun buildRequestPayload(request: ProviderChatRequest): JSONObject {
        val contentsArr = JSONArray()
        for (m in request.messages) {
            when (m.role) {
                "user" -> {
                    contentsArr.put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().put(JSONObject().put("text", m.content)))
                    })
                }
                "assistant" -> {
                    val parts = JSONArray()
                    if (m.content.isNotBlank()) {
                        parts.put(JSONObject().put("text", m.content))
                    }
                    for (tc in m.toolCalls) {
                        val fcPart = JSONObject().put("functionCall", JSONObject().apply {
                            put("name", tc.name)
                            put("args", tc.arguments)
                        })
                        if (!tc.thoughtSignature.isNullOrBlank()) {
                            fcPart.put("thoughtSignature", tc.thoughtSignature)
                        }
                        parts.put(fcPart)
                    }
                    if (parts.length() > 0) {
                        contentsArr.put(JSONObject().apply {
                            put("role", "model")
                            put("parts", parts)
                        })
                    }
                }
                "tool" -> {
                    val responseObj = runCatching { JSONObject(m.content) }.getOrElse {
                        JSONObject().put("result", m.content)
                    }
                    val fnRespPart = JSONObject().put("functionResponse", JSONObject().apply {
                        put("name", m.toolName)
                        put("response", responseObj)
                    })
                    // Merge adjacent tool responses into the same user turn per Gemini API spec
                    val lastContent = if (contentsArr.length() > 0) contentsArr.optJSONObject(contentsArr.length() - 1) else null
                    val lastParts = lastContent?.optJSONArray("parts")
                    val lastIsFnResp = lastContent?.optString("role") == "user" &&
                        lastParts != null && lastParts.length() > 0 &&
                        lastParts.optJSONObject(0)?.has("functionResponse") == true
                    if (lastIsFnResp) {
                        lastParts.put(fnRespPart)
                    } else {
                        contentsArr.put(JSONObject().apply {
                            put("role", "user")
                            put("parts", JSONArray().put(fnRespPart))
                        })
                    }
                }
            }
        }

        return JSONObject().apply {
            put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", request.systemPrompt))))
            put("contents", contentsArr)
            put("tools", request.toolRegistry.geminiToolsArray())
        }
    }

    override suspend fun sendChatTurn(
        request: ProviderChatRequest,
        onTextDelta: (String) -> Unit,
    ): ProviderChatResponse = withContext(Dispatchers.IO) {
        val model = request.config.effectiveChatModel.removePrefix("models/")
        val url = "${request.config.effectiveBaseUrl}/models/$model:streamGenerateContent?alt=sse"
        val payload = buildRequestPayload(request)

        val httpReq = Request.Builder()
            .url(url)
            .header("x-goog-api-key", request.config.apiKey.trim())
            .header("Content-Type", "application/json")
            .header("Accept", "text/event-stream, application/json")
            .post(payload.toString().toRequestBody(HisabAiHttp.JSON_MEDIA))
            .build()

        val response = try {
            client.newCall(httpReq).execute()
        } catch (e: Exception) {
            throw IOException(ApiKeySecurity.redactSecrets(e.message ?: "Network error", listOf(request.config.apiKey)), e)
        }

        response.use { res ->
            if (!res.isSuccessful) {
                val errBody = runCatching { res.body?.string().orEmpty() }.getOrDefault("")
                val safeErr = ApiKeySecurity.redactSecrets(errBody.take(400), listOf(request.config.apiKey))
                throw IOException("Gemini API HTTP ${res.code}: $safeErr")
            }

            val contentType = res.header("Content-Type").orEmpty().lowercase()
            val body = res.body ?: throw IOException("Empty response body from Gemini API")

            if ("text/event-stream" in contentType) {
                parseGeminiSseStream(body.charStream().buffered(), onTextDelta)
            } else {
                val raw = body.string()
                val parsed = parseGeminiJsonChunk(JSONObject(raw), onTextDelta)
                parsed
            }
        }
    }

    internal suspend fun parseGeminiSseStream(
        reader: BufferedReader,
        onTextDelta: (String) -> Unit,
    ): ProviderChatResponse {
        val textBuf = StringBuilder()
        val calls = mutableListOf<ProviderToolCall>()
        var finishReason = "STOP"

        while (true) {
            currentCoroutineContext().ensureActive()
            val line = reader.readLine() ?: break
            val trimmed = line.trim()
            if (!trimmed.startsWith("data:")) continue
            val data = trimmed.removePrefix("data:").trim()
            if (data.isEmpty() || data == "[DONE]") continue

            val chunk = runCatching { JSONObject(data) }.getOrNull() ?: continue
            val parsed = parseGeminiJsonChunk(chunk) { delta ->
                textBuf.append(delta)
                onTextDelta(delta)
            }
            calls.addAll(parsed.toolCalls)
            if (parsed.finishReason.isNotBlank()) finishReason = parsed.finishReason
        }

        return ProviderChatResponse(
            text = textBuf.toString(),
            toolCalls = calls,
            finishReason = finishReason,
        )
    }

    internal fun parseGeminiJsonChunk(
        chunk: JSONObject,
        onTextDelta: (String) -> Unit,
    ): ProviderChatResponse {
        val textBuf = StringBuilder()
        val calls = mutableListOf<ProviderToolCall>()
        val candidates = chunk.optJSONArray("candidates") ?: return ProviderChatResponse("", emptyList())
        val first = candidates.optJSONObject(0) ?: return ProviderChatResponse("", emptyList())
        val finishReason = first.optString("finishReason")
        val parts = first.optJSONObject("content")?.optJSONArray("parts")
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val p = parts.optJSONObject(i) ?: continue
                if (p.has("text") && !p.isNull("text") && !p.optBoolean("thought", false)) {
                    val delta = p.optString("text")
                    if (delta.isNotEmpty()) {
                        textBuf.append(delta)
                        onTextDelta(delta)
                    }
                }
                val fc = p.optJSONObject("functionCall")
                if (fc != null) {
                    val name = fc.optString("name")
                    if (name.isNotBlank()) {
                        val args = fc.optJSONObject("args") ?: JSONObject()
                        val id = fc.optString("id").ifBlank { "gem_${UUID.randomUUID().toString().take(8)}" }
                        val thoughtSig = p.optString("thoughtSignature").takeIf { it.isNotBlank() }
                        calls.add(
                            ProviderToolCall(
                                id = id,
                                name = name,
                                arguments = args,
                                thoughtSignature = thoughtSig,
                            )
                        )
                    }
                }
            }
        }
        return ProviderChatResponse(text = textBuf.toString(), toolCalls = calls, finishReason = finishReason)
    }
}
