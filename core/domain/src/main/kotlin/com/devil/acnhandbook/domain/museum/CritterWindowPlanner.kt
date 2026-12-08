package com.devil.acnhandbook.domain.museum

import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Critter

enum class CritterWindowCategory(val wire: String) {
    Fish("fish"),
    Bug("bug"),
    Sea("sea"),
}

data class CritterTimeWindow(
    val month: Int,
    val startHour: Int,
    val endHourExclusive: Int,
    val isAllDay: Boolean,
    val critterIds: List<String>,
    val totalActiveMissingCount: Int,
    val rainOnlyCount: Int,
) {
    val durationHours: Int
        get() = when {
            isAllDay -> 24
            endHourExclusive > startHour -> endHourExclusive - startHour
            else -> (24 - startHour) + endHourExclusive
        }
}

data class CritterWindowPlan(
    val category: CritterWindowCategory,
    val hemisphere: Hemisphere,
    val totalCount: Int,
    val missingCount: Int,
    val minimalRoute: List<CritterTimeWindow>,
    val topWindows: List<CritterTimeWindow>,
)

data class CritterWindowPlanSet(
    val fish: CritterWindowPlan,
    val bug: CritterWindowPlan,
    val sea: CritterWindowPlan,
) {
    fun forCategory(category: CritterWindowCategory): CritterWindowPlan = when (category) {
        CritterWindowCategory.Fish -> fish
        CritterWindowCategory.Bug -> bug
        CritterWindowCategory.Sea -> sea
    }

    val totalMissing: Int
        get() = fish.missingCount + bug.missingCount + sea.missingCount
}

/**
 * Pure-JVM planner that scans all 12×24 (month, hour) slots for a hemisphere
 * and computes both:
 * 1) A minimal-stops greedy set-cover route to collect every remaining missing critter.
 * 2) Top highest-yield single (month, hour-range) windows for quick time-travel sessions.
 *
 * Fish, bugs, and sea creatures are always planned separately because they use distinct tools
 * and hunting loops.
 */
object CritterWindowPlanner {

    private val RAIN_ONLY_WEATHER_MARKERS = setOf(
        "仅限雨天",
        "僅限雨天",
        "Rain/snow only",
        "雨・雪の日のみ",
    )

    fun planAll(
        allCritters: List<Critter>,
        donatedIds: Set<String>,
        hemisphere: Hemisphere,
        currentMonth: Int,
        topLimit: Int = 3,
    ): CritterWindowPlanSet = CritterWindowPlanSet(
        fish = planCategory(
            allCritters = allCritters,
            donatedIds = donatedIds,
            category = CritterWindowCategory.Fish,
            hemisphere = hemisphere,
            currentMonth = currentMonth,
            topLimit = topLimit,
        ),
        bug = planCategory(
            allCritters = allCritters,
            donatedIds = donatedIds,
            category = CritterWindowCategory.Bug,
            hemisphere = hemisphere,
            currentMonth = currentMonth,
            topLimit = topLimit,
        ),
        sea = planCategory(
            allCritters = allCritters,
            donatedIds = donatedIds,
            category = CritterWindowCategory.Sea,
            hemisphere = hemisphere,
            currentMonth = currentMonth,
            topLimit = topLimit,
        ),
    )

