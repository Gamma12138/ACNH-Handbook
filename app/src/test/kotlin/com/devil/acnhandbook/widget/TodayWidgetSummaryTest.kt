package com.devil.acnhandbook.widget

import com.devil.acnhandbook.domain.islanders.TodayBirthdayHighlight
import com.devil.acnhandbook.domain.islanders.TodayDashboardData
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.DateRule
import com.devil.acnhandbook.model.Festival
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

class TodayWidgetSummaryTest {

    private fun emptyDashboard() = TodayDashboardData(
        residentVillagers = emptyList(),
        birthdayHighlights = emptyList(),
        residentGiftGuides = emptyList(),
        urgentCritters = emptyList(),
        urgentCatchableNowCount = 0,
        urgentLeavingSoonCount = 0,
        liveFestivals = emptyList(),
        liveShoppingEvents = emptyList(),
    )

    @Test
    fun `surfaces live festival, leaving urgency, and today birthday cleanly`() {
        val dashboard = emptyDashboard().copy(
            birthdayHighlights = listOf(
                TodayBirthdayHighlight(
                    id = "player",
                    title = "你的生日",
                    iconAsset = null,
                    month = 12,
                    day = 24,
                    daysUntil = 0,
                    isPlayer = true,
                    isResident = false,
                ),
            ),
            urgentCatchableNowCount = 12,
            urgentLeavingSoonCount = 3,
            liveFestivals = listOf(
                Festival(
                    id = "toy-day",
                    name = "平安夜",
                    dateRule = DateRule(type = "fixed", start = listOf(12, 24), end = listOf(12, 24)),
                ),
            ),
        )

        val summary = buildTodayWidgetSummary(
            today = LocalDate.of(2026, 12, 24),
            hemisphere = Hemisphere.North,
            residentCount = 8,
            dashboard = dashboard,
            museumDonated = 100,
            museumTotal = 316,
            cookingLearned = 20,
            cookingTotal = 141,
        )

        assertEquals("Dec 24 · Northern", summary.dateLine)
        assertEquals("Residents 8/10", summary.residentBadge)
        assertEquals("Happy Birthday to you today!", summary.birthdayLine)
        assertTrue(summary.hasLeavingUrgent)
        assertTrue(summary.crittersLine.contains("12") && summary.crittersLine.contains("3"))
        assertEquals("Today: 平安夜", summary.bottomLine)
    }

    @Test
    fun `falls back to museum and cooking counts when no live festival`() {
        val dashboard = emptyDashboard().copy(
            birthdayHighlights = listOf(
                TodayBirthdayHighlight(
                    id = "villager-cat15",
                    title = "阿邦",
                    iconAsset = null,
                    month = 12,
                    day = 10,
                    daysUntil = 4,
                    isPlayer = false,
                    isResident = true,
                ),
            ),
            urgentCatchableNowCount = 5,
            urgentLeavingSoonCount = 0,
        )

        val summary = buildTodayWidgetSummary(
            today = LocalDate.of(2026, 12, 6),
            hemisphere = Hemisphere.South,
            residentCount = 2,
            dashboard = dashboard,
            museumDonated = 40,
            museumTotal = 316,
            cookingLearned = 12,
            cookingTotal = 141,
        )

        assertEquals("Dec 6 · Southern", summary.dateLine)
        assertEquals("阿邦's birthday · 4d", summary.birthdayLine)
        assertFalse(summary.hasLeavingUrgent)
        assertEquals("5 undonated critters catchable now", summary.crittersLine)
        assertEquals("Museum 40/316 · Recipes 12/141", summary.bottomLine)
    }

    @Test
    fun `uses singular forms for tomorrow birthday and single critter`() {
        val dashboard = emptyDashboard().copy(
            birthdayHighlights = listOf(
                TodayBirthdayHighlight(
                    id = "villager-cat15",
                    title = "阿邦",
                    iconAsset = null,
                    month = 12,
                    day = 10,
                    daysUntil = 1,
                    isPlayer = false,
                    isResident = true,
                ),
            ),
            urgentCatchableNowCount = 1,
            urgentLeavingSoonCount = 0,
        )

        val summary = buildTodayWidgetSummary(
            today = LocalDate.of(2026, 12, 9),
            hemisphere = Hemisphere.North,
            residentCount = 1,
            dashboard = dashboard,
            museumDonated = 10,
            museumTotal = 316,
            cookingLearned = 5,
            cookingTotal = 141,
        )

        assertEquals("阿邦's birthday tomorrow", summary.birthdayLine)
        assertEquals("1 undonated critter catchable now", summary.crittersLine)
    }

    @Test
    fun `handles no upcoming birthdays gracefully`() {
        val summary = buildTodayWidgetSummary(
            today = LocalDate.of(2026, 7, 1),
            hemisphere = Hemisphere.North,
            residentCount = 0,
            dashboard = emptyDashboard(),
            museumDonated = 0,
            museumTotal = 316,
            cookingLearned = 0,
            cookingTotal = 141,
        )

        assertEquals("No upcoming villager birthdays", summary.birthdayLine)
        assertFalse(summary.hasLeavingUrgent)
    }
}
