package com.disinidev.nyambung.feature.createroom

import com.disinidev.nyambung.MainDispatcherRule
import com.disinidev.nyambung.core.session.NameValidation
import com.disinidev.nyambung.core.session.RoomState
import com.disinidev.nyambung.core.session.RoomTestHarness
import com.disinidev.nyambung.core.settings.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CreateRoomViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsRepository = FakeSettingsRepository().apply { displayName.value = "Budi" }

    @Test
    fun `room name starts with the display name`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val phone = RoomTestHarness(this).createPhone("Budi")

            val viewModel = CreateRoomViewModel(settingsRepository, phone.roomStateMachine)

            assertEquals("Budi", viewModel.uiState.value.roomName)
            assertEquals(NameValidation.VALID, viewModel.uiState.value.validation)
        }

    @Test
    fun `room name is limited to thirty characters`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val phone = RoomTestHarness(this).createPhone("Budi")
            val viewModel = CreateRoomViewModel(settingsRepository, phone.roomStateMachine)

            viewModel.onAction(CreateRoomAction.RoomNameChanged("R".repeat(40)))

            assertEquals("R".repeat(30), viewModel.uiState.value.roomName)
        }

    @Test
    fun `empty room name does not open the room`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val phone = harness.createPhone("Budi")
            val viewModel = CreateRoomViewModel(settingsRepository, phone.roomStateMachine)

            viewModel.onAction(CreateRoomAction.RoomNameChanged("   "))
            viewModel.onAction(CreateRoomAction.OpenRoomClicked)
            harness.settle()

            assertFalse(viewModel.uiState.value.isOpened)
            assertTrue(viewModel.uiState.value.showsValidation)
            assertEquals(RoomState.Idle, phone.state)
        }

    @Test
    fun `opening the room starts hosting with the trimmed room name`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val harness = RoomTestHarness(this)
            val phone = harness.createPhone("Budi")
            val viewModel = CreateRoomViewModel(settingsRepository, phone.roomStateMachine)

            viewModel.onAction(CreateRoomAction.RoomNameChanged(" Touring Puncak "))
            viewModel.onAction(CreateRoomAction.OpenRoomClicked)
            harness.settle()

            assertTrue(viewModel.uiState.value.isOpened)
            assertEquals("Touring Puncak", phone.activeRoom.roomName)
            assertEquals(
                "Budi",
                phone.activeRoom.members
                    .single()
                    .displayName,
            )
        }
}
