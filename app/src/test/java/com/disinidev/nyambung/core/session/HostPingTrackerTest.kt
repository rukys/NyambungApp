package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.MemberId
import com.disinidev.nyambung.core.protocol.PongMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HostPingTrackerTest {
    private var nowMillis = 1_000L
    private val tracker = HostPingTracker { nowMillis }
    private val memberId = MemberId(1)

    @Test
    fun `round trip is the time between ping and pong`() {
        val ping = tracker.nextPing()
        nowMillis += 45

        val roundTripMillis = tracker.roundTripMillisOrNull(PongMessage(memberId, ping.pingSequenceNumber))

        assertEquals(45L, roundTripMillis)
    }

    @Test
    fun `pong for an unknown ping has no round trip`() {
        tracker.nextPing()

        assertNull(tracker.roundTripMillisOrNull(PongMessage(memberId, pingSequenceNumber = 99)))
    }

    @Test
    fun `only the five latest pings are tracked`() {
        val firstPing = tracker.nextPing()
        repeat(5) { tracker.nextPing() }

        assertNull(tracker.roundTripMillisOrNull(PongMessage(memberId, firstPing.pingSequenceNumber)))
    }

    @Test
    fun `sequence numbers increase by one`() {
        val firstPing = tracker.nextPing()
        val secondPing = tracker.nextPing()

        assertEquals(firstPing.pingSequenceNumber + 1, secondPing.pingSequenceNumber)
    }

    @Test
    fun `clearing forgets sent pings`() {
        val ping = tracker.nextPing()

        tracker.clear()

        assertNull(tracker.roundTripMillisOrNull(PongMessage(memberId, ping.pingSequenceNumber)))
    }
}
