package com.devil.acnhandbook.domain.islanders

import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.DateRule
import com.devil.acnhandbook.model.EventGuide
import com.devil.acnhandbook.model.Festival
import com.devil.acnhandbook.model.ShoppingEvent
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

    @Test
    fun `handles year-end birthday wrap and hemisphere-specific live events`() {
        val janVillager = Villager(
            id = "villager-jan",
            name = "元旦邻居",
            birthday = "1月3日",
            birthdayMonth = 1,
            birthdayDay = 3,
            icon = "villagers/jan.webp",
        )
        val guide = EventGuide(
            festivals = listOf(
                Festival(
                    id = "fest-hemisphere",
                    name = "南北半球限定祭",
                    dateRule = DateRule(
                        type = "moved",
                        northern = DateRule(type = "fixed", start = listOf(12, 28), end = listOf(12, 28)),
                        southern = DateRule(type = "fixed", start = listOf(6, 28), end = listOf(6, 28)),
                    ),
                ),
                Festival(
                    id = "fest-south",
                    name = "南半球夏日祭",
                    dateRule = DateRule(
                        type = "moved",
                        northern = DateRule(type = "fixed", start = listOf(6, 28), end = listOf(6, 28)),
                        southern = DateRule(type = "fixed", start = listOf(12, 28), end = listOf(12, 28)),
                    ),
                ),
            ),
            shoppingEvents = listOf(
                ShoppingEvent(
                    id = "shop-newyear",
                    name = "跨年限定商店",
                    dateRule = DateRule(
                        type = "fixed",
                        start = listOf(12, 26),
                        end = listOf(12, 31),
                    ),
                ),
            ),
        )

        val north = TodayDashboardCalculator.compute(
            today = LocalDate.of(2026, 12, 28),
            currentHour = 10,
            hemisphere = Hemisphere.North,
            residentIds = listOf(janVillager.id),
            playerBirthday = null,
            donatedCritterIds = emptySet(),
            villagers = listOf(janVillager),
            critters = emptyList(),
            eventGuide = guide,
        )
        assertEquals(listOf("南北半球限定祭"), north.liveFestivals.map { it.name })
        assertEquals(listOf("跨年限定商店"), north.liveShoppingEvents.map { it.name })
        assertEquals(6, north.birthdayHighlights.first().daysUntil)

        val south = TodayDashboardCalculator.compute(
            today = LocalDate.of(2026, 12, 28),
            currentHour = 10,
            hemisphere = Hemisphere.South,
            residentIds = emptyList(),
            playerBirthday = null,
            donatedCritterIds = emptySet(),
            villagers = listOf(janVillager),
            critters = emptyList(),
            eventGuide = guide,
        )
        assertEquals(listOf("南半球夏日祭"), south.liveFestivals.map { it.name })
    }
}
