package com.devil.acnhandbook.domain

import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

enum class ZodiacSign {
    Aries,
    Taurus,
    Gemini,
    Cancer,
    Leo,
    Virgo,
    Libra,
    Scorpio,
    Sagittarius,
    Capricorn,
    Aquarius,
    Pisces,
}

/**
 * Pure birthday rules shared by the villagers page and the birthday calendar.
 *
 * February 29 is accepted as a valid birthday and observed on February 28 in non leap years, which
 * matches the in-game behaviour of the handbook's web version.
 */
object BirthdayCalculator {
    fun isValid(month: Int, day: Int): Boolean {
        if (month !in 1..12) return false
        val maxDay = when (month) {
            2 -> 29
            4, 6, 9, 11 -> 30
            else -> 31
        }
        return day in 1..maxDay
    }

    fun parseMonthDay(raw: String?): Pair<Int, Int>? {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return null
        val slashParts = text.split('/')
        if (slashParts.size == 2) {
            val month = slashParts[0].trim().toIntOrNull()
            val day = slashParts[1].trim().toIntOrNull()
            if (month != null && day != null && isValid(month, day)) {
                return month to day
            }
        }
        val zhMatch = Regex("""(\d{1,2})\s*月\s*(\d{1,2})\s*日?""").find(text)
        if (zhMatch != null) {
            val month = zhMatch.groupValues[1].toIntOrNull()
            val day = zhMatch.groupValues[2].toIntOrNull()
            if (month != null && day != null && isValid(month, day)) {
                return month to day
            }
        }
        return null
    }

    fun formatMonthDay(month: Int, day: Int, locale: Locale = Locale.getDefault()): String {
        val lang = locale.language.lowercase(Locale.ROOT)
        return if (lang == "zh" || lang == "ja") {
            "${month}月${day}日"
        } else {
            val monthName = Month.of(month).getDisplayName(TextStyle.SHORT, locale)
            "$monthName $day"
        }
    }

    fun formatMonthDay(raw: String?, locale: Locale = Locale.getDefault()): String? =
        parseMonthDay(raw)?.let { (m, d) -> formatMonthDay(m, d, locale) }

    fun zodiacSign(month: Int, day: Int): ZodiacSign? {
        if (!isValid(month, day)) return null
        val md = month * 100 + day
        return when (md) {
            in 321..419 -> ZodiacSign.Aries
            in 420..520 -> ZodiacSign.Taurus
            in 521..621 -> ZodiacSign.Gemini
            in 622..722 -> ZodiacSign.Cancer
            in 723..822 -> ZodiacSign.Leo
            in 823..922 -> ZodiacSign.Virgo
            in 923..1023 -> ZodiacSign.Libra
            in 1024..1122 -> ZodiacSign.Scorpio
            in 1123..1221 -> ZodiacSign.Sagittarius
            in 1222..1231, in 101..119 -> ZodiacSign.Capricorn
            in 120..218 -> ZodiacSign.Aquarius
            in 219..320 -> ZodiacSign.Pisces
            else -> null
        }
    }

    fun zodiacSign(raw: String?): ZodiacSign? =
        parseMonthDay(raw)?.let { (m, d) -> zodiacSign(m, d) }

    fun nextBirthday(from: LocalDate, month: Int, day: Int): LocalDate {
        require(isValid(month, day)) { "invalid birthday: $month/$day" }
        val thisYear = occurrenceIn(from.year, month, day)
        return if (thisYear.isBefore(from)) occurrenceIn(from.year + 1, month, day) else thisYear
    }

    private fun occurrenceIn(year: Int, month: Int, day: Int): LocalDate {
        if (month == 2 && day == 29 && !java.time.Year.isLeap(year.toLong())) {
            return LocalDate.of(year, 2, 28)
        }
        return LocalDate.of(year, month, day)
    }
}
