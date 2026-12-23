package com.disinidev.nyambung.core.codec

@JvmInline
value class OpusEncodeResult(
    private val rawValue: Int,
) {
    val isSuccess: Boolean
        get() = rawValue >= 0

    val encodedSizeBytes: Int
        get() {
            check(isSuccess) { "Encoding failed, so there is no encoded size." }
            return rawValue
        }

    val isDtxFrame: Boolean
        get() = isSuccess && rawValue <= DTX_FRAME_MAX_SIZE_BYTES

    val error: OpusError?
        get() = if (isSuccess) null else OpusError.fromErrorCode(rawValue)

    companion object {
        const val DTX_FRAME_MAX_SIZE_BYTES = 2
    }
}
