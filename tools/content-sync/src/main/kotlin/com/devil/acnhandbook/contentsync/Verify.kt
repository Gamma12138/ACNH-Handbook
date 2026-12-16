package com.devil.acnhandbook.contentsync

import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.ContentFiles
import com.devil.acnhandbook.model.ContentManifest
import com.devil.acnhandbook.model.SongMood
import com.devil.acnhandbook.model.SongSpectrumCodec
import com.devil.acnhandbook.model.localized
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.Locale
import kotlin.io.path.exists

/**
 * Verifies the bundled snapshot: manifest counts, unique IDs, resolvable images and cross file
 * references. Runs from the `verifyContent` Gradle task and from CI.
 */
internal fun verifyContent(assets: Path) {
    val contentDir = assets.resolve("content")
    require(contentDir.exists()) { "missing content directory: $contentDir" }

    val read: (String) -> String = { name -> Files.readString(contentDir.resolve(name)) }
    val manifest: ContentManifest = ContentCodec.decodeManifest(
        read(com.devil.acnhandbook.model.ContentFiles.MANIFEST),
    )
    val catalog = ContentCodec.decodeCatalog(read)

    val problems = mutableListOf<String>()
    problems += checkManifestHashes(manifest, contentDir)
    problems += checkCounts(catalog, manifest)
    problems += checkUniqueIds(catalog)
    problems += checkImages(catalog, assets)
    problems += checkReferences(catalog)
    problems += checkSongMoods(catalog)
    problems += checkSpectra(catalog, assets)
    problems += checkI18nOverlays(catalog, contentDir)

    if (problems.isNotEmpty()) {
        val report = problems.joinToString(separator = "\n") { " - $it" }
        error("content verification failed (${problems.size} problems):\n$report")
    }

    println("content OK: version=${manifest.contentVersion} commit=${manifest.sourceCommit}")
    println("  villagers=${catalog.villagers.size} npcs=${catalog.npcs.size} critters=${catalog.critters.size}")
    println("  artworks=${catalog.artworks.size} fossils=${catalog.fossils.size} songs=${catalog.songs.size}")
    println("  recipes=${catalog.cooking.recipes.size} ingredients=${catalog.cooking.ingredients.size}")
    println("  festivals=${catalog.eventGuide.festivals.size} flowerSpecies=${catalog.flowers.species.size}")
}

private fun checkManifestHashes(manifest: ContentManifest, contentDir: Path): List<String> {
    val digest = MessageDigest.getInstance("SHA-256")
    return manifest.files.mapNotNull { (fileName, expected) ->
        val file = contentDir.resolve(fileName)
        if (!file.exists()) return@mapNotNull "$fileName: listed in manifest but missing"
        val actual = "sha256-" + digest.digest(Files.readAllBytes(file))
            .joinToString("") { "%02x".format(Locale.US, it) }
        if (actual != expected) "$fileName: sha256 mismatch (manifest=$expected, actual=$actual)" else null
    }
}

private fun checkCounts(catalog: ContentCatalog, manifest: ContentManifest): List<String> {
    val actual = mapOf(
        "villagers" to catalog.villagers.size,
        "npcs" to catalog.npcs.size,
        "critters" to catalog.critters.size,
        "artworks" to catalog.artworks.size,
        "fossils" to catalog.fossils.size,
        "songs" to catalog.songs.size,
        "recipes" to catalog.cooking.recipes.size,
        "ingredients" to catalog.cooking.ingredients.size,
        "plantIngredients" to catalog.cooking.plantIngredients.size,
        "festivals" to catalog.eventGuide.festivals.size,
        "shoppingItems" to catalog.eventGuide.shoppingItems.size,
        "requestGroups" to catalog.eventGuide.requestGroups.size,
        "flowerSpecies" to catalog.flowers.species.size,
    )
    return manifest.counts.mapNotNull { (key, expected) ->
        val found = actual[key] ?: return@mapNotNull null
        if (found != expected) "$key: manifest says $expected but decoded $found" else null
    }
}

