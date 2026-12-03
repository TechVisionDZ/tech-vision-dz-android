package com.techvisiondz.app.core.ui.fluent2

import androidx.compose.ui.unit.dp

/**
 * Microsoft Fluent 2 design tokens adapted for Tech Vision DZ Android.
 *
 * Values follow the Fluent 2 spec:
 *  - corner radius ramp 4 / 8 / 12 / 16 px (not the 16-24 px Material ramp)
 *  - shadow ramp (shadow2 … shadow16) expressed as Compose elevation
 *  - 4 px spacing grid
 *  - motion durations from the Fluent curve (fast 150 ms, normal 250 ms, slow 350 ms)
 */
object FluentTokens {
    object Spacing {
        val XXS = 2.dp
        val XS = 4.dp
        val SM = 8.dp
        val MD = 12.dp
        val LG = 16.dp
        val XL = 24.dp
        val XXL = 32.dp
        val XXXL = 48.dp
    }

    object Radii {
        /** Fluent "small" control radius (buttons, inputs, chips). */
        val Sm = 4.dp

        /** Fluent "medium" radius (list rows, cards). */
        val Md = 8.dp

        /** Fluent "large" radius (dialogs, drawers, sheets). */
        val Lg = 12.dp

        /** Fluent "extra large" radius (flyouts, hero surfaces). */
        val Xl = 16.dp

        val Full = 50.dp
    }

    object Elevation {
        val None = 0.dp
        val Subtle = 1.dp
        val Card = 2.dp
        val Popover = 8.dp
        val Modal = 16.dp
    }

    object Motion {
        const val Fast = 150
        const val Normal = 250
        const val Slow = 350
        const val SpinnerPeriod = 1100
    }

    object Size {
        /** Fluent control height (32 dp medium). */
        val Control = 32.dp

        /** Fluent touch target / icon button box. */
        val TouchTarget = 40.dp

        /** Fluent top navigation height. */
        val TopBar = 48.dp
    }
}
