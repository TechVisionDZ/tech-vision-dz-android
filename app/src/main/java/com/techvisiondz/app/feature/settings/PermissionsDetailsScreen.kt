package com.techvisiondz.app.feature.settings
import com.techvisiondz.app.core.ui.harmony.HarmonyIcon
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHost
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHostState
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyText
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import com.techvisiondz.app.core.ui.harmony.HarmonyButton
import com.techvisiondz.app.core.ui.harmony.HarmonyOutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.techvisiondz.app.R
import com.techvisiondz.app.core.notification.NotificationHelper
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.util.applicationSettingsIntents
import com.techvisiondz.app.core.util.notificationSettingsIntents
import com.techvisiondz.app.core.util.startFirstAvailableSettings
import com.techvisiondz.app.ui.theme.TechVisionSpacing
import kotlinx.coroutines.launch

@Composable
fun PermissionsDetailsScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { HarmonySnackbarHostState() }
    val scope = rememberCoroutineScope()
    val settingsErrorMessage = stringResource(R.string.permissions_settings_unavailable)
    val lifecycleOwner = LocalLifecycleOwner.current

    var internetAllowed by remember {
        mutableStateOf(context.hasInternetPermission())
    }
    var notificationsAllowed by remember {
        mutableStateOf(NotificationHelper.areNotificationsAllowed(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                internetAllowed = context.hasInternetPermission()
                notificationsAllowed = NotificationHelper.areNotificationsAllowed(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openAppSettings = {
        val opened = startFirstAvailableSettings(
            context = context,
            intents = applicationSettingsIntents(context.packageName),
        )
        if (!opened) {
            scope.launch { snackbarHostState.showSnackbar(settingsErrorMessage) }
        }
        Unit
    }

    val openNotificationSettings = {
        val opened = startFirstAvailableSettings(
            context = context,
            intents = notificationSettingsIntents(context.packageName),
        )
        if (!opened) {
            scope.launch { snackbarHostState.showSnackbar(settingsErrorMessage) }
        }
        Unit
    }

    BackTopBarScreen(
        title = stringResource(R.string.permissions_title),
        onBack = onBack,
        snackbarHost = { HarmonySnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TechVisionSpacing.Lg)
                .padding(top = TechVisionSpacing.Xl, bottom = TechVisionSpacing.Xl)
                .testTag("permissions_content"),
            verticalArrangement = Arrangement.spacedBy(TechVisionSpacing.Lg),
        ) {
            HarmonyText(
                text = stringResource(R.string.permissions_intro),
                style = HarmonyTheme.typography.bodyMedium,
                color = HarmonyTheme.colors.onSurface,
            )

            PermissionCard(
                name = stringResource(R.string.permission_internet_name),
                description = stringResource(R.string.permission_internet_purpose),
                isAllowed = internetAllowed,
                actionLabel = stringResource(R.string.permissions_app_settings),
                actionTestTag = "permission_internet_settings_button",
                onAction = openAppSettings,
            )

            PermissionCard(
                name = stringResource(R.string.permission_notifications_name),
                description = stringResource(R.string.permission_notifications_purpose),
                isAllowed = notificationsAllowed,
                actionLabel = stringResource(R.string.permissions_notification_settings),
                actionTestTag = "permission_notifications_settings_button",
                onAction = openNotificationSettings,
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

            HarmonyButton(
                text = stringResource(R.string.permissions_open_settings),
                onClick = openAppSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_app_settings_button"),
            )
        }
    }
}

private fun android.content.Context.hasInternetPermission(): Boolean =
    ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.INTERNET,
    ) == PackageManager.PERMISSION_GRANTED

@Composable
private fun PermissionCard(
    name: String,
    description: String,
    isAllowed: Boolean,
    actionLabel: String,
    actionTestTag: String,
    onAction: () -> Unit,
) {
    HarmonySurface(
        modifier = Modifier.fillMaxWidth(),
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            HarmonyText(
                text = name,
                style = HarmonyTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = HarmonyTheme.colors.primary,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
            HarmonyText(
                text = description,
                style = HarmonyTheme.typography.bodyMedium,
                color = HarmonyTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HarmonyIcon(
                    imageVector = if (isAllowed) Icons.Filled.CheckCircle else Icons.Filled.Close,
                    contentDescription = null,
                    tint = if (isAllowed) {
                        HarmonyTheme.colors.primary
                    } else {
                        HarmonyTheme.colors.error
                    },
                )
                Spacer(modifier = Modifier.width(TechVisionSpacing.Sm))
                HarmonyText(
                    text = if (isAllowed) {
                        stringResource(R.string.permissions_status_allowed)
                    } else {
                        stringResource(R.string.permissions_status_not_allowed)
                    },
                    style = HarmonyTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isAllowed) {
                        HarmonyTheme.colors.primary
                    } else {
                        HarmonyTheme.colors.error
                    },
                )
            }
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            HarmonyOutlinedButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(actionTestTag),
            )
        }
    }
}
