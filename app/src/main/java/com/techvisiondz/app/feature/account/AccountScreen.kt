package com.techvisiondz.app.feature.account
import com.techvisiondz.app.core.ui.harmony.HarmonyIcon
import com.techvisiondz.app.core.ui.harmony.HarmonyProgressIndicator
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyText
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.techvisiondz.app.R
import com.techvisiondz.app.core.data.model.UserProfile
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.ui.components.ErrorState
import com.techvisiondz.app.core.ui.components.LoadingState
import com.techvisiondz.app.core.ui.TechVisionIcons
import com.techvisiondz.app.core.ui.formatPublishedAt
import com.techvisiondz.app.core.ui.harmony.HarmonyAlertDialog
import com.techvisiondz.app.feature.auth.AuthError
import com.techvisiondz.app.ui.theme.TechVisionSpacing

/**
 * Account / Profile screen. Shows the signed-in user's identity (avatar when
 * the profile provides one, display name, email, member-since date) and a
 * branded sign-out action. The screen is only reachable while authenticated;
 * the navigation host reacts to sign-out via
 * [com.techvisiondz.app.core.data.AuthState.Unauthenticated].
 *
 * Account deletion mirrors the website: the user sees the 15-day grace-period
 * warning, explicitly confirms, and the app calls only the existing server-side
 * RPCs. Administrators do not see the option, and the backend rejects them
 * regardless. A pending request shows its scheduled date and an explicit
 * cancellation action.
 */
@Composable
fun AccountScreen(
    viewModel: AccountViewModel,
    onBack: () -> Unit,
    onSavedArticlesClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()

    BackTopBarScreen(title = stringResource(R.string.account_title), onBack = onBack) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            val profile = uiState.profile
            when {
                uiState.isLoading -> LoadingState()

                profile != null -> AccountContent(
                    profile = profile,
                    isLoggingOut = uiState.isLoggingOut,
                    signOutError = uiState.error,
                    isAdmin = uiState.isAdmin,
                    isPendingDeletion = uiState.isPendingDeletion,
                    deletionScheduledFor = uiState.deletionScheduledFor,
                    isDeletionBusy = uiState.isDeletionBusy,
                    deletionError = uiState.deletionError,
                    deletionNotice = uiState.deletionNotice,
                    onSignOut = viewModel::signOut,
                    onSavedArticlesClick = onSavedArticlesClick,
                    onSettingsClick = onSettingsClick,
                    onRequestPasswordReset = viewModel::requestPasswordReset,
                    onRequestDeletion = viewModel::requestDeletionConfirmation,
                    onCancelDeletion = viewModel::cancelDeletionRequest,
                )

                else -> ErrorState(
                    message = stringResource(R.string.account_error),
                    onRetry = viewModel::loadProfile,
                )
            }
        }
    }

    if (uiState.showDeletionConfirmation) {
        HarmonyAlertDialog(
            title = stringResource(R.string.account_deletion_confirm_title),
            message = stringResource(R.string.account_deletion_confirm_message),
            confirmLabel = stringResource(R.string.account_deletion_confirm),
            onConfirm = viewModel::confirmDeletionRequest,
            dismissLabel = stringResource(R.string.account_deletion_keep),
            onDismiss = viewModel::dismissDeletionConfirmation,
        )
    }
}

