package com.techvisiondz.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme

/**
 * Root theme of the application.
 *
 * The app ships a single visual identity — the TECH VISION DZ "Aurora Glass"
 * language (blue glass, ambient light and soft rounded surfaces) — with a
 * carefully designed light and dark appearance. The neutral ramp, typography
 * and geometry stay identical in both appearances; only the palette changes.
 *
 * Dynamic color stays OFF so the TECH VISION DZ identity is identical on every
 * device.
 */
@Composable
fun TechVisionDzTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    HarmonyTheme(
        darkTheme = darkTheme,
        content = content,
    )
}
