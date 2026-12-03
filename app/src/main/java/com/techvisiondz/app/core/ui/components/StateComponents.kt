package com.techvisiondz.app.core.ui.components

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
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.fluent2.FluentButton
import com.techvisiondz.app.core.ui.fluent2.FluentIcon
import com.techvisiondz.app.core.ui.fluent2.FluentProgressIndicator
import com.techvisiondz.app.core.ui.fluent2.FluentSurface
import com.techvisiondz.app.core.ui.fluent2.FluentTheme
import com.techvisiondz.app.core.ui.fluent2.FluentTokens
import com.techvisiondz.app.ui.theme.TechVisionDzTheme

/** Branded loading state: animated spinner + loading label. */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FluentProgressIndicator(
            modifier = Modifier.size(40.dp),
            color = FluentTheme.colors.primary,
        )
        Spacer(modifier = Modifier.height(FluentTokens.Spacing.LG))
        BasicText(
            text = stringResource(R.string.loading),
            style = FluentTheme.typography.bodyMedium.copy(color = FluentTheme.colors.onSurfaceVariant),
        )
    }
}

/** Branded error state with an icon glyph, message and a gradient Retry button. */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(FluentTokens.Spacing.XL),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StateGlyph(
            icon = Icons.Filled.Warning,
            tint = FluentTheme.colors.error,
            containerColor = FluentTheme.colors.errorContainer,
        )
        Spacer(modifier = Modifier.height(FluentTokens.Spacing.LG))
        BasicText(
            text = message,
            style = FluentTheme.typography.bodyMedium.copy(
                color = FluentTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            ),
        )
        onRetry?.let { retry ->
            Spacer(modifier = Modifier.height(20.dp))
            FluentButton(text = stringResource(R.string.retry), onClick = retry)
        }
    }
}

/** Branded empty state anchored by the gradient wordmark. */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
    ) {
        CenterBrandMark(
            message = message,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(FluentTokens.Spacing.XL),
        )
    }
}

/**
 * Footer of a paginated article list. While [hasMore] is true it requests the
 * next page as soon as it scrolls into view (auto load-more), shows the
 * loading-more indicator while a page is in flight and, on failure, keeps the
 * already-loaded cards and offers an accessible Retry action. When [error] is
 * set no automatic request is made so the user can deliberately retry.
 */
@Composable
fun LoadMoreFooter(
    hasMore: Boolean,
    isLoadingMore: Boolean,
    error: String?,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(isLoadingMore, error) {
        if (hasMore && !isLoadingMore && error == null) {
            onLoadMore()
        }
    }

    if (error != null) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = FluentTokens.Spacing.LG),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = error.ifBlank { stringResource(R.string.load_more_error) },
                style = FluentTheme.typography.bodyMedium.copy(
                    color = FluentTheme.colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.height(FluentTokens.Spacing.MD))
            FluentButton(
                text = stringResource(R.string.retry),
                onClick = onRetry,
                modifier = Modifier.testTag("load_more_retry"),
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = FluentTokens.Spacing.LG),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FluentProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = FluentTheme.colors.primary,
                strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(FluentTokens.Spacing.MD))
            BasicText(
                text = stringResource(R.string.load_more),
                style = FluentTheme.typography.bodyMedium.copy(color = FluentTheme.colors.onSurfaceVariant),
            )
        }
    }
}

@Composable
private fun StateGlyph(icon: ImageVector, tint: Color, containerColor: Color) {
    FluentSurface(
        shape = FluentTheme.shapes.large,
        color = containerColor,
        modifier = Modifier.size(64.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            FluentIcon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    TechVisionDzTheme {
        ErrorState(message = "تعذر تحميل البيانات", onRetry = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    TechVisionDzTheme {
        EmptyState(message = "لا توجد عناصر بعد")
    }
}
