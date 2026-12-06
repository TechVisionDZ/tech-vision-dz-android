package com.techvisiondz.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.techvisiondz.app.core.navigation.AppNavHost
import com.techvisiondz.app.core.navigation.DeepLinkTarget
import com.techvisiondz.app.core.notification.NotificationPermissionPrompt
import com.techvisiondz.app.core.settings.ThemeMode
import com.techvisiondz.app.core.ui.ProvideAppLanguage
import com.techvisiondz.app.feature.settings.SettingsViewModel
import com.techvisiondz.app.ui.theme.TechVisionDzTheme

/**
 * Root composable of the app.
 *
 * Derives the entire app's appearance and UI language from the persisted
 * [SettingsViewModel] choices so the user always sees their preference from
 * the first frame of a restart. Selecting a language inside Settings takes
 * effect immediately: [ProvideAppLanguage] overrides the string-resource
 * locale + layout direction in place so the back stack, the navigation graph
 * and all live ViewModels (auth session, in-progress reads) are preserved.
 */
@Composable
fun TechVisionDzApp(
    settingsViewModel: SettingsViewModel? = null,
    deepLinkTarget: DeepLinkTarget? = null,
) {
    val effectiveSettingsViewModel =
        settingsViewModel ?: viewModel(factory = SettingsViewModel.Factory)
    val settingsState by effectiveSettingsViewModel.uiState.collectAsState()

    ProvideAppLanguage(language = settingsState.language) {
        TechVisionDzTheme(
            darkTheme = when (settingsState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            },
        ) {
            AppNavHost(
                settingsViewModel = effectiveSettingsViewModel,
                deepLinkTarget = deepLinkTarget,
            )
            NotificationPermissionPrompt()
        }
    }
}
