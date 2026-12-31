package com.zakiahasan.hisab.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zakiahasan.hisab.core.CompanionPersonality
import com.zakiahasan.hisab.core.ExperienceProfile
import com.zakiahasan.hisab.core.FinancialPeriodEngine
import com.zakiahasan.hisab.core.OnboardingAnswers
import com.zakiahasan.hisab.core.ProfileRecommendationEngine
import com.zakiahasan.hisab.core.ReminderPreferenceOption
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.monetization.RewardHistoryCodec
import com.zakiahasan.hisab.monetization.RewardHistoryEntry
import com.zakiahasan.hisab.monetization.RewardItemType
import com.zakiahasan.hisab.monetization.RewardUnlockOutcome
import com.zakiahasan.hisab.ui.theme.AccentPreset
import com.zakiahasan.hisab.ui.theme.HisabFontId
import com.zakiahasan.hisab.ui.theme.HisabThemeId
import com.zakiahasan.hisab.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.hisabPrefsStore by preferencesDataStore(name = "hisab_preferences")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val guestModeEnabled: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val defaultCurrency: String = "BDT",
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val accentPreset: AccentPreset = AccentPreset.ELECTRIC,
    val appliedThemeId: HisabThemeId = HisabThemeId.HISAB_DEFAULT,
    val unlockedThemeIds: Set<String> = setOf(HisabThemeId.HISAB_DEFAULT.key),
    val selectedFontId: HisabFontId = HisabFontId.DEFAULT_CLASSIC,
    val unlockedFontIds: Set<String> = setOf(HisabFontId.DEFAULT_CLASSIC.key),
    val rewardHistory: List<RewardHistoryEntry> = emptyList(),
    val processedRewardIds: Set<String> = emptySet(),
    val useBanglaDigits: Boolean = false,
    val privacyMode: Boolean = false,
    val zeroBasedBudgeting: Boolean = false,
    val reducedMotion: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val lastUsedAccountId: String? = null,
    val lastUsedCategoryId: String? = null,
    val favoriteIds: Set<String> = emptySet(),
    val experienceProfile: ExperienceProfile = ExperienceProfile.PERSONAL,
    val experienceProfileUpdatedAt: Long = 0L,
    val firstTrackingDateMillis: Long = 0L,
    val budgetCycleStartDay: Int = 1,
    val displayName: String = "",
    val customAvatarDataUri: String = "",
    val googlePhotoUrl: String = "",
    val googlePhotoUid: String = "",
    val hisabId: String = "",
    val monitoringEnabled: Boolean = false,
    val notifyBillsEnabled: Boolean = true,
    val notifyBudgetAlertsEnabled: Boolean = true,
    val notifySocialMonitoringEnabled: Boolean = true,
    val notifyDailyEntryEnabled: Boolean = true,
    val notifyDailyEntryHour: Int = 20,
    val notifyDailyEntryMinute: Int = 30,
    val notifyDailyEntryFrequency: String = "DAILY", // DAILY, WEEKDAYS, WEEKLY
    val notifyDebtsEnabled: Boolean = true,
    val notifyGoalsEnabled: Boolean = true,
    val notifyMonthlySummaryEnabled: Boolean = true,
    val notifyFriendRemindersEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietHoursStartHour: Int = 22,
    val quietHoursEndHour: Int = 7,
    val notifPermissionRationaleShown: Boolean = false,
    val companionHistoryJson: String = "",
    val friendReminderDailyCount: Int = 0,
    val friendReminderDayKey: String = "",
    val proHiddenWidgets: Set<String> = emptySet(),
    val onboardingAnswersJson: String = "",
    val recommendedProfile: ExperienceProfile = ExperienceProfile.STUDENT,
    val onboardingNotificationPref: String = "",
    val onboardingOsNotifGranted: Boolean = false,
    val companionPersonality: String = CompanionPersonality.FRIENDLY_FUNNY.key,
    val onboardingSchemaVersion: Int = 0,
) {
    val hasPinLock: Boolean get() = !pinHash.isNullOrBlank() && !pinSalt.isNullOrBlank()
    fun isThemeUnlocked(id: HisabThemeId): Boolean = !id.requiresRewardUnlock || id.key in unlockedThemeIds
    fun isFontUnlocked(id: HisabFontId): Boolean = !id.requiresRewardUnlock || id.key in unlockedFontIds
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val GUEST_MODE = booleanPreferencesKey("guest_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val CURRENCY = stringPreferencesKey("currency")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent")
        val APPLIED_THEME_ID = stringPreferencesKey("applied_theme_id")
        val UNLOCKED_THEME_IDS = stringSetPreferencesKey("unlocked_theme_ids")
        val SELECTED_FONT_ID = stringPreferencesKey("selected_font_id")
        val UNLOCKED_FONT_IDS = stringSetPreferencesKey("unlocked_font_ids")
        val REWARD_HISTORY_JSON = stringPreferencesKey("reward_history_json")
        val PROCESSED_REWARD_IDS = stringSetPreferencesKey("processed_reward_ids")
        val BANGLA_DIGITS = booleanPreferencesKey("bangla_digits")
        val PRIVACY_MODE = booleanPreferencesKey("privacy_mode")
        val ZERO_BASED = booleanPreferencesKey("zero_based")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val LAST_ACCOUNT = stringPreferencesKey("last_account_id")
        val LAST_CATEGORY = stringPreferencesKey("last_category_id")
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        val EXPERIENCE_PROFILE = stringPreferencesKey("experience_profile")
        val EXPERIENCE_PROFILE_UPDATED_AT = longPreferencesKey("experience_profile_updated_at")
        val FIRST_TRACKING_DATE = longPreferencesKey("first_tracking_date_millis")
        val BUDGET_CYCLE_START_DAY = intPreferencesKey("budget_cycle_start_day")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val CUSTOM_AVATAR_DATA_URI = stringPreferencesKey("custom_avatar_data_uri")
        val GOOGLE_PHOTO_URL = stringPreferencesKey("google_photo_url")
        val GOOGLE_PHOTO_UID = stringPreferencesKey("google_photo_uid")
        val HISAB_ID = stringPreferencesKey("hisab_id")
        val MONITORING_ENABLED = booleanPreferencesKey("monitoring_enabled")
        val NOTIFY_BILLS = booleanPreferencesKey("notify_bills")
        val NOTIFY_BUDGETS = booleanPreferencesKey("notify_budgets")
        val NOTIFY_SOCIAL = booleanPreferencesKey("notify_social")
        val NOTIFY_DAILY_ENABLED = booleanPreferencesKey("notify_daily_enabled")
        val NOTIFY_DAILY_HOUR = intPreferencesKey("notify_daily_hour")
        val NOTIFY_DAILY_MINUTE = intPreferencesKey("notify_daily_minute")
        val NOTIFY_DAILY_FREQUENCY = stringPreferencesKey("notify_daily_frequency")
        val NOTIFY_DEBTS = booleanPreferencesKey("notify_debts")
        val NOTIFY_GOALS = booleanPreferencesKey("notify_goals")
        val NOTIFY_MONTHLY_SUMMARY = booleanPreferencesKey("notify_monthly_summary")
        val NOTIFY_FRIEND_REMINDERS = booleanPreferencesKey("notify_friend_reminders")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START = intPreferencesKey("quiet_hours_start_hour")
        val QUIET_HOURS_END = intPreferencesKey("quiet_hours_end_hour")
        val NOTIF_RATIONALE_SHOWN = booleanPreferencesKey("notif_rationale_shown")
        val COMPANION_HISTORY_JSON = stringPreferencesKey("companion_history_json")
        val FRIEND_REMINDER_COUNT = intPreferencesKey("friend_reminder_daily_count")
        val FRIEND_REMINDER_DAY_KEY = stringPreferencesKey("friend_reminder_day_key")
        val FRIEND_REMINDER_COOLDOWNS = stringPreferencesKey("friend_reminder_cooldowns_json")
        val PRO_HIDDEN_WIDGETS = stringSetPreferencesKey("pro_hidden_widgets")
        val ONBOARDING_ANSWERS_JSON = stringPreferencesKey("onboarding_answers_json")
        val RECOMMENDED_PROFILE = stringPreferencesKey("recommended_profile")
        val ONBOARDING_NOTIF_PREF = stringPreferencesKey("onboarding_notif_pref")
        val ONBOARDING_OS_NOTIF_GRANTED = booleanPreferencesKey("onboarding_os_notif_granted")
        val COMPANION_PERSONALITY = stringPreferencesKey("companion_personality")
        val ONBOARDING_SCHEMA_VERSION = intPreferencesKey("onboarding_schema_version")
    }

    val preferences: Flow<UserPreferences> = context.hisabPrefsStore.data.map { prefs ->
        val lang = if (prefs[Keys.LANGUAGE] == "bn") AppLanguage.BN else AppLanguage.EN
        val theme = ThemeMode.entries.firstOrNull { it.key == prefs[Keys.THEME_MODE] } ?: ThemeMode.LIGHT
        val accent = AccentPreset.entries.firstOrNull { it.key == prefs[Keys.ACCENT] } ?: AccentPreset.ELECTRIC
        val unlockedThemes = (prefs[Keys.UNLOCKED_THEME_IDS] ?: emptySet()) + HisabThemeId.HISAB_DEFAULT.key
        val appliedThemeRaw = HisabThemeId.fromKey(prefs[Keys.APPLIED_THEME_ID])
        val appliedTheme = if (!appliedThemeRaw.requiresRewardUnlock || appliedThemeRaw.key in unlockedThemes) {
            appliedThemeRaw
        } else {
            HisabThemeId.HISAB_DEFAULT
        }
        val unlockedFonts = (prefs[Keys.UNLOCKED_FONT_IDS] ?: emptySet()) + HisabFontId.DEFAULT_CLASSIC.key
        val selectedFontRaw = HisabFontId.fromKey(prefs[Keys.SELECTED_FONT_ID])
        val selectedFont = if (!selectedFontRaw.requiresRewardUnlock || selectedFontRaw.key in unlockedFonts) {
            selectedFontRaw
        } else {
            HisabFontId.DEFAULT_CLASSIC
        }
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            guestModeEnabled = prefs[Keys.GUEST_MODE] ?: false,
            language = lang,
            defaultCurrency = prefs[Keys.CURRENCY] ?: "BDT",
            themeMode = theme,
            accentPreset = accent,
            appliedThemeId = appliedTheme,
            unlockedThemeIds = unlockedThemes,
            selectedFontId = selectedFont,
            unlockedFontIds = unlockedFonts,
            rewardHistory = RewardHistoryCodec.decode(prefs[Keys.REWARD_HISTORY_JSON]),
            processedRewardIds = prefs[Keys.PROCESSED_REWARD_IDS] ?: emptySet(),
            useBanglaDigits = prefs[Keys.BANGLA_DIGITS] ?: (lang == AppLanguage.BN),
            privacyMode = prefs[Keys.PRIVACY_MODE] ?: false,
            zeroBasedBudgeting = prefs[Keys.ZERO_BASED] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            pinHash = prefs[Keys.PIN_HASH],
            pinSalt = prefs[Keys.PIN_SALT],
            lastUsedAccountId = prefs[Keys.LAST_ACCOUNT],
            lastUsedCategoryId = prefs[Keys.LAST_CATEGORY],
            favoriteIds = prefs[Keys.FAVORITE_IDS] ?: emptySet(),
            experienceProfile = ExperienceProfile.fromKey(prefs[Keys.EXPERIENCE_PROFILE]),
            experienceProfileUpdatedAt = prefs[Keys.EXPERIENCE_PROFILE_UPDATED_AT] ?: 0L,
            firstTrackingDateMillis = prefs[Keys.FIRST_TRACKING_DATE] ?: 0L,
            budgetCycleStartDay = FinancialPeriodEngine.sanitizePaydayDay(prefs[Keys.BUDGET_CYCLE_START_DAY] ?: 1),
            displayName = prefs[Keys.DISPLAY_NAME] ?: "",
            customAvatarDataUri = prefs[Keys.CUSTOM_AVATAR_DATA_URI] ?: "",
            googlePhotoUrl = prefs[Keys.GOOGLE_PHOTO_URL] ?: "",
            googlePhotoUid = prefs[Keys.GOOGLE_PHOTO_UID] ?: "",
            hisabId = prefs[Keys.HISAB_ID] ?: "",
            monitoringEnabled = prefs[Keys.MONITORING_ENABLED] ?: false,
            notifyBillsEnabled = prefs[Keys.NOTIFY_BILLS] ?: true,
            notifyBudgetAlertsEnabled = prefs[Keys.NOTIFY_BUDGETS] ?: true,
            notifySocialMonitoringEnabled = prefs[Keys.NOTIFY_SOCIAL] ?: true,
            notifyDailyEntryEnabled = prefs[Keys.NOTIFY_DAILY_ENABLED] ?: true,
            notifyDailyEntryHour = (prefs[Keys.NOTIFY_DAILY_HOUR] ?: 20).coerceIn(0, 23),
            notifyDailyEntryMinute = (prefs[Keys.NOTIFY_DAILY_MINUTE] ?: 30).coerceIn(0, 59),
            notifyDailyEntryFrequency = prefs[Keys.NOTIFY_DAILY_FREQUENCY] ?: "DAILY",
            notifyDebtsEnabled = prefs[Keys.NOTIFY_DEBTS] ?: true,
            notifyGoalsEnabled = prefs[Keys.NOTIFY_GOALS] ?: true,
            notifyMonthlySummaryEnabled = prefs[Keys.NOTIFY_MONTHLY_SUMMARY] ?: true,
            notifyFriendRemindersEnabled = prefs[Keys.NOTIFY_FRIEND_REMINDERS] ?: true,
            quietHoursEnabled = prefs[Keys.QUIET_HOURS_ENABLED] ?: true,
            quietHoursStartHour = (prefs[Keys.QUIET_HOURS_START] ?: 22).coerceIn(0, 23),
            quietHoursEndHour = (prefs[Keys.QUIET_HOURS_END] ?: 7).coerceIn(0, 23),
            notifPermissionRationaleShown = prefs[Keys.NOTIF_RATIONALE_SHOWN] ?: false,
            companionHistoryJson = prefs[Keys.COMPANION_HISTORY_JSON] ?: "",
            friendReminderDailyCount = prefs[Keys.FRIEND_REMINDER_COUNT] ?: 0,
            friendReminderDayKey = prefs[Keys.FRIEND_REMINDER_DAY_KEY] ?: "",
            proHiddenWidgets = prefs[Keys.PRO_HIDDEN_WIDGETS] ?: emptySet(),
            onboardingAnswersJson = prefs[Keys.ONBOARDING_ANSWERS_JSON] ?: "",
            recommendedProfile = prefs[Keys.RECOMMENDED_PROFILE]?.let { ExperienceProfile.fromKey(it) }
                ?: ExperienceProfile.STUDENT,
            onboardingNotificationPref = prefs[Keys.ONBOARDING_NOTIF_PREF] ?: "",
            onboardingOsNotifGranted = prefs[Keys.ONBOARDING_OS_NOTIF_GRANTED] ?: false,
            companionPersonality = prefs[Keys.COMPANION_PERSONALITY] ?: CompanionPersonality.FRIENDLY_FUNNY.key,
            onboardingSchemaVersion = prefs[Keys.ONBOARDING_SCHEMA_VERSION] ?: 0,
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

    suspend fun setAppliedTheme(themeId: HisabThemeId): Boolean {
        var applied = false
        context.hisabPrefsStore.edit { prefs ->
            val unlocked = (prefs[Keys.UNLOCKED_THEME_IDS] ?: emptySet()) + HisabThemeId.HISAB_DEFAULT.key
            if (!themeId.requiresRewardUnlock || themeId.key in unlocked) {
                prefs[Keys.APPLIED_THEME_ID] = themeId.key
                applied = true
            }
        }
        return applied
    }

    suspend fun setSelectedFont(fontId: HisabFontId): Boolean {
        var applied = false
        context.hisabPrefsStore.edit { prefs ->
            val unlocked = (prefs[Keys.UNLOCKED_FONT_IDS] ?: emptySet()) + HisabFontId.DEFAULT_CLASSIC.key
            if (!fontId.requiresRewardUnlock || fontId.key in unlocked) {
                prefs[Keys.SELECTED_FONT_ID] = fontId.key
                applied = true
            }
        }
        return applied
    }

    suspend fun resetAppearanceToDefault() {
        context.hisabPrefsStore.edit { prefs ->
            prefs[Keys.APPLIED_THEME_ID] = HisabThemeId.HISAB_DEFAULT.key
            prefs[Keys.SELECTED_FONT_ID] = HisabFontId.DEFAULT_CLASSIC.key
            prefs[Keys.ACCENT] = AccentPreset.ELECTRIC.key
        }
    }

    /**
     * Atomically records a verified reward unlock while enforcing strict idempotency on [eventId].
     * Duplicate callbacks with the same eventId never create duplicate history entries.
     */
    suspend fun grantRewardUnlock(
        eventId: String,
        itemType: RewardItemType,
        itemId: String,
        itemLabel: String,
        source: String,
        timestampMillis: Long = System.currentTimeMillis(),
    ): RewardUnlockOutcome {
        if (eventId.isBlank() || itemId.isBlank()) {
            return RewardUnlockOutcome.Failed("Invalid reward payload.")
        }
        var outcome: RewardUnlockOutcome = RewardUnlockOutcome.Failed("Unlock skipped.")
        context.hisabPrefsStore.edit { prefs ->
            val processed = prefs[Keys.PROCESSED_REWARD_IDS] ?: emptySet()
            if (eventId in processed) {
                outcome = RewardUnlockOutcome.DuplicateIgnored(eventId)
                return@edit
            }
            when (itemType) {
                RewardItemType.THEME -> {
                    val unlocked = (prefs[Keys.UNLOCKED_THEME_IDS] ?: emptySet()) + HisabThemeId.HISAB_DEFAULT.key + itemId
                    prefs[Keys.UNLOCKED_THEME_IDS] = unlocked
                }
                RewardItemType.FONT -> {
                    val unlocked = (prefs[Keys.UNLOCKED_FONT_IDS] ?: emptySet()) + HisabFontId.DEFAULT_CLASSIC.key + itemId
                    prefs[Keys.UNLOCKED_FONT_IDS] = unlocked
                }
            }
            val entry = RewardHistoryEntry(
                eventId = eventId,
                itemType = itemType,
                itemId = itemId,
                itemLabel = itemLabel,
                source = source,
                timestampMillis = timestampMillis,
            )
            val existingHistory = RewardHistoryCodec.decode(prefs[Keys.REWARD_HISTORY_JSON])
            prefs[Keys.REWARD_HISTORY_JSON] = RewardHistoryCodec.encode(listOf(entry) + existingHistory)
            prefs[Keys.PROCESSED_REWARD_IDS] = (processed + eventId).take(200).toSet()
            outcome = RewardUnlockOutcome.Granted(entry)
        }
        return outcome
    }

    /**
     * Safely merges cloud appearance preferences without ever removing local unlocks or touching
     * financial data.
     */
    suspend fun mergeCloudAppearance(
        remoteAppliedThemeId: String?,
        remoteUnlockedThemes: Set<String>,
        remoteSelectedFontId: String?,
        remoteUnlockedFonts: Set<String>,
    ) {
        context.hisabPrefsStore.edit { prefs ->
            val mergedThemes = (prefs[Keys.UNLOCKED_THEME_IDS] ?: emptySet()) +
                remoteUnlockedThemes.filter { k -> HisabThemeId.entries.any { it.key == k } } +
                HisabThemeId.HISAB_DEFAULT.key
            val mergedFonts = (prefs[Keys.UNLOCKED_FONT_IDS] ?: emptySet()) +
                remoteUnlockedFonts.filter { k -> HisabFontId.entries.any { it.key == k } } +
                HisabFontId.DEFAULT_CLASSIC.key
            prefs[Keys.UNLOCKED_THEME_IDS] = mergedThemes
            prefs[Keys.UNLOCKED_FONT_IDS] = mergedFonts

            val localTheme = prefs[Keys.APPLIED_THEME_ID]
            if (localTheme.isNullOrBlank() && !remoteAppliedThemeId.isNullOrBlank()) {
                val candidate = HisabThemeId.fromKey(remoteAppliedThemeId)
                if (!candidate.requiresRewardUnlock || candidate.key in mergedThemes) {
                    prefs[Keys.APPLIED_THEME_ID] = candidate.key
                }
            }
            val localFont = prefs[Keys.SELECTED_FONT_ID]
            if (localFont.isNullOrBlank() && !remoteSelectedFontId.isNullOrBlank()) {
                val candidate = HisabFontId.fromKey(remoteSelectedFontId)
                if (!candidate.requiresRewardUnlock || candidate.key in mergedFonts) {
                    prefs[Keys.SELECTED_FONT_ID] = candidate.key
                }
            }
        }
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

    suspend fun toggleFavoriteId(id: String) {
        context.hisabPrefsStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS] ?: emptySet()
            prefs[Keys.FAVORITE_IDS] = if (id in current) current - id else current + id
        }
    }

    suspend fun rememberLastEntryDefaults(accountId: String, categoryId: String?) {
        context.hisabPrefsStore.edit {
            it[Keys.LAST_ACCOUNT] = accountId
            if (!categoryId.isNullOrBlank()) it[Keys.LAST_CATEGORY] = categoryId
        }
    }

    suspend fun setExperienceProfile(
        profile: ExperienceProfile,
        updatedAtMillis: Long = System.currentTimeMillis(),
    ) {
        context.hisabPrefsStore.edit {
            it[Keys.EXPERIENCE_PROFILE] = profile.key
            it[Keys.EXPERIENCE_PROFILE_UPDATED_AT] = updatedAtMillis
        }
    }

    suspend fun toggleProWidgetVisibility(widgetKey: String) {
        context.hisabPrefsStore.edit { prefs ->
            val current = prefs[Keys.PRO_HIDDEN_WIDGETS] ?: emptySet()
            prefs[Keys.PRO_HIDDEN_WIDGETS] = if (widgetKey in current) current - widgetKey else current + widgetKey
        }
    }

    suspend fun resetProWidgetVisibility() {
        context.hisabPrefsStore.edit { prefs ->
            prefs.remove(Keys.PRO_HIDDEN_WIDGETS)
        }
    }

    /**
     * Resolves cloud/local experience profile conflicts safely using last-write-wins timestamp.
     * Never modifies any financial records, accounts, budgets, goals, or local unlocks.
     */
    suspend fun mergeCloudExperienceProfile(
        remoteProfileKey: String?,
        remoteUpdatedAtMillis: Long,
    ): Boolean {
        if (remoteProfileKey.isNullOrBlank()) return false
        val valid = ExperienceProfile.entries.firstOrNull { it.key.equals(remoteProfileKey, ignoreCase = true) }
            ?: return false
        var merged = false
        context.hisabPrefsStore.edit { prefs ->
            val localTs = prefs[Keys.EXPERIENCE_PROFILE_UPDATED_AT] ?: 0L
            if (localTs == 0L || remoteUpdatedAtMillis > localTs) {
                prefs[Keys.EXPERIENCE_PROFILE] = valid.key
                prefs[Keys.EXPERIENCE_PROFILE_UPDATED_AT] = remoteUpdatedAtMillis.coerceAtLeast(1L)
                merged = true
            }
        }
        return merged
    }

    suspend fun saveOnboardingAnswers(
        answers: OnboardingAnswers,
        recommended: ExperienceProfile = ProfileRecommendationEngine.recommend(answers).profile,
    ) {
        context.hisabPrefsStore.edit { prefs ->
            prefs[Keys.ONBOARDING_ANSWERS_JSON] = answers.toJson()
            prefs[Keys.RECOMMENDED_PROFILE] = recommended.key
            prefs[Keys.COMPANION_PERSONALITY] = answers.companionPersonality.key
            prefs[Keys.ONBOARDING_SCHEMA_VERSION] = CURRENT_ONBOARDING_SCHEMA_VERSION
            answers.reminderPreference?.let { pref ->
                prefs[Keys.ONBOARDING_NOTIF_PREF] = pref.key
                val flags = ProfileRecommendationEngine.applyReminderFlags(pref)
                prefs[Keys.NOTIFY_DAILY_ENABLED] = flags.dailyEnabled
                prefs[Keys.NOTIFY_BILLS] = flags.billsEnabled
                prefs[Keys.NOTIFY_DEBTS] = flags.debtsEnabled
                prefs[Keys.NOTIFY_GOALS] = flags.goalsEnabled
                prefs[Keys.NOTIFY_BUDGETS] = flags.budgetsEnabled
                prefs[Keys.NOTIFY_MONTHLY_SUMMARY] = flags.monthlySummaryEnabled
                prefs[Keys.NOTIFY_FRIEND_REMINDERS] = flags.friendRemindersEnabled
            }
        }
    }

    suspend fun saveOnboardingNotificationPref(pref: ReminderPreferenceOption) {
        context.hisabPrefsStore.edit { prefs ->
            prefs[Keys.ONBOARDING_NOTIF_PREF] = pref.key
            val flags = ProfileRecommendationEngine.applyReminderFlags(pref)
            prefs[Keys.NOTIFY_DAILY_ENABLED] = flags.dailyEnabled
            prefs[Keys.NOTIFY_BILLS] = flags.billsEnabled
            prefs[Keys.NOTIFY_DEBTS] = flags.debtsEnabled
            prefs[Keys.NOTIFY_GOALS] = flags.goalsEnabled
            prefs[Keys.NOTIFY_BUDGETS] = flags.budgetsEnabled
            prefs[Keys.NOTIFY_MONTHLY_SUMMARY] = flags.monthlySummaryEnabled
            prefs[Keys.NOTIFY_FRIEND_REMINDERS] = flags.friendRemindersEnabled
        }
    }

    suspend fun recordOsNotificationPermission(granted: Boolean) {
        context.hisabPrefsStore.edit { prefs ->
            prefs[Keys.ONBOARDING_OS_NOTIF_GRANTED] = granted
        }
    }

    /**
     * Safely migrates pre-v2 onboarding users without overwriting newer choices
     * or clearing any financial data, accounts, budgets, or goals.
     * Seeds established owner preferences only if no answers have ever been stored.
     */
    suspend fun ensureOnboardingSchemaMigrated() {
        context.hisabPrefsStore.edit { prefs ->
            val currentVer = prefs[Keys.ONBOARDING_SCHEMA_VERSION] ?: 0
            if (currentVer >= CURRENT_ONBOARDING_SCHEMA_VERSION) return@edit
            val existingAnswers = prefs[Keys.ONBOARDING_ANSWERS_JSON]
            val alreadyOnboarded = prefs[Keys.ONBOARDING_DONE] ?: false
            if (alreadyOnboarded && existingAnswers.isNullOrBlank()) {
                val defaults = OnboardingAnswers.establishedOwnerDefaults
                val rec = ProfileRecommendationEngine.recommend(defaults).profile
                prefs[Keys.ONBOARDING_ANSWERS_JSON] = defaults.toJson()
                prefs[Keys.RECOMMENDED_PROFILE] = rec.key
                prefs[Keys.COMPANION_PERSONALITY] = defaults.companionPersonality.key
                if (prefs[Keys.ONBOARDING_NOTIF_PREF].isNullOrBlank()) {
                    prefs[Keys.ONBOARDING_NOTIF_PREF] = ReminderPreferenceOption.IMPORTANT_ONLY.key
                }
            }
            if (alreadyOnboarded) {
                prefs[Keys.ONBOARDING_SCHEMA_VERSION] = CURRENT_ONBOARDING_SCHEMA_VERSION
            }
        }
    }

    suspend fun completeOnboarding(
        guestMode: Boolean,
        profile: ExperienceProfile = ExperienceProfile.PERSONAL,
        timestampMillis: Long = System.currentTimeMillis(),
    ) {
        context.hisabPrefsStore.edit {
            it[Keys.ONBOARDING_DONE] = true
            it[Keys.GUEST_MODE] = guestMode
            it[Keys.EXPERIENCE_PROFILE] = profile.key
            it[Keys.EXPERIENCE_PROFILE_UPDATED_AT] = timestampMillis
            it[Keys.ONBOARDING_SCHEMA_VERSION] = CURRENT_ONBOARDING_SCHEMA_VERSION
        }
    }

    suspend fun setGuestMode(enabled: Boolean) {
        context.hisabPrefsStore.edit { it[Keys.GUEST_MODE] = enabled }
    }

    suspend fun ensureFirstTrackingDateInitialized(candidateMillis: Long) {
        if (candidateMillis <= 0L) return
        context.hisabPrefsStore.edit { prefs ->
            val current = prefs[Keys.FIRST_TRACKING_DATE] ?: 0L
            if (current <= 0L || candidateMillis < current) {
                prefs[Keys.FIRST_TRACKING_DATE] = candidateMillis
            }
        }
    }

    suspend fun resetFirstTrackingDateTo(nowMillis: Long) {
        context.hisabPrefsStore.edit { prefs ->
            prefs[Keys.FIRST_TRACKING_DATE] = nowMillis
        }
    }

    suspend fun setBudgetCycleStartDay(day: Int) {
        val safe = FinancialPeriodEngine.sanitizePaydayDay(day)
        context.hisabPrefsStore.edit { it[Keys.BUDGET_CYCLE_START_DAY] = safe }
    }

    suspend fun setDisplayName(name: String) {
        context.hisabPrefsStore.edit { it[Keys.DISPLAY_NAME] = name.trim().take(60) }
    }

    suspend fun setCustomAvatarDataUri(dataUri: String) {
        context.hisabPrefsStore.edit { it[Keys.CUSTOM_AVATAR_DATA_URI] = dataUri }
    }

    suspend fun setGooglePhotoUrl(url: String) {
        context.hisabPrefsStore.edit { it[Keys.GOOGLE_PHOTO_URL] = url.trim() }
    }

    suspend fun setGooglePhoto(url: String, uid: String) {
        context.hisabPrefsStore.edit {
            it[Keys.GOOGLE_PHOTO_URL] = url.trim()
            it[Keys.GOOGLE_PHOTO_UID] = uid.trim()
        }
    }

    suspend fun setHisabId(id: String) {
        context.hisabPrefsStore.edit { it[Keys.HISAB_ID] = id.trim().uppercase() }
    }

    suspend fun setMonitoringEnabled(enabled: Boolean) {
        context.hisabPrefsStore.edit { it[Keys.MONITORING_ENABLED] = enabled }
    }

    suspend fun setNotificationsConfig(bills: Boolean, budgets: Boolean, social: Boolean) {
        context.hisabPrefsStore.edit {
            it[Keys.NOTIFY_BILLS] = bills
            it[Keys.NOTIFY_BUDGETS] = budgets
            it[Keys.NOTIFY_SOCIAL] = social
        }
    }

    suspend fun setFullNotificationPreferences(
        dailyEnabled: Boolean,
        dailyHour: Int,
        dailyMinute: Int,
        dailyFrequency: String,
        bills: Boolean,
        debts: Boolean,
        goals: Boolean,
        budgets: Boolean,
        monthlySummary: Boolean,
        friendReminders: Boolean,
        social: Boolean,
        quietEnabled: Boolean,
        quietStartHour: Int,
        quietEndHour: Int,
    ) {
        context.hisabPrefsStore.edit {
            it[Keys.NOTIFY_DAILY_ENABLED] = dailyEnabled
            it[Keys.NOTIFY_DAILY_HOUR] = dailyHour.coerceIn(0, 23)
            it[Keys.NOTIFY_DAILY_MINUTE] = dailyMinute.coerceIn(0, 59)
            it[Keys.NOTIFY_DAILY_FREQUENCY] = dailyFrequency.takeIf { f -> f in setOf("DAILY", "WEEKDAYS", "WEEKLY") } ?: "DAILY"
            it[Keys.NOTIFY_BILLS] = bills
            it[Keys.NOTIFY_DEBTS] = debts
            it[Keys.NOTIFY_GOALS] = goals
            it[Keys.NOTIFY_BUDGETS] = budgets
            it[Keys.NOTIFY_MONTHLY_SUMMARY] = monthlySummary
            it[Keys.NOTIFY_FRIEND_REMINDERS] = friendReminders
            it[Keys.NOTIFY_SOCIAL] = social
            it[Keys.QUIET_HOURS_ENABLED] = quietEnabled
            it[Keys.QUIET_HOURS_START] = quietStartHour.coerceIn(0, 23)
            it[Keys.QUIET_HOURS_END] = quietEndHour.coerceIn(0, 23)
        }
    }

    suspend fun markNotifPermissionRationaleShown() {
        context.hisabPrefsStore.edit { it[Keys.NOTIF_RATIONALE_SHOWN] = true }
    }

    suspend fun saveCompanionHistoryJson(json: String) {
        context.hisabPrefsStore.edit { it[Keys.COMPANION_HISTORY_JSON] = json.take(4000) }
    }

    suspend fun recordFriendReminderSent(dayKey: String, countForDay: Int, cooldownsJson: String) {
        context.hisabPrefsStore.edit {
            it[Keys.FRIEND_REMINDER_DAY_KEY] = dayKey
            it[Keys.FRIEND_REMINDER_COUNT] = countForDay
            it[Keys.FRIEND_REMINDER_COOLDOWNS] = cooldownsJson.take(4000)
        }
    }

    val friendReminderCooldownsJson: Flow<String> = context.hisabPrefsStore.data.map {
        it[Keys.FRIEND_REMINDER_COOLDOWNS] ?: ""
    }

    suspend fun setPin(pin: String) {
        val cleaned = pin.filter { it.isDigit() }
        require(cleaned.length == 4) { "PIN must contain exactly 4 digits" }
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = saltBytes.joinToString("") { "%02x".format(it) }
        val hash = hashPinPbkdf2(cleaned, salt)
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
        if (pin.length != 4 || !pin.all { it.isDigit() }) return false
        val salt = prefs.pinSalt ?: return false
        val expected = prefs.pinHash ?: return false
        val candidate = if (expected.startsWith(PBKDF2_PREFIX)) {
            hashPinPbkdf2(pin, salt)
        } else {
            // Backwards-compatible verification for v1 single-round SHA-256 hashes
            hashPinLegacySha256(pin, salt)
        }
        return MessageDigest.isEqual(candidate.toByteArray(Charsets.UTF_8), expected.toByteArray(Charsets.UTF_8))
    }

    /**
     * Stretches the 4-digit PIN with PBKDF2-HMAC-SHA256 (10,000 iterations) so offline
     * brute-force attempts against DataStore snapshots are computationally expensive.
     */
    private fun hashPinPbkdf2(pin: String, salt: String): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(Charsets.UTF_8), PBKDF2_ITERATIONS, 256)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        val hex = key.joinToString("") { "%02x".format(it) }
        return "$PBKDF2_PREFIX$hex"
    }

    private fun hashPinLegacySha256(pin: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val PBKDF2_ITERATIONS = 10_000
        const val PBKDF2_PREFIX = "pbkdf2\$10000\$"
        const val CURRENT_ONBOARDING_SCHEMA_VERSION = 2
    }
}
