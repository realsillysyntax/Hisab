package com.zakiahasan.hisab.notifications

import com.zakiahasan.hisab.data.local.HisabDatabase
import com.zakiahasan.hisab.data.local.NotificationItemEntity
import com.zakiahasan.hisab.data.local.PreferencesRepository
import com.zakiahasan.hisab.data.remote.FriendReminderRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Real Firebase Cloud Messaging receiver for friend-to-friend reminders and server-triggered events.
 * Stores rotated FCM tokens securely under the signed-in user's private `/users/{uid}/fcmTokens` path
 * and ignores private financial fields so push payloads never leak wallet/balance data.
 */
class HisabMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val appCtx = applicationContext
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull() ?: return
        CoroutineScope(Dispatchers.IO).launch {
            FriendReminderRepository(appCtx).registerFcmToken(uid, token)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val appCtx = applicationContext
        val data = message.data
        val eventId = data["eventId"].orEmpty().ifBlank { message.messageId ?: "fcm_${System.currentTimeMillis()}" }
        val category = data["category"].orEmpty().ifBlank { NotificationConstants.CAT_FRIEND_REMINDER }
        val senderUid = data["senderUid"].orEmpty()
        val senderName = data["senderName"].orEmpty()
        val route = data["route"].orEmpty().ifBlank { NotificationConstants.ROUTE_HOME }
        val entityId = data["entityId"].orEmpty()
        val title = message.notification?.title ?: data["title"].orEmpty().ifBlank { "Hisab" }
        val body = message.notification?.body ?: data["body"].orEmpty()
        if (body.isBlank()) return

        CoroutineScope(Dispatchers.IO).launch {
            val prefs = PreferencesRepository(appCtx).preferences.first()
            if ((category == NotificationConstants.CAT_FRIEND_REMINDER || category == NotificationConstants.CAT_FRIEND_EVENT) &&
                !prefs.notifyFriendRemindersEnabled && !prefs.notifySocialMonitoringEnabled
            ) return@launch
            val dao = HisabDatabase.getInstance(appCtx).hisabDao()
            if (senderUid.isNotBlank()) {
                val muted = dao.getAllMutedFriendsOnce().any { it.senderUid == senderUid }
                if (muted) return@launch
            }
            val dedupeKey = "fcm:$eventId"
            val item = NotificationItemEntity(
                id = "fcm_${abs(dedupeKey.hashCode())}",
                category = category,
                title = title.take(100),
                body = body.take(300),
                deepLinkRoute = route,
                deepLinkEntityId = entityId,
                senderUid = senderUid,
                senderName = senderName.take(80),
                isRead = false,
                createdAtMillis = System.currentTimeMillis(),
                dedupeKey = dedupeKey,
            )
            val inserted = dao.insertNotificationIgnore(item)
            if (inserted != -1L) {
                val channel = when (category) {
                    NotificationConstants.CAT_FRIEND_REMINDER,
                    NotificationConstants.CAT_FRIEND_EVENT -> NotificationConstants.CH_FRIEND_REMINDERS
                    NotificationConstants.CAT_BILL -> NotificationConstants.CH_BILLS
                    NotificationConstants.CAT_DEBT -> NotificationConstants.CH_DEBTS
                    NotificationConstants.CAT_MONTHLY_SUMMARY -> NotificationConstants.CH_MONTHLY_SUMMARY
                    else -> NotificationConstants.CH_GOALS_BUDGETS
                }
                HisabNotifier.postSystemNotification(
                    context = appCtx,
                    item = item,
                    channelId = channel,
                    notificationOsId = abs(dedupeKey.hashCode()).coerceAtLeast(3000),
                    prefs = prefs,
                )
            }
        }
    }
}
