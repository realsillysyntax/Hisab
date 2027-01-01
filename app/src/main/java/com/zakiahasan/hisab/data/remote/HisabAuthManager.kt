package com.zakiahasan.hisab.data.remote

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.core.ProfilePictureHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Pure JVM helper ensuring side-effect sync batches (Hisab ID claim, social refresh, FCM sync)
 * execute at most once per active signed-in session UID, preventing duplicate triggers from
 * overlapping AuthStateListener and UI callbacks.
 */
class AuthSyncTracker {
    @Volatile
    var lastSyncedUid: String? = null
        private set

    fun isSameUser(uid: String?): Boolean = uid != null && uid == lastSyncedUid

    fun markSyncedIfNew(uid: String): Boolean {
        if (uid.isBlank() || uid == lastSyncedUid) return false
        lastSyncedUid = uid
        return true
    }

    fun clear() {
        lastSyncedUid = null
    }
}

object HisabAuthManager {
    val auth: FirebaseAuth get() = Firebase.auth
    val currentUser: FirebaseUser? get() = Firebase.auth.currentUser

    private val interactiveSignInInFlight = AtomicBoolean(false)
    private val autoSignInInFlight = AtomicBoolean(false)

    @Volatile
    var lastCredentialPhotoUrl: String? = null
        private set

    @Volatile
    private var lastCredentialPhotoUid: String? = null

    /**
     * Returns the in-memory Credential Manager photo URL only when it is either unassociated
     * (in the brief window before FirebaseUser UID returns) or matches [uid].
     */
    fun lastCredentialPhotoUrlFor(uid: String?): String? {
        val url = lastCredentialPhotoUrl ?: return null
        val ownerUid = lastCredentialPhotoUid
        if (ownerUid == null || uid == null || ownerUid == uid) return url
        return null
    }

    private fun recordCredentialPhoto(url: String?, uid: String? = null) {
        lastCredentialPhotoUrl = ProfilePictureHelper.normalizeGooglePhotoUrl(url)
        lastCredentialPhotoUid = if (lastCredentialPhotoUrl != null) uid else null
    }

    private fun clearCredentialPhoto() {
        lastCredentialPhotoUrl = null
        lastCredentialPhotoUid = null
    }

    private fun isOAuthConfigMismatchMessage(raw: String): Boolean =
        raw.contains("28444") ||
            raw.contains("28442") ||
            raw.contains("12500") ||
            raw.contains("10:") ||
            raw.contains("DEVELOPER_ERROR", ignoreCase = true) ||
            raw.contains("developer console", ignoreCase = true) ||
            raw.contains("misconfigured", ignoreCase = true) ||
            raw.contains("not registered", ignoreCase = true) ||
            raw.contains("signature", ignoreCase = true) ||
            raw.contains("configuration", ignoreCase = true) ||
            raw.contains("not set up", ignoreCase = true) ||
            raw.contains("whitelisted", ignoreCase = true) ||
            raw.contains("oauth", ignoreCase = true) ||
            raw.contains("fingerprint", ignoreCase = true) ||
            raw.contains("sha-1", ignoreCase = true) ||
            raw.contains("sha1", ignoreCase = true) ||
            raw.contains("sha-256", ignoreCase = true) ||
            raw.contains("sha256", ignoreCase = true)

    /**
     * Converts Credential Manager and Firebase Auth exceptions into clear, actionable messages
     * without leaking secrets or internal tokens.
     */
    fun classifySignInError(error: Throwable): String = when (error) {
        is GetCredentialCancellationException -> classifyCancellationMessage(error)
        is NoCredentialException ->
            "No Google account found on this device. Add a Google account in Android Settings and try again."
        is GetCredentialProviderConfigurationException ->
            "Google Sign-In is not configured properly for this build. Check SHA-1/SHA-256 fingerprints and Google Play Services."
        is GoogleIdTokenParsingException ->
            "Unable to verify the Google sign-in token. Please try again."
        is FirebaseNetworkException ->
            "Network error while signing in. Check your internet connection and try again."
        is FirebaseAuthInvalidCredentialsException ->
            "Google credentials could not be verified by Firebase. Please try again."
        is FirebaseAuthUserCollisionException ->
            "This email is already linked to another sign-in method."
        is FirebaseAuthException ->
            "Sign-in failed (${error.errorCode}). Please try again."
        is GetCredentialException -> {
            val msg = error.message.orEmpty()
            if (isOAuthConfigMismatchMessage(msg)) {
                "Google Sign-In configuration mismatch (DEVELOPER_ERROR). Ensure this build's SHA-1 fingerprint is registered in Firebase Console."
            } else {
                error.localizedMessage ?: "Google Sign-In failed"
            }
        }
        else -> error.localizedMessage ?: "Google Sign-In failed"
    }

