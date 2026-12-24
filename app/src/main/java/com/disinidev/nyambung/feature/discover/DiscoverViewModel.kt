package com.disinidev.nyambung.feature.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disinidev.nyambung.core.permission.RadioRequirement
import com.disinidev.nyambung.core.permission.RadioStatusReader
import com.disinidev.nyambung.core.session.RoomState
import com.disinidev.nyambung.core.session.RoomStateMachine
import com.disinidev.nyambung.core.settings.SettingsRepository
import com.disinidev.nyambung.core.transport.EndpointId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiscoverViewModel
    @Inject
    constructor(
        private val roomStateMachine: RoomStateMachine,
        private val settingsRepository: SettingsRepository,
        radioStatusReader: RadioStatusReader,
    ) : ViewModel() {
        private var hasRequestedJoin = false

        val uiState: StateFlow<DiscoverUiState> =
            combine(roomStateMachine.state, radioStatusReader.disabledRadios) { roomState, disabledRadios ->
                uiStateFor(roomState, isBluetoothOff = RadioRequirement.BLUETOOTH in disabledRadios)
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = uiStateFor(roomStateMachine.state.value, isBluetoothOff = false),
            )

        init {
            roomStateMachine.startDiscovery()
        }

        fun onAction(action: DiscoverAction) {
            when (action) {
                is DiscoverAction.RoomClicked -> requestToJoin(action.endpointId)

                DiscoverAction.SearchAgainClicked -> roomStateMachine.startDiscovery()

                DiscoverAction.EnableBluetoothClicked,
                DiscoverAction.BackClicked,
                -> Unit
            }
        }

        override fun onCleared() {
            roomStateMachine.stopDiscovery()
            if (!hasRequestedJoin &&
                roomStateMachine.state.value is RoomState.Ended
            ) {
                roomStateMachine.dismissEndedRoom()
            }
        }

        private fun requestToJoin(endpointId: EndpointId) {
            hasRequestedJoin = true
            viewModelScope.launch {
                val displayName = settingsRepository.displayName.first().orEmpty()
                roomStateMachine.requestToJoin(endpointId, displayName)
            }
        }

        private fun uiStateFor(
            roomState: RoomState,
            isBluetoothOff: Boolean,
        ): DiscoverUiState {
            val discoveringState = roomState as? RoomState.Discovering
            return DiscoverUiState(
                rooms = discoveringState?.rooms.orEmpty(),
                showsNoRoomsHint = discoveringState?.shouldShowNoRoomsHint == true,
                isBluetoothOff = isBluetoothOff,
                hasFailed = roomState is RoomState.Ended,
                isAwaitingApproval = roomState is RoomState.AwaitingApproval,
            )
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
