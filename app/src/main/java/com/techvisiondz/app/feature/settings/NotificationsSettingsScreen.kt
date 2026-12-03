package com.techvisiondz.app.feature.settings
import com.techvisiondz.app.core.ui.fluent2.FluentButton
import com.techvisiondz.app.core.ui.fluent2.FluentDivider
import com.techvisiondz.app.core.ui.fluent2.FluentIcon
import com.techvisiondz.app.core.ui.fluent2.FluentOutlinedButton
import com.techvisiondz.app.core.ui.fluent2.FluentSnackbarHost
import com.techvisiondz.app.core.ui.fluent2.FluentSnackbarHostState
import com.techvisiondz.app.core.ui.fluent2.FluentSurface
import com.techvisiondz.app.core.ui.fluent2.FluentText
import com.techvisiondz.app.core.ui.fluent2.FluentTheme

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import com.techvisiondz.app.core.ui.fluent2.FluentSwitch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.techvisiondz.app.R
import com.techvisiondz.app.core.notification.NotificationHelper
import com.techvisiondz.app.core.settings.SharedPrefsSettingsPreferences
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.ui.components.SectionHeader
import com.techvisiondz.app.core.util.notificationSettingsIntents
import com.techvisiondz.app.core.util.startFirstAvailableSettings
import com.techvisiondz.app.ui.theme.TechVisionSpacing
import kotlinx.coroutines.launch

