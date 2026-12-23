package com.disinidev.nyambung.core.protocol

object JoinRequestInfoCodec {
    private const val FORMAT_VERSION = 1

    fun encode(joinRequestInfo: JoinRequestInfo): ByteArray {
        val writer = ByteWriter()
        writer.writeUnsignedByte(FORMAT_VERSION)
        val reconnectToken = joinRequestInfo.reconnectToken
        writer.writeBoolean(reconnectToken != null)
        reconnectToken?.let { writer.writeBytes(it.toByteArray()) }
        writer.writeText(joinRequestInfo.displayName)
        return writer.toByteArray()
    }

    fun decode(bytes: ByteArray): DecodeResult<JoinRequestInfo> =
        try {
            DecodeResult.Decoded(decodeOrThrow(ByteReader(bytes)))
        } catch (exception: MalformedPacketException) {
            DecodeResult.Malformed(exception.reason)
        }

    private fun decodeOrThrow(reader: ByteReader): JoinRequestInfo {
        if (reader.readUnsignedByte() != FORMAT_VERSION) {
            throw MalformedPacketException(MalformedReason.UNSUPPORTED_VERSION)
        }
        val hasReconnectToken = reader.readBoolean()
        val reconnectToken =
            if (hasReconnectToken) {
                ReconnectToken(
                    reader.readBytes(ReconnectToken.SIZE_BYTES),
                )
            } else {
                null
            }
        val displayName = reader.readText()
        if (displayName.isBlank()) throw MalformedPacketException(MalformedReason.INVALID_FIELD)
        return JoinRequestInfo(displayName, reconnectToken)
    }
}
