package com.disinidev.nyambung.feature.room

import com.disinidev.nyambung.MainDispatcherRule
import com.disinidev.nyambung.core.session.RoomEndReason
import com.disinidev.nyambung.core.session.RoomTestHarness
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RoomViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `room is opening before hosting starts`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val phone = RoomTestHarness(this).createPhone("Rina")

            val viewModel = RoomViewModel(phone.roomStateMachine)

            assertEquals(RoomUiState.Opening, viewModel.uiState.value)
        }

    @Test
    fun `host sees the pending join request`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val viewModel = RoomViewModel(host.roomStateMachine)
            backgroundScope.launchCollecting(viewModel)

            harness.requestToJoin(host, "Budi")

            val activeState = viewModel.uiState.value as RoomUiState.Active
            assertTrue(activeState.isHost)
            assertEquals("Budi", activeState.joinRequest?.displayName)
        }

    @Test
    fun `accepting a join request adds the member`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val viewModel = RoomViewModel(host.roomStateMachine)
            backgroundScope.launchCollecting(viewModel)
            val member = harness.requestToJoin(host, "Budi")

            viewModel.onAction(RoomAction.AcceptJoinRequestClicked(member.endpointId))
            harness.settle()

            val activeState = viewModel.uiState.value as RoomUiState.Active
            assertEquals(listOf("Rina", "Budi"), activeState.members.map { it.displayName })
            assertEquals(null, activeState.joinRequest)
        }

    @Test
    fun `closing the room asks for confirmation first`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val viewModel = RoomViewModel(host.roomStateMachine)
            backgroundScope.launchCollecting(viewModel)

            viewModel.onAction(RoomAction.CloseRoomClicked)
            harness.settle()

            assertTrue((viewModel.uiState.value as RoomUiState.Active).showsCloseDialog)
        }

    @Test
    fun `confirming close ends in the closed state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val viewModel = RoomViewModel(host.roomStateMachine)
            backgroundScope.launchCollecting(viewModel)

            viewModel.onAction(RoomAction.CloseRoomClicked)
            viewModel.onAction(RoomAction.CloseRoomConfirmed)
            harness.settle()

            assertEquals(RoomUiState.Closed, viewModel.uiState.value)
        }

    @Test
    fun `member sees the room ended when the host closes it`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.joinRoom(host, "Budi")
            val viewModel = RoomViewModel(member.roomStateMachine)
            backgroundScope.launchCollecting(viewModel)

            host.roomStateMachine.closeRoom()
            harness.settle()

            assertEquals(RoomUiState.Ended(RoomEndReason.CLOSED_BY_HOST, wasHost = false), viewModel.uiState.value)
        }
}
