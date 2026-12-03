package com.techvisiondz.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.techvisiondz.app.core.ui.fluent2.FluentDarkColorScheme
import com.techvisiondz.app.core.ui.fluent2.FluentLightColorScheme
import com.techvisiondz.app.core.ui.fluent2.FluentTheme

/**
 * Root theme of the application.
 *
 * The app ships Microsoft Fluent 2 only: this wrapper simply selects the Fluent
 * color scheme for the requested appearance and provides the Fluent token
 * bundles (colors, type ramp, shapes, spacing, elevation). There is no Material
 * theme layer underneath.
 *
 * Dynamic color stays OFF so the TECH VISION DZ identity is identical on every
 * device.
 */
@Composable
fun TechVisionDzTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    FluentTheme(
        darkTheme = darkTheme,
        colorScheme = if (darkTheme) FluentDarkColorScheme else FluentLightColorScheme,
        content = content,
    )
}
