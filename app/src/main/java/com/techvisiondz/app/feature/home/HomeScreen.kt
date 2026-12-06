package com.techvisiondz.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.techvisiondz.app.R
import com.techvisiondz.app.core.config.AppConfig
import com.techvisiondz.app.core.ui.UiState
import com.techvisiondz.app.core.ui.components.ArticleList
import com.techvisiondz.app.core.ui.components.BrandMark
import com.techvisiondz.app.core.ui.components.ErrorState
import com.techvisiondz.app.core.ui.components.SectionHeader
import com.techvisiondz.app.core.ui.harmony.HarmonyAmbientBackground
import com.techvisiondz.app.core.ui.harmony.HarmonyEmptyState
import com.techvisiondz.app.core.ui.harmony.HarmonyIcon
import com.techvisiondz.app.core.ui.harmony.HarmonyIconButton
import com.techvisiondz.app.core.ui.harmony.HarmonyLoadingState
import com.techvisiondz.app.core.ui.harmony.HarmonyPullToRefresh
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHost
import com.techvisiondz.app.core.ui.harmony.HarmonySnackbarHostState
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyText
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme
import com.techvisiondz.app.core.ui.harmony.HarmonyTokens
import com.techvisiondz.app.core.util.launchAppShareChooser
import com.techvisiondz.app.ui.theme.TechVisionSpacing

/**
 * Home screen — the app's brand command center.
 *
 * A large glass hero carries the brand, the search entry and the discovery
 * dock, floating over the ambient blue backdrop. The real published feed loads
 * underneath through [HomeViewModel], with paging and pull-to-refresh intact.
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
    val snackbarHostState = remember { HarmonySnackbarHostState() }
    val context = LocalContext.current
    val appName = stringResource(R.string.app_name)
    val shareChooserTitle = stringResource(R.string.share_app_chooser)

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
            .background(HarmonyTheme.colors.background),
    ) {
        HarmonyAmbientBackground(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusBarPadding, bottom = navBarPadding)
                .padding(bottom = TechVisionSpacing.Sm),
        ) {
            HomeHeader(
                onSearchClick = onSearchClick,
                onCategoriesClick = onCategoriesClick,
                onSourcesClick = onSourcesClick,
                onAuthorsClick = onAuthorsClick,
                onTagsClick = onTagsClick,
                onAccountClick = onAccountClick,
                onSettingsClick = onSettingsClick,
                onShareClick = {
                    launchAppShareChooser(
                        context = context,
                        appName = appName,
                        url = AppConfig.WEBSITE_URL,
                        chooserTitle = shareChooserTitle,
                    )
                },
            )
            HarmonyPullToRefresh(
                isRefreshing = isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val state = uiState) {
                        is UiState.Loading -> HarmonyLoadingState()

                        is UiState.Error -> ErrorState(
                            message = state.message,
                            onRetry = viewModel::loadHome,
                        )

                        is UiState.Empty -> HarmonyEmptyState(
                            message = state.message.ifEmpty { stringResource(R.string.home_empty) },
                        )

                        is UiState.Success -> {
                            if (state.data.articles.isEmpty()) {
                                HarmonyEmptyState(message = stringResource(R.string.home_empty))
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
                                    HarmonyText(
                                        text = stringResource(R.string.developer_attribution),
                                        style = HarmonyTheme.typography.labelSmall,
                                        color = HarmonyTheme.colors.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(
                                            horizontal = TechVisionSpacing.Lg,
                                            vertical = TechVisionSpacing.Sm,
                                        ),
                                    )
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
            HarmonySnackbarHost(hostState = snackbarHostState)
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
    onShareClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = TechVisionSpacing.Lg,
                    end = TechVisionSpacing.Lg,
                    top = TechVisionSpacing.Md,
                    bottom = TechVisionSpacing.Md,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandMark(size = 34.dp)
            Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
            Column(modifier = Modifier.weight(1f)) {
                HarmonyText(
                    text = stringResource(R.string.app_name),
                    style = HarmonyTheme.typography.titleLarge,
                    color = HarmonyTheme.colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                HarmonyText(
                    text = stringResource(R.string.home_tagline),
                    style = HarmonyTheme.typography.bodySmall,
                    color = HarmonyTheme.colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HarmonyIconButton(
                onClick = onShareClick,
                modifier = Modifier.testTag("home_share"),
            ) {
                HarmonyIcon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = stringResource(R.string.share_app),
                    tint = HarmonyTheme.colors.primary,
                )
            }
            HarmonyIconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("home_settings"),
            ) {
                HarmonyIcon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.settings),
                    tint = HarmonyTheme.colors.primary,
                )
            }
            HarmonyIconButton(
                onClick = onAccountClick,
                modifier = Modifier.testTag("home_account"),
            ) {
                HarmonyIcon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = stringResource(R.string.account_title),
                    tint = HarmonyTheme.colors.primary,
                )
            }
        }
        HeroPanel(
            onSearchClick = onSearchClick,
            onCategoriesClick = onCategoriesClick,
            onSourcesClick = onSourcesClick,
            onAuthorsClick = onAuthorsClick,
            onTagsClick = onTagsClick,
        )
    }
}

/** The floating glass hero: search entry plus the four discovery destinations. */
@Composable
private fun HeroPanel(
    onSearchClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onSourcesClick: () -> Unit,
    onAuthorsClick: () -> Unit,
    onTagsClick: () -> Unit,
) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TechVisionSpacing.Lg),
        shape = HarmonyTheme.shapes.extraLarge,
        color = colors.glassFill,
        elevation = HarmonyTokens.Elevation.Card,
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            HarmonyText(
                text = stringResource(R.string.home_greeting),
                style = HarmonyTheme.typography.headlineSmall,
                color = colors.onSurface,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))
            HarmonyText(
                text = stringResource(R.string.home_hero_subtitle),
                style = HarmonyTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 2,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))
            SearchEntry(onClick = onSearchClick)
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            DiscoveryBar(
                onCategoriesClick = onCategoriesClick,
                onSourcesClick = onSourcesClick,
                onAuthorsClick = onAuthorsClick,
                onTagsClick = onTagsClick,
            )
        }
    }
}

