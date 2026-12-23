package com.disinidev.nyambung.feature.onboarding.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun WelcomeRoute(
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WelcomeScreen(
        onAction = { action ->
            when (action) {
                WelcomeAction.StartClicked -> onStartClick()
            }
        },
        modifier = modifier,
    )
}

@Composable
fun WelcomeScreen(
    onAction: (WelcomeAction) -> Unit,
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
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(NyambungDimensions.spacingSmall))
                Text(
                    text = stringResource(R.string.welcome_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
            NyambungPrimaryButton(
                text = stringResource(R.string.welcome_start_button),
                onClick = { onAction(WelcomeAction.StartClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(name = "Terang")
@Composable
private fun WelcomeScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        WelcomeScreen(onAction = {})
    }
}

@Preview(name = "Gelap")
@Composable
private fun WelcomeScreenDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        WelcomeScreen(onAction = {})
    }
}

@Preview(name = "Huruf terbesar", fontScale = 2f)
@Composable
private fun WelcomeScreenLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        WelcomeScreen(onAction = {})
    }
}
