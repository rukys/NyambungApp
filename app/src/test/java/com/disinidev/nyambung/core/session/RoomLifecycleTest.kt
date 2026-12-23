package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.session.RoomTestHarness.Companion.HOST_NAME
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomLifecycleTest {
    @Test
    fun `members end with closed by host when the host closes the room`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val firstMember = harness.joinRoom(host, "Budi")
            val secondMember = harness.joinRoom(host, "Sari")

            host.roomStateMachine.closeRoom()
            harness.settle()

            assertEquals(RoomState.Idle, host.state)
            assertNull(host.transport.advertisedEndpointInfo)
            assertEquals(RoomState.Ended(RoomEndReason.CLOSED_BY_HOST), firstMember.state)
            assertEquals(RoomState.Ended(RoomEndReason.CLOSED_BY_HOST), secondMember.state)
        }

    @Test
    fun `leaving member disappears from the room right away`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val leavingMember = harness.joinRoom(host, "Budi")
            val stayingMember = harness.joinRoom(host, "Sari")

            leavingMember.roomStateMachine.leaveRoom()
            harness.settle()

            assertEquals(RoomState.Idle, leavingMember.state)
            assertEquals(listOf(HOST_NAME, "Sari"), host.activeRoom.members.map { it.displayName })
            assertEquals(listOf(HOST_NAME, "Sari"), stayingMember.activeRoom.members.map { it.displayName })
        }

    @Test
    fun `leaving member does not come back as reconnecting after the grace period`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val leavingMember = harness.joinRoom(host, "Budi")
            leavingMember.roomStateMachine.leaveRoom()
            harness.settle()

            harness.advanceTimeBy(RoomConfig.DISCONNECT_GRACE_MILLIS)

            assertEquals(1, host.activeRoom.members.size)
            assertEquals(RoomState.Idle, leavingMember.state)
        }

    @Test
    fun `stopping discovery does not drop a member out of the room`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")

            member.roomStateMachine.stopDiscovery()
            member.roomStateMachine.cancelJoinRequest()
            harness.settle()

            assertTrue(member.state is RoomState.InRoom)
            assertEquals(2, host.activeRoom.members.size)
        }

    @Test
    fun `member mute is shown to the host and other members`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val mutingMember = harness.joinRoom(host, "Budi")
            val otherMember = harness.joinRoom(host, "Sari")

            mutingMember.roomStateMachine.muteMicrophone()
            harness.settle()

            assertTrue(mutingMember.activeRoom.isMicrophoneMuted)
            assertTrue(host.memberNamed("Budi").isMicrophoneMuted)
            assertTrue(otherMember.memberNamed("Budi").isMicrophoneMuted)
        }

    @Test
    fun `member unmute is shown to the host`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")
            member.roomStateMachine.muteMicrophone()
            harness.settle()

            member.roomStateMachine.unmuteMicrophone()
            harness.settle()

            assertFalse(member.activeRoom.isMicrophoneMuted)
            assertFalse(host.memberNamed("Budi").isMicrophoneMuted)
        }

    @Test
    fun `host mute is shown to members`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")

            host.roomStateMachine.muteMicrophone()
            harness.settle()

            assertTrue(host.activeRoom.isMicrophoneMuted)
            assertTrue(member.memberNamed(HOST_NAME).isMicrophoneMuted)
        }

    @Test
    fun `mute chosen while waiting for approval is sent after joining`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")
            member.roomStateMachine.muteMicrophone()
            harness.settle()

            host.roomStateMachine.acceptJoinRequest(member.endpointId)
            harness.settle()

            assertTrue(member.activeRoom.isMicrophoneMuted)
            assertTrue(host.memberNamed("Budi").isMicrophoneMuted)
        }
}