    fun planCategory(
        allCritters: List<Critter>,
        donatedIds: Set<String>,
        category: CritterWindowCategory,
        hemisphere: Hemisphere,
        currentMonth: Int,
        topLimit: Int = 3,
    ): CritterWindowPlan {
        val categoryCritters = allCritters.filter { it.kind == category.wire }
        val missing = categoryCritters.filter { it.id !in donatedIds }
        if (missing.isEmpty()) {
            return CritterWindowPlan(
                category = category,
                hemisphere = hemisphere,
                totalCount = categoryCritters.size,
                missingCount = 0,
                minimalRoute = emptyList(),
                topWindows = emptyList(),
            )
        }

        val critterById = missing.associateBy { it.id }
        val orderById = missing.mapIndexed { index, critter -> critter.id to index }.toMap()

        // Precompute active missing critter IDs for every (month 1..12, hour 0..23) slot.
        val activeGrid: Array<Array<Set<String>>> = Array(12) { monthIndex ->
            val month = monthIndex + 1
            Array(24) { hour ->
                val active = LinkedHashSet<String>()
                for (critter in missing) {
                    if (CritterSchedule.isActive(critter, hemisphere, month, hour)) {
                        active.add(critter.id)
                    }
                }
                active
            }
        }

        val topWindows = buildTopWindows(
            activeGrid = activeGrid,
            critterById = critterById,
            orderById = orderById,
            currentMonth = currentMonth,
            limit = topLimit,
        )

        val minimalRoute = buildMinimalRoute(
            activeGrid = activeGrid,
            allMissingIds = missing.mapTo(LinkedHashSet()) { it.id },
            critterById = critterById,
            orderById = orderById,
            currentMonth = currentMonth,
        )

        return CritterWindowPlan(
            category = category,
            hemisphere = hemisphere,
            totalCount = categoryCritters.size,
            missingCount = missing.size,
            minimalRoute = minimalRoute,
            topWindows = topWindows,
        )
    }

    internal fun isRainOnly(critter: Critter): Boolean =
        critter.weather?.trim() in RAIN_ONLY_WEATHER_MARKERS

    private fun buildTopWindows(
        activeGrid: Array<Array<Set<String>>>,
        critterById: Map<String, Critter>,
        orderById: Map<String, Int>,
        currentMonth: Int,
        limit: Int,
    ): List<CritterTimeWindow> {
        if (limit <= 0) return emptyList()
        val candidates = mutableListOf<CritterTimeWindow>()
        for (monthIndex in 0 until 12) {
            val month = monthIndex + 1
            candidates += mergeMonthWindows(
                month = month,
                hourlyTargetIds = activeGrid[monthIndex],
                hourlyTotalMissing = activeGrid[monthIndex],
                critterById = critterById,
                orderById = orderById,
            )
        }
        val sorted = candidates.sortedWith(windowComparator(currentMonth))
        val picked = mutableListOf<CritterTimeWindow>()
        val usedMonths = HashSet<Int>()

        // Pass 1: pick the best window from distinct months so players see varied options.
        for (window in sorted) {
            if (picked.size >= limit) break
            if (usedMonths.add(window.month)) {
                picked += window
            }
        }
        // Pass 2: if fewer than `limit` months have missing critters, fill with distinct windows.
        if (picked.size < limit) {
            val seenKeys = picked.mapTo(HashSet()) { Triple(it.month, it.startHour, it.endHourExclusive) }
            for (window in sorted) {
                if (picked.size >= limit) break
                val key = Triple(window.month, window.startHour, window.endHourExclusive)
                if (seenKeys.add(key)) {
                    picked += window
                }
            }
        }
        return picked
    }

    private fun buildMinimalRoute(
        activeGrid: Array<Array<Set<String>>>,
        allMissingIds: Set<String>,
        critterById: Map<String, Critter>,
        orderById: Map<String, Int>,
        currentMonth: Int,
    ): List<CritterTimeWindow> {
        val uncovered = LinkedHashSet(allMissingIds)
        val route = mutableListOf<CritterTimeWindow>()
        val comparator = windowComparator(currentMonth)

        while (uncovered.isNotEmpty()) {
            var bestWindow: CritterTimeWindow? = null

            for (monthIndex in 0 until 12) {
                val month = monthIndex + 1
                val hourlyUncovered: Array<Set<String>> = Array(24) { hour ->
                    val slot = activeGrid[monthIndex][hour]
                    if (slot.isEmpty()) {
                        emptySet()
                    } else {
                        slot.filterTo(LinkedHashSet()) { it in uncovered }
                    }
                }
                val monthWindows = mergeMonthWindows(
                    month = month,
                    hourlyTargetIds = hourlyUncovered,
                    hourlyTotalMissing = activeGrid[monthIndex],
                    critterById = critterById,
                    orderById = orderById,
                )
                for (candidate in monthWindows) {
                    if (bestWindow == null || comparator.compare(candidate, bestWindow) < 0) {
                        bestWindow = candidate
                    }
                }
            }

            val chosen = bestWindow ?: break
            route += chosen
            uncovered.removeAll(chosen.critterIds.toSet())
        }

        return route
    }

