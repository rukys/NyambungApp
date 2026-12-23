package com.disinidev.nyambung.core.protocol

enum class MessageType(
    val wireCode: Int,
) {
    AUDIO(1),
    JOIN_ACCEPTED(2),
    MEMBER_LIST(3),
    MUTE_STATE(4),
    PING(5),
    PONG(6),
    ROOM_CLOSED(7),
    ROOM_FULL(8),
    LEAVE(9),
    ;

    companion object {
        private const val WIRE_CODE_COUNT = 256

        private val typesByWireCode: Array<MessageType?> =
            arrayOfNulls<MessageType>(WIRE_CODE_COUNT).also { types ->
                entries.forEach { type -> types[type.wireCode] = type }
            }

        fun fromWireCodeOrNull(wireCode: Int): MessageType? = typesByWireCode.getOrNull(wireCode)
    }
}
