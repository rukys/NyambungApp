package com.disinidev.nyambung.navigation

import kotlinx.serialization.Serializable

sealed interface NyambungDestination {
    @Serializable
    data object Home : NyambungDestination
}
