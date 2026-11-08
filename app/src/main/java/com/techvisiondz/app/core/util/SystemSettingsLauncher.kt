package com.techvisiondz.app.core.util

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log

private const val TAG = "SystemSettings"

/**
 * Intents that open this app's notification settings, most specific first.
 *
 * [Settings.ACTION_APP_NOTIFICATION_SETTINGS] exists on Android 8+; the app
 * details screen is the universal fallback and also lets the user reach the
 * notification permission on Android 13+.
 */
fun notificationSettingsIntents(packageName: String): List<Intent> = listOf(
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    },
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.parse("package:$packageName")
    },
)

/** Intents that open this app's system settings page, most specific first. */
fun applicationSettingsIntents(packageName: String): List<Intent> = listOf(
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.parse("package:$packageName")
    },
    Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    },
)

/**
 * Starts the first settings intent the device can handle.
 *
 * `FLAG_ACTIVITY_NEW_TASK` is only added when [context] is not an Activity, so
 * the normal Activity-scoped call keeps its back stack behaviour. Failures are
 * logged (never silently swallowed) and reported through the return value so
 * the caller can show a localized snackbar.
 */
fun startFirstAvailableSettings(context: Context, intents: List<Intent>): Boolean {
    for (intent in intents) {
        if (context !is Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
            return true
        } catch (exception: ActivityNotFoundException) {
            Log.w(TAG, "No activity handles ${intent.action}", exception)
        } catch (exception: SecurityException) {
            Log.w(TAG, "Not allowed to open ${intent.action}", exception)
        } catch (exception: Exception) {
            Log.w(TAG, "Failed to open ${intent.action}", exception)
        }
    }
    return false
}
