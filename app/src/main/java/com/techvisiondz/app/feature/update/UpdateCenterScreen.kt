package com.techvisiondz.app.feature.update

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.techvisiondz.app.R
import com.techvisiondz.app.core.update.InstallPermissionState
import com.techvisiondz.app.core.update.UpdateError
import com.techvisiondz.app.core.update.UpdatePolicy
import com.techvisiondz.app.core.update.UpdateRelease
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.ui.components.SectionHeader
import com.techvisiondz.app.core.ui.fluent2.FluentButton
import com.techvisiondz.app.core.ui.fluent2.FluentDivider
import com.techvisiondz.app.core.ui.fluent2.FluentOutlinedButton
import com.techvisiondz.app.core.ui.fluent2.FluentProgressIndicator
import com.techvisiondz.app.core.ui.fluent2.FluentSurface
import com.techvisiondz.app.core.ui.fluent2.FluentText
import com.techvisiondz.app.core.ui.fluent2.FluentTheme
import com.techvisiondz.app.ui.theme.TechVisionSpacing
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Startup gate screen shown before navigation is allowed.
 */
@Composable
fun UpdateStartupScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FluentTheme.colors.surface)
            .safeDrawingPadding()
            .padding(horizontal = TechVisionSpacing.Lg, vertical = TechVisionSpacing.Xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        FluentProgressIndicator(modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
        FluentText(
            text = stringResource(R.string.update_status_checking),
            style = FluentTheme.typography.bodyLarge,
            color = FluentTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Smart Update Center: installed/latest version, availability, release notes,
 * mandatory status, download progress, verification state and the only install
 * path (the official Android package installer).
 *
 * All state comes from the shared [UpdateViewModel] so the Update Center, the
 * mandatory gate and the background checker always agree.
 */
@Composable
fun UpdateCenterScreen(
    viewModel: UpdateViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val openPermissionSettings = {
        state.permissionSettingsIntent?.let { intent ->
            runCatching { context.startActivity(intent) }
        }
        Unit
    }

    BackTopBarScreen(
        title = stringResource(R.string.update_center_title),
        onBack = onBack,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TechVisionSpacing.Lg)
                .padding(top = TechVisionSpacing.Xl, bottom = TechVisionSpacing.Xl),
        ) {
            FluentText(
                text = stringResource(R.string.update_center_subtitle),
                style = FluentTheme.typography.bodyMedium,
                color = FluentTheme.colors.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            VersionCard(state = state)

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            SectionHeader(title = stringResource(R.string.update_status_title))
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

            StatusCard(
                state = state,
                onCheck = { viewModel.checkForUpdates(force = true) },
                onDownload = viewModel::downloadAndVerify,
                onCancelDownload = viewModel::cancelDownload,
                onInstall = viewModel::install,
                onOpenPermissionSettings = openPermissionSettings,
                onDefer = {
                    viewModel.deferOptionalUpdate()
                    onBack()
                },
            )

            state.release?.let { release ->
                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))
                WhatIsNewCard(release = release)
            }

            if (state.degraded) {
                Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
                NoticeCard(text = stringResource(R.string.update_degraded_notice))
            }

            if (state.error != null) {
                Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
                ErrorCard(message = updateErrorMessage(state.error))
            }

            if (state.permission != InstallPermissionState.Allowed) {
                Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
                PermissionCard(
                    state = state,
                    onOpenSettings = openPermissionSettings,
                )
            }

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))
            FluentOutlinedButton(
                text = if (state.stage == UpdateStage.CHECKING) {
                    stringResource(R.string.update_status_checking)
                } else {
                    stringResource(R.string.update_check_button)
                },
                onClick = { viewModel.checkForUpdates(force = true) },
                enabled = !state.isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_check_button"),
            )
        }
    }
}

/**
 * Full-screen, non-dismissible gate for confirmed mandatory updates.
 *
 * It replaces the entire navigation graph, so every protected screen is
 * unreachable while the policy is active. It is shown only when the release
 * metadata was validated (or came from the cached verified policy inside the
 * offline grace window); a network failure alone never triggers it.
 */
