package com.disinidev.nyambung.debugtools.loopback

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

class LoopbackActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NyambungTheme {
                LoopbackRoute()
            }
        }
    }
}