    fun classifyCancellationMessage(error: GetCredentialCancellationException): String {
        val raw = error.message.orEmpty()
        return if (isOAuthConfigMismatchMessage(raw)) {
            "Google Sign-In was cancelled due to a configuration mismatch. Verify this build's SHA-1 fingerprint in Firebase Console."
        } else {
            "Google Sign-In was cancelled. Select a Google account to continue."
        }
    }

    private suspend fun exchangeGoogleCredential(
        googleCred: GoogleIdTokenCredential,
    ): FirebaseUser? = withContext(NonCancellable) {
        val token = googleCred.idToken
        if (token.isBlank()) return@withContext null

        val normalizedPhoto = ProfilePictureHelper.normalizeGooglePhotoUrl(
            googleCred.profilePictureUri?.toString(),
        )
        // Store before signInWithCredential so AuthStateListener can immediately read it.
        recordCredentialPhoto(normalizedPhoto, uid = null)

        val result = Firebase.auth
            .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
            .await()
        val user = result.user ?: run {
            clearCredentialPhoto()
            return@withContext null
        }

        recordCredentialPhoto(normalizedPhoto, uid = user.uid)
        syncCredentialProfileIfMissing(
            user = user,
            normalizedPhotoUrl = normalizedPhoto,
            displayNameHint = googleCred.displayName,
        )
        user
    }

    private suspend fun syncCredentialProfileIfMissing(
        user: FirebaseUser,
        normalizedPhotoUrl: String?,
        displayNameHint: String?,
    ) {
        val needsPhoto = user.photoUrl == null && !normalizedPhotoUrl.isNullOrBlank()
        val needsName = user.displayName.isNullOrBlank() && !displayNameHint.isNullOrBlank()
        if (!needsPhoto && !needsName) return
        runCatching {
            val req = userProfileChangeRequest {
                if (needsPhoto) photoUri = Uri.parse(normalizedPhotoUrl)
                if (needsName) displayName = displayNameHint
            }
            user.updateProfile(req).await()
        }.onFailure { e ->
            Log.w("Auth", "Best-effort Firebase profile update skipped: ${e.message}")
        }
    }

