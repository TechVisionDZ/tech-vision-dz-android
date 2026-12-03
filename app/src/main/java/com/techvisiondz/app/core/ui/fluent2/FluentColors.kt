package com.techvisiondz.app.core.ui.fluent2

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Fluent 2 color scheme for Tech Vision DZ.
 *
 * The neutral ramp (background / layer / stroke), the accent ramp and the
 * semantic ramps (danger, success) follow the Fluent 2 palette; the brand
 * teal and violet survive as the secondary / tertiary accents so the app keeps
 * its identity inside the Fluent language.
 */
data class FluentColorScheme(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val isDark: Boolean,
) {
    /**
     * Subtle tint used for the pressed / hovered / focused state of a Fluent
     * control. In Fluent this is a translucent layer drawn over the control
     * fill rather than a different solid color.
     */
    fun interaction(stateAlpha: Float): Color =
        if (isDark) Color.White.copy(alpha = stateAlpha) else Color.Black.copy(alpha = stateAlpha * 0.55f)

    /** Brand "wave" — accent → teal — used by primary CTAs and the brand mark accent. */
    fun brandGradient(): Brush = Brush.linearGradient(colors = listOf(primary, secondary))
}

val FluentLightColorScheme = FluentColorScheme(
    primary = Color(0xFF0F6CBD),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEBF3FC),
    onPrimaryContainer = Color(0xFF0B3B66),
    secondary = Color(0xFF0B7A6D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDFF6F1),
    onSecondaryContainer = Color(0xFF04261F),
    tertiary = Color(0xFF6B4FC4),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF0EBFC),
    onTertiaryContainer = Color(0xFF221344),
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF242424),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF242424),
    surfaceVariant = Color(0xFFFAFAFA),
    onSurfaceVariant = Color(0xFF616161),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF0F0F0),
    surfaceContainerHighest = Color(0xFFE8E8E8),
    outline = Color(0xFFD1D1D1),
    outlineVariant = Color(0xFFE0E0E0),
    error = Color(0xFFC50F1F),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDE7E9),
    onErrorContainer = Color(0xFF3B0509),
    isDark = false,
)

val FluentDarkColorScheme = FluentColorScheme(
    primary = Color(0xFF2899F5),
    onPrimary = Color(0xFF06182B),
    primaryContainer = Color(0xFF0E2B45),
    onPrimaryContainer = Color(0xFFCDE6FA),
    secondary = Color(0xFF3DDAB4),
    onSecondary = Color(0xFF042620),
    secondaryContainer = Color(0xFF0B3A32),
    onSecondaryContainer = Color(0xFFB6F2E3),
    tertiary = Color(0xFFB69CF7),
    onTertiary = Color(0xFF211044),
    tertiaryContainer = Color(0xFF35276B),
    onTertiaryContainer = Color(0xFFE7DEFF),
    background = Color(0xFF1F1F1F),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF292929),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF232323),
    onSurfaceVariant = Color(0xFFADADAD),
    surfaceContainerLowest = Color(0xFF141414),
    surfaceContainerLow = Color(0xFF232323),
    surfaceContainer = Color(0xFF292929),
    surfaceContainerHigh = Color(0xFF333333),
    surfaceContainerHighest = Color(0xFF3D3D3D),
    outline = Color(0xFF525252),
    outlineVariant = Color(0xFF3D3D3D),
    error = Color(0xFFF1707B),
    onError = Color(0xFF3B0509),
    errorContainer = Color(0xFF5A161C),
    onErrorContainer = Color(0xFFFFD9DD),
    isDark = true,
)
