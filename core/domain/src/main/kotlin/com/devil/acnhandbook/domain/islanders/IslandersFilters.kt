package com.devil.acnhandbook.domain.islanders

import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.Villager
import java.util.Locale

enum class ProgressFilter {
    All,
    Collected,
    Missing,
}

data class VillagerFilterState(
    val query: String = "",
    val speciesEn: String? = null,
    val personalityEn: String? = null,
    val genderEn: String? = null,
    val hobbyEn: String? = null,
    val birthdayMonth: Int? = null,
    val metFilter: ProgressFilter = ProgressFilter.All,
    val photoFilter: ProgressFilter = ProgressFilter.All,
    val residentFilter: ProgressFilter = ProgressFilter.All,
) {
    val activeDimensionCount: Int
        get() = listOfNotNull(
            speciesEn,
            personalityEn,
            genderEn,
            hobbyEn,
            birthdayMonth,
            metFilter.takeIf { it != ProgressFilter.All },
            photoFilter.takeIf { it != ProgressFilter.All },
            residentFilter.takeIf { it != ProgressFilter.All },
        ).size

    val hasAnyFilter: Boolean get() = query.isNotBlank() || activeDimensionCount > 0
}

enum class ArchiveNpcScope {
    All,
    Cameo,
    Absent,
}

data class NpcFilterState(
    val query: String = "",
    val category: String? = null,
    val archiveScope: ArchiveNpcScope = ArchiveNpcScope.All,
    val platform: String? = null,
    val metFilter: ProgressFilter = ProgressFilter.All,
    val photoFilter: ProgressFilter = ProgressFilter.All,
) {
    val hasAnyFilter: Boolean
        get() = query.isNotBlank() ||
            category != null ||
            archiveScope != ArchiveNpcScope.All ||
            platform != null ||
            metFilter != ProgressFilter.All ||
            photoFilter != ProgressFilter.All
}

object IslandersFilters {

    fun filterVillagers(
        villagers: List<Villager>,
        filters: VillagerFilterState,
        save: IslandersSave,
    ): List<Villager> {
        val met = save.metIds(IslandersGroup.Villagers).toHashSet()
        val photos = save.photoIds(IslandersGroup.Villagers).toHashSet()
        val residents = save.residents.toHashSet()
        val query = filters.query.trim().lowercase(Locale.ROOT)
        return villagers.filter { row ->
            matchesVillagerQuery(row, query) &&
                (filters.speciesEn == null || row.speciesEn == filters.speciesEn) &&
                (filters.personalityEn == null || row.personalityEn == filters.personalityEn) &&
                (filters.genderEn == null || row.genderEn == filters.genderEn) &&
                (filters.hobbyEn == null || row.hobbyEn == filters.hobbyEn) &&
                (filters.birthdayMonth == null || row.birthdayMonth == filters.birthdayMonth) &&
                matchesProgress(row.id, met, filters.metFilter) &&
                matchesProgress(row.id, photos, filters.photoFilter) &&
                matchesProgress(row.id, residents, filters.residentFilter)
        }
    }

    fun filterNpcs(
        npcs: List<Npc>,
        filters: NpcFilterState,
        save: IslandersSave,
        group: IslandersGroup,
    ): List<Npc> {
        val met = save.metIds(group).toHashSet()
        val photos = save.photoIds(group).toHashSet()
        val query = filters.query.trim().lowercase(Locale.ROOT)
        val isArchive = group == IslandersGroup.Archive
        return npcs.filter { row ->
            if (!matchesNpcQuery(row, query)) return@filter false
            if (filters.category != null && row.category != filters.category) return@filter false
            if (isArchive) {
                val canTrack = row.archiveStatus == Npc.ARCHIVE_CAMEO
                if (!canTrack && (filters.metFilter != ProgressFilter.All || filters.photoFilter != ProgressFilter.All)) {
                    return@filter false
                }
                when (filters.archiveScope) {
                    ArchiveNpcScope.All -> Unit
                    ArchiveNpcScope.Cameo -> if (row.archiveStatus != Npc.ARCHIVE_CAMEO) return@filter false
                    ArchiveNpcScope.Absent -> if (row.archiveStatus != "absent") return@filter false
                }
                if (filters.platform != null && row.functionalHistory.none { it.platform == filters.platform }) {
                    return@filter false
                }
            }
            if (filters.photoFilter != ProgressFilter.All && !NpcPhotoSources.hasPhoto(row.id)) {
                return@filter false
            }
            matchesProgress(row.id, met, filters.metFilter) &&
                matchesProgress(row.id, photos, filters.photoFilter)
        }
    }

    private fun matchesVillagerQuery(row: Villager, query: String): Boolean {
        if (query.isEmpty()) return true
        return listOfNotNull(
            row.name,
            row.nameEn,
            row.catchphraseZh,
            row.catchphrase,
            row.favoriteSong,
            row.species,
            row.personality,
        ).any { it.lowercase(Locale.ROOT).contains(query) }
    }

    private fun matchesNpcQuery(row: Npc, query: String): Boolean {
        if (query.isEmpty()) return true
        val historyFields = row.functionalHistory.flatMap { listOf(it.platform, it.game, it.role) }
        return (listOfNotNull(
            row.name,
            row.nameEn,
            row.species,
            row.role,
            row.category,
            row.location,
            row.currentStatus,
            row.description,
        ) + historyFields).any { it.lowercase(Locale.ROOT).contains(query) }
    }

    private fun matchesProgress(id: String, ids: Set<String>, filter: ProgressFilter): Boolean = when (filter) {
        ProgressFilter.All -> true
        ProgressFilter.Collected -> id in ids
        ProgressFilter.Missing -> id !in ids
    }
}