@Composable
fun NotificationsSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { FluentSnackbarHostState() }
    val scope = rememberCoroutineScope()
    val settingsErrorMessage = stringResource(R.string.notifications_settings_unavailable)
    val permissionGrantedMessage = stringResource(R.string.notifications_permission_granted_snackbar)
    val permissionDeniedMessage = stringResource(R.string.notifications_permission_denied_snackbar)
    val lifecycleOwner = LocalLifecycleOwner.current
    val preferences = remember(context) {
        SharedPrefsSettingsPreferences(context.applicationContext)
    }

    var permissionRequested by remember {
        mutableStateOf(preferences.hasRequestedNotificationPermission())
    }
    var notificationsAllowed by remember {
        mutableStateOf(NotificationHelper.areNotificationsAllowed(context))
    }

    fun refreshNotificationPermission() {
        notificationsAllowed = NotificationHelper.areNotificationsAllowed(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshNotificationPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val canRequestPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !NotificationHelper.hasPostNotificationPermission(context) &&
        !permissionRequested

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        preferences.setNotificationPermissionRequested(true)
        permissionRequested = true
        notificationsAllowed = NotificationHelper.areNotificationsAllowed(context)
        val message = if (isGranted) permissionGrantedMessage else permissionDeniedMessage
        scope.launch { snackbarHostState.showSnackbar(message) }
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
        title = stringResource(R.string.notifications_title),
        onBack = onBack,
        snackbarHost = { FluentSnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TechVisionSpacing.Lg)
                .padding(top = TechVisionSpacing.Xl, bottom = TechVisionSpacing.Xl)
                .testTag("notifications_content"),
            verticalArrangement = Arrangement.spacedBy(TechVisionSpacing.Lg),
        ) {
            FluentText(
                text = stringResource(R.string.notifications_intro),
                style = FluentTheme.typography.bodyMedium,
                color = FluentTheme.colors.onSurface,
            )

            // Permission status card
            FluentSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = FluentTheme.shapes.medium,
                color = if (notificationsAllowed) {
                    FluentTheme.colors.surfaceContainerLow
                } else {
                    FluentTheme.colors.errorContainer.copy(alpha = 0.3f)
                },
                border = BorderStroke(
                    1.dp,
                    if (notificationsAllowed) FluentTheme.colors.outlineVariant else FluentTheme.colors.error,
                ),
            ) {
                Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FluentIcon(
                            imageVector = if (notificationsAllowed) Icons.Filled.CheckCircle else Icons.Filled.Info,
                            contentDescription = null,
                            tint = if (notificationsAllowed) FluentTheme.colors.primary else FluentTheme.colors.error,
                        )
                        Spacer(modifier = Modifier.width(TechVisionSpacing.Sm))
                        FluentText(
                            text = if (notificationsAllowed) {
                                stringResource(R.string.notifications_permission_granted)
                            } else {
                                stringResource(R.string.notifications_permission_denied)
                            },
                            style = FluentTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FluentTheme.colors.onSurface,
                        )
                    }

                    if (!notificationsAllowed) {
                        Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
                        FluentText(
                            text = stringResource(R.string.notifications_permission_rationale),
                            style = FluentTheme.typography.bodyMedium,
                            color = FluentTheme.colors.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
                        FluentButton(
                            text = if (canRequestPermission) {
                                stringResource(R.string.notifications_request_permission_button)
                            } else {
                                stringResource(R.string.notifications_open_system_settings)
                            },
                            onClick = {
                                if (canRequestPermission) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    openNotificationSettings()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_notification_permission_button"),
                        )
                    }
                }
            }

            // Master notification toggle
            FluentSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = FluentTheme.shapes.medium,
                color = FluentTheme.colors.surfaceContainerLow,
                border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TechVisionSpacing.Lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FluentText(
                            text = stringResource(R.string.notifications_master_toggle),
                            style = FluentTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FluentTheme.colors.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        FluentText(
                            text = stringResource(R.string.notifications_master_toggle_desc),
                            style = FluentTheme.typography.bodySmall,
                            color = FluentTheme.colors.onSurfaceVariant,
                        )
                    }
                    FluentSwitch(
                        checked = state.notificationsEnabled,
                        onCheckedChange = viewModel::setNotificationsEnabled,
                        modifier = Modifier.testTag("notifications_master_switch"),
                    )
                }
            }

            // Channels Section
            if (state.notificationsEnabled) {
                SectionHeader(title = stringResource(R.string.notifications_categories_header))

                FluentSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = FluentTheme.shapes.medium,
                    color = FluentTheme.colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
                ) {
                    Column {
                        NotificationChannelRow(
                            title = stringResource(R.string.notif_channel_news_name),
                            description = stringResource(R.string.notif_channel_news_desc),
                            checked = state.newsNotificationsEnabled,
                            onCheckedChange = viewModel::setNewsNotificationsEnabled,
                            testTag = "channel_news_switch",
                        )
                        FluentDivider(thickness = 1.dp, color = FluentTheme.colors.outlineVariant)
                        NotificationChannelRow(
                            title = stringResource(R.string.notif_channel_announcements_name),
                            description = stringResource(R.string.notif_channel_announcements_desc),
                            checked = state.announcementsNotificationsEnabled,
                            onCheckedChange = viewModel::setAnnouncementsNotificationsEnabled,
                            testTag = "channel_announcements_switch",
                        )
                        FluentDivider(thickness = 1.dp, color = FluentTheme.colors.outlineVariant)
                        NotificationChannelRow(
                            title = stringResource(R.string.notif_channel_alerts_name),
                            description = stringResource(R.string.notif_channel_alerts_desc),
                            checked = state.alertsNotificationsEnabled,
                            onCheckedChange = viewModel::setAlertsNotificationsEnabled,
                            testTag = "channel_alerts_switch",
                        )
                    }
                }
            }

            // FCM Token Status Card
            FluentSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = FluentTheme.shapes.medium,
                color = FluentTheme.colors.surfaceContainerLow,
                border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
                    FluentText(
                        text = stringResource(R.string.notifications_fcm_token_title),
                        style = FluentTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = FluentTheme.colors.primary,
                    )
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))
                    FluentText(
                        text = if (!state.fcmToken.isNullOrBlank()) {
                            stringResource(R.string.notifications_fcm_token_registered)
                        } else {
                            stringResource(R.string.notifications_fcm_token_pending)
                        },
                        style = FluentTheme.typography.bodySmall,
                        color = FluentTheme.colors.onSurfaceVariant,
                    )
                }
            }

            FluentOutlinedButton(
                text = stringResource(R.string.notifications_open_system_settings),
                onClick = openNotificationSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_notification_settings_button"),
                leadingIcon = {
                    FluentIcon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = FluentTheme.colors.primary,
                    )
                },
            )
        }
    }
}

@Composable
private fun NotificationChannelRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(TechVisionSpacing.Lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            FluentText(
                text = title,
                style = FluentTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = FluentTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            FluentText(
                text = description,
                style = FluentTheme.typography.bodySmall,
                color = FluentTheme.colors.onSurfaceVariant,
            )
        }
        FluentSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
