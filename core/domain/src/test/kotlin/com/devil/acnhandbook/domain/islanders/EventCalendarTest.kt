package com.devil.acnhandbook.domain.islanders

import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.DateRule
import com.devil.acnhandbook.model.NthWeekdayOccurrence
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EventCalendarTest {

    @Test
    fun `easter offsets resolve bunny day and festivale correctly in 2026`() {
        val easter2026 = EventCalendar.westernEaster(2026)
        assertEquals(LocalDate.of(2026, 4, 5), easter2026)

        val bunnyDay = EventCalendar.resolveRanges(
            DateRule(type = "easter", startOffset = -8, endOffset = 0),
            year = 2026,
        )
        assertEquals(listOf(DateRange(LocalDate.of(2026, 3, 28), LocalDate.of(2026, 4, 5))), bunnyDay)
    }

    @Test
    fun `lunar rule resolves spring festival in 2026`() {
        val springFestival = EventCalendar.resolveRanges(
            DateRule(type = "lunar", month = 1, day = 1, startOffset = -2, endOffset = 5),
            year = 2026,
        )
        assertEquals(
            listOf(DateRange(LocalDate.of(2026, 2, 15), LocalDate.of(2026, 2, 22))),
            springFestival,
        )
    }

    @Test
    fun `moved solstice swaps between north and south hemisphere`() {
        val rule = DateRule(
            type = "moved",
            northern = DateRule(type = "fixed", start = listOf(6, 15), end = listOf(6, 21)),
            southern = DateRule(type = "fixed", start = listOf(12, 15), end = listOf(12, 22)),
        )
        val both = EventCalendar.resolveForBothHemispheres(rule, 2026)
        assertEquals(LocalDate.of(2026, 6, 15), both.northern.single().start)
        assertEquals(LocalDate.of(2026, 12, 15), both.southern.single().start)
        assertTrue(both.differsByHemisphere)
    }

    @Test
    fun `fixed new year includes both active january rollover and year-end spans`() {
        val ranges = EventCalendar.resolveRanges(
            DateRule(type = "fixed", start = listOf(12, 22), end = listOf(1, 5)),
            year = 2026,
        )
        assertEquals(
            listOf(
                DateRange(LocalDate.of(2025, 12, 22), LocalDate.of(2026, 1, 5)),
                DateRange(LocalDate.of(2026, 12, 22), LocalDate.of(2027, 1, 5)),
            ),
            ranges,
        )
        assertEquals(EventStatus.Live, EventCalendar.statusOf(ranges, LocalDate.of(2026, 1, 3), 2026))
        assertTrue(ranges.any { it.intersectsMonth(2026, 1) })
    }

    @Test
    fun `lunar rule resolves corrected 2027 and 2030 chinese new year dates`() {
        val cny2027 = EventCalendar.resolveRanges(DateRule(type = "lunar", month = 1, day = 1), year = 2027)
        val cny2030 = EventCalendar.resolveRanges(DateRule(type = "lunar", month = 1, day = 1), year = 2030)
        assertEquals(listOf(DateRange(LocalDate.of(2027, 2, 6), LocalDate.of(2027, 2, 6))), cny2027)
        assertEquals(listOf(DateRange(LocalDate.of(2030, 2, 3), LocalDate.of(2030, 2, 3))), cny2030)
    }

    @Test
    fun `nth weekday supports hemisphere filtering and duration`() {
        val rule = DateRule(
            type = "nth-weekday",
            occurrences = listOf(
                NthWeekdayOccurrence(month = 5, weekday = 6, nth = 3, durationDays = 9),
                NthWeekdayOccurrence(month = 6, weekday = 6, nth = 4, hemisphere = "northern"),
                NthWeekdayOccurrence(month = 12, weekday = 6, nth = 3, hemisphere = "southern"),
            ),
        )
        val north = EventCalendar.resolveRanges(rule, 2026, Hemisphere.North)
        assertEquals(2, north.size)
        assertEquals(LocalDate.of(2026, 5, 16), north[0].start)
        assertEquals(LocalDate.of(2026, 5, 25), north[0].end)
        assertEquals(6, north[1].start.monthValue)
    }
}
