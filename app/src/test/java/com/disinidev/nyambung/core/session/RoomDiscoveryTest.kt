package com.disinidev.nyambung.core.session

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomDiscoveryTest {
    @Test
    fun `no rooms hint appears after fifteen seconds without rooms`() =
        runTest {
            val harness = RoomTestHarness(this)
            val member = harness.startDiscovery("Budi")

            harness.advanceTimeBy(RoomConfig.DISCOVERY_HINT_DELAY_MILLIS - 1)
            val isHintShownEarly = (member.state as RoomState.Discovering).shouldShowNoRoomsHint
            harness.advanceTimeBy(1)

            assertFalse(isHintShownEarly)
            assertTrue((member.state as RoomState.Discovering).shouldShowNoRoomsHint)
        }

    @Test
    fun `no rooms hint stays hidden when a room is found`() =
        runTest {
            val harness = RoomTestHarness(this)
            harness.startHostedRoom()
            val member = harness.startDiscovery("Budi")

            harness.advanceTimeBy(RoomConfig.DISCOVERY_HINT_DELAY_MILLIS)

            assertFalse((member.state as RoomState.Discovering).shouldShowNoRoomsHint)
        }

    @Test
    fun `malformed advertisement is ignored`() =
        runTest {
            val harness = RoomTestHarness(this)
            val strangeDevice = harness.network.createTransport("Strange")
            strangeDevice.startAdvertising(byteArrayOf(7, 7, 7))

            val member = harness.startDiscovery("Budi")

            assertTrue((member.state as RoomState.Discovering).rooms.isEmpty())
        }

    @Test
    fun `lost room disappears from the list`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.startDiscovery("Budi")

            harness.network.moveOutOfRange(host.transport)
            harness.settle()

            assertTrue((member.state as RoomState.Discovering).rooms.isEmpty())
        }

    @Test
    fun `stopping discovery returns to idle`() =
        runTest {
            val harness = RoomTestHarness(this)
            val member = harness.startDiscovery("Budi")

            member.roomStateMachine.stopDiscovery()
            harness.settle()

            assertEquals(RoomState.Idle, member.state)
            assertFalse(member.transport.isDiscovering)
        }

    @Test
    fun `starting discovery again keeps discovering`() =
        runTest {
            val harness = RoomTestHarness(this)
            harness.startHostedRoom()
            val member = harness.startDiscovery("Budi")

            member.roomStateMachine.startDiscovery()
            harness.settle()

            assertEquals(1, (member.state as RoomState.Discovering).rooms.size)
        }
}
