package com.disinidev.nyambung.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

private const val TABULAR_NUMBERS = "tnum"

@Composable
fun VerificationCodeCard(
    verificationCode: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
    ) {
        Text(
            text = verificationCode,
            modifier = Modifier.padding(NyambungDimensions.spacingLarge),
            style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = TABULAR_NUMBERS),
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(name = "Terang")
@Composable
private fun VerificationCodeCardLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        Surface { VerificationCodeCard(verificationCode = "4821") }
    }
}

@Preview(name = "Gelap")
@Composable
private fun VerificationCodeCardDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        Surface { VerificationCodeCard(verificationCode = "4821") }
    }
}