    /**
     * Silent auto sign-in using GetGoogleIdOption in its own single-option request.
     * Protected by a single-flight guard so duplicate requests are ignored.
     */
    fun attemptAutoSignIn(
        context: Context,
        credentialManager: CredentialManager,
        onAuthSuccess: (FirebaseUser) -> Unit,
        onUnauthenticated: () -> Unit,
        scope: CoroutineScope,
    ) {
        val existing = Firebase.auth.currentUser
        if (existing != null) {
            onAuthSuccess(existing)
            return
        }
        if (!autoSignInInFlight.compareAndSet(false, true)) {
            return
        }
        val activity = context.findActivity() ?: run {
            autoSignInInFlight.set(false)
            onUnauthenticated()
            return
        }
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            autoSignInInFlight.set(false)
            onUnauthenticated()
            return
        }
        if (clientId.isBlank()) {
            autoSignInInFlight.set(false)
            onUnauthenticated()
            return
        }
        if (!scope.isActive) {
            autoSignInInFlight.set(false)
            onUnauthenticated()
            return
        }
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val job = scope.launch {
            try {
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                    if (googleCred.idToken.isBlank()) {
                        onUnauthenticated()
                        return@launch
                    }
                    withContext(NonCancellable) {
                        val user = exchangeGoogleCredential(googleCred)
                        if (user != null) {
                            onAuthSuccess(user)
                        } else {
                            onUnauthenticated()
                        }
                    }
                } else {
                    onUnauthenticated()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (Firebase.auth.currentUser == null) {
                    clearCredentialPhoto()
                }
                onUnauthenticated()
            }
        }
        job.invokeOnCompletion { autoSignInInFlight.set(false) }
    }

    /**
     * Interactive Google Sign-In using GetSignInWithGoogleOption in its own single-option request.
     * Protected by a single-flight guard so rapid taps cannot trigger duplicate sign-in sheets.
     * The Firebase credential exchange runs under [NonCancellable] so root navigation triggered
     * by AuthStateListener cannot cancel profile sync or onboarding completion mid-flight.
     */
    fun launchGoogleSignIn(
        context: Context,
        credentialManager: CredentialManager,
        scope: CoroutineScope,
        onAuthSuccess: (FirebaseUser) -> Unit,
        onAuthError: (String) -> Unit,
        onAuthCancelled: (String) -> Unit = {},
    ) {
        if (!interactiveSignInInFlight.compareAndSet(false, true)) {
            return
        }
        val activity = context.findActivity() ?: run {
            interactiveSignInInFlight.set(false)
            onAuthError("Unable to launch Google Sign-In without an Activity context")
            return
        }
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            interactiveSignInInFlight.set(false)
            onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
            return
        }
        if (clientId.isBlank()) {
            interactiveSignInInFlight.set(false)
            onAuthError("Google Sign-In configuration missing: default_web_client_id is empty")
            return
        }
        if (!scope.isActive) {
            interactiveSignInInFlight.set(false)
            onAuthError("Sign-in screen is no longer active. Please try again.")
            return
        }
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        val job = scope.launch {
            try {
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                    if (googleCred.idToken.isBlank()) {
                        onAuthError("Google Sign-In returned an empty ID token")
                        return@launch
                    }
                    withContext(NonCancellable) {
                        val user = exchangeGoogleCredential(googleCred)
                        if (user != null) {
                            onAuthSuccess(user)
                        } else {
                            onAuthError("Sign-in did not return a user profile")
                        }
                    }
                } else {
                    onAuthError("Unexpected credential type returned")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In flow cancelled or dismissed (${e.type}): ${e.message}", e)
                if (Firebase.auth.currentUser == null) {
                    clearCredentialPhoto()
                }
                onAuthCancelled(classifyCancellationMessage(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Google Sign-In failed (${(e as? GetCredentialException)?.type ?: e.javaClass.simpleName})", e)
                if (Firebase.auth.currentUser == null) {
                    clearCredentialPhoto()
                }
                onAuthError(classifySignInError(e))
            }
        }
        job.invokeOnCompletion { interactiveSignInInFlight.set(false) }
    }

    /**
     * Refreshes an already-persisted FirebaseUser's profile (displayName, photoUrl) on cold start.
     * Offline or transient errors are ignored so persisted sessions remain intact.
     */
    fun refreshSignedInUserProfile(
        scope: CoroutineScope,
        onRefreshed: (FirebaseUser, String?) -> Unit,
    ) {
        val user = Firebase.auth.currentUser ?: return
        scope.launch {
            try {
                user.reload().await()
                val refreshed = Firebase.auth.currentUser ?: return@launch
                val photoUrl = ProfilePictureHelper.extractGooglePhotoUrl(
                    user = refreshed,
                    credentialPhotoUrl = lastCredentialPhotoUrlFor(refreshed.uid),
                )
                onRefreshed(refreshed, photoUrl)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("Auth", "Profile reload skipped (offline or transient): ${e.message}")
            }
        }
    }

    /**
     * Safe sign-out wrapping credential clearing & Firebase sign-out in NonCancellable.
     */
    suspend fun signOut(credentialManager: CredentialManager) {
        withContext(NonCancellable) {
            clearCredentialPhoto()
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
            }
        }
    }
}

