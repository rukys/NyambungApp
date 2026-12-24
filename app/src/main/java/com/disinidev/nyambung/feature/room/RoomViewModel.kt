package com.disinidev.nyambung.feature.room

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disinidev.nyambung.core.session.ActiveRoom
import com.disinidev.nyambung.core.session.JoinRequest
import com.disinidev.nyambung.core.session.Member
import com.disinidev.nyambung.core.session.RoomState
import com.disinidev.nyambung.core.session.RoomStateMachine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class RoomViewModel
    @Inject
    constructor(
        private val roomStateMachine: RoomStateMachine,
    ) : ViewModel() {
        private val showsCloseDialog = MutableStateFlow(false)
        private var hasBeenActive = false
        private var wasHost = false

        val uiState: StateFlow<RoomUiState> =
            combine(roomStateMachine.state, showsCloseDialog, ::uiStateFor)
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = uiStateFor(roomStateMachine.state.value, showsCloseDialog = false),
                )

        fun onAction(action: RoomAction) {
            when (action) {
                RoomAction.CloseRoomClicked -> showsCloseDialog.value = true
                RoomAction.CloseDialogDismissed -> showsCloseDialog.value = false
                RoomAction.CloseRoomConfirmed -> closeRoom()
                RoomAction.LeaveClicked -> roomStateMachine.leaveRoom()
                is RoomAction.AcceptJoinRequestClicked -> roomStateMachine.acceptJoinRequest(action.endpointId)
                is RoomAction.RejectJoinRequestClicked -> roomStateMachine.rejectJoinRequest(action.endpointId)
                RoomAction.BackHomeClicked -> roomStateMachine.dismissEndedRoom()
            }
        }

        private fun closeRoom() {
            showsCloseDialog.value = false
            roomStateMachine.closeRoom()
        }

        private fun uiStateFor(
            roomState: RoomState,
            showsCloseDialog: Boolean,
        ): RoomUiState =
            when (roomState) {
                is RoomState.Hosting -> {
                    activeState(
                        room = roomState.room,
                        joinRequests = roomState.pendingJoinRequests,
                        isReconnecting = false,
                        showsCloseDialog = showsCloseDialog,
                    )
                }

                is RoomState.InRoom -> {
                    activeState(roomState.room, emptyList(), isReconnecting = false, showsCloseDialog = false)
                }

                is RoomState.Reconnecting -> {
                    activeState(roomState.room, emptyList(), isReconnecting = true, showsCloseDialog = false)
                }

                is RoomState.Ended -> {
                    RoomUiState.Ended(roomState.reason, wasHost)
                }

                RoomState.Idle,
                is RoomState.Discovering,
                is RoomState.AwaitingApproval,
                -> {
                    if (hasBeenActive) RoomUiState.Closed else RoomUiState.Opening
                }
            }

        private fun activeState(
            room: ActiveRoom,
            joinRequests: List<JoinRequest>,
            isReconnecting: Boolean,
            showsCloseDialog: Boolean,
        ): RoomUiState.Active {
            hasBeenActive = true
            wasHost = room.isHost
            return RoomUiState.Active(
                roomName = room.roomName,
                roomCapacity = room.roomCapacity,
                isHost = room.isHost,
                isReconnecting = isReconnecting,
                members = room.members.map { member -> member.toItem(room) },
                joinRequest = joinRequests.firstOrNull(),
                waitingJoinRequestCount = (joinRequests.size - 1).coerceAtLeast(0),
                showsCloseDialog = showsCloseDialog,
            )
        }

        private fun Member.toItem(room: ActiveRoom): RoomMemberItem =
            RoomMemberItem(
                memberId = id.value,
                displayName = displayName,
                isHost = id.isHost,
                isSelf = id == room.selfMemberId,
                isMicrophoneMuted = isMicrophoneMuted,
                isReconnecting = isReconnecting,
                roundTripMillis = roundTripMillis,
            )

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
