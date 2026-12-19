package com.devil.acnhandbook.contentsync

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.Locale
import kotlin.io.path.extension
import kotlin.io.path.name
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/**
 * Content tool for the Android asset tree.
 *
 * Sync mode copies the JSON snapshot and the WebP assets from the Vue repository into
 * `core/data/src/main/assets` and writes `content-manifest.json` with SHA-256 hashes.
 *
 * Verify mode (used by CI) re-decodes the assets through the production models and checks manifest
 * counts, unique IDs, image existence and cross file references.
 *
 * Sync:
 *   content-sync --json <src/data> --images <public/assets> --assets <core/data/src/main/assets>
 *                --commit <sha> [--repo <owner/name>] [--skip-images]
 * Verify:
 *   content-sync --verify --assets <core/data/src/main/assets>
 */
fun main(args: Array<String>) {
    val options = Options.parse(args)
    if (options.verify) {
        verifyContent(options.assets)
        return
    }
    syncContent(options)
}

private fun syncContent(options: Options) {
    val jsonSource = requireNotNull(options.json) { "--json is required when syncing" }
    val commit = requireNotNull(options.commit) { "--commit is required when syncing" }
    val jsonOut = options.assets.resolve("content")
    Files.createDirectories(jsonOut)

    val files = mutableMapOf<String, String>()
    val counts = mutableMapOf<String, Int>()

    DIRECT_COPY.forEach { fileName ->
        val source = jsonSource.resolve(fileName)
        require(Files.exists(source)) { "missing content file: $source" }
        val target = jsonOut.resolve(fileName)
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING)
        files[fileName] = "sha256-" + sha256(target)
        recordCounts(fileName, readJson(target), counts)
    }

    if (!options.skipImages) {
        val images = requireNotNull(options.images) { "--images is required when syncing images" }
        require(Files.exists(images)) { "missing image directory: $images" }
        val targetRoot = options.assets.resolve("images")
        var copied = 0
        Files.walk(images).use { stream ->
            stream.filter { Files.isRegularFile(it) && it.extension == "webp" }.forEach { image ->
                val relative = images.relativize(image)
                val target = targetRoot.resolve(relative.toString())
                Files.createDirectories(target.parent)
                Files.copy(image, target, StandardCopyOption.REPLACE_EXISTING)
                copied++
            }
        }
        counts["images"] = copied
        println("copied $copied webp images")
    }

    val manifest = buildJsonObject {
        put("contentVersion", CONTENT_VERSION)
        put("sourceRepo", options.repo)
        put("sourceCommit", commit)
        putJsonObject("counts") {
            counts.toSortedMap().forEach { (key, value) -> put(key, value) }
        }
        putJsonObject("files") {
            files.toSortedMap().forEach { (key, value) -> put(key, value) }
        }
    }
    Files.writeString(
        jsonOut.resolve("content-manifest.json"),
        PRETTY_JSON.encodeToString(JsonObject.serializer(), manifest) + "\n",
    )

    println("content synced to $jsonOut")
    counts.toSortedMap().forEach { (key, value) -> println("  $key = $value") }
}

private const val CONTENT_VERSION = 1

private val PRETTY_JSON = Json { prettyPrint = true }

private val DIRECT_COPY = listOf(
    "villagers.json",
    "npcs.json",
    "critters.json",
    "artworks.json",
    "fossils.json",
    "songs.json",
    "cooking.json",
    "event-guide.json",
    "npc-flow.json",
    "villager-flow.json",
    "npc-access.json",
    "phenotypes.json",
    "flowers.json",
    "scientific-names.json",
    "cooking-groups.json",
    com.devil.acnhandbook.model.ContentFiles.VILLAGER_META,
)

private fun recordCounts(fileName: String, element: JsonElement, counts: MutableMap<String, Int>) {
    when (fileName) {
        "cooking.json" -> {
            val obj = element as JsonObject
            counts["recipes"] = (obj["recipes"] as? JsonArray)?.size ?: 0
            counts["ingredients"] = (obj["ingredients"] as? JsonArray)?.size ?: 0
            counts["plantIngredients"] = (obj["plantIngredients"] as? JsonArray)?.size ?: 0
        }
        "event-guide.json" -> {
            val obj = element as JsonObject
            counts["festivals"] = (obj["festivals"] as? JsonArray)?.size ?: 0
            counts["shoppingItems"] = (obj["shoppingItems"] as? JsonArray)?.size ?: 0
            counts["requestGroups"] = (obj["requestGroups"] as? JsonArray)?.size ?: 0
        }
        "npc-flow.json" -> {
            val obj = element as JsonObject
            counts["npcPhases"] = (obj["phases"] as? JsonArray)?.size ?: 0
        }
        "villager-flow.json" -> {
            val obj = element as JsonObject
            counts["villagerPhases"] = (obj["phases"] as? JsonArray)?.size ?: 0
        }
        "flowers.json" -> {
            val obj = element as JsonObject
            counts["flowerSpecies"] = (obj["species"] as? JsonObject)?.size ?: 0
        }
        "npc-access.json", "phenotypes.json", "scientific-names.json", "cooking-groups.json",
        com.devil.acnhandbook.model.ContentFiles.VILLAGER_META -> {
            counts[fileName.substringBefore(".json")] = (element as JsonObject).size
        }
        else -> {
            counts[fileName.substringBefore(".json")] = (element as JsonArray).size
        }
    }
}

private fun readJson(path: Path): JsonElement = Json.parseToJsonElement(Files.readString(path))

internal fun sha256(path: Path): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val raw = Files.readAllBytes(path)
    // Normalize CRLF to LF so content-manifest hashes are identical across Windows and Linux checkouts.
    val normalized = ByteArray(raw.size)
    var length = 0
    var i = 0
    while (i < raw.size) {
        if (raw[i] == '\r'.code.toByte() && i + 1 < raw.size && raw[i + 1] == '\n'.code.toByte()) {
            i++
            continue
        }
        normalized[length++] = raw[i++]
    }
    digest.update(normalized, 0, length)
    return digest.digest().joinToString("") { "%02x".format(Locale.US, it) }
}

private data class Options(
    val assets: Path,
    val verify: Boolean,
    val json: Path?,
    val images: Path?,
    val commit: String?,
    val repo: String,
    val skipImages: Boolean,
) {
    companion object {
        fun parse(args: Array<String>): Options {
            val values = mutableMapOf<String, String>()
            var verify = false
            var skipImages = false
            var index = 0
            while (index < args.size) {
                when (val arg = args[index]) {
                    "--verify" -> verify = true
                    "--skip-images" -> skipImages = true
                    "--json", "--images", "--assets", "--commit", "--repo" -> {
                        require(index + 1 < args.size) { "$arg needs a value" }
                        values[arg.removePrefix("--")] = args[index + 1]
                        index++
                    }
                    else -> error("unknown argument: $arg")
                }
                index++
            }

            val assets = Path.of(
                requireNotNull(values["assets"]) { "--assets is required" },
            ).toAbsolutePath()

            return Options(
                assets = assets,
                verify = verify,
                json = values["json"]?.let { Path.of(it).toAbsolutePath() },
                images = values["images"]?.let { Path.of(it).toAbsolutePath() },
                commit = values["commit"],
                repo = values["repo"] ?: "Gamma12138/acnh-island-handbook",
                skipImages = skipImages,
            )
        }
    }
}
