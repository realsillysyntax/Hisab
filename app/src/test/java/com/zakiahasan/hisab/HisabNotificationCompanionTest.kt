package com.zakiahasan.hisab

import android.content.Context
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.zakiahasan.hisab.companion.CompanionDialogueLibrary
import com.zakiahasan.hisab.companion.CompanionEngine
import com.zakiahasan.hisab.companion.CompanionTopic
import com.zakiahasan.hisab.data.local.BudgetEntity
import com.zakiahasan.hisab.data.local.DebtEntity
import com.zakiahasan.hisab.data.local.FriendMuteEntity
import com.zakiahasan.hisab.data.local.HisabDatabase
import com.zakiahasan.hisab.data.local.NotificationItemEntity
import com.zakiahasan.hisab.data.local.RecurringBillEntity
import com.zakiahasan.hisab.data.local.SavingsGoalEntity
import com.zakiahasan.hisab.data.local.TransactionEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.data.remote.FriendReminderError
import com.zakiahasan.hisab.data.remote.FriendReminderRules
import com.zakiahasan.hisab.i18n.AppLanguage
import com.zakiahasan.hisab.i18n.EnglishStrings
import com.zakiahasan.hisab.notifications.DailyReminderScheduleCalculator
import com.zakiahasan.hisab.notifications.NotificationConstants
import com.zakiahasan.hisab.notifications.QuietHoursEvaluator
import com.zakiahasan.hisab.notifications.ReminderEvaluationEngine
import com.zakiahasan.hisab.ui.HisabUiState
import com.zakiahasan.hisab.ui.components.CompanionBannerCard
import com.zakiahasan.hisab.ui.components.FriendReminderDialog
import com.zakiahasan.hisab.ui.components.NotificationsPreferencesCard
import com.zakiahasan.hisab.ui.screens.NotificationCenterScreen
import com.zakiahasan.hisab.ui.theme.HisabTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-xxhdpi")
class HisabNotificationCompanionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun calMillis(year: Int, monthZero: Int, day: Int, hour: Int, minute: Int, tz: TimeZone): Long {
        return Calendar.getInstance(tz).apply {
            set(year, monthZero, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun quietHoursEvaluatorHandlesOvernightAndDaytimeWindows() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        val lateNight = calMillis(2026, Calendar.DECEMBER, 28, 23, 15, dhaka)
        val earlyMorning = calMillis(2026, Calendar.DECEMBER, 28, 6, 30, dhaka)
        val midDay = calMillis(2026, Calendar.DECEMBER, 28, 12, 0, dhaka)

        // Overnight 22 -> 07
        assertTrue(QuietHoursEvaluator.isQuietNow(true, 22, 7, lateNight, dhaka))
        assertTrue(QuietHoursEvaluator.isQuietNow(true, 22, 7, earlyMorning, dhaka))
        assertFalse(QuietHoursEvaluator.isQuietNow(true, 22, 7, midDay, dhaka))
        // Disabled
        assertFalse(QuietHoursEvaluator.isQuietNow(false, 22, 7, lateNight, dhaka))
        // Daytime 13 -> 15
        val napTime = calMillis(2026, Calendar.DECEMBER, 28, 14, 0, dhaka)
        assertTrue(QuietHoursEvaluator.isQuietNow(true, 13, 15, napTime, dhaka))
        assertFalse(QuietHoursEvaluator.isQuietNow(true, 13, 15, midDay, dhaka))
    }

    @Test
    fun dailyReminderScheduleRespectsFrequencyAndTimezone() {
        val dhaka = TimeZone.getTimeZone("Asia/Dhaka")
        // Saturday Dec 26, 2026 21:00
        val satNight = calMillis(2026, Calendar.DECEMBER, 26, 21, 0, dhaka)

        val nextDaily = DailyReminderScheduleCalculator.computeNextTriggerMillis(
            hour = 20, minute = 30, frequency = NotificationConstants.FREQ_DAILY, nowMillis = satNight, timeZone = dhaka
        )
        val nextDailyCal = Calendar.getInstance(dhaka).apply { timeInMillis = nextDaily }
        assertEquals(27, nextDailyCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(20, nextDailyCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, nextDailyCal.get(Calendar.MINUTE))

        val nextWeekday = DailyReminderScheduleCalculator.computeNextTriggerMillis(
            hour = 20, minute = 30, frequency = NotificationConstants.FREQ_WEEKDAYS, nowMillis = satNight, timeZone = dhaka
        )
        val nextWeekdayCal = Calendar.getInstance(dhaka).apply { timeInMillis = nextWeekday }
        // Skips Sunday Dec 27 -> Monday Dec 28
        assertEquals(Calendar.MONDAY, nextWeekdayCal.get(Calendar.DAY_OF_WEEK))

        val nextWeekly = DailyReminderScheduleCalculator.computeNextTriggerMillis(
            hour = 20, minute = 30, frequency = NotificationConstants.FREQ_WEEKLY, nowMillis = satNight, timeZone = dhaka
        )
        val nextWeeklyCal = Calendar.getInstance(dhaka).apply { timeInMillis = nextWeekly }
        assertEquals(Calendar.SUNDAY, nextWeeklyCal.get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun reminderEvaluationEngineCoversAllCategoriesAndDeduplicates() {
        val utc = TimeZone.getTimeZone("UTC")
        // Dec 30, 2026 (month-end closing window: last 2 days of month)
        val now = calMillis(2026, Calendar.DECEMBER, 30, 18, 0, utc)
        val prefs = UserPreferences(language = AppLanguage.EN, defaultCurrency = "BDT")
        val bill = RecurringBillEntity(
            id = "bill_1", title = "Internet", amountMinor = 100000, currency = "BDT",
            accountId = "acc_1", schedule = "MONTHLY", nextDueMillis = now + 86_400_000L, active = true,
        )
        val debt = DebtEntity(
            id = "debt_1", personName = "Rafi", direction = "LENT", originalMinor = 50000,
            remainingMinor = 50000, currency = "BDT", dueDateMillis = now + 86_400_000L, settled = false,
        )
        val goal = SavingsGoalEntity(
            id = "goal_1", title = "Laptop", targetMinor = 100000, savedMinor = 85000, currency = "BDT",
        )
        val budget = BudgetEntity(
            id = "bud_1", name = "Food", categoryId = "cat_food", limitMinor = 100000,
        )
        val tx = TransactionEntity(
            id = "tx_1", txType = "EXPENSE", amountMinor = 90000, originalCurrency = "BDT",
            reportingAmountMinor = 90000, reportingCurrency = "BDT", categoryId = "cat_food",
            accountId = "acc_1", txTimestampMillis = now,
        )

        val generated = ReminderEvaluationEngine.evaluate(
            prefs = prefs,
            bills = listOf(bill),
            debts = listOf(debt),
            goals = listOf(goal),
            budgets = listOf(budget),
            transactions = listOf(tx),
            existingDedupeKeys = emptySet(),
            nowMillis = now,
            timeZone = utc,
            includeDailyEntryCheck = true,
        )
        val categories = generated.map { it.entity.category }.toSet()
        assertTrue(NotificationConstants.CAT_DAILY_ENTRY in categories)
        assertTrue(NotificationConstants.CAT_BILL in categories)
        assertTrue(NotificationConstants.CAT_DEBT in categories)
        assertTrue(NotificationConstants.CAT_GOAL in categories)
        assertTrue(NotificationConstants.CAT_BUDGET in categories)
        assertTrue(NotificationConstants.CAT_MONTHLY_SUMMARY in categories)

        // Deduplication: passing existing keys produces empty output
        val secondRun = ReminderEvaluationEngine.evaluate(
            prefs = prefs,
            bills = listOf(bill),
            debts = listOf(debt),
            goals = listOf(goal),
            budgets = listOf(budget),
            transactions = listOf(tx),
            existingDedupeKeys = generated.map { it.entity.dedupeKey }.toSet(),
            nowMillis = now,
            timeZone = utc,
            includeDailyEntryCheck = true,
        )
        assertTrue(secondRun.isEmpty())

        // Bengali localization generates non-empty Bengali reminders
        val bnPrefs = prefs.copy(language = AppLanguage.BN, useBanglaDigits = true)
        val bnGenerated = ReminderEvaluationEngine.evaluate(
            prefs = bnPrefs,
            bills = listOf(bill),
            debts = emptyList(),
            goals = emptyList(),
            budgets = emptyList(),
            transactions = emptyList(),
            existingDedupeKeys = emptySet(),
            nowMillis = now,
            timeZone = utc,
            includeDailyEntryCheck = true,
        )
        assertTrue(bnGenerated.isNotEmpty())
        assertTrue(bnGenerated.all { it.entity.title.isNotBlank() && it.entity.body.isNotBlank() })
    }

    @Test
    fun companionLibraryAndEngineRotateWithoutBackToBackRepeats() {
        assertTrue(CompanionDialogueLibrary.lines.size >= 50)
        assertTrue(CompanionDialogueLibrary.friendReminderPresets.size >= 5)

        // Every topic has EN & BN messages
        CompanionTopic.entries.forEach { topic ->
            val pickedEn = CompanionEngine.pickMessage(topic, isBangla = false)
            val pickedBn = CompanionEngine.pickMessage(topic, isBangla = true)
            assertTrue(pickedEn.title.isNotBlank() && pickedEn.body.isNotBlank())
            assertTrue(pickedBn.title.isNotBlank() && pickedBn.body.isNotBlank())
        }

        // Cooldown holds message; after cooldown it rotates to a different message
        val t0 = 1_760_000_000_000L
        val first = CompanionEngine.pickMessage(CompanionTopic.BILLS_UPCOMING, isBangla = false, nowMillis = t0)
        val history = CompanionEngine.recordShown("", first, t0)
        val withinCooldown = CompanionEngine.pickMessage(
            CompanionTopic.BILLS_UPCOMING, isBangla = false, historyJson = history, nowMillis = t0 + 3_600_000L
        )
        assertEquals(first.id, withinCooldown.id)
        val afterCooldown = CompanionEngine.pickMessage(
            CompanionTopic.BILLS_UPCOMING, isBangla = false, historyJson = history, nowMillis = t0 + 8L * 3_600_000L
        )
        assertNotEquals(first.id, afterCooldown.id)
    }

    @Test
    fun friendReminderRulesEnforcePrivacyCooldownAndDailyCap() {
        val now = 1_760_000_000_000L
        assertEquals(
            FriendReminderError.NOT_SIGNED_IN,
            FriendReminderRules.validateSend(null, "u2", "Hi", false, false, "k", emptyMap(), "2026-12-28", "", 0, now),
        )
        assertEquals(
            FriendReminderError.NO_TARGET_UID,
            FriendReminderRules.validateSend("u1", "", "Hi", false, false, "k", emptyMap(), "2026-12-28", "", 0, now),
        )
        assertEquals(
            FriendReminderError.SELF_TARGET,
            FriendReminderRules.validateSend("u1", "u1", "Hi", false, false, "k", emptyMap(), "2026-12-28", "", 0, now),
        )
        assertEquals(
            FriendReminderError.BLOCKED,
            FriendReminderRules.validateSend("u1", "u2", "Hi", true, false, "k", emptyMap(), "2026-12-28", "", 0, now),
        )
        assertEquals(
            FriendReminderError.MUTED,
            FriendReminderRules.validateSend("u1", "u2", "Hi", false, true, "k", emptyMap(), "2026-12-28", "", 0, now),
        )
        assertEquals(
            FriendReminderError.COOLDOWN_ACTIVE,
            FriendReminderRules.validateSend("u1", "u2", "Hi", false, false, "k", mapOf("k" to now - 3_600_000L), "2026-12-28", "2026-12-28", 1, now),
        )
        assertEquals(
            FriendReminderError.DAILY_LIMIT_REACHED,
            FriendReminderRules.validateSend("u1", "u2", "Hi", false, false, "k", emptyMap(), "2026-12-28", "2026-12-28", 5, now),
        )
        assertEquals(
            FriendReminderError.NONE,
            FriendReminderRules.validateSend("u1", "u2", "Friendly nudge", false, false, "k", mapOf("k" to now - 25L * 3_600_000L), "2026-12-28", "2026-12-28", 4, now),
        )
        assertEquals(32, FriendReminderRules.hashToken("sample_fcm_token").length)
    }

    @Test
    fun notificationAndMuteTablesDeduplicateAndPersistInRoomV5() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, HisabDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.hisabDao()
            val notif = NotificationItemEntity(
                id = "n1", category = NotificationConstants.CAT_BILL, title = "Bill due", body = "Internet tomorrow",
                deepLinkRoute = NotificationConstants.ROUTE_PLAN_BILLS, dedupeKey = "bill_1_2026-12-28",
                createdAtMillis = 1000L,
            )
            val firstId = dao.insertNotificationIgnore(notif)
            val dupId = dao.insertNotificationIgnore(notif.copy(id = "n2"))
            assertTrue(firstId > 0L)
            assertEquals(-1L, dupId)
            dao.markNotificationRead("n1")
            assertTrue(dao.getAllNotificationsOnce().first().isRead)
            dao.upsertMutedFriend(FriendMuteEntity("u_spam", "Spammer", 2000L))
            assertTrue(dao.getAllMutedFriendsOnce().map { it.senderUid }.contains("u_spam"))
            dao.deleteMutedFriend("u_spam")
            assertTrue(dao.getAllMutedFriendsOnce().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun notificationCenterScreenRendersFiltersAndActions() {
        var markAllClicked = false
        val item = NotificationItemEntity(
            id = "n_friend_1",
            category = NotificationConstants.CAT_FRIEND_REMINDER,
            title = "Friendly reminder from Rafi",
            body = "Just checking in on dinner split!",
            deepLinkRoute = NotificationConstants.ROUTE_SPLITTER_GROUPS,
            senderUid = "u_rafi",
            senderName = "Rafi",
            isRead = false,
            dedupeKey = "frem_1",
            createdAtMillis = System.currentTimeMillis(),
        )
        val state = HisabUiState(
            prefs = UserPreferences(quietHoursEnabled = true, quietHoursStartHour = 0, quietHoursEndHour = 23),
            strings = EnglishStrings,
            notifications = listOf(item),
            unreadNotificationCount = 1,
            ready = true,
        )
        composeRule.setContent {
            HisabTheme {
                NotificationCenterScreen(
                    state = state,
                    hasOsPermission = false,
                    onBack = {},
                    onOpenNotification = {},
                    onMarkRead = {},
                    onMarkAllRead = { markAllClicked = true },
                    onDeleteNotification = {},
                    onClearAll = {},
                    onMuteSender = { _, _ -> },
                    onUnmuteSender = {},
                    onBlockSender = {},
                    onRequestEnablePermission = {},
                    onOpenOsSettings = {},
                )
            }
        }
        composeRule.onNodeWithTag("notification_center_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("notif_permission_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("notif_quiet_hours_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Friendly reminder from Rafi").assertIsDisplayed()
        composeRule.onNodeWithTag("notif_mark_all_read").performClick()
        assertTrue(markAllClicked)
    }

    @Test
    fun friendReminderDialogRequiresExplicitSendAndCompanionRotates() {
        var sentPreset: String? = null
        composeRule.setContent {
            HisabTheme {
                FriendReminderDialog(
                    targetName = "Rafi",
                    targetUid = "u_rafi",
                    senderName = "Edgar",
                    amountFormatted = "৳500",
                    contextTitle = "Dinner",
                    isBangla = false,
                    strings = EnglishStrings,
                    onDismiss = {},
                    onSendExplicitly = { presetId, _, _ -> sentPreset = presetId },
                )
            }
        }
        composeRule.onNodeWithTag("friend_reminder_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("confirm_send_friend_reminder").performClick()
        assertTrue(!sentPreset.isNullOrBlank())
    }

    @Test
    fun expandedNotificationsPreferencesShowsAllSmartControls() {
        val state = HisabUiState(strings = EnglishStrings, ready = true)
        composeRule.setContent {
            HisabTheme {
                androidx.compose.foundation.layout.Column(
                    modifier = androidx.compose.ui.Modifier.verticalScroll(
                        rememberScrollState()
                    )
                ) {
                    NotificationsPreferencesCard(
                        state = state,
                        expanded = true,
                        onToggleExpanded = {},
                        hasOsPermission = false,
                    )
                }
            }
        }
        composeRule.onNodeWithTag("toggle_notify_daily").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_notify_bills").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_quiet_hours").assertExists()
        composeRule.onNodeWithTag("settings_send_test_notif_btn").assertExists()
    }
}
