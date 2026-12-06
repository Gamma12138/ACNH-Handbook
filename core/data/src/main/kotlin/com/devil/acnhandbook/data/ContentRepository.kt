package com.devil.acnhandbook.data

import android.content.res.AssetManager
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.ContentFiles
import com.devil.acnhandbook.model.ContentManifest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface ContentDataSource {
    suspend fun loadCatalog(): ContentCatalog
    suspend fun loadManifest(): ContentManifest
}

/**
 * Reads the bundled snapshot from APK assets and decodes it once off the main thread. Content is
 * immutable for the lifetime of the process, so the decoded catalog is cached.
 */
class ContentRepository(
    private val assets: AssetManager,
    private val decodeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ContentDataSource {
    private val mutex = Mutex()

    @Volatile
    private var cachedCatalog: ContentCatalog? = null

    val catalog: Flow<ContentCatalog> = flow { emit(loadCatalog()) }

    override suspend fun loadCatalog(): ContentCatalog {
        cachedCatalog?.let { return it }
        return mutex.withLock {
            cachedCatalog ?: withContext(decodeDispatcher) {
                ContentCodec.decodeCatalog(readContentFile)
            }.also { cachedCatalog = it }
        }
    }

    override suspend fun loadManifest(): ContentManifest = withContext(decodeDispatcher) {
        ContentCodec.decodeManifest(readAsset("${ContentFiles.DIRECTORY}/${ContentFiles.MANIFEST}"))
    }

    private val readContentFile: (String) -> String = { fileName -> readAsset("${ContentFiles.DIRECTORY}/$fileName") }

    private fun readAsset(path: String): String =
        assets.open(path).bufferedReader().use { it.readText() }
}
