package com.disinidev.nyambung.core.protocol

data class JoinRequestInfo(
    val displayName: String,
    val reconnectToken: ReconnectToken?,
)
