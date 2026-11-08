package com.techvisiondz.app.feature.settings

import android.os.ParcelFileDescriptor
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.techvisiondz.app.core.settings.AppLanguage
import com.techvisiondz.app.core.ui.ProvideAppLanguage
import com.techvisiondz.app.core.util.applicationSettingsIntents
import com.techvisiondz.app.ui.theme.TechVisionDzTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PermissionsDetailsScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun openSystemAppSettingsLaunchesForThisPackage() {
        val context = composeRule.activity
        val intents = applicationSettingsIntents(context.packageName)
        val appDetailsIntent = intents.first()

        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appDetailsIntent.action)
        assertEquals(
            "package:${context.packageName}",
            appDetailsIntent.data.toString(),
        )
        assertEquals(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS, intents[1].action)
        assertNotNull(
            context.packageManager.resolveActivity(
                appDetailsIntent,
                android.content.pm.PackageManager.MATCH_DEFAULT_ONLY,
            ),
        )

        val instrumentation = InstrumentationRegistry.getInstrumentation()
        composeRule.setContent {
            ProvideAppLanguage(AppLanguage.ENGLISH) {
                TechVisionDzTheme {
                    PermissionsDetailsScreen(onBack = {})
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("open_app_settings_button")
            .performScrollTo()
            .performClick()

        val activityDump = ParcelFileDescriptor.AutoCloseInputStream(
            instrumentation.uiAutomation.executeShellCommand("dumpsys activity activities"),
        ).bufferedReader().use { it.readText() }
        assertTrue(activityDump.contains("ResumedActivity:") && activityDump.contains("com.android.settings"))
    }
}
