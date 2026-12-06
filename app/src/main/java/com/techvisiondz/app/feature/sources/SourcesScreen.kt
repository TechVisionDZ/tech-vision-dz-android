package com.techvisiondz.app.feature.sources
import com.techvisiondz.app.core.ui.harmony.HarmonyIcon
import com.techvisiondz.app.core.ui.harmony.HarmonyOutlinedTextField
import com.techvisiondz.app.core.ui.harmony.HarmonyOutlinedTextFieldDefaults
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHost
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHostState
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyText
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.techvisiondz.app.R
import com.techvisiondz.app.core.data.model.Source
import com.techvisiondz.app.core.data.model.SourceCategory
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.ui.components.CategoryChip
import com.techvisiondz.app.core.ui.harmony.HarmonyChip
import com.techvisiondz.app.core.ui.components.EmptyState
import com.techvisiondz.app.core.util.DownloadUrlPolicy
import com.techvisiondz.app.ui.theme.TechVisionSpacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SourcesScreen(
    onBack: () -> Unit,
    viewModel: SourcesViewModel = viewModel(factory = SourcesViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { HarmonySnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val websiteErrorMessage = stringResource(R.string.settings_website_error)
    val configuration = LocalConfiguration.current
    val isArabic = configuration.locales[0].language.equals("ar", ignoreCase = true)

    val openUrl: (String) -> Unit = { rawUrl ->
        val safeUrl = DownloadUrlPolicy.normalize(rawUrl)
        if (safeUrl == null) {
            scope.launch { snackbarHostState.showSnackbar(websiteErrorMessage) }
        } else {
            runCatching { uriHandler.openUri(safeUrl) }
                .onFailure {
                    scope.launch { snackbarHostState.showSnackbar(websiteErrorMessage) }
                }
        }
    }

    BackTopBarScreen(
        title = stringResource(R.string.sources_title),
        onBack = onBack,
        snackbarHost = { HarmonySnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = TechVisionSpacing.Lg)
                .testTag("sources_screen_content"),
            verticalArrangement = Arrangement.spacedBy(TechVisionSpacing.Lg),
        ) {
            item {
                Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
                HarmonyText(
                    text = stringResource(R.string.sources_subtitle),
                    style = HarmonyTheme.typography.bodyMedium,
                    color = HarmonyTheme.colors.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

                HarmonyOutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sources_search_field"),
                    placeholder = {
                        HarmonyText(
                            text = stringResource(R.string.sources_search_placeholder),
                            style = HarmonyTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        HarmonyIcon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = HarmonyTheme.colors.primary,
                        )
                    },
                    singleLine = true,
                    shape = HarmonyTheme.shapes.medium,
                    colors = HarmonyOutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HarmonyTheme.colors.primary,
                        unfocusedBorderColor = HarmonyTheme.colors.outlineVariant,
                    ),
                )

                Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(TechVisionSpacing.Xs),
                ) {
                    state.categories.forEach { category ->
                        val isSelected = category == state.selectedCategory
                        val label = if (category == SourceCategory.ALL) {
                            stringResource(R.string.sources_filter_all)
                        } else if (isArabic) {
                            category.titleAr
                        } else {
                            category.titleEn
                        }
                        HarmonyChip(
                            label = label,
                            selected = isSelected,
                            onClick = { viewModel.onCategorySelected(category) },
                            modifier = Modifier.testTag("source_category_chip_${category.name}"),
                        )
                    }
                }
            }

            if (state.filteredSources.isEmpty()) {
                item {
                    EmptyState(message = stringResource(R.string.sources_empty))
                }
            } else {
                items(
                    items = state.filteredSources,
                    key = { it.id },
                ) { source ->
                    SourceCard(
                        source = source,
                        isArabic = isArabic,
                        onVisitWebsite = { openUrl(source.url) },
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
                HarmonySurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = HarmonyTheme.shapes.medium,
                    color = HarmonyTheme.colors.surfaceContainerLow,
                ) {
                    HarmonyText(
                        text = stringResource(R.string.developer_attribution),
                        style = HarmonyTheme.typography.labelMedium,
                        color = HarmonyTheme.colors.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(TechVisionSpacing.Lg),
                    )
                }
                Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))
            }
        }
    }
}

@Composable
private fun SourceCard(
    source: Source,
    isArabic: Boolean,
    onVisitWebsite: () -> Unit,
) {
    val description = if (isArabic) source.descriptionAr else source.descriptionEn

    HarmonySurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("source_card_${source.id}"),
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (!source.logoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = source.logoUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Fit,
                        placeholder = ColorPainter(HarmonyTheme.colors.surfaceContainerHighest),
                        error = ColorPainter(HarmonyTheme.colors.surfaceContainerHighest),
                    )
                    Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
                } else {
                    HarmonyIcon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = HarmonyTheme.colors.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
                }

                HarmonyText(
                    text = source.name,
                    style = HarmonyTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HarmonyTheme.colors.onSurface,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(TechVisionSpacing.Sm))

                CategoryChip(label = if (isArabic) source.category.titleAr else source.category.titleEn)
            }

            Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))

            HarmonyText(
                text = description,
                style = HarmonyTheme.typography.bodyMedium,
                color = HarmonyTheme.colors.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

            HarmonySurface(
                onClick = onVisitWebsite,
                shape = HarmonyTheme.shapes.small,
                color = HarmonyTheme.colors.primaryContainer,
                modifier = Modifier.testTag("source_visit_button_${source.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = TechVisionSpacing.Lg, vertical = TechVisionSpacing.Sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HarmonyText(
                        text = stringResource(R.string.sources_visit_website),
                        style = HarmonyTheme.typography.labelLarge,
                        color = HarmonyTheme.colors.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(TechVisionSpacing.Xs))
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
