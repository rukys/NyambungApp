package com.disinidev.nyambung.feature.createroom

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.session.NameRules
import com.disinidev.nyambung.core.session.NameValidation
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.component.NameFieldContent
import com.disinidev.nyambung.core.ui.component.NyambungBackTopAppBar
import com.disinidev.nyambung.core.ui.component.NyambungNameField
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun CreateRoomRoute(
    onRoomOpened: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateRoomViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isOpened) {
        if (uiState.isOpened) onRoomOpened()
    }
    CreateRoomScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                CreateRoomAction.BackClicked -> onBackClick()

                is CreateRoomAction.RoomNameChanged,
                CreateRoomAction.OpenRoomClicked,
                -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
fun CreateRoomScreen(
    uiState: CreateRoomUiState,
    onAction: (CreateRoomAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NyambungBackTopAppBar(
                title = stringResource(R.string.create_room_title),
                onBackClick = { onAction(CreateRoomAction.BackClicked) },
            )
        },
    ) { contentPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .imePadding()
                    .padding(NyambungDimensions.screenHorizontalPadding),
        ) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = stringResource(R.string.create_room_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
                CreateRoomNameField(uiState = uiState, onAction = onAction)
            }
            Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
            NyambungPrimaryButton(
                text = stringResource(R.string.create_room_open_button),
                onClick = { onAction(CreateRoomAction.OpenRoomClicked) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isOpened,
                iconResource = R.drawable.ic_wifi_tethering,
            )
        }
    }
}

@Composable
private fun CreateRoomNameField(
    uiState: CreateRoomUiState,
    onAction: (CreateRoomAction) -> Unit,
) {
    val errorResource = uiState.errorResource()
    NyambungNameField(
        content =
            NameFieldContent(
                value = uiState.roomName,
                label = stringResource(R.string.create_room_name_label),
                counterText =
                    stringResource(
                        R.string.create_room_counter,
                        NameRules.roomName.length(uiState.roomName),
                        NameRules.ROOM_NAME_MAX_LENGTH,
                    ),
                errorText = errorResource?.let { stringResource(it) },
                iconResource = R.drawable.ic_wifi_tethering,
            ),
        onValueChange = { roomName -> onAction(CreateRoomAction.RoomNameChanged(roomName)) },
        onDone = { onAction(CreateRoomAction.OpenRoomClicked) },
    )
}

@StringRes
private fun CreateRoomUiState.errorResource(): Int? {
    if (!showsValidation) return null
    return when (validation) {
        NameValidation.VALID -> null
        NameValidation.EMPTY -> R.string.error_room_name_empty
        NameValidation.TOO_LONG -> R.string.error_room_name_too_long
    }
}

private val previewState =
    CreateRoomUiState(
        roomName = "Touring Bandung",
        validation = NameValidation.VALID,
        showsValidation = false,
        isOpened = false,
    )

@Preview(name = "Terang")
@Composable
private fun CreateRoomScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        CreateRoomScreen(uiState = previewState, onAction = {})
    }
}

@Preview(name = "Gelap, kosong")
@Composable
private fun CreateRoomScreenEmptyDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        CreateRoomScreen(
            uiState = previewState.copy(roomName = "", validation = NameValidation.EMPTY, showsValidation = true),
            onAction = {},
        )
    }
}

@Preview(name = "Huruf terbesar", fontScale = 2f)
@Composable
private fun CreateRoomScreenLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        CreateRoomScreen(uiState = previewState, onAction = {})
    }
}
