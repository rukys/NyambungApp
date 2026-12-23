package com.disinidev.nyambung

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disinidev.nyambung.core.ui.theme.NyambungTheme
import com.disinidev.nyambung.core.ui.theme.isDarkTheme
import com.disinidev.nyambung.navigation.NyambungNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value is MainUiState.Loading }
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val readyState = uiState as? MainUiState.Ready ?: return@setContent
            NyambungApp(readyState)
        }
    }

    @Composable
    private fun NyambungApp(readyState: MainUiState.Ready) {
        val themePreference = readyState.themePreference
        val startDestination = remember { readyState.startDestination }
        val isDarkTheme = themePreference.isDarkTheme()
        DisposableEffect(isDarkTheme) {
            val systemBarStyle =
                SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDarkTheme }
            enableEdgeToEdge(statusBarStyle = systemBarStyle, navigationBarStyle = systemBarStyle)
            onDispose {}
        }
        NyambungTheme(themePreference = themePreference) {
            NyambungNavHost(startDestination = startDestination)
        }
    }
}
