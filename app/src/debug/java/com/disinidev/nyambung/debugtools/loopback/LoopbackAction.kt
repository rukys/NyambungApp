package com.disinidev.nyambung.debugtools.loopback

sealed interface LoopbackAction {
    data class BitrateSelected(
        val bitrateBitsPerSecond: Int,
    ) : LoopbackAction

    data object StartClicked : LoopbackAction

    data object StopClicked : LoopbackAction

    data object MicrophonePermissionDenied : LoopbackAction
}
