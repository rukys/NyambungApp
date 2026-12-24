package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.MemberId
import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.transport.TransportEvent

internal sealed interface RoomCommand {
    sealed interface StartCommand : RoomCommand

    sealed interface HostCommand : RoomCommand

    sealed interface MemberCommand : RoomCommand

    sealed interface SharedCommand : RoomCommand

    data class StartHosting(
        val displayName: String,
        val roomName: String,
    ) : StartCommand

    data object StartDiscovery : StartCommand

    data class AcceptJoinRequest(
        val endpointId: EndpointId,
    ) : HostCommand

    data class RejectJoinRequest(
        val endpointId: EndpointId,
    ) : HostCommand

    data object CloseRoom : HostCommand

    data class ReconnectSlotExpired(
        val memberId: MemberId,
    ) : HostCommand

    data object PingDue : HostCommand

    data object StopDiscovery : MemberCommand

    data class RequestToJoin(
        val endpointId: EndpointId,
        val displayName: String,
    ) : MemberCommand

    data object CancelJoinRequest : MemberCommand

    data object LeaveRoom : MemberCommand

    data object ReconnectTimedOut : MemberCommand

    data object RetryReconnect : MemberCommand

    data object DiscoveryHintDue : MemberCommand

    data class SetMicrophoneMuted(
        val isMicrophoneMuted: Boolean,
    ) : SharedCommand

    data class TransportEventReceived(
        val event: TransportEvent,
    ) : SharedCommand

    class PayloadReceived(
        val endpointId: EndpointId,
        val payload: ByteArray,
    ) : SharedCommand

    data object DismissEndedRoom : SharedCommand

    data class DisconnectEndpoint(
        val endpointId: EndpointId,
    ) : SharedCommand
}
