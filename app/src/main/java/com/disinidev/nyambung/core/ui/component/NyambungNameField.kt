package com.disinidev.nyambung.core.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.settings.DisplayNameRules
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun NyambungNameField(
    content: NameFieldContent,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = content.value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = content.label) },
        leadingIcon = {
            Icon(painter = painterResource(content.iconResource), contentDescription = null)
        },
        supportingText = {
            Row {
                Text(text = content.errorText.orEmpty(), modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(NyambungDimensions.spacingSmall))
                Text(text = content.counterText)
            }
        },
        isError = content.errorText != null,
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions =
            KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

@Preview(name = "Terang")
@Composable
private fun NyambungNameFieldLightPreview() {
    NyambungNameFieldPreviewContent(themePreference = ThemePreference.LIGHT, errorText = null)
}

@Preview(name = "Gelap, galat")
@Composable
private fun NyambungNameFieldErrorDarkPreview() {
    NyambungNameFieldPreviewContent(
        themePreference = ThemePreference.DARK,
        errorText = stringResource(R.string.error_display_name_empty),
    )
}

@Composable
private fun NyambungNameFieldPreviewContent(
    themePreference: ThemePreference,
    errorText: String?,
) {
    NyambungTheme(themePreference = themePreference) {
        Surface {
            NyambungNameField(
                content =
                    NameFieldContent(
                        value = if (errorText == null) stringResource(R.string.app_name) else "",
                        label = stringResource(R.string.display_name_label),
                        counterText = stringResource(R.string.display_name_counter, 0, DisplayNameRules.MAX_LENGTH),
                        errorText = errorText,
                        iconResource = R.drawable.ic_badge,
                    ),
                onValueChange = {},
                onDone = {},
                modifier = Modifier.padding(NyambungDimensions.contentPadding),
            )
        }
    }
}
