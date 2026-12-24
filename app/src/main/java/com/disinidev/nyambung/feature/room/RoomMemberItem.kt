package com.disinidev.nyambung.feature.room

data class RoomMemberItem(
    val memberId: Int,
    val displayName: String,
    val isHost: Boolean,
    val isSelf: Boolean,
    val isMicrophoneMuted: Boolean,
    val isReconnecting: Boolean,
    val roundTripMillis: Long?,
)
