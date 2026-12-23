package com.disinidev.nyambung.core.session

sealed interface RoomState {
    data object Idle : RoomState

    data class Hosting(
        val room: ActiveRoom,
        val pendingJoinRequests: List<JoinRequest>,
    ) : RoomState

    data class Discovering(
        val rooms: List<DiscoveredRoom>,
        val shouldShowNoRoomsHint: Boolean,
    ) : RoomState

    data class AwaitingApproval(
        val room: DiscoveredRoom,
        val verificationCode: String?,
    ) : RoomState

    data class InRoom(
        val room: ActiveRoom,
    ) : RoomState

    data class Reconnecting(
        val room: ActiveRoom,
        val reconnectDeadlineMillis: Long,
    ) : RoomState

    data class Ended(
        val reason: RoomEndReason,
    ) : RoomState
}
