package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.MemberId
import com.disinidev.nyambung.core.protocol.RoomId

data class ActiveRoom(
    val roomId: RoomId,
    val roomName: String,
    val selfMemberId: MemberId,
    val members: List<Member>,
    val roomCapacity: Int,
) {
    val isHost: Boolean
        get() = selfMemberId.isHost

    val isRoomFull: Boolean
        get() = members.size >= roomCapacity

    val isMicrophoneMuted: Boolean
        get() = members.firstOrNull { it.id == selfMemberId }?.isMicrophoneMuted ?: false
}
