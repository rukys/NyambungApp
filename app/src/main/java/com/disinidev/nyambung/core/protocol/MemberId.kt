package com.disinidev.nyambung.core.protocol

@JvmInline
value class MemberId(
    val value: Int,
) {
    init {
        require(value in 0..MAX_VALUE) { "MemberId must fit in one unsigned byte." }
    }

    val isHost: Boolean
        get() = value == HOST_VALUE

    companion object {
        const val MAX_VALUE = 255
        private const val HOST_VALUE = 0
        val HOST = MemberId(HOST_VALUE)
    }
}
