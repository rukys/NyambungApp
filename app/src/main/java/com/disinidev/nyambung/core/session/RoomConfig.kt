package com.disinidev.nyambung.core.session

data class RoomConfig(
    val roomCapacity: Int = FREE_ROOM_CAPACITY,
    val reconnectTimeoutMillis: Long = RECONNECT_TIMEOUT_MILLIS,
    val discoveryHintDelayMillis: Long = DISCOVERY_HINT_DELAY_MILLIS,
    val disconnectGraceMillis: Long = DISCONNECT_GRACE_MILLIS,
    val reconnectRetryDelayMillis: Long = RECONNECT_RETRY_DELAY_MILLIS,
    val pingIntervalMillis: Long = PING_INTERVAL_MILLIS,
) {
    companion object {
        const val FREE_ROOM_CAPACITY = 6
        const val RECONNECT_TIMEOUT_MILLIS = 60_000L
        const val DISCOVERY_HINT_DELAY_MILLIS = 15_000L
        const val DISCONNECT_GRACE_MILLIS = 1_000L
        const val RECONNECT_RETRY_DELAY_MILLIS = 2_000L
        const val PING_INTERVAL_MILLIS = 2_000L
    }
}
