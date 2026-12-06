package com.techvisiondz.app.core.ui.harmony

import androidx.compose.ui.unit.dp

/**
 * TECH VISION DZ "Aurora Glass" design tokens.
 *
 *  - a generous corner ramp (14 / 22 / 28 / 36 px) so glass panes read as soft,
 *    continuous surfaces rather than rectangles;
 *  - an explicit shadow ramp tinted by the theme glow instead of neutral grey;
 *  - a 4 px spacing grid with airier section rhythm;
 *  - calm motion durations (180 / 280 / 400 ms) for gentle, HarmonyOS-like
 *    transitions.
 */
object HarmonyTokens {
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
        /** Control radius (chips, icon buttons, inputs). */
        val Sm = 14.dp

        /** Card / list-row radius. */
        val Md = 22.dp

        /** Large pane (dialogs, sheets, hero surfaces). */
        val Lg = 28.dp

        /** Extra large hero radius. */
        val Xl = 36.dp

        val Full = 100.dp
    }

    object Elevation {
        val None = 0.dp
        val Subtle = 2.dp
        val Card = 8.dp
        val Popover = 18.dp
        val Modal = 28.dp
    }

    object Motion {
        const val Fast = 180
        const val Normal = 280
        const val Slow = 400
        const val SpinnerPeriod = 1000
    }

    object Size {
        /** Primary control height (generous pill). */
        val Control = 50.dp

        /** Touch target / icon button box. */
        val TouchTarget = 44.dp

        /** Top navigation height. */
        val TopBar = 56.dp
    }
}
