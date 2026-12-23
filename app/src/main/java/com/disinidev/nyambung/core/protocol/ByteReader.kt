package com.disinidev.nyambung.core.protocol

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction

internal class ByteReader(
    private val bytes: ByteArray,
) {
    private var position = 0

    fun readUnsignedByte(): Int {
        requireRemaining(Byte.SIZE_BYTES)
        return BigEndianBytes.readUnsignedByte(bytes, position).also { position += Byte.SIZE_BYTES }
    }

    fun readUnsignedShort(): Int {
        requireRemaining(Short.SIZE_BYTES)
        return BigEndianBytes.readUnsignedShort(bytes, position).also { position += Short.SIZE_BYTES }
    }

    fun readUnsignedInt(): Long {
        requireRemaining(Int.SIZE_BYTES)
        return BigEndianBytes.readUnsignedInt(bytes, position).also { position += Int.SIZE_BYTES }
    }

    fun readInt(): Int = readUnsignedInt().toInt()

    fun readBoolean(): Boolean =
        when (readUnsignedByte()) {
            FALSE_VALUE -> false
            TRUE_VALUE -> true
            else -> throw MalformedPacketException(MalformedReason.INVALID_FIELD)
        }

    fun readBytes(byteCount: Int): ByteArray {
        requireRemaining(byteCount)
        return bytes.copyOfRange(position, position + byteCount).also { position += byteCount }
    }

    fun readText(): String {
        val textSizeBytes = readUnsignedByte()
        val textBytes = readBytes(textSizeBytes)
        val decoder =
            Charsets.UTF_8
                .newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
        return try {
            decoder.decode(ByteBuffer.wrap(textBytes)).toString()
        } catch (exception: CharacterCodingException) {
            throw MalformedPacketException(MalformedReason.INVALID_FIELD, exception)
        }
    }

    private fun requireRemaining(byteCount: Int) {
        if (bytes.size - position < byteCount) throw MalformedPacketException(MalformedReason.TOO_SHORT)
    }

    companion object {
        const val FALSE_VALUE = 0
        const val TRUE_VALUE = 1
    }
}