@Composable
private fun AccountContent(
    profile: UserProfile,
    isLoggingOut: Boolean,
    signOutError: AuthError?,
    isAdmin: Boolean,
    isPendingDeletion: Boolean,
    deletionScheduledFor: String?,
    isDeletionBusy: Boolean,
    deletionError: AccountActionError?,
    deletionNotice: AccountDeletionNotice?,
    onSignOut: () -> Unit,
    onSavedArticlesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRequestPasswordReset: () -> Unit,
    onRequestDeletion: () -> Unit,
    onCancelDeletion: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TechVisionSpacing.Lg)
            .padding(top = TechVisionSpacing.Xl, bottom = TechVisionSpacing.Xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val displayName = profile.displayName?.takeIf { it.isNotBlank() }
            ?: stringResource(R.string.account_guest)
        Avatar(
            avatarUrl = profile.avatarUrl,
            contentDescription = displayName,
        )
        Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))

        HarmonyText(
            text = displayName,
            style = HarmonyTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = HarmonyTheme.colors.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))

        profile.email?.takeIf { it.isNotBlank() }?.let { email ->
            HarmonyText(
                text = email,
                style = HarmonyTheme.typography.bodyMedium,
                color = HarmonyTheme.colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
        }

        HarmonyText(
            text = stringResource(
                R.string.account_member_since,
                formatPublishedAt(profile.createdAt.orEmpty()),
            ),
            style = HarmonyTheme.typography.bodySmall,
            color = HarmonyTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

        SavedArticlesRow(onClick = onSavedArticlesClick)

        Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

        SettingsRow(onClick = onSettingsClick)

        Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

        ChangePasswordRow(onClick = onRequestPasswordReset)

        if (!isAdmin) {
            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))
            AccountDeletionSection(
                isPendingDeletion = isPendingDeletion,
                deletionScheduledFor = deletionScheduledFor,
                isBusy = isDeletionBusy,
                error = deletionError,
                notice = deletionNotice,
                onRequestDeletion = onRequestDeletion,
                onCancelDeletion = onCancelDeletion,
            )
        }

        Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

        if (signOutError != null) {
            HarmonySurface(
                modifier = Modifier.fillMaxWidth(),
                shape = HarmonyTheme.shapes.medium,
                color = HarmonyTheme.colors.errorContainer,
            ) {
                HarmonyText(
                    text = stringResource(signOutError.messageRes),
                    color = HarmonyTheme.colors.onErrorContainer,
                    style = HarmonyTheme.typography.bodyMedium,
                    modifier = Modifier.padding(TechVisionSpacing.Md),
                )
            }
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
        }

        SignOutButton(
            isLoading = isLoggingOut,
            onSignOut = onSignOut,
        )
    }
}

/**
 * Danger-zone card for account deletion. Shows either the 15-day warning with
 * the request action, or the pending schedule with a cancellation action.
 */
@Composable
private fun AccountDeletionSection(
    isPendingDeletion: Boolean,
    deletionScheduledFor: String?,
    isBusy: Boolean,
    error: AccountActionError?,
    notice: AccountDeletionNotice?,
    onRequestDeletion: () -> Unit,
    onCancelDeletion: () -> Unit,
) {
    HarmonySurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_deletion_section"),
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(TechVisionSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(TechVisionSpacing.Sm),
        ) {
            HarmonyText(
                text = stringResource(R.string.account_deletion_title),
                style = HarmonyTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HarmonyTheme.colors.error,
            )

            if (isPendingDeletion) {
                val scheduledDate = formatPublishedAt(deletionScheduledFor.orEmpty())
                    .takeIf { it.isNotBlank() }
                    ?: "—"
                HarmonyText(
                    text = stringResource(
                        R.string.account_deletion_pending_message,
                        scheduledDate,
                    ),
                    style = HarmonyTheme.typography.bodyMedium,
                    color = HarmonyTheme.colors.onSurface,
                )
                HarmonyText(
                    text = stringResource(R.string.account_deletion_pending_hint),
                    style = HarmonyTheme.typography.bodySmall,
                    color = HarmonyTheme.colors.onSurfaceVariant,
                )
                AccountDangerButton(
                    text = stringResource(
                        if (isBusy) {
                            R.string.account_deletion_loading
                        } else {
                            R.string.account_deletion_cancel
                        },
                    ),
                    onClick = onCancelDeletion,
                    isLoading = isBusy,
                    modifier = Modifier.testTag("account_delete_cancel_request"),
                )
            } else {
                HarmonyText(
                    text = stringResource(R.string.account_deletion_description),
                    style = HarmonyTheme.typography.bodySmall,
                    color = HarmonyTheme.colors.onSurfaceVariant,
                )
                AccountDangerButton(
                    text = stringResource(
                        if (isBusy) {
                            R.string.account_deletion_loading
                        } else {
                            R.string.account_deletion_request
                        },
                    ),
                    onClick = onRequestDeletion,
                    isLoading = isBusy,
                    modifier = Modifier.testTag("account_delete_request"),
                )
            }

            notice?.let {
                HarmonyText(
                    text = stringResource(it.messageRes),
                    style = HarmonyTheme.typography.bodySmall,
                    color = HarmonyTheme.colors.primary,
                )
            }
            error?.let {
                HarmonyText(
                    text = stringResource(it.messageRes),
                    style = HarmonyTheme.typography.bodySmall,
                    color = HarmonyTheme.colors.error,
                )
            }
        }
    }
}

