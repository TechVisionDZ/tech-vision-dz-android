package com.techvisiondz.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.techvisiondz.app.core.navigation.AppNavHost
import com.techvisiondz.app.core.navigation.DeepLinkTarget
import com.techvisiondz.app.core.notification.NotificationPermissionPrompt
import com.techvisiondz.app.core.settings.ThemeMode
import com.techvisiondz.app.core.theme.rememberActiveSeasonalTheme
import com.techvisiondz.app.core.ui.ProvideAppLanguage
import com.techvisiondz.app.feature.settings.SettingsViewModel
import com.techvisiondz.app.feature.update.MandatoryUpdateScreen
import com.techvisiondz.app.feature.update.UpdateStage
import com.techvisiondz.app.feature.update.UpdateStartupGate
import com.techvisiondz.app.feature.update.UpdateStartupScreen
import com.techvisiondz.app.feature.update.UpdateViewModel
import com.techvisiondz.app.ui.theme.TechVisionDzTheme

/**
 * Root composable of the app.
 *
 * Derives the entire app's theme and UI language from the persisted
 * [SettingsViewModel] choices so the user always sees their preference from
 * the first frame of a restart. Selecting a theme or a language inside
 * Settings takes effect immediately: [ThemeMode] switches the dark/light
 * scheme without recreating the activity, and [ProvideAppLanguage] overrides
 * the string-resource locale + layout direction in place so the back stack,
 * the navigation graph and all live ViewModels (auth session, in-progress
 * updates) are preserved.
 *
 * Update flow: a shared [UpdateViewModel] runs one startup check (throttled by
 * the repository) and is passed to the navigation graph. When the validated
 * release policy marks the installed version mandatory, the whole graph is
 * replaced by [MandatoryUpdateScreen]; there is no dismiss/back path. A network
 * failure alone never activates the gate (see `UpdateRepository`).
 */
@Composable
fun TechVisionDzApp(
    settingsViewModel: SettingsViewModel? = null,
    updateViewModel: UpdateViewModel? = null,
    deepLinkTarget: DeepLinkTarget? = null,
) {
    val effectiveSettingsViewModel =
        settingsViewModel ?: viewModel(factory = SettingsViewModel.Factory)
    val effectiveUpdateViewModel =
        updateViewModel ?: viewModel(factory = UpdateViewModel.Factory)
    val settingsState by effectiveSettingsViewModel.uiState.collectAsState()
    val updateState by effectiveUpdateViewModel.uiState.collectAsState()
    val activeSeasonalTheme = rememberActiveSeasonalTheme(
        automaticEnabled = settingsState.automaticThemeEnabled,
        selectedTheme = settingsState.selectedSeasonalTheme,
    )

    // Startup check: the repository itself throttles automatic checks to six
    // hours and falls back to the verified cache, so this is one cheap call.
    LaunchedEffect(Unit) {
        effectiveUpdateViewModel.checkForUpdates(force = false)
    }

    // After returning from the system installer/settings, re-read the actually
    // installed package and refresh the permission probe. No success is ever
    // claimed before this verification.
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentUpdateViewModel by rememberUpdatedState(effectiveUpdateViewModel)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentUpdateViewModel.onReturnedFromInstaller()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val startupGate = remember(
        updateState.startupGate,
        updateState.isMandatory,
        updateState.stage,
        updateState.release,
    ) {
        updateState.startupGate
    }
    val mandatoryGate = remember(
        updateState.isMandatory,
        updateState.stage,
        updateState.release,
    ) {
        updateState.isMandatory &&
            updateState.release != null &&
            updateState.stage != UpdateStage.UP_TO_DATE
    }

    ProvideAppLanguage(language = settingsState.language) {
        TechVisionDzTheme(
            darkTheme = when (settingsState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            },
            seasonalTheme = activeSeasonalTheme,
        ) {
            when (startupGate) {
                UpdateStartupGate.CHECKING -> UpdateStartupScreen()
                UpdateStartupGate.BLOCKING -> MandatoryUpdateScreen(viewModel = effectiveUpdateViewModel)
                UpdateStartupGate.RELEASED -> {
                    if (mandatoryGate) {
                        MandatoryUpdateScreen(viewModel = effectiveUpdateViewModel)
                    } else {
                        AppNavHost(
                            settingsViewModel = effectiveSettingsViewModel,
                            updateViewModel = effectiveUpdateViewModel,
                            deepLinkTarget = deepLinkTarget,
                        )
                    }
                }
            }
            NotificationPermissionPrompt()
        }
    }
}
