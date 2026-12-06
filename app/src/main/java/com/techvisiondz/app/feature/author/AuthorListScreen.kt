package com.techvisiondz.app.feature.author
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyText
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.techvisiondz.app.R
import com.techvisiondz.app.core.data.model.Author
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.ui.components.DiscoveryContent
import com.techvisiondz.app.ui.theme.TechVisionElevation
import com.techvisiondz.app.ui.theme.TechVisionRadii
import com.techvisiondz.app.ui.theme.TechVisionSpacing

/**
 * Authors discovery screen. Renders the localized authors as bordered rows with a
 * ringed avatar when the backend provides one — nothing is invented — and a
 * selection navigates onward by the author slug.
 */
@Composable
fun AuthorListScreen(
    viewModel: AuthorViewModel,
    onBack: () -> Unit,
    onAuthorClick: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    BackTopBarScreen(title = stringResource(R.string.authors), onBack = onBack) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            DiscoveryContent(
                state = uiState,
                onRetry = viewModel::loadAuthors,
                errorFallback = stringResource(R.string.authors_error),
                emptyMessage = stringResource(R.string.authors_empty),
            ) { authors ->
                AuthorList(authors = authors, onAuthorClick = onAuthorClick)
            }
        }
    }
}

@Composable
private fun AuthorList(authors: List<Author>, onAuthorClick: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = TechVisionSpacing.Sm),
    ) {
        items(items = authors, key = { it.id }) { author ->
            AuthorCard(author = author, onClick = { onAuthorClick(author.slug) })
        }
    }
}

@Composable
private fun AuthorCard(author: Author, onClick: () -> Unit) {
    HarmonySurface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TechVisionSpacing.Lg, vertical = 5.dp)
            .testTag("author_item_${author.slug}"),
        shape = RoundedCornerShape(TechVisionRadii.Lg),
        color = HarmonyTheme.colors.surface,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
        elevation = TechVisionElevation.Flat,
    ) {
        Row(modifier = Modifier.padding(TechVisionSpacing.Md)) {
            author.avatarUrl?.let { avatarUrl ->
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = author.name,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .padding(2.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(HarmonyTheme.colors.surfaceContainerHighest),
                    error = ColorPainter(HarmonyTheme.colors.surfaceContainerHighest),
                )
                Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
            }
            Column(modifier = Modifier.weight(1f)) {
                HarmonyText(
                    text = author.name,
                    style = HarmonyTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HarmonyTheme.colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                author.bio?.takeIf { it.isNotBlank() }?.let { bio ->
                    Spacer(modifier = Modifier.height(4.dp))
                    HarmonyText(
                        text = bio,
                        style = HarmonyTheme.typography.bodyMedium,
                        color = HarmonyTheme.colors.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
