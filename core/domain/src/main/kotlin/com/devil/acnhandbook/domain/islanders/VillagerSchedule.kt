package com.devil.acnhandbook.domain.islanders

import java.time.LocalTime
import java.util.Locale

/**
 * Official Animal Crossing: New Horizons 2.0 baseline daily wake/sleep schedule for a villager,
 * strictly determined by their personality type.
 */
data class VillagerDailySchedule(
    val wakeHour: Int,
    val wakeMinute: Int,
    val sleepHour: Int,
    val sleepMinute: Int,
) {
    val wakeMinutesOfDay: Int
        get() = wakeHour * 60 + wakeMinute

    val sleepMinutesOfDay: Int
        get() = sleepHour * 60 + sleepMinute

    /** True when bedtime wraps past midnight (e.g. 09:00 -> 03:30 or 06:00 -> 00:00). */
    val crossesMidnight: Boolean
        get() = sleepMinutesOfDay <= wakeMinutesOfDay

    fun isAwakeAt(time: LocalTime): Boolean {
        val currentMinutes = time.hour * 60 + time.minute
        return if (crossesMidnight) {
            currentMinutes >= wakeMinutesOfDay || currentMinutes < sleepMinutesOfDay
        } else {
            currentMinutes in wakeMinutesOfDay until sleepMinutesOfDay
        }
    }

    /** Returns a copy shifted by [offsetHours] (-1 for Early Bird, +1 for Night Owl). */
    fun withHourOffset(offsetHours: Int): VillagerDailySchedule {
        if (offsetHours == 0) return this
        return copy(
            wakeHour = Math.floorMod(wakeHour + offsetHours, 24),
            sleepHour = Math.floorMod(sleepHour + offsetHours, 24),
        )
    }

    fun formatWake24h(): String = formatTime24h(wakeHour, wakeMinute)

    fun formatSleep24h(): String = formatTime24h(sleepHour, sleepMinute)

    private fun formatTime24h(hour: Int, minute: Int): String =
        String.format(Locale.ROOT, "%02d:%02d", hour, minute)
}

object VillagerSchedule {
    private val schedulesByPersonality: Map<String, VillagerDailySchedule> = mapOf(
        "normal" to VillagerDailySchedule(wakeHour = 6, wakeMinute = 0, sleepHour = 0, sleepMinute = 0),
        "jock" to VillagerDailySchedule(wakeHour = 6, wakeMinute = 30, sleepHour = 0, sleepMinute = 30),
        "peppy" to VillagerDailySchedule(wakeHour = 7, wakeMinute = 0, sleepHour = 1, sleepMinute = 30),
        "smug" to VillagerDailySchedule(wakeHour = 7, wakeMinute = 0, sleepHour = 2, sleepMinute = 0),
        "lazy" to VillagerDailySchedule(wakeHour = 8, wakeMinute = 0, sleepHour = 23, sleepMinute = 0),
        "snooty" to VillagerDailySchedule(wakeHour = 8, wakeMinute = 30, sleepHour = 2, sleepMinute = 30),
        "cranky" to VillagerDailySchedule(wakeHour = 9, wakeMinute = 0, sleepHour = 3, sleepMinute = 30),
        "big sister" to VillagerDailySchedule(wakeHour = 9, wakeMinute = 30, sleepHour = 3, sleepMinute = 0),
        "sisterly" to VillagerDailySchedule(wakeHour = 9, wakeMinute = 30, sleepHour = 3, sleepMinute = 0),
    )

    fun forPersonality(personalityEn: String?): VillagerDailySchedule? {
        val key = personalityEn?.trim()?.lowercase(Locale.ROOT) ?: return null
        return schedulesByPersonality[key]
    }
}
