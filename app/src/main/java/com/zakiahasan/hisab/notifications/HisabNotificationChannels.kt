package com.zakiahasan.hisab.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.zakiahasan.hisab.MainActivity
import com.zakiahasan.hisab.R
import com.zakiahasan.hisab.data.local.NotificationItemEntity
import com.zakiahasan.hisab.data.local.UserPreferences
import com.zakiahasan.hisab.i18n.AppLanguage

object HisabNotificationChannels {
    fun ensureCreated(context: Context, isBangla: Boolean = false) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channels = listOf(
            NotificationChannel(
                NotificationConstants.CH_DAILY_ENTRY,
                if (isBangla) "দৈনিক হিসাব রিমাইন্ডার" else "Daily Entry Reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = if (isBangla) "প্রতিদিনের খরচ লিখে রাখার হালকা রিমাইন্ডার" else "Gentle daily check-ins to log expenses"
            },
            NotificationChannel(
                NotificationConstants.CH_BILLS,
                if (isBangla) "বিল ও নিয়মিত পেমেন্ট" else "Bills & Recurring Payments",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = if (isBangla) "আসন্ন ও বকেয়া বিলের সতর্কতা" else "Upcoming and overdue recurring bill reminders"
            },
            NotificationChannel(
                NotificationConstants.CH_DEBTS,
                if (isBangla) "দেনা ও পাওনা" else "Debts & Receivables",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = if (isBangla) "দেনা পরিশোধ ও পাওনা টাকার রিমাইন্ডার" else "Repayment and money-receivable reminders"
            },
            NotificationChannel(
                NotificationConstants.CH_GOALS_BUDGETS,
                if (isBangla) "বাজেট ও সঞ্চয়ের লক্ষ্য" else "Budgets & Savings Goals",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = if (isBangla) "বাজেটের গতি ও সঞ্চয়ের মাইলফলক" else "Budget pacing alerts and savings milestones"
            },
            NotificationChannel(
                NotificationConstants.CH_MONTHLY_SUMMARY,
                if (isBangla) "মাসিক হিসাব ও সারসংক্ষেপ" else "Monthly Reports & Closing",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = if (isBangla) "মাস শেষের চেক-ইন ও রিপোর্ট তৈরি বার্তা" else "Month-end closing and monthly report summaries"
            },
            NotificationChannel(
                NotificationConstants.CH_FRIEND_REMINDERS,
                if (isBangla) "বন্ধুদের রিমাইন্ডার" else "Friend Reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = if (isBangla) "যৌথ খরচ বা পাওনা নিয়ে বন্ধুদের বন্ধুত্বপূর্ণ রিমাইন্ডার" else "Friendly nudges from friends about shared expenses"
            },
        )
        mgr.createNotificationChannels(channels)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        val enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!enabled) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun openAppNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}

object HisabNotifier {
    /**
     * Posts a real system notification respecting Android permission, Quiet Hours (except explicit test notifications),
     * and lock-screen privacy visibility. Returns true if posted to the OS tray.
     */
    fun postSystemNotification(
        context: Context,
        item: NotificationItemEntity,
        channelId: String,
        notificationOsId: Int,
        prefs: UserPreferences,
        ignoreQuietHours: Boolean = false,
    ): Boolean {
        HisabNotificationChannels.ensureCreated(context, prefs.language == AppLanguage.BN)
        if (!HisabNotificationChannels.hasNotificationPermission(context)) return false
        if (!ignoreQuietHours && QuietHoursEvaluator.isQuietNow(
                enabled = prefs.quietHoursEnabled,
                startHour = prefs.quietHoursStartHour,
                endHour = prefs.quietHoursEndHour,
            )
        ) {
            return false
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NotificationConstants.EXTRA_ROUTE, item.deepLinkRoute)
            putExtra(NotificationConstants.EXTRA_ENTITY_ID, item.deepLinkEntityId)
            putExtra(NotificationConstants.EXTRA_NOTIF_ID, item.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationOsId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(item.title)
            .setContentText(item.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(item.body))
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(pendingIntent)
            .setPriority(
                if (channelId == NotificationConstants.CH_BILLS || channelId == NotificationConstants.CH_FRIEND_REMINDERS) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationOsId, builder.build())
            true
        }.getOrDefault(false)
    }

    fun sendTestNotification(context: Context, prefs: UserPreferences): Boolean {
        val bn = prefs.language == AppLanguage.BN
        val item = NotificationItemEntity(
            id = "test_${System.currentTimeMillis()}",
            category = NotificationConstants.CAT_SYSTEM,
            title = if (bn) "হিসাব টেস্ট নোটিফিকেশন" else "Hisab test notification",
            body = if (bn) "সব ঠিক আছে! আপনার ডিভাইসে রিমাইন্ডার সঠিকভাবে কাজ করছে।"
            else "All set! Reminders are working properly on your device.",
            deepLinkRoute = NotificationConstants.ROUTE_SETTINGS_NOTIFICATIONS,
            dedupeKey = "test_${System.currentTimeMillis()}",
        )
        return postSystemNotification(
            context = context,
            item = item,
            channelId = NotificationConstants.CH_DAILY_ENTRY,
            notificationOsId = 9991,
            prefs = prefs,
            ignoreQuietHours = true,
        )
    }
}
