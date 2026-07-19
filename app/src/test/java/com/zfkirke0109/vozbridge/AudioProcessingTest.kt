package com.zfkirke0109.vozbridge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioProcessingTest {
    @Test
    fun downmixesStereoPcm16ToMono() {
        // Frame 1: +16384 and -16384 = 0. Frame 2: +8192 and +8192 = +0.25.
        val bytes = byteArrayOf(
            0x00, 0x40, 0x00, 0xC0.toByte(),
            0x00, 0x20, 0x00, 0x20
        )
        val result = AudioProcessing.pcm16ToModelInput(bytes, bytes.size, 16_000, 2)
        assertEquals(2, result.samples.size)
        assertEquals(0f, result.samples[0], 0.0001f)
        assertEquals(0.25f, result.samples[1], 0.0001f)
    }

    @Test
    fun resamplingChangesLengthPredictably() {
        val input = FloatArray(48_000) { if (it % 2 == 0) 0.5f else -0.5f }
        val output = AudioProcessing.linearResample(input, 48_000, 16_000)
        assertEquals(16_000, output.size)
    }

    @Test
    fun silenceIsReportedHonestly() {
        val bytes = ByteArray(32_000)
        val result = AudioProcessing.pcm16ToModelInput(bytes, bytes.size, 16_000, 1)
        assertTrue(result.rmsDb < -55f)
        assertEquals(0f, result.signalQuality, 0.0001f)
    }
}
