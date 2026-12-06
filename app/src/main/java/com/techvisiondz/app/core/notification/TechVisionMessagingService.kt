package com.techvisiondz.app.core.notification

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.techvisiondz.app.core.settings.SharedPrefsSettingsPreferences

private const val TAG = "TechVisionFCM"

class TechVisionMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        SharedPrefsSettingsPreferences(applicationContext).setFcmToken(token)
        // Never log the token itself: it is a credential that can be used to
        // deliver pushes to this device.
        Log.i(TAG, "FCM registration token refreshed and stored locally")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val notification = remoteMessage.notification
        val requestedChannelId = remoteMessage.data["channel_id"] ?: notification?.channelId
        val payload = NotificationPayload.from(
            data = remoteMessage.data,
            notificationTitle = notification?.title,
            notificationBody = notification?.body,
            notificationChannelId = notification?.channelId,
        )

        if (payload == null) {
            Log.w(
                TAG,
                "Ignoring FCM message without title/body (data keys: ${remoteMessage.data.keys})",
            )
            return
        }

        if (requestedChannelId != null && requestedChannelId != payload.channelId) {
            Log.w(
                TAG,
                "Unknown channel_id '$requestedChannelId' in FCM payload; using ${payload.channelId}",
            )
        }

        Log.d(TAG, "Displaying FCM notification on channel ${payload.channelId}")

        NotificationHelper.postNotification(
            context = applicationContext,
            channelId = payload.channelId,
            title = payload.title,
            body = payload.body,
            articleSlug = payload.articleSlug,
            targetRoute = payload.targetRoute,
        )
    }
}
