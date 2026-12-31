package com.zakiahasan.hisab.data.remote

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.core.ProfilePictureHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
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

    /**
     * Converts Credential Manager and Firebase Auth exceptions into clear, actionable messages
     * without leaking secrets or internal tokens.
     */
    fun classifySignInError(error: Throwable): String = when (error) {
        is GetCredentialCancellationException -> "Google Sign-In was cancelled."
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
            if (msg.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                msg.contains("28444") ||
                msg.contains("10:")
            ) {
                "Google Sign-In configuration mismatch (DEVELOPER_ERROR). Ensure this build's SHA-1 fingerprint is registered in Firebase Console."
            } else {
                error.localizedMessage ?: "Google Sign-In failed"
            }
        }
        else -> error.localizedMessage ?: "Google Sign-In failed"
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
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        scope.launch {
            try {
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                    val token = googleCred.idToken
                    if (token.isBlank()) {
                        onUnauthenticated()
                        return@launch
                    }
                    // Store before signInWithCredential so AuthStateListener immediately reads it.
                    lastCredentialPhotoUrl = ProfilePictureHelper.normalizeGooglePhotoUrl(
                        googleCred.profilePictureUri?.toString(),
                    )
                    val result = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    val user = result.user
                    if (user != null) {
                        onAuthSuccess(user)
                    } else {
                        lastCredentialPhotoUrl = null
                        onUnauthenticated()
                    }
                } else {
                    onUnauthenticated()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (Firebase.auth.currentUser == null) {
                    lastCredentialPhotoUrl = null
                }
                onUnauthenticated()
            } finally {
                autoSignInInFlight.set(false)
            }
        }
    }

    /**
     * Interactive Google Sign-In using GetSignInWithGoogleOption in its own single-option request.
     * Protected by a single-flight guard so rapid taps cannot trigger duplicate sign-in sheets.
     */
    fun launchGoogleSignIn(
        context: Context,
        credentialManager: CredentialManager,
        scope: CoroutineScope,
        onAuthSuccess: (FirebaseUser) -> Unit,
        onAuthError: (String) -> Unit,
        onAuthCancelled: () -> Unit = {},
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
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        scope.launch {
            try {
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                    val token = googleCred.idToken
                    if (token.isBlank()) {
                        onAuthError("Google Sign-In returned an empty ID token")
                        return@launch
                    }
                    // Store before signInWithCredential so AuthStateListener immediately reads it.
                    lastCredentialPhotoUrl = ProfilePictureHelper.normalizeGooglePhotoUrl(
                        googleCred.profilePictureUri?.toString(),
                    )
                    val result = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    val user = result.user
                    if (user != null) {
                        onAuthSuccess(user)
                    } else {
                        lastCredentialPhotoUrl = null
                        onAuthError("Sign-in did not return a user profile")
                    }
                } else {
                    onAuthError("Unexpected credential type returned")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
                if (Firebase.auth.currentUser == null) {
                    lastCredentialPhotoUrl = null
                }
                onAuthCancelled()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Google Sign-In failed", e)
                if (Firebase.auth.currentUser == null) {
                    lastCredentialPhotoUrl = null
                }
                onAuthError(classifySignInError(e))
            } finally {
                interactiveSignInInFlight.set(false)
            }
        }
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
                    credentialPhotoUrl = lastCredentialPhotoUrl,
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
            lastCredentialPhotoUrl = null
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

