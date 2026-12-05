package com.techvisiondz.app.core.settings

import com.techvisiondz.app.core.theme.ThemeId

/**
 * In-memory [SettingsPreferences] for deterministic androidTest renders and
 * navigation tests (no SharedPreferences file is touched).
 */
class FakeSettingsPreferences(
    private var theme: ThemeMode? = null,
    private var language: AppLanguage? = null,
) : SettingsPreferences {
    override fun themeMode(): ThemeMode = theme ?: ThemeMode.SYSTEM
    override fun setThemeMode(mode: ThemeMode) {
        theme = mode
    }

    override fun language(): AppLanguage? = language
    override fun setLanguage(language: AppLanguage) {
        this.language = language
    }

    override fun isAutomaticThemeEnabled(): Boolean = automaticThemeEnabled
    override fun setAutomaticThemeEnabled(enabled: Boolean) {
        automaticThemeEnabled = enabled
    }

    override fun selectedSeasonalTheme(): ThemeId? = selectedTheme
    override fun setSelectedSeasonalTheme(theme: ThemeId?) {
        selectedTheme = theme
    }

    override fun isNotificationsEnabled(): Boolean = true
    override fun setNotificationsEnabled(enabled: Boolean) {}

    override fun isNewsNotificationsEnabled(): Boolean = true
    override fun setNewsNotificationsEnabled(enabled: Boolean) {}

    override fun isAnnouncementsNotificationsEnabled(): Boolean = true
    override fun setAnnouncementsNotificationsEnabled(enabled: Boolean) {}

    override fun isAlertsNotificationsEnabled(): Boolean = true
    override fun setAlertsNotificationsEnabled(enabled: Boolean) {}

    override fun fcmToken(): String? = null
    override fun setFcmToken(token: String?) {}

    override fun hasRequestedNotificationPermission(): Boolean = hasRequestedPermission
    override fun setNotificationPermissionRequested(requested: Boolean) {
        hasRequestedPermission = requested
    }

    private var hasRequestedPermission = false
    private var automaticThemeEnabled = true
    private var selectedTheme: ThemeId? = null
}