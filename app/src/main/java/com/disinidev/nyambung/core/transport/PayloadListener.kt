package com.disinidev.nyambung.core.transport

fun interface PayloadListener {
    fun onPayloadReceived(
        endpointId: EndpointId,
        payload: ByteArray,
    )
}
