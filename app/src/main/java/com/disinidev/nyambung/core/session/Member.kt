package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.MemberId

data class Member(
    val id: MemberId,
    val displayName: String,
    val isMicrophoneMuted: Boolean,
    val isReconnecting: Boolean,
    val roundTripMillis: Long? = null,
) {
    val role: RoomRole
        get() = if (id.isHost) RoomRole.HOST else RoomRole.MEMBER
}
