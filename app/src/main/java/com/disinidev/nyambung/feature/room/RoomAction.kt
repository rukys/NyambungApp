package com.disinidev.nyambung.feature.room

import com.disinidev.nyambung.core.transport.EndpointId

sealed interface RoomAction {
    data object CloseRoomClicked : RoomAction

    data object CloseRoomConfirmed : RoomAction

    data object CloseDialogDismissed : RoomAction

    data object LeaveClicked : RoomAction

    data class AcceptJoinRequestClicked(
        val endpointId: EndpointId,
    ) : RoomAction

    data class RejectJoinRequestClicked(
        val endpointId: EndpointId,
    ) : RoomAction

    data object BackHomeClicked : RoomAction
}
