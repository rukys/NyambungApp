package com.disinidev.nyambung.core.ui.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NyambungBackTopAppBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.navigation_back_description),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Preview(name = "Terang")
@Composable
private fun NyambungBackTopAppBarLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        Surface {
            NyambungBackTopAppBar(title = stringResource(R.string.create_room_title), onBackClick = {})
        }
    }
}

@Preview(name = "Gelap")
@Composable
private fun NyambungBackTopAppBarDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        Surface {
            NyambungBackTopAppBar(title = stringResource(R.string.discover_title), onBackClick = {})
        }
    }
}
