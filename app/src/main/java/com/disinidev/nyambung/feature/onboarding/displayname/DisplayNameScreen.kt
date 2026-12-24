package com.disinidev.nyambung.feature.onboarding.displayname

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.session.NameValidation
import com.disinidev.nyambung.core.settings.DisplayNameRules
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.component.NameFieldContent
import com.disinidev.nyambung.core.ui.component.NyambungNameField
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun DisplayNameRoute(
    onDisplayNameSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DisplayNameViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onDisplayNameSaved()
    }
    DisplayNameScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
fun DisplayNameScreen(
    uiState: DisplayNameUiState,
    onAction: (DisplayNameAction) -> Unit,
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
                    text = stringResource(R.string.display_name_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(NyambungDimensions.spacingSmall))
                Text(
                    text = stringResource(R.string.display_name_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
                DisplayNameField(uiState = uiState, onAction = onAction)
            }
            Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
            NyambungPrimaryButton(
                text = stringResource(R.string.display_name_save_button),
                onClick = { onAction(DisplayNameAction.SaveClicked) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving,
            )
        }
    }
}

@Composable
private fun DisplayNameField(
    uiState: DisplayNameUiState,
    onAction: (DisplayNameAction) -> Unit,
) {
    val errorResource = uiState.errorResource()
    NyambungNameField(
        content =
            NameFieldContent(
                value = uiState.name,
                label = stringResource(R.string.display_name_label),
                counterText =
                    stringResource(
                        R.string.display_name_counter,
                        DisplayNameRules.length(uiState.name),
                        DisplayNameRules.MAX_LENGTH,
                    ),
                errorText = errorResource?.let { stringResource(it) },
                iconResource = R.drawable.ic_badge,
            ),
        onValueChange = { name -> onAction(DisplayNameAction.NameChanged(name)) },
        onDone = { onAction(DisplayNameAction.SaveClicked) },
    )
}

private fun DisplayNameUiState.errorResource(): Int? {
    if (!showsValidation) return null
    return when (validation) {
        NameValidation.VALID -> null
        NameValidation.EMPTY -> R.string.error_display_name_empty
        NameValidation.TOO_LONG -> R.string.error_display_name_too_long
    }
}

private val previewState =
    DisplayNameUiState(
        name = "Redmi Note 11",
        validation = NameValidation.VALID,
        showsValidation = false,
        isSaving = false,
        isSaved = false,
    )

@Preview(name = "Terang")
@Composable
private fun DisplayNameScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        DisplayNameScreen(uiState = previewState, onAction = {})
    }
}

@Preview(name = "Gelap, kosong")
@Composable
private fun DisplayNameScreenEmptyDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        DisplayNameScreen(
            uiState =
                previewState.copy(
                    name = "",
                    validation = NameValidation.EMPTY,
                    showsValidation = true,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "Huruf terbesar", fontScale = 2f)
@Composable
private fun DisplayNameScreenLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        DisplayNameScreen(uiState = previewState, onAction = {})
    }
}
