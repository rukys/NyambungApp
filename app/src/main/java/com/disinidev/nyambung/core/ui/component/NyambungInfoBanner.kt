package com.disinidev.nyambung.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun NyambungInfoBanner(
    @DrawableRes iconResource: Int,
    message: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(NyambungDimensions.contentPadding),
            verticalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingSmall),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingMediumSmall),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    painter = painterResource(iconResource),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            TextButton(
                onClick = onActionClick,
                modifier =
                    Modifier
                        .align(Alignment.End)
                        .heightIn(min = NyambungDimensions.minimumTouchTarget),
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Preview(name = "Terang")
@Composable
private fun NyambungInfoBannerLightPreview() {
    NyambungInfoBannerPreviewContent(themePreference = ThemePreference.LIGHT)
}

@Preview(name = "Gelap")
@Composable
private fun NyambungInfoBannerDarkPreview() {
    NyambungInfoBannerPreviewContent(themePreference = ThemePreference.DARK)
}

@Composable
private fun NyambungInfoBannerPreviewContent(themePreference: ThemePreference) {
    NyambungTheme(themePreference = themePreference) {
        Surface {
            NyambungInfoBanner(
                iconResource = R.drawable.ic_bluetooth,
                message = stringResource(R.string.home_bluetooth_off),
                actionLabel = stringResource(R.string.home_bluetooth_button),
                onActionClick = {},
                modifier = Modifier.padding(NyambungDimensions.contentPadding),
            )
        }
    }
}
