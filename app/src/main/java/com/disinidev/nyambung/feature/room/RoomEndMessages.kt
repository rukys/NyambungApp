package com.disinidev.nyambung.feature.room

import androidx.annotation.StringRes
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.session.RoomEndReason

@StringRes
internal fun RoomEndReason.messageResource(wasHost: Boolean): Int =
    when (this) {
        RoomEndReason.CLOSED_BY_HOST -> R.string.room_ended_closed_by_host
        RoomEndReason.JOIN_REJECTED -> R.string.room_ended_join_rejected
        RoomEndReason.ROOM_FULL -> R.string.room_ended_room_full
        RoomEndReason.RECONNECT_FAILED -> R.string.room_ended_reconnect_failed
        RoomEndReason.HOST_LOST -> R.string.room_ended_host_lost
        RoomEndReason.ERROR -> if (wasHost) R.string.error_room_create_failed else R.string.error_room_join_failed
    }
