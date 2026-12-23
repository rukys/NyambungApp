package com.disinidev.nyambung.core.session

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomReconnectTest {
    @Test
    fun `dropped member is shown as reconnecting on both phones`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")

            harness.network.moveOutOfRange(member.transport)
            harness.settle()

            val reconnectingState = member.state as RoomState.Reconnecting
            assertEquals(RoomConfig.RECONNECT_TIMEOUT_MILLIS, reconnectingState.reconnectDeadlineMillis)
            assertTrue(host.memberNamed("Budi").isReconnecting)
        }

    @Test
    fun `member reconnects within sixty seconds with the same member id`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")
            val memberIdBeforeDrop = member.activeRoom.selfMemberId
            harness.network.moveOutOfRange(member.transport)
            harness.settle()

            harness.advanceTimeBy(30_000L)
            harness.network.moveIntoRange(member.transport)
            harness.settle()

            assertTrue(member.state is RoomState.InRoom)
            assertEquals(memberIdBeforeDrop, member.activeRoom.selfMemberId)
            assertFalse(host.memberNamed("Budi").isReconnecting)
            assertEquals(2, host.activeRoom.members.size)
            assertTrue(host.pendingJoinRequests.isEmpty())
        }

    @Test
    fun `member of a full room reconnects after a dropped connection`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val members = List(5) { harness.joinRoom(host, "Member$it") }
            val droppedMember = members.last()

            harness.network.breakConnection(host.transport, droppedMember.transport)
            harness.settle()

            assertTrue(droppedMember.state is RoomState.InRoom)
            assertTrue(host.activeRoom.members.none { it.isReconnecting })
            assertEquals(RoomConfig.FREE_ROOM_CAPACITY, host.activeRoom.members.size)
            assertNull(host.transport.advertisedEndpointInfo)
        }

    @Test
    fun `member ends with host lost when the host never comes back`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")
            harness.network.moveOutOfRange(host.transport)
            harness.settle()

            harness.advanceTimeBy(RoomConfig.RECONNECT_TIMEOUT_MILLIS)

            assertEquals(RoomState.Ended(RoomEndReason.HOST_LOST), member.state)
        }

    @Test
    fun `member ends with reconnect failed when the host is found but connecting keeps failing`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")
            harness.network.shouldFailConnectionRequests = true
            harness.network.breakConnection(host.transport, member.transport)
            harness.settle()

            harness.advanceTimeBy(RoomConfig.RECONNECT_TIMEOUT_MILLIS)

            assertEquals(RoomState.Ended(RoomEndReason.RECONNECT_FAILED), member.state)
        }

    @Test
    fun `host removes a member whose reconnect slot expires`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            harness.joinRoom(host, "Budi")
            harness.network.moveOutOfRange(host.transport)
            harness.settle()

            harness.advanceTimeBy(RoomConfig.RECONNECT_TIMEOUT_MILLIS)

            assertEquals(1, host.activeRoom.members.size)
        }

    @Test
    fun `member keeps reconnecting before the timeout`() =
        runTest {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")
            harness.network.moveOutOfRange(host.transport)
            harness.settle()

            harness.advanceTimeBy(RoomConfig.RECONNECT_TIMEOUT_MILLIS - 1)

            assertTrue(member.state is RoomState.Reconnecting)
        }
}
