package com.techvisiondz.app.feature.home
import com.techvisiondz.app.core.ui.fluent2.FluentIcon
import com.techvisiondz.app.core.ui.fluent2.FluentIconButton
import com.techvisiondz.app.core.ui.fluent2.FluentPullToRefresh
import com.techvisiondz.app.core.ui.fluent2.FluentSnackbarHost
import com.techvisiondz.app.core.ui.fluent2.FluentSnackbarHostState
import com.techvisiondz.app.core.ui.fluent2.FluentSurface
import com.techvisiondz.app.core.ui.fluent2.FluentText
import com.techvisiondz.app.core.ui.fluent2.FluentTheme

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.UiState
import com.techvisiondz.app.core.ui.components.ArticleList
import com.techvisiondz.app.core.ui.components.BrandMark
import com.techvisiondz.app.core.ui.components.EmptyState
import com.techvisiondz.app.core.ui.components.ErrorState
import com.techvisiondz.app.core.ui.components.LoadingState
import com.techvisiondz.app.core.ui.components.SectionHeader
import com.techvisiondz.app.core.ui.fluent2.FluentCard
import com.techvisiondz.app.core.ui.fluent2.FluentEmptyState
import com.techvisiondz.app.core.ui.fluent2.FluentLoadingState
import com.techvisiondz.app.core.ui.fluent2.FluentTokens
import com.techvisiondz.app.ui.theme.TechVisionRadii
import com.techvisiondz.app.ui.theme.TechVisionSpacing

