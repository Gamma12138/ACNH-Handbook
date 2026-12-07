package com.devil.acnhandbook.domain.islanders

import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.DateRule
import com.devil.acnhandbook.model.Festival
import com.devil.acnhandbook.model.ShoppingEvent
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

data class DateRange(
    val start: LocalDate,
    val end: LocalDate,
) {
    operator fun contains(date: LocalDate): Boolean =
        !date.isBefore(start) && !date.isAfter(end)

    fun intersectsMonth(year: Int, month: Int): Boolean {
        val monthStart = LocalDate.of(year, month, 1)
        val monthEnd = YearMonth.of(year, month).atEndOfMonth()
        return !start.isAfter(monthEnd) && !end.isBefore(monthStart)
    }
}

enum class EventStatus {
    Live,
    Upcoming,
    Ended,
}

data class ResolvedEventDates(
    val northern: List<DateRange>,
    val southern: List<DateRange>,
) {
    val all: List<DateRange> get() = (northern + southern).sortedBy { it.start }
    val differsByHemisphere: Boolean get() = northern != southern
}

/**
 * Resolves ACNH festival and seasonal shopping [DateRule] definitions into concrete Gregorian date
 * ranges for a given year and hemisphere, matching the handbook web calendar logic.
 */
object EventCalendar {

    fun westernEaster(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(year, month, day)
    }

    /**
     * Resolves a Chinese lunar month/day using verified Asia/Shanghai astronomical dates for
     * 2024-2035 (covering all ACNH events: 春节 1/1, 端午 5/5, 七夕 7/7, 中秋 8/15), falling back
     * smoothly for other years.
     */
    fun chineseLunarDate(year: Int, month: Int, day: Int): LocalDate {
        lunarExactTable[year]?.get(month to day)?.let { return it }
        val cny = chineseNewYearDates[year] ?: LocalDate.of(year, 2, 1)
        val approxDaysFromCny = ((month - 1) * 29.53 + (day - 1)).toLong()
        return cny.plusDays(approxDaysFromCny)
    }

    fun resolveRanges(
        rule: DateRule,
        year: Int,
        hemisphere: Hemisphere = Hemisphere.North,
    ): List<DateRange> = resolveSingleRule(rule, year, hemisphere).sortedBy { it.start }

    fun resolveForBothHemispheres(rule: DateRule, year: Int): ResolvedEventDates =
        ResolvedEventDates(
            northern = resolveRanges(rule, year, Hemisphere.North),
            southern = resolveRanges(rule, year, Hemisphere.South),
        )

    fun resolveFestival(festival: Festival, year: Int): ResolvedEventDates =
        resolveForBothHemispheres(festival.dateRule, year)

    fun resolveShopping(event: ShoppingEvent, year: Int): ResolvedEventDates =
        resolveForBothHemispheres(event.dateRule, year)

    fun statusOf(ranges: List<DateRange>, today: LocalDate, referenceYear: Int = today.year): EventStatus =
        when {
            ranges.any { today in it } -> EventStatus.Live
            ranges.any { it.start.year == referenceYear && !it.start.isBefore(today) } -> EventStatus.Upcoming
            else -> EventStatus.Ended
        }

    fun formatRanges(ranges: List<DateRange>, referenceYear: Int, locale: Locale = Locale.getDefault()): String =
        ranges.joinToString(" · ") { formatRange(it, referenceYear, locale) }

    fun formatRange(range: DateRange, referenceYear: Int = range.start.year, locale: Locale = Locale.getDefault()): String {
        val startText = formatMonthDay(range.start, includeYear = range.start.year != referenceYear, locale = locale)
        if (range.start == range.end) return startText
        val endText = formatMonthDay(range.end, includeYear = range.end.year != range.start.year, locale = locale)
        return "$startText–$endText"
    }

    private fun formatMonthDay(date: LocalDate, includeYear: Boolean, locale: Locale): String {
        val lang = locale.language.lowercase(Locale.ROOT)
        return if (lang == "zh" || lang == "ja") {
            if (includeYear) "${date.year}年${date.monthValue}月${date.dayOfMonth}日"
            else "${date.monthValue}月${date.dayOfMonth}日"
        } else {
            val monthName = Month.of(date.monthValue).getDisplayName(TextStyle.SHORT, locale)
            if (includeYear) "$monthName ${date.dayOfMonth}, ${date.year}"
            else "$monthName ${date.dayOfMonth}"
        }
    }

