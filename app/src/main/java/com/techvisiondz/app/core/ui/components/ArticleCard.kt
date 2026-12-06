package com.techvisiondz.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.harmony.HarmonyCard
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme
import com.techvisiondz.app.core.ui.harmony.HarmonyTokens
import com.techvisiondz.app.core.data.model.ArticleCard as ArticleCardData

/** Visual variants of the shared [ArticleCard]: a large editorial hero and a compact row card. */
enum class ArticleCardVariant { Hero, Standard }

/**
 * Single reusable article card used by every list in the app (home feed, search
 * results, category/author/tag article lists). Both variants share the same
 * bordered editorial surface, category chip, title/excerpt hierarchy and the
 * standalone metadata row (author · category · reading time) — following the
 * website's card design.
 */
@Composable
fun ArticleCard(
    article: ArticleCardData,
    variant: ArticleCardVariant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (variant) {
        ArticleCardVariant.Hero -> HeroArticleCard(article = article, onClick = onClick, modifier = modifier)
        ArticleCardVariant.Standard -> StandardArticleCard(article = article, onClick = onClick, modifier = modifier)
    }
}

@Composable
private fun HeroArticleCard(
    article: ArticleCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HarmonyCard(
        onClick = onClick,
        modifier = modifier.testTag("article_card_${article.slug}"),
    ) {
        Column {
            article.coverUrl?.let { coverUrl ->
                AsyncImage(
                    model = coverUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = HarmonyTokens.Radii.Lg, topEnd = HarmonyTokens.Radii.Lg)),
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(HarmonyTheme.colors.surfaceContainerHighest),
                    error = ColorPainter(HarmonyTheme.colors.surfaceContainerHighest),
                )
            }
            Column(
                modifier = Modifier.padding(HarmonyTokens.Spacing.LG),
                verticalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.SM),
            ) {
                article.categoryName?.takeIf { it.isNotBlank() }?.let { CategoryChip(label = it) }
                BasicText(
                    text = article.title,
                    style = HarmonyTheme.typography.headlineSmall.copy(color = HarmonyTheme.colors.onSurface),
                    maxLines = 3,
                )
                article.excerpt?.takeIf { it.isNotBlank() }?.let {
                    BasicText(
                        text = it,
                        style = HarmonyTheme.typography.bodyMedium.copy(color = HarmonyTheme.colors.onSurfaceVariant),
                        maxLines = 2,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val meta = buildCardMeta(article = article)
                if (meta.isNotEmpty()) {
                    DottedMetaRow(parts = meta)
                }
            }
        }
    }
}

@Composable
private fun StandardArticleCard(
    article: ArticleCardData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HarmonyCard(
        onClick = onClick,
        modifier = modifier.testTag("article_card_${article.slug}"),
    ) {
        Row(
            modifier = Modifier.padding(HarmonyTokens.Spacing.MD),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.MD),
        ) {
            article.coverUrl?.let { coverUrl ->
                AsyncImage(
                    model = coverUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(HarmonyTokens.Radii.Md)),
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(HarmonyTheme.colors.surfaceContainerHighest),
                    error = ColorPainter(HarmonyTheme.colors.surfaceContainerHighest),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BasicText(
                    text = article.title,
                    style = HarmonyTheme.typography.titleMedium.copy(color = HarmonyTheme.colors.onSurface),
                    maxLines = 2,
                )
                article.excerpt?.takeIf { it.isNotBlank() }?.let {
                    BasicText(
                        text = it,
                        style = HarmonyTheme.typography.bodySmall.copy(color = HarmonyTheme.colors.onSurfaceVariant),
                        maxLines = 2,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                val meta = buildCardMeta(article = article)
                if (meta.isNotEmpty()) {
                    DottedMetaRow(parts = meta)
                }
            }
        }
    }
}

/** Author (standalone semantics element) · category · reading time. */
@Composable
private fun buildCardMeta(article: ArticleCardData): List<String> {
    val reading = article.readingTimeMinutes?.takeIf { it > 0 }
        ?.let { pluralStringResource(R.plurals.reading_time_minutes, it, it) }
    return buildList {
        article.authorName?.takeIf { it.isNotBlank() }?.let(::add)
        article.categoryName?.takeIf { it.isNotBlank() }?.let(::add)
        reading?.let(::add)
    }
}
