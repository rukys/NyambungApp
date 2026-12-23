package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.MemberId
import com.disinidev.nyambung.core.session.RoomTestHarness.Companion.HOST_NAME
import com.disinidev.nyambung.core.session.RoomTestHarness.Companion.ROOM_NAME
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomJoinTest {
    @Test
    fun `host starts a room with only the host as member`() =
        runTest {
            val harness = RoomTestHarness(this)

            val host = harness.startHostedRoom()

            val room = host.activeRoom
            assertTrue(room.isHost)
            assertEquals(ROOM_NAME, room.roomName)
            assertEquals(listOf(HOST_NAME), room.members.map { it.displayName })
            assertEquals(RoomRole.HOST, room.members.single().role)
            assertNotNull(host.transport.advertisedEndpointInfo)
        }

    @Test
    fun `member discovers the hosted room`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()

            val member = harness.startDiscovery("Budi")

            val discoveringState = member.state as RoomState.Discovering
            val discoveredRoom = discoveringState.rooms.single()
            assertEquals(host.endpointId, discoveredRoom.endpointId)
            assertEquals(ROOM_NAME, discoveredRoom.roomInfo.roomName)
            assertEquals(1, discoveredRoom.roomInfo.memberCount)
        }

    @Test
    fun `join request shows the same verification code on both phones`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()

            val member = harness.requestToJoin(host, "Budi")

            val awaitingState = member.state as RoomState.AwaitingApproval
            val joinRequest = host.pendingJoinRequests.single()
            assertEquals("Budi", joinRequest.displayName)
            assertNotNull(awaitingState.verificationCode)
            assertEquals(joinRequest.verificationCode, awaitingState.verificationCode)
        }

    @Test
    fun `accepted member enters the room and both phones see two members`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()

            val member = harness.joinRoom(host, "Budi")

            assertTrue(member.state is RoomState.InRoom)
            assertEquals(MemberId(1), member.activeRoom.selfMemberId)
            assertEquals(listOf(HOST_NAME, "Budi"), member.activeRoom.members.map { it.displayName })
            assertEquals(listOf(HOST_NAME, "Budi"), host.activeRoom.members.map { it.displayName })
            assertTrue(host.pendingJoinRequests.isEmpty())
        }

    @Test
    fun `rejected member ends with join rejected`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")

            host.roomStateMachine.rejectJoinRequest(member.endpointId)
            harness.settle()

            assertEquals(RoomState.Ended(RoomEndReason.JOIN_REJECTED), member.state)
            assertTrue(host.pendingJoinRequests.isEmpty())
            assertEquals(1, host.activeRoom.members.size)
        }

    @Test
    fun `second join request while waiting is ignored`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val otherHost = harness.startHostedRoom(hostName = "Dodi", roomName = "Kru Panggung")
            val member = harness.requestToJoin(host, "Budi")

            member.roomStateMachine.requestToJoin(otherHost.endpointId, "Budi")
            harness.settle()

            assertEquals(host.endpointId, (member.state as RoomState.AwaitingApproval).room.endpointId)
            assertTrue(otherHost.pendingJoinRequests.isEmpty())
        }

    @Test
    fun `cancelled join request disappears from the host`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")

            member.roomStateMachine.cancelJoinRequest()
            harness.settle()

            assertEquals(RoomState.Idle, member.state)
            assertTrue(host.pendingJoinRequests.isEmpty())
        }

    @Test
    fun `dismissing an ended room returns to idle`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")
            host.roomStateMachine.rejectJoinRequest(member.endpointId)
            harness.settle()

            member.roomStateMachine.dismissEndedRoom()
            harness.settle()

            assertEquals(RoomState.Idle, member.state)
        }

    @Test
    fun `join completes only after the delayed payload arrives`() =
        runTest {
            val harness = RoomTestHarness(this)
            harness.network.payloadDelayMillis = 200L
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")

            host.roomStateMachine.acceptJoinRequest(member.endpointId)
            harness.settle()
            val stateBeforeDelay = member.state
            harness.advanceTimeBy(200L)

            assertTrue(stateBeforeDelay is RoomState.AwaitingApproval)
            assertTrue(member.state is RoomState.InRoom)
        }
}
