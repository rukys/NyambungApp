package com.disinidev.nyambung.feature.joinconfirm

sealed interface JoinConfirmAction {
    data object CancelClicked : JoinConfirmAction

    data object BackHomeClicked : JoinConfirmAction
}
