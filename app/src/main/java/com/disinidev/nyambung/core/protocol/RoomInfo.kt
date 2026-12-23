package com.disinidev.nyambung.core.protocol

data class RoomInfo(
    val roomId: RoomId,
    val roomName: String,
    val memberCount: Int,
    val roomCapacity: Int,
) {
    val isRoomFull: Boolean
        get() = memberCount >= roomCapacity
}
