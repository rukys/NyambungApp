package com.disinidev.nyambung.core.session

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomCapacityTest {
    @Test
    fun `room with six people is full and hidden from discovery`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            repeat(5) { harness.joinRoom(host, "Member$it") }

            val latecomer = harness.startDiscovery("Latecomer")

            assertEquals(RoomConfig.FREE_ROOM_CAPACITY, host.activeRoom.members.size)
            assertTrue(host.activeRoom.isRoomFull)
            assertNull(host.transport.advertisedEndpointInfo)
            assertTrue((latecomer.state as RoomState.Discovering).rooms.isEmpty())
        }

    @Test
    fun `seventh person waiting for approval is turned away with room full`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            repeat(4) { harness.joinRoom(host, "Member$it") }
            val sixthPerson = harness.requestToJoin(host, "Sixth")
            val seventhPerson = harness.requestToJoin(host, "Seventh")

            host.roomStateMachine.acceptJoinRequest(sixthPerson.endpointId)
            harness.settle()

            assertTrue(sixthPerson.state is RoomState.InRoom)
            assertEquals(RoomState.Ended(RoomEndReason.ROOM_FULL), seventhPerson.state)
            assertTrue(host.pendingJoinRequests.isEmpty())
            assertEquals(RoomConfig.FREE_ROOM_CAPACITY, host.activeRoom.members.size)
        }

    @Test
    fun `room advertises again when a member leaves a full room`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val members = List(5) { harness.joinRoom(host, "Member$it") }

            members.first().roomStateMachine.leaveRoom()
            harness.settle()
            val latecomer = harness.startDiscovery("Latecomer")

            assertEquals(1, (latecomer.state as RoomState.Discovering).rooms.size)
        }
}
