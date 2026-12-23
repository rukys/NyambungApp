package com.disinidev.nyambung.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NyambungColors(
    val signal: StatusColors,
    val signalGood: StatusColors,
    val signalWeak: StatusColors,
    val signalLost: StatusColors,
)

private val helmetYellowSignal =
    StatusColors(
        container = Color(0xFFF2B705),
        content = Color(0xFF1A1C1E),
    )

internal val nyambungLightColors =
    NyambungColors(
        signal = helmetYellowSignal,
        signalGood = StatusColors(container = Color(0xFFDCEFD9), content = Color(0xFF1E5B25)),
        signalWeak = StatusColors(container = Color(0xFFFDE7CF), content = Color(0xFF8A3B00)),
        signalLost = StatusColors(container = Color(0xFFFDE4E4), content = Color(0xFFA3221F)),
    )

internal val nyambungDarkColors =
    NyambungColors(
        signal = helmetYellowSignal,
        signalGood = StatusColors(container = Color(0xFF1D3A20), content = Color(0xFFA8D8A6)),
        signalWeak = StatusColors(container = Color(0xFF4A2A10), content = Color(0xFFFFC08A)),
        signalLost = StatusColors(container = Color(0xFF4A1F1E), content = Color(0xFFFFB3AE)),
    )

val LocalNyambungColors = staticCompositionLocalOf { nyambungLightColors }
