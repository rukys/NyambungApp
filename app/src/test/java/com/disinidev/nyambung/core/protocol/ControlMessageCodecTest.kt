package com.disinidev.nyambung.core.protocol

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

class ControlMessageCodecTest {
    private val reconnectToken = ReconnectToken.generate(Random(7))

    private fun roundTrip(message: ControlMessage): DecodeResult<ControlMessage> =
        ControlMessageCodec.decode(ControlMessageCodec.encode(message))

    private fun assertRoundTrip(message: ControlMessage) {
        assertEquals(DecodeResult.Decoded(message), roundTrip(message))
    }

    @Test
    fun `join accepted survives a round trip`() {
        assertRoundTrip(JoinAcceptedMessage(MemberId(3), reconnectToken))
    }

    @Test
    fun `member list with flags and non ascii names survives a round trip`() {
        val message =
            MemberListMessage(
                listOf(
                    MemberListEntry(MemberId.HOST, "Rina", isMicrophoneMuted = false, isReconnecting = false),
                    MemberListEntry(MemberId(1), "Budi Santoso", isMicrophoneMuted = true, isReconnecting = false),
                    MemberListEntry(MemberId(2), "Sari 🏍️ Ñ", isMicrophoneMuted = true, isReconnecting = true),
                ),
            )

        assertRoundTrip(message)
    }

    @Test
    fun `empty member list survives a round trip`() {
        assertRoundTrip(MemberListMessage(emptyList()))
    }

    @Test
    fun `mute state survives a round trip`() {
        assertRoundTrip(MuteStateMessage(MemberId(4), isMicrophoneMuted = true))
        assertRoundTrip(MuteStateMessage(MemberId(4), isMicrophoneMuted = false))
    }

    @Test
    fun `ping and pong keep the sequence number`() {
        assertRoundTrip(PingMessage(pingSequenceNumber = 65_535))
        assertRoundTrip(PongMessage(MemberId(5), pingSequenceNumber = 42))
    }

    @Test
    fun `messages without payload survive a round trip`() {
        assertRoundTrip(RoomClosedMessage)
        assertRoundTrip(RoomFullMessage)
        assertRoundTrip(LeaveMessage(MemberId(2)))
    }

    @Test
    fun `every truncated message is malformed instead of throwing`() {
        val packet = ControlMessageCodec.encode(JoinAcceptedMessage(MemberId(3), reconnectToken))

        for (length in 0 until packet.size) {
            val result = ControlMessageCodec.decode(packet.copyOf(length))

            assertEquals(DecodeResult.Malformed(MalformedReason.TOO_SHORT), result)
        }
    }

    @Test
    fun `unknown protocol version is malformed`() {
        val packet = ControlMessageCodec.encode(RoomClosedMessage)
        packet[PacketLayout.VERSION_OFFSET] = 2

        assertEquals(DecodeResult.Malformed(MalformedReason.UNSUPPORTED_VERSION), ControlMessageCodec.decode(packet))
    }

    @Test
    fun `unknown message type is malformed`() {
        val packet = ControlMessageCodec.encode(RoomClosedMessage)
        packet[PacketLayout.MESSAGE_TYPE_OFFSET] = 200.toByte()

        assertEquals(DecodeResult.Malformed(MalformedReason.UNKNOWN_MESSAGE_TYPE), ControlMessageCodec.decode(packet))
    }

    @Test
    fun `audio packet is rejected by the control decoder`() {
        val packet = ControlMessageCodec.encode(RoomClosedMessage)
        packet[PacketLayout.MESSAGE_TYPE_OFFSET] = MessageType.AUDIO.wireCode.toByte()

        assertEquals(
            DecodeResult.Malformed(MalformedReason.UNEXPECTED_MESSAGE_TYPE),
            ControlMessageCodec.decode(packet),
        )
    }

    @Test
    fun `host message from a member sender is malformed`() {
        val packet = ControlMessageCodec.encode(RoomClosedMessage)
        packet[PacketLayout.SENDER_ID_OFFSET] = 3

        assertEquals(DecodeResult.Malformed(MalformedReason.UNEXPECTED_SENDER), ControlMessageCodec.decode(packet))
    }

    @Test
    fun `join accepted for the host id is malformed`() {
        val packet = ControlMessageCodec.encode(JoinAcceptedMessage(MemberId(3), reconnectToken))
        packet[PacketLayout.HEADER_SIZE_BYTES] = 0

        assertEquals(DecodeResult.Malformed(MalformedReason.INVALID_FIELD), ControlMessageCodec.decode(packet))
    }

    @Test
    fun `mute byte other than zero or one is malformed`() {
        val packet = ControlMessageCodec.encode(MuteStateMessage(MemberId(4), isMicrophoneMuted = true))
        packet[PacketLayout.HEADER_SIZE_BYTES] = 2

        assertEquals(DecodeResult.Malformed(MalformedReason.INVALID_FIELD), ControlMessageCodec.decode(packet))
    }

    @Test
    fun `member list with invalid utf8 name is malformed`() {
        val packet =
            ControlMessageCodec.encode(
                MemberListMessage(
                    listOf(MemberListEntry(MemberId(1), "AB", isMicrophoneMuted = false, isReconnecting = false)),
                ),
            )
        packet[packet.lastIndex] = 0xFF.toByte()

        assertEquals(DecodeResult.Malformed(MalformedReason.INVALID_FIELD), ControlMessageCodec.decode(packet))
    }

    @Test
    fun `reconnect token hides its bytes in text`() {
        assertEquals("ReconnectToken(hidden)", reconnectToken.toString())
    }
}
