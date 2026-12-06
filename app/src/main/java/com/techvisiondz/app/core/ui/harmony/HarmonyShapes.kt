package com.techvisiondz.app.core.ui.harmony

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Soft, continuous corner language used by every glass surface. */
data class HarmonyShapes(
    val small: Shape = RoundedCornerShape(HarmonyTokens.Radii.Sm),
    val medium: Shape = RoundedCornerShape(HarmonyTokens.Radii.Md),
    val large: Shape = RoundedCornerShape(HarmonyTokens.Radii.Lg),
    val extraLarge: Shape = RoundedCornerShape(HarmonyTokens.Radii.Xl),
    val full: Shape = RoundedCornerShape(HarmonyTokens.Radii.Full),
)
