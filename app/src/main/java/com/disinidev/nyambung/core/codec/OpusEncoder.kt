package com.disinidev.nyambung.core.codec

class OpusEncoder private constructor(
    private var nativeHandle: Long,
    val config: OpusEncoderConfig,
) : AutoCloseable {
    val isClosed: Boolean
        get() = nativeHandle == CLOSED_HANDLE

    fun encodeInto(
        pcmFrame: ShortArray,
        packetBuffer: ByteArray,
    ): OpusEncodeResult {
        check(!isClosed) { "OpusEncoder is already closed." }
        require(pcmFrame.size >= VoiceFormat.FRAME_SAMPLE_COUNT) { "PCM frame is shorter than one voice frame." }
        val rawResult =
            OpusNative.encoderEncode(
                nativeHandle,
                pcmFrame,
                VoiceFormat.FRAME_SAMPLE_COUNT,
                packetBuffer,
                packetBuffer.size,
            )
        return OpusEncodeResult(rawResult)
    }

    override fun close() {
        if (isClosed) return
        OpusNative.encoderDestroy(nativeHandle)
        nativeHandle = CLOSED_HANDLE
    }

    companion object {
        private const val CLOSED_HANDLE = 0L

        fun create(config: OpusEncoderConfig = OpusEncoderConfig()): OpusCreateResult<OpusEncoder> {
            val errorCodeHolder = IntArray(1)
            val nativeHandle =
                OpusNative.encoderCreate(
                    VoiceFormat.SAMPLE_RATE_HZ,
                    VoiceFormat.CHANNEL_COUNT,
                    config.bitrateBitsPerSecond,
                    config.complexity,
                    config.isDtxEnabled,
                    errorCodeHolder,
                )
            if (nativeHandle == CLOSED_HANDLE) {
                return OpusCreateResult.Failed(OpusError.fromErrorCode(errorCodeHolder.first()))
            }
            return OpusCreateResult.Created(OpusEncoder(nativeHandle, config))
        }
    }
}
