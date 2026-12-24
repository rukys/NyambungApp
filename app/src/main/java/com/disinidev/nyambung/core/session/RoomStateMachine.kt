package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.MessageType
import com.disinidev.nyambung.core.protocol.PacketInspector
import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.transport.PeerTransport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class RoomStateMachine(
    private val transport: PeerTransport,
    private val scope: CoroutineScope,
    clock: MonotonicClock,
    random: Random,
    config: RoomConfig = RoomConfig(),
) {
    private val commands = Channel<RoomCommand>(Channel.UNLIMITED)
    private val mutableState = MutableStateFlow<RoomState>(RoomState.Idle)
    private val context =
        RoomContext(
            transport = transport,
            clock = clock,
            random = random,
            config = config,
            stateHolder = mutableState,
            commandScheduler = ::scheduleCommand,
        )
    private val hostRoomHandler = HostRoomHandler(context)
    private val memberRoomHandler = MemberRoomHandler(context)

    val state: StateFlow<RoomState> = mutableState.asStateFlow()

    init {
        transport.setPayloadListener { endpointId, payload -> onPayloadReceived(endpointId, payload) }
        scope.launch { transport.events.collect { commands.send(RoomCommand.TransportEventReceived(it)) } }
        scope.launch { for (command in commands) process(command) }
    }

    fun startHosting(
        displayName: String,
        roomName: String,
    ) {
        submit(RoomCommand.StartHosting(displayName, roomName))
    }

    fun acceptJoinRequest(endpointId: EndpointId) {
        submit(RoomCommand.AcceptJoinRequest(endpointId))
    }

    fun rejectJoinRequest(endpointId: EndpointId) {
        submit(RoomCommand.RejectJoinRequest(endpointId))
    }

    fun closeRoom() {
        submit(RoomCommand.CloseRoom)
    }

    fun startDiscovery() {
        submit(RoomCommand.StartDiscovery)
    }

    fun stopDiscovery() {
        submit(RoomCommand.StopDiscovery)
    }

    fun requestToJoin(
        endpointId: EndpointId,
        displayName: String,
    ) {
        submit(RoomCommand.RequestToJoin(endpointId, displayName))
    }

    fun cancelJoinRequest() {
        submit(RoomCommand.CancelJoinRequest)
    }

    fun leaveRoom() {
        submit(RoomCommand.LeaveRoom)
    }

    fun muteMicrophone() {
        submit(RoomCommand.SetMicrophoneMuted(isMicrophoneMuted = true))
    }

    fun unmuteMicrophone() {
        submit(RoomCommand.SetMicrophoneMuted(isMicrophoneMuted = false))
    }

    fun dismissEndedRoom() {
        submit(RoomCommand.DismissEndedRoom)
    }

    private fun submit(command: RoomCommand) {
        commands.trySend(command)
    }

    private fun onPayloadReceived(
        endpointId: EndpointId,
        payload: ByteArray,
    ) {
        if (PacketInspector.messageTypeOrNull(payload, payload.size) == MessageType.AUDIO) return
        submit(RoomCommand.PayloadReceived(endpointId, payload))
    }

    private fun scheduleCommand(
        delayMillis: Long,
        command: RoomCommand,
    ): Job =
        scope.launch {
            delay(delayMillis)
            commands.send(command)
        }

    private suspend fun process(command: RoomCommand) {
        when (command) {
            is RoomCommand.StartCommand -> processStartCommand(command)
            is RoomCommand.HostCommand -> if (context.state is RoomState.Hosting) processHostCommand(command)
            is RoomCommand.MemberCommand -> if (context.state.isMemberState()) processMemberCommand(command)
            is RoomCommand.SharedCommand -> processSharedCommand(command)
        }
    }

    private suspend fun processStartCommand(command: RoomCommand.StartCommand) {
        val currentState = context.state
        val hasNoRoom = currentState is RoomState.Idle || currentState is RoomState.Ended
        when (command) {
            is RoomCommand.StartHosting -> {
                if (hasNoRoom) hostRoomHandler.startHosting(command.displayName, command.roomName)
            }

            RoomCommand.StartDiscovery -> {
                if (hasNoRoom || currentState is RoomState.Discovering) memberRoomHandler.startDiscovery()
            }
        }
    }

    private suspend fun processHostCommand(command: RoomCommand.HostCommand) {
        when (command) {
            is RoomCommand.AcceptJoinRequest -> hostRoomHandler.acceptJoinRequest(command.endpointId)
            is RoomCommand.RejectJoinRequest -> hostRoomHandler.rejectJoinRequest(command.endpointId)
            RoomCommand.CloseRoom -> hostRoomHandler.closeRoom()
            is RoomCommand.ReconnectSlotExpired -> hostRoomHandler.onReconnectSlotExpired(command.memberId)
            RoomCommand.PingDue -> hostRoomHandler.sendPing()
        }
    }

    private suspend fun processMemberCommand(command: RoomCommand.MemberCommand) {
        when (command) {
            RoomCommand.StopDiscovery -> memberRoomHandler.stopDiscovery()
            is RoomCommand.RequestToJoin -> memberRoomHandler.requestToJoin(command.endpointId, command.displayName)
            RoomCommand.CancelJoinRequest -> memberRoomHandler.cancelJoinRequest()
            RoomCommand.LeaveRoom -> memberRoomHandler.leaveRoom()
            RoomCommand.ReconnectTimedOut -> memberRoomHandler.onReconnectTimedOut()
            RoomCommand.RetryReconnect -> memberRoomHandler.retryReconnect()
            RoomCommand.DiscoveryHintDue -> memberRoomHandler.showNoRoomsHintIfStillEmpty()
        }
    }

    private suspend fun processSharedCommand(command: RoomCommand.SharedCommand) {
        val currentState = context.state
        val isHosting = currentState is RoomState.Hosting
        val isMember = currentState.isMemberState()
        when (command) {
            is RoomCommand.SetMicrophoneMuted -> {
                if (isHosting) hostRoomHandler.setMicrophoneMuted(command.isMicrophoneMuted)
                if (isMember) memberRoomHandler.setMicrophoneMuted(command.isMicrophoneMuted)
            }

            is RoomCommand.TransportEventReceived -> {
                if (isHosting) hostRoomHandler.onTransportEvent(command.event)
                if (isMember) memberRoomHandler.onTransportEvent(command.event)
            }

            is RoomCommand.PayloadReceived -> {
                if (isHosting) hostRoomHandler.onPayloadReceived(command.endpointId, command.payload)
                if (isMember) memberRoomHandler.onPayloadReceived(command.endpointId, command.payload)
            }

            RoomCommand.DismissEndedRoom -> {
                if (currentState is RoomState.Ended) context.state = RoomState.Idle
            }

            is RoomCommand.DisconnectEndpoint -> {
                transport.disconnect(command.endpointId)
            }
        }
    }

    private fun RoomState.isMemberState(): Boolean =
        when (this) {
            is RoomState.Discovering,
            is RoomState.AwaitingApproval,
            is RoomState.InRoom,
            is RoomState.Reconnecting,
            -> true

            RoomState.Idle,
            is RoomState.Hosting,
            is RoomState.Ended,
            -> false
        }
}
