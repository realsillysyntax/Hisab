package com.zakiahasan.hisab.monetization

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

enum class RewardItemType(val key: String) {
    THEME("theme"),
    FONT("font");

    companion object {
        fun fromKey(key: String?): RewardItemType =
            entries.firstOrNull { it.key == key } ?: THEME
    }
}

enum class AdAvailabilityStatus {
    IDLE,
    LOADING,
    READY,
    SHOWING,
    UNAVAILABLE,
    ERROR,
}

@Immutable
data class RewardHistoryEntry(
    val eventId: String,
    val itemType: RewardItemType,
    val itemId: String,
    val itemLabel: String,
    val source: String,
    val timestampMillis: Long,
)

sealed interface RewardUnlockOutcome {
    data class Granted(val entry: RewardHistoryEntry) : RewardUnlockOutcome
    data class DuplicateIgnored(val eventId: String) : RewardUnlockOutcome
    data class Cancelled(val reason: String) : RewardUnlockOutcome
    data class Failed(val message: String) : RewardUnlockOutcome
}

object RewardHistoryCodec {
    fun encode(entries: List<RewardHistoryEntry>): String {
        val arr = JSONArray()
        for (e in entries.take(100)) {
            arr.put(
                JSONObject().apply {
                    put("eventId", e.eventId)
                    put("itemType", e.itemType.key)
                    put("itemId", e.itemId)
                    put("itemLabel", e.itemLabel)
                    put("source", e.source)
                    put("timestampMillis", e.timestampMillis)
                }
            )
        }
        return arr.toString()
    }

    fun decode(raw: String?): List<RewardHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val eventId = obj.optString("eventId")
                    val itemId = obj.optString("itemId")
                    if (eventId.isBlank() || itemId.isBlank()) continue
                    add(
                        RewardHistoryEntry(
                            eventId = eventId,
                            itemType = RewardItemType.fromKey(obj.optString("itemType")),
                            itemId = itemId,
                            itemLabel = obj.optString("itemLabel", itemId),
                            source = obj.optString("source", "admob_test"),
                            timestampMillis = obj.optLong("timestampMillis", 0L),
                        )
                    )
                }
            }.sortedByDescending { it.timestampMillis }
        }.getOrDefault(emptyList())
    }
}
