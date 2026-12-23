package com.disinidev.nyambung.core.protocol

sealed interface DecodeResult<out T> {
    data class Decoded<out T>(
        val value: T,
    ) : DecodeResult<T>

    data class Malformed(
        val reason: MalformedReason,
    ) : DecodeResult<Nothing>
}
