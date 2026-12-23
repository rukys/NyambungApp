package com.disinidev.nyambung.core.codec

sealed interface OpusCreateResult<out T> {
    data class Created<out T>(
        val codec: T,
    ) : OpusCreateResult<T>

    data class Failed(
        val error: OpusError,
    ) : OpusCreateResult<Nothing>

    fun codecOrNull(): T? =
        when (this) {
            is Created -> codec
            is Failed -> null
        }
}
