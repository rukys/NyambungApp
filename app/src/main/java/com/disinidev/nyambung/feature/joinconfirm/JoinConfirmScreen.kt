package com.disinidev.nyambung.feature.joinconfirm

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.session.RoomEndReason
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.component.VerificationCodeCard
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme
import com.disinidev.nyambung.feature.room.messageResource

@Composable
fun JoinConfirmRoute(
    onJoined: () -> Unit,
    onClosed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JoinConfirmViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState) {
        when (uiState) {
            JoinConfirmUiState.Joined -> onJoined()

            JoinConfirmUiState.Closed -> onClosed()

            is JoinConfirmUiState.Waiting,
            is JoinConfirmUiState.Failed,
            -> Unit
        }
    }
    BackHandler {
        when (uiState) {
            is JoinConfirmUiState.Waiting -> viewModel.onAction(JoinConfirmAction.CancelClicked)

            is JoinConfirmUiState.Failed -> viewModel.onAction(JoinConfirmAction.BackHomeClicked)

            JoinConfirmUiState.Joined,
            JoinConfirmUiState.Closed,
            -> Unit
        }
    }
    JoinConfirmScreen(uiState = uiState, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
fun JoinConfirmScreen(
    uiState: JoinConfirmUiState,
    onAction: (JoinConfirmAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(NyambungDimensions.screenHorizontalPadding),
        ) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (uiState) {
                    is JoinConfirmUiState.Waiting -> {
                        JoinConfirmWaitingContent(uiState)
                    }

                    is JoinConfirmUiState.Failed -> {
                        JoinConfirmMessage(
                            stringResource(uiState.reason.messageResource(wasHost = false)),
                        )
                    }

                    JoinConfirmUiState.Joined,
                    JoinConfirmUiState.Closed,
                    -> {
                        Unit
                    }
                }
            }
            Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
            JoinConfirmButton(uiState = uiState, onAction = onAction)
        }
    }
}

@Composable
private fun JoinConfirmWaitingContent(uiState: JoinConfirmUiState.Waiting) {
    Text(
        text = uiState.roomName,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
    val verificationCode = uiState.verificationCode
    if (verificationCode == null) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(NyambungDimensions.spacingMedium))
        JoinConfirmMessage(stringResource(R.string.join_confirm_waiting_code))
        return
    }
    VerificationCodeCard(verificationCode = verificationCode)
    Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
    JoinConfirmMessage(stringResource(R.string.join_confirm_instruction))
}

@Composable
private fun JoinConfirmMessage(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun JoinConfirmButton(
    uiState: JoinConfirmUiState,
    onAction: (JoinConfirmAction) -> Unit,
) {
    when (uiState) {
        is JoinConfirmUiState.Waiting -> {
            OutlinedButton(
                onClick = { onAction(JoinConfirmAction.CancelClicked) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = NyambungDimensions.buttonMinimumHeight),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = stringResource(R.string.join_confirm_cancel_button),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        is JoinConfirmUiState.Failed -> {
            NyambungPrimaryButton(
                text = stringResource(R.string.room_back_home_button),
                onClick = { onAction(JoinConfirmAction.BackHomeClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        JoinConfirmUiState.Joined,
        JoinConfirmUiState.Closed,
        -> {
            Unit
        }
    }
}

@Preview(name = "Terang")
@Composable
private fun JoinConfirmScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        JoinConfirmScreen(
            uiState = JoinConfirmUiState.Waiting(roomName = "Touring Bandung", verificationCode = "4821"),
            onAction = {},
        )
    }
}

@Preview(name = "Gelap, ditolak")
@Composable
private fun JoinConfirmScreenRejectedDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        JoinConfirmScreen(uiState = JoinConfirmUiState.Failed(RoomEndReason.JOIN_REJECTED), onAction = {})
    }
}

@Preview(name = "Huruf terbesar", fontScale = 2f)
@Composable
private fun JoinConfirmScreenLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        JoinConfirmScreen(
            uiState = JoinConfirmUiState.Waiting(roomName = "Touring Bandung", verificationCode = "4821"),
            onAction = {},
        )
    }
}
