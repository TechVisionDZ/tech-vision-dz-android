package com.techvisiondz.app.core.ui.fluent2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Fluent 2 primary button.
 *
 * Two Fluent variants are available: the brand "accent" button (filled with the
 * Tech Vision DZ accent→teal wave) and the neutral accent fill used when
 * [isGradient] is false. Both are 4 px-radius, 32 dp-high controls with a crisp
 * label — no elevation, no ripple.
 */
@Composable
fun FluentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isGradient: Boolean = true,
    shape: Shape = FluentTheme.shapes.small,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val background = when {
        !enabled -> FluentTheme.colors.surfaceContainerHigh
        isGradient -> Color.Transparent
        else -> FluentTheme.colors.primary
    }
    val contentColor = when {
        !enabled -> FluentTheme.colors.onSurfaceVariant
        isGradient -> Color(0xFF06121F)
        else -> FluentTheme.colors.onPrimary
    }

    FluentSurface(
        onClick = if (enabled) onClick else null,
        shape = shape,
        color = background,
        elevation = FluentTokens.Elevation.None,
        modifier = modifier.height(FluentTokens.Size.Control),
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (isGradient && enabled) {
                        Modifier.background(FluentTheme.colors.brandGradient(), shape)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = FluentTokens.Spacing.LG),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(FluentTokens.Spacing.SM))
                }
                BasicText(
                    text = text,
                    style = FluentTheme.typography.labelLarge.copy(color = contentColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Fluent 2 secondary button: transparent layer with a 1 px neutral stroke. */
@Composable
fun FluentOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = FluentTheme.shapes.small,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    FluentSurface(
        onClick = if (enabled) onClick else null,
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (enabled) FluentTheme.colors.outline else FluentTheme.colors.outlineVariant,
        ),
        modifier = modifier.height(FluentTokens.Size.Control),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = FluentTokens.Spacing.LG),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(FluentTokens.Spacing.SM))
            }
            BasicText(
                text = text,
                style = FluentTheme.typography.labelLarge.copy(
                    color = if (enabled) FluentTheme.colors.primary else FluentTheme.colors.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Fluent 2 card: an 8 dp-radius layer with a hairline stroke and the lowest
 * elevation step. Fluent cards are border-first; depth comes from the layer,
 * not from heavy shadows.
 */
@Composable
fun FluentCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = FluentTheme.shapes.medium,
    content: @Composable () -> Unit,
) {
    FluentSurface(
        onClick = onClick,
        shape = shape,
        color = FluentTheme.colors.surface,
        contentColor = FluentTheme.colors.onSurface,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
        elevation = FluentTokens.Elevation.None,
        modifier = modifier,
    ) {
        content()
    }
}

/**
 * Fluent 2 chip / pill. Unselected chips are a neutral layer with a hairline
 * stroke; the selected chip uses the accent tint with an accent stroke, which
 * is how Fluent renders a selected filter.
 */
@Composable
fun FluentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FluentSurface(
        onClick = onClick,
        shape = FluentTheme.shapes.full,
        color = if (selected) FluentTheme.colors.primaryContainer else FluentTheme.colors.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (selected) FluentTheme.colors.primary else FluentTheme.colors.outlineVariant,
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = FluentTokens.Spacing.MD,
                vertical = 5.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = label,
                style = FluentTheme.typography.labelMedium.copy(
                    color = if (selected) {
                        FluentTheme.colors.onPrimaryContainer
                    } else {
                        FluentTheme.colors.onSurfaceVariant
                    },
                ),
                maxLines = 1,
            )
        }
    }
}
