package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.PacketLayout
import com.disinidev.nyambung.core.protocol.PingMessage
import com.disinidev.nyambung.core.protocol.PongMessage

internal class HostPingTracker(
    private val clock: MonotonicClock,
) {
    private var nextSequenceNumber = 0
    private val sentAtMillisBySequenceNumber = LinkedHashMap<Int, Long>()

    fun nextPing(): PingMessage {
        val sequenceNumber = nextSequenceNumber
        nextSequenceNumber = (sequenceNumber + 1) % PacketLayout.SEQUENCE_NUMBER_MODULO
        sentAtMillisBySequenceNumber.remove(sequenceNumber)
        sentAtMillisBySequenceNumber[sequenceNumber] = clock.nowMillis()
        if (sentAtMillisBySequenceNumber.size > TRACKED_PING_COUNT) {
            sentAtMillisBySequenceNumber.remove(sentAtMillisBySequenceNumber.keys.first())
        }
        return PingMessage(sequenceNumber)
    }

    fun roundTripMillisOrNull(pongMessage: PongMessage): Long? {
        val sentAtMillis = sentAtMillisBySequenceNumber[pongMessage.pingSequenceNumber] ?: return null
        return clock.nowMillis() - sentAtMillis
    }

    fun clear() {
        sentAtMillisBySequenceNumber.clear()
    }

    private companion object {
        const val TRACKED_PING_COUNT = 5
    }
}
