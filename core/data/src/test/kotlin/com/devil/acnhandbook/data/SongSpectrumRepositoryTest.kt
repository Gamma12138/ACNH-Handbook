package com.devil.acnhandbook.data

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SongSpectrumRepositoryTest {

    @Test
    fun `loads valid spectrum, caches repeat hits, and degrades safely for unknown or corrupt entries`() = runTest {
        var readCount = 0
        val manifestJson = """
            {
              "version": 1,
              "bands": 4,
              "fps": 30,
              "songs": {
                "song-ok": {
                  "file": "song-ok.kks",
                  "durationMs": 500,
                  "frames": 1,
                  "bands": 4,
                  "fps": 30
                },
                "song-bad": {
                  "file": "song-bad.kks",
                  "durationMs": 500,
                  "frames": 1,
                  "bands": 4,
                  "fps": 30
                }
              }
            }
        """.trimIndent()
        val validBytes = validKks1Bytes(bands = 4, fps = 30, frameCount = 1, durationMs = 500)
        val corruptBytes = "NOT_KKS1".encodeToByteArray()

        val repo = SongSpectrumRepository(
            assetReader = SpectrumAssetReader { path ->
                when (path) {
                    "spectra/manifest.json" -> manifestJson.encodeToByteArray()
                    "spectra/song-ok.kks" -> {
                        readCount += 1
                        validBytes
                    }
                    "spectra/song-bad.kks" -> corruptBytes
                    else -> error("missing $path")
                }
            },
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
            maxCachedSpectra = 2,
        )

        val first = repo.loadSpectrum("song-ok")
        assertNotNull(first)
        assertEquals(1, readCount)

        val second = repo.loadSpectrum("song-ok")
        assertEquals(first, second)
        assertEquals(1, readCount)

        assertNull(repo.loadSpectrum("song-missing"))
        assertNull(repo.loadSpectrum("song-bad"))
    }

    private fun validKks1Bytes(bands: Int, fps: Int, frameCount: Int, durationMs: Int): ByteArray {
        val payload = ByteArray(frameCount * bands) { idx -> (idx * 25).coerceAtMost(255).toByte() }
        val buffer = ByteBuffer.allocate(16 + payload.size).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("KKS1".encodeToByteArray())
        buffer.put(1.toByte())
        buffer.put(bands.toByte())
        buffer.put(fps.toByte())
        buffer.put(0.toByte())
        buffer.putInt(frameCount)
        buffer.putInt(durationMs)
        buffer.put(payload)
        return buffer.array()
    }
}
