package com.disinidev.nyambung.core.protocol

internal object BigEndianBytes {
    private const val BYTE_MASK = 0xFF
    private const val BITS_PER_BYTE = 8

    fun readUnsignedByte(
        bytes: ByteArray,
        offset: Int,
    ): Int = bytes[offset].toInt() and BYTE_MASK

    fun readUnsignedShort(
        bytes: ByteArray,
        offset: Int,
    ): Int = (readUnsignedByte(bytes, offset) shl BITS_PER_BYTE) or readUnsignedByte(bytes, offset + 1)

    fun readUnsignedInt(
        bytes: ByteArray,
        offset: Int,
    ): Long {
        var value = 0L
        for (byteIndex in 0 until Int.SIZE_BYTES) {
            value = (value shl BITS_PER_BYTE) or readUnsignedByte(bytes, offset + byteIndex).toLong()
        }
        return value
    }

    fun writeUnsignedByte(
        bytes: ByteArray,
        offset: Int,
        value: Int,
    ) {
        bytes[offset] = value.toByte()
    }

    fun writeUnsignedShort(
        bytes: ByteArray,
        offset: Int,
        value: Int,
    ) {
        bytes[offset] = (value ushr BITS_PER_BYTE).toByte()
        bytes[offset + 1] = value.toByte()
    }

    fun writeUnsignedInt(
        bytes: ByteArray,
        offset: Int,
        value: Long,
    ) {
        for (byteIndex in 0 until Int.SIZE_BYTES) {
            val shiftBits = (Int.SIZE_BYTES - 1 - byteIndex) * BITS_PER_BYTE
            bytes[offset + byteIndex] = (value ushr shiftBits).toByte()
        }
    }
}
