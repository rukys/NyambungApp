package com.disinidev.nyambung.core.mixer

import kotlin.math.abs

class AudioMixer(
    private val frameSampleCount: Int,
) {
    private val accumulator = IntArray(frameSampleCount)
    private var sourceCount = 0

    val hasSources: Boolean
        get() = sourceCount > 0

    fun reset() {
        accumulator.fill(0)
        sourceCount = 0
    }

    fun add(pcmSamples: ShortArray) {
        require(pcmSamples.size >= frameSampleCount) { "PCM frame is shorter than the mixer frame." }
        for (sampleIndex in 0 until frameSampleCount) {
            accumulator[sampleIndex] += pcmSamples[sampleIndex]
        }
        sourceCount++
    }

    fun mixInto(outputSamples: ShortArray) {
        require(outputSamples.size >= frameSampleCount) { "Output frame is shorter than the mixer frame." }
        for (sampleIndex in 0 until frameSampleCount) {
            outputSamples[sampleIndex] = softLimit(accumulator[sampleIndex]).toShort()
        }
    }

    private fun softLimit(sample: Int): Int {
        val magnitude = abs(sample)
        if (magnitude <= LIMITER_THRESHOLD) return sample
        val excess = (magnitude - LIMITER_THRESHOLD).toLong()
        val compressedExcess = excess * LIMITER_HEADROOM / (excess + LIMITER_HEADROOM)
        val limitedMagnitude = LIMITER_THRESHOLD + compressedExcess.toInt()
        return if (sample < 0) -limitedMagnitude else limitedMagnitude
    }

    companion object {
        const val LIMITER_THRESHOLD = 24_576
        const val LIMITER_HEADROOM = Short.MAX_VALUE - LIMITER_THRESHOLD
    }
}
