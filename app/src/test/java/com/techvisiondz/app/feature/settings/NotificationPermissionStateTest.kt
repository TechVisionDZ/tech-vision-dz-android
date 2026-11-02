package com.techvisiondz.app.feature.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPermissionStateTest {

    @Test
    fun initialMissingPermissionDoesNotCountAsDenial() {
        val state = NotificationPermissionState(isGranted = false)

        assertFalse(state.deniedAfterRequest)
    }

    @Test
    fun deniedPermissionRequestOffersSystemSettingsUntilPermissionIsGranted() {
        val denied = NotificationPermissionState(isGranted = false)
            .onPermissionResult(isGranted = false)

        assertFalse(denied.isGranted)
        assertTrue(denied.deniedAfterRequest)

        val refreshed = denied.onResume(isGranted = false)
        assertTrue(refreshed.deniedAfterRequest)

        val granted = refreshed.onResume(isGranted = true)
        assertTrue(granted.isGranted)
        assertFalse(granted.deniedAfterRequest)
    }
}
