package com.techvisiondz.app.core.theme

import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneId

/**
 * Pure, timezone-aware automatic theme scheduler.
 *
 * A date can match several definitions (for example Eid al-Adha on May 17 also
 * matches World Telecommunication Day and the spring season). The highest
 * [ThemeDefinition.priority] wins; ties are broken by catalogue order, which
 * keeps the result deterministic. Explicit national and religious occasions
 * therefore always outrank the season, and technology days outrank a season.
 *
 * The scheduler uses a [ZoneId] supplied by the caller. Production passes
 * [ZoneId.systemDefault], so the transition happens at local midnight for the
 * device's own timezone, not UTC.
 */
object ThemeSchedule {

    /**
     * The theme active on [date]. Returns [ThemeId.DEFAULT] when no event or
     * season matches (the catalogue covers every month, so this is only a
     * defensive fallback).
     */
    fun activeTheme(date: LocalDate): ThemeId {
        val monthDay = MonthDay.from(date)
        var winner: ThemeDefinition? = null
        for (definition in ThemeCatalog.themes) {
            if (!matches(definition, date, monthDay)) continue
            if (winner == null || definition.priority > winner.priority) {
                winner = definition
            }
        }
        return winner?.id ?: ThemeId.DEFAULT
    }

    /**
     * The theme active at [instant] in [zoneId]. This is the entry point used
     * by the app: changing the device timezone or crossing local midnight
     * changes the result without any restart.
     */
    fun activeTheme(instant: Instant, zoneId: ZoneId): ThemeId =
        activeTheme(instant.atZone(zoneId).toLocalDate())

    /**
     * The next date (strictly after [from]) whose active theme differs from the
     * theme active on [from], or null within the next year. Used to describe
     * the automatic schedule in the Themes Center; never for enforcement.
     */
    fun nextTransition(from: LocalDate): ThemeTransition? {
        val current = activeTheme(from)
        for (offset in 1..MAX_LOOKAHEAD_DAYS) {
            val candidate = from.plusDays(offset.toLong())
            val theme = activeTheme(candidate)
            if (theme != current) return ThemeTransition(candidate, theme)
        }
        return null
    }

    private fun matches(definition: ThemeDefinition, date: LocalDate, monthDay: MonthDay): Boolean {
        if (definition.monthDayRanges.any { it.contains(monthDay) }) return true
        return definition.dateRangesByYear[date.year]
            ?.any { it.contains(date) }
            ?: false
    }

    private const val MAX_LOOKAHEAD_DAYS = 370
}

/** The next date on which the automatic theme changes. */
data class ThemeTransition(
    val date: LocalDate,
    val themeId: ThemeId,
)
