package com.disinidev.nyambung.core.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomInfoCodecTest {
    @Test
    fun `room info survives a round trip`() {
        val roomInfo = RoomInfo(RoomId(-123_456), "Pendakian Merbabu", memberCount = 3, roomCapacity = 6)

        assertEquals(DecodeResult.Decoded(roomInfo), RoomInfoCodec.decode(RoomInfoCodec.encode(roomInfo)))
    }

    @Test
    fun `room is full when the member count reaches capacity`() {
        assertTrue(RoomInfo(RoomId(1), "Kru", memberCount = 6, roomCapacity = 6).isRoomFull)
        assertFalse(RoomInfo(RoomId(1), "Kru", memberCount = 5, roomCapacity = 6).isRoomFull)
    }

    @Test
    fun `truncated room info is malformed`() {
        val bytes = RoomInfoCodec.encode(RoomInfo(RoomId(1), "Kru", memberCount = 1, roomCapacity = 6))

        for (length in 0 until bytes.size) {
            assertEquals(DecodeResult.Malformed(MalformedReason.TOO_SHORT), RoomInfoCodec.decode(bytes.copyOf(length)))
        }
    }

    @Test
    fun `unknown room info version is malformed`() {
        val bytes = RoomInfoCodec.encode(RoomInfo(RoomId(1), "Kru", memberCount = 1, roomCapacity = 6))
        bytes[0] = 2

        assertEquals(DecodeResult.Malformed(MalformedReason.UNSUPPORTED_VERSION), RoomInfoCodec.decode(bytes))
    }

    @Test
    fun `member count above capacity is malformed`() {
        val bytes = RoomInfoCodec.encode(RoomInfo(RoomId(1), "Kru", memberCount = 7, roomCapacity = 6))

        assertEquals(DecodeResult.Malformed(MalformedReason.INVALID_FIELD), RoomInfoCodec.decode(bytes))
    }

    @Test
    fun `zero capacity is malformed`() {
        val bytes = RoomInfoCodec.encode(RoomInfo(RoomId(1), "Kru", memberCount = 0, roomCapacity = 0))

        assertEquals(DecodeResult.Malformed(MalformedReason.INVALID_FIELD), RoomInfoCodec.decode(bytes))
    }
}
