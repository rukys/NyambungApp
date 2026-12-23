package com.disinidev.nyambung.core.protocol

import java.io.ByteArrayOutputStream

internal class ByteWriter {
    private val output = ByteArrayOutputStream()
    private val scratch = ByteArray(Int.SIZE_BYTES)

    fun writeUnsignedByte(value: Int) {
        output.write(value)
    }

    fun writeUnsignedShort(value: Int) {
        BigEndianBytes.writeUnsignedShort(scratch, 0, value)
        output.write(scratch, 0, Short.SIZE_BYTES)
    }

    fun writeUnsignedInt(value: Long) {
        BigEndianBytes.writeUnsignedInt(scratch, 0, value)
        output.write(scratch, 0, Int.SIZE_BYTES)
    }

    fun writeInt(value: Int) {
        writeUnsignedInt(value.toLong())
    }

    fun writeBoolean(value: Boolean) {
        writeUnsignedByte(if (value) ByteReader.TRUE_VALUE else ByteReader.FALSE_VALUE)
    }

    fun writeBytes(bytes: ByteArray) {
        output.write(bytes)
    }

    fun writeText(text: String) {
        val textBytes = text.toByteArray(Charsets.UTF_8)
        require(textBytes.size <= PacketLayout.MAX_TEXT_SIZE_BYTES) { "Text is longer than one length byte allows." }
        writeUnsignedByte(textBytes.size)
        writeBytes(textBytes)
    }

    fun toByteArray(): ByteArray = output.toByteArray()
}
