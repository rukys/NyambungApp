package com.disinidev.nyambung.navigation

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class PermissionOrigin {
    ONBOARDING,
    HOME,
}
