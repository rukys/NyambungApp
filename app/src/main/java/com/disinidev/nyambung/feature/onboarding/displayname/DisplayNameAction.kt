package com.disinidev.nyambung.feature.onboarding.displayname

sealed interface DisplayNameAction {
    data class NameChanged(
        val name: String,
    ) : DisplayNameAction

    data object SaveClicked : DisplayNameAction
}
