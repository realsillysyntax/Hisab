package com.zakiahasan.hisab.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.core.HisabIdGenerator
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.util.UUID

enum class MonitoringScope(val key: String) {
    SHARED_GROUPS("SHARED_GROUPS"),
    SHARED_BUDGETS("SHARED_BUDGETS"),
    SHARED_SUMMARIES("SHARED_SUMMARIES");

    companion object {
        val allKeys: Set<String> = entries.map { it.key }.toSet()
        fun fromKey(raw: String): MonitoringScope? = entries.firstOrNull { it.key == raw }
    }
}

@Keep
@IgnoreExtraProperties
data class PublicProfileDoc(
    @DocumentId val uid: String = "",
    val hisabId: String = "",
    val displayName: String = "",
    val photoDataUri: String = "",
    val monitoringEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FriendRequestDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromHisabId: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val toHisabId: String = "",
    val toName: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED, CANCELLED
    val participants: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FriendshipDoc(
    @DocumentId val id: String = "",
    val users: List<String> = emptyList(),
    val uid1: String = "",
    val uid1Name: String = "",
    val uid1HisabId: String = "",
    val uid1PhotoDataUri: String = "",
    val uid2: String = "",
    val uid2Name: String = "",
    val uid2HisabId: String = "",
    val uid2PhotoDataUri: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun peerUid(myUid: String): String = if (uid1 == myUid) uid2 else uid1
    fun peerName(myUid: String): String = if (uid1 == myUid) uid2Name else uid1Name
    fun peerHisabId(myUid: String): String = if (uid1 == myUid) uid2HisabId else uid1HisabId
    fun peerPhotoDataUri(myUid: String): String = if (uid1 == myUid) uid2PhotoDataUri else uid1PhotoDataUri
}

@Keep
@IgnoreExtraProperties
data class BlockDoc(
    @DocumentId val id: String = "",
    val blockerUid: String = "",
    val blockedUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MonitoringRequestDoc(
    @DocumentId val id: String = "",
    val viewerUid: String = "",
    val viewerName: String = "",
    val viewerHisabId: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val ownerHisabId: String = "",
    val requestedScopes: List<String> = emptyList(),
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED, REVOKED
    val participants: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MonitoringGrantDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val ownerHisabId: String = "",
    val viewerUid: String = "",
    val viewerName: String = "",
    val viewerHisabId: String = "",
    val scopes: List<String> = emptyList(),
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MonitoringLogDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val viewerUid: String = "",
    val viewerName: String = "",
    val actorUid: String = "",
    val action: String = "", // REQUESTED, GRANTED, UPDATED, REVOKED, VIEWED, MONITORING_DISABLED
    val scopes: List<String> = emptyList(),
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class SharedScopeSnapshot(
    val ownerUid: String = "",
    val ownerName: String = "",
    val scopes: List<String> = emptyList(),
    val groupsSummary: String? = null,
    val budgetsSummary: String? = null,
    val periodSummary: String? = null,
)

data class SocialUiSnapshot(
    val myHisabId: String = "",
    val friends: List<FriendshipDoc> = emptyList(),
    val incomingFriendRequests: List<FriendRequestDoc> = emptyList(),
    val outgoingFriendRequests: List<FriendRequestDoc> = emptyList(),
    val blockedUsers: List<BlockDoc> = emptyList(),
    val incomingMonitoringRequests: List<MonitoringRequestDoc> = emptyList(),
    val outgoingMonitoringRequests: List<MonitoringRequestDoc> = emptyList(),
    val myGrantsToViewers: List<MonitoringGrantDoc> = emptyList(),
    val grantsICanView: List<MonitoringGrantDoc> = emptyList(),
    val auditLogs: List<MonitoringLogDoc> = emptyList(),
    val isLoading: Boolean = false,
)

enum class SocialValidationError {
    NONE,
    SELF_ACTION,
    BLOCKED,
    ALREADY_FRIENDS,
    PENDING_OUTGOING,
    PENDING_INCOMING,
    RATE_LIMITED,
    MONITORING_DISABLED,
    NOT_FRIENDS,
    NO_SCOPES_SELECTED,
}

object SocialDomainRules {
    fun canonicalPairId(uidA: String, uidB: String): String =
        if (uidA <= uidB) "${uidA}_$uidB" else "${uidB}_$uidA"

    fun requestDocId(fromUid: String, toUid: String): String = "${fromUid}_$toUid"
    fun blockDocId(blockerUid: String, blockedUid: String): String = "${blockerUid}_$blockedUid"
    fun grantDocId(ownerUid: String, viewerUid: String): String = "${ownerUid}_$viewerUid"

    fun sanitizeScopes(scopes: Collection<String>): List<String> =
        scopes.map { it.trim().uppercase() }
            .filter { it in MonitoringScope.allKeys }
            .distinct()

    fun validateFriendRequest(
        myUid: String,
        targetUid: String,
        friendUids: Set<String>,
        blockedEitherWay: Boolean,
        pendingOutgoingUids: Set<String> = emptySet(),
        pendingIncomingUids: Set<String> = emptySet(),
    ): SocialValidationError = when {
        myUid.isBlank() || targetUid.isBlank() || myUid == targetUid -> SocialValidationError.SELF_ACTION
        blockedEitherWay -> SocialValidationError.BLOCKED
        targetUid in friendUids -> SocialValidationError.ALREADY_FRIENDS
        targetUid in pendingOutgoingUids -> SocialValidationError.PENDING_OUTGOING
        targetUid in pendingIncomingUids -> SocialValidationError.PENDING_INCOMING
        else -> SocialValidationError.NONE
    }

    fun validateMonitoringRequest(
        myUid: String,
        targetProfile: PublicProfileDoc,
        friendUids: Set<String>,
        blockedEitherWay: Boolean,
        requestedScopes: Collection<String>,
    ): SocialValidationError {
        val cleanScopes = sanitizeScopes(requestedScopes)
        return when {
            myUid.isBlank() || targetProfile.uid == myUid -> SocialValidationError.SELF_ACTION
            blockedEitherWay -> SocialValidationError.BLOCKED
            targetProfile.uid !in friendUids -> SocialValidationError.NOT_FRIENDS
            !targetProfile.monitoringEnabled -> SocialValidationError.MONITORING_DISABLED
            cleanScopes.isEmpty() -> SocialValidationError.NO_SCOPES_SELECTED
            else -> SocialValidationError.NONE
        }
    }
}

class SocialRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUid(): String =
        Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Google Sign-In required for social features.")

    suspend fun ensureHisabIdAndProfile(
        displayName: String,
        photoDataUri: String,
        monitoringEnabled: Boolean,
        localCachedId: String = "",
    ): Result<String> = runCatching {
        val uid = requireUid()
        val existingPublic = db.collection("publicProfiles").document(uid).get().await()
        val existingId = existingPublic.getString("hisabId")?.takeIf { it.isNotBlank() }
            ?: localCachedId.takeIf { HisabIdGenerator.isValidFormat(it) }

        val cleanName = displayName.trim().ifBlank {
            Firebase.auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Hisab User"
        }.take(100)

        if (!existingId.isNullOrBlank()) {
            val normalized = HisabIdGenerator.normalize(existingId)
            val idRef = db.collection("hisabIds").document(normalized)
            val pubRef = db.collection("publicProfiles").document(uid)
            db.runTransaction { tx ->
                val idSnap = tx.get(idRef)
                if (!idSnap.exists()) {
                    tx.set(idRef, mapOf(
                        "hisabId" to normalized,
                        "uid" to uid,
                        "claimedAt" to FieldValue.serverTimestamp(),
                    ))
                }
                tx.set(
                    pubRef,
                    mapOf(
                        "uid" to uid,
                        "hisabId" to normalized,
                        "displayName" to cleanName,
                        "photoDataUri" to photoDataUri,
                        "monitoringEnabled" to monitoringEnabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                    SetOptions.merge(),
                )
            }.await()
            return@runCatching normalized
        }

        repeat(6) {
            val candidate = HisabIdGenerator.generate()
            val idRef = db.collection("hisabIds").document(candidate)
            val pubRef = db.collection("publicProfiles").document(uid)
            val claimed = db.runTransaction { tx ->
                val idSnap = tx.get(idRef)
                if (idSnap.exists()) {
                    false
                } else {
                    tx.set(
                        idRef,
                        mapOf(
                            "hisabId" to candidate,
                            "uid" to uid,
                            "claimedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    tx.set(
                        pubRef,
                        mapOf(
                            "uid" to uid,
                            "hisabId" to candidate,
                            "displayName" to cleanName,
                            "photoDataUri" to photoDataUri,
                            "monitoringEnabled" to monitoringEnabled,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                        SetOptions.merge(),
                    )
                    true
                }
            }.await()
            if (claimed) return@runCatching candidate
        }
        error("Unable to allocate unique Hisab ID. Please retry.")
    }

    suspend fun lookupUserByHisabId(rawId: String): Result<PublicProfileDoc?> = runCatching {
        val uid = requireUid()
        val clean = HisabIdGenerator.normalize(rawId)
        if (!HisabIdGenerator.isValidFormat(clean)) return@runCatching null
        val idSnap = db.collection("hisabIds").document(clean).get().await()
        val targetUid = idSnap.getString("uid") ?: return@runCatching null
        if (targetUid == uid) return@runCatching null
        val myBlock = db.collection("blocks").document(SocialDomainRules.blockDocId(uid, targetUid)).get().await()
        val theirBlock = db.collection("blocks").document(SocialDomainRules.blockDocId(targetUid, uid)).get().await()
        if (myBlock.exists() || theirBlock.exists()) return@runCatching null
        val pubSnap = db.collection("publicProfiles").document(targetUid).get().await()
        pubSnap.toObject(PublicProfileDoc::class.java)
    }

    private val recentFriendRequestTimestamps = mutableListOf<Long>()

    private fun checkAndRecordRequestRateLimit(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val windowStart = nowMillis - REQUEST_RATE_WINDOW_MS
        recentFriendRequestTimestamps.removeAll { it < windowStart }
        if (recentFriendRequestTimestamps.size >= MAX_REQUESTS_PER_WINDOW) return false
        recentFriendRequestTimestamps.add(nowMillis)
        return true
    }

    suspend fun sendFriendRequest(myProfile: PublicProfileDoc, target: PublicProfileDoc): Result<Unit> = runCatching {
        val uid = requireUid()
        if (!checkAndRecordRequestRateLimit()) {
            throw IllegalStateException(SocialValidationError.RATE_LIMITED.name)
        }
        val friends = fetchMyFriends(uid).map { it.peerUid(uid) }.toSet()
        val blocked = isBlockedEitherWay(uid, target.uid)
        val outgoingSnap = db.collection("friendRequests").document(SocialDomainRules.requestDocId(uid, target.uid)).get().await()
        val incomingSnap = db.collection("friendRequests").document(SocialDomainRules.requestDocId(target.uid, uid)).get().await()
        val pendingOutgoing = if (outgoingSnap.exists() && outgoingSnap.getString("status") == "PENDING") setOf(target.uid) else emptySet()
        val pendingIncoming = if (incomingSnap.exists() && incomingSnap.getString("status") == "PENDING") setOf(target.uid) else emptySet()
        val validation = SocialDomainRules.validateFriendRequest(
            myUid = uid,
            targetUid = target.uid,
            friendUids = friends,
            blockedEitherWay = blocked,
            pendingOutgoingUids = pendingOutgoing,
            pendingIncomingUids = pendingIncoming,
        )
        require(validation == SocialValidationError.NONE) { validation.name }

        val docId = SocialDomainRules.requestDocId(uid, target.uid)
        val reqRef = db.collection("friendRequests").document(docId)
        if (outgoingSnap.exists() && outgoingSnap.getString("status") != "PENDING") {
            reqRef.delete().await()
        }
        reqRef.set(
            mapOf(
                "fromUid" to uid,
                "fromHisabId" to myProfile.hisabId.take(12),
                "fromName" to myProfile.displayName.take(100),
                "toUid" to target.uid,
                "toHisabId" to target.hisabId.take(12),
                "toName" to target.displayName.take(100),
                "status" to "PENDING",
                "participants" to listOf(uid, target.uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun respondFriendRequest(req: FriendRequestDoc, accept: Boolean): Result<Unit> = runCatching {
        val uid = requireUid()
        require(req.toUid == uid) { "Only recipient can respond." }
        val reqRef = db.collection("friendRequests").document(req.id)
        if (!accept) {
            reqRef.update(
                mapOf(
                    "status" to "REJECTED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            return@runCatching
        }
        val myPub = db.collection("publicProfiles").document(uid).get().await().toObject(PublicProfileDoc::class.java)
        val fromPub = db.collection("publicProfiles").document(req.fromUid).get().await().toObject(PublicProfileDoc::class.java)
        val (u1, u2) = if (req.fromUid <= uid) req.fromUid to uid else uid to req.fromUid
        val edgeId = SocialDomainRules.canonicalPairId(req.fromUid, uid)
        val u1Pub = if (u1 == uid) myPub else fromPub
        val u2Pub = if (u2 == uid) myPub else fromPub

        db.runBatch { batch ->
            batch.update(
                reqRef,
                mapOf(
                    "status" to "ACCEPTED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                db.collection("friendships").document(edgeId),
                mapOf(
                    "users" to listOf(u1, u2),
                    "uid1" to u1,
                    "uid1Name" to (u1Pub?.displayName ?: if (u1 == req.fromUid) req.fromName else req.toName),
                    "uid1HisabId" to (u1Pub?.hisabId ?: if (u1 == req.fromUid) req.fromHisabId else req.toHisabId),
                    "uid1PhotoDataUri" to (u1Pub?.photoDataUri ?: ""),
                    "uid2" to u2,
                    "uid2Name" to (u2Pub?.displayName ?: if (u2 == req.fromUid) req.fromName else req.toName),
                    "uid2HisabId" to (u2Pub?.hisabId ?: if (u2 == req.fromUid) req.fromHisabId else req.toHisabId),
                    "uid2PhotoDataUri" to (u2Pub?.photoDataUri ?: ""),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
        }.await()
    }

    suspend fun cancelFriendRequest(reqId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("friendRequests").document(reqId).delete().await()
    }

    suspend fun unfriend(friendUid: String): Result<Unit> = runCatching {
        val uid = requireUid()
        val edgeId = SocialDomainRules.canonicalPairId(uid, friendUid)
        val grant1 = SocialDomainRules.grantDocId(uid, friendUid)
        val grant2 = SocialDomainRules.grantDocId(friendUid, uid)
        db.runBatch { batch ->
            batch.delete(db.collection("friendships").document(edgeId))
            batch.delete(db.collection("monitoringGrants").document(grant1))
            batch.delete(db.collection("monitoringGrants").document(grant2))
        }.await()
    }

    suspend fun blockUser(targetUid: String): Result<Unit> = runCatching {
        val uid = requireUid()
        require(uid != targetUid) { "Cannot block yourself." }
        val blockId = SocialDomainRules.blockDocId(uid, targetUid)
        val edgeId = SocialDomainRules.canonicalPairId(uid, targetUid)
        val reqOut = SocialDomainRules.requestDocId(uid, targetUid)
        val reqIn = SocialDomainRules.requestDocId(targetUid, uid)
        val g1 = SocialDomainRules.grantDocId(uid, targetUid)
        val g2 = SocialDomainRules.grantDocId(targetUid, uid)
        db.runBatch { batch ->
            batch.set(
                db.collection("blocks").document(blockId),
                mapOf(
                    "blockerUid" to uid,
                    "blockedUid" to targetUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.delete(db.collection("friendships").document(edgeId))
            batch.delete(db.collection("friendRequests").document(reqOut))
            batch.delete(db.collection("friendRequests").document(reqIn))
            batch.delete(db.collection("monitoringGrants").document(g1))
            batch.delete(db.collection("monitoringGrants").document(g2))
        }.await()
    }

    private companion object {
        const val REQUEST_RATE_WINDOW_MS = 10 * 60 * 1000L // 10 minutes
        const val MAX_REQUESTS_PER_WINDOW = 10
    }

    suspend fun unblockUser(targetUid: String): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("blocks").document(SocialDomainRules.blockDocId(uid, targetUid)).delete().await()
    }

    suspend fun sendMonitoringRequest(
        myProfile: PublicProfileDoc,
        target: PublicProfileDoc,
        scopes: List<String>,
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanScopes = SocialDomainRules.sanitizeScopes(scopes)
        val friendUids = fetchMyFriends(uid).map { it.peerUid(uid) }.toSet()
        val blocked = isBlockedEitherWay(uid, target.uid)
        val validation = SocialDomainRules.validateMonitoringRequest(uid, target, friendUids, blocked, cleanScopes)
        require(validation == SocialValidationError.NONE) { "Monitoring request blocked: $validation" }

        val reqId = SocialDomainRules.requestDocId(uid, target.uid)
        val reqRef = db.collection("monitoringRequests").document(reqId)
        val existingReq = reqRef.get().await()
        if (existingReq.exists() && existingReq.getString("status") != "PENDING") {
            reqRef.delete().await()
        }
        reqRef.set(
            mapOf(
                "viewerUid" to uid,
                "viewerName" to myProfile.displayName.take(100),
                "viewerHisabId" to myProfile.hisabId.take(12),
                "ownerUid" to target.uid,
                "ownerName" to target.displayName.take(100),
                "ownerHisabId" to target.hisabId.take(12),
                "requestedScopes" to cleanScopes,
                "status" to "PENDING",
                "participants" to listOf(uid, target.uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        appendAuditLog(
            ownerUid = target.uid,
            viewerUid = uid,
            viewerName = myProfile.displayName,
            actorUid = uid,
            action = "REQUESTED",
            scopes = cleanScopes,
            note = "Requested read-only monitoring access",
        )
    }

    suspend fun approveMonitoringRequest(
        req: MonitoringRequestDoc,
        approvedScopes: List<String>,
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        require(req.ownerUid == uid) { "Only owner can approve monitoring request." }
        val cleanScopes = SocialDomainRules.sanitizeScopes(approvedScopes)
        require(cleanScopes.isNotEmpty()) { "Select at least one permission scope." }
        val grantId = SocialDomainRules.grantDocId(uid, req.viewerUid)
        db.runBatch { batch ->
            batch.update(
                db.collection("monitoringRequests").document(req.id),
                mapOf(
                    "status" to "APPROVED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                db.collection("monitoringGrants").document(grantId),
                mapOf(
                    "ownerUid" to uid,
                    "ownerName" to req.ownerName,
                    "ownerHisabId" to req.ownerHisabId,
                    "viewerUid" to req.viewerUid,
                    "viewerName" to req.viewerName,
                    "viewerHisabId" to req.viewerHisabId,
                    "scopes" to cleanScopes,
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }.await()
        appendAuditLog(
            ownerUid = uid,
            viewerUid = req.viewerUid,
            viewerName = req.viewerName,
            actorUid = uid,
            action = "GRANTED",
            scopes = cleanScopes,
            note = "Approved read-only access",
        )
    }

    suspend fun rejectMonitoringRequest(req: MonitoringRequestDoc): Result<Unit> = runCatching {
        val uid = requireUid()
        require(req.ownerUid == uid) { "Only owner can reject monitoring request." }
        db.collection("monitoringRequests").document(req.id).update(
            mapOf("status" to "REJECTED", "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun updateGrantScopes(grant: MonitoringGrantDoc, newScopes: List<String>): Result<Unit> = runCatching {
        val uid = requireUid()
        require(grant.ownerUid == uid) { "Only owner can modify grant scopes." }
        val clean = SocialDomainRules.sanitizeScopes(newScopes)
        if (clean.isEmpty()) {
            revokeGrant(grant).getOrThrow()
            return@runCatching
        }
        db.collection("monitoringGrants").document(grant.id).update(
            mapOf(
                "scopes" to clean,
                "active" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        appendAuditLog(
            ownerUid = uid,
            viewerUid = grant.viewerUid,
            viewerName = grant.viewerName,
            actorUid = uid,
            action = "UPDATED",
            scopes = clean,
            note = "Updated shared scopes",
        )
    }

    suspend fun revokeGrant(grant: MonitoringGrantDoc): Result<Unit> = runCatching {
        val uid = requireUid()
        require(grant.ownerUid == uid) { "Only owner can revoke access." }
        db.collection("monitoringGrants").document(grant.id).delete().await()
        appendAuditLog(
            ownerUid = uid,
            viewerUid = grant.viewerUid,
            viewerName = grant.viewerName,
            actorUid = uid,
            action = "REVOKED",
            scopes = grant.scopes,
            note = "Owner revoked read-only access",
        )
    }

    suspend fun disableMonitoringAndRevokeAll(): Result<Unit> = runCatching {
        val uid = requireUid()
        db.collection("publicProfiles").document(uid)
            .update(mapOf("monitoringEnabled" to false, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        val grantsSnap = db.collection("monitoringGrants").whereEqualTo("ownerUid", uid).get().await()
        if (!grantsSnap.isEmpty) {
            db.runBatch { batch ->
                grantsSnap.documents.forEach { batch.delete(it.reference) }
            }.await()
            appendAuditLog(
                ownerUid = uid,
                viewerUid = uid,
                viewerName = "All Viewers",
                actorUid = uid,
                action = "MONITORING_DISABLED",
                scopes = emptyList(),
                note = "Monitoring disabled by owner; all active grants revoked",
            )
        }
    }

    suspend fun publishScopedSharedSummary(
        groupsSummary: String,
        budgetsSummary: String,
        periodSummary: String,
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val root = db.collection("sharedViews").document(uid).collection("scopes")
        db.runBatch { batch ->
            batch.set(
                root.document(MonitoringScope.SHARED_GROUPS.key),
                mapOf("ownerUid" to uid, "summary" to groupsSummary.take(1200), "updatedAt" to FieldValue.serverTimestamp()),
            )
            batch.set(
                root.document(MonitoringScope.SHARED_BUDGETS.key),
                mapOf("ownerUid" to uid, "summary" to budgetsSummary.take(1200), "updatedAt" to FieldValue.serverTimestamp()),
            )
            batch.set(
                root.document(MonitoringScope.SHARED_SUMMARIES.key),
                mapOf("ownerUid" to uid, "summary" to periodSummary.take(1200), "updatedAt" to FieldValue.serverTimestamp()),
            )
        }.await()
    }

    suspend fun fetchPermittedSharedView(grant: MonitoringGrantDoc): Result<SharedScopeSnapshot> = runCatching {
        val uid = requireUid()
        require(grant.viewerUid == uid && grant.active) { "Access not permitted." }
        val root = db.collection("sharedViews").document(grant.ownerUid).collection("scopes")
        var groups: String? = null
        var budgets: String? = null
        var period: String? = null
        for (scopeKey in SocialDomainRules.sanitizeScopes(grant.scopes)) {
            val snap = root.document(scopeKey).get().await()
            val text = snap.getString("summary")
            when (scopeKey) {
                MonitoringScope.SHARED_GROUPS.key -> groups = text
                MonitoringScope.SHARED_BUDGETS.key -> budgets = text
                MonitoringScope.SHARED_SUMMARIES.key -> period = text
            }
        }
        appendAuditLog(
            ownerUid = grant.ownerUid,
            viewerUid = uid,
            viewerName = grant.viewerName,
            actorUid = uid,
            action = "VIEWED",
            scopes = grant.scopes,
            note = "Viewed permitted shared scopes",
        )
        SharedScopeSnapshot(
            ownerUid = grant.ownerUid,
            ownerName = grant.ownerName,
            scopes = grant.scopes,
            groupsSummary = groups,
            budgetsSummary = budgets,
            periodSummary = period,
        )
    }

    suspend fun loadSocialState(cachedHisabId: String = ""): Result<SocialUiSnapshot> = runCatching {
        val uid = requireUid()
        val pubSnap = db.collection("publicProfiles").document(uid).get().await()
        val hisabId = pubSnap.getString("hisabId") ?: cachedHisabId
        val friends = fetchMyFriends(uid)
        val reqSnap = db.collection("friendRequests")
            .whereArrayContains("participants", uid)
            .get()
            .await()
        val allReqs = reqSnap.toObjects(FriendRequestDoc::class.java)
        val incomingReqs = allReqs.filter { it.toUid == uid && it.status == "PENDING" }
        val outgoingReqs = allReqs.filter { it.fromUid == uid && it.status == "PENDING" }

        val blocks = db.collection("blocks")
            .whereEqualTo("blockerUid", uid)
            .get()
            .await()
            .toObjects(BlockDoc::class.java)

        val monReqs = db.collection("monitoringRequests")
            .whereArrayContains("participants", uid)
            .get()
            .await()
            .toObjects(MonitoringRequestDoc::class.java)
        val incomingMon = monReqs.filter { it.ownerUid == uid && it.status == "PENDING" }
        val outgoingMon = monReqs.filter { it.viewerUid == uid && it.status == "PENDING" }

        val myGrants = db.collection("monitoringGrants")
            .whereEqualTo("ownerUid", uid)
            .get()
            .await()
            .toObjects(MonitoringGrantDoc::class.java)
            .filter { it.active }

        val grantsICanView = db.collection("monitoringGrants")
            .whereEqualTo("viewerUid", uid)
            .get()
            .await()
            .toObjects(MonitoringGrantDoc::class.java)
            .filter { it.active }

        val ownerLogs = db.collection("monitoringLogs")
            .whereEqualTo("ownerUid", uid)
            .limit(100)
            .get()
            .await()
            .toObjects(MonitoringLogDoc::class.java)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            .take(30)

        SocialUiSnapshot(
            myHisabId = hisabId,
            friends = friends,
            incomingFriendRequests = incomingReqs,
            outgoingFriendRequests = outgoingReqs,
            blockedUsers = blocks,
            incomingMonitoringRequests = incomingMon,
            outgoingMonitoringRequests = outgoingMon,
            myGrantsToViewers = myGrants,
            grantsICanView = grantsICanView,
            auditLogs = ownerLogs,
            isLoading = false,
        )
    }

    private suspend fun fetchMyFriends(uid: String): List<FriendshipDoc> {
        return db.collection("friendships")
            .whereArrayContains("users", uid)
            .get()
            .await()
            .toObjects(FriendshipDoc::class.java)
    }

    private suspend fun isBlockedEitherWay(uidA: String, uidB: String): Boolean {
        val b1 = db.collection("blocks").document(SocialDomainRules.blockDocId(uidA, uidB)).get().await()
        val b2 = db.collection("blocks").document(SocialDomainRules.blockDocId(uidB, uidA)).get().await()
        return b1.exists() || b2.exists()
    }

    private suspend fun appendAuditLog(
        ownerUid: String,
        viewerUid: String,
        viewerName: String,
        actorUid: String,
        action: String,
        scopes: List<String>,
        note: String,
    ) {
        val id = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        db.collection("monitoringLogs").document(id).set(
            mapOf(
                "ownerUid" to ownerUid,
                "viewerUid" to viewerUid,
                "viewerName" to viewerName.take(100),
                "actorUid" to actorUid,
                "action" to action,
                "scopes" to scopes,
                "note" to note.take(300),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }
}
