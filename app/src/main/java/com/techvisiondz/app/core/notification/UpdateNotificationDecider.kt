package com.techvisiondz.app.core.notification

/**
 * Pure decision logic for update push notifications.
 */
object UpdateNotificationDecider {

    /**
     * Returns true if the update notification should be ignored.
     */
    fun shouldIgnoreUpdateNotification(
        installedVersionCode: Int,
        updateVersionCode: Int?,
        alreadyNotifiedForVersionOrHigher: Boolean,
    ): Boolean {
        if (updateVersionCode != null && updateVersionCode <= installedVersionCode) {
            return true
        }
        if (updateVersionCode != null && alreadyNotifiedForVersionOrHigher) {
            return true
        }
        return false
    }
}
