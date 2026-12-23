package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.transport.EndpointId

data class JoinRequest(
    val endpointId: EndpointId,
    val displayName: String,
    val verificationCode: String,
)
