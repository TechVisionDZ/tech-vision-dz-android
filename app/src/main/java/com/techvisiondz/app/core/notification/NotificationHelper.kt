package com.techvisiondz.app.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.techvisiondz.app.MainActivity
import com.techvisiondz.app.R
import com.techvisiondz.app.core.settings.SharedPrefsSettingsPreferences

private const val TAG = "NotificationHelper"

object NotificationHelper {

    const val CHANNEL_NEWS_ID = "techvision_news_channel"
    const val CHANNEL_ANNOUNCEMENTS_ID = "techvision_announcements_channel"
    const val CHANNEL_ALERTS_ID = "techvision_alerts_channel"

    /** Every channel this app creates. Payload channel ids are validated against it. */
    val knownChannelIds: Set<String> = setOf(
        CHANNEL_NEWS_ID,
        CHANNEL_ANNOUNCEMENTS_ID,
        CHANNEL_ALERTS_ID,
    )

    const val EXTRA_ARTICLE_SLUG = "article_slug"
    const val EXTRA_TARGET_ROUTE = "target_route"

    /** In-app route for update notifications (the Update Center). */
    const val ROUTE_UPDATE_CENTER = "update_center"

    /**
     * Returns [channelId] when it matches a channel this app created, otherwise
     * the safe default (news). An invalid FCM `channel_id` must never cause the
     * notification to be silently dropped.
     */
    fun normalizeChannelId(channelId: String?): String =
        if (channelId != null && channelId in knownChannelIds) channelId else CHANNEL_NEWS_ID

    /** True when Android 13+ runtime permission allows posting notifications. */
    fun hasPostNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    /** Live status: runtime permission granted *and* notifications enabled in system settings. */
    fun areNotificationsAllowed(context: Context): Boolean =
        hasPostNotificationPermission(context) &&
            runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }
                .getOrDefault(true)

    fun createNotificationChannels(context: Context) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val newsChannel = NotificationChannel(
            CHANNEL_NEWS_ID,
            context.getString(R.string.notif_channel_news_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notif_channel_news_desc)
        }

        val announcementsChannel = NotificationChannel(
            CHANNEL_ANNOUNCEMENTS_ID,
            context.getString(R.string.notif_channel_announcements_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notif_channel_announcements_desc)
        }

        val alertsChannel = NotificationChannel(
            CHANNEL_ALERTS_ID,
            context.getString(R.string.notif_channel_alerts_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notif_channel_alerts_desc)
        }

        notificationManager.createNotificationChannels(
            listOf(newsChannel, announcementsChannel, alertsChannel),
        )
    }

    /**
     * Posts a notification and reports whether it was actually displayed.
     *
     * The return value lets update hints mark a release as "notified" only when
     * the user could really see it; a push suppressed by a disabled category or
     * missing POST_NOTIFICATIONS permission must not silently consume the
     * one-notification-per-release slot.
     */
    fun postNotification(
        context: Context,
        channelId: String,
        title: String,
        body: String,
        articleSlug: String? = null,
        targetRoute: String? = null,
        notificationId: Int = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
    ): Boolean {
        val safeChannelId = normalizeChannelId(channelId)
        if (safeChannelId != channelId) {
            Log.w(TAG, "Unknown notification channel '$channelId'; using $safeChannelId")
        }
        val prefs = SharedPrefsSettingsPreferences(context)
        if (!prefs.isNotificationsEnabled()) return false

        when (safeChannelId) {
            CHANNEL_NEWS_ID -> if (!prefs.isNewsNotificationsEnabled()) return false
            CHANNEL_ANNOUNCEMENTS_ID -> if (!prefs.isAnnouncementsNotificationsEnabled()) return false
            CHANNEL_ALERTS_ID -> if (!prefs.isAlertsNotificationsEnabled()) return false
        }

        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!articleSlug.isNullOrBlank()) {
                putExtra(EXTRA_ARTICLE_SLUG, articleSlug)
            }
            if (!targetRoute.isNullOrBlank()) {
                putExtra(EXTRA_TARGET_ROUTE, targetRoute)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, safeChannelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (safeChannelId == CHANNEL_ALERTS_ID) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                },
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            if (!notificationManager.areNotificationsEnabled()) {
                Log.d(TAG, "Notification suppressed: notifications are disabled by the user/system")
                return false
            }
            notificationManager.notify(notificationId, builder.build())
            return true
        } catch (exception: SecurityException) {
            Log.w(TAG, "Notification suppressed: POST_NOTIFICATIONS permission not granted", exception)
            return false
        } catch (exception: Exception) {
            Log.w(TAG, "Failed to post notification on channel $safeChannelId", exception)
            return false
        }
    }
}
