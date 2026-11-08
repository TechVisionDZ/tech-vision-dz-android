package com.techvisiondz.app.core.notification

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.techvisiondz.app.R
import com.techvisiondz.app.core.settings.SharedPrefsSettingsPreferences

/**
 * One-time, non-blocking explanation shown before the Android 13+ notification
 * permission prompt.
 *
 * The decision is persisted before the system dialog is launched, so a denial
 * (or a dismissal) never causes the app to prompt again. Users can always
 * enable notifications later from Settings → Notifications, which opens the
 * system notification settings.
 */
@Composable
fun NotificationPermissionPrompt() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val preferences = remember(context) {
        SharedPrefsSettingsPreferences(context.applicationContext)
    }
    var showRationale by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        // Result is intentionally not used to gate any app feature.
    }

    LaunchedEffect(Unit) {
        showRationale = !preferences.hasRequestedNotificationPermission() &&
            !NotificationHelper.hasPostNotificationPermission(context)
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = {
                preferences.setNotificationPermissionRequested(true)
                showRationale = false
            },
            title = {
                Text(text = stringResource(R.string.notifications_permission_rationale_title))
            },
            text = {
                Text(text = stringResource(R.string.notifications_permission_rationale))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        preferences.setNotificationPermissionRequested(true)
                        showRationale = false
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                ) {
                    Text(text = stringResource(R.string.notifications_request_permission_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        preferences.setNotificationPermissionRequested(true)
                        showRationale = false
                    },
                ) {
                    Text(text = stringResource(R.string.notifications_permission_not_now))
                }
            },
        )
    }
}
