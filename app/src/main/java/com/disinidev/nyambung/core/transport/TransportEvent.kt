package com.disinidev.nyambung.core.transport

sealed interface TransportEvent {
    val endpointId: EndpointId

    class EndpointFound(
        override val endpointId: EndpointId,
        val endpointInfo: ByteArray,
    ) : TransportEvent

    data class EndpointLost(
        override val endpointId: EndpointId,
    ) : TransportEvent

    class ConnectionInitiated(
        override val endpointId: EndpointId,
        val endpointInfo: ByteArray,
        val verificationCode: String,
        val isIncomingConnection: Boolean,
    ) : TransportEvent

    data class Connected(
        override val endpointId: EndpointId,
    ) : TransportEvent

    data class ConnectionRejected(
        override val endpointId: EndpointId,
    ) : TransportEvent

    data class ConnectionFailed(
        override val endpointId: EndpointId,
    ) : TransportEvent

    data class Disconnected(
        override val endpointId: EndpointId,
    ) : TransportEvent
}
