package com.disinidev.nyambung.feature.joinconfirm

import com.disinidev.nyambung.MainDispatcherRule
import com.disinidev.nyambung.core.session.RoomEndReason
import com.disinidev.nyambung.core.session.RoomTestHarness
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class JoinConfirmViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `waiting member sees the verification code`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")

            val viewModel = JoinConfirmViewModel(member.roomStateMachine)

            val expectedCode = host.pendingJoinRequests.single().verificationCode
            assertEquals(
                JoinConfirmUiState.Waiting(RoomTestHarness.ROOM_NAME, expectedCode),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `accepted member is joined`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")
            val viewModel = JoinConfirmViewModel(member.roomStateMachine)
            backgroundScope.launch { viewModel.uiState.collect {} }

            host.roomStateMachine.acceptJoinRequest(member.endpointId)
            harness.settle()

            assertEquals(JoinConfirmUiState.Joined, viewModel.uiState.value)
        }

    @Test
    fun `rejected member sees the rejection`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")
            val viewModel = JoinConfirmViewModel(member.roomStateMachine)
            backgroundScope.launch { viewModel.uiState.collect {} }

            host.roomStateMachine.rejectJoinRequest(member.endpointId)
            harness.settle()

            assertEquals(JoinConfirmUiState.Failed(RoomEndReason.JOIN_REJECTED), viewModel.uiState.value)
        }

    @Test
    fun `cancelling closes the join screen`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val host = harness.startHostedRoom()
            val member = harness.requestToJoin(host, "Budi")
            val viewModel = JoinConfirmViewModel(member.roomStateMachine)
            backgroundScope.launch { viewModel.uiState.collect {} }

            viewModel.onAction(JoinConfirmAction.CancelClicked)
            harness.settle()

            assertEquals(JoinConfirmUiState.Closed, viewModel.uiState.value)
        }
}
