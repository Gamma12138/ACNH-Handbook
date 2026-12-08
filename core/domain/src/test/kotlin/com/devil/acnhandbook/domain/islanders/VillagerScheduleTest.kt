package com.devil.acnhandbook.domain.islanders

import java.time.LocalTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class VillagerScheduleTest {

    @Test
    fun `maps all eight canonical ACNH villager personalities accurately`() {
        val expected = mapOf(
            "Normal" to Pair("06:00", "00:00"),
            "Jock" to Pair("06:30", "00:30"),
            "Peppy" to Pair("07:00", "01:30"),
            "Smug" to Pair("07:00", "02:00"),
            "Lazy" to Pair("08:00", "23:00"),
            "Snooty" to Pair("08:30", "02:30"),
            "Cranky" to Pair("09:00", "03:30"),
            "Big Sister" to Pair("09:30", "03:00"),
        )

        for ((personality, range) in expected) {
            val schedule = VillagerSchedule.forPersonality(personality)
            assertNotNull(schedule, "Missing schedule for $personality")
            assertEquals(range.first, schedule.formatWake24h(), "Wake mismatch for $personality")
            assertEquals(range.second, schedule.formatSleep24h(), "Sleep mismatch for $personality")
        }

        // Case-insensitive and Sisterly alias support
        assertEquals(
            VillagerSchedule.forPersonality("Big Sister"),
            VillagerSchedule.forPersonality("  sisterly  "),
        )
        assertNull(VillagerSchedule.forPersonality("Unknown"))
        assertNull(VillagerSchedule.forPersonality(null))
    }

    @Test
    fun `evaluates midnight-wrapping schedules accurately`() {
        val cranky = assertNotNull(VillagerSchedule.forPersonality("Cranky"))
        assertTrue(cranky.crossesMidnight)
        assertTrue(cranky.isAwakeAt(LocalTime.of(9, 0)))
        assertTrue(cranky.isAwakeAt(LocalTime.of(23, 59)))
        assertTrue(cranky.isAwakeAt(LocalTime.of(0, 0)))
        assertTrue(cranky.isAwakeAt(LocalTime.of(3, 29)))
        assertFalse(cranky.isAwakeAt(LocalTime.of(3, 30)))
        assertFalse(cranky.isAwakeAt(LocalTime.of(6, 0)))
        assertFalse(cranky.isAwakeAt(LocalTime.of(8, 59)))

        val normal = assertNotNull(VillagerSchedule.forPersonality("Normal"))
        assertTrue(normal.crossesMidnight)
        assertTrue(normal.isAwakeAt(LocalTime.of(6, 0)))
        assertTrue(normal.isAwakeAt(LocalTime.of(23, 59)))
        assertFalse(normal.isAwakeAt(LocalTime.of(0, 0)))
        assertFalse(normal.isAwakeAt(LocalTime.of(5, 59)))
    }

    @Test
    fun `evaluates non-wrapping Lazy schedule accurately`() {
        val lazy = assertNotNull(VillagerSchedule.forPersonality("Lazy"))
        assertFalse(lazy.crossesMidnight)
        assertFalse(lazy.isAwakeAt(LocalTime.of(7, 59)))
        assertTrue(lazy.isAwakeAt(LocalTime.of(8, 0)))
        assertTrue(lazy.isAwakeAt(LocalTime.of(22, 59)))
        assertFalse(lazy.isAwakeAt(LocalTime.of(23, 0)))
        assertFalse(lazy.isAwakeAt(LocalTime.of(0, 30)))
    }

    @Test
    fun `applies Early Bird and Night Owl ordinance hour offsets across midnight boundaries`() {
        val normalEarly = assertNotNull(VillagerSchedule.forPersonality("Normal")).withHourOffset(-1)
        assertEquals("05:00", normalEarly.formatWake24h())
        assertEquals("23:00", normalEarly.formatSleep24h())
        assertFalse(normalEarly.crossesMidnight)
        assertTrue(normalEarly.isAwakeAt(LocalTime.of(5, 0)))
        assertFalse(normalEarly.isAwakeAt(LocalTime.of(23, 0)))

        val lazyNight = assertNotNull(VillagerSchedule.forPersonality("Lazy")).withHourOffset(1)
        assertEquals("09:00", lazyNight.formatWake24h())
        assertEquals("00:00", lazyNight.formatSleep24h())
        assertTrue(lazyNight.crossesMidnight)
        assertFalse(lazyNight.isAwakeAt(LocalTime.of(8, 30)))
        assertTrue(lazyNight.isAwakeAt(LocalTime.of(23, 30)))
        assertFalse(lazyNight.isAwakeAt(LocalTime.of(0, 0)))

        val crankyNight = assertNotNull(VillagerSchedule.forPersonality("Cranky")).withHourOffset(1)
        assertEquals("10:00", crankyNight.formatWake24h())
        assertEquals("04:30", crankyNight.formatSleep24h())
        assertTrue(crankyNight.crossesMidnight)
        assertTrue(crankyNight.isAwakeAt(LocalTime.of(4, 15)))
        assertFalse(crankyNight.isAwakeAt(LocalTime.of(4, 30)))
    }
}
