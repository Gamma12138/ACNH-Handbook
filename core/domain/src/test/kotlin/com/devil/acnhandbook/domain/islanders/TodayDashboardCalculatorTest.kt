package com.devil.acnhandbook.domain.islanders

import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.EventGuide
import com.devil.acnhandbook.model.Villager
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TodayDashboardCalculatorTest {

    @Test
    fun `prioritizes resident birthdays, gift guides, and urgent leaving critters`() {
        val resident = Villager(
            id = "villager-cat15",
            name = "阿邦",
            birthday = "12月10日",
            birthdayMonth = 12,
            birthdayDay = 10,
            colors = listOf("黑色", "灰色"),
            styles = listOf("酷", "简约"),
            icon = "villagers/cat15-icon.webp",
        )
        val nonResident = Villager(
            id = "villager-dog01",
            name = "牛奶",
            birthday = "12月8日",
            birthdayMonth = 12,
            birthdayDay = 8,
            icon = "villagers/dog01-icon.webp",
        )
        val leavingCritter = Critter(
            id = "fish-leaving",
            kind = "fish",
            num = 1,
            name = "离开鱼",
            sell = 4000,
            north = List(12) { idx -> if (idx == 11) "全天" else "" }, // Only Dec
            south = List(12) { "" },
        )
        val donatedCritter = leavingCritter.copy(id = "fish-donated", name = "已捐鱼")
        val stayingCritter = Critter(
            id = "bug-staying",
            kind = "bug",
            num = 2,
            name = "常驻虫",
            sell = 500,
            north = List(12) { "全天" },
            south = List(12) { "全天" },
        )

        val data = TodayDashboardCalculator.compute(
            today = LocalDate.of(2026, 12, 6),
            currentHour = 14,
            hemisphere = Hemisphere.North,
            residentIds = listOf(resident.id),
            playerBirthday = BirthdaySave(month = 12, day = 6),
            donatedCritterIds = setOf(donatedCritter.id),
            villagers = listOf(resident, nonResident),
            critters = listOf(leavingCritter, donatedCritter, stayingCritter),
            eventGuide = EventGuide(),
        )

        assertEquals(listOf(resident), data.residentVillagers)
        assertEquals("你的生日", data.birthdayHighlights.first().title)
        assertEquals(0, data.birthdayHighlights.first().daysUntil)
        assertTrue(data.birthdayHighlights.any { it.isResident && it.title == "阿邦" && it.daysUntil == 4 })
        assertEquals(1, data.residentGiftGuides.size)
        assertEquals("黑色 / 灰色", data.residentGiftGuides.first().colorsSummary)
        assertEquals(2, data.urgentCatchableNowCount)
        assertEquals(1, data.urgentLeavingSoonCount)
        assertEquals("fish-leaving", data.urgentCritters.first().critter.id)
    }
}
