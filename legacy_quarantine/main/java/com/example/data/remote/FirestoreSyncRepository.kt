package com.example.data.remote
import com.zakiahasan.hisab.R

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.data.local.AccountEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserPreferences
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class CloudTransactionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val txType: String = "EXPENSE",
    val amountMinor: Long = 0L,
    val originalCurrency: String = "BDT",
    val reportingAmountMinor: Long = 0L,
    val reportingCurrency: String = "BDT",
    val exchangeRate: String = "1.00",
    val categoryId: String? = null,
    val accountId: String = "",
    val toAccountId: String? = null,
    val txTimestampMillis: Long = 0L,
    val description: String = "",
    val merchant: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

class FirestoreSyncRepository private constructor(private val dbProvider: () -> FirebaseFirestore) {
    private val db: FirebaseFirestore by lazy { dbProvider() }
    constructor(db: FirebaseFirestore) : this({ db })
    constructor(context: Context) : this({
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    })

    private fun requireUserId(): String =
        runCatching { Firebase.auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Google Sign-In required before accessing cloud sync.")

    private fun safeDocId(raw: String): String = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)

    data class RemoteAppearanceSnapshot(
        val appliedThemeId: String? = null,
        val unlockedThemeIds: Set<String> = emptySet(),
        val selectedFontId: String? = null,
        val unlockedFontIds: Set<String> = emptySet(),
        val experienceProfile: String? = null,
        val experienceProfileUpdatedAt: Long = 0L,
    )

