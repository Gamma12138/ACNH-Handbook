package com.devil.acnhandbook.data

import android.content.res.AssetManager
import com.devil.acnhandbook.model.SongSpectrum
import com.devil.acnhandbook.model.SongSpectrumCodec
import com.devil.acnhandbook.model.SongSpectrumManifest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface SongSpectrumDataSource {
    suspend fun loadSpectrum(songId: String): SongSpectrum?
}

internal fun interface SpectrumAssetReader {
    fun readBytes(assetPath: String): ByteArray
}

/**
 * Loads precomputed `.kks` spectrum assets on demand with a bounded LRU cache.
 * Any missing or malformed asset degrades safely to `null` instead of crashing the detail sheet.
 */
class SongSpectrumRepository internal constructor(
    private val assetReader: SpectrumAssetReader,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val maxCachedSpectra: Int = DEFAULT_MAX_CACHED,
) : SongSpectrumDataSource {

    constructor(
        assets: AssetManager,
        ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    ) : this(
        assetReader = SpectrumAssetReader { path ->
            assets.open(path).use { it.readBytes() }
        },
        ioDispatcher = ioDispatcher,
    )

    private val mutex = Mutex()
    private var cachedManifest: SongSpectrumManifest? = null
    private val lruCache = LinkedHashMap<String, SongSpectrum>(16, 0.75f, true)

    override suspend fun loadSpectrum(songId: String): SongSpectrum? {
        mutex.withLock {
            lruCache[songId]?.let { return it }
        }

        val manifest = getOrLoadManifest() ?: return null
        val entry = manifest.songs[songId] ?: return null
        val decoded = try {
            withContext(ioDispatcher) {
                val bytes = assetReader.readBytes("${SongSpectrumCodec.DIRECTORY}/${entry.file}")
                SongSpectrumCodec.decode(
                    songId = songId,
                    bytes = bytes,
                    expectedFrames = entry.frames,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            return null
        }

        return mutex.withLock {
            lruCache[songId]?.let { return@withLock it }
            lruCache[songId] = decoded
            while (lruCache.size > maxCachedSpectra) {
                val eldestKey = lruCache.entries.firstOrNull()?.key ?: break
                lruCache.remove(eldestKey)
            }
            decoded
        }
    }

    private suspend fun getOrLoadManifest(): SongSpectrumManifest? {
        mutex.withLock {
            cachedManifest?.let { return it }
        }
        val decoded = try {
            withContext(ioDispatcher) {
                val bytes = assetReader.readBytes(
                    "${SongSpectrumCodec.DIRECTORY}/${SongSpectrumCodec.MANIFEST_FILE}",
                )
                SongSpectrumCodec.decodeManifest(bytes.decodeToString())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            return null
        }

        return mutex.withLock {
            cachedManifest ?: decoded.also { cachedManifest = it }
        }
    }

    private companion object {
        const val DEFAULT_MAX_CACHED = 12
    }
}
