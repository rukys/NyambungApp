package com.disinidev.nyambung.feature.discover

import com.disinidev.nyambung.core.transport.EndpointId

sealed interface DiscoverAction {
    data class RoomClicked(
        val endpointId: EndpointId,
    ) : DiscoverAction

    data object SearchAgainClicked : DiscoverAction

    data object EnableBluetoothClicked : DiscoverAction

    data object BackClicked : DiscoverAction
}
