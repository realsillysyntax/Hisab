package com.example.data.remote
import com.zakiahasan.hisab.R

import android.content.Context
import com.example.data.local.SharedGroupAdjustmentEntity
import com.example.data.local.SharedGroupEntity
import com.example.data.local.SharedGroupExpenseEntity
import com.example.data.local.SharedGroupSettlementEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class SharedGroupsRemoteRepository private constructor(private val dbProvider: () -> FirebaseFirestore) {
    private val db: FirebaseFirestore by lazy { dbProvider() }
    constructor(db: FirebaseFirestore) : this({ db })
    constructor(context: Context) : this({
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    })

    private fun currentUid(): String? = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()

    suspend fun pushGroup(group: SharedGroupEntity, memberUids: List<String>): Result<Unit> {
        val uid = currentUid() ?: return Result.success(Unit)
        val effectiveOwner = group.ownerUid.ifBlank { uid }
        val participants = (memberUids + effectiveOwner).filter { it.isNotBlank() }.distinct()
        return try {
            val docRef = db.collection("sharedGroups").document(group.id)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val payload = hashMapOf<String, Any>(
                    "name" to group.name.take(80),
                    "currency" to group.currency.take(5),
                    "ownerUid" to effectiveOwner,
                    "ownerName" to group.ownerName.take(80),
                    "isTwoPerson" to group.isTwoPerson,
                    "memberUids" to participants,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (!snap.exists()) {
                    payload["createdAt"] = FieldValue.serverTimestamp()
                    tx.set(docRef, payload)
                } else {
                    tx.update(docRef, payload)
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pushExpense(expense: SharedGroupExpenseEntity): Result<Unit> {
        val uid = currentUid() ?: return Result.success(Unit)
        return try {
            val payload = hashMapOf<String, Any>(
                "groupId" to expense.groupId,
                "title" to expense.title.take(120),
                "paidByMemberKey" to expense.paidByMemberKey.take(128),
                "paidByName" to expense.paidByName.take(80),
                "amountMinor" to expense.amountMinor,
                "splitMode" to expense.splitMode,
                "sharesJson" to expense.sharesJson.take(4000),
                "notes" to expense.notes.take(500),
                "timestampMillis" to expense.timestampMillis,
                "createdByUid" to expense.createdByUid.ifBlank { uid },
                "createdAt" to FieldValue.serverTimestamp(),
            )
            db.collection("sharedGroups").document(expense.groupId)
                .collection("expenses").document(expense.id)
                .set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pushSettlement(settlement: SharedGroupSettlementEntity): Result<Unit> {
        val uid = currentUid() ?: return Result.success(Unit)
        return try {
            val payload = hashMapOf<String, Any>(
                "groupId" to settlement.groupId,
                "fromMemberKey" to settlement.fromMemberKey.take(128),
                "fromName" to settlement.fromName.take(80),
                "toMemberKey" to settlement.toMemberKey.take(128),
                "toName" to settlement.toName.take(80),
                "amountMinor" to settlement.amountMinor,
                "note" to settlement.note.take(300),
                "timestampMillis" to settlement.timestampMillis,
                "recordedByUid" to settlement.recordedByUid.ifBlank { uid },
                "createdAt" to FieldValue.serverTimestamp(),
            )
            db.collection("sharedGroups").document(settlement.groupId)
                .collection("settlements").document(settlement.id)
                .set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pushAdjustment(adjustment: SharedGroupAdjustmentEntity): Result<Unit> {
        val uid = currentUid() ?: return Result.success(Unit)
        return try {
            val payload = hashMapOf<String, Any>(
                "groupId" to adjustment.groupId,
                "memberKey" to adjustment.memberKey.take(128),
                "memberName" to adjustment.memberName.take(80),
                "amountDeltaMinor" to adjustment.amountDeltaMinor,
                "reason" to adjustment.reason.take(300),
                "actorUid" to adjustment.actorUid.ifBlank { uid },
                "actorName" to adjustment.actorName.take(80),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            db.collection("sharedGroups").document(adjustment.groupId)
                .collection("adjustments").document(adjustment.id)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
