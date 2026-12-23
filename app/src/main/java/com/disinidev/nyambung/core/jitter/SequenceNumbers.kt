package com.disinidev.nyambung.core.jitter

import com.disinidev.nyambung.core.protocol.PacketLayout

object SequenceNumbers {
    private const val HALF_RANGE = PacketLayout.SEQUENCE_NUMBER_MODULO / 2
    private const val SEQUENCE_NUMBER_MASK = PacketLayout.SEQUENCE_NUMBER_MODULO - 1

    fun distance(
        from: Int,
        to: Int,
    ): Int {
        val forwardDistance = (to - from) and SEQUENCE_NUMBER_MASK
        return if (forwardDistance >=
            HALF_RANGE
        ) {
            forwardDistance - PacketLayout.SEQUENCE_NUMBER_MODULO
        } else {
            forwardDistance
        }
    }

    fun next(sequenceNumber: Int): Int = (sequenceNumber + 1) and SEQUENCE_NUMBER_MASK
}
