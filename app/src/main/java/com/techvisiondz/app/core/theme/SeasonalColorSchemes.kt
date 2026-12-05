package com.techvisiondz.app.core.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.techvisiondz.app.core.ui.fluent2.FluentColorScheme
import com.techvisiondz.app.core.ui.fluent2.FluentDarkColorScheme
import com.techvisiondz.app.core.ui.fluent2.FluentLightColorScheme

/**
 * Derives the active Fluent colour scheme for a seasonal/event theme.
 *
 * The neutral Fluent ramp, typography and component geometry are preserved;
 * only the accent ramps and a very subtle surface tint are themed. That keeps
 * text contrast, RTL layout, accessibility and the existing visual identity
 * intact while making the change visible across buttons, chips, headers,
 * highlighted surfaces and decorative accents.
 *
 * Light and dark are independent palettes, so a dark appearance never inherits
 * a light theme's saturation.
 */
object SeasonalColorSchemes {

    fun schemeFor(themeId: ThemeId, dark: Boolean): FluentColorScheme {
        val base = if (dark) FluentDarkColorScheme else FluentLightColorScheme
        val accents = accentsFor(themeId) ?: return base
        return applyAccents(base, accents, dark)
    }

    private fun applyAccents(
        base: FluentColorScheme,
        accents: ThemeAccents,
        dark: Boolean,
    ): FluentColorScheme {
        val primary = if (dark) accents.darkPrimary else accents.lightPrimary
        val secondary = if (dark) accents.darkSecondary else accents.lightSecondary
        val tertiary = if (dark) accents.darkTertiary else accents.lightTertiary

        val containerMix = if (dark) 0.34f else 0.20f
        val surfaceMix = if (dark) 0.055f else 0.018f
        val surfaceStrongMix = if (dark) 0.085f else 0.035f

        return base.copy(
            primary = primary,
            primaryContainer = lerp(base.primaryContainer, primary, containerMix),
            secondary = secondary,
            secondaryContainer = lerp(base.secondaryContainer, secondary, containerMix),
            tertiary = tertiary,
            tertiaryContainer = lerp(base.tertiaryContainer, tertiary, containerMix),
            background = lerp(base.background, primary, surfaceMix),
            surface = lerp(base.surface, primary, surfaceMix * 0.7f),
            surfaceVariant = lerp(base.surfaceVariant, primary, surfaceMix * 0.8f),
            surfaceContainerLowest = lerp(base.surfaceContainerLowest, primary, surfaceMix * 0.5f),
            surfaceContainerLow = lerp(base.surfaceContainerLow, primary, surfaceMix),
            surfaceContainer = lerp(base.surfaceContainer, primary, surfaceMix * 1.1f),
            surfaceContainerHigh = lerp(base.surfaceContainerHigh, primary, surfaceStrongMix),
            surfaceContainerHighest = lerp(base.surfaceContainerHighest, primary, surfaceStrongMix * 1.15f),
            outline = lerp(base.outline, primary, if (dark) 0.14f else 0.07f),
            outlineVariant = lerp(base.outlineVariant, primary, if (dark) 0.16f else 0.08f),
        )
    }

