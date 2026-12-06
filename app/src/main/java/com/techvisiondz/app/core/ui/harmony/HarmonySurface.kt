package com.techvisiondz.app.core.ui.harmony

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The base glass pane of the Aurora Glass language.
 *
 * A pane is a translucent filled layer with a soft, brand-tinted shadow, a
 * bright top-edge highlight and (optionally) a hairline that traces its edge.
 * Interaction is expressed as a light bloom on press/hover plus a focus ring —
 * there is no ripple.
 */
@Composable
fun HarmonySurface(
    modifier: Modifier = Modifier,
    shape: Shape = HarmonyTheme.shapes.medium,
    color: Color = HarmonyTheme.colors.glassFill,
    contentColor: Color = HarmonyTheme.colors.onSurface,
    border: BorderStroke? = null,
    elevation: Dp = HarmonyTokens.Elevation.Card,
    onClick: (() -> Unit)? = null,
    selected: Boolean? = null,
    role: Role = Role.Button,
    /** Draws the top-edge glass sheen. Disable on flat chrome. */
    sheen: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit,
) {
    val colors = HarmonyTheme.colors
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val overlayAlpha by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.12f
            isHovered -> 0.07f
            else -> 0f
        },
        animationSpec = tween(HarmonyTokens.Motion.Fast),
        label = "HarmonySurfaceSheen",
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
        Modifier.border(width = 2.dp, color = colors.primary, shape = shape)
    } else {
        Modifier
    }

    val borderModifier = border?.let {
        Modifier.border(it.width, it.brush, shape)
    } ?: Modifier

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = colors.glowPrimary,
                spotColor = colors.glowSecondary,
            )
            .clip(shape)
            .background(color, shape)
            .then(
                if (sheen) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.glassHighlight.copy(alpha = colors.glassHighlight.alpha * 0.55f),
                                Color.Transparent,
                            ),
                        ),
                        shape,
                    )
                } else {
                    Modifier
                },
            )
            .then(borderModifier)
            .then(clickModifier)
            .then(focusRing),
        propagateMinConstraints = true,
    ) {
        if (overlayAlpha > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(colors.interaction(overlayAlpha), shape),
            )
        }
        content()
    }
}

/** Hairline separator tuned for translucent surfaces. */
@Composable
fun HarmonyDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color = HarmonyTheme.colors.outlineVariant,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(color),
    )
}

/**
 * The ambient page backdrop: a deep blue vertical gradient carrying two
 * out-of-focus light orbs (primary and secondary glow) that give the glass
 * layers something to refract. The orbs are blurred with the platform blur
 * effect, so the whole backdrop costs two draw calls and no per-frame work.
 */
@Composable
fun HarmonyAmbientBackground(modifier: Modifier = Modifier) {
    val colors = HarmonyTheme.colors
    Box(
        modifier = modifier.background(colors.ambientGradient()),
    ) {
        Box(
            modifier = Modifier
                .size(320.dp)
                .offset(x = (-96).dp, y = (-110).dp)
                .clip(CircleShape)
                .background(colors.glowPrimary)
                .blur(96.dp),
        )
        Box(
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomEnd)
                .size(280.dp)
                .offset(x = 90.dp, y = 80.dp)
                .clip(CircleShape)
                .background(colors.glowSecondary)
                .blur(110.dp),
        )
        Box(
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.CenterStart)
                .size(220.dp)
                .offset(x = (-140).dp, y = 60.dp)
                .clip(CircleShape)
                .background(colors.tertiary.copy(alpha = 0.18f))
                .blur(120.dp),
        )
    }
}
