package com.zakiahasan.hisab.core

import android.content.Context
import android.content.Intent
import android.util.Log
import com.zakiahasan.hisab.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

enum class AppCheckProviderMode {
    DEBUG,
    RELEASE,
    UNCONFIGURED,
}

data class AppCheckDiagnosticState(
    val mode: AppCheckProviderMode = AppCheckProviderMode.UNCONFIGURED,
    val initialized: Boolean = false,
    val hasIntentDebugToken: Boolean = false,
    val hasPersistedDebugSecret: Boolean = false,
    val lastError: String? = null,
)

@Volatile
var lastAppCheckDiagnostic: AppCheckDiagnosticState = AppCheckDiagnosticState()
    private set

fun configureAppCheck(context: Context, intent: Intent?) {
    val mode = if (BuildConfig.DEBUG) AppCheckProviderMode.DEBUG else AppCheckProviderMode.RELEASE
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = context.getSharedPreferences(
                "$DEBUG_STORE_PREFIX$persistenceKey",
                Context.MODE_PRIVATE,
            )
            val intentToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()
            val hasIntentToken = !intentToken.isNullOrEmpty()
            val existingSecret = prefs.getString(DEBUG_SECRET_KEY, null)?.trim()

            if (hasIntentToken) {
                if (intentToken != existingSecret) {
                    // Must commit synchronously before DebugAppCheckProviderFactory initializes.
                    prefs.edit()
                        .putString(DEBUG_SECRET_KEY, intentToken)
                        .commit()
                    Log.d(TAG, "App Check debug secret updated from launch Intent.")
                } else {
                    Log.d(TAG, "App Check debug secret from launch Intent matches persisted value.")
                }
            } else {
                if (!existingSecret.isNullOrEmpty()) {
                    Log.d(TAG, "Using previously persisted App Check debug secret.")
                } else {
                    Log.w(
                        TAG,
                        "No App Check debug token in Intent extra or prefs. For standalone debug builds on a physical device, " +
                            "copy the 'Enter this debug secret into the allow list' UUID printed by DebugAppCheckProvider in Logcat " +
                            "and add it in Firebase Console -> App Check -> Apps -> Manage debug tokens.",
                    )
                }
            }

            val hasPersistedSecret = !prefs.getString(DEBUG_SECRET_KEY, null).isNullOrBlank()
            installDebugAppCheckProvider()
            lastAppCheckDiagnostic = AppCheckDiagnosticState(
                mode = AppCheckProviderMode.DEBUG,
                initialized = true,
                hasIntentDebugToken = hasIntentToken,
                hasPersistedDebugSecret = hasPersistedSecret,
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")

            // Non-blocking diagnostic check; never log the returned token value.
            runCatching {
                FirebaseAppCheck.getInstance()
                    .getAppCheckToken(false)
                    .addOnSuccessListener {
                        Log.d(TAG, "Debug App Check token exchange succeeded.")
                    }
                    .addOnFailureListener { err ->
                        val summary = "${err.javaClass.simpleName}: ${err.message.orEmpty()}"
                        lastAppCheckDiagnostic = lastAppCheckDiagnostic.copy(lastError = summary)
                        Log.w(
                            TAG,
                            "Debug App Check token exchange failed ($summary). Verify this device's debug secret is registered in Firebase Console > App Check > Manage debug tokens.",
                        )
                    }
            }
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey),
                    )
                    lastAppCheckDiagnostic = AppCheckDiagnosticState(
                        mode = AppCheckProviderMode.RELEASE,
                        initialized = true,
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    lastAppCheckDiagnostic = AppCheckDiagnosticState(
                        mode = AppCheckProviderMode.RELEASE,
                        initialized = false,
                        lastError = "recaptcha_site_key is blank",
                    )
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                lastAppCheckDiagnostic = AppCheckDiagnosticState(
                    mode = AppCheckProviderMode.RELEASE,
                    initialized = false,
                    lastError = "recaptcha_site_key resource not found",
                )
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        lastAppCheckDiagnostic = AppCheckDiagnosticState(
            mode = mode,
            initialized = false,
            lastError = "${e.javaClass.simpleName}: ${e.message.orEmpty()}",
        )
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
