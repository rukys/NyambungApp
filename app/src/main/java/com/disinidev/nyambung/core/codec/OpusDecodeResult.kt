package com.disinidev.nyambung.core.codec

@JvmInline
value class OpusDecodeResult(
    private val rawValue: Int,
) {
    val isSuccess: Boolean
        get() = rawValue >= 0

    val decodedSampleCount: Int
        get() {
            check(isSuccess) { "Decoding failed, so there is no decoded sample count." }
            return rawValue
        }

    val error: OpusError?
        get() = if (isSuccess) null else OpusError.fromErrorCode(rawValue)
}
