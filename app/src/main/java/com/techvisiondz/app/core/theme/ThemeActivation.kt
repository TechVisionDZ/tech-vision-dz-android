package com.techvisiondz.app.core.theme

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Decides which theme is actually active.
 *
 * Two independent inputs combine here:
 *  - the user's *automatic* switch ([automaticEnabled]), and
 *  - the user's *manual* pick ([selectedTheme], null = brand default).
 *
 * When automatic mode is on the calendar wins and any manual pick is ignored
 * (it is kept so switching automatic back off restores the previous choice).
 * When automatic mode is off the manual pick is authoritative, and null means
 * the brand default. This is the only place the precedence is encoded, so the
 * root theme and the Themes Center can never disagree.
 */
object ThemeActivation {

    fun resolve(
        automaticEnabled: Boolean,
        selectedTheme: ThemeId?,
        date: LocalDate,
    ): ThemeId =
        if (automaticEnabled) {
            ThemeSchedule.activeTheme(date)
        } else {
            selectedTheme ?: ThemeId.DEFAULT
        }

    fun resolve(
        automaticEnabled: Boolean,
        selectedTheme: ThemeId?,
        instant: Instant,
        zoneId: ZoneId,
    ): ThemeId = resolve(
        automaticEnabled = automaticEnabled,
        selectedTheme = selectedTheme,
        date = instant.atZone(zoneId).toLocalDate(),
    )

    /** True when [themeId] is the one that should be rendered right now. */
    fun isActive(
        themeId: ThemeId,
        automaticEnabled: Boolean,
        selectedTheme: ThemeId?,
        date: LocalDate,
    ): Boolean = resolve(automaticEnabled, selectedTheme, date) == themeId
}
