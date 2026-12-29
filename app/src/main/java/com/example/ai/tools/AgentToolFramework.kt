package com.example.ai.tools

import com.example.ai.ToolPermissionTier
import com.example.ai.ToolSafetyPolicy
import com.example.ai.security.ApiKeySecurity
import org.json.JSONArray
import org.json.JSONObject

enum class JsonParamType(val openAiType: String, val geminiType: String) {
    STRING("string", "STRING"),
    NUMBER("number", "NUMBER"),
    INTEGER("integer", "INTEGER"),
    BOOLEAN("boolean", "BOOLEAN"),
    ARRAY_STRING("array", "ARRAY"),
}

data class ToolParameterSpec(
    val name: String,
    val type: JsonParamType,
    val description: String,
    val required: Boolean = false,
    val enumValues: List<String> = emptyList(),
    val minNumber: Double? = null,
    val maxNumber: Double? = null,
    val maxLength: Int = 600,
)

data class AgentToolSpec(
    val name: String,
    val description: String,
    val permissionTier: ToolPermissionTier,
    val parameters: List<ToolParameterSpec> = emptyList(),
) {
    fun toOpenAiParametersSchema(): JSONObject {
        val props = JSONObject()
        val requiredArr = JSONArray()
        for (p in parameters) {
            val fieldObj = JSONObject().apply {
                put("type", p.type.openAiType)
                put("description", p.description)
                if (p.type == JsonParamType.ARRAY_STRING) {
                    put("items", JSONObject().put("type", "string"))
                }
                if (p.enumValues.isNotEmpty()) {
                    val enums = JSONArray()
                    p.enumValues.forEach { enums.put(it) }
                    put("enum", enums)
                }
            }
            props.put(p.name, fieldObj)
            if (p.required) requiredArr.put(p.name)
        }
        return JSONObject().apply {
            put("type", "object")
            put("properties", props)
            if (requiredArr.length() > 0) put("required", requiredArr)
        }
    }

    fun toOpenAiChatToolJson(): JSONObject = JSONObject().apply {
        put("type", "function")
        put("function", JSONObject().apply {
            put("name", name)
            put("description", description)
            put("parameters", toOpenAiParametersSchema())
        })
    }

    fun toOpenAiRealtimeToolJson(): JSONObject = JSONObject().apply {
        put("type", "function")
        put("name", name)
        put("description", description)
        put("parameters", toOpenAiParametersSchema())
    }

    fun toGeminiFunctionDeclarationJson(): JSONObject {
        val props = JSONObject()
        val requiredArr = JSONArray()
        for (p in parameters) {
            val fieldObj = JSONObject().apply {
                put("type", p.type.geminiType)
                put("description", p.description)
                if (p.type == JsonParamType.ARRAY_STRING) {
                    put("items", JSONObject().put("type", "STRING"))
                }
                if (p.enumValues.isNotEmpty()) {
                    val enums = JSONArray()
                    p.enumValues.forEach { enums.put(it) }
                    put("enum", enums)
                }
            }
            props.put(p.name, fieldObj)
            if (p.required) requiredArr.put(p.name)
        }
        return JSONObject().apply {
            put("name", name)
            put("description", description)
            if (parameters.isNotEmpty()) {
                put("parameters", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", props)
                    if (requiredArr.length() > 0) put("required", requiredArr)
                })
            }
        }
    }
}

sealed interface ToolValidationResult {
    data object Valid : ToolValidationResult
    data class Invalid(val reason: String) : ToolValidationResult
}

data class ToolUndoSnapshot(
    val entityType: String, // TRANSACTION, BUDGET, BILL, DEBT, GOAL, JOURNAL, ACCOUNT
    val operation: String,  // CREATED, UPDATED, DELETED
    val createdId: String = "",
    val beforeJson: String = "",
) {
    fun toJsonString(): String = JSONObject().apply {
        put("entityType", entityType)
        put("operation", operation)
        put("createdId", createdId)
        put("beforeJson", beforeJson)
    }.toString()

    companion object {
        fun fromJsonString(raw: String): ToolUndoSnapshot? = runCatching {
            val obj = JSONObject(raw)
            val entityType = obj.optString("entityType")
            val operation = obj.optString("operation")
            if (entityType.isBlank() || operation.isBlank()) return@runCatching null
            ToolUndoSnapshot(
                entityType = entityType,
                operation = operation,
                createdId = obj.optString("createdId"),
                beforeJson = obj.optString("beforeJson"),
            )
        }.getOrNull()
    }
}

data class ToolExecutionOutcome(
    val ok: Boolean,
    val summary: String,
    val resultJson: JSONObject,
    val undoSnapshot: ToolUndoSnapshot? = null,
)

interface AgentTool {
    val spec: AgentToolSpec
    fun describeIntent(args: JSONObject): String
    suspend fun execute(args: JSONObject, bridge: HisabAgentActionBridge): ToolExecutionOutcome
}

sealed interface SecurityDecision {
    data object Allow : SecurityDecision
    data class RequireApproval(val tier: ToolPermissionTier, val humanSummary: String) : SecurityDecision
    data class Block(val reason: String) : SecurityDecision
}

/**
 * LangChain-inspired security middleware that validates tool schemas, enforces permission
 * tiers + user safety policies, prevents runaway loops, and redacts any secret leakage.
 */
object ToolSecurityGuard {
    const val MAX_TOOL_ROUNDS_PER_TURN = 8
    const val MAX_TOOL_CALLS_PER_TURN = 20