private fun checkUniqueIds(catalog: ContentCatalog): List<String> {
    val problems = mutableListOf<String>()
    fun check(label: String, ids: List<String>) {
        val duplicates = ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        if (duplicates.isNotEmpty()) problems += "$label has duplicated ids: $duplicates"
    }
    check("villagers", catalog.villagers.map { it.id })
    check("npcs", catalog.npcs.map { it.id })
    check("critters", catalog.critters.map { it.id })
    check("artworks", catalog.artworks.map { it.id })
    check("fossils", catalog.fossils.map { it.id })
    check("songs", catalog.songs.map { it.id })
    check("recipes", catalog.cooking.recipes.map { it.id })
    check("ingredients", catalog.cooking.ingredients.map { it.id })
    check("festivals", catalog.eventGuide.festivals.map { it.id })
    check("shoppingEvents", catalog.eventGuide.shoppingEvents.map { it.id })
    check("npcFlowSteps", catalog.npcFlow.phases.flatMap { phase -> phase.steps.map { it.id } })
    return problems
}

private fun checkImages(catalog: ContentCatalog, assets: Path): List<String> {
    val missing = mutableListOf<String>()
    fun check(path: String?) {
        if (path == null) return
        val normalized = path.removePrefix("assets/").let { if (it.startsWith("images/")) it else "images/$it" }
        if (!assets.resolve(normalized).exists()) missing += normalized
    }

    catalog.villagers.forEach { check(it.icon); check(it.photo); check(it.house) }
    catalog.npcs.forEach { check(it.icon); check(it.photo) }
    catalog.artworks.forEach {
        check(it.icon)
        check(it.fakeIcon)
        check(it.detailIcon)
        check(it.fakeDetailIcon)
        it.fakeDetailIcons.forEach(::check)
    }
    catalog.fossils.forEach { check(it.icon) }
    catalog.songs.forEach { check(it.icon) }
    catalog.cooking.recipes.forEach { check(it.image) }
    catalog.cooking.ingredients.forEach { check(it.image) }
    catalog.cooking.plantIngredients.forEach { check(it.image) }
    catalog.eventGuide.festivals.forEach { festival ->
        festival.recipeGuide?.recipes?.forEach { check(it.image) }
    }

    return if (missing.isEmpty()) emptyList() else listOf(
        "${missing.size} missing images, first: ${missing.take(5)}",
    )
}

private fun checkReferences(catalog: ContentCatalog): List<String> {
    val problems = mutableListOf<String>()
    val npcs = catalog.npcs.map { it.id }.toSet()
    val villagers = catalog.villagers.map { it.id }.toSet()
    val items = catalog.eventGuide.shoppingItems.map { it.id }.toSet()

    fun checkNpcIds(label: String, ids: List<String>) {
        val unknown = ids.filterNot { it in npcs }
        if (unknown.isNotEmpty()) problems += "$label references unknown npcs: ${unknown.take(5)}"
    }

    catalog.eventGuide.festivals.forEach { checkNpcIds("festival ${it.id}", it.npcIds) }
    catalog.npcFlow.phases.forEach { phase ->
        phase.steps.forEach { checkNpcIds("npc flow step ${it.id}", it.npcIds) }
    }
    catalog.eventGuide.requestGroups.forEach { group ->
        group.requests.forEach { checkNpcIds("request ${it.id}", it.npcIds) }
    }

    catalog.npcAccess.keys.forEach { id ->
        if (id !in npcs) problems += "npc-access references unknown npc: $id"
    }

    catalog.eventGuide.shoppingEvents.forEach { event ->
        val unknown = event.itemIds.filterNot { it in items }
        if (unknown.isNotEmpty()) problems += "shopping event ${event.id} references unknown items: ${unknown.take(5)}"
    }

    val flow = catalog.villagerFlow
    flow.caseVillagerId?.let { if (it !in villagers) problems += "villager flow case references unknown villager: $it" }
    flow.heroVillagerIds.filterNot { it in villagers }.takeIf { it.isNotEmpty() }?.let {
        problems += "villager flow heroes reference unknown villagers: $it"
    }

    return problems
}

private fun checkSongMoods(catalog: ContentCatalog): List<String> =
    catalog.songs.mapNotNull { song ->
        val mood = SongMood.fromWireValue(song.mood)
        if (mood == null) {
            "song ${song.id} (${song.name}) has missing/invalid mood: ${song.mood}"
        } else {
            null
        }
    }

