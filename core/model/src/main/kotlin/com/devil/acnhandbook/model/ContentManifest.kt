package com.devil.acnhandbook.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Content bundle metadata that ships inside the APK assets. */
@Serializable
data class ContentManifest(
    val contentVersion: Int,
    val sourceRepo: String,
    val sourceCommit: String,
    val counts: Map<String, Int> = emptyMap(),
    val files: Map<String, String> = emptyMap(),
)

/** Stable identifiers for the bundled content files. */
object ContentFiles {
    const val DIRECTORY = "content"
    const val VILLAGERS = "villagers.json"
    const val NPCS = "npcs.json"
    const val CRITTERS = "critters.json"
    const val ARTWORKS = "artworks.json"
    const val FOSSILS = "fossils.json"
    const val SONGS = "songs.json"
    const val COOKING = "cooking.json"
    const val EVENT_GUIDE = "event-guide.json"
    const val NPC_FLOW = "npc-flow.json"
    const val VILLAGER_FLOW = "villager-flow.json"
    const val NPC_ACCESS = "npc-access.json"
    const val PHENOTYPES = "phenotypes.json"
    const val FLOWERS = "flowers.json"
    const val SCIENTIFIC_NAMES = "scientific-names.json"
    const val COOKING_GROUPS = "cooking-groups.json"
    const val MANIFEST = "content-manifest.json"
}

/** A single record count as reported by [ContentManifest]. */
@Serializable
data class ContentCounts(
    @SerialName("villagers") val villagers: Int,
    @SerialName("npcs") val npcs: Int,
    @SerialName("critters") val critters: Int,
)
