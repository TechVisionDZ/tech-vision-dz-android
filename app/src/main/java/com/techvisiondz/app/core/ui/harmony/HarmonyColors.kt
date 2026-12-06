package com.techvisiondz.app.core.ui.harmony

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * TECH VISION DZ "Aurora Glass" color scheme.
 *
 * A deep, saturated blue core (HarmonyOS-inspired) carried on translucent
 * layered glass. Two lighting accents — an electric violet and an aqua — are
 * used only for gradients, glows and small highlights, never for body text.
 *
 * Every surface token is translucent so the ambient gradient behind the
 * content glows through the glass layers.
 */
data class HarmonyColorScheme(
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
    /** Main glass fill used by cards, sheets and controls. */
    val glassFill: Color,
    /** Secondary glass fill, used for the bottom of the vertical sheen. */
    val glassFillAlt: Color,
    /** Hairline that traces a glass edge. */
    val glassStroke: Color,
    /** Bright top-edge highlight of a glass pane. */
    val glassHighlight: Color,
    /** Primary glow color for shadows behind elevated glass. */
    val glowPrimary: Color,
    /** Secondary glow color for ambient light orbs. */
    val glowSecondary: Color,
    /** Ambient backdrop gradient (top → bottom). */
    val ambientTop: Color,
    val ambientMid: Color,
    val ambientBottom: Color,
    val isDark: Boolean,
) {
    /** Interaction overlay drawn on top of a glass control. */
    fun interaction(stateAlpha: Float): Color =
        if (isDark) Color.White.copy(alpha = stateAlpha) else Color.White.copy(alpha = stateAlpha * 1.1f)

    /** Brand "aurora" sweep — blue → violet → aqua. Used by primary CTAs and the logo accent. */
    fun brandGradient(): Brush = Brush.linearGradient(
        colors = listOf(primary, secondary, tertiary),
    )

    /** Glass pane fill: bright at the top edge, denser at the bottom. */
    fun glassGradient(): Brush = Brush.verticalGradient(
        colors = listOf(glassFillAlt, glassFill),
    )

    /** Ambient page backdrop. */
    fun ambientGradient(): Brush = Brush.verticalGradient(
        colors = listOf(ambientTop, ambientMid, ambientBottom),
    )
}

val HarmonyLightColorScheme = HarmonyColorScheme(
    primary = Color(0xFF0A59F7),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE9FF),
    onPrimaryContainer = Color(0xFF05245C),
    secondary = Color(0xFF6C5CE7),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAE6FF),
    onSecondaryContainer = Color(0xFF1B1147),
    tertiary = Color(0xFF00A99B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD8F7F3),
    onTertiaryContainer = Color(0xFF00302B),
    background = Color(0xFFEFF4FD),
    onBackground = Color(0xFF0A1A33),
    surface = Color(0xE6FFFFFF),
    onSurface = Color(0xFF0A1A33),
    surfaceVariant = Color(0xC7FFFFFF),
    onSurfaceVariant = Color(0xFF53668A),
    surfaceContainerLowest = Color(0xFFF9FBFF),
    surfaceContainerLow = Color(0xD9FFFFFF),
    surfaceContainer = Color(0xE6FFFFFF),
    surfaceContainerHigh = Color(0xF2FFFFFF),
    surfaceContainerHighest = Color(0xFAFFFFFF),
    outline = Color(0xFFB9CAE4),
    outlineVariant = Color(0xFFD7E2F3),
    error = Color(0xFFC21F35),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE1E5),
    onErrorContainer = Color(0xFF43000B),
    glassFill = Color(0xC7FFFFFF),
    glassFillAlt = Color(0xF0FFFFFF),
    glassStroke = Color(0xBFFFFFFF),
    glassHighlight = Color(0xE6FFFFFF),
    glowPrimary = Color(0x552C7BFF),
    glowSecondary = Color(0x336C5CE7),
    ambientTop = Color(0xFFE8F0FF),
    ambientMid = Color(0xFFEDF3FD),
    ambientBottom = Color(0xFFE4ECFA),
    isDark = false,
)

val HarmonyDarkColorScheme = HarmonyColorScheme(
    primary = Color(0xFF6EA8FF),
    onPrimary = Color(0xFF03122B),
    primaryContainer = Color(0xFF11315F),
    onPrimaryContainer = Color(0xFFD9E7FF),
    secondary = Color(0xFFB9A8FF),
    onSecondary = Color(0xFF170B3D),
    secondaryContainer = Color(0xFF2C2260),
    onSecondaryContainer = Color(0xFFE9E2FF),
    tertiary = Color(0xFF4FE3D3),
    onTertiary = Color(0xFF002722),
    tertiaryContainer = Color(0xFF0C4038),
    onTertiaryContainer = Color(0xFFC7FBF4),
    background = Color(0xFF050A16),
    onBackground = Color(0xFFF2F6FF),
    surface = Color(0x1FFFFFFF),
    onSurface = Color(0xFFF4F8FF),
    surfaceVariant = Color(0x18FFFFFF),
    onSurfaceVariant = Color(0xFFA6B7D4),
    surfaceContainerLowest = Color(0x0DFFFFFF),
    surfaceContainerLow = Color(0x14FFFFFF),
    surfaceContainer = Color(0x1FFFFFFF),
    surfaceContainerHigh = Color(0x28FFFFFF),
    surfaceContainerHighest = Color(0x33FFFFFF),
    outline = Color(0x4DFFFFFF),
    outlineVariant = Color(0x1FFFFFFF),
    error = Color(0xFFFF7F8F),
    onError = Color(0xFF3F0009),
    errorContainer = Color(0xFF4A1019),
    onErrorContainer = Color(0xFFFFDDE2),
    glassFill = Color(0x1FFFFFFF),
    glassFillAlt = Color(0x0DFFFFFF),
    glassStroke = Color(0x2EFFFFFF),
    glassHighlight = Color(0x40FFFFFF),
    glowPrimary = Color(0x663D8BFF),
    glowSecondary = Color(0x4D7A5CFF),
    ambientTop = Color(0xFF081022),
    ambientMid = Color(0xFF060B18),
    ambientBottom = Color(0xFF03060D),
    isDark = true,
)
