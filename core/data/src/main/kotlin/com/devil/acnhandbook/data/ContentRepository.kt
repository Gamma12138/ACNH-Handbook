package com.devil.acnhandbook.data

import android.content.res.AssetManager
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.ContentFiles
import com.devil.acnhandbook.model.ContentManifest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface ContentDataSource {
    suspend fun loadCatalog(): ContentCatalog
    suspend fun loadManifest(): ContentManifest
}

/**
 * Reads the bundled snapshot from APK assets on [ioDispatcher] and decodes it once on
 * [decodeDispatcher]. Content is immutable for the lifetime of the process, so results are cached.
 */
class ContentRepository(
    private val assets: AssetManager,
    private val decodeDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ContentDataSource {
    private val mutex = Mutex()

    @Volatile
    private var cachedCatalog: ContentCatalog? = null

    @Volatile
    private var cachedManifest: ContentManifest? = null

    override suspend fun loadCatalog(): ContentCatalog {
        cachedCatalog?.let { return it }
        return mutex.withLock {
            cachedCatalog?.let { return@withLock it }
            val rawFiles = withContext(ioDispatcher) { readAllCatalogFiles() }
            withContext(decodeDispatcher) {
                ContentCodec.decodeCatalog { fileName -> rawFiles.getValue(fileName) }
            }.also { cachedCatalog = it }
        }
    }

    override suspend fun loadManifest(): ContentManifest {
        cachedManifest?.let { return it }
        return mutex.withLock {
            cachedManifest?.let { return@withLock it }
            val raw = withContext(ioDispatcher) {
                readAsset("${ContentFiles.DIRECTORY}/${ContentFiles.MANIFEST}")
            }
            withContext(decodeDispatcher) {
                ContentCodec.decodeManifest(raw)
            }.also { cachedManifest = it }
        }
    }

    private fun readAllCatalogFiles(): Map<String, String> = ALL_CATALOG_FILES.associateWith { fileName ->
        readAsset("${ContentFiles.DIRECTORY}/$fileName")
    }

    private fun readAsset(path: String): String =
        assets.open(path).bufferedReader().use { it.readText() }

    private companion object {
        val ALL_CATALOG_FILES = listOf(
            ContentFiles.VILLAGERS,
            ContentFiles.NPCS,
            ContentFiles.CRITTERS,
            ContentFiles.ARTWORKS,
            ContentFiles.FOSSILS,
            ContentFiles.SONGS,
            ContentFiles.COOKING,
            ContentFiles.EVENT_GUIDE,
            ContentFiles.NPC_FLOW,
            ContentFiles.VILLAGER_FLOW,
            ContentFiles.NPC_ACCESS,
            ContentFiles.PHENOTYPES,
            ContentFiles.FLOWERS,
            ContentFiles.SCIENTIFIC_NAMES,
            ContentFiles.COOKING_GROUPS,
            ContentFiles.VILLAGER_META,
        )
    }
}
