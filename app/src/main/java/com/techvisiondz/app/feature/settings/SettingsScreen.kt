package com.techvisiondz.app.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techvisiondz.app.BuildConfig
import com.techvisiondz.app.R
import com.techvisiondz.app.core.config.AppConfig
import com.techvisiondz.app.core.settings.AppLanguage
import com.techvisiondz.app.core.settings.ThemeMode
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.ui.components.BrandMark
import com.techvisiondz.app.core.ui.components.SectionHeader
import com.techvisiondz.app.core.ui.harmony.HarmonyAmbientBackground
import com.techvisiondz.app.core.ui.harmony.HarmonyDivider
import com.techvisiondz.app.core.ui.harmony.HarmonyIcon
import com.techvisiondz.app.core.ui.harmony.HarmonyRadioButton
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHost
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHostState
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyText
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme
import com.techvisiondz.app.core.ui.harmony.HarmonyTokens
import com.techvisiondz.app.core.util.DownloadUrlPolicy
import com.techvisiondz.app.core.util.launchAppShareChooser
import com.techvisiondz.app.ui.theme.TechVisionSpacing
import kotlinx.coroutines.launch

/**
 * Settings screen — the app's control center.
 *
 * Rebuilt around the glass language: an identity card, a prominent Share App
 * action, then grouped translucent panels for each settings area.
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onAboutClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onPermissionsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSourcesClick: () -> Unit = {},
    websiteUrl: String? = AppConfig.ARTICLE_BASE_URL,
    onOpenWebsite: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { HarmonySnackbarHostState() }
    val websiteFailureMessage = stringResource(R.string.settings_website_error)
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val safeWebsiteUrl = remember(websiteUrl) { DownloadUrlPolicy.normalize(websiteUrl) }
    val openWebsite = onOpenWebsite ?: {
        if (safeWebsiteUrl == null) {
            scope.launch { snackbarHostState.showSnackbar(websiteFailureMessage) }
        } else {
            runCatching { uriHandler.openUri(safeWebsiteUrl) }
                .onFailure {
                    scope.launch { snackbarHostState.showSnackbar(websiteFailureMessage) }
                }
        }
        Unit
    }

    val context = LocalContext.current
    val appName = stringResource(R.string.app_name)
    val shareChooserTitle = stringResource(R.string.share_app_chooser)

    BackTopBarScreen(
        title = stringResource(R.string.settings),
        onBack = onBack,
        snackbarHost = { HarmonySnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            HarmonyAmbientBackground(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = TechVisionSpacing.Lg)
                    .padding(top = TechVisionSpacing.Md, bottom = TechVisionSpacing.Xl),
            ) {
                IdentityCard()

                Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))

                ShareAppCard(
                    onClick = {
                        launchAppShareChooser(
                            context = context,
                            appName = appName,
                            url = AppConfig.WEBSITE_URL,
                            chooserTitle = shareChooserTitle,
                        )
                    },
                )

                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

                SettingsSection(title = stringResource(R.string.settings_about_section)) {
                    SettingsNavigationItem(
                        title = stringResource(R.string.about_title),
                        subtitle = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                        testTag = "settings_nav_about",
                        onClick = onAboutClick,
                    )
                }

                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

                SettingsSection(title = stringResource(R.string.sources_title)) {
                    SettingsNavigationItem(
                        title = stringResource(R.string.sources),
                        subtitle = stringResource(R.string.sources_subtitle),
                        testTag = "settings_nav_sources",
                        onClick = onSourcesClick,
                    )
                }

                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

                SettingsSection(title = stringResource(R.string.settings_notifications)) {
                    SettingsNavigationItem(
                        title = stringResource(R.string.notifications_title),
                        subtitle = stringResource(R.string.notifications_intro),
                        testTag = "settings_nav_notifications",
                        onClick = onNotificationsClick,
                    )
                }

                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

                SettingsSection(title = stringResource(R.string.settings_privacy_policy)) {
                    SettingsNavigationItem(
                        title = stringResource(R.string.privacy_policy_title),
                        subtitle = stringResource(R.string.privacy_policy_intro),
                        testTag = "settings_nav_privacy_policy",
                        onClick = onPrivacyPolicyClick,
                    )
                }

                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

                SettingsSection(title = stringResource(R.string.settings_permissions_details)) {
                    SettingsNavigationItem(
                        title = stringResource(R.string.permissions_title),
                        subtitle = stringResource(R.string.permissions_intro),
                        testTag = "settings_nav_permissions",
                        onClick = onPermissionsClick,
                    )
                }

                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

                SettingsSection(title = stringResource(R.string.settings_appearance)) {
                    ThemeSelector(
                        current = state.themeMode,
                        onSelect = viewModel::setThemeMode,
                    )
                }

                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

                SettingsSection(title = stringResource(R.string.settings_language)) {
                    LanguageSelector(
                        current = state.language,
                        onSelect = viewModel::setLanguage,
                    )
                }

                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

                if (safeWebsiteUrl != null) {
                    SettingsNavigationItem(
                        title = stringResource(R.string.settings_website),
                        subtitle = safeWebsiteUrl,
                        testTag = "settings_nav_website",
                        onClick = openWebsite,
                    )
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))
                }

                HarmonyText(
                    text = stringResource(R.string.developer_attribution),
                    style = HarmonyTheme.typography.labelMedium,
                    color = HarmonyTheme.colors.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = TechVisionSpacing.Sm),
                )
            }
        }
    }
}

/** Brand identity card with the untouched official logo and the current version. */
@Composable
private fun IdentityCard() {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        modifier = Modifier.fillMaxWidth(),
        shape = HarmonyTheme.shapes.extraLarge,
        color = colors.glassFill,
        elevation = HarmonyTokens.Elevation.Card,
    ) {
        Row(
            modifier = Modifier.padding(TechVisionSpacing.Lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(colors.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                BrandMark(size = 34.dp)
            }
            Spacer(modifier = Modifier.size(TechVisionSpacing.Md))
            Column {
                HarmonyText(
                    text = stringResource(R.string.app_name),
                    style = HarmonyTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                HarmonyText(
                    text = stringResource(R.string.home_tagline),
                    style = HarmonyTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))
                HarmonyText(
                    text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                    style = HarmonyTheme.typography.labelMedium,
                    color = colors.primary,
                )
            }
        }
    }
}

