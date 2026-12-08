package com.devil.acnhandbook.domain.museum

import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Critter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CritterWindowPlannerTest {

    private fun monthsSpec(activeMonths: Set<Int>, timeSpec: String): List<String> =
        (1..12).map { month -> if (month in activeMonths) timeSpec else "" }

    private fun makeCritter(
        id: String,
        kind: String = "fish",
        northMonths: Set<Int>,
        timeSpec: String,
        weather: String = "全天候",
    ): Critter = Critter(
        id = id,
        kind = kind,
        num = 1,
        name = id,
        weather = weather,
        north = monthsSpec(northMonths, timeSpec),
        south = monthsSpec(northMonths.map { ((it + 5) % 12) + 1 }.toSet(), timeSpec),
    )

    @Test
    fun `merges midnight wrap around hours into a single window`() {
        val critter = makeCritter(
            id = "fish-night",
            northMonths = setOf(7),
            timeSpec = "21:00–04:00",
        )
        val plan = CritterWindowPlanner.planCategory(
            allCritters = listOf(critter),
            donatedIds = emptySet(),
            category = CritterWindowCategory.Fish,
            hemisphere = Hemisphere.North,
            currentMonth = 7,
        )

        assertEquals(1, plan.minimalRoute.size)
        val window = plan.minimalRoute.first()
        assertEquals(7, window.month)
        assertEquals(21, window.startHour)
        assertEquals(4, window.endHourExclusive)
        assertEquals(7, window.durationHours)
        assertEquals(listOf("fish-night"), window.critterIds)
    }

    @Test
    fun `minimal route covers all missing critters across disjoint seasons`() {
        val critters = listOf(
            makeCritter("f1", northMonths = setOf(7, 8), timeSpec = "16:00–09:00"),
            makeCritter("f2", northMonths = setOf(7), timeSpec = "21:00–04:00"),
            makeCritter("f3", northMonths = setOf(12), timeSpec = "09:00–16:00"),
            makeCritter("f4", northMonths = setOf(12), timeSpec = "全天", weather = "仅限雨天"),
            // Already donated — must be excluded
            makeCritter("f-donated", northMonths = setOf(3), timeSpec = "全天"),
            // Different category — must be excluded from fish plan
            makeCritter("b1", kind = "bug", northMonths = setOf(3), timeSpec = "全天"),
        )

        val plan = CritterWindowPlanner.planCategory(
            allCritters = critters,
            donatedIds = setOf("f-donated"),
            category = CritterWindowCategory.Fish,
            hemisphere = Hemisphere.North,
            currentMonth = 6,
        )

        assertEquals(5, plan.totalCount)
        assertEquals(4, plan.missingCount)
        assertEquals(2, plan.minimalRoute.size)
        val covered = plan.minimalRoute.flatMap { it.critterIds }.toSet()
        assertEquals(setOf("f1", "f2", "f3", "f4"), covered)

        val julyStop = plan.minimalRoute.first { it.month == 7 }
        assertEquals(setOf("f1", "f2"), julyStop.critterIds.toSet())
        assertEquals(21, julyStop.startHour)
        assertEquals(4, julyStop.endHourExclusive)

        val decStop = plan.minimalRoute.first { it.month == 12 }
        assertEquals(setOf("f3", "f4"), decStop.critterIds.toSet())
        assertEquals(1, decStop.rainOnlyCount)
    }

    @Test
    fun `prefers current month when coverage counts tie`() {
        val critter = makeCritter(
            id = "sea-1",
            kind = "sea",
            northMonths = setOf(3, 8, 11),
            timeSpec = "全天",
        )
        val plan = CritterWindowPlanner.planCategory(
            allCritters = listOf(critter),
            donatedIds = emptySet(),
            category = CritterWindowCategory.Sea,
            hemisphere = Hemisphere.North,
            currentMonth = 8,
        )

        assertEquals(1, plan.minimalRoute.size)
        assertEquals(8, plan.minimalRoute.first().month)
        assertTrue(plan.minimalRoute.first().isAllDay)
        assertEquals(listOf(8, 11, 3), plan.topWindows.map { it.month })
    }

    @Test
    fun `returns empty plans when category is fully donated`() {
        val critters = listOf(
            makeCritter("b1", kind = "bug", northMonths = setOf(6), timeSpec = "全天"),
        )
        val plan = CritterWindowPlanner.planCategory(
            allCritters = critters,
            donatedIds = setOf("b1"),
            category = CritterWindowCategory.Bug,
            hemisphere = Hemisphere.North,
            currentMonth = 6,
        )

        assertEquals(1, plan.totalCount)
        assertEquals(0, plan.missingCount)
        assertTrue(plan.minimalRoute.isEmpty())
        assertTrue(plan.topWindows.isEmpty())
    }

    @Test
    fun `respects southern hemisphere month offset`() {
        val critter = makeCritter(
            id = "f-summer",
            northMonths = setOf(7), // South becomes month 1
            timeSpec = "09:00–16:00",
        )
        val southPlan = CritterWindowPlanner.planCategory(
            allCritters = listOf(critter),
            donatedIds = emptySet(),
            category = CritterWindowCategory.Fish,
            hemisphere = Hemisphere.South,
            currentMonth = 12,
        )

        assertEquals(1, southPlan.minimalRoute.size)
        assertEquals(1, southPlan.minimalRoute.first().month)
    }
}
