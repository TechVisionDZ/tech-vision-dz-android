package com.techvisiondz.app.core.ui.harmony

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalHarmonyColors = staticCompositionLocalOf { HarmonyDarkColorScheme }
val LocalHarmonyTypography = staticCompositionLocalOf { HarmonyTypography() }
val LocalHarmonyShapes = staticCompositionLocalOf { HarmonyShapes() }
val LocalHarmonySpacing = staticCompositionLocalOf { HarmonyTokens.Spacing }
val LocalHarmonyElevation = staticCompositionLocalOf { HarmonyTokens.Elevation }

/** Access point for the active TECH VISION DZ design tokens. */
object HarmonyTheme {
    val colors: HarmonyColorScheme
        @Composable
        get() = LocalHarmonyColors.current

    val typography: HarmonyTypography
        @Composable
        get() = LocalHarmonyTypography.current

    val shapes: HarmonyShapes
        @Composable
        get() = LocalHarmonyShapes.current

    val spacing: HarmonyTokens.Spacing
        @Composable
        get() = LocalHarmonySpacing.current

    val elevation: HarmonyTokens.Elevation
        @Composable
        get() = LocalHarmonyElevation.current
}

/**
 * Root design provider.
 *
 * The app ships exactly one visual identity: the TECH VISION DZ Aurora Glass
 * language. Only the light/dark appearance varies, following the user's
 * preference; dynamic color is never used so the brand looks identical on
 * every device.
 */
@Composable
fun HarmonyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorScheme: HarmonyColorScheme = if (darkTheme) HarmonyDarkColorScheme else HarmonyLightColorScheme,
    typography: HarmonyTypography = HarmonyTypography(),
    shapes: HarmonyShapes = HarmonyShapes(),
    spacing: HarmonyTokens.Spacing = HarmonyTokens.Spacing,
    elevation: HarmonyTokens.Elevation = HarmonyTokens.Elevation,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalHarmonyColors provides colorScheme,
        LocalHarmonyTypography provides typography,
        LocalHarmonyShapes provides shapes,
        LocalHarmonySpacing provides spacing,
        LocalHarmonyElevation provides elevation,
        content = content,
    )
}
