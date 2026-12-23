package com.disinidev.nyambung.core.codec

object OpusLibrary {
    private const val NATIVE_LIBRARY_NAME = "nyambung_codec"

    init {
        System.loadLibrary(NATIVE_LIBRARY_NAME)
    }

    fun versionName(): String = nativeVersionName()

    private external fun nativeVersionName(): String
}
