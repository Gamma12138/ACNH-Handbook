package com.devil.acnhandbook.model

import kotlinx.serialization.Serializable

@Serializable
data class VillagerMeta(
    val pageSize: Int = 30,
    val statusOrders: Map<String, List<String>> = emptyMap(),
    val statusLabels: Map<String, Map<String, String>> = emptyMap(),
    val filterDefaults: Map<String, Map<String, String>> = emptyMap(),
    val fieldLabels: Map<String, Map<String, String>> = emptyMap(),
)

/**
 * A decoded content snapshot. Every list keeps the source order so the UI can render the same
 * ordering as the web version without re-sorting.
 */
@Serializable
data class ContentCatalog(
    val villagers: List<Villager>,
    val npcs: List<Npc>,
    val critters: List<Critter>,
    val artworks: List<Artwork>,
    val fossils: List<Fossil>,
    val songs: List<Song>,
    val cooking: CookingCatalog,
    val eventGuide: EventGuide,
    val npcFlow: NpcFlow,
    val villagerFlow: VillagerFlow,
    val npcAccess: Map<String, NpcAccessEntry>,
    val phenotypes: PhenotypeTable,
    val flowers: FlowerCatalog,
    val scientificNames: ScientificNameTable,
    val cookingGroups: CookingGroups,
    val villagerMeta: VillagerMeta,
) {
    val activeNpcs: List<Npc> get() = npcs.filter { it.isActive }
    val archiveNpcs: List<Npc> get() = npcs.filter { it.isArchive }
    val archiveCameoNpcs: List<Npc> get() = archiveNpcs.filter { it.archiveStatus == Npc.ARCHIVE_CAMEO }

    val villagerIds: Set<String> get() = villagers.mapTo(LinkedHashSet()) { it.id }
    val npcIds: Set<String> get() = activeNpcs.mapTo(LinkedHashSet()) { it.id }
    val archiveIds: Set<String> get() = archiveCameoNpcs.mapTo(LinkedHashSet()) { it.id }
    val critterIds: Set<String> get() = critters.mapTo(LinkedHashSet()) { it.id }
    val artworkIds: Set<String> get() = artworks.mapTo(LinkedHashSet()) { it.id }
    val fossilIds: Set<String> get() = fossils.mapTo(LinkedHashSet()) { it.id }
    val songIds: Set<String> get() = songs.mapTo(LinkedHashSet()) { it.id }
    val recipeIds: Set<String> get() = cooking.recipes.mapTo(LinkedHashSet()) { it.id }

    companion object {
        /** Used by tests and previews; a real instance always comes from assets. */
        val EMPTY = ContentCatalog(
            villagers = emptyList(),
            npcs = emptyList(),
            critters = emptyList(),
            artworks = emptyList(),
            fossils = emptyList(),
            songs = emptyList(),
            cooking = CookingCatalog(),
            eventGuide = EventGuide(),
            npcFlow = NpcFlow(),
            villagerFlow = VillagerFlow(),
            npcAccess = emptyMap(),
            phenotypes = emptyMap(),
            flowers = FlowerCatalog(),
            scientificNames = ScientificNameTable(),
            cookingGroups = CookingGroups(),
            villagerMeta = VillagerMeta(),
        )
    }
}
