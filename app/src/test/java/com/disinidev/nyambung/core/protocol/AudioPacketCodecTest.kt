package com.disinidev.nyambung.core.protocol

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AudioPacketCodecTest {
    private val packetBuffer = ByteArray(PacketLayout.MAX_PACKET_SIZE_BYTES)

    private fun audioPacket(
        sequenceNumber: Int = 65_535,
        timestampSamples: Long = 4_294_967_295L,
        opusBytes: ByteArray = byteArrayOf(1, 2, 3, -4),
    ): AudioPacket =
        AudioPacket().apply {
            senderId = MemberId(5)
            this.sequenceNumber = sequenceNumber
            this.timestampSamples = timestampSamples
            opusBytes.copyInto(this.opusBytes)
            opusSizeBytes = opusBytes.size
        }

    @Test
    fun `audio packet survives a round trip`() {
        val original = audioPacket()
        val packetSizeBytes = AudioPacketCodec.encodeInto(original, packetBuffer)
        val decoded = AudioPacket()

        val status = AudioPacketCodec.decodeInto(packetBuffer, packetSizeBytes, decoded)

        assertEquals(AudioPacketDecodeStatus.DECODED, status)
        assertEquals(PacketLayout.HEADER_SIZE_BYTES + 4, packetSizeBytes)
        assertEquals(original.senderId, decoded.senderId)
        assertEquals(original.sequenceNumber, decoded.sequenceNumber)
        assertEquals(original.timestampSamples, decoded.timestampSamples)
        assertArrayEquals(byteArrayOf(1, 2, 3, -4), decoded.opusBytes.copyOf(decoded.opusSizeBytes))
    }

    @Test
    fun `largest opus frame survives a round trip`() {
        val opusBytes = ByteArray(PacketLayout.MAX_OPUS_PACKET_SIZE_BYTES) { it.toByte() }
        val packetSizeBytes = AudioPacketCodec.encodeInto(audioPacket(opusBytes = opusBytes), packetBuffer)
        val decoded = AudioPacket()

        val status = AudioPacketCodec.decodeInto(packetBuffer, packetSizeBytes, decoded)

        assertEquals(AudioPacketDecodeStatus.DECODED, status)
        assertArrayEquals(opusBytes, decoded.opusBytes.copyOf(decoded.opusSizeBytes))
    }

    @Test
    fun `packet without opus bytes is malformed`() {
        val packetSizeBytes = AudioPacketCodec.encodeInto(audioPacket(), packetBuffer)

        val status = AudioPacketCodec.decodeInto(packetBuffer, PacketLayout.HEADER_SIZE_BYTES, AudioPacket())

        assertEquals(AudioPacketDecodeStatus.MALFORMED, status)
        assertEquals(PacketLayout.HEADER_SIZE_BYTES + 4, packetSizeBytes)
    }

    @Test
    fun `truncated header is malformed`() {
        AudioPacketCodec.encodeInto(audioPacket(), packetBuffer)

        for (packetSizeBytes in 0 until PacketLayout.HEADER_SIZE_BYTES) {
            val status = AudioPacketCodec.decodeInto(packetBuffer, packetSizeBytes, AudioPacket())

            assertEquals(AudioPacketDecodeStatus.MALFORMED, status)
        }
    }

    @Test
    fun `packet larger than the opus limit is malformed`() {
        val oversizedPacket = ByteArray(PacketLayout.MAX_PACKET_SIZE_BYTES + 1)
        AudioPacketCodec.encodeInto(audioPacket(), oversizedPacket)

        val status = AudioPacketCodec.decodeInto(oversizedPacket, oversizedPacket.size, AudioPacket())

        assertEquals(AudioPacketDecodeStatus.MALFORMED, status)
    }

    @Test
    fun `control packet is not decoded as audio`() {
        val controlPacket = ControlMessageCodec.encode(RoomClosedMessage)

        val status = AudioPacketCodec.decodeInto(controlPacket, controlPacket.size, AudioPacket())

        assertEquals(AudioPacketDecodeStatus.MALFORMED, status)
    }

    @Test
    fun `inspector reads the message type without decoding`() {
        val packetSizeBytes = AudioPacketCodec.encodeInto(audioPacket(), packetBuffer)
        val controlPacket = ControlMessageCodec.encode(LeaveMessage(MemberId(2)))

        assertEquals(MessageType.AUDIO, PacketInspector.messageTypeOrNull(packetBuffer, packetSizeBytes))
        assertEquals(MessageType.LEAVE, PacketInspector.messageTypeOrNull(controlPacket, controlPacket.size))
        assertNull(PacketInspector.messageTypeOrNull(controlPacket, 3))
    }

    @Test
    fun `inspector ignores an unknown version`() {
        val controlPacket = ControlMessageCodec.encode(RoomClosedMessage)
        controlPacket[PacketLayout.VERSION_OFFSET] = 9

        assertNull(PacketInspector.messageTypeOrNull(controlPacket, controlPacket.size))
    }
}
