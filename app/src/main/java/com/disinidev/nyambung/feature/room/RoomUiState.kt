package com.disinidev.nyambung.feature.room

import com.disinidev.nyambung.core.session.JoinRequest
import com.disinidev.nyambung.core.session.RoomEndReason

sealed interface RoomUiState {
    data object Opening : RoomUiState

    data class Active(
        val roomName: String,
        val roomCapacity: Int,
        val isHost: Boolean,
        val isReconnecting: Boolean,
        val members: List<RoomMemberItem>,
        val joinRequest: JoinRequest?,
        val waitingJoinRequestCount: Int,
        val showsCloseDialog: Boolean,
    ) : RoomUiState

    data class Ended(
        val reason: RoomEndReason,
        val wasHost: Boolean,
    ) : RoomUiState

    data object Closed : RoomUiState
}
