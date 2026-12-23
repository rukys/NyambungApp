package com.disinidev.nyambung.debugtools.loopback

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.audio.AudioCapture
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

private const val BITS_PER_KILOBIT = 1_000

@Composable
fun LoopbackRoute(
    modifier: Modifier = Modifier,
    viewModel: LoopbackViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            val action = if (isGranted) LoopbackAction.StartClicked else LoopbackAction.MicrophonePermissionDenied
            viewModel.onAction(action)
        }
    LoopbackScreen(
        uiState = uiState,
        onAction = { action ->
            val needsPermission =
                action == LoopbackAction.StartClicked &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) !=
                    PackageManager.PERMISSION_GRANTED
            if (needsPermission) {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            } else {
                viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
fun LoopbackScreen(
    uiState: LoopbackUiState,
    onAction: (LoopbackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(NyambungDimensions.contentPadding),
            verticalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingMedium),
        ) {
            Text(
                text = stringResource(R.string.loopback_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.loopback_instruction),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.loopback_speaker_warning),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            BitrateSelector(uiState = uiState, onAction = onAction)
            NyambungPrimaryButton(
                text =
                    stringResource(
                        if (uiState.isRunning) R.string.loopback_stop_button else R.string.loopback_start_button,
                    ),
                onClick = {
                    onAction(if (uiState.isRunning) LoopbackAction.StopClicked else LoopbackAction.StartClicked)
                },
                modifier = Modifier.fillMaxWidth(),
            )
            LoopbackMessage(uiState = uiState)
            LoopbackStatsSection(uiState = uiState)
        }
    }
}

@Composable
private fun BitrateSelector(
    uiState: LoopbackUiState,
    onAction: (LoopbackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.loopback_bitrate_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingSmall)) {
            uiState.bitrateOptions.forEach { bitrateBitsPerSecond ->
                FilterChip(
                    selected = uiState.selectedBitrateBitsPerSecond == bitrateBitsPerSecond,
                    onClick = { onAction(LoopbackAction.BitrateSelected(bitrateBitsPerSecond)) },
                    enabled = !uiState.isRunning,
                    label = {
                        Text(stringResource(R.string.loopback_bitrate_option, bitrateBitsPerSecond / BITS_PER_KILOBIT))
                    },
                )
            }
        }
    }
}

@Composable
private fun LoopbackMessage(
    uiState: LoopbackUiState,
    modifier: Modifier = Modifier,
) {
    val messageResource =
        when {
            uiState.isMicrophonePermissionDenied -> R.string.loopback_permission_denied
            uiState.failure != null -> uiState.failure.messageResource()
            else -> return
        }
    Text(
        text = stringResource(messageResource),
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun LoopbackStatsSection(
    uiState: LoopbackUiState,
    modifier: Modifier = Modifier,
) {
    val stats = uiState.stats
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingSmall)) {
        Text(
            text = stringResource(R.string.loopback_stats_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        LoopbackStatRow(R.string.loopback_stat_processed_frames, stats.processedFrameCount.toString())
        LoopbackStatRow(R.string.loopback_stat_dtx_frames, stats.dtxFrameCount.toString())
        LoopbackStatRow(R.string.loopback_stat_failed_frames, stats.failedFrameCount.toString())
        LoopbackStatRow(R.string.loopback_stat_average_packet, stats.averagePacketSizeBytes.toString())
        LoopbackStatRow(
            R.string.loopback_stat_bitrate,
            stringResource(R.string.loopback_stat_bitrate_value, stats.averageBitrateKilobitsPerSecond),
        )
        LoopbackStatRow(R.string.loopback_stat_effects, effectsDescription(uiState.enabledEffects))
    }
}

@Composable
private fun LoopbackStatRow(
    labelResource: Int,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = stringResource(labelResource),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun effectsDescription(enabledEffects: Set<AudioCapture.VoiceEffect>): String {
    if (enabledEffects.isEmpty()) return stringResource(R.string.loopback_effects_none)
    return enabledEffects
        .map { stringResource(it.labelResource()) }
        .joinToString()
}

private fun AudioCapture.VoiceEffect.labelResource(): Int =
    when (this) {
        AudioCapture.VoiceEffect.ECHO_CANCELER -> R.string.loopback_effect_echo_canceler
        AudioCapture.VoiceEffect.NOISE_SUPPRESSOR -> R.string.loopback_effect_noise_suppressor
        AudioCapture.VoiceEffect.AUTOMATIC_GAIN_CONTROL -> R.string.loopback_effect_automatic_gain_control
    }

private fun LoopbackFailure.messageResource(): Int =
    when (this) {
        LoopbackFailure.CODEC_UNAVAILABLE -> R.string.loopback_failure_codec
        LoopbackFailure.MICROPHONE_UNAVAILABLE -> R.string.loopback_failure_microphone
        LoopbackFailure.SPEAKER_UNAVAILABLE -> R.string.loopback_failure_speaker
        LoopbackFailure.AUDIO_START_FAILED -> R.string.loopback_failure_audio_start
        LoopbackFailure.MICROPHONE_READ_FAILED -> R.string.loopback_failure_microphone_read
    }

@Preview(name = "Terang")
@Composable
private fun LoopbackScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        LoopbackScreen(uiState = previewUiState, onAction = {})
    }
}

@Preview(name = "Gelap")
@Composable
private fun LoopbackScreenDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        LoopbackScreen(uiState = previewUiState, onAction = {})
    }
}

@Preview(name = "Huruf terbesar", fontScale = 2f)
@Composable
private fun LoopbackScreenLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        LoopbackScreen(uiState = previewUiState, onAction = {})
    }
}

private val previewUiState =
    LoopbackUiState(
        isRunning = true,
        stats = LoopbackStats(processedFrameCount = 500, dtxFrameCount = 120, encodedByteCount = 22_800),
        enabledEffects = setOf(AudioCapture.VoiceEffect.ECHO_CANCELER, AudioCapture.VoiceEffect.NOISE_SUPPRESSOR),
    )
