package com.techvisiondz.app.feature.settings
import com.techvisiondz.app.core.ui.fluent2.FluentIcon
import com.techvisiondz.app.core.ui.fluent2.FluentSnackbarHost
import com.techvisiondz.app.core.ui.fluent2.FluentSnackbarHostState
import com.techvisiondz.app.core.ui.fluent2.FluentSurface
import com.techvisiondz.app.core.ui.fluent2.FluentText
import com.techvisiondz.app.core.ui.fluent2.FluentTheme

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techvisiondz.app.BuildConfig
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.ui.components.BrandMark
import com.techvisiondz.app.core.util.DownloadUrlPolicy
import com.techvisiondz.app.ui.theme.TechVisionSpacing
import kotlinx.coroutines.launch

private const val OFFICIAL_WEBSITE_URL = "https://techvisiondz.com"

@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    val snackbarHostState = remember { FluentSnackbarHostState() }
    val websiteFailureMessage = stringResource(R.string.settings_website_error)
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val safeWebsiteUrl = remember { DownloadUrlPolicy.normalize(OFFICIAL_WEBSITE_URL) }

    val openWebsite = {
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

    BackTopBarScreen(
        title = stringResource(R.string.about_title),
        onBack = onBack,
        snackbarHost = { FluentSnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TechVisionSpacing.Lg)
                .padding(top = TechVisionSpacing.Xl, bottom = TechVisionSpacing.Xl),
        ) {
            FluentSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_card"),
                shape = FluentTheme.shapes.medium,
                color = FluentTheme.colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandMark(size = 56.dp)
                        Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
                        Column {
                            FluentText(
                                text = stringResource(R.string.app_name),
                                style = FluentTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            FluentText(
                                text = stringResource(R.string.home_tagline),
                                style = FluentTheme.typography.bodySmall,
                                color = FluentTheme.colors.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
                    FluentText(
                        text = stringResource(R.string.about_description),
                        style = FluentTheme.typography.bodyMedium,
                        color = FluentTheme.colors.onSurface,
                    )
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
                    FluentText(
                        text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                        style = FluentTheme.typography.bodySmall,
                        color = FluentTheme.colors.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            // Developer attribution
            FluentSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_developer_attribution"),
                shape = FluentTheme.shapes.medium,
                color = FluentTheme.colors.surfaceContainerLow,
                border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
                    FluentText(
                        text = stringResource(R.string.developer_attribution),
                        style = FluentTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = FluentTheme.colors.primary,
                    )
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))
                    FluentText(
                        text = "Designed & Engineered for Tech Vision DZ Algeria.",
                        style = FluentTheme.typography.bodySmall,
                        color = FluentTheme.colors.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            if (safeWebsiteUrl != null) {
                FluentSurface(
                    onClick = openWebsite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_website_button"),
                    shape = FluentTheme.shapes.medium,
                    color = FluentTheme.colors.primaryContainer,
                    border = BorderStroke(1.dp, FluentTheme.colors.primary),
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = TechVisionSpacing.Lg,
                            vertical = TechVisionSpacing.Md,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            FluentText(
                                text = stringResource(R.string.about_website),
                                style = FluentTheme.typography.labelLarge,
                                color = FluentTheme.colors.onPrimaryContainer,
                            )
                            FluentText(
                                text = OFFICIAL_WEBSITE_URL,
                                style = FluentTheme.typography.bodySmall,
                                color = FluentTheme.colors.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }
                        FluentIcon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = FluentTheme.colors.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}
