package com.disinidev.nyambung.core.codec

object VoiceFormat {
    const val SAMPLE_RATE_HZ = 16_000
    const val CHANNEL_COUNT = 1
    const val FRAME_DURATION_MILLIS = 20
    const val BYTES_PER_SAMPLE = 2
    private const val MILLIS_PER_SECOND = 1_000
    const val FRAME_SAMPLE_COUNT = SAMPLE_RATE_HZ * FRAME_DURATION_MILLIS / MILLIS_PER_SECOND
    const val FRAME_SIZE_BYTES = FRAME_SAMPLE_COUNT * BYTES_PER_SAMPLE
}