/**
 * Home screen — the app's brand command center. Loads the real published feed
 * through the [HomeViewModel] and renders it as an Arabic-first editorial list:
 * brand header, prominent search entry, discovery menu, then a hero-first feed.
 * The feed supports incremental load-more paging and pull-to-refresh.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
    onArticleClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
    onCategoriesClick: () -> Unit = {},
    onSourcesClick: () -> Unit = {},
    onAuthorsClick: () -> Unit = {},
    onTagsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val refreshError by viewModel.refreshError.collectAsState()
    val refreshErrorMessage = stringResource(R.string.refresh_error)
    val snackbarHostState = remember { FluentSnackbarHostState() }

    LaunchedEffect(refreshError) {
        val message = refreshError
        if (message != null) {
            snackbarHostState.showSnackbar(
                message.ifBlank { refreshErrorMessage },
            )
            viewModel.consumeRefreshError()
        }
    }

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FluentTheme.colors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusBarPadding, bottom = navBarPadding)
                .padding(bottom = TechVisionSpacing.Lg),
        ) {
            HomeHeader(
                onSearchClick = onSearchClick,
                onCategoriesClick = onCategoriesClick,
                onSourcesClick = onSourcesClick,
                onAuthorsClick = onAuthorsClick,
                onTagsClick = onTagsClick,
                onAccountClick = onAccountClick,
                onSettingsClick = onSettingsClick,
            )
            FluentPullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val state = uiState) {
                        is UiState.Loading -> FluentLoadingState()

                        is UiState.Error -> ErrorState(
                            message = state.message,
                            onRetry = viewModel::loadHome,
                        )

                        is UiState.Empty -> FluentEmptyState(
                            message = state.message.ifEmpty { stringResource(R.string.home_empty) },
                        )

                        is UiState.Success -> {
                            if (state.data.articles.isEmpty()) {
                                FluentEmptyState(message = stringResource(R.string.home_empty))
                            } else {
                                Column {
                                    ArticleList(
                                        articles = state.data.articles,
                                        onArticleClick = onArticleClick,
                                        featuredFirst = true,
                                        header = {
                                            SectionHeader(title = stringResource(R.string.home_feed))
                                        },
                                        hasMore = state.data.hasMore,
                                        isLoadingMore = state.data.isLoadingMore,
                                        loadMoreError = state.data.loadMoreError,
                                        onLoadMore = viewModel::loadMore,
                                        onRetryLoadMore = viewModel::loadMore,
                                        modifier = Modifier.weight(1f),
                                    )
                                    FluentSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = FluentTheme.colors.surfaceContainerLow,
                                    ) {
                                        FluentText(
                                            text = stringResource(R.string.developer_attribution),
                                            style = FluentTheme.typography.labelSmall,
                                            color = FluentTheme.colors.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = TechVisionSpacing.Lg, vertical = TechVisionSpacing.Sm),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarPadding),
        ) {
            FluentSnackbarHost(hostState = snackbarHostState)
        }
    }
}

@Composable
private fun HomeHeader(
    onSearchClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onSourcesClick: () -> Unit,
    onAuthorsClick: () -> Unit,
    onTagsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = TechVisionSpacing.Lg,
                    end = TechVisionSpacing.Lg,
                    top = TechVisionSpacing.Md,
                    bottom = TechVisionSpacing.Sm,
                )
                .padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandMark(size = 36.dp)
            Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
            Column(modifier = Modifier.weight(1f)) {
                FluentText(
                    text = stringResource(R.string.app_name),
                    style = FluentTheme.typography.titleLarge,
                    color = FluentTheme.colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                FluentText(
                    text = stringResource(R.string.home_tagline),
                    style = FluentTheme.typography.bodySmall,
                    color = FluentTheme.colors.onSurfaceVariant,
                )
            }
            FluentIconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("home_settings"),
            ) {
                FluentIcon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.settings),
                    tint = FluentTheme.colors.primary,
                )
            }
            FluentIconButton(
                onClick = onAccountClick,
                modifier = Modifier.testTag("home_account"),
            ) {
                FluentIcon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = stringResource(R.string.account_title),
                    tint = FluentTheme.colors.primary,
                )
            }
        }
        SearchEntry(onClick = onSearchClick)
        DiscoveryBar(
            onCategoriesClick = onCategoriesClick,
            onSourcesClick = onSourcesClick,
            onAuthorsClick = onAuthorsClick,
            onTagsClick = onTagsClick,
        )
    }
}

@Composable
private fun SearchEntry(onClick: () -> Unit) {
    FluentCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TechVisionSpacing.Lg, vertical = TechVisionSpacing.Sm)
            .testTag("search_entry"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = TechVisionSpacing.Lg, vertical = TechVisionSpacing.Md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FluentIcon(
                imageVector = Icons.Filled.Search,
                contentDescription = stringResource(R.string.search_articles),
                tint = FluentTheme.colors.primary,
            )
            Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
            FluentText(
                text = stringResource(R.string.search_articles),
                style = FluentTheme.typography.bodyMedium,
                color = FluentTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DiscoveryBar(
    onCategoriesClick: () -> Unit,
    onSourcesClick: () -> Unit,
    onAuthorsClick: () -> Unit,
    onTagsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TechVisionSpacing.Lg, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Sm),
    ) {
        DiscoveryTile(
            icon = Icons.AutoMirrored.Filled.List,
            label = stringResource(R.string.categories),
            onClick = onCategoriesClick,
            modifier = Modifier.weight(1f),
        )
        DiscoveryTile(
            icon = Icons.Filled.Info,
            label = stringResource(R.string.sources),
            onClick = onSourcesClick,
            modifier = Modifier.weight(1f),
        )
        DiscoveryTile(
            icon = Icons.Filled.Person,
            label = stringResource(R.string.authors),
            onClick = onAuthorsClick,
            modifier = Modifier.weight(1f),
        )
        DiscoveryTile(
            icon = Icons.Filled.Star,
            label = stringResource(R.string.tags),
            onClick = onTagsClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DiscoveryTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FluentCard(
        onClick = onClick,
        modifier = modifier.height(72.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            FluentIcon(
                imageVector = icon,
                contentDescription = null,
                tint = FluentTheme.colors.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            FluentText(
                text = label,
                style = FluentTheme.typography.labelMedium,
                color = FluentTheme.colors.onSurface,
            )
        }
    }
}
