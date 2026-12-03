package com.techvisiondz.app.core.ui.fluent2

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Independent Fluent 2 Shapes.
 */
data class FluentShapes(
    val small: Shape = RoundedCornerShape(FluentTokens.Radii.Sm),
    val medium: Shape = RoundedCornerShape(FluentTokens.Radii.Md),
    val large: Shape = RoundedCornerShape(FluentTokens.Radii.Lg),
    val extraLarge: Shape = RoundedCornerShape(FluentTokens.Radii.Xl),
    val full: Shape = RoundedCornerShape(FluentTokens.Radii.Full),
)
