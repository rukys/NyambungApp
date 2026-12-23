package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.transport.FakePeerTransport

class RoomTestPhone(
    val transport: FakePeerTransport,
    val roomStateMachine: RoomStateMachine,
) {
    val endpointId: EndpointId
        get() = transport.endpointId

    val state: RoomState
        get() = roomStateMachine.state.value

    val activeRoom: ActiveRoom
        get() =
            when (val currentState = state) {
                is RoomState.Hosting -> currentState.room

                is RoomState.InRoom -> currentState.room

                is RoomState.Reconnecting -> currentState.room

                RoomState.Idle,
                is RoomState.Discovering,
                is RoomState.AwaitingApproval,
                is RoomState.Ended,
                -> throw AssertionError("Expected an active room but state was $currentState")
            }

    val pendingJoinRequests: List<JoinRequest>
        get() = (state as? RoomState.Hosting)?.pendingJoinRequests.orEmpty()

    fun memberNamed(displayName: String): Member = activeRoom.members.single { it.displayName == displayName }
}