    suspend fun syncProfile(prefs: UserPreferences, displayName: String?): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val existing = ref.get().await()
            val themeList = prefs.unlockedThemeIds.sorted().take(20)
            val fontList = prefs.unlockedFontIds.sorted().take(20)
            if (existing.exists()) {
                val updateMap = mutableMapOf<String, Any?>(
                    "displayName" to displayName?.take(100),
                    "languageCode" to prefs.language.code,
                    "defaultCurrency" to prefs.defaultCurrency.take(5),
                    "themeMode" to prefs.themeMode.key,
                    "appliedThemeId" to prefs.appliedThemeId.key,
                    "selectedFontId" to prefs.selectedFontId.key,
                    "unlockedThemeIds" to themeList,
                    "unlockedFontIds" to fontList,
                    "experienceProfile" to prefs.experienceProfile.key,
                    "experienceProfileUpdatedAt" to prefs.experienceProfileUpdatedAt.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to displayName?.take(100),
                    "languageCode" to prefs.language.code,
                    "defaultCurrency" to prefs.defaultCurrency.take(5),
                    "themeMode" to prefs.themeMode.key,
                    "appliedThemeId" to prefs.appliedThemeId.key,
                    "selectedFontId" to prefs.selectedFontId.key,
                    "unlockedThemeIds" to themeList,
                    "unlockedFontIds" to fontList,
                    "experienceProfile" to prefs.experienceProfile.key,
                    "experienceProfileUpdatedAt" to prefs.experienceProfileUpdatedAt.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchAppearancePreferences(): Result<RemoteAppearanceSnapshot> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) return Result.success(RemoteAppearanceSnapshot())
            @Suppress("UNCHECKED_CAST")
            val themes = (snap.get("unlockedThemeIds") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()
            @Suppress("UNCHECKED_CAST")
            val fonts = (snap.get("unlockedFontIds") as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()
            Result.success(
                RemoteAppearanceSnapshot(
                    appliedThemeId = snap.getString("appliedThemeId"),
                    unlockedThemeIds = themes,
                    selectedFontId = snap.getString("selectedFontId"),
                    unlockedFontIds = fonts,
                    experienceProfile = snap.getString("experienceProfile"),
                    experienceProfileUpdatedAt = snap.getLong("experienceProfileUpdatedAt") ?: 0L,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushAccount(account: AccountEntity): Result<Unit> {
        var docPath = "users/unauthenticated/accounts/${account.id}"
        return try {
            val uid = requireUserId()
            val id = safeDocId(account.id)
            val ref = db.collection("users").document(uid).collection("accounts").document(id)
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "name" to account.name.take(80),
                        "accountType" to account.accountType,
                        "currency" to account.currency.take(5),
                        "openingBalanceMinor" to account.openingBalanceMinor,
                        "creditLimitMinor" to account.creditLimitMinor.coerceAtLeast(0L),
                        "archived" to account.archived,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "name" to account.name.take(80),
                        "accountType" to account.accountType,
                        "currency" to account.currency.take(5),
                        "openingBalanceMinor" to account.openingBalanceMinor,
                        "creditLimitMinor" to account.creditLimitMinor.coerceAtLeast(0L),
                        "archived" to account.archived,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushTransaction(tx: TransactionEntity): Result<Unit> {
        var docPath = "users/unauthenticated/transactions/${tx.id}"
        return try {
            val uid = requireUserId()
            val id = safeDocId(tx.id)
            val ref = db.collection("users").document(uid).collection("transactions").document(id)
            docPath = ref.path
            val existing = ref.get().await()
            val baseFields = mutableMapOf<String, Any?>(
                "txType" to tx.txType,
                "amountMinor" to tx.amountMinor.coerceAtLeast(0L),
                "originalCurrency" to tx.originalCurrency.take(5),
                "reportingAmountMinor" to tx.reportingAmountMinor.coerceAtLeast(0L),
                "reportingCurrency" to tx.reportingCurrency.take(5),
                "exchangeRate" to tx.exchangeRate.take(24).ifBlank { "1.00" },
                "categoryId" to tx.categoryId?.take(128),
                "accountId" to tx.accountId.take(128),
                "toAccountId" to tx.toAccountId?.take(128),
                "txTimestampMillis" to tx.txTimestampMillis.coerceAtLeast(1L),
                "description" to tx.description.take(240),
                "merchant" to tx.merchant.take(120),
                "notes" to tx.notes.take(1000),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }.toMutableMap()

            if (existing.exists()) {
                ref.update(baseFields).await()
            } else {
                baseFields["userId"] = uid
                baseFields["createdAt"] = FieldValue.serverTimestamp()
                ref.set(baseFields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(txId: String): Result<Unit> {
        var docPath = "users/unauthenticated/transactions/$txId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("transactions").document(safeDocId(txId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushBudget(budget: BudgetEntity): Result<Unit> {
        var docPath = "users/unauthenticated/budgets/${budget.id}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("budgets").document(safeDocId(budget.id))
            docPath = ref.path
            val existing = ref.get().await()
            val map = mutableMapOf<String, Any?>(
                "name" to budget.name.take(80),
                "categoryId" to budget.categoryId?.take(128),
                "period" to budget.period,
                "limitMinor" to budget.limitMinor.coerceAtLeast(0L),
                "assignedMinor" to budget.assignedMinor.coerceAtLeast(0L),
                "groupType" to budget.groupType,
                "rollover" to budget.rollover,
                "startDateMillis" to budget.startDateMillis,
                "endDateMillis" to budget.endDateMillis,
                "notes" to budget.notes.take(500),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }.toMutableMap()
            if (existing.exists()) {
                ref.update(map).await()
            } else {
                map["userId"] = uid
                map["createdAt"] = FieldValue.serverTimestamp()
                ref.set(map).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushJournal(entry: JournalEntryEntity): Result<Unit> {
        var docPath = "users/unauthenticated/journal/${entry.id}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("journal").document(safeDocId(entry.id))
            docPath = ref.path
            val existing = ref.get().await()
            val map = mutableMapOf<String, Any>(
                "title" to entry.title.take(160).ifBlank { "Note" },
                "content" to entry.content.take(4000),
                "mood" to entry.mood.take(32),
                "entryDateMillis" to entry.entryDateMillis.coerceAtLeast(1L),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (existing.exists()) {
                ref.update(map).await()
            } else {
                map["userId"] = uid
                map["createdAt"] = FieldValue.serverTimestamp()
                ref.set(map).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchTransactions(): Result<List<TransactionEntity>> {
        var path = "users/unauthenticated/transactions"
        return try {
            val uid = requireUserId()
            path = "users/$uid/transactions"
            val snap = db.collection("users").document(uid).collection("transactions").get().await()
            val items = snap.documents.mapNotNull { doc ->
                val obj = doc.toObject(CloudTransactionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: return@mapNotNull null
                TransactionEntity(
                    id = doc.id,
                    txType = obj.txType,
                    amountMinor = obj.amountMinor,
                    originalCurrency = obj.originalCurrency,
                    reportingAmountMinor = obj.reportingAmountMinor,
                    reportingCurrency = obj.reportingCurrency,
                    exchangeRate = obj.exchangeRate,
                    categoryId = obj.categoryId,
                    accountId = obj.accountId,
                    toAccountId = obj.toAccountId,
                    txTimestampMillis = if (obj.txTimestampMillis > 0L) obj.txTimestampMillis else System.currentTimeMillis(),
                    description = obj.description,
                    merchant = obj.merchant,
                    notes = obj.notes,
                    syncState = "SYNCED",
                    createdAtMillis = obj.createdAt?.toDate()?.time ?: obj.txTimestampMillis,
                    updatedAtMillis = obj.updatedAt?.toDate()?.time ?: obj.txTimestampMillis,
                )
            }
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserCloudRoot(): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
