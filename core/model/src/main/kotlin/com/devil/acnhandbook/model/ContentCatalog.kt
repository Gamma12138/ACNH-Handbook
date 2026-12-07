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
    val activeNpcs: List<Npc> by lazy { npcs.filter { it.isActive } }
    val archiveNpcs: List<Npc> by lazy { npcs.filter { it.isArchive } }
    val archiveCameoNpcs: List<Npc> by lazy { archiveNpcs.filter { it.archiveStatus == Npc.ARCHIVE_CAMEO } }

    val villagerIds: Set<String> by lazy { villagers.mapTo(LinkedHashSet()) { it.id } }
    val npcIds: Set<String> by lazy { activeNpcs.mapTo(LinkedHashSet()) { it.id } }
    val archiveIds: Set<String> by lazy { archiveCameoNpcs.mapTo(LinkedHashSet()) { it.id } }
    val critterIds: Set<String> by lazy { critters.mapTo(LinkedHashSet()) { it.id } }
    val artworkIds: Set<String> by lazy { artworks.mapTo(LinkedHashSet()) { it.id } }
    val fossilIds: Set<String> by lazy { fossils.mapTo(LinkedHashSet()) { it.id } }
    val songIds: Set<String> by lazy { songs.mapTo(LinkedHashSet()) { it.id } }
    val recipeIds: Set<String> by lazy { cooking.recipes.mapTo(LinkedHashSet()) { it.id } }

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
