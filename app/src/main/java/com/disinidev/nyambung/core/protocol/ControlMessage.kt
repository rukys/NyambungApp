package com.disinidev.nyambung.core.protocol

sealed interface ControlMessage {
    val senderId: MemberId
}

data class JoinAcceptedMessage(
    val memberId: MemberId,
    val reconnectToken: ReconnectToken,
) : ControlMessage {
    override val senderId: MemberId
        get() = MemberId.HOST
}

data class MemberListMessage(
    val members: List<MemberListEntry>,
) : ControlMessage {
    override val senderId: MemberId
        get() = MemberId.HOST
}

data class MemberListEntry(
    val memberId: MemberId,
    val displayName: String,
    val isMicrophoneMuted: Boolean,
    val isReconnecting: Boolean,
)

data class MuteStateMessage(
    override val senderId: MemberId,
    val isMicrophoneMuted: Boolean,
) : ControlMessage

data class PingMessage(
    val pingSequenceNumber: Int,
) : ControlMessage {
    override val senderId: MemberId
        get() = MemberId.HOST
}

data class PongMessage(
    override val senderId: MemberId,
    val pingSequenceNumber: Int,
) : ControlMessage

data object RoomClosedMessage : ControlMessage {
    override val senderId: MemberId
        get() = MemberId.HOST
}

data object RoomFullMessage : ControlMessage {
    override val senderId: MemberId
        get() = MemberId.HOST
}

data class LeaveMessage(
    override val senderId: MemberId,
) : ControlMessage
