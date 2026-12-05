package com.techvisiondz.app.core.update

import android.content.Context
import com.techvisiondz.app.R
import com.techvisiondz.app.core.notification.NotificationHelper

/**
 * Posts at most one notification per release.
 *
 * This is only a *hint* that an update exists: tapping it opens the Update
 * Center (or the mandatory screen when the validated policy requires it). The
 * notification never downloads, installs or declares an update complete.
 *
 * Dedupe: the highest version the user was already notified about is persisted;
 * a later check for the same (or an older) release is silent. Deferring an
 * optional release also suppresses its notification until a newer release
 * appears.
 */
object UpdateNotifier {

    /** Stable notification id so repeated checks update rather than pile up. */
    const val UPDATE_NOTIFICATION_ID = 740_217

    fun notifyIfNeeded(context: Context, result: UpdateCheckResult) {
        val available = result as? UpdateCheckResult.Available ?: return
        val release = available.release
        val prefs = SharedPrefsUpdatePreferences(context)

        val alreadyNotified = prefs.notifiedVersionCode()?.let { it >= release.versionCode } == true
        if (alreadyNotified) return

        val deferred = prefs.deferredVersionCode() == release.versionCode
        if (!available.policy.isMandatory && deferred) return

        val title = if (available.policy.isMandatory) {
            context.getString(R.string.update_notification_title_mandatory)
        } else {
            context.getString(R.string.update_notification_title)
        }
        val body = if (available.policy.isMandatory) {
            context.getString(R.string.update_notification_body_mandatory)
        } else {
            context.getString(R.string.update_notification_body, release.versionName)
        }

        // Same announcements channel, same app project and token; only a
        // distinct update type/route is added so article pushes are untouched.
        val posted = NotificationHelper.postNotification(
            context = context,
            channelId = NotificationHelper.CHANNEL_ANNOUNCEMENTS_ID,
            title = title,
            body = body,
            targetRoute = NotificationHelper.ROUTE_UPDATE_CENTER,
            notificationId = UPDATE_NOTIFICATION_ID,
        )
        // Mark only when the notification was really shown; otherwise a later
        // check (or push) can still inform the user once they enable it.
        if (posted) prefs.markNotified(release.versionCode)
    }
}
