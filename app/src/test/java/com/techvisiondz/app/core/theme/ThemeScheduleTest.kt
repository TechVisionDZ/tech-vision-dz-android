package com.techvisiondz.app.core.theme

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM coverage of the automatic theme scheduler and the manual/automatic
 * precedence. No Android framework or device clock is involved.
 */
class ThemeScheduleTest {

    @Test
    fun `national days win over the season`() {
        assertEquals(
            ThemeId.INDEPENDENCE_DAY,
            ThemeSchedule.activeTheme(LocalDate.of(2026, 7, 5)),
        )
    }

    @Test
    fun `religious occasions win over seasons`() {
        // 15 March 2026 is inside Ramadan and inside spring.
        assertEquals(
            ThemeId.RAMADAN,
            ThemeSchedule.activeTheme(LocalDate.of(2026, 3, 15)),
        )
    }

    @Test
    fun `technology days win over the season`() {
        assertEquals(
            ThemeId.COMPUTER_LITERACY_DAY,
            ThemeSchedule.activeTheme(LocalDate.of(2026, 12, 2)),
        )
    }

    @Test
    fun `new year range crosses the year boundary`() {
        assertEquals(
            ThemeId.NEW_YEAR,
            ThemeSchedule.activeTheme(LocalDate.of(2027, 1, 1)),
        )
        assertEquals(
            ThemeId.NEW_YEAR,
            ThemeSchedule.activeTheme(LocalDate.of(2026, 12, 31)),
        )
    }

    @Test
    fun `plain seasonal days resolve to a season`() {
        assertEquals(
            ThemeId.AUTUMN,
            ThemeSchedule.activeTheme(LocalDate.of(2026, 9, 15)),
        )
    }

    @Test
    fun `lunar table covers future years and seasons cover years beyond it`() {
        // Ramadan 2030/2031 crosses the Gregorian year boundary.
        assertEquals(
            ThemeId.RAMADAN,
            ThemeSchedule.activeTheme(LocalDate.of(2031, 1, 10)),
        )
        assertEquals(
            ThemeId.EID_AL_FITR,
            ThemeSchedule.activeTheme(LocalDate.of(2031, 1, 26)),
        )
        // Beyond the explicit lunar table the recurring seasons still apply;
        // the scheduler must never crash or fall back to DEFAULT.
        assertEquals(
            ThemeId.WINTER,
            ThemeSchedule.activeTheme(LocalDate.of(2032, 1, 15)),
        )
    }

    @Test
    fun `active theme is never the default across a whole year`() {
        var date = LocalDate.of(2026, 1, 1)
        repeat(365) {
            assertNotEquals(
                "No theme covers $date",
                ThemeId.DEFAULT,
                ThemeSchedule.activeTheme(date),
            )
            date = date.plusDays(1)
        }
    }

    @Test
    fun `timezone decides the local calendar day`() {
        val instant = Instant.parse("2026-07-03T23:30:00Z")
        // UTC is still 3 July (summer); Tokyo is already 4 July (Independence).
        assertEquals(
            ThemeId.SUMMER,
            ThemeSchedule.activeTheme(instant, ZoneId.of("UTC")),
        )
        assertEquals(
            ThemeId.INDEPENDENCE_DAY,
            ThemeSchedule.activeTheme(instant, ZoneId.of("Asia/Tokyo")),
        )
    }

    @Test
    fun `next transition is strictly after the input and changes theme`() {
        val from = LocalDate.of(2026, 9, 15)
        val transition = ThemeSchedule.nextTransition(from)
        assertNotNull(transition)
        requireNotNull(transition)
        assertTrue(transition.date.isAfter(from))
        assertNotEquals(ThemeSchedule.activeTheme(from), transition.themeId)
    }

    @Test
    fun `automatic mode ignores the manual pick and manual mode uses it`() {
        val date = LocalDate.of(2026, 9, 15)
        assertEquals(
            ThemeId.AUTUMN,
            ThemeActivation.resolve(
                automaticEnabled = true,
                selectedTheme = ThemeId.CHRISTMAS,
                date = date,
            ),
        )
        assertEquals(
            ThemeId.CHRISTMAS,
            ThemeActivation.resolve(
                automaticEnabled = false,
                selectedTheme = ThemeId.CHRISTMAS,
                date = date,
            ),
        )
        assertEquals(
            ThemeId.DEFAULT,
            ThemeActivation.resolve(
                automaticEnabled = false,
                selectedTheme = null,
                date = date,
            ),
        )
    }

    @Test
    fun `every theme id has a unique stable storage key`() {
        val keys = ThemeId.entries.map { it.storageKey }
        assertEquals(keys.size, keys.toSet().size)
        ThemeId.entries.forEach { id ->
            assertEquals(id, ThemeId.fromStorageKey(id.storageKey))
        }
    }

    @Test
    fun `catalogue exposes a definition for every id`() {
        ThemeId.entries.forEach { id ->
            assertEquals(id, ThemeCatalog.definition(id).id)
        }
    }
}
