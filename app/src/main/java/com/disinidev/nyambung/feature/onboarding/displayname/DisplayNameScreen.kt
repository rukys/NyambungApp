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
import com.disinidev.nyambung.core.settings.DisplayNameRules
import com.disinidev.nyambung.core.settings.DisplayNameValidation
import com.disinidev.nyambung.core.settings.ThemePreference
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
    OutlinedTextField(
        value = uiState.name,
        onValueChange = { name -> onAction(DisplayNameAction.NameChanged(name)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.display_name_label)) },
        leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_badge), contentDescription = null)
        },
        supportingText = {
            DisplayNameSupportingText(name = uiState.name, errorResource = errorResource)
        },
        isError = errorResource != null,
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions =
            KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
        keyboardActions = KeyboardActions(onDone = { onAction(DisplayNameAction.SaveClicked) }),
    )
}

@Composable
private fun DisplayNameSupportingText(
    name: String,
    errorResource: Int?,
) {
    Row {
        Text(
            text = errorResource?.let { stringResource(it) }.orEmpty(),
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(NyambungDimensions.spacingSmall))
        Text(
            text =
                stringResource(
                    R.string.display_name_counter,
                    DisplayNameRules.length(name),
                    DisplayNameRules.MAX_LENGTH,
                ),
        )
    }
}

private fun DisplayNameUiState.errorResource(): Int? {
    if (!showsValidation) return null
    return when (validation) {
        DisplayNameValidation.VALID -> null
        DisplayNameValidation.EMPTY -> R.string.error_display_name_empty
        DisplayNameValidation.TOO_LONG -> R.string.error_display_name_too_long
    }
}

private val previewState =
    DisplayNameUiState(
        name = "Redmi Note 11",
        validation = DisplayNameValidation.VALID,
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
                    validation = DisplayNameValidation.EMPTY,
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
