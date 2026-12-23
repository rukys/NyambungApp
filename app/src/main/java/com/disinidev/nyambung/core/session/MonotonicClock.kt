package com.disinidev.nyambung.core.session

fun interface MonotonicClock {
    fun nowMillis(): Long
}
