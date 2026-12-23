package com.disinidev.nyambung.core.protocol

import kotlin.random.Random

class ReconnectToken(
    tokenBytes: ByteArray,
) {
    private val bytes = tokenBytes.copyOf()

    init {
        require(tokenBytes.size == SIZE_BYTES) { "ReconnectToken must be $SIZE_BYTES bytes." }
    }

    fun toByteArray(): ByteArray = bytes.copyOf()

    override fun equals(other: Any?): Boolean = other is ReconnectToken && bytes.contentEquals(other.bytes)

    override fun hashCode(): Int = bytes.contentHashCode()

    override fun toString(): String = "ReconnectToken(hidden)"

    companion object {
        const val SIZE_BYTES = 16

        fun generate(random: Random): ReconnectToken = ReconnectToken(random.nextBytes(SIZE_BYTES))
    }
}
