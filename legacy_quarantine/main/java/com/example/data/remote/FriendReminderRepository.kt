package com.example.data.remote
import com.zakiahasan.hisab.R

import android.content.Context
import androidx.annotation.Keep
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

@Keep
@IgnoreExtraProperties
data class FriendReminderDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val contextType: String = "DEBT", // DEBT, SHARED_GROUP
    val refEntityId: String = "",
    val presetId: String = "",
    val title: String = "",
    val messageText: String = "",
    val deepLinkRoute: String = "SPLITTER_GROUPS",
    val status: String = "SENT", // SENT, READ, DISMISSED
    val createdAtMillis: Long = 0L,
)

enum class FriendReminderError {
    NONE,
    NOT_SIGNED_IN,
    SELF_TARGET,
    NO_TARGET_UID,
    BLOCKED,
    MUTED,
    COOLDOWN_ACTIVE,
    DAILY_LIMIT_REACHED,
    EMPTY_MESSAGE,
}

object FriendReminderRules {
    const val COOLDOWN_MILLIS = 24L * 3_600_000L // 1 reminder per friend/item per 24h
    const val MAX_DAILY_REMINDERS = 5

    fun parseCooldowns(json: String?): Map<String, Long> {
        if (json.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(json)
            val map = LinkedHashMap<String, Long>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.optLong(k, 0L)
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun serializeCooldowns(map: Map<String, Long>): String {
        val obj = JSONObject()
        map.entries.take(80).forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun validateSend(
        senderUid: String?,
        targetUid: String?,
        messageText: String,
        blockedEitherWay: Boolean,
        isMutedByMe: Boolean,
        cooldownKey: String,
        cooldowns: Map<String, Long>,
        dayKey: String,
        savedDayKey: String,
        savedDailyCount: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): FriendReminderError {
        if (senderUid.isNullOrBlank()) return FriendReminderError.NOT_SIGNED_IN
        if (targetUid.isNullOrBlank()) return FriendReminderError.NO_TARGET_UID
        if (senderUid == targetUid) return FriendReminderError.SELF_TARGET
        if (blockedEitherWay) return FriendReminderError.BLOCKED
        if (isMutedByMe) return FriendReminderError.MUTED
        if (messageText.isBlank()) return FriendReminderError.EMPTY_MESSAGE
        val countToday = if (savedDayKey == dayKey) savedDailyCount else 0
        if (countToday >= MAX_DAILY_REMINDERS) return FriendReminderError.DAILY_LIMIT_REACHED
        val lastSent = cooldowns[cooldownKey] ?: 0L
        if (lastSent > 0L && nowMillis - lastSent < COOLDOWN_MILLIS) return FriendReminderError.COOLDOWN_ACTIVE
        return FriendReminderError.NONE
    }

    fun hashToken(token: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(token.toByteArray(Charsets.UTF_8))
            .take(16)
            .joinToString("") { "%02x".format(it) }
    }
}

/**
 * Handles secure FCM token registration (owner-only), muted senders sync, and explicit
 * friend-to-friend money reminders stored in Firestore (`/friendReminders/{id}`).
 *
 * NOTE: Cross-device closed-app FCM push delivery from Client A -> Client B requires a
 * server-side Cloud Function trigger watching `/friendReminders/{id}` and dispatching to
 * `/users/{toUid}/fcmTokens/{tokenId}` using Firebase Admin SDKâ€”no FCM server key is ever shipped in the APK.
 */
class FriendReminderRepository private constructor(private val dbProvider: () -> FirebaseFirestore) {
    private val db: FirebaseFirestore by lazy { dbProvider() }
    constructor(db: FirebaseFirestore) : this({ db })
    constructor(context: Context) : this({
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    })

    private fun currentUid(): String? = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()

    suspend fun registerFcmToken(uid: String, token: String): Result<Unit> = runCatching {
        if (uid.isBlank() || token.isBlank()) return@runCatching
        val tokenId = FriendReminderRules.hashToken(token)
        db.collection("users").document(uid)
            .collection("fcmTokens").document(tokenId)
            .set(
                mapOf(
                    "token" to token,
                    "platform" to "android",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
                SetOptions.merge(),
            ).await()
    }

    suspend fun removeFcmToken(uid: String, token: String): Result<Unit> = runCatching {
        if (uid.isBlank() || token.isBlank()) return@runCatching
        val tokenId = FriendReminderRules.hashToken(token)
        db.collection("users").document(uid)
            .collection("fcmTokens").document(tokenId)
            .delete().await()
    }

    suspend fun setSenderMutedOnCloud(myUid: String, senderUid: String, muted: Boolean): Result<Unit> = runCatching {
        if (myUid.isBlank() || senderUid.isBlank()) return@runCatching
        val ref = db.collection("users").document(myUid)
            .collection("mutedSenders").document(senderUid)
        if (muted) {
            ref.set(
                mapOf(
                    "senderUid" to senderUid,
                    "mutedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            ref.delete().await()
        }
    }

    suspend fun sendFriendReminder(
        fromName: String,
        toUid: String,
        contextType: String,
        refEntityId: String,
        presetId: String,
        title: String,
        messageText: String,
        deepLinkRoute: String,
    ): Result<String> {
        val uid = currentUid() ?: return Result.failure(IllegalStateException("Sign in required to send a friend reminder."))
        return try {
            val reminderId = "frem_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val payload = mapOf(
                "fromUid" to uid,
                "fromName" to fromName.trim().ifBlank { "Hisab Friend" }.take(80),
                "toUid" to toUid,
                "contextType" to contextType.take(24),
                "refEntityId" to refEntityId.take(128),
                "presetId" to presetId.take(32),
                "title" to title.trim().take(100),
                "messageText" to messageText.trim().take(320),
                "deepLinkRoute" to deepLinkRoute.take(40),
                "status" to "SENT",
                "createdAtMillis" to System.currentTimeMillis(),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            db.collection("friendReminders").document(reminderId).set(payload).await()
            Result.success(reminderId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchIncomingReminders(myUid: String): Result<List<FriendReminderDoc>> {
        return try {
            val snap = db.collection("friendReminders")
                .whereEqualTo("toUid", myUid)
                .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                .limit(30)
                .get()
                .await()
            Result.success(snap.toObjects(FriendReminderDoc::class.java))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markReminderStatus(reminderId: String, status: String): Result<Unit> = runCatching {
        require(status in setOf("READ", "DISMISSED")) { "Invalid status" }
        db.collection("friendReminders").document(reminderId)
            .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
    }
}
