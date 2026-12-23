package com.disinidev.nyambung.feature.onboarding.welcome

sealed interface WelcomeAction {
    data object StartClicked : WelcomeAction
}
