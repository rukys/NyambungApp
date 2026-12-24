package com.disinidev.nyambung.feature.createroom

sealed interface CreateRoomAction {
    data class RoomNameChanged(
        val roomName: String,
    ) : CreateRoomAction

    data object OpenRoomClicked : CreateRoomAction

    data object BackClicked : CreateRoomAction
}