private fun checkSpectra(catalog: ContentCatalog, assets: Path): List<String> {
    val spectraDir = assets.resolve(SongSpectrumCodec.DIRECTORY)
    val manifestPath = spectraDir.resolve(SongSpectrumCodec.MANIFEST_FILE)
    if (!manifestPath.exists()) {
        return listOf("missing spectra manifest: $manifestPath")
    }

    val manifest = runCatching {
        SongSpectrumCodec.decodeManifest(Files.readString(manifestPath))
    }.getOrElse { error ->
        return listOf("invalid spectra manifest: ${error.message}")
    }

    val problems = mutableListOf<String>()
    val songIds = catalog.songs.map { it.id }.toSet()
    val extraManifestIds = manifest.songs.keys - songIds
    if (extraManifestIds.isNotEmpty()) {
        problems += "spectra manifest contains unknown song ids: ${extraManifestIds.take(5)}"
    }

    for (song in catalog.songs) {
        val entry = manifest.songs[song.id]
        if (entry == null) {
            problems += "spectra manifest missing entry for ${song.id}"
            continue
        }
        val kksPath = spectraDir.resolve(entry.file)
        if (!kksPath.exists()) {
            problems += "missing spectrum file for ${song.id}: ${entry.file}"
            continue
        }
        runCatching {
            val bytes = Files.readAllBytes(kksPath)
            SongSpectrumCodec.decode(
                songId = song.id,
                bytes = bytes,
                expectedFrames = entry.frames,
            )
        }.onFailure { error ->
            problems += "invalid spectrum binary for ${song.id}: ${error.message}"
        }
    }
    return problems
}

private fun checkI18nOverlays(catalog: ContentCatalog, contentDir: Path): List<String> {
    val problems = mutableListOf<String>()
    for (localeKey in ContentFiles.SUPPORTED_LOCALES) {
        val path = contentDir.resolve(ContentFiles.overlayPath(localeKey))
        if (!path.exists()) {
            problems += "missing i18n overlay for $localeKey: $path"
            continue
        }
        val overlay = runCatching {
            ContentCodec.decodeOverlay(Files.readString(path))
        }.getOrElse { error ->
            problems += "failed to decode i18n overlay $localeKey: ${error.message}"
            continue
        }
        if (overlay.locale != localeKey) {
            problems += "i18n overlay $localeKey declares wrong locale=${overlay.locale}"
        }
        fun requireKeys(bucket: String, expectedIds: Collection<String>, present: (String) -> String?) {
            val missing = expectedIds.filter { present(it).isNullOrBlank() }
            if (missing.isNotEmpty()) {
                problems += "i18n/$localeKey $bucket missing or blank (${missing.size}): ${missing.take(5)}"
            }
        }
        requireKeys("villagers", catalog.villagers.map { it.id }) { overlay.villagers[it]?.name }
        requireKeys("npcs", catalog.npcs.map { it.id }) { overlay.npcs[it]?.name }
        requireKeys("critters", catalog.critters.map { it.id }) { overlay.critters[it]?.name }
        requireKeys("artworks", catalog.artworks.map { it.id }) { overlay.artworks[it]?.name }
        requireKeys("fossils", catalog.fossils.map { it.id }) { overlay.fossils[it]?.name }
        requireKeys("songs", catalog.songs.map { it.id }) { overlay.songs[it] }
        requireKeys("recipes", catalog.cooking.recipes.map { it.id }) { overlay.recipes[it] }
        val ingredientKeys = catalog.cooking.ingredients.mapNotNull {
            (it.nameEn ?: it.canonicalNameEn)?.trim()?.lowercase(Locale.ROOT)
        }
        requireKeys("ingredients", ingredientKeys) { overlay.ingredients[it] }
        requireKeys("flowerSpecies", catalog.flowers.species.keys) { overlay.flowerSpecies[it] }
        requireKeys("flowerColors", catalog.flowers.colors.keys) { overlay.flowerColors[it] }
        requireKeys("festivals", catalog.eventGuide.festivals.map { it.id }) { overlay.festivals[it]?.name }
        requireKeys("shoppingEvents", catalog.eventGuide.shoppingEvents.map { it.id }) { overlay.shoppingEvents[it] }
        requireKeys("shoppingItems", catalog.eventGuide.shoppingItems.map { it.id }) { overlay.shoppingItems[it] }
        requireKeys("requestGroups", catalog.eventGuide.requestGroups.map { it.id }) { overlay.requestGroups[it]?.title }
        requireKeys("npcFlowPhases", catalog.npcFlow.phases.map { it.id }) { overlay.npcFlow.phases[it]?.title }
        requireKeys("npcAccess", catalog.npcAccess.keys) { overlay.npcAccess[it]?.unlock }

        // Verify projection runs cleanly without altering entity counts
        val projected = catalog.localized(overlay)
        if (projected.villagers.size != catalog.villagers.size ||
            projected.npcs.size != catalog.npcs.size ||
            projected.critters.size != catalog.critters.size
        ) {
            problems += "i18n/$localeKey projection altered catalog size"
        }
    }
    return problems
}
