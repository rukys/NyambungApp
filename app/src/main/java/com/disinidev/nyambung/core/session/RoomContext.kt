package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.ControlMessage
import com.disinidev.nyambung.core.protocol.ControlMessageCodec
import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.transport.PeerTransport
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.random.Random

internal class RoomContext(
    val transport: PeerTransport,
    val clock: MonotonicClock,
    val random: Random,
    val config: RoomConfig,
    private val stateHolder: MutableStateFlow<RoomState>,
    private val commandScheduler: (delayMillis: Long, command: RoomCommand) -> Job,
) {
    var state: RoomState
        get() = stateHolder.value
        set(value) {
            stateHolder.value = value
        }

    fun schedule(
        delayMillis: Long,
        command: RoomCommand,
    ): Job = commandScheduler(delayMillis, command)

    fun send(
        endpointId: EndpointId,
        message: ControlMessage,
    ) {
        transport.sendPayload(endpointId, ControlMessageCodec.encode(message))
    }

    fun send(
        endpointIds: List<EndpointId>,
        message: ControlMessage,
    ) {
        if (endpointIds.isEmpty()) return
        transport.sendPayload(endpointIds, ControlMessageCodec.encode(message))
    }

    fun disconnectAfterGrace(endpointId: EndpointId) {
        schedule(config.disconnectGraceMillis, RoomCommand.DisconnectEndpoint(endpointId))
    }
}
