package com.disinidev.nyambung.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun NyambungPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes iconResource: Int? = null,
) {
    val signalColors = NyambungTheme.colors.signal
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = NyambungDimensions.buttonMinimumHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = signalColors.container,
                contentColor = signalColors.content,
            ),
    ) {
        if (iconResource != null) {
            Icon(
                painter = painterResource(iconResource),
                contentDescription = null,
                modifier = Modifier.padding(end = ButtonDefaults.IconSpacing),
            )
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview(name = "Terang")
@Composable
private fun NyambungPrimaryButtonLightPreview() {
    NyambungPrimaryButtonPreviewContent(themePreference = ThemePreference.LIGHT)
}

@Preview(name = "Gelap")
@Composable
private fun NyambungPrimaryButtonDarkPreview() {
    NyambungPrimaryButtonPreviewContent(themePreference = ThemePreference.DARK)
}

@Composable
private fun NyambungPrimaryButtonPreviewContent(themePreference: ThemePreference) {
    NyambungTheme(themePreference = themePreference) {
        Surface {
            NyambungPrimaryButton(
                text = stringResource(R.string.home_create_room_button),
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
