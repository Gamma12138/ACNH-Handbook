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
        val schedules = missing.associate { it.id to CritterSchedule.scheduleFor(it, hemisphere) }
        val ranges = mutableMapOf<String, List<IntRange>>()
        val candidates = (1..12).flatMap { month ->
            val hourly = Array(24) { linkedSetOf<String>() }
            for ((id, schedule) in schedules) {
                val spec = schedule.getOrNull(month - 1).orEmpty()
                for (range in ranges.getOrPut(spec) { CritterSchedule.parseHourRanges(spec) }) {
                    for (hour in range) hourly.getOrNull(hour)?.add(id)
                }
            }
            mergeMonthWindows(month, hourly, critterById)
        }.sortedWith(windowComparator(currentMonth))

        return CritterWindowPlan(
            category = category,
            hemisphere = hemisphere,
            totalCount = categoryCritters.size,
            missingCount = missing.size,
            minimalRoute = buildMinimalRoute(candidates, critterById),
            topWindows = buildTopWindows(candidates, topLimit),
        )
    }

    internal fun isRainOnly(critter: Critter): Boolean =
        critter.weather?.trim() in RAIN_ONLY_WEATHER_MARKERS

    private fun buildTopWindows(
        sorted: List<CritterTimeWindow>,
        limit: Int,
    ): List<CritterTimeWindow> {
        if (limit <= 0) return emptyList()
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
        candidates: List<CritterTimeWindow>,
        critterById: Map<String, Critter>,
    ): List<CritterTimeWindow> {
        // Candidates are sorted by coverage first, so a subset never improves the optimum.
        val maximal = mutableListOf<CritterTimeWindow>()
        val maximalSets = mutableListOf<Set<String>>()
        for (window in candidates) {
            val idSet = window.critterIds.toHashSet()
            if (maximalSets.none { it.containsAll(idSet) }) {
                maximal += window
                maximalSets += idSet
            }
        }
        val byId = HashMap<String, MutableList<Int>>()
        maximalSets.forEachIndexed { idx, idSet ->
            for (id in idSet) {
                byId.getOrPut(id) { mutableListOf() }.add(idx)
            }
        }
        if (byId.isEmpty()) return emptyList()

        // Greedy initial solution provides a tight upper bound for branch-and-bound pruning.
        val greedyRemaining = byId.keys.toMutableSet()
        val greedyPicked = mutableListOf<Int>()
        while (greedyRemaining.isNotEmpty()) {
            var bestIdx = -1
            var bestGain = 0
            for (idx in maximalSets.indices) {
                val gain = maximalSets[idx].count { it in greedyRemaining }
                if (gain > bestGain) {
                    bestGain = gain
                    bestIdx = idx
                }
            }
            if (bestIdx < 0) break
            greedyPicked += bestIdx
            greedyRemaining.removeAll(maximalSets[bestIdx])
        }

        var bestIndices: List<Int> = greedyPicked.sorted()
        var bestSize = bestIndices.size

        fun isBetter(candidate: List<Int>, incumbent: List<Int>): Boolean {
            if (candidate.size != incumbent.size) return candidate.size < incumbent.size
            for (i in candidate.indices) {
                if (candidate[i] != incumbent[i]) return candidate[i] < incumbent[i]
            }
            return false
        }

        val current = mutableListOf<Int>()
        fun search(remaining: Set<String>) {
            if (remaining.isEmpty()) {
                val sortedCandidate = current.sorted()
                if (isBetter(sortedCandidate, bestIndices)) {
                    bestIndices = sortedCandidate
                    bestSize = sortedCandidate.size
                }
                return
            }
            if (current.size >= bestSize) return
            val rarest = remaining.minBy { byId.getValue(it).size }
            for (windowIdx in byId.getValue(rarest)) {
                val nextRemaining = remaining - maximalSets[windowIdx]
                if (nextRemaining.size == remaining.size) continue
                current.add(windowIdx)
                search(nextRemaining)
                current.removeAt(current.lastIndex)
            }
        }

        search(byId.keys)

        val uncovered = byId.keys.toMutableSet()
        return bestIndices.map { idx ->
            val window = maximal[idx]
            val newIds = window.critterIds.filter { uncovered.remove(it) }
            window.copy(
                critterIds = newIds,
                rainOnlyCount = newIds.count { isRainOnly(critterById.getValue(it)) },
            )
        }
    }

    private fun mergeMonthWindows(
        month: Int,
        hourly: Array<out Set<String>>,
        critterById: Map<String, Critter>,
    ): List<CritterTimeWindow> {
        val cut = hourly.indices.firstOrNull { hourly[it] != hourly[(it + 23) % 24] } ?: 0
        val result = mutableListOf<CritterTimeWindow>()
        var offset = 0
        while (offset < 24) {
            val start = (cut + offset) % 24
            val ids = hourly[start]
            var length = 1
            while (offset + length < 24 && hourly[(start + length) % 24] == ids) length++
            offset += length
            if (ids.isEmpty()) continue
            result += CritterTimeWindow(
                month = month,
                startHour = start,
                endHourExclusive = (start + length - 1) % 24 + 1,
                isAllDay = length == 24,
                critterIds = ids.toList(),
                totalActiveMissingCount = ids.size,
                rainOnlyCount = ids.count { isRainOnly(critterById.getValue(it)) },
            )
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
