package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.hisabPrefsStore by preferencesDataStore(name = "hisab_preferences")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val guestModeEnabled: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val defaultCurrency: String = "BDT",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.ELECTRIC,
    val useBanglaDigits: Boolean = false,
    val privacyMode: Boolean = false,
    val zeroBasedBudgeting: Boolean = false,
    val reducedMotion: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val lastUsedAccountId: String? = null,
    val lastUsedCategoryId: String? = null,
) {
    val hasPinLock: Boolean get() = !pinHash.isNullOrBlank() && !pinSalt.isNullOrBlank()
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val GUEST_MODE = booleanPreferencesKey("guest_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val CURRENCY = stringPreferencesKey("currency")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent")
        val BANGLA_DIGITS = booleanPreferencesKey("bangla_digits")
        val PRIVACY_MODE = booleanPreferencesKey("privacy_mode")
        val ZERO_BASED = booleanPreferencesKey("zero_based")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val LAST_ACCOUNT = stringPreferencesKey("last_account_id")
        val LAST_CATEGORY = stringPreferencesKey("last_category_id")
    }

    val preferences: Flow<UserPreferences> = context.hisabPrefsStore.data.map { prefs ->
        val lang = if (prefs[Keys.LANGUAGE] == "bn") AppLanguage.BN else AppLanguage.EN
        val theme = ThemeMode.entries.firstOrNull { it.key == prefs[Keys.THEME_MODE] } ?: ThemeMode.DARK
        val accent = AccentPreset.entries.firstOrNull { it.key == prefs[Keys.ACCENT] } ?: AccentPreset.ELECTRIC
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            guestModeEnabled = prefs[Keys.GUEST_MODE] ?: false,
            language = lang,
            defaultCurrency = prefs[Keys.CURRENCY] ?: "BDT",
            themeMode = theme,
            accentPreset = accent,
            useBanglaDigits = prefs[Keys.BANGLA_DIGITS] ?: (lang == AppLanguage.BN),
            privacyMode = prefs[Keys.PRIVACY_MODE] ?: false,
            zeroBasedBudgeting = prefs[Keys.ZERO_BASED] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            pinHash = prefs[Keys.PIN_HASH],
            pinSalt = prefs[Keys.PIN_SALT],
            lastUsedAccountId = prefs[Keys.LAST_ACCOUNT],
            lastUsedCategoryId = prefs[Keys.LAST_CATEGORY],
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.hisabPrefsStore.edit {
            it[Keys.LANGUAGE] = language.code
            it[Keys.BANGLA_DIGITS] = (language == AppLanguage.BN)
        }
    }

    suspend fun setCurrency(currency: String) {
        context.hisabPrefsStore.edit { it[Keys.CURRENCY] = currency.uppercase() }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.hisabPrefsStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.hisabPrefsStore.edit { it[Keys.ACCENT] = preset.key }
    }

    suspend fun setBanglaDigits(enabled: Boolean) {
        context.hisabPrefsStore.edit { it[Keys.BANGLA_DIGITS] = enabled }
    }

    suspend fun setPrivacyMode(enabled: Boolean) {
        context.hisabPrefsStore.edit { it[Keys.PRIVACY_MODE] = enabled }
    }

    suspend fun setZeroBasedBudgeting(enabled: Boolean) {
        context.hisabPrefsStore.edit { it[Keys.ZERO_BASED] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.hisabPrefsStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.hisabPrefsStore.edit { it[Keys.BIOMETRIC_LOCK] = enabled }
    }

    suspend fun rememberLastEntryDefaults(accountId: String, categoryId: String?) {
        context.hisabPrefsStore.edit {
            it[Keys.LAST_ACCOUNT] = accountId
            if (!categoryId.isNullOrBlank()) it[Keys.LAST_CATEGORY] = categoryId
        }
    }

    suspend fun completeOnboarding(guestMode: Boolean) {
        context.hisabPrefsStore.edit {
            it[Keys.ONBOARDING_DONE] = true
            it[Keys.GUEST_MODE] = guestMode
        }
    }

    suspend fun setGuestMode(enabled: Boolean) {
        context.hisabPrefsStore.edit { it[Keys.GUEST_MODE] = enabled }
    }

    suspend fun setPin(pin: String) {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = saltBytes.joinToString("") { "%02x".format(it) }
        val hash = hashPin(pin, salt)
        context.hisabPrefsStore.edit {
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
        }
    }

    suspend fun clearPin() {
        context.hisabPrefsStore.edit {
            it.remove(Keys.PIN_SALT)
            it.remove(Keys.PIN_HASH)
        }
    }

    fun verifyPin(pin: String, prefs: UserPreferences): Boolean {
        val salt = prefs.pinSalt ?: return false
        val expected = prefs.pinHash ?: return false
        return MessageDigest.isEqual(hashPin(pin, salt).toByteArray(), expected.toByteArray())
    }

    private fun hashPin(pin: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