    private val FORBIDDEN_ARG_PATTERNS = listOf(
        "pin_hash",
        "pin_salt",
        "encrypted_api_key",
        "biometric_lock",
        "remove_pin",
    )

    fun evaluate(
        tool: AgentTool?,
        toolName: String,
        args: JSONObject,
        policy: ToolSafetyPolicy,
    ): SecurityDecision {
        if (tool == null) {
            return SecurityDecision.Block("Unknown tool '$toolName'. Only registered Hisab tools are allowed.")
        }

        // Reject any attempt to tamper with forbidden security properties
        val rawLower = args.toString().lowercase()
        if (FORBIDDEN_ARG_PATTERNS.any { it in rawLower }) {
            return SecurityDecision.Block("Access to security lock / vault credentials is forbidden for AI tools.")
        }

        // Strict schema & bounds validation
        val validation = validateArgs(tool.spec, args)
        if (validation is ToolValidationResult.Invalid) {
            return SecurityDecision.Block("Invalid arguments for '${tool.spec.name}': ${validation.reason}")
        }

        val tier = tool.spec.permissionTier
        val requiresApproval = when (policy) {
            ToolSafetyPolicy.TIERED_SAFETY -> tier == ToolPermissionTier.DESTRUCTIVE
            ToolSafetyPolicy.CONFIRM_ALL_WRITES -> tier == ToolPermissionTier.WRITE || tier == ToolPermissionTier.DESTRUCTIVE
            ToolSafetyPolicy.FULL_AUTO -> false
        }

        return if (requiresApproval) {
            SecurityDecision.RequireApproval(
                tier = tier,
                humanSummary = tool.describeIntent(args),
            )
        } else {
            SecurityDecision.Allow
        }
    }

    fun validateArgs(spec: AgentToolSpec, args: JSONObject): ToolValidationResult {
        for (p in spec.parameters) {
            val present = args.has(p.name) && !args.isNull(p.name)
            if (!present) {
                if (p.required) {
                    return ToolValidationResult.Invalid("Missing required parameter '${p.name}'.")
                }
                continue
            }
            val value = args.get(p.name)
            when (p.type) {
                JsonParamType.STRING -> {
                    val str = value.toString()
                    if (str.length > p.maxLength) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' exceeds max length ${p.maxLength}.")
                    }
                    if (p.enumValues.isNotEmpty() && p.enumValues.none { it.equals(str.trim(), ignoreCase = true) }) {
                        return ToolValidationResult.Invalid(
                            "Parameter '${p.name}' must be one of ${p.enumValues.joinToString(", ")}."
                        )
                    }
                }
                JsonParamType.NUMBER -> {
                    val num = when (value) {
                        is Number -> value.toDouble()
                        is String -> value.trim().toDoubleOrNull()
                        else -> null
                    } ?: return ToolValidationResult.Invalid("Parameter '${p.name}' must be a valid number.")
                    if (num.isNaN() || num.isInfinite()) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' must be a finite number.")
                    }
                    if (p.minNumber != null && num < p.minNumber) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' must be >= ${p.minNumber}.")
                    }
                    if (p.maxNumber != null && num > p.maxNumber) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' must be <= ${p.maxNumber}.")
                    }
                }
                JsonParamType.INTEGER -> {
                    val num = when (value) {
                        is Int -> value.toLong()
                        is Long -> value
                        is Number -> value.toLong()
                        is String -> value.trim().toLongOrNull()
                        else -> null
                    } ?: return ToolValidationResult.Invalid("Parameter '${p.name}' must be an integer.")
                    if (p.minNumber != null && num.toDouble() < p.minNumber) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' must be >= ${p.minNumber.toLong()}.")
                    }
                    if (p.maxNumber != null && num.toDouble() > p.maxNumber) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' must be <= ${p.maxNumber.toLong()}.")
                    }
                }
                JsonParamType.BOOLEAN -> {
                    if (value !is Boolean && value.toString().lowercase() !in setOf("true", "false")) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' must be a boolean.")
                    }
                }
                JsonParamType.ARRAY_STRING -> {
                    if (value !is JSONArray) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' must be an array of strings.")
                    }
                    if (value.length() > 30) {
                        return ToolValidationResult.Invalid("Parameter '${p.name}' has too many items (max 30).")
                    }
                }
            }
        }
        return ToolValidationResult.Valid
    }

    fun sanitizeToolOutput(rawJson: JSONObject, knownSecrets: Collection<String>): JSONObject {
        val cleaned = ApiKeySecurity.redactSecrets(rawJson.toString(), knownSecrets)
        return runCatching { JSONObject(cleaned) }.getOrElse {
            JSONObject().put("result", cleaned)
        }
    }
}

class AgentToolRegistry(
    private val tools: List<AgentTool>,
) {
    private val byName: Map<String, AgentTool> = tools.associateBy { it.spec.name }

    val allSpecs: List<AgentToolSpec> = tools.map { it.spec }

    fun find(name: String): AgentTool? = byName[name]

    fun openAiChatToolsArray(): JSONArray = JSONArray().apply {
        allSpecs.forEach { put(it.toOpenAiChatToolJson()) }
    }

    fun openAiRealtimeToolsArray(): JSONArray = JSONArray().apply {
        allSpecs.forEach { put(it.toOpenAiRealtimeToolJson()) }
    }

    fun geminiToolsArray(): JSONArray = JSONArray().apply {
        val decls = JSONArray()
        allSpecs.forEach { decls.put(it.toGeminiFunctionDeclarationJson()) }
        put(JSONObject().put("functionDeclarations", decls))
    }
}
