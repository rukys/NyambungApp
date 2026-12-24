package com.disinidev.nyambung.core.ui.component

import androidx.annotation.DrawableRes

data class NameFieldContent(
    val value: String,
    val label: String,
    val counterText: String,
    val errorText: String?,
    @param:DrawableRes val iconResource: Int,
)
