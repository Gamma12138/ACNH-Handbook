package com.devil.acnhandbook.model

import kotlinx.serialization.json.Json

/**
 * Single serialization entry point for the bundled content. Android reads the text from assets and
 * the content tool reads it from disk, both then go through this codec.
 */
object ContentCodec {
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    inline fun <reified T> decode(text: String): T = json.decodeFromString(text)

    /**
     * Decodes a whole snapshot. [read] receives a file name such as `villagers.json` and returns the
     * file contents, which lets callers feed assets, classpath resources or a temp directory.
     */
    fun decodeCatalog(read: (String) -> String): ContentCatalog = ContentCatalog(
        villagers = decode(read(ContentFiles.VILLAGERS)),
        npcs = decode(read(ContentFiles.NPCS)),
        critters = decode(read(ContentFiles.CRITTERS)),
        artworks = decode(read(ContentFiles.ARTWORKS)),
        fossils = decode(read(ContentFiles.FOSSILS)),
        songs = decode(read(ContentFiles.SONGS)),
        cooking = decode(read(ContentFiles.COOKING)),
        eventGuide = decode(read(ContentFiles.EVENT_GUIDE)),
        npcFlow = decode(read(ContentFiles.NPC_FLOW)),
        villagerFlow = decode(read(ContentFiles.VILLAGER_FLOW)),
        npcAccess = decode(read(ContentFiles.NPC_ACCESS)),
        phenotypes = decode(read(ContentFiles.PHENOTYPES)),
        flowers = decode(read(ContentFiles.FLOWERS)),
        scientificNames = decode(read(ContentFiles.SCIENTIFIC_NAMES)),
        cookingGroups = decode(read(ContentFiles.COOKING_GROUPS)),
        villagerMeta = decode(read(ContentFiles.VILLAGER_META)),
    )

    fun decodeManifest(text: String): ContentManifest = decode(text)

    fun decodeOverlay(text: String): LocalizedCatalogOverlay = decode(text)
}
