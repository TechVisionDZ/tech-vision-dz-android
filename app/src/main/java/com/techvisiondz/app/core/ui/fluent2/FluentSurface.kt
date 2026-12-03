package com.techvisiondz.app.core.ui.fluent2

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The base Fluent 2 layer.
 *
 * Every Fluent control is drawn as a filled layer with an optional hairline
 * stroke. Interaction states are expressed the way Fluent 2 does it: a
 * translucent neutral overlay for hover / pressed and a 2 dp accent focus ring
 * when the control holds focus. Ripple is deliberately absent.
 */
@Composable
fun FluentSurface(
    modifier: Modifier = Modifier,
    shape: Shape = FluentTheme.shapes.medium,
    color: Color = FluentTheme.colors.surface,
    contentColor: Color = FluentTheme.colors.onSurface,
    border: BorderStroke? = null,
    elevation: Dp = FluentTokens.Elevation.None,
    onClick: (() -> Unit)? = null,
    selected: Boolean? = null,
    role: Role = Role.Button,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val overlayAlpha by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.10f
            isHovered -> 0.06f
            else -> 0f
        },
        animationSpec = tween(FluentTokens.Motion.Fast),
        label = "FluentSurfaceOverlay",
    )

    val clickModifier = when {
        onClick == null -> Modifier
        selected != null -> Modifier.selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = null,
            role = role,
            onClick = onClick,
        )
        else -> Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = role,
            onClick = onClick,
        )
    }

    val focusRing = if (isFocused && onClick != null) {
        Modifier.border(width = 2.dp, color = FluentTheme.colors.primary, shape = shape)
    } else {
        Modifier
    }

    val borderModifier = border?.let {
        Modifier.border(it.width, it.brush, shape)
    } ?: Modifier

    Box(
        modifier = modifier
            .shadow(elevation, shape, clip = false)
            .clip(shape)
            .background(color, shape)
            .then(borderModifier)
            .then(clickModifier)
            .then(focusRing),
        propagateMinConstraints = true,
    ) {
        if (overlayAlpha > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(FluentTheme.colors.interaction(overlayAlpha), shape),
            )
        }
        content()
    }
}

/** Fluent 2 divider: a hairline using the neutral stroke token. */
@Composable
fun FluentDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color = FluentTheme.colors.outlineVariant,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(color),
    )
}
