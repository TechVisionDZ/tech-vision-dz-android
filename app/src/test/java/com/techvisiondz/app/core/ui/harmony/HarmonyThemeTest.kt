package com.techvisiondz.app.core.ui.harmony

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HarmonyThemeTest {

    @Test
    fun `light color scheme is bright with a deep blue ink`() {
        assert(!HarmonyLightColorScheme.isDark)
        assertEquals(HarmonyLightColorScheme.background, Color(0xFFEFF4FD))
        assertEquals(HarmonyLightColorScheme.primary, Color(0xFF0A59F7))
    }

    @Test
    fun `dark color scheme is deep navy with a light ink`() {
        assertTrue(HarmonyDarkColorScheme.isDark)
        assertEquals(HarmonyDarkColorScheme.background, Color(0xFF050A16))
    }

    @Test
    fun `glass surfaces stay translucent so the ambient light shows through`() {
        assertTrue(HarmonyLightColorScheme.glassFill.alpha < 1f)
        assertTrue(HarmonyDarkColorScheme.glassFill.alpha < 1f)
        assertTrue(HarmonyDarkColorScheme.glassFill.alpha < HarmonyLightColorScheme.glassFill.alpha)
    }

    @Test
    fun `design tokens keep the soft geometry and calm motion`() {
        assertEquals(14.dp, HarmonyTokens.Radii.Sm)
        assertEquals(22.dp, HarmonyTokens.Radii.Md)
        assertEquals(36.dp, HarmonyTokens.Radii.Xl)
        assertEquals(50.dp, HarmonyTokens.Size.Control)
        assertEquals(28.dp, HarmonyTokens.Elevation.Modal)
    }
}
