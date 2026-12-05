package com.techvisiondz.app.core.notification

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateNotificationDeciderTest {

    @Test
    fun ignoresOlderReleaseNotification() {
        val ignore = UpdateNotificationDecider.shouldIgnoreUpdateNotification(
            installedVersionCode = 25,
            updateVersionCode = 24,
            alreadyNotifiedForVersionOrHigher = false,
        )
        assertTrue(ignore)
    }

    @Test
    fun ignoresCurrentInstalledVersionNotification() {
        val ignore = UpdateNotificationDecider.shouldIgnoreUpdateNotification(
            installedVersionCode = 25,
            updateVersionCode = 25,
            alreadyNotifiedForVersionOrHigher = false,
        )
        assertTrue(ignore)
    }

    @Test
    fun allowsNewerReleaseNotification() {
        val ignore = UpdateNotificationDecider.shouldIgnoreUpdateNotification(
            installedVersionCode = 25,
            updateVersionCode = 26,
            alreadyNotifiedForVersionOrHigher = false,
        )
        assertFalse(ignore)
    }

    @Test
    fun ignoresDuplicateNotification() {
        val ignore = UpdateNotificationDecider.shouldIgnoreUpdateNotification(
            installedVersionCode = 25,
            updateVersionCode = 26,
            alreadyNotifiedForVersionOrHigher = true,
        )
        assertTrue(ignore)
    }

    @Test
    fun allowsWhenMissingOrMalformedVersionCodeIsHandledElsewhere() {
        val ignore = UpdateNotificationDecider.shouldIgnoreUpdateNotification(
            installedVersionCode = 25,
            updateVersionCode = null,
            alreadyNotifiedForVersionOrHigher = false,
        )
        assertFalse(ignore)
    }
}
