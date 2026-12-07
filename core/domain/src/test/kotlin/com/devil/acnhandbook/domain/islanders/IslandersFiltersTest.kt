package com.devil.acnhandbook.domain.islanders

import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.NpcHistoryEntry
import com.devil.acnhandbook.model.Villager
import kotlin.test.Test
import kotlin.test.assertEquals

class IslandersFiltersTest {

    private val villagers = listOf(
        Villager(
            id = "villager-cat15",
            name = "阿邦",
            nameEn = "Tom",
            species = "猫",
            speciesEn = "Cat",
            gender = "男",
            genderEn = "Male",
            personality = "暴躁",
            personalityEn = "Cranky",
            hobby = "教育",
            hobbyEn = "Education",
            birthdayMonth = 12,
            birthdayDay = 10,
            catchphraseZh = "切",
            icon = "villagers/cat15-icon.webp",
        ),
        Villager(
            id = "villager-goa09",
            name = "雷姆",
            nameEn = "Sherb",
            species = "山羊",
            speciesEn = "Goat",
            gender = "男",
            genderEn = "Male",
            personality = "悠闲",
            personalityEn = "Lazy",
            hobby = "自然",
            hobbyEn = "Nature",
            birthdayMonth = 1,
            birthdayDay = 18,
            catchphraseZh = "绵绵",
            icon = "villagers/goa09-icon.webp",
        ),
    )

    private val archiveNpcs = listOf(
        Npc(
            id = "npc-blk",
            name = "阿獭",
            nameEn = "Blanca",
            category = "节日活动",
            group = Npc.GROUP_ARCHIVE,
            icon = "npcs/blk-icon.webp",
            archiveStatus = Npc.ARCHIVE_CAMEO,
            functionalHistory = listOf(NpcHistoryEntry("Nintendo 3DS", "New Leaf", "April Fools")),
        ),
        Npc(
            id = "npc-frl",
            name = "法利",
            nameEn = "Farley",
            category = "特殊NPC",
            group = Npc.GROUP_ARCHIVE,
            icon = "npcs/frl-icon.webp",
            archiveStatus = "absent",
            functionalHistory = listOf(NpcHistoryEntry("Nintendo 64", "Doubutsu no Mori", "Fountain")),
        ),
    )

    @Test
    fun `villager filter matches query, personality, and collected progress`() {
        val save = IslandersSave(
            met = mapOf(IslandersGroup.Villagers to listOf("villager-goa09")),
            photos = emptyMap(),
        )
        val filtered = IslandersFilters.filterVillagers(
            villagers = villagers,
            filters = VillagerFilterState(
                query = "sherb",
                personalityEn = "Lazy",
                metFilter = ProgressFilter.Collected,
            ),
            save = save,
        )
        assertEquals(listOf("villager-goa09"), filtered.map { it.id })
    }

    @Test
    fun `absent archive npcs are excluded when filtering by met or photo status`() {
        val save = IslandersSave.empty()
        val onlyMissingMet = IslandersFilters.filterNpcs(
            npcs = archiveNpcs,
            filters = NpcFilterState(metFilter = ProgressFilter.Missing),
            save = save,
            group = IslandersGroup.Archive,
        )
        assertEquals(listOf("npc-blk"), onlyMissingMet.map { it.id })

        val only3ds = IslandersFilters.filterNpcs(
            npcs = archiveNpcs,
            filters = NpcFilterState(platform = "Nintendo 3DS"),
            save = save,
            group = IslandersGroup.Archive,
        )
        assertEquals(listOf("npc-blk"), only3ds.map { it.id })
    }

    @Test
    fun `villager filter covers resident, species, gender, hobby, birthday month, and photo filters`() {
        val save = IslandersSave(
            met = mapOf(IslandersGroup.Villagers to listOf("villager-cat15", "villager-goa09")),
            photos = mapOf(IslandersGroup.Villagers to listOf("villager-cat15")),
            residents = listOf("villager-cat15"),
        )
        val matched = IslandersFilters.filterVillagers(
            villagers = villagers,
            filters = VillagerFilterState(
                speciesEn = "Cat",
                genderEn = "Male",
                hobbyEn = "Education",
                birthdayMonth = 12,
                photoFilter = ProgressFilter.Collected,
                residentFilter = ProgressFilter.Collected,
            ),
            save = save,
        )
        assertEquals(listOf("villager-cat15"), matched.map { it.id })

        val nonResidents = IslandersFilters.filterVillagers(
            villagers = villagers,
            filters = VillagerFilterState(
                photoFilter = ProgressFilter.Missing,
                residentFilter = ProgressFilter.Missing,
            ),
            save = save,
        )
        assertEquals(listOf("villager-goa09"), nonResidents.map { it.id })
    }

    @Test
    fun `archive npc filter distinguishes cameo and absent scopes`() {
        val save = IslandersSave.empty()
        val cameo = IslandersFilters.filterNpcs(
            npcs = archiveNpcs,
            filters = NpcFilterState(archiveScope = ArchiveNpcScope.Cameo),
            save = save,
            group = IslandersGroup.Archive,
        )
        val absent = IslandersFilters.filterNpcs(
            npcs = archiveNpcs,
            filters = NpcFilterState(archiveScope = ArchiveNpcScope.Absent),
            save = save,
            group = IslandersGroup.Archive,
        )
        assertEquals(listOf("npc-blk"), cameo.map { it.id })
        assertEquals(listOf("npc-frl"), absent.map { it.id })
    }
}
