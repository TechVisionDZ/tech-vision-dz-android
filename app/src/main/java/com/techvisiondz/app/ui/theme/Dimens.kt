package com.techvisiondz.app.ui.theme

import com.techvisiondz.app.core.ui.fluent2.FluentTokens

/**
 * TECH VISION DZ spacing + elevation aliases.
 *
 * Both scales resolve to the Fluent 2 tokens (4 px spacing grid, shadow ramp),
 * so screens that still read the brand names draw exactly the Fluent values.
 */
object TechVisionSpacing {
    val Xs = FluentTokens.Spacing.XS
    val Sm = FluentTokens.Spacing.SM
    val Md = FluentTokens.Spacing.MD
    val Lg = FluentTokens.Spacing.LG
    val Xl = FluentTokens.Spacing.XL
    val Xxl = FluentTokens.Spacing.XXL
    val Section = FluentTokens.Spacing.XXXL
}

object TechVisionElevation {
    val None = FluentTokens.Elevation.None
    val Flat = FluentTokens.Elevation.Subtle
    val Card = FluentTokens.Elevation.Card
    val Floating = FluentTokens.Elevation.Popover
}
