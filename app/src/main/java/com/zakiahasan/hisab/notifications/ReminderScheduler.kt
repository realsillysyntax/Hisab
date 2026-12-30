package com.zakiahasan.hisab.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.zakiahasan.hisab.data.local.UserPreferences
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    /**
     * Schedules both persistent WorkManager checks (bills, debts, goals, budgets, monthly summary, friend inbox sync)
     * and an AlarmManager wake-up (`setAndAllowWhileIdle`, Play Policy compliant without restricted USE_EXACT_ALARM)
     * for the user's chosen daily expense-entry reminder time.
     */
    fun scheduleAll(context: Context, prefs: UserPreferences) {
        val appCtx = context.applicationContext
        scheduleDailyEntryAlarm(appCtx, prefs)
        schedulePeriodicWork(appCtx)
    }

    fun scheduleDailyEntryAlarm(context: Context, prefs: UserPreferences) {
        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = NotificationConstants.ACTION_DAILY_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            context,
            NotificationConstants.ALARM_REQ_DAILY_ENTRY,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (!prefs.notifyDailyEntryEnabled) {
            alarmMgr.cancel(pi)
            return
        }
        val triggerAt = DailyReminderScheduleCalculator.computeNextTriggerMillis(
            hour = prefs.notifyDailyEntryHour,
            minute = prefs.notifyDailyEntryMinute,
            frequency = prefs.notifyDailyEntryFrequency,
        )
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmMgr.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                alarmMgr.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }
    }

    fun schedulePeriodicWork(context: Context) {
        val request = PeriodicWorkRequestBuilder<SmartReminderWorker>(12, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .setRequiresBatteryNotLow(false)
                    .build()
            )
            .setInputData(workDataOf("include_daily" to false))
            .build()
        runCatching {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                NotificationConstants.WORK_PERIODIC_REMINDERS,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }

    fun enqueueImmediateCheck(context: Context, includeDailyEntry: Boolean = false) {
        val request = OneTimeWorkRequestBuilder<SmartReminderWorker>()
            .setInputData(workDataOf("include_daily" to includeDailyEntry))
            .build()
        runCatching {
            WorkManager.getInstance(context).enqueueUniqueWork(
                NotificationConstants.WORK_IMMEDIATE_REMINDERS,
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }
    }

    fun cancelAll(context: Context) {
        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = NotificationConstants.ACTION_DAILY_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            context,
            NotificationConstants.ALARM_REQ_DAILY_ENTRY,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmMgr?.cancel(pi)
        runCatching {
            WorkManager.getInstance(context).cancelUniqueWork(NotificationConstants.WORK_PERIODIC_REMINDERS)
        }
    }
}
