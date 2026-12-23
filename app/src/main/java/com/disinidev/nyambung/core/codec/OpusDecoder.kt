package com.disinidev.nyambung.core.codec

class OpusDecoder private constructor(
    private var nativeHandle: Long,
) : AutoCloseable {
    val isClosed: Boolean
        get() = nativeHandle == CLOSED_HANDLE

    fun decodeInto(
        packet: ByteArray,
        packetSizeBytes: Int,
        pcmFrame: ShortArray,
    ): OpusDecodeResult {
        check(!isClosed) { "OpusDecoder is already closed." }
        require(packetSizeBytes in 1..packet.size) { "Packet size is outside the packet buffer." }
        require(pcmFrame.size >= VoiceFormat.FRAME_SAMPLE_COUNT) { "PCM frame is shorter than one voice frame." }
        val rawResult = OpusNative.decoderDecode(nativeHandle, packet, packetSizeBytes, pcmFrame, pcmFrame.size)
        return OpusDecodeResult(rawResult)
    }

    fun concealInto(pcmFrame: ShortArray): OpusDecodeResult {
        check(!isClosed) { "OpusDecoder is already closed." }
        require(pcmFrame.size >= VoiceFormat.FRAME_SAMPLE_COUNT) { "PCM frame is shorter than one voice frame." }
        val rawResult = OpusNative.decoderConceal(nativeHandle, pcmFrame, VoiceFormat.FRAME_SAMPLE_COUNT)
        return OpusDecodeResult(rawResult)
    }

    override fun close() {
        if (isClosed) return
        OpusNative.decoderDestroy(nativeHandle)
        nativeHandle = CLOSED_HANDLE
    }

    companion object {
        private const val CLOSED_HANDLE = 0L

        fun create(): OpusCreateResult<OpusDecoder> {
            val errorCodeHolder = IntArray(1)
            val nativeHandle =
                OpusNative.decoderCreate(VoiceFormat.SAMPLE_RATE_HZ, VoiceFormat.CHANNEL_COUNT, errorCodeHolder)
            if (nativeHandle == CLOSED_HANDLE) {
                return OpusCreateResult.Failed(OpusError.fromErrorCode(errorCodeHolder.first()))
            }
            return OpusCreateResult.Created(OpusDecoder(nativeHandle))
        }
    }
}