@Composable
fun MandatoryUpdateScreen(viewModel: UpdateViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val openPermissionSettings = {
        state.permissionSettingsIntent?.let { intent ->
            runCatching { context.startActivity(intent) }
        }
        Unit
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FluentTheme.colors.surface)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TechVisionSpacing.Lg)
            .padding(vertical = TechVisionSpacing.Xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FluentText(
            text = stringResource(R.string.app_name),
            style = FluentTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = FluentTheme.colors.primary,
        )
        Spacer(modifier = Modifier.height(TechVisionSpacing.Xxl))
        FluentText(
            text = stringResource(R.string.update_mandatory_title),
            style = FluentTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = FluentTheme.colors.onSurface,
            modifier = Modifier.testTag("mandatory_update_title"),
        )
        Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
        FluentText(
            text = stringResource(R.string.update_mandatory_body),
            style = FluentTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = FluentTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
        FluentText(
            text = stringResource(R.string.update_mandatory_no_bypass),
            style = FluentTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            color = FluentTheme.colors.error,
        )

        Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

        VersionCard(state = state)

        Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))

        MandatoryActions(
            state = state,
            onDownload = viewModel::downloadAndVerify,
            onCancelDownload = viewModel::cancelDownload,
            onInstall = viewModel::install,
            onRetry = { viewModel.checkForUpdates(force = true) },
            onOpenSettings = openPermissionSettings,
        )

        state.release?.let { release ->
            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))
            WhatIsNewCard(release = release)
        }

        if (state.error != null) {
            Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
            ErrorCard(message = updateErrorMessage(state.error))
        }

        if (state.degraded) {
            Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
            NoticeCard(text = stringResource(R.string.update_mandatory_offline))
        }
    }
}

@Composable
private fun VersionCard(state: UpdateUiState) {
    FluentSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_version_card"),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            VersionRow(
                label = stringResource(R.string.update_installed_version),
                value = stringResource(
                    R.string.update_installed_value,
                    state.installedVersionName,
                    state.installedVersionCode,
                ),
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            FluentDivider()
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            VersionRow(
                label = stringResource(R.string.update_latest_version),
                value = state.release?.let { release ->
                    stringResource(
                        R.string.update_installed_value,
                        release.versionName,
                        release.versionCode,
                    )
                } ?: "—",
            )
            state.release?.releaseDate?.let { date ->
                Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
                FluentText(
                    text = stringResource(
                        R.string.update_release_date,
                        formatDate(date.atZone(ZoneId.systemDefault()).toLocalDate()),
                    ),
                    style = FluentTheme.typography.bodySmall,
                    color = FluentTheme.colors.onSurfaceVariant,
                )
            }
            state.policy?.let { policy ->
                Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
                Badge(policy = policy)
            }
        }
    }
}

@Composable
private fun VersionRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FluentText(
            text = label,
            style = FluentTheme.typography.bodyMedium,
            color = FluentTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
        FluentText(
            text = value,
            style = FluentTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = FluentTheme.colors.onSurface,
        )
    }
}

