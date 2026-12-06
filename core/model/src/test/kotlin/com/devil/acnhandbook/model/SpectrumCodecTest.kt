package com.devil.acnhandbook.model

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.Test

class SpectrumCodecTest {

    @Test
    fun `decodes valid KKS1 bytes including unsigned 255 values and interpolates frames`() {
        val raw = buildKks1(
            magic = "KKS1",
            version = 1,
            bands = 4,
            fps = 10,
            frameCount = 2,
            durationMs = 200,
            payload = byteArrayOf(
                0, 85, 170.toByte(), 255.toByte(),
                255.toByte(), 170.toByte(), 85, 0,
            ),
        )

        val spectrum = SongSpectrumCodec.decode("song-test", raw, expectedFrames = 2)
        assertEquals(4, spectrum.bands)
        assertEquals(10, spectrum.fps)
        assertEquals(2, spectrum.frameCount)
        assertEquals(200, spectrum.durationMs)

        val bands = FloatArray(4)
        // Frame 0 starts at 0ms, Frame 1 starts at 100ms (10 fps -> 100ms/frame); 50ms is exact midpoint.
        spectrum.sampleInterpolated(50f, bands)
        assertEquals(0.5f, bands[0], 0.01f)
        assertEquals(0.5f, bands[1], 0.01f)
        assertEquals(0.5f, bands[2], 0.01f)
        assertEquals(0.5f, bands[3], 0.01f)
    }

    @Test
    fun `aggregates 32 bands into 5 mini bars using peak and average weighting`() {
        val source = FloatArray(32) { idx -> if (idx == 0) 1.0f else 0f }
        val bars = FloatArray(5)
        SongSpectrum.aggregateBands(source, 5, bars)

        // Bucket 0 covers indices 0..5 (6 items): avg = 1/6, peak = 1.0 -> 0.55*(1/6) + 0.45*1 = 0.5417
        assertEquals(0.5417f, bars[0], 0.01f)
        assertEquals(0f, bars[1], 0.001f)
    }

    @Test
    fun `rejects bad magic version length and manifest frame mismatch`() {
        val badMagic = buildKks1(magic = "NOPE", payload = ByteArray(4))
        assertFailsWith<IllegalArgumentException> { SongSpectrumCodec.decode("s", badMagic) }

        val badVersion = buildKks1(version = 2, payload = ByteArray(4))
        assertFailsWith<IllegalArgumentException> { SongSpectrumCodec.decode("s", badVersion) }

        val truncated = buildKks1(frameCount = 2, bands = 4, payload = ByteArray(4))
        assertFailsWith<IllegalArgumentException> { SongSpectrumCodec.decode("s", truncated) }

        val mismatchFrames = buildKks1(frameCount = 1, bands = 4, payload = ByteArray(4))
        assertFailsWith<IllegalArgumentException> {
            SongSpectrumCodec.decode("s", mismatchFrames, expectedFrames = 3)
        }
    }

    @Test
    fun `maps wire mood values cleanly`() {
        assertEquals(SongMood.Good, SongMood.fromWireValue("good"))
        assertEquals(SongMood.HiddenRequest, SongMood.fromWireValue("hidden_request"))
        assertEquals(null, SongMood.fromWireValue("unknown_mood"))
    }

    private fun buildKks1(
        magic: String = "KKS1",
        version: Int = 1,
        bands: Int = 4,
        fps: Int = 30,
        frameCount: Int = 1,
        durationMs: Int = 1000,
        payload: ByteArray,
    ): ByteArray {
        val buffer = ByteBuffer.allocate(16 + payload.size).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put(magic.encodeToByteArray())
        buffer.put(version.toByte())
        buffer.put(bands.toByte())
        buffer.put(fps.toByte())
        buffer.put(0.toByte())
        buffer.putInt(frameCount)
        buffer.putInt(durationMs)
        buffer.put(payload)
        return buffer.array()
    }
}
