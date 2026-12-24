package com.disinidev.nyambung.feature.discover

import com.disinidev.nyambung.core.session.DiscoveredRoom

data class DiscoverUiState(
    val rooms: List<DiscoveredRoom>,
    val showsNoRoomsHint: Boolean,
    val isBluetoothOff: Boolean,
    val hasFailed: Boolean,
    val isAwaitingApproval: Boolean,
)
