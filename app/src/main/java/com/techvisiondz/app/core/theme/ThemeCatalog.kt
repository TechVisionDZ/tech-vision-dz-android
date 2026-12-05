package com.techvisiondz.app.core.theme

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.Month
import java.time.MonthDay

/**
 * The shipped theme catalogue.
 *
 * Fixed-date and seasonal themes use recurring month/day ranges so they repeat
 * forever. Lunar occasions (Ramadan, Eid al-Fitr, Eid al-Adha) use explicit
 * Gregorian ranges for the years this catalogue covers; the table is data, not
 * platform-dependent calendar math, so the behaviour is identical on every
 * device and is fully unit-testable. New years can be appended without touching
 * the scheduling logic.
 */
object ThemeCatalog {

    private const val PRIORITY_NATIONAL = 100
    private const val PRIORITY_RELIGIOUS = 90
    private const val PRIORITY_INTERNATIONAL = 80
    private const val PRIORITY_TECHNOLOGY = 70
    private const val PRIORITY_SEASON = 10

    val themes: List<ThemeDefinition> = listOf(
        // ---------------------------------------------------------------- National
        ThemeDefinition(
            id = ThemeId.YENNAYER,
            category = ThemeCategory.NATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_yennayer,
            descriptionRes = com.techvisiondz.app.R.string.theme_yennayer_desc,
            priority = PRIORITY_NATIONAL,
            glyph = "ⵣ",
            monthDayRanges = listOf(monthDayRange(Month.JANUARY, 12, Month.JANUARY, 14)),
        ),
        ThemeDefinition(
            id = ThemeId.INDEPENDENCE_DAY,
            category = ThemeCategory.NATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_independence_day,
            descriptionRes = com.techvisiondz.app.R.string.theme_independence_day_desc,
            priority = PRIORITY_NATIONAL,
            glyph = "🇩🇿",
            monthDayRanges = listOf(monthDayRange(Month.JULY, 4, Month.JULY, 6)),
        ),
        ThemeDefinition(
            id = ThemeId.REVOLUTION_DAY,
            category = ThemeCategory.NATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_revolution_day,
            descriptionRes = com.techvisiondz.app.R.string.theme_revolution_day_desc,
            priority = PRIORITY_NATIONAL,
            glyph = "★",
            monthDayRanges = listOf(monthDayRange(Month.OCTOBER, 31, Month.NOVEMBER, 2)),
        ),
        ThemeDefinition(
            id = ThemeId.MARTYRS_DAY,
            category = ThemeCategory.NATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_martyrs_day,
            descriptionRes = com.techvisiondz.app.R.string.theme_martyrs_day_desc,
            priority = PRIORITY_NATIONAL,
            glyph = "✦",
            monthDayRanges = listOf(monthDayRange(Month.MAY, 8, Month.MAY, 8)),
        ),

        // --------------------------------------------------------------- Religious
        ThemeDefinition(
            id = ThemeId.RAMADAN,
            category = ThemeCategory.RELIGIOUS,
            nameRes = com.techvisiondz.app.R.string.theme_ramadan,
            descriptionRes = com.techvisiondz.app.R.string.theme_ramadan_desc,
            priority = PRIORITY_RELIGIOUS,
            glyph = "☪",
            dateRangesByYear = mapOf(
                2024 to listOf(dateRange(2024, 3, 11, 2024, 4, 9)),
                2025 to listOf(dateRange(2025, 3, 1, 2025, 3, 29)),
                2026 to listOf(dateRange(2026, 2, 18, 2026, 3, 19)),
                2027 to listOf(dateRange(2027, 2, 8, 2027, 3, 9)),
                2028 to listOf(dateRange(2028, 1, 28, 2028, 2, 26)),
                2029 to listOf(dateRange(2029, 1, 16, 2029, 2, 14)),
                2030 to listOf(
                    dateRange(2030, 1, 6, 2030, 2, 4),
                    // A second Ramadan begins in December 2030 and ends in 2031.
                    dateRange(2030, 12, 25, 2031, 1, 23),
                ),
                2031 to listOf(dateRange(2030, 12, 25, 2031, 1, 23)),
            ),
        ),
        ThemeDefinition(
            id = ThemeId.EID_AL_FITR,
            category = ThemeCategory.RELIGIOUS,
            nameRes = com.techvisiondz.app.R.string.theme_eid_al_fitr,
            descriptionRes = com.techvisiondz.app.R.string.theme_eid_al_fitr_desc,
            priority = PRIORITY_RELIGIOUS,
            glyph = "☾",
            dateRangesByYear = mapOf(
                2024 to listOf(dateRange(2024, 4, 10, 2024, 4, 11)),
                2025 to listOf(dateRange(2025, 3, 30, 2025, 3, 31)),
                2026 to listOf(dateRange(2026, 3, 20, 2026, 3, 21)),
                2027 to listOf(dateRange(2027, 3, 10, 2027, 3, 11)),
                2028 to listOf(dateRange(2028, 2, 27, 2028, 2, 28)),
                2029 to listOf(dateRange(2029, 2, 15, 2029, 2, 16)),
                2030 to listOf(dateRange(2030, 2, 5, 2030, 2, 6)),
                2031 to listOf(dateRange(2031, 1, 26, 2031, 1, 27)),
            ),
        ),
        ThemeDefinition(
            id = ThemeId.EID_AL_ADHA,
            category = ThemeCategory.RELIGIOUS,
            nameRes = com.techvisiondz.app.R.string.theme_eid_al_adha,
            descriptionRes = com.techvisiondz.app.R.string.theme_eid_al_adha_desc,
            priority = PRIORITY_RELIGIOUS,
            glyph = "◈",
            dateRangesByYear = mapOf(
                2024 to listOf(dateRange(2024, 6, 16, 2024, 6, 19)),
                2025 to listOf(dateRange(2025, 6, 6, 2025, 6, 9)),
                2026 to listOf(dateRange(2026, 5, 27, 2026, 5, 30)),
                2027 to listOf(dateRange(2027, 5, 17, 2027, 5, 20)),
                2028 to listOf(dateRange(2028, 5, 5, 2028, 5, 8)),
                2029 to listOf(dateRange(2029, 4, 24, 2029, 4, 27)),
                2030 to listOf(dateRange(2030, 4, 14, 2030, 4, 17)),
                2031 to listOf(dateRange(2031, 4, 4, 2031, 4, 7)),
            ),
        ),

        // ----------------------------------------------------------- International
        ThemeDefinition(
            id = ThemeId.NEW_YEAR,
            category = ThemeCategory.INTERNATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_new_year,
            descriptionRes = com.techvisiondz.app.R.string.theme_new_year_desc,
            priority = PRIORITY_INTERNATIONAL,
            glyph = "✨",
            monthDayRanges = listOf(monthDayRange(Month.DECEMBER, 31, Month.JANUARY, 2)),
        ),
        ThemeDefinition(
            id = ThemeId.CHRISTMAS,
            category = ThemeCategory.INTERNATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_christmas,
            descriptionRes = com.techvisiondz.app.R.string.theme_christmas_desc,
            priority = PRIORITY_INTERNATIONAL,
            glyph = "✧",
            monthDayRanges = listOf(monthDayRange(Month.DECEMBER, 24, Month.DECEMBER, 26)),
        ),
        ThemeDefinition(
            id = ThemeId.VALENTINES_DAY,
            category = ThemeCategory.INTERNATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_valentines_day,
            descriptionRes = com.techvisiondz.app.R.string.theme_valentines_day_desc,
            priority = PRIORITY_INTERNATIONAL,
            glyph = "♥",
            monthDayRanges = listOf(monthDayRange(Month.FEBRUARY, 12, Month.FEBRUARY, 15)),
        ),
        ThemeDefinition(
            id = ThemeId.WOMENS_DAY,
            category = ThemeCategory.INTERNATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_womens_day,
            descriptionRes = com.techvisiondz.app.R.string.theme_womens_day_desc,
            priority = PRIORITY_INTERNATIONAL,
            glyph = "♀",
            monthDayRanges = listOf(monthDayRange(Month.MARCH, 8, Month.MARCH, 8)),
        ),
        ThemeDefinition(
            id = ThemeId.EARTH_DAY,
            category = ThemeCategory.INTERNATIONAL,
            nameRes = com.techvisiondz.app.R.string.theme_earth_day,
            descriptionRes = com.techvisiondz.app.R.string.theme_earth_day_desc,
            priority = PRIORITY_INTERNATIONAL,
            glyph = "◍",
            monthDayRanges = listOf(monthDayRange(Month.APRIL, 22, Month.APRIL, 22)),
        ),

        // ------------------------------------------------------------- Technology
        ThemeDefinition(
            id = ThemeId.WORLD_TELECOM_DAY,
            category = ThemeCategory.TECHNOLOGY,
            nameRes = com.techvisiondz.app.R.string.theme_world_telecom_day,
            descriptionRes = com.techvisiondz.app.R.string.theme_world_telecom_day_desc,
            priority = PRIORITY_TECHNOLOGY,
            glyph = "⌁",
            monthDayRanges = listOf(monthDayRange(Month.MAY, 17, Month.MAY, 17)),
        ),
        ThemeDefinition(
            id = ThemeId.COMPUTER_LITERACY_DAY,
            category = ThemeCategory.TECHNOLOGY,
            nameRes = com.techvisiondz.app.R.string.theme_computer_literacy_day,
            descriptionRes = com.techvisiondz.app.R.string.theme_computer_literacy_day_desc,
            priority = PRIORITY_TECHNOLOGY,
            glyph = "⌘",
            monthDayRanges = listOf(monthDayRange(Month.DECEMBER, 2, Month.DECEMBER, 2)),
        ),

        // ---------------------------------------------------------------- Seasonal
        ThemeDefinition(
            id = ThemeId.SPRING,
            category = ThemeCategory.SEASONAL,
            nameRes = com.techvisiondz.app.R.string.theme_spring,
            descriptionRes = com.techvisiondz.app.R.string.theme_spring_desc,
            priority = PRIORITY_SEASON,
            glyph = "❀",
            monthDayRanges = listOf(monthDayRange(Month.MARCH, 1, Month.MAY, 31)),
        ),
        ThemeDefinition(
            id = ThemeId.SUMMER,
            category = ThemeCategory.SEASONAL,
            nameRes = com.techvisiondz.app.R.string.theme_summer,
            descriptionRes = com.techvisiondz.app.R.string.theme_summer_desc,
            priority = PRIORITY_SEASON,
            glyph = "☀",
            monthDayRanges = listOf(monthDayRange(Month.JUNE, 1, Month.AUGUST, 31)),
        ),
        ThemeDefinition(
            id = ThemeId.AUTUMN,
            category = ThemeCategory.SEASONAL,
            nameRes = com.techvisiondz.app.R.string.theme_autumn,
            descriptionRes = com.techvisiondz.app.R.string.theme_autumn_desc,
            priority = PRIORITY_SEASON,
            glyph = "❧",
            monthDayRanges = listOf(monthDayRange(Month.SEPTEMBER, 1, Month.NOVEMBER, 30)),
        ),
        ThemeDefinition(
            id = ThemeId.WINTER,
            category = ThemeCategory.SEASONAL,
            nameRes = com.techvisiondz.app.R.string.theme_winter,
            descriptionRes = com.techvisiondz.app.R.string.theme_winter_desc,
            priority = PRIORITY_SEASON,
            glyph = "❄",
            monthDayRanges = listOf(monthDayRange(Month.DECEMBER, 1, Month.FEBRUARY, 29)),
        ),
    )

    val themesById: Map<ThemeId, ThemeDefinition> = themes.associateBy { it.id }

    /** The default (brand) theme, always available and never scheduled. */
    val defaultTheme: ThemeDefinition = ThemeDefinition(
        id = ThemeId.DEFAULT,
        category = ThemeCategory.NATIONAL,
        nameRes = com.techvisiondz.app.R.string.theme_default,
        descriptionRes = com.techvisiondz.app.R.string.theme_default_desc,
        priority = 0,
        glyph = "◈",
    )

    fun definition(id: ThemeId): ThemeDefinition =
        if (id == ThemeId.DEFAULT) defaultTheme else themesById[id] ?: defaultTheme

    private fun monthDayRange(startMonth: Month, startDay: Int, endMonth: Month, endDay: Int) =
        ThemeMonthDayRange(MonthDay.of(startMonth, startDay), MonthDay.of(endMonth, endDay))

    private fun dateRange(
        startYear: Int,
        startMonth: Int,
        startDay: Int,
        endYear: Int,
        endMonth: Int,
        endDay: Int,
    ) = ThemeDateRange(
        LocalDate.of(startYear, startMonth, startDay),
        LocalDate.of(endYear, endMonth, endDay),
    )
}
