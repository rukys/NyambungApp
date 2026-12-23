package com.disinidev.nyambung.core.codec

data class OpusEncoderConfig(
    val bitrateBitsPerSecond: Int = DEFAULT_BITRATE_BITS_PER_SECOND,
    val complexity: Int = DEFAULT_COMPLEXITY,
    val isDtxEnabled: Boolean = true,
) {
    companion object {
        const val DEFAULT_BITRATE_BITS_PER_SECOND = 24_000
        const val WEAK_SIGNAL_BITRATE_BITS_PER_SECOND = 16_000
        const val DEFAULT_COMPLEXITY = 5
    }
}
