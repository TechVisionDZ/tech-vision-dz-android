package com.techvisiondz.app.feature.settings
import com.techvisiondz.app.core.ui.harmony.HarmonyIcon
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHost
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHostState
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyText
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme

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
    val snackbarHostState = remember { HarmonySnackbarHostState() }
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
        snackbarHost = { HarmonySnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TechVisionSpacing.Lg)
                .padding(top = TechVisionSpacing.Xl, bottom = TechVisionSpacing.Xl),
        ) {
            HarmonySurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_card"),
                shape = HarmonyTheme.shapes.medium,
                color = HarmonyTheme.colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandMark(size = 56.dp)
                        Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
                        Column {
                            HarmonyText(
                                text = stringResource(R.string.app_name),
                                style = HarmonyTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            HarmonyText(
                                text = stringResource(R.string.home_tagline),
                                style = HarmonyTheme.typography.bodySmall,
                                color = HarmonyTheme.colors.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
                    HarmonyText(
                        text = stringResource(R.string.about_description),
                        style = HarmonyTheme.typography.bodyMedium,
                        color = HarmonyTheme.colors.onSurface,
                    )
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
                    HarmonyText(
                        text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                        style = HarmonyTheme.typography.bodySmall,
                        color = HarmonyTheme.colors.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            // Developer attribution
            HarmonySurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_developer_attribution"),
                shape = HarmonyTheme.shapes.medium,
                color = HarmonyTheme.colors.surfaceContainerLow,
                border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
                    HarmonyText(
                        text = stringResource(R.string.developer_attribution),
                        style = HarmonyTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = HarmonyTheme.colors.primary,
                    )
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))
                    HarmonyText(
                        text = "Designed & Engineered for Tech Vision DZ Algeria.",
                        style = HarmonyTheme.typography.bodySmall,
                        color = HarmonyTheme.colors.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            if (safeWebsiteUrl != null) {
                HarmonySurface(
                    onClick = openWebsite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_website_button"),
                    shape = HarmonyTheme.shapes.medium,
                    color = HarmonyTheme.colors.primaryContainer,
                    border = BorderStroke(1.dp, HarmonyTheme.colors.primary),
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = TechVisionSpacing.Lg,
                            vertical = TechVisionSpacing.Md,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            HarmonyText(
                                text = stringResource(R.string.about_website),
                                style = HarmonyTheme.typography.labelLarge,
                                color = HarmonyTheme.colors.onPrimaryContainer,
                            )
                            HarmonyText(
                                text = OFFICIAL_WEBSITE_URL,
                                style = HarmonyTheme.typography.bodySmall,
                                color = HarmonyTheme.colors.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }
                        HarmonyIcon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = HarmonyTheme.colors.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}
