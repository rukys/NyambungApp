package com.disinidev.nyambung.core.codec

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OpusLibraryTest {
    @Test
    fun nativeLibraryReportsBundledOpusVersion() {
        assertEquals("libopus 1.6.1", OpusLibrary.versionName())
    }
}
