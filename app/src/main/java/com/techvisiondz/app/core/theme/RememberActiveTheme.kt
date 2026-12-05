package com.techvisiondz.app.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.delay

/**
 * Resolves the theme that should be rendered right now and keeps it current.
 *
 * The value is recomputed whenever the app returns to the foreground and at the
 * next local midnight while it is visible, so an automatic theme switches
 * without an app restart and without any background polling.
 */
@Composable
fun rememberActiveSeasonalTheme(
    automaticEnabled: Boolean,
    selectedTheme: ThemeId?,
): ThemeId {
    val lifecycleOwner = LocalLifecycleOwner.current
    var today by remember { mutableStateOf(LocalDate.now()) }

    androidx.compose.runtime.LaunchedEffect(lifecycleOwner, automaticEnabled) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                today = LocalDate.now()
                if (!automaticEnabled) return@repeatOnLifecycle
                val zone = ZoneId.systemDefault()
                val nextMidnight = today.plusDays(1).atStartOfDay(zone).toInstant()
                val waitMillis = Duration.between(Instant.now(), nextMidnight)
                    .toMillis()
                    .coerceAtLeast(MIN_TICK_MILLIS)
                delay(waitMillis)
            }
        }
    }

    return ThemeActivation.resolve(
        automaticEnabled = automaticEnabled,
        selectedTheme = selectedTheme,
        date = today,
    )
}

private const val MIN_TICK_MILLIS = 1_000L
