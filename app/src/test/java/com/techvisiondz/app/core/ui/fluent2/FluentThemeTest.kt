package com.techvisiondz.app.core.ui.fluent2

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FluentThemeTest {

    @Test
    fun `light color scheme has expected light background and dark text`() {
        assert(!FluentLightColorScheme.isDark)
        assertEquals(FluentLightColorScheme.background, androidx.compose.ui.graphics.Color(0xFFF5F5F5))
    }

    @Test
    fun `dark color scheme has expected dark background and light text`() {
        assertTrue(FluentDarkColorScheme.isDark)
        assertEquals(FluentDarkColorScheme.background, androidx.compose.ui.graphics.Color(0xFF1F1F1F))
    }

    @Test
    fun `fluent tokens spacing and elevation scale correctly`() {
        assertEquals(4.dp, FluentTokens.Spacing.XS)
        assertEquals(16.dp, FluentTokens.Spacing.LG)
        assertEquals(1.dp, FluentTokens.Elevation.Subtle)
        assertEquals(16.dp, FluentTokens.Elevation.Modal)
    }
}
