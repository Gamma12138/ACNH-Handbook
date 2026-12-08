package com.devil.acnhandbook.feature.islanders

import com.devil.acnhandbook.model.Villager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.random.Random

class VillagerFlowCasePickerTest {

    private fun villager(
        id: String,
        personalityEn: String = "Normal",
    ): Villager = Villager(
        id = id,
        name = id,
        nameEn = id,
        personality = personalityEn,
        personalityEn = personalityEn,
        birthdayMonth = 1,
        birthdayDay = 1,
        icon = "images/villagers/$id.png",
        colors = listOf("Pink", "Pink"),
        styles = listOf("Simple", "Elegant"),
        favoriteSong = "K.K. House",
    )

    @Test
    fun pickDailyIsDeterministicForSameDayAndPrioritizesResidents() {
        val all = (1..20).map { villager("villager-$it") }
        val residents = setOf("villager-3", "villager-11", "villager-19")
        val day = LocalDate.of(2026, 12, 8)

        val first = VillagerFlowCasePicker.pickDaily(all, residents, day)
        val second = VillagerFlowCasePicker.pickDaily(all.reversed(), residents, day)

        assertNotNull(first)
        assertEquals(first, second)
        assertTrue(first!!.id in residents)
    }

    @Test
    fun pickDailyFallsBackToFullCatalogWhenNoResidentsMarked() {
        val all = (1..50).map { villager("villager-${it.toString().padStart(2, '0')}") }
        val picks = (1..10).map { dayOffset ->
            VillagerFlowCasePicker.pickDaily(
                allVillagers = all,
                residentIds = emptySet(),
                today = LocalDate.of(2026, 12, dayOffset),
            )?.id
        }.toSet()

        assertTrue("Expected multiple distinct daily picks across 10 days, got $picks", picks.size >= 5)
    }

    @Test
    fun pickNextRandomNeverRepeatsCurrentWhenMultipleAvailable() {
        val all = listOf(villager("a"), villager("b"), villager("c"))
        val rng = Random(42)
        var current = "a"
        repeat(20) {
            val next = VillagerFlowCasePicker.pickNextRandom(all, current, rng)
            assertNotNull(next)
            assertNotEquals(current, next!!.id)
            current = next.id
        }
    }

    @Test
    fun arrivalRouteClassifiesAllPersonalitiesAndSanrio() {
        assertEquals(VillagerArrivalRoute.SanrioAmiibo, VillagerFlowCasePicker.arrivalRoute(villager("villager-shp14", "Normal")))
        assertEquals(VillagerArrivalRoute.SanrioAmiibo, VillagerFlowCasePicker.arrivalRoute(villager("villager-rbt20", "Smug")))
        assertEquals(VillagerArrivalRoute.Starter, VillagerFlowCasePicker.arrivalRoute(villager("villager-pig17", "Big Sister")))
        assertEquals(VillagerArrivalRoute.Starter, VillagerFlowCasePicker.arrivalRoute(villager("villager-tig04", "Jock")))
        assertEquals(VillagerArrivalRoute.EarlyPlots, VillagerFlowCasePicker.arrivalRoute(villager("villager-dog06", "Lazy")))
        assertEquals(VillagerArrivalRoute.EarlyPlots, VillagerFlowCasePicker.arrivalRoute(villager("villager-squ05", "Peppy")))
        assertEquals(VillagerArrivalRoute.EarlyPlots, VillagerFlowCasePicker.arrivalRoute(villager("villager-kal02", "Normal")))
        assertEquals(VillagerArrivalRoute.FirstCampsite, VillagerFlowCasePicker.arrivalRoute(villager("villager-squ17", "Smug")))
        assertEquals(VillagerArrivalRoute.LaterInvite, VillagerFlowCasePicker.arrivalRoute(villager("villager-cat15", "Cranky")))
        assertEquals(VillagerArrivalRoute.LaterInvite, VillagerFlowCasePicker.arrivalRoute(villager("villager-der08", "Snooty")))
    }

    @Test
    fun formatDistinctListRemovesDuplicateEntries() {
        assertEquals("黑色", VillagerFlowCasePicker.formatDistinctList(listOf("黑色", "黑色")))
        assertEquals("简约/优雅", VillagerFlowCasePicker.formatDistinctList(listOf("简约", "优雅")))
    }

    @Test
    fun dailyHeroPickersRotateDeterministicallyAndFilterEventNpcs() {
        val activeNpcs = listOf(
            com.devil.acnhandbook.model.Npc(id = "npc-rco", name = "狸克", group = "active", icon = "i"),
            com.devil.acnhandbook.model.Npc(id = "npc-pyn", name = "蹦蹦", group = "active", icon = "i"),
            com.devil.acnhandbook.model.Npc(id = "npc-pkn", name = "南瓜王", group = "active", icon = "i"),
            com.devil.acnhandbook.model.Npc(id = "npc-rei", name = "铃铃鹿", group = "active", icon = "i"),
        )
        val day = LocalDate.of(2026, 12, 8)
        val npcHeroA = VillagerFlowCasePicker.pickDailyNpcHero(activeNpcs, day, isArchive = false)
        val npcHeroB = VillagerFlowCasePicker.pickDailyNpcHero(activeNpcs.reversed(), day, isArchive = false)
        assertEquals(npcHeroA, npcHeroB)

        val eventHero = VillagerFlowCasePicker.pickDailyEventNpcHero(activeNpcs, day)
        assertNotNull(eventHero)
        assertNotEquals("npc-rco", eventHero!!.id)
    }
}