/** Prominent native-share action. */
@Composable
private fun ShareAppCard(onClick: () -> Unit) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_share_app"),
        shape = HarmonyTheme.shapes.medium,
        color = Color.Transparent,
        elevation = HarmonyTokens.Elevation.Card,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.brandGradient())
                .padding(
                    horizontal = TechVisionSpacing.Lg,
                    vertical = TechVisionSpacing.Lg,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Md),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.20f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                HarmonyIcon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                HarmonyText(
                    text = stringResource(R.string.share_app),
                    style = HarmonyTheme.typography.titleSmall,
                    color = Color.White,
                )
                HarmonyText(
                    text = stringResource(R.string.share_app_subtitle),
                    style = HarmonyTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f),
                )
            }
            HarmonyIcon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White,
            )
        }
    }
}

/** A titled settings group: editorial section header + its glass panel. */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column {
        SectionHeader(title = title, modifier = Modifier.padding(horizontal = TechVisionSpacing.Xs))
        Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
        content()
    }
}

@Composable
private fun SettingsNavigationItem(
    title: String,
    subtitle: String? = null,
    testTag: String,
    onClick: () -> Unit,
) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = HarmonyTheme.shapes.medium,
        color = colors.glassFill,
        border = BorderStroke(1.dp, colors.glassStroke),
        elevation = HarmonyTokens.Elevation.None,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = TechVisionSpacing.Lg,
                vertical = TechVisionSpacing.Lg,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 30.dp)
                    .background(
                        Brush.verticalGradient(listOf(colors.primary, colors.secondary)),
                        CircleShape,
                    ),
            )
            Spacer(modifier = Modifier.size(TechVisionSpacing.Md))
            Column(modifier = Modifier.weight(1f)) {
                HarmonyText(
                    text = title,
                    style = HarmonyTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    HarmonyText(
                        text = subtitle,
                        style = HarmonyTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            }
            HarmonyIcon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ThemeSelector(
    current: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    SelectionGroup(
        options = listOf(
            SelectionOption(
                label = stringResource(R.string.theme_system),
                selected = current == ThemeMode.SYSTEM,
                testTag = "settings_theme_system",
                onClick = { onSelect(ThemeMode.SYSTEM) },
            ),
            SelectionOption(
                label = stringResource(R.string.theme_light),
                selected = current == ThemeMode.LIGHT,
                testTag = "settings_theme_light",
                onClick = { onSelect(ThemeMode.LIGHT) },
            ),
            SelectionOption(
                label = stringResource(R.string.theme_dark),
                selected = current == ThemeMode.DARK,
                testTag = "settings_theme_dark",
                onClick = { onSelect(ThemeMode.DARK) },
            ),
        ),
    )
}

@Composable
private fun LanguageSelector(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
) {
    SelectionGroup(
        options = listOf(
            SelectionOption(
                label = stringResource(R.string.language_arabic),
                selected = current == AppLanguage.ARABIC,
                testTag = "settings_language_arabic",
                onClick = { onSelect(AppLanguage.ARABIC) },
            ),
            SelectionOption(
                label = stringResource(R.string.language_english),
                selected = current == AppLanguage.ENGLISH,
                testTag = "settings_language_english",
                onClick = { onSelect(AppLanguage.ENGLISH) },
            ),
            SelectionOption(
                label = stringResource(R.string.language_french),
                selected = current == AppLanguage.FRENCH,
                testTag = "settings_language_french",
                onClick = { onSelect(AppLanguage.FRENCH) },
            ),
            SelectionOption(
                label = stringResource(R.string.language_russian),
                selected = current == AppLanguage.RUSSIAN,
                testTag = "settings_language_russian",
                onClick = { onSelect(AppLanguage.RUSSIAN) },
            ),
        ),
    )
}

private data class SelectionOption(
    val label: String,
    val selected: Boolean,
    val testTag: String,
    val onClick: () -> Unit,
)

/** A single glass panel containing radio-style options split by hairlines. */
@Composable
private fun SelectionGroup(options: List<SelectionOption>) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        modifier = Modifier.fillMaxWidth(),
        shape = HarmonyTheme.shapes.medium,
        color = colors.glassFill,
        border = BorderStroke(1.dp, colors.glassStroke),
        elevation = HarmonyTokens.Elevation.None,
    ) {
        Column {
            options.forEachIndexed { index, option ->
                if (index > 0) {
                    HarmonyDivider(
                        thickness = 1.dp,
                        color = colors.outlineVariant,
                    )
                }
                SelectionRow(option)
            }
        }
    }
}

@Composable
private fun SelectionRow(option: SelectionOption) {
    val colors = HarmonyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = option.selected,
                role = Role.RadioButton,
                onClick = option.onClick,
            )
            .testTag(option.testTag)
            .padding(horizontal = TechVisionSpacing.Lg, vertical = TechVisionSpacing.Md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        HarmonyText(
            text = option.label,
            style = HarmonyTheme.typography.bodyLarge,
            color = if (option.selected) colors.primary else colors.onSurface,
            fontWeight = if (option.selected) FontWeight.SemiBold else FontWeight.Normal,
        )
        HarmonyRadioButton(
            selected = option.selected,
            onClick = option.onClick,
        )
    }
}