    fun accentsFor(themeId: ThemeId): ThemeAccents? = when (themeId) {
        ThemeId.DEFAULT -> null
        ThemeId.YENNAYER -> ThemeAccents(
            lightPrimary = Color(0xFF2F7D4A),
            darkPrimary = Color(0xFF6BD69C),
            lightSecondary = Color(0xFFB8860B),
            darkSecondary = Color(0xFFF0C75E),
            lightTertiary = Color(0xFF2F5D9E),
            darkTertiary = Color(0xFF8FB8F0),
        )
        ThemeId.INDEPENDENCE_DAY -> ThemeAccents(
            lightPrimary = Color(0xFF0F7A3D),
            darkPrimary = Color(0xFF55D68C),
            lightSecondary = Color(0xFFC8102E),
            darkSecondary = Color(0xFFFF7A8A),
            lightTertiary = Color(0xFFB8860B),
            darkTertiary = Color(0xFFF0C75E),
        )
        ThemeId.REVOLUTION_DAY -> ThemeAccents(
            lightPrimary = Color(0xFFB5122B),
            darkPrimary = Color(0xFFFF6B7D),
            lightSecondary = Color(0xFF0B6B3A),
            darkSecondary = Color(0xFF56D394),
            lightTertiary = Color(0xFFB8860B),
            darkTertiary = Color(0xFFF0C75E),
        )
        ThemeId.MARTYRS_DAY -> ThemeAccents(
            lightPrimary = Color(0xFF3B5C8A),
            darkPrimary = Color(0xFF9CC2F5),
            lightSecondary = Color(0xFFB5122B),
            darkSecondary = Color(0xFFFF7A8A),
            lightTertiary = Color(0xFF6B7280),
            darkTertiary = Color(0xFFC7D0DC),
        )
        ThemeId.RAMADAN -> ThemeAccents(
            lightPrimary = Color(0xFF3B3F8F),
            darkPrimary = Color(0xFFAEB4F8),
            lightSecondary = Color(0xFFA87400),
            darkSecondary = Color(0xFFF0C75E),
            lightTertiary = Color(0xFF0F766E),
            darkTertiary = Color(0xFF5EEAD4),
        )
        ThemeId.EID_AL_FITR -> ThemeAccents(
            lightPrimary = Color(0xFF0B7A5A),
            darkPrimary = Color(0xFF5FE0B8),
            lightSecondary = Color(0xFFA87400),
            darkSecondary = Color(0xFFF0C75E),
            lightTertiary = Color(0xFF2F6FB0),
            darkTertiary = Color(0xFF8FC7F5),
        )
        ThemeId.EID_AL_ADHA -> ThemeAccents(
            lightPrimary = Color(0xFF0F5E5A),
            darkPrimary = Color(0xFF61D3CB),
            lightSecondary = Color(0xFF9A5B00),
            darkSecondary = Color(0xFFE7B96F),
            lightTertiary = Color(0xFF6B4FC4),
            darkTertiary = Color(0xFFC4B0FF),
        )
        ThemeId.NEW_YEAR -> ThemeAccents(
            lightPrimary = Color(0xFF1E3A8A),
            darkPrimary = Color(0xFFA9C3FF),
            lightSecondary = Color(0xFFA87400),
            darkSecondary = Color(0xFFF0C75E),
            lightTertiary = Color(0xFF7C3AED),
            darkTertiary = Color(0xFFC4B0FF),
        )
        ThemeId.CHRISTMAS -> ThemeAccents(
            lightPrimary = Color(0xFF146C43),
            darkPrimary = Color(0xFF67DDA6),
            lightSecondary = Color(0xFFB91C1C),
            darkSecondary = Color(0xFFFF8A8A),
            lightTertiary = Color(0xFFA87400),
            darkTertiary = Color(0xFFF0C75E),
        )
        ThemeId.VALENTINES_DAY -> ThemeAccents(
            lightPrimary = Color(0xFFC2185B),
            darkPrimary = Color(0xFFFF97B9),
            lightSecondary = Color(0xFFDB2777),
            darkSecondary = Color(0xFFFFB0CF),
            lightTertiary = Color(0xFF7E22CE),
            darkTertiary = Color(0xFFD4B6FF),
        )
        ThemeId.WOMENS_DAY -> ThemeAccents(
            lightPrimary = Color(0xFF7C3AED),
            darkPrimary = Color(0xFFC9B0FF),
            lightSecondary = Color(0xFFDB2777),
            darkSecondary = Color(0xFFFFB0CF),
            lightTertiary = Color(0xFF0F766E),
            darkTertiary = Color(0xFF5EEAD4),
        )
        ThemeId.EARTH_DAY -> ThemeAccents(
            lightPrimary = Color(0xFF2E7D32),
            darkPrimary = Color(0xFF86DB90),
            lightSecondary = Color(0xFF1565C0),
            darkSecondary = Color(0xFF8FC7F5),
            lightTertiary = Color(0xFF9A5B00),
            darkTertiary = Color(0xFFE7B96F),
        )
        ThemeId.WORLD_TELECOM_DAY -> ThemeAccents(
            lightPrimary = Color(0xFF0369A1),
            darkPrimary = Color(0xFF74DBFA),
            lightSecondary = Color(0xFF2563EB),
            darkSecondary = Color(0xFFA9C3FF),
            lightTertiary = Color(0xFF0F766E),
            darkTertiary = Color(0xFF5EEAD4),
        )
        ThemeId.COMPUTER_LITERACY_DAY -> ThemeAccents(
            lightPrimary = Color(0xFF4338CA),
            darkPrimary = Color(0xFFB5C0FF),
            lightSecondary = Color(0xFF0891B2),
            darkSecondary = Color(0xFF74DBFA),
            lightTertiary = Color(0xFFA87400),
            darkTertiary = Color(0xFFF0C75E),
        )
        ThemeId.SPRING -> ThemeAccents(
            lightPrimary = Color(0xFF3F8F4F),
            darkPrimary = Color(0xFF8FE4A5),
            lightSecondary = Color(0xFFD95C8A),
            darkSecondary = Color(0xFFFFB0CF),
            lightTertiary = Color(0xFFB8860B),
            darkTertiary = Color(0xFFF0C75E),
        )
        ThemeId.SUMMER -> ThemeAccents(
            lightPrimary = Color(0xFF0277BD),
            darkPrimary = Color(0xFF7DDCFF),
            lightSecondary = Color(0xFFE85D3D),
            darkSecondary = Color(0xFFFFAD97),
            lightTertiary = Color(0xFFB8860B),
            darkTertiary = Color(0xFFF0C75E),
        )
        ThemeId.AUTUMN -> ThemeAccents(
            lightPrimary = Color(0xFFB45309),
            darkPrimary = Color(0xFFF7BE72),
            lightSecondary = Color(0xFF9A3412),
            darkSecondary = Color(0xFFF49A75),
            lightTertiary = Color(0xFF4D7C0F),
            darkTertiary = Color(0xFFB8E986),
        )
        ThemeId.WINTER -> ThemeAccents(
            lightPrimary = Color(0xFF2F6FA8),
            darkPrimary = Color(0xFF9BCFF8),
            lightSecondary = Color(0xFF475569),
            darkSecondary = Color(0xFFC7D0DC),
            lightTertiary = Color(0xFF6D5BD0),
            darkTertiary = Color(0xFFC4B0FF),
        )
    }
}
