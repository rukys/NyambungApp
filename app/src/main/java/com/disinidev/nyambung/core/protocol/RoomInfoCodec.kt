package com.disinidev.nyambung.core.protocol

object RoomInfoCodec {
    private const val FORMAT_VERSION = 1

    fun encode(roomInfo: RoomInfo): ByteArray {
        val writer = ByteWriter()
        writer.writeUnsignedByte(FORMAT_VERSION)
        writer.writeInt(roomInfo.roomId.value)
        writer.writeUnsignedByte(roomInfo.memberCount)
        writer.writeUnsignedByte(roomInfo.roomCapacity)
        writer.writeText(roomInfo.roomName)
        return writer.toByteArray()
    }

    fun decode(bytes: ByteArray): DecodeResult<RoomInfo> =
        try {
            DecodeResult.Decoded(decodeOrThrow(ByteReader(bytes)))
        } catch (exception: MalformedPacketException) {
            DecodeResult.Malformed(exception.reason)
        }

    private fun decodeOrThrow(reader: ByteReader): RoomInfo {
        if (reader.readUnsignedByte() != FORMAT_VERSION) {
            throw MalformedPacketException(MalformedReason.UNSUPPORTED_VERSION)
        }
        val roomId = RoomId(reader.readInt())
        val memberCount = reader.readUnsignedByte()
        val roomCapacity = reader.readUnsignedByte()
        val roomName = reader.readText()
        if (roomCapacity == 0 || memberCount > roomCapacity) {
            throw MalformedPacketException(MalformedReason.INVALID_FIELD)
        }
        return RoomInfo(roomId, roomName, memberCount, roomCapacity)
    }
}
