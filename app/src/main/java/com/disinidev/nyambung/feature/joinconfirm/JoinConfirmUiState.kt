package com.disinidev.nyambung.feature.joinconfirm

import com.disinidev.nyambung.core.session.RoomEndReason

sealed interface JoinConfirmUiState {
    data class Waiting(
        val roomName: String,
        val verificationCode: String?,
    ) : JoinConfirmUiState

    data class Failed(
        val reason: RoomEndReason,
    ) : JoinConfirmUiState

    data object Joined : JoinConfirmUiState

    data object Closed : JoinConfirmUiState
}
