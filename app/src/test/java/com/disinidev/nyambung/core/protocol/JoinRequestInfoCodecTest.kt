package com.disinidev.nyambung.core.protocol

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random

class JoinRequestInfoCodecTest {
    @Test
    fun `first join request survives a round trip`() {
        val joinRequestInfo = JoinRequestInfo("Budi", reconnectToken = null)

        val result = JoinRequestInfoCodec.decode(JoinRequestInfoCodec.encode(joinRequestInfo))

        assertEquals(DecodeResult.Decoded(joinRequestInfo), result)
    }

    @Test
    fun `reconnect request keeps the token`() {
        val joinRequestInfo = JoinRequestInfo("Budi", ReconnectToken.generate(Random(3)))

        val result = JoinRequestInfoCodec.decode(JoinRequestInfoCodec.encode(joinRequestInfo))

        assertEquals(DecodeResult.Decoded(joinRequestInfo), result)
    }

    @Test
    fun `truncated join request is malformed`() {
        val bytes = JoinRequestInfoCodec.encode(JoinRequestInfo("Budi", ReconnectToken.generate(Random(3))))

        for (length in 0 until bytes.size) {
            val result = JoinRequestInfoCodec.decode(bytes.copyOf(length))

            assertEquals(DecodeResult.Malformed(MalformedReason.TOO_SHORT), result)
        }
    }

    @Test
    fun `blank display name is malformed`() {
        val bytes = JoinRequestInfoCodec.encode(JoinRequestInfo("   ", reconnectToken = null))

        assertEquals(DecodeResult.Malformed(MalformedReason.INVALID_FIELD), JoinRequestInfoCodec.decode(bytes))
    }

    @Test
    fun `token flag other than zero or one is malformed`() {
        val bytes = JoinRequestInfoCodec.encode(JoinRequestInfo("Budi", reconnectToken = null))
        bytes[1] = 5

        assertEquals(DecodeResult.Malformed(MalformedReason.INVALID_FIELD), JoinRequestInfoCodec.decode(bytes))
    }
}
