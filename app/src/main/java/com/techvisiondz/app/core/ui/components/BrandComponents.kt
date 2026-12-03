package com.techvisiondz.app.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.fluent2.FluentButton
import com.techvisiondz.app.core.ui.fluent2.FluentChip
import com.techvisiondz.app.core.ui.fluent2.FluentTheme
import com.techvisiondz.app.core.ui.fluent2.FluentTokens

/**
 * Official TECH VISION DZ logo — the exact asset the website brand uses,
 * kept verbatim. The website swaps the artwork by theme (`logo-new.png` for
 * light, `logo-new-dark.png` for dark); the app mirrors that here. `size` is
 * the rendered height; the width follows the logo's native ratio so it is
 * never stretched or cropped. The logo carries no background of its own and
 * none is added.
 *
 * @param contentDescription null by default (decorative) so the logo does not
 *   re-announce the brand next to surrounding brand text; pass a label where it
 *   appears standalone (e.g. the empty state).
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    contentDescription: String? = null,
) {
    val isDarkTheme = FluentTheme.colors.background.luminance() < 0.5f
    val logo = if (isDarkTheme) {
        painterResource(R.drawable.brand_logo_dark)
    } else {
        painterResource(R.drawable.brand_logo_light)
    }
    Image(
        painter = logo,
        contentDescription = contentDescription,
        modifier = modifier.height(size),
        contentScale = ContentScale.FillHeight,
    )
}

/** Primary CTA with the brand blue→teal gradient background. */
@Composable
fun TechGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FluentButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        isGradient = true,
    )
}

/** Editorial section heading: a short gradient accent bar + bold title. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = FluentTokens.Spacing.LG)
                .clip(RoundedCornerShape(FluentTokens.Radii.Sm))
                .background(FluentTheme.colors.brandGradient()),
        )
        Spacer(modifier = Modifier.width(FluentTokens.Spacing.SM))
        BasicText(
            text = title,
            style = FluentTheme.typography.titleLarge.copy(color = FluentTheme.colors.onSurface),
        )
    }
}

/** Pill category label matching the website's category chips. */
@Composable
fun CategoryChip(
    label: String,
    modifier: Modifier = Modifier,
) {
    FluentChip(
        label = label,
        selected = true,
        onClick = {},
        modifier = modifier,
    )
}

/**
 * Compact muted metadata row. Every part is its own semantics element so
 * screen readers announce each item and tests can target a single field
 * (e.g. the author name) deterministically.
 */
@Composable
fun DottedMetaRow(
    parts: List<String>,
    modifier: Modifier = Modifier,
) {
    if (parts.isEmpty()) return
    val color = FluentTheme.colors.onSurfaceVariant
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        parts.forEachIndexed { index, part ->
            if (index > 0) {
                BasicText(
                    text = "·",
                    style = FluentTheme.typography.labelMedium.copy(color = color),
                )
            }
            BasicText(
                text = part,
                style = FluentTheme.typography.labelMedium.copy(color = color),
                maxLines = 1,
            )
        }
    }
}

/** Brand mark + centered message used by the branded empty state. */
@Composable
fun CenterBrandMark(
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        BrandMark(size = 52.dp, contentDescription = stringResource(R.string.app_name))
        Spacer(modifier = Modifier.size(FluentTokens.Spacing.LG))
        BasicText(
            text = message,
            style = FluentTheme.typography.bodyMedium.copy(
                color = FluentTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            ),
        )
    }
}
