package com.disinidev.nyambung.navigation

import kotlinx.serialization.Serializable

sealed interface NyambungDestination {
    @Serializable
    data object Welcome : NyambungDestination

    @Serializable
    data class Permission(
        val origin: PermissionOrigin,
    ) : NyambungDestination

    @Serializable
    data object DisplayName : NyambungDestination

    @Serializable
    data object Home : NyambungDestination
}
