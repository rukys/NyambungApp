package com.disinidev.nyambung.core.session

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoomPingTest {
    @Test
    fun `member has no round trip before the first ping`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()

            harness.joinRoom(host, "Budi")

            assertNull(host.memberNamed("Budi").roundTripMillis)
        }

    @Test
    fun `host measures round trip after the ping interval`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            harness.joinRoom(host, "Budi")

            harness.advanceTimeBy(RoomConfig.PING_INTERVAL_MILLIS)

            assertEquals(0L, host.memberNamed("Budi").roundTripMillis)
        }

    @Test
    fun `host keeps pinging every interval`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            harness.joinRoom(host, "Budi")
            val sentBeforePings = host.transport.sentPayloadCount

            harness.advanceTimeBy(RoomConfig.PING_INTERVAL_MILLIS * 3)

            assertEquals(sentBeforePings + 3, host.transport.sentPayloadCount)
        }

    @Test
    fun `reconnecting member loses its round trip`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")
            harness.advanceTimeBy(RoomConfig.PING_INTERVAL_MILLIS)

            harness.network.breakConnection(host.transport, member.transport)
            harness.settle()

            assertNull(host.memberNamed("Budi").roundTripMillis)
        }

    @Test
    fun `closing the room stops pinging`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            harness.joinRoom(host, "Budi")
            host.roomStateMachine.closeRoom()
            harness.settle()
            val sentAfterClose = host.transport.sentPayloadCount

            harness.advanceTimeBy(RoomConfig.PING_INTERVAL_MILLIS * 3)

            assertEquals(sentAfterClose, host.transport.sentPayloadCount)
        }
}
