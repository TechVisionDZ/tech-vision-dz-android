package com.techvisiondz.app.core.ui.harmony

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Primary action: a filled aurora pill (blue → violet → aqua) with a soft
 * brand glow. Pressing gently shrinks the control, the way HarmonyOS buttons
 * respond, instead of showing a ripple.
 */
@Composable
fun HarmonyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isGradient: Boolean = true,
    shape: Shape = HarmonyTheme.shapes.full,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = HarmonyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = tween(HarmonyTokens.Motion.Fast),
        label = "HarmonyButtonScale",
    )
    val background = when {
        !enabled -> colors.surfaceContainerHigh
        isGradient -> Color.Transparent
        else -> colors.primary
    }
    val contentColor = when {
        !enabled -> colors.onSurfaceVariant
        else -> Color.White
    }

    HarmonySurface(
        onClick = if (enabled) onClick else null,
        shape = shape,
        color = background,
        border = if (enabled) null else BorderStroke(1.dp, colors.outlineVariant),
        elevation = if (enabled) HarmonyTokens.Elevation.Card else HarmonyTokens.Elevation.None,
        interactionSource = interactionSource,
        modifier = modifier
            .height(HarmonyTokens.Size.Control)
            .scale(scale),
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (isGradient && enabled) {
                        Modifier.background(colors.brandGradient(), shape)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = HarmonyTokens.Spacing.XL),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(HarmonyTokens.Spacing.SM))
                }
                BasicText(
                    text = text,
                    style = HarmonyTheme.typography.labelLarge.copy(color = contentColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Secondary action: a quiet glass pill with a traced edge. */
@Composable
fun HarmonyOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = HarmonyTheme.shapes.full,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        onClick = if (enabled) onClick else null,
        shape = shape,
        color = colors.glassFill,
        border = BorderStroke(
            1.dp,
            if (enabled) colors.glassStroke else colors.outlineVariant,
        ),
        elevation = HarmonyTokens.Elevation.None,
        modifier = modifier.height(HarmonyTokens.Size.Control),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = HarmonyTokens.Spacing.XL),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(HarmonyTokens.Spacing.SM))
            }
            BasicText(
                text = text,
                style = HarmonyTheme.typography.labelLarge.copy(
                    color = if (enabled) colors.primary else colors.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Glass card: the workhorse surface for article cards, settings groups and
 * hero panes. A traced bright edge plus a tinted shadow lifts it off the
 * ambient backdrop without a heavy drop shadow.
 */
@Composable
fun HarmonyCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = HarmonyTheme.shapes.medium,
    content: @Composable () -> Unit,
) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        onClick = onClick,
        shape = shape,
        color = colors.glassFill,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.glassStroke),
        elevation = HarmonyTokens.Elevation.Card,
        modifier = modifier,
    ) {
        content()
    }
}

/**
 * Pill chip. Unselected chips are quiet glass; the selected chip carries the
 * brand gradient tint with a bright primary edge.
 */
@Composable
fun HarmonyChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        onClick = onClick,
        shape = HarmonyTheme.shapes.full,
        color = if (selected) colors.primaryContainer else colors.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (selected) colors.primary.copy(alpha = 0.55f) else colors.glassStroke,
        ),
        elevation = HarmonyTokens.Elevation.None,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = HarmonyTokens.Spacing.LG,
                vertical = 7.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = label,
                style = HarmonyTheme.typography.labelMedium.copy(
                    color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
    }
}

/** Full-width glass panel used for grouped settings rows. */
@Composable
fun HarmonyPanel(
    modifier: Modifier = Modifier,
    shape: Shape = HarmonyTheme.shapes.medium,
    content: @Composable () -> Unit,
) {
    val colors = HarmonyTheme.colors
    HarmonySurface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = colors.glassFill,
        border = BorderStroke(1.dp, colors.glassStroke),
        elevation = HarmonyTokens.Elevation.Card,
    ) {
        content()
    }
}
