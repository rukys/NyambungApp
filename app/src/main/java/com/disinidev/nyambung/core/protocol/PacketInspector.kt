package com.disinidev.nyambung.core.protocol

object PacketInspector {
    fun messageTypeOrNull(
        packet: ByteArray,
        packetSizeBytes: Int,
    ): MessageType? {
        if (packetSizeBytes < PacketLayout.HEADER_SIZE_BYTES || packet.size < packetSizeBytes) return null
        val version = BigEndianBytes.readUnsignedByte(packet, PacketLayout.VERSION_OFFSET)
        if (version != PacketLayout.PROTOCOL_VERSION) return null
        return MessageType.fromWireCodeOrNull(BigEndianBytes.readUnsignedByte(packet, PacketLayout.MESSAGE_TYPE_OFFSET))
    }
}
