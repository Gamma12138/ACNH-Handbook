package com.devil.acnhandbook.data

import android.content.res.AssetManager
import com.devil.acnhandbook.model.AppLanguage
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.ContentFiles
import com.devil.acnhandbook.model.ContentManifest
import com.devil.acnhandbook.model.localized
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface ContentDataSource {
    val activeLocaleKey: StateFlow<String>
        get() = DEFAULT_LOCALE_FLOW

    fun setLocale(localeKey: String) = Unit

    fun observeCatalog(): Flow<ContentCatalog> = flow { emit(loadCatalog()) }

    suspend fun loadCatalog(): ContentCatalog

    suspend fun loadCatalog(localeKey: String): ContentCatalog = loadCatalog()

    suspend fun loadBaseCatalog(): ContentCatalog = loadCatalog()

    suspend fun loadManifest(): ContentManifest

    companion object {
        private val DEFAULT_LOCALE_FLOW: StateFlow<String> =
            MutableStateFlow(AppLanguage.ZhHans.overlayKey!!).asStateFlow()
    }
}

/**
 * Reads the bundled snapshot from APK assets on [ioDispatcher] and decodes it once on
 * [decodeDispatcher]. Base catalog and per-locale overlays are cached in memory; calling
 * [setLocale] switches the active overlay immediately across all collectors of [observeCatalog].
 */
class ContentRepository(
    private val assets: AssetManager,
    private val decodeDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ContentDataSource {
    private val baseMutex = Mutex()
    private val manifestMutex = Mutex()
    private val overlayMutex = Mutex()

    private val _activeLocaleKey = MutableStateFlow(AppLanguage.resolveOverlayKey(Locale.getDefault()))
    override val activeLocaleKey: StateFlow<String> = _activeLocaleKey.asStateFlow()

    @Volatile
    private var baseCatalog: ContentCatalog? = null

    @Volatile
    private var cachedManifest: ContentManifest? = null

    @Volatile
    private var cachedLocalized: Pair<String, ContentCatalog>? = null

    override fun setLocale(localeKey: String) {
        val normalized = if (localeKey in ContentFiles.SUPPORTED_LOCALES) localeKey else "en"
        _activeLocaleKey.value = normalized
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCatalog(): Flow<ContentCatalog> = activeLocaleKey.flatMapLatest { localeKey ->
        flow { emit(loadCatalog(localeKey)) }
    }

    override suspend fun loadCatalog(): ContentCatalog = loadCatalog(_activeLocaleKey.value)

    override suspend fun loadCatalog(localeKey: String): ContentCatalog {
        val normalized = if (localeKey in ContentFiles.SUPPORTED_LOCALES) localeKey else "en"
        cachedLocalized?.takeIf { it.first == normalized }?.let { return it.second }
        val base = loadBaseCatalog()
        return overlayMutex.withLock {
            cachedLocalized?.takeIf { it.first == normalized }?.let { return@withLock it.second }
            val overlayPath = "${ContentFiles.DIRECTORY}/${ContentFiles.overlayPath(normalized)}"
            val rawOverlay = withContext(ioDispatcher) { readAsset(overlayPath) }
            val projected = withContext(decodeDispatcher) {
                val overlay = ContentCodec.decodeOverlay(rawOverlay)
                base.localized(overlay)
            }
            cachedLocalized = normalized to projected
            projected
        }
    }

    override suspend fun loadManifest(): ContentManifest {
        cachedManifest?.let { return it }
        return manifestMutex.withLock {
            cachedManifest?.let { return@withLock it }
            val raw = withContext(ioDispatcher) {
                readAsset("${ContentFiles.DIRECTORY}/${ContentFiles.MANIFEST}")
            }
            withContext(decodeDispatcher) {
                ContentCodec.decodeManifest(raw)
            }.also { cachedManifest = it }
        }
    }

    override suspend fun loadBaseCatalog(): ContentCatalog {
        baseCatalog?.let { return it }
        return baseMutex.withLock {
            baseCatalog?.let { return@withLock it }
            val rawFiles = withContext(ioDispatcher) { readAllCatalogFiles() }
            withContext(decodeDispatcher) {
                ContentCodec.decodeCatalog { fileName -> rawFiles.getValue(fileName) }
            }.also { baseCatalog = it }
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
