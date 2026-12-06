package com.techvisiondz.app.ui.theme

import com.techvisiondz.app.core.ui.harmony.HarmonyTokens

/**
 * TECH VISION DZ spacing + elevation aliases.
 *
 * Both scales resolve to the Harmony tokens (4 px spacing grid, shadow ramp),
 * so screens that still read the brand names draw exactly the Harmony values.
 */
object TechVisionSpacing {
    val Xs = HarmonyTokens.Spacing.XS
    val Sm = HarmonyTokens.Spacing.SM
    val Md = HarmonyTokens.Spacing.MD
    val Lg = HarmonyTokens.Spacing.LG
    val Xl = HarmonyTokens.Spacing.XL
    val Xxl = HarmonyTokens.Spacing.XXL
    val Section = HarmonyTokens.Spacing.XXXL
}

object TechVisionElevation {
    val None = HarmonyTokens.Elevation.None
    val Flat = HarmonyTokens.Elevation.Subtle
    val Card = HarmonyTokens.Elevation.Card
    val Floating = HarmonyTokens.Elevation.Popover
}