@Composable
private fun SearchEntry(onClick: () -> Unit) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_entry"),
        shape = HarmonyTheme.shapes.full,
        color = colors.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.glassStroke),
        elevation = HarmonyTokens.Elevation.None,
    ) {
        Row(
            modifier = Modifier.padding(
                start = TechVisionSpacing.Lg,
                end = TechVisionSpacing.Sm,
                top = 8.dp,
                bottom = 8.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HarmonyIcon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
            HarmonyText(
                text = stringResource(R.string.search_articles),
                style = HarmonyTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(colors.brandGradient(), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                HarmonyIcon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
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
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Sm),
    ) {
        DiscoveryTile(
            icon = Icons.AutoMirrored.Filled.List,
            label = stringResource(R.string.categories),
            tint = HarmonyTheme.colors.primary,
            onClick = onCategoriesClick,
            modifier = Modifier.weight(1f),
        )
        DiscoveryTile(
            icon = Icons.Filled.Info,
            label = stringResource(R.string.sources),
            tint = HarmonyTheme.colors.secondary,
            onClick = onSourcesClick,
            modifier = Modifier.weight(1f),
        )
        DiscoveryTile(
            icon = Icons.Filled.Person,
            label = stringResource(R.string.authors),
            tint = HarmonyTheme.colors.tertiary,
            onClick = onAuthorsClick,
            modifier = Modifier.weight(1f),
        )
        DiscoveryTile(
            icon = Icons.Filled.Star,
            label = stringResource(R.string.tags),
            tint = HarmonyTheme.colors.primary,
            onClick = onTagsClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DiscoveryTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        onClick = onClick,
        modifier = modifier.height(88.dp),
        shape = HarmonyTheme.shapes.medium,
        color = colors.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.glassStroke),
        elevation = HarmonyTokens.Elevation.None,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(tint.copy(alpha = 0.22f), tint.copy(alpha = 0.10f)),
                        ),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                HarmonyIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            HarmonyText(
                text = label,
                style = HarmonyTheme.typography.labelMedium,
                color = colors.onSurface,
                maxLines = 1,
            )
        }
    }
}
