package com.disinidev.nyambung.core.protocol

object AudioPacketCodec {
    fun encodeInto(
        audioPacket: AudioPacket,
        packetBuffer: ByteArray,
    ): Int {
        val packetSizeBytes = PacketLayout.HEADER_SIZE_BYTES + audioPacket.opusSizeBytes
        require(packetBuffer.size >= packetSizeBytes) { "Packet buffer is smaller than the audio packet." }
        BigEndianBytes.writeUnsignedByte(packetBuffer, PacketLayout.VERSION_OFFSET, PacketLayout.PROTOCOL_VERSION)
        BigEndianBytes.writeUnsignedByte(packetBuffer, PacketLayout.MESSAGE_TYPE_OFFSET, MessageType.AUDIO.wireCode)
        BigEndianBytes.writeUnsignedByte(packetBuffer, PacketLayout.SENDER_ID_OFFSET, audioPacket.senderId.value)
        BigEndianBytes.writeUnsignedByte(packetBuffer, PacketLayout.FLAGS_OFFSET, PacketLayout.NO_FLAGS)
        BigEndianBytes.writeUnsignedShort(
            packetBuffer,
            PacketLayout.SEQUENCE_NUMBER_OFFSET,
            audioPacket.sequenceNumber,
        )
        BigEndianBytes.writeUnsignedInt(packetBuffer, PacketLayout.TIMESTAMP_OFFSET, audioPacket.timestampSamples)
        System.arraycopy(
            audioPacket.opusBytes,
            0,
            packetBuffer,
            PacketLayout.HEADER_SIZE_BYTES,
            audioPacket.opusSizeBytes,
        )
        return packetSizeBytes
    }

    fun decodeInto(
        packet: ByteArray,
        packetSizeBytes: Int,
        audioPacket: AudioPacket,
    ): AudioPacketDecodeStatus {
        if (PacketInspector.messageTypeOrNull(packet, packetSizeBytes) != MessageType.AUDIO) {
            return AudioPacketDecodeStatus.MALFORMED
        }
        val opusSizeBytes = packetSizeBytes - PacketLayout.HEADER_SIZE_BYTES
        if (opusSizeBytes !in 1..PacketLayout.MAX_OPUS_PACKET_SIZE_BYTES) {
            return AudioPacketDecodeStatus.MALFORMED
        }
        audioPacket.senderId = MemberId(BigEndianBytes.readUnsignedByte(packet, PacketLayout.SENDER_ID_OFFSET))
        audioPacket.sequenceNumber = BigEndianBytes.readUnsignedShort(packet, PacketLayout.SEQUENCE_NUMBER_OFFSET)
        audioPacket.timestampSamples = BigEndianBytes.readUnsignedInt(packet, PacketLayout.TIMESTAMP_OFFSET)
        audioPacket.opusSizeBytes = opusSizeBytes
        System.arraycopy(packet, PacketLayout.HEADER_SIZE_BYTES, audioPacket.opusBytes, 0, opusSizeBytes)
        return AudioPacketDecodeStatus.DECODED
    }
}
