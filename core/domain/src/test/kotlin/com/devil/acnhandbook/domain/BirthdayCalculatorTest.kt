package com.devil.acnhandbook.domain

import java.time.LocalDate
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BirthdayCalculatorTest {
    @Test
    fun `validates month and day ranges`() {
        assertTrue(BirthdayCalculator.isValid(1, 1))
        assertTrue(BirthdayCalculator.isValid(2, 29))
        assertTrue(BirthdayCalculator.isValid(12, 31))
        assertFalse(BirthdayCalculator.isValid(0, 1))
        assertFalse(BirthdayCalculator.isValid(13, 1))
        assertFalse(BirthdayCalculator.isValid(2, 30))
        assertFalse(BirthdayCalculator.isValid(4, 31))
        assertFalse(BirthdayCalculator.isValid(1, 0))
    }

    @Test
    fun `returns birthday later in the same year`() {
        val next = BirthdayCalculator.nextBirthday(LocalDate.of(2026, 12, 6), month = 12, day = 10)
        assertEquals(LocalDate.of(2026, 12, 10), next)
    }

    @Test
    fun `rolls over to the next year when birthday already passed`() {
        val next = BirthdayCalculator.nextBirthday(LocalDate.of(2026, 12, 6), month = 3, day = 8)
        assertEquals(LocalDate.of(2027, 3, 8), next)
    }

    @Test
    fun `keeps todays birthday as the next birthday`() {
        val next = BirthdayCalculator.nextBirthday(LocalDate.of(2026, 12, 6), month = 12, day = 6)
        assertEquals(LocalDate.of(2026, 12, 6), next)
    }

    @Test
    fun `observes february 29 on february 28 in non leap years`() {
        val next = BirthdayCalculator.nextBirthday(LocalDate.of(2025, 1, 1), month = 2, day = 29)
        assertEquals(LocalDate.of(2025, 2, 28), next)
    }

    @Test
    fun `uses february 29 in leap years`() {
        val next = BirthdayCalculator.nextBirthday(LocalDate.of(2028, 1, 1), month = 2, day = 29)
        assertEquals(LocalDate.of(2028, 2, 29), next)
    }

    @Test
    fun `formats slash dates across locales and maps zodiac signs accurately`() {
        assertEquals("10月15日", BirthdayCalculator.formatMonthDay("10/15", Locale.SIMPLIFIED_CHINESE))
        assertEquals("3月7日", BirthdayCalculator.formatMonthDay("3/7", Locale.JAPANESE))
        assertEquals("Oct 15", BirthdayCalculator.formatMonthDay("10/15", Locale.US))
        assertEquals(ZodiacSign.Libra, BirthdayCalculator.zodiacSign("10/15"))
        assertEquals(ZodiacSign.Scorpio, BirthdayCalculator.zodiacSign("10/24"))
        assertEquals(ZodiacSign.Capricorn, BirthdayCalculator.zodiacSign("12/25"))
        assertEquals(ZodiacSign.Capricorn, BirthdayCalculator.zodiacSign("1/19"))
        assertEquals(ZodiacSign.Aquarius, BirthdayCalculator.zodiacSign("1/20"))
        assertEquals(ZodiacSign.Pisces, BirthdayCalculator.zodiacSign("3/7"))
        assertNull(BirthdayCalculator.formatMonthDay("invalid", Locale.US))
        assertNull(BirthdayCalculator.zodiacSign(2, 30))
    }
}
