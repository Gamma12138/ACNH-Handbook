package com.devil.acnhandbook.domain

import java.time.LocalDate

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
