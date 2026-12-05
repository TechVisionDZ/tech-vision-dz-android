package com.techvisiondz.app.core.theme

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.MonthDay

/**
 * Category a seasonal/event theme belongs to. Categories are intentionally
 * coarse: they group the gallery and give overlapping events a deterministic
 * precedence (national > religious > international > technology > season).
 */
enum class ThemeCategory {
    NATIONAL,
    RELIGIOUS,
    INTERNATIONAL,
    SEASONAL,
    TECHNOLOGY,
}

/**
 * Stable identifier for every theme the app ships. The persisted value is
 * [storageKey], never the enum ordinal, so re-ordering or adding themes can
 * never silently change a saved preference.
 */
enum class ThemeId(val storageKey: String) {
    DEFAULT("default"),
    YENNAYER("yennayer"),
    INDEPENDENCE_DAY("independence_day"),
    REVOLUTION_DAY("revolution_day"),
    MARTYRS_DAY("martyrs_day"),
    RAMADAN("ramadan"),
    EID_AL_FITR("eid_al_fitr"),
    EID_AL_ADHA("eid_al_adha"),
    NEW_YEAR("new_year"),
    CHRISTMAS("christmas"),
    VALENTINES_DAY("valentines_day"),
    WOMENS_DAY("womens_day"),
    EARTH_DAY("earth_day"),
    WORLD_TELECOM_DAY("world_telecom_day"),
    COMPUTER_LITERACY_DAY("computer_literacy_day"),
    SPRING("spring"),
    SUMMER("summer"),
    AUTUMN("autumn"),
    WINTER("winter"),
    ;

    companion object {
        /** Returns the theme for a persisted [storageKey], or null when unknown. */
        fun fromStorageKey(storageKey: String?): ThemeId? =
            entries.firstOrNull { it.storageKey == storageKey }
    }
}

/** A calendar range, inclusive on both ends, expressed in the device's local date. */
data class ThemeDateRange(
    val start: LocalDate,
    val endInclusive: LocalDate,
) {
    init {
        require(!endInclusive.isBefore(start)) { "Theme range end must not precede its start" }
    }

    fun contains(date: LocalDate): Boolean =
        !date.isBefore(start) && !date.isAfter(endInclusive)
}

/**
 * A recurring mm-dd range. [start] may be later than [end] for ranges that
 * cross New Year (for example Dec 31 → Jan 2).
 */
data class ThemeMonthDayRange(
    val start: MonthDay,
    val endInclusive: MonthDay,
) {
    fun contains(date: MonthDay): Boolean =
        if (start <= endInclusive) {
            date >= start && date <= endInclusive
        } else {
            date >= start || date <= endInclusive
        }
}

/**
 * A theme definition. [priority] resolves overlaps; [glyph] is a lightweight,
 * text-only decorative mark so no bitmap assets are required.
 */
data class ThemeDefinition(
    val id: ThemeId,
    val category: ThemeCategory,
    val nameRes: Int,
    val descriptionRes: Int,
    val priority: Int,
    val glyph: String,
    val monthDayRanges: List<ThemeMonthDayRange> = emptyList(),
    val dateRangesByYear: Map<Int, List<ThemeDateRange>> = emptyMap(),
)

/** The complete palette of a theme for both appearance modes. */
data class ThemeAccents(
    val lightPrimary: Color,
    val darkPrimary: Color,
    val lightSecondary: Color,
    val darkSecondary: Color,
    val lightTertiary: Color,
    val darkTertiary: Color,
)
