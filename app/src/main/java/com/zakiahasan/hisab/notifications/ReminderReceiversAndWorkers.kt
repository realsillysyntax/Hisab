package com.zakiahasan.hisab.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.zakiahasan.hisab.data.local.HisabDatabase
import com.zakiahasan.hisab.data.local.NotificationItemEntity
import com.zakiahasan.hisab.data.local.PreferencesRepository
import com.zakiahasan.hisab.data.remote.FriendReminderRepository
import com.zakiahasan.hisab.i18n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Invoked by AlarmManager for the user's daily expense-entry reminder even when the app is closed.
 * Triggers immediate evaluation and schedules the next day's alarm automatically.
 */
class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appCtx = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(appCtx).preferences.first()
                ReminderScheduler.enqueueImmediateCheck(appCtx, includeDailyEntry = true)
                ReminderScheduler.scheduleDailyEntryAlarm(appCtx, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/**
 * Reschedules local reminders after device reboot, app update, timezone change, or manual clock change.
 */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val relevant = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
        )
        if (action !in relevant) return
        val appCtx = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(appCtx).preferences.first()
                HisabNotificationChannels.ensureCreated(appCtx, prefs.language == AppLanguage.BN)
                ReminderScheduler.scheduleAll(appCtx, prefs)
                ReminderScheduler.enqueueImmediateCheck(appCtx, includeDailyEntry = false)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/**
 * Persistent background worker that evaluates upcoming bills, debts, goals, budgets, monthly cycle closing,
 * and pulls pending friend reminders from Firestore when signed in. Deduplicates every item via Room unique dedupeKey.
 */
class SmartReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return try {
            val ctx = applicationContext
            val prefs = PreferencesRepository(ctx).preferences.first()
            HisabNotificationChannels.ensureCreated(ctx, prefs.language == AppLanguage.BN)
            val db = HisabDatabase.getInstance(ctx)
            val dao = db.hisabDao()
            val includeDaily = inputData.getBoolean("include_daily", false)

            val bills = dao.observeBills().first()
            val debts = dao.observeDebts().first()
            val goals = dao.observeGoals().first()
            val budgets = dao.getAllBudgetsOnce()
            val transactions = dao.getAllTransactionsOnce()
            val existingKeys = dao.getAllNotificationsOnce().map { it.dedupeKey }.toSet()

            val pending = ReminderEvaluationEngine.evaluate(
                prefs = prefs,
                bills = bills,
                debts = debts,
                goals = goals,
                budgets = budgets,
                transactions = transactions,
                existingDedupeKeys = existingKeys,
                includeDailyEntryCheck = includeDaily,
            )

            for (item in pending) {
                val insertedRow = dao.insertNotificationIgnore(item.entity)
                if (insertedRow != -1L) {
                    HisabNotifier.postSystemNotification(
                        context = ctx,
                        item = item.entity,
                        channelId = item.channelId,
                        notificationOsId = item.notificationOsId,
                        prefs = prefs,
                    )
                }
            }

            // Pull unread friend reminders from Firestore when signed in (privacy-safe fallback when app closed/offline)
            val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
            if (!uid.isNullOrBlank() && prefs.notifyFriendRemindersEnabled) {
                val mutedUids = dao.getAllMutedFriendsOnce().map { it.senderUid }.toSet()
                val remote = FriendReminderRepository(ctx)
                val incoming = remote.fetchIncomingReminders(uid).getOrDefault(emptyList())
                for (rem in incoming) {
                    if (rem.fromUid in mutedUids) continue
                    val dedupeKey = "friend_rem:${rem.id}"
                    if (dao.hasNotificationDedupeKey(dedupeKey)) continue
                    val entity = NotificationItemEntity(
                        id = "frem_${rem.id.take(24)}",
                        category = NotificationConstants.CAT_FRIEND_REMINDER,
                        title = rem.title.ifBlank {
                            if (prefs.language == AppLanguage.BN) "বন্ধুর মিষ্টি রিমাইন্ডার" else "Friendly reminder"
                        },
                        body = rem.messageText,
                        deepLinkRoute = rem.deepLinkRoute.ifBlank { NotificationConstants.ROUTE_SPLITTER_GROUPS },
                        deepLinkEntityId = rem.refEntityId,
                        senderUid = rem.fromUid,
                        senderName = rem.fromName,
                        isRead = rem.status != "SENT",
                        createdAtMillis = rem.createdAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                        dedupeKey = dedupeKey,
                    )
                    val rowId = dao.insertNotificationIgnore(entity)
                    if (rowId != -1L && rem.status == "SENT") {
                        HisabNotifier.postSystemNotification(
                            context = ctx,
                            item = entity,
                            channelId = NotificationConstants.CH_FRIEND_REMINDERS,
                            notificationOsId = kotlin.math.abs(dedupeKey.hashCode()).coerceAtLeast(2000),
                            prefs = prefs,
                        )
                    }
                }
            }

            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
