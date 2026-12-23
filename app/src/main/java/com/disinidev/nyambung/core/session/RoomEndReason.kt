package com.disinidev.nyambung.core.session

enum class RoomEndReason {
    CLOSED_BY_HOST,
    JOIN_REJECTED,
    ROOM_FULL,
    RECONNECT_FAILED,
    HOST_LOST,
    ERROR,
}
