package com.techvisiondz.app.feature.settings

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.techvisiondz.app.R
import com.techvisiondz.app.core.notification.NotificationHelper
import com.techvisiondz.app.core.settings.AppLanguage
import com.techvisiondz.app.core.settings.FakeSettingsPreferences
import com.techvisiondz.app.core.ui.ProvideAppLanguage
import com.techvisiondz.app.ui.theme.TechVisionDzTheme
import org.junit.Rule
import org.junit.Test

class PermissionsAndNotificationsSettingsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context get() = composeRule.activity

    @Test
    fun permissionsDetailsScreen_showsFriendlyStatusesWithoutTechnicalLabels() {
        composeRule.setContent {
            ProvideAppLanguage(AppLanguage.ENGLISH) {
                TechVisionDzTheme {
                    PermissionsDetailsScreen(onBack = {})
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(context.getString(R.string.permissions_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.permission_internet_name)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.permission_notifications_name)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.permissions_status_allowed)).assertIsDisplayed()

        val notificationsAllowed = NotificationHelper.areNotificationsAllowed(context)
        if (!notificationsAllowed) {
            composeRule.onNodeWithText(context.getString(R.string.permissions_status_not_allowed))
                .assertIsDisplayed()
        }
    }

    @Test
    fun notificationsSettingsScreen_rendersInsideProductionLanguageComposition() {
        val prefs = FakeSettingsPreferences()
        val viewModel = SettingsViewModel(prefs) { AppLanguage.ENGLISH }

        composeRule.setContent {
            // Reproduces the real production composition: the Notifications
            // screen lives below ProvideAppLanguage, which previously replaced
            // LocalContext and crashed rememberLauncherForActivityResult.
            ProvideAppLanguage(AppLanguage.ENGLISH) {
                TechVisionDzTheme {
                    NotificationsSettingsScreen(onBack = {}, viewModel = viewModel)
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(context.getString(R.string.notifications_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.notifications_master_toggle)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.notif_channel_news_name)).assertIsDisplayed()

        val expectedPermissionText = if (NotificationHelper.areNotificationsAllowed(context)) {
            R.string.notifications_permission_granted
        } else {
            R.string.notifications_permission_denied
        }
        composeRule.onNodeWithText(context.getString(expectedPermissionText)).assertIsDisplayed()
    }
}
