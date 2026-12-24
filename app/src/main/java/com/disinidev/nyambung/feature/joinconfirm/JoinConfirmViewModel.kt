package com.disinidev.nyambung.feature.joinconfirm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disinidev.nyambung.core.session.RoomState
import com.disinidev.nyambung.core.session.RoomStateMachine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class JoinConfirmViewModel
    @Inject
    constructor(
        private val roomStateMachine: RoomStateMachine,
    ) : ViewModel() {
        val uiState: StateFlow<JoinConfirmUiState> =
            roomStateMachine.state
                .map(::uiStateFor)
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = uiStateFor(roomStateMachine.state.value),
                )

        fun onAction(action: JoinConfirmAction) {
            when (action) {
                JoinConfirmAction.CancelClicked -> roomStateMachine.cancelJoinRequest()
                JoinConfirmAction.BackHomeClicked -> roomStateMachine.dismissEndedRoom()
            }
        }

        private fun uiStateFor(roomState: RoomState): JoinConfirmUiState =
            when (roomState) {
                is RoomState.AwaitingApproval -> {
                    JoinConfirmUiState.Waiting(
                        roomName = roomState.room.roomInfo.roomName,
                        verificationCode = roomState.verificationCode,
                    )
                }

                is RoomState.Ended -> {
                    JoinConfirmUiState.Failed(roomState.reason)
                }

                is RoomState.InRoom,
                is RoomState.Reconnecting,
                -> {
                    JoinConfirmUiState.Joined
                }

                RoomState.Idle,
                is RoomState.Hosting,
                is RoomState.Discovering,
                -> {
                    JoinConfirmUiState.Closed
                }
            }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