@Composable
private fun Badge(policy: UpdatePolicy) {
    val mandatory = policy.isMandatory
    FluentSurface(
        shape = RoundedCornerShape(4.dp),
        color = if (mandatory) {
            FluentTheme.colors.errorContainer
        } else {
            FluentTheme.colors.primaryContainer
        },
        border = BorderStroke(
            1.dp,
            if (mandatory) FluentTheme.colors.error else FluentTheme.colors.primary,
        ),
    ) {
        FluentText(
            text = stringResource(
                if (mandatory) R.string.update_mandatory_badge else R.string.update_optional_badge,
            ),
            style = FluentTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (mandatory) {
                FluentTheme.colors.onErrorContainer
            } else {
                FluentTheme.colors.onPrimaryContainer
            },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun StatusCard(
    state: UpdateUiState,
    onCheck: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onDefer: () -> Unit,
) {
    FluentSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_status_card"),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.surface,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            StatusHeadline(state = state)

            if (state.isDownloading || state.stage == UpdateStage.VERIFYING) {
                Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
                ProgressBlock(state = state)
            }

            if (state.stage == UpdateStage.READY ||
                state.stage == UpdateStage.PERMISSION_REQUIRED ||
                state.stage == UpdateStage.INSTALLING
            ) {
                Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
                VerificationLine(state = state)
            }

            Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))

            when (state.stage) {
                UpdateStage.CHECKING, UpdateStage.INSTALLING -> Unit

                UpdateStage.DOWNLOADING -> {
                    FluentOutlinedButton(
                        text = stringResource(R.string.update_cancel_download),
                        onClick = onCancelDownload,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                UpdateStage.VERIFYING -> Unit

                UpdateStage.READY, UpdateStage.PERMISSION_REQUIRED -> {
                    InstallActions(
                        state = state,
                        onInstall = onInstall,
                        onOpenSettings = onOpenPermissionSettings,
                    )
                }

                UpdateStage.AVAILABLE, UpdateStage.FAILED -> {
                    if (state.release != null) {
                        if (state.stage == UpdateStage.FAILED && state.verification == VerificationStatus.FAILED) {
                            FluentOutlinedButton(
                                text = stringResource(R.string.update_retry_button),
                                onClick = onDownload,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("update_retry_button"),
                            )
                        } else {
                            FluentButton(
                                text = stringResource(R.string.update_download_button),
                                onClick = onDownload,
                                enabled = !state.isBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("update_download_button"),
                            )
                        }
                        if (state.canDefer) {
                            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
                            FluentOutlinedButton(
                                text = stringResource(R.string.update_defer_button),
                                onClick = onDefer,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    } else {
                        FluentButton(
                            text = stringResource(R.string.update_retry_button),
                            onClick = onCheck,
                            enabled = !state.isBusy,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                UpdateStage.UP_TO_DATE -> {
                    FluentOutlinedButton(
                        text = stringResource(R.string.update_check_again_button),
                        onClick = onCheck,
                        enabled = !state.isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                UpdateStage.IDLE -> {
                    FluentButton(
                        text = stringResource(R.string.update_check_button),
                        onClick = onCheck,
                        enabled = !state.isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            state.lastCheckedAt?.let { checkedAt ->
                Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
                FluentText(
                    text = stringResource(
                        R.string.update_last_checked,
                        formatDate(checkedAt.atZone(ZoneId.systemDefault()).toLocalDate()),
                    ),
                    style = FluentTheme.typography.bodySmall,
                    color = FluentTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusHeadline(state: UpdateUiState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (state.stage == UpdateStage.CHECKING || state.stage == UpdateStage.VERIFYING) {
            FluentProgressIndicator(modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(TechVisionSpacing.Sm))
        }
        FluentText(
            text = statusText(state),
            style = FluentTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = when (state.stage) {
                UpdateStage.FAILED -> FluentTheme.colors.error
                UpdateStage.READY -> FluentTheme.colors.primary
                else -> FluentTheme.colors.onSurface
            },
            modifier = Modifier.testTag("update_status_text"),
        )
    }
}

@Composable
private fun ProgressBlock(state: UpdateUiState) {
    val progress = state.progress
    if (progress == null) {
        FluentText(
            text = stringResource(R.string.update_progress_unknown),
            style = FluentTheme.typography.bodySmall,
            color = FluentTheme.colors.onSurfaceVariant,
        )
        return
    }
    val percent = (progress * 100).toInt().coerceIn(0, 100)
    Column(modifier = Modifier.fillMaxWidth()) {
        LinearProgress(progress = progress)
        Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))
        FluentText(
            text = stringResource(R.string.update_progress_percent, percent),
            style = FluentTheme.typography.bodySmall,
            color = FluentTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun LinearProgress(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(FluentTheme.colors.surfaceContainerHigh),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(FluentTheme.colors.primary),
        )
    }
}

@Composable
private fun VerificationLine(state: UpdateUiState) {
    val text = when (state.verification) {
        VerificationStatus.VERIFIED -> stringResource(R.string.update_verification_done)
        VerificationStatus.VERIFYING -> stringResource(R.string.update_verification_running)
        VerificationStatus.FAILED -> stringResource(R.string.update_verification_failed)
        VerificationStatus.NOT_STARTED -> stringResource(R.string.update_verification_pending)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (state.verification == VerificationStatus.VERIFYING) {
            FluentProgressIndicator(modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(TechVisionSpacing.Sm))
        }
        FluentText(
            text = text,
            style = FluentTheme.typography.bodySmall,
            color = when (state.verification) {
                VerificationStatus.FAILED -> FluentTheme.colors.error
                VerificationStatus.VERIFIED -> FluentTheme.colors.primary
                else -> FluentTheme.colors.onSurfaceVariant
            },
            modifier = Modifier.testTag("update_verification_text"),
        )
    }
}

@Composable
private fun InstallActions(
    state: UpdateUiState,
    onInstall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val permissionRequired = state.stage == UpdateStage.PERMISSION_REQUIRED
    FluentButton(
        text = if (permissionRequired) {
            stringResource(R.string.update_open_settings_button)
        } else {
            stringResource(R.string.update_install_button)
        },
        onClick = if (permissionRequired) onOpenSettings else onInstall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_install_button"),
    )
    if (state.stage == UpdateStage.PERMISSION_REQUIRED) {
        Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
        FluentText(
            text = stringResource(R.string.update_permission_body),
            style = FluentTheme.typography.bodySmall,
            color = FluentTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun MandatoryActions(
    state: UpdateUiState,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: () -> Unit,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        StatusHeadline(state = state)
        if (state.isDownloading || state.stage == UpdateStage.VERIFYING) {
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            ProgressBlock(state = state)
        }
        if (state.stage == UpdateStage.READY ||
            state.stage == UpdateStage.PERMISSION_REQUIRED ||
            state.stage == UpdateStage.INSTALLING
        ) {
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            VerificationLine(state = state)
        }
        Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
        when (state.stage) {
            UpdateStage.DOWNLOADING -> FluentOutlinedButton(
                text = stringResource(R.string.update_cancel_download),
                onClick = onCancelDownload,
                modifier = Modifier.fillMaxWidth(),
            )

            UpdateStage.VERIFYING, UpdateStage.CHECKING, UpdateStage.INSTALLING -> Unit

            UpdateStage.READY -> FluentButton(
                text = stringResource(R.string.update_install_button),
                onClick = onInstall,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mandatory_update_install_button"),
            )

            UpdateStage.PERMISSION_REQUIRED -> FluentButton(
                text = stringResource(R.string.update_open_settings_button),
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            )

            UpdateStage.AVAILABLE, UpdateStage.FAILED, UpdateStage.IDLE ->
                if (state.release != null) {
                    FluentButton(
                        text = stringResource(R.string.update_download_button),
                        onClick = onDownload,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    FluentButton(
                        text = stringResource(R.string.update_retry_button),
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

            UpdateStage.UP_TO_DATE -> Unit
        }
    }
}

@Composable
private fun WhatIsNewCard(release: UpdateRelease) {
    SectionHeader(title = stringResource(R.string.update_whats_new))
    Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
    FluentSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            FluentText(
                text = release.title,
                style = FluentTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = FluentTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
            FluentText(
                text = release.releaseNotes ?: stringResource(R.string.update_no_notes),
                style = FluentTheme.typography.bodyMedium,
                color = FluentTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PermissionCard(state: UpdateUiState, onOpenSettings: () -> Unit) {
    FluentSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            FluentText(
                text = stringResource(R.string.update_permission_title),
                style = FluentTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
            FluentText(
                text = stringResource(R.string.update_permission_body),
                style = FluentTheme.typography.bodySmall,
                color = FluentTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            FluentOutlinedButton(
                text = stringResource(R.string.update_open_settings_button),
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            )
            if (state.permission == InstallPermissionState.NotDeclared) {
                Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
                FluentText(
                    text = stringResource(R.string.update_error_permission_not_declared),
                    style = FluentTheme.typography.bodySmall,
                    color = FluentTheme.colors.error,
                )
            }
        }
    }
}

@Composable
private fun NoticeCard(text: String) {
    FluentSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
    ) {
        FluentText(
            text = text,
            style = FluentTheme.typography.bodySmall,
            color = FluentTheme.colors.onSurfaceVariant,
            modifier = Modifier.padding(TechVisionSpacing.Lg),
        )
    }
}

@Composable
private fun ErrorCard(message: String) {
    FluentSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_error_card"),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.errorContainer,
        border = BorderStroke(1.dp, FluentTheme.colors.error),
    ) {
        FluentText(
            text = message,
            style = FluentTheme.typography.bodySmall,
            color = FluentTheme.colors.onErrorContainer,
            modifier = Modifier.padding(TechVisionSpacing.Lg),
        )
    }
}

@Composable
private fun statusText(state: UpdateUiState): String = when (state.stage) {
    UpdateStage.IDLE -> stringResource(R.string.update_status_idle)
    UpdateStage.CHECKING -> stringResource(R.string.update_status_checking)
    UpdateStage.UP_TO_DATE -> stringResource(R.string.update_status_up_to_date)
    UpdateStage.AVAILABLE -> stringResource(R.string.update_status_available)
    UpdateStage.DOWNLOADING -> stringResource(R.string.update_status_downloading)
    UpdateStage.VERIFYING -> stringResource(R.string.update_status_verifying)
    UpdateStage.READY -> stringResource(R.string.update_status_ready)
    UpdateStage.INSTALLING -> stringResource(R.string.update_status_installing)
    UpdateStage.PERMISSION_REQUIRED -> stringResource(R.string.update_status_permission)
    UpdateStage.FAILED -> stringResource(R.string.update_status_failed)
}

@Composable
internal fun updateErrorMessage(error: UpdateError?): String = when (error) {
    null -> stringResource(R.string.update_error_unknown)
    UpdateError.Disabled -> stringResource(R.string.update_error_disabled)
    UpdateError.Network -> stringResource(R.string.update_error_network)
    UpdateError.Http -> stringResource(R.string.update_error_http)
    is UpdateError.RateLimited -> error.retryAfterSeconds?.let { seconds ->
        stringResource(R.string.update_error_rate_limited, seconds)
    } ?: stringResource(R.string.update_error_rate_limited_unknown)
    UpdateError.MalformedMetadata -> stringResource(R.string.update_error_malformed)
    UpdateError.InvalidHash -> stringResource(R.string.update_error_invalid_hash)
    UpdateError.UntrustedUrl -> stringResource(R.string.update_error_untrusted_url)
    UpdateError.NoCompatibleRelease -> stringResource(R.string.update_error_no_release)
    UpdateError.BelowMinimum -> stringResource(R.string.update_error_no_release)
    UpdateError.VerificationFailed -> stringResource(R.string.update_error_verification)
    UpdateError.ApkMissing -> stringResource(R.string.update_error_apk_missing)
    UpdateError.PermissionRequired -> stringResource(R.string.update_error_permission_required)
    UpdateError.PermissionNotDeclared -> stringResource(R.string.update_error_permission_not_declared)
    UpdateError.InstallerUnavailable -> stringResource(R.string.update_error_installer_unavailable)
    UpdateError.InstallFailed -> stringResource(R.string.update_error_install_failed)
    UpdateError.Unknown -> stringResource(R.string.update_error_unknown)
}

@Composable
private fun formatDate(date: java.time.LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }
    return formatter.format(date)
}


