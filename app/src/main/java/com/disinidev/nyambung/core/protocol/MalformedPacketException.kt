package com.disinidev.nyambung.core.protocol

internal class MalformedPacketException(
    val reason: MalformedReason,
    cause: Throwable? = null,
) : Exception(reason.name, cause)
