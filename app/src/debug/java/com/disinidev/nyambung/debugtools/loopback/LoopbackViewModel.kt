package com.disinidev.nyambung.debugtools.loopback

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.disinidev.nyambung.core.codec.OpusEncoderConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoopbackViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val loopbackEngine = LoopbackEngine()
    private val mutableUiState = MutableStateFlow(LoopbackUiState())
    private var statsRefreshJob: Job? = null

    val uiState: StateFlow<LoopbackUiState> = mutableUiState.asStateFlow()

    fun onAction(action: LoopbackAction) {
        when (action) {
            is LoopbackAction.BitrateSelected -> {
                selectBitrate(action.bitrateBitsPerSecond)
            }

            LoopbackAction.StartClicked -> {
                startLoopback()
            }

            LoopbackAction.StopClicked -> {
                stopLoopback()
            }

            LoopbackAction.MicrophonePermissionDenied -> {
                mutableUiState.update { it.copy(isMicrophonePermissionDenied = true) }
            }
        }
    }

    override fun onCleared() {
        loopbackEngine.stop()
    }

    private fun selectBitrate(bitrateBitsPerSecond: Int) {
        if (loopbackEngine.isActive) return
        mutableUiState.update { it.copy(selectedBitrateBitsPerSecond = bitrateBitsPerSecond) }
    }

    private fun startLoopback() {
        val permissionState =
            ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.RECORD_AUDIO)
        if (permissionState != PackageManager.PERMISSION_GRANTED) {
            mutableUiState.update { it.copy(isMicrophonePermissionDenied = true) }
            return
        }
        val encoderConfig = OpusEncoderConfig(bitrateBitsPerSecond = uiState.value.selectedBitrateBitsPerSecond)
        loopbackEngine.start(encoderConfig)
        mutableUiState.update { it.copy(isMicrophonePermissionDenied = false) }
        refreshStatsWhileRunning()
    }

    private fun stopLoopback() {
        loopbackEngine.stop()
        publishEngineState()
    }

    private fun refreshStatsWhileRunning() {
        statsRefreshJob?.cancel()
        statsRefreshJob =
            viewModelScope.launch {
                do {
                    publishEngineState()
                    delay(STATS_REFRESH_INTERVAL_MILLIS)
                } while (loopbackEngine.isActive)
                publishEngineState()
            }
    }

    private fun publishEngineState() {
        mutableUiState.update {
            it.copy(
                isRunning = loopbackEngine.isActive,
                stats = loopbackEngine.stats,
                enabledEffects = loopbackEngine.enabledEffects,
                failure = loopbackEngine.failure,
            )
        }
    }

    private companion object {
        const val STATS_REFRESH_INTERVAL_MILLIS = 500L
    }
}
