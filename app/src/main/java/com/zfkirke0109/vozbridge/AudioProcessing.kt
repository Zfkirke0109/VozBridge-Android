package com.zfkirke0109.vozbridge

import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class PreparedAudio(
    val samples: FloatArray,
    val signalQuality: Float,
    val rmsDb: Float,
    val clippingFraction: Float,
    val warnings: List<String>
)

object AudioProcessing {
    fun pcm16ToModelInput(
        bytes: ByteArray,
        byteCount: Int,
        inputSampleRate: Int,
        channels: Int,
        outputSampleRate: Int = 16_000
    ): PreparedAudio {
        require(byteCount in 0..bytes.size)
        require(inputSampleRate > 0)
        require(outputSampleRate > 0)
        require(channels > 0)

        val completeFrames = byteCount / (2 * channels)
        if (completeFrames == 0) {
            return PreparedAudio(FloatArray(0), 0f, -120f, 0f, listOf("No complete PCM frames"))
        }

        val mono = FloatArray(completeFrames)
        var byteIndex = 0
        var clippedSamples = 0

        for (frame in 0 until completeFrames) {
            var sum = 0f
            for (channel in 0 until channels) {
                val low = bytes[byteIndex].toInt() and 0xff
                val high = bytes[byteIndex + 1].toInt()
                val sample = ((high shl 8) or low).toShort().toInt()
                if (sample >= 32_700 || sample <= -32_700) clippedSamples++
                sum += sample / 32_768f
                byteIndex += 2
            }
            mono[frame] = (sum / channels).coerceIn(-1f, 1f)
        }

        val output = if (inputSampleRate == outputSampleRate) {
            mono
        } else {
            linearResample(mono, inputSampleRate, outputSampleRate)
        }

        var squareSum = 0.0
        for (sample in output) squareSum += sample * sample
        val rms = if (output.isEmpty()) 0.0 else sqrt(squareSum / output.size)
        val rmsDb = if (rms <= 1e-9) -120f else (20.0 * log10(rms)).toFloat()
        val clippingFraction = clippedSamples.toFloat() / max(1, completeFrames * channels)

        val warnings = mutableListOf<String>()
        if (rmsDb < -55f) warnings += "Audio is effectively silent"
        else if (rmsDb < -38f) warnings += "Audio is very quiet"
        if (clippingFraction > 0.01f) warnings += "Audio is clipping"

        val loudnessQuality = ((rmsDb + 55f) / 35f).coerceIn(0f, 1f)
        val clippingPenalty = (clippingFraction * 20f).coerceIn(0f, 0.8f)
        val signalQuality = (loudnessQuality - clippingPenalty).coerceIn(0f, 1f)

        return PreparedAudio(output, signalQuality, rmsDb, clippingFraction, warnings)
    }

    internal fun linearResample(input: FloatArray, inputRate: Int, outputRate: Int): FloatArray {
        if (input.isEmpty()) return FloatArray(0)
        if (inputRate == outputRate) return input.copyOf()

        val outputLength = max(1, ((input.size.toLong() * outputRate) / inputRate).toInt())
        val output = FloatArray(outputLength)
        val scale = inputRate.toDouble() / outputRate

        for (i in output.indices) {
            val sourcePosition = i * scale
            val left = min(input.lastIndex, sourcePosition.toInt())
            val right = min(input.lastIndex, left + 1)
            val fraction = (sourcePosition - left).toFloat()
            output[i] = input[left] * (1f - fraction) + input[right] * fraction
        }
        return output
    }
}
