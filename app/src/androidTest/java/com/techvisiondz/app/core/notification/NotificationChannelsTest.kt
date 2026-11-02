package com.techvisiondz.app.core.notification

import android.app.NotificationManager
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.techvisiondz.app.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationChannelsTest {

    @Test
    fun mainActivityCreatesFcmChannelsBeforeNotificationsArrive() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val manager = activity.getSystemService(NotificationManager::class.java)

                assertNotNull(manager.getNotificationChannel(NotificationHelper.CHANNEL_NEWS_ID))
                assertNotNull(
                    manager.getNotificationChannel(NotificationHelper.CHANNEL_ANNOUNCEMENTS_ID),
                )
                assertEquals(
                    NotificationManager.IMPORTANCE_HIGH,
                    manager.getNotificationChannel(NotificationHelper.CHANNEL_ALERTS_ID)?.importance,
                )
            }
        }
    }
}