@Composable
private fun AccountDangerButton(
    text: String,
    onClick: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    HarmonySurface(
        onClick = if (!isLoading) onClick else null,
        modifier = modifier.fillMaxWidth(),
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.errorContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = TechVisionSpacing.Md),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                HarmonyProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = HarmonyTheme.colors.onErrorContainer,
                )
                Spacer(modifier = Modifier.width(TechVisionSpacing.Sm))
            }
            HarmonyText(
                text = text,
                color = HarmonyTheme.colors.onErrorContainer,
                style = HarmonyTheme.typography.labelLarge,
            )
        }
    }
}

/** Navigation row opening the Saved Articles screen. */
@Composable
private fun SavedArticlesRow(onClick: () -> Unit) {
    HarmonySurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_saved_articles"),
        onClick = onClick,
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = TechVisionSpacing.Md,
                    vertical = TechVisionSpacing.Md,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Md),
        ) {
            HarmonyIcon(
                imageVector = TechVisionIcons.Bookmark,
                contentDescription = null,
                tint = HarmonyTheme.colors.primary,
            )
            HarmonyText(
                text = stringResource(R.string.saved_articles_menu),
                style = HarmonyTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = HarmonyTheme.colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            HarmonyIcon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = HarmonyTheme.colors.onSurfaceVariant,
            )
        }
    }
}

/** Navigation row opening the Settings screen. */
@Composable
private fun SettingsRow(onClick: () -> Unit) {
    HarmonySurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_settings"),
        onClick = onClick,
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = TechVisionSpacing.Md,
                    vertical = TechVisionSpacing.Md,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Md),
        ) {
            HarmonyIcon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                tint = HarmonyTheme.colors.primary,
            )
            HarmonyText(
                text = stringResource(R.string.settings),
                style = HarmonyTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = HarmonyTheme.colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            HarmonyIcon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = HarmonyTheme.colors.onSurfaceVariant,
            )
        }
    }
}

/** Action row for requesting a password reset email. */
@Composable
private fun ChangePasswordRow(onClick: () -> Unit) {
    HarmonySurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_change_password"),
        onClick = onClick,
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = TechVisionSpacing.Md,
                    vertical = TechVisionSpacing.Md,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Md),
        ) {
            HarmonyIcon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = HarmonyTheme.colors.primary,
            )
            HarmonyText(
                text = stringResource(R.string.account_change_password),
                style = HarmonyTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = HarmonyTheme.colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            HarmonyIcon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = HarmonyTheme.colors.onSurfaceVariant,
            )
        }
    }
}

/**
 * The user's avatar, or a branded person fallback when not provided.
 */
@Composable
private fun Avatar(
    avatarUrl: String?,
    contentDescription: String,
) {
    HarmonySurface(
        modifier = Modifier.size(84.dp),
        shape = CircleShape,
        color = HarmonyTheme.colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
    ) {
        val url = avatarUrl?.takeIf { it.startsWith("http") }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (url != null) {
                AsyncImage(
                    model = url,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
            } else {
                HarmonyIcon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = HarmonyTheme.colors.primary,
                    modifier = Modifier.size(40.dp),
                )
            }
        }
    }
}

@Composable
private fun SignOutButton(
    isLoading: Boolean,
    onSignOut: () -> Unit,
) {
    HarmonySurface(
        onClick = if (!isLoading) onSignOut else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_sign_out"),
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.errorContainer,
    ) {
        Row(
            modifier = Modifier.padding(vertical = TechVisionSpacing.Md),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                HarmonyProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = HarmonyTheme.colors.onErrorContainer,
                )
                Spacer(modifier = Modifier.width(TechVisionSpacing.Sm))
            }
            HarmonyText(
                text = stringResource(
                    if (isLoading) R.string.account_sign_out_loading else R.string.account_sign_out,
                ),
                color = HarmonyTheme.colors.onErrorContainer,
                style = HarmonyTheme.typography.labelLarge,
            )
        }
    }
}
