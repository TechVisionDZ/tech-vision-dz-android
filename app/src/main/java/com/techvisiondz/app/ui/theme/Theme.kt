package com.techvisiondz.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.techvisiondz.app.core.theme.SeasonalColorSchemes
import com.techvisiondz.app.core.theme.ThemeId
import com.techvisiondz.app.core.ui.fluent2.FluentTheme

/**
 * Root theme of the application.
 *
 * The app ships Microsoft Fluent 2 only: this wrapper selects the Fluent color
 * scheme for the requested appearance and the active seasonal/event theme, then
 * provides the Fluent token bundles (colors, type ramp, shapes, spacing,
 * elevation). There is no Material theme layer underneath.
 *
 * The neutral ramp, typography and geometry stay identical for every theme;
 * only accents and a subtle surface tint change (see [SeasonalColorSchemes]).
 * Dynamic color stays OFF so the TECH VISION DZ identity is identical on every
 * device.
 */
@Composable
fun TechVisionDzTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    seasonalTheme: ThemeId = ThemeId.DEFAULT,
    content: @Composable () -> Unit,
) {
    FluentTheme(
        darkTheme = darkTheme,
        colorScheme = SeasonalColorSchemes.schemeFor(seasonalTheme, darkTheme),
        content = content,
    )
}
