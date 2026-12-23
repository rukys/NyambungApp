package com.disinidev.nyambung.debugtools.loopback

import com.disinidev.nyambung.core.codec.VoiceFormat

data class LoopbackStats(
    val processedFrameCount: Long = 0L,
    val dtxFrameCount: Long = 0L,
    val failedFrameCount: Long = 0L,
    val encodedByteCount: Long = 0L,
) {
    val averagePacketSizeBytes: Int
        get() {
            val sentFrameCount = processedFrameCount - dtxFrameCount
            return if (sentFrameCount > 0) (encodedByteCount / sentFrameCount).toInt() else 0
        }

    val averageBitrateKilobitsPerSecond: Double
        get() {
            if (processedFrameCount == 0L) return 0.0
            val durationMillis = processedFrameCount * VoiceFormat.FRAME_DURATION_MILLIS
            return encodedByteCount * Byte.SIZE_BITS.toDouble() / durationMillis
        }
}