    /**
     * Merges contiguous hours (including midnight wrap-around such as 21:00–04:00) within a month
     * that share the exact same non-empty target critter set.
     */
    private fun mergeMonthWindows(
        month: Int,
        hourlyTargetIds: Array<Set<String>>,
        hourlyTotalMissing: Array<Set<String>>,
        critterById: Map<String, Critter>,
        orderById: Map<String, Int>,
    ): List<CritterTimeWindow> {
        val first = hourlyTargetIds[0]
        if (first.isNotEmpty() && hourlyTargetIds.all { it == first }) {
            val orderedIds = first.sortedBy { orderById[it] ?: Int.MAX_VALUE }
            val maxTotal = hourlyTotalMissing.maxOfOrNull { it.size } ?: orderedIds.size
            return listOf(
                CritterTimeWindow(
                    month = month,
                    startHour = 0,
                    endHourExclusive = 24,
                    isAllDay = true,
                    critterIds = orderedIds,
                    totalActiveMissingCount = maxTotal,
                    rainOnlyCount = orderedIds.count { id -> critterById[id]?.let(::isRainOnly) == true },
                ),
            )
        }

        val cut = (0 until 24).firstOrNull { h ->
            hourlyTargetIds[h] != hourlyTargetIds[(h + 23) % 24]
        } ?: return emptyList()

        val result = mutableListOf<CritterTimeWindow>()
        var offset = 0
        while (offset < 24) {
            val startHour = (cut + offset) % 24
            val targetSet = hourlyTargetIds[startHour]
            var runLen = 1
            while (offset + runLen < 24 && hourlyTargetIds[(cut + offset + runLen) % 24] == targetSet) {
                runLen++
            }
            if (targetSet.isNotEmpty()) {
                val orderedIds = targetSet.sortedBy { orderById[it] ?: Int.MAX_VALUE }
                var maxTotal = orderedIds.size
                for (step in 0 until runLen) {
                    val h = (startHour + step) % 24
                    if (hourlyTotalMissing[h].size > maxTotal) {
                        maxTotal = hourlyTotalMissing[h].size
                    }
                }
                val endHourRaw = startHour + runLen
                val endHourExclusive = if (endHourRaw == 24) 24 else endHourRaw % 24
                result += CritterTimeWindow(
                    month = month,
                    startHour = startHour,
                    endHourExclusive = endHourExclusive,
                    isAllDay = runLen == 24,
                    critterIds = orderedIds,
                    totalActiveMissingCount = maxTotal,
                    rainOnlyCount = orderedIds.count { id -> critterById[id]?.let(::isRainOnly) == true },
                )
            }
            offset += runLen
        }
        return result
    }

    private fun windowComparator(currentMonth: Int): Comparator<CritterTimeWindow> =
        compareByDescending<CritterTimeWindow> { it.critterIds.size }
            .thenByDescending { it.totalActiveMissingCount }
            .thenBy { monthDistance(currentMonth, it.month) }
            .thenByDescending { it.durationHours }
            .thenByDescending { daytimeOverlapHours(it) }
            .thenBy { it.month }
            .thenBy { it.startHour }

    private fun monthDistance(currentMonth: Int, targetMonth: Int): Int {
        val safeCurrent = currentMonth.coerceIn(1, 12)
        return (targetMonth - safeCurrent + 12) % 12
    }

    private fun daytimeOverlapHours(window: CritterTimeWindow): Int {
        if (window.isAllDay) return 13
        var count = 0
        val len = window.durationHours
        for (i in 0 until len) {
            val hour = (window.startHour + i) % 24
            if (hour in 9..21) count++
        }
        return count
    }
}
