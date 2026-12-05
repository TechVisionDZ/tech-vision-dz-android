package com.techvisiondz.app.core.notification

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.techvisiondz.app.BuildConfig
import com.techvisiondz.app.core.settings.SharedPrefsSettingsPreferences
import com.techvisiondz.app.core.update.SharedPrefsUpdatePreferences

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

        if (payload.isUpdate) {
            val versionCode = payload.updateVersionCode
            val alreadyNotified = if (versionCode == null) {
                false
            } else {
                SharedPrefsUpdatePreferences(applicationContext)
                    .notifiedVersionCode()
                    ?.let { it >= versionCode } == true
            }
            if (UpdateNotificationDecider.shouldIgnoreUpdateNotification(
                    installedVersionCode = BuildConfig.VERSION_CODE,
                    updateVersionCode = versionCode,
                    alreadyNotifiedForVersionOrHigher = alreadyNotified,
                )
            ) {
                if (versionCode != null && versionCode <= BuildConfig.VERSION_CODE) {
                    Log.i(
                        TAG,
                        "Ignoring update notification for version $versionCode (installed ${BuildConfig.VERSION_CODE})",
                    )
                } else if (versionCode != null && alreadyNotified) {
                    Log.i(TAG, "Ignoring duplicate update notification for version $versionCode")
                }
                return
            }
        }

        Log.d(
            TAG,
            if (payload.isUpdate) {
                "Displaying update notification for version ${payload.updateVersionCode}"
            } else {
                "Displaying FCM notification on channel ${payload.channelId}"
            },
        )

        val posted = NotificationHelper.postNotification(
            context = applicationContext,
            channelId = payload.channelId,
            title = payload.title,
            body = payload.body,
            articleSlug = payload.articleSlug,
            targetRoute = payload.targetRoute,
            notificationId = if (payload.isUpdate) {
                com.techvisiondz.app.core.update.UpdateNotifier.UPDATE_NOTIFICATION_ID
            } else {
                (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
            },
        )

        if (payload.isUpdate && posted) {
            payload.updateVersionCode?.let { version ->
                SharedPrefsUpdatePreferences(applicationContext).markNotified(version)
            }
        }
    }

    /**
     * Dedupe per release. Article notifications are never affected; update
     * pushes without a version code are still shown (they cannot be deduped
     * reliably, and dropping a real update hint is worse).
     */
    private fun isDuplicateUpdate(versionCode: Int?): Boolean {
        if (versionCode == null) return false
        val alreadyNotified = SharedPrefsUpdatePreferences(applicationContext)
            .notifiedVersionCode()
            ?.let { it >= versionCode } == true
        return alreadyNotified
    }
}
