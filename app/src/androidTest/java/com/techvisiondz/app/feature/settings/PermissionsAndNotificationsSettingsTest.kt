package com.techvisiondz.app.feature.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.core.content.ContextCompat
import com.techvisiondz.app.R
import com.techvisiondz.app.core.settings.FakeSettingsPreferences
import com.techvisiondz.app.ui.theme.TechVisionDzTheme
import org.junit.Rule
import org.junit.Test

class PermissionsAndNotificationsSettingsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context get() = composeRule.activity

    @Test
    fun permissionsDetailsScreen_rendersNormalRuntimeAndSpecialPermissions() {
        composeRule.setContent {
            TechVisionDzTheme {
                PermissionsDetailsScreen(onBack = {})
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(context.getString(R.string.permissions_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.permission_internet_name)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.permission_explanation_normal)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.permission_notifications_name)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.permission_install_packages_name)).assertIsDisplayed()
    }

    @Test
    fun notificationsSettingsScreen_rendersMasterToggleAndChannels() {
        val prefs = FakeSettingsPreferences()
        val viewModel = SettingsViewModel(prefs) { com.techvisiondz.app.core.settings.AppLanguage.ENGLISH }

        composeRule.setContent {
            TechVisionDzTheme {
                NotificationsSettingsScreen(onBack = {}, viewModel = viewModel)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(context.getString(R.string.notifications_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.notifications_master_toggle)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.notif_channel_news_name)).assertIsDisplayed()

        val hasNotificationPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        val expectedPermissionText = if (hasNotificationPermission) {
            R.string.notifications_permission_granted
        } else {
            R.string.notifications_permission_denied
        }
        composeRule.onNodeWithText(context.getString(expectedPermissionText)).assertIsDisplayed()
        if (!hasNotificationPermission) {
            composeRule.onNodeWithText(
                context.getString(R.string.notifications_request_permission_button),
            ).assertIsDisplayed()
        }
    }
}
