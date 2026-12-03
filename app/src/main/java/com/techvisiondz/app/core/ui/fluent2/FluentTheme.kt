package com.techvisiondz.app.core.ui.fluent2

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalFluentColors = staticCompositionLocalOf { FluentDarkColorScheme }
val LocalFluentTypography = staticCompositionLocalOf { FluentTypography() }
val LocalFluentShapes = staticCompositionLocalOf { FluentShapes() }
val LocalFluentSpacing = staticCompositionLocalOf { FluentTokens.Spacing }
val LocalFluentElevation = staticCompositionLocalOf { FluentTokens.Elevation }

object FluentTheme {
    val colors: FluentColorScheme
        @Composable
        get() = LocalFluentColors.current

    val typography: FluentTypography
        @Composable
        get() = LocalFluentTypography.current

    val shapes: FluentShapes
        @Composable
        get() = LocalFluentShapes.current

    val spacing: FluentTokens.Spacing
        @Composable
        get() = LocalFluentSpacing.current

    val elevation: FluentTokens.Elevation
        @Composable
        get() = LocalFluentElevation.current
}

@Composable
fun FluentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorScheme: FluentColorScheme = if (darkTheme) FluentDarkColorScheme else FluentLightColorScheme,
    typography: FluentTypography = FluentTypography(),
    shapes: FluentShapes = FluentShapes(),
    spacing: FluentTokens.Spacing = FluentTokens.Spacing,
    elevation: FluentTokens.Elevation = FluentTokens.Elevation,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalFluentColors provides colorScheme,
        LocalFluentTypography provides typography,
        LocalFluentShapes provides shapes,
        LocalFluentSpacing provides spacing,
        LocalFluentElevation provides elevation,
        content = content,
    )
}
