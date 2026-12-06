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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import com.techvisiondz.app.feature.auth.AuthError
import com.techvisiondz.app.ui.theme.TechVisionSpacing

/**
 * Account / Profile screen. Shows the signed-in user's identity (avatar when
 * the profile provides one, display name, email, member-since date) and a
 * branded sign-out action. The screen is only reachable while authenticated;
 * the navigation host reacts to sign-out via
 * [com.techvisiondz.app.core.data.AuthState.Unauthenticated].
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
                    onSignOut = viewModel::signOut,
                    onSavedArticlesClick = onSavedArticlesClick,
                    onSettingsClick = onSettingsClick,
                )

                else -> ErrorState(
                    message = stringResource(R.string.account_error),
                    onRetry = viewModel::loadProfile,
                )
            }
        }
    }
}

@Composable
private fun AccountContent(
    profile: UserProfile,
    isLoggingOut: Boolean,
    signOutError: AuthError?,
    onSignOut: () -> Unit,
    onSavedArticlesClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = TechVisionSpacing.Lg)
            .padding(top = TechVisionSpacing.Xl),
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

        Spacer(modifier = Modifier.weight(1f))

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
        Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))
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