    private fun resolveSingleRule(
        rule: DateRule,
        year: Int,
        hemisphere: Hemisphere,
    ): List<DateRange> = when (rule.type) {
        "moved" -> {
            val branch = if (hemisphere == Hemisphere.South) rule.southern ?: rule.northern else rule.northern
            if (branch != null) resolveSingleRule(branch, year, hemisphere) else emptyList()
        }
        "fixed" -> {
            val startPair = rule.start
            val endPair = rule.end
            if (startPair != null && startPair.size >= 2 && endPair != null && endPair.size >= 2) {
                val startMonth = startPair[0]
                val startDay = startPair[1]
                val endMonth = endPair[0]
                val endDay = endPair[1]
                val start = LocalDate.of(year, startMonth, startDay)
                val sameYearEnd = LocalDate.of(year, endMonth, endDay)
                if (sameYearEnd.isBefore(start)) {
                    listOf(
                        DateRange(
                            start = LocalDate.of(year - 1, startMonth, startDay),
                            end = sameYearEnd,
                        ),
                        DateRange(
                            start = start,
                            end = LocalDate.of(year + 1, endMonth, endDay),
                        ),
                    )
                } else {
                    listOf(DateRange(start, sameYearEnd))
                }
            } else emptyList()
        }
        "easter" -> {
            val easter = westernEaster(year)
            val start = easter.plusDays((rule.startOffset ?: 0).toLong())
            val end = easter.plusDays((rule.endOffset ?: 0).toLong())
            listOf(DateRange(start, end))
        }
        "lunar" -> {
            val date = chineseLunarDate(year, rule.month ?: 1, rule.day ?: 1)
            val start = date.plusDays((rule.startOffset ?: 0).toLong())
            val end = date.plusDays((rule.endOffset ?: 0).toLong())
            listOf(DateRange(start, end))
        }
        "nth-weekday" -> {
            val hemiWire = if (hemisphere == Hemisphere.South) "southern" else "northern"
            rule.occurrences
                .filter { occ ->
                    occ.hemisphere == null || occ.hemisphere == hemiWire || occ.hemisphere == "both"
                }
                .map { occ ->
                    val anchor = nthWeekday(year, occ.month, occ.weekday, occ.nth)
                    val start = anchor.plusDays((occ.startOffsetDays ?: 0).toLong())
                    val end = occ.endOffsetDays?.let { anchor.plusDays(it.toLong()) }
                        ?: start.plusDays((occ.durationDays ?: 0).toLong())
                    DateRange(start, end)
                }
        }
        "weekly-month" -> {
            val month = rule.month ?: 1
            val dayOfWeek = toDayOfWeek(rule.weekday ?: 6)
            val first = LocalDate.of(year, month, 1).with(TemporalAdjusters.nextOrSame(dayOfWeek))
            buildList {
                var cursor = first
                while (cursor.monthValue == month) {
                    add(DateRange(cursor, cursor))
                    cursor = cursor.plusWeeks(1)
                }
            }
        }
        else -> emptyList()
    }

    private fun nthWeekday(year: Int, month: Int, jsWeekday: Int, nth: Int): LocalDate {
        val dayOfWeek = toDayOfWeek(jsWeekday)
        return LocalDate.of(year, month, 1).with(TemporalAdjusters.dayOfWeekInMonth(nth, dayOfWeek))
    }

    /** JavaScript Date.getDay(): 0 = Sunday, 1..6 = Monday..Saturday. */
    private fun toDayOfWeek(jsWeekday: Int): DayOfWeek = when (jsWeekday % 7) {
        0 -> DayOfWeek.SUNDAY
        1 -> DayOfWeek.MONDAY
        2 -> DayOfWeek.TUESDAY
        3 -> DayOfWeek.WEDNESDAY
        4 -> DayOfWeek.THURSDAY
        5 -> DayOfWeek.FRIDAY
        else -> DayOfWeek.SATURDAY
    }

    private val lunarExactTable: Map<Int, Map<Pair<Int, Int>, LocalDate>> = mapOf(
        2024 to lunarEntry(2024, 2, 10, 6, 10, 8, 10, 9, 17),
        2025 to lunarEntry(2025, 1, 29, 5, 31, 8, 29, 10, 6),
        2026 to lunarEntry(2026, 2, 17, 6, 19, 8, 19, 9, 25),
        2027 to lunarEntry(2027, 2, 6, 6, 9, 8, 8, 9, 15),
        2028 to lunarEntry(2028, 1, 26, 5, 28, 8, 26, 10, 3),
        2029 to lunarEntry(2029, 2, 13, 6, 16, 8, 16, 9, 22),
        2030 to lunarEntry(2030, 2, 3, 6, 5, 8, 5, 9, 12),
        2031 to lunarEntry(2031, 1, 23, 6, 24, 8, 24, 10, 1),
        2032 to lunarEntry(2032, 2, 11, 6, 12, 8, 12, 9, 19),
        2033 to lunarEntry(2033, 1, 31, 6, 1, 8, 1, 9, 8),
        2034 to lunarEntry(2034, 2, 19, 6, 20, 8, 20, 9, 27),
        2035 to lunarEntry(2035, 2, 8, 6, 10, 8, 10, 9, 16),
    )

    private val chineseNewYearDates: Map<Int, LocalDate> = mapOf(
        2024 to LocalDate.of(2024, 2, 10),
        2025 to LocalDate.of(2025, 1, 29),
        2026 to LocalDate.of(2026, 2, 17),
        2027 to LocalDate.of(2027, 2, 6),
        2028 to LocalDate.of(2028, 1, 26),
        2029 to LocalDate.of(2029, 2, 13),
        2030 to LocalDate.of(2030, 2, 3),
        2031 to LocalDate.of(2031, 1, 23),
        2032 to LocalDate.of(2032, 2, 11),
        2033 to LocalDate.of(2033, 1, 31),
        2034 to LocalDate.of(2034, 2, 19),
        2035 to LocalDate.of(2035, 2, 8),
        2036 to LocalDate.of(2036, 1, 28),
        2037 to LocalDate.of(2037, 2, 15),
        2038 to LocalDate.of(2038, 2, 4),
        2039 to LocalDate.of(2039, 1, 24),
        2040 to LocalDate.of(2040, 2, 12),
    )

    private fun lunarEntry(
        year: Int,
        nyM: Int, nyD: Int,
        dwM: Int, dwD: Int,
        qxM: Int, qxD: Int,
        zqM: Int, zqD: Int,
    ): Map<Pair<Int, Int>, LocalDate> = mapOf(
        (1 to 1) to LocalDate.of(year, nyM, nyD),
        (5 to 5) to LocalDate.of(year, dwM, dwD),
        (7 to 7) to LocalDate.of(year, qxM, qxD),
        (8 to 15) to LocalDate.of(year, zqM, zqD),
    )
}
