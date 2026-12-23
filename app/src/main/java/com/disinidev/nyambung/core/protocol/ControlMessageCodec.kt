package com.disinidev.nyambung.core.protocol

object ControlMessageCodec {
    private const val NO_SEQUENCE_NUMBER = 0
    private const val NO_TIMESTAMP_SAMPLES = 0L
    private const val MICROPHONE_MUTED_FLAG = 0x01
    private const val RECONNECTING_FLAG = 0x02

    fun encode(message: ControlMessage): ByteArray {
        val writer = ByteWriter()
        writer.writeUnsignedByte(PacketLayout.PROTOCOL_VERSION)
        writer.writeUnsignedByte(messageTypeOf(message).wireCode)
        writer.writeUnsignedByte(message.senderId.value)
        writer.writeUnsignedByte(PacketLayout.NO_FLAGS)
        writer.writeUnsignedShort(headerSequenceNumberOf(message))
        writer.writeUnsignedInt(NO_TIMESTAMP_SAMPLES)
        writePayload(writer, message)
        return writer.toByteArray()
    }

    fun decode(packet: ByteArray): DecodeResult<ControlMessage> =
        try {
            DecodeResult.Decoded(decodeOrThrow(ByteReader(packet)))
        } catch (exception: MalformedPacketException) {
            DecodeResult.Malformed(exception.reason)
        }

    private fun messageTypeOf(message: ControlMessage): MessageType =
        when (message) {
            is JoinAcceptedMessage -> MessageType.JOIN_ACCEPTED
            is MemberListMessage -> MessageType.MEMBER_LIST
            is MuteStateMessage -> MessageType.MUTE_STATE
            is PingMessage -> MessageType.PING
            is PongMessage -> MessageType.PONG
            RoomClosedMessage -> MessageType.ROOM_CLOSED
            RoomFullMessage -> MessageType.ROOM_FULL
            is LeaveMessage -> MessageType.LEAVE
        }

    private fun headerSequenceNumberOf(message: ControlMessage): Int =
        when (message) {
            is PingMessage -> message.pingSequenceNumber

            is PongMessage -> message.pingSequenceNumber

            is JoinAcceptedMessage,
            is MemberListMessage,
            is MuteStateMessage,
            RoomClosedMessage,
            RoomFullMessage,
            is LeaveMessage,
            -> NO_SEQUENCE_NUMBER
        }

    private fun writePayload(
        writer: ByteWriter,
        message: ControlMessage,
    ) {
        when (message) {
            is JoinAcceptedMessage -> {
                writer.writeUnsignedByte(message.memberId.value)
                writer.writeBytes(message.reconnectToken.toByteArray())
            }

            is MemberListMessage -> {
                writeMemberList(writer, message.members)
            }

            is MuteStateMessage -> {
                writer.writeBoolean(message.isMicrophoneMuted)
            }

            is PingMessage,
            is PongMessage,
            RoomClosedMessage,
            RoomFullMessage,
            is LeaveMessage,
            -> {
                Unit
            }
        }
    }

    private fun writeMemberList(
        writer: ByteWriter,
        members: List<MemberListEntry>,
    ) {
        require(members.size <= MemberId.MAX_VALUE) { "Member list does not fit in one count byte." }
        writer.writeUnsignedByte(members.size)
        members.forEach { member ->
            writer.writeUnsignedByte(member.memberId.value)
            writer.writeUnsignedByte(memberFlagsOf(member))
            writer.writeText(member.displayName)
        }
    }

    private fun memberFlagsOf(member: MemberListEntry): Int {
        val mutedFlag = if (member.isMicrophoneMuted) MICROPHONE_MUTED_FLAG else 0
        val reconnectingFlag = if (member.isReconnecting) RECONNECTING_FLAG else 0
        return mutedFlag or reconnectingFlag
    }

    private fun decodeOrThrow(reader: ByteReader): ControlMessage {
        val header = readHeader(reader)
        val message = decodePayload(header, reader)
        if (message.senderId != header.senderId) throw MalformedPacketException(MalformedReason.UNEXPECTED_SENDER)
        return message
    }

    private fun readHeader(reader: ByteReader): DecodedHeader {
        val version = reader.readUnsignedByte()
        if (version != PacketLayout.PROTOCOL_VERSION) {
            throw MalformedPacketException(MalformedReason.UNSUPPORTED_VERSION)
        }
        val messageType =
            MessageType.fromWireCodeOrNull(reader.readUnsignedByte())
                ?: throw MalformedPacketException(MalformedReason.UNKNOWN_MESSAGE_TYPE)
        val senderId = MemberId(reader.readUnsignedByte())
        reader.readUnsignedByte()
        val sequenceNumber = reader.readUnsignedShort()
        reader.readUnsignedInt()
        return DecodedHeader(messageType, senderId, sequenceNumber)
    }

    private fun decodePayload(
        header: DecodedHeader,
        reader: ByteReader,
    ): ControlMessage =
        when (header.messageType) {
            MessageType.AUDIO -> throw MalformedPacketException(MalformedReason.UNEXPECTED_MESSAGE_TYPE)
            MessageType.JOIN_ACCEPTED -> readJoinAccepted(reader)
            MessageType.MEMBER_LIST -> MemberListMessage(readMemberList(reader))
            MessageType.MUTE_STATE -> MuteStateMessage(header.senderId, reader.readBoolean())
            MessageType.PING -> PingMessage(header.sequenceNumber)
            MessageType.PONG -> PongMessage(header.senderId, header.sequenceNumber)
            MessageType.ROOM_CLOSED -> RoomClosedMessage
            MessageType.ROOM_FULL -> RoomFullMessage
            MessageType.LEAVE -> LeaveMessage(header.senderId)
        }

    private fun readJoinAccepted(reader: ByteReader): JoinAcceptedMessage {
        val memberId = MemberId(reader.readUnsignedByte())
        if (memberId.isHost) throw MalformedPacketException(MalformedReason.INVALID_FIELD)
        val reconnectToken = ReconnectToken(reader.readBytes(ReconnectToken.SIZE_BYTES))
        return JoinAcceptedMessage(memberId, reconnectToken)
    }

    private fun readMemberList(reader: ByteReader): List<MemberListEntry> {
        val memberCount = reader.readUnsignedByte()
        return List(memberCount) {
            val memberId = MemberId(reader.readUnsignedByte())
            val memberFlags = reader.readUnsignedByte()
            MemberListEntry(
                memberId = memberId,
                displayName = reader.readText(),
                isMicrophoneMuted = memberFlags and MICROPHONE_MUTED_FLAG != 0,
                isReconnecting = memberFlags and RECONNECTING_FLAG != 0,
            )
        }
    }

    private data class DecodedHeader(
        val messageType: MessageType,
        val senderId: MemberId,
        val sequenceNumber: Int,
    )
}
