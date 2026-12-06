package com.devil.acnhandbook.model

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SongSpectrumManifest(
    val version: Int,
    val bands: Int,
    val fps: Int,
    val sampleRate: Int = 22050,
    val generatedAt: String? = null,
    val songs: Map<String, SongSpectrumManifestEntry>,
)

@Serializable
data class SongSpectrumManifestEntry(
    val file: String,
    val nameZh: String? = null,
    val nameEn: String? = null,
    val durationMs: Int,
    val frames: Int,
    val bands: Int,
    val fps: Int,
    val source: String? = null,
)

/**
 * Decoded precomputed FFT spectrum for one K.K. song (`KKS1` format).
 *
 * `frames` stores [frameCount] * [bands] uint8 values (40 Hz .. ~10.8 kHz, -80 dB .. 0 dB mapped
 * linearly to `0..255`) in row-major order. This carries visual energy frames only, with no audio.
 */
data class SongSpectrum(
    val songId: String,
    val bands: Int,
    val fps: Int,
    val frameCount: Int,
    val durationMs: Int,
    val frames: ByteArray,
) {
    /**
     * Writes linearly interpolated normalized `0f..1f` band energies for [positionMs] into
     * [outBands] without allocating per-frame arrays.
     */
    fun sampleInterpolated(positionMs: Float, outBands: FloatArray) {
        val count = minOf(bands, outBands.size)
        if (count <= 0) return
        if (frameCount <= 0 || bands <= 0 || fps <= 0) {
            for (i in 0 until count) outBands[i] = 0f
            return
        }

        val maxFrame = (frameCount - 1).toFloat()
        val rawFrame = ((positionMs.coerceAtLeast(0f) / 1000f) * fps).coerceIn(0f, maxFrame)
        val index0 = rawFrame.toInt()
        val index1 = (index0 + 1).coerceAtMost(frameCount - 1)
        val fraction = rawFrame - index0
        val offset0 = index0 * bands
        val offset1 = index1 * bands

        for (band in 0 until count) {
            val v0 = (frames[offset0 + band].toInt() and 0xFF) / 255f
            val v1 = (frames[offset1 + band].toInt() and 0xFF) / 255f
            outBands[band] = v0 + (v1 - v0) * fraction
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SongSpectrum) return false
        return songId == other.songId &&
            bands == other.bands &&
            fps == other.fps &&
            frameCount == other.frameCount &&
            durationMs == other.durationMs &&
            frames.contentEquals(other.frames)
    }

    override fun hashCode(): Int {
        var result = songId.hashCode()
        result = 31 * result + bands
        result = 31 * result + fps
        result = 31 * result + frameCount
        result = 31 * result + durationMs
        result = 31 * result + frames.contentHashCode()
        return result
    }

    companion object {
        /**
         * Downsamples [sourceBands] (e.g. 32 bands) into [targetBars] (e.g. 5 mini bars) using
         * peak-weighted bucket aggregation so transients remain crisp.
         */
        fun aggregateBands(
            sourceBands: FloatArray,
            targetBars: Int,
            outBars: FloatArray,
        ) {
            val count = minOf(targetBars, outBars.size)
            if (count <= 0) return
            val sourceCount = sourceBands.size
            if (sourceCount <= 0) {
                for (i in 0 until count) outBars[i] = 0f
                return
            }
            for (bar in 0 until count) {
                val start = (bar * sourceCount) / count
                val end = (((bar + 1) * sourceCount) / count).coerceAtLeast(start + 1).coerceAtMost(sourceCount)
                var sum = 0f
                var peak = 0f
                for (index in start until end) {
                    val value = sourceBands[index].coerceIn(0f, 1f)
                    sum += value
                    if (value > peak) peak = value
                }
                val average = sum / (end - start).toFloat()
                outBars[bar] = (average * 0.55f + peak * 0.45f).coerceIn(0f, 1f)
            }
        }
    }
}

/**
 * Decoder and validator for `spectra/manifest.json` and `KKS1` binary files.
 *
 * Binary header (16 bytes, little-endian):
 * - 0..3: magic `"KKS1"`
 * - 4: uint8 version (must be 1)
 * - 5: uint8 bands (> 0, normally 32)
 * - 6: uint8 fps (> 0, normally 30)
 * - 7: uint8 flags (reserved, currently 0)
 * - 8..11: uint32 LE frameCount
 * - 12..15: uint32 LE durationMs
 * - 16..: `frameCount * bands` uint8 frame energies
 */
object SongSpectrumCodec {
    const val MAGIC = "KKS1"
    const val SUPPORTED_VERSION = 1
    const val HEADER_BYTES = 16
    const val DEFAULT_BANDS = 32
    const val DIRECTORY = "spectra"
    const val MANIFEST_FILE = "manifest.json"

    private val json = Json { ignoreUnknownKeys = true }

    fun decodeManifest(raw: String): SongSpectrumManifest {
        val manifest = json.decodeFromString(SongSpectrumManifest.serializer(), raw)
        require(manifest.version == SUPPORTED_VERSION) {
            "Unsupported spectrum manifest version: ${manifest.version}"
        }
        require(manifest.bands > 0 && manifest.fps > 0) {
            "Invalid manifest dimensions: bands=${manifest.bands} fps=${manifest.fps}"
        }
        return manifest
    }

    fun decode(
        songId: String,
        bytes: ByteArray,
        expectedFrames: Int? = null,
    ): SongSpectrum {
        require(bytes.size >= HEADER_BYTES) {
            "Spectrum file for $songId truncated: ${bytes.size} bytes < $HEADER_BYTES"
        }
        val magic = bytes.copyOfRange(0, 4).decodeToString()
        require(magic == MAGIC) {
            "Invalid spectrum magic for $songId: $magic"
        }
        val version = bytes[4].toInt() and 0xFF
        require(version == SUPPORTED_VERSION) {
            "Unsupported spectrum version for $songId: $version"
        }
        val bands = bytes[5].toInt() and 0xFF
        require(bands > 0) {
            "Invalid spectrum band count for $songId: $bands"
        }
        val fps = bytes[6].toInt() and 0xFF
        require(fps > 0) {
            "Invalid spectrum fps for $songId: $fps"
        }

        val header = ByteBuffer.wrap(bytes, 0, HEADER_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        val frameCountLong = header.getInt(8).toLong() and 0xFFFF_FFFFL
        val durationMsLong = header.getInt(12).toLong() and 0xFFFF_FFFFL
        require(frameCountLong in 1L..Int.MAX_VALUE) {
            "Invalid spectrum frameCount for $songId: $frameCountLong"
        }
        require(durationMsLong in 1L..Int.MAX_VALUE) {
            "Invalid spectrum durationMs for $songId: $durationMsLong"
        }
        val frameCount = frameCountLong.toInt()
        val durationMs = durationMsLong.toInt()

        if (expectedFrames != null) {
            require(frameCount == expectedFrames) {
                "Spectrum frameCount mismatch for $songId: header=$frameCount manifest=$expectedFrames"
            }
        }

        val expectedSize = HEADER_BYTES.toLong() + frameCountLong * bands.toLong()
        require(bytes.size.toLong() == expectedSize) {
            "Spectrum size mismatch for $songId: actual=${bytes.size} expected=$expectedSize"
        }

        return SongSpectrum(
            songId = songId,
            bands = bands,
            fps = fps,
            frameCount = frameCount,
            durationMs = durationMs,
            frames = bytes.copyOfRange(HEADER_BYTES, bytes.size),
        )
    }
}
