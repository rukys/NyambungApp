package com.disinidev.nyambung.core.codec

enum class OpusError(
    val errorCode: Int,
) {
    BAD_ARGUMENT(-1),
    BUFFER_TOO_SMALL(-2),
    INTERNAL_ERROR(-3),
    INVALID_PACKET(-4),
    UNIMPLEMENTED(-5),
    INVALID_STATE(-6),
    ALLOCATION_FAILED(-7),
    UNKNOWN(Int.MIN_VALUE),
    ;

    companion object {
        fun fromErrorCode(errorCode: Int): OpusError = entries.firstOrNull { it.errorCode == errorCode } ?: UNKNOWN
    }
}
