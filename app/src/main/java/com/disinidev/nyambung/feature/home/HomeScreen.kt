package com.disinidev.nyambung.feature.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.permission.RadioRequirement
import com.disinidev.nyambung.core.permission.SystemSettingsIntents
import com.disinidev.nyambung.core.permission.openSystemScreen
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.component.NyambungInfoBanner
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun HomeRoute(
    onCreateRoomClick: () -> Unit,
    onFindRoomClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onGrantPermissionClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenResumed()
        onPauseOrDispose {}
    }
    HomeScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                HomeAction.CreateRoomClicked -> {
                    onCreateRoomClick()
                }

                HomeAction.FindRoomClicked -> {
                    onFindRoomClick()
                }

                HomeAction.SettingsClicked -> {
                    onSettingsClick()
                }

                HomeAction.GrantPermissionClicked -> {
                    onGrantPermissionClick()
                }

                is HomeAction.EnableRadioClicked -> {
                    context.openSystemScreen(SystemSettingsIntents.enableRadio(action.requirement))
                }
            }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                actions = {
                    IconButton(onClick = { onAction(HomeAction.SettingsClicked) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = stringResource(R.string.home_settings_description),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
            )
        },
    ) { contentPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(NyambungDimensions.screenHorizontalPadding),
        ) {
            Text(
                text = stringResource(R.string.home_greeting, uiState.displayName),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
            HomeRoomButtons(onAction = onAction)
            HomeBanners(uiState = uiState, onAction = onAction)
        }
    }
}

@Composable
private fun HomeRoomButtons(onAction: (HomeAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingMediumSmall)) {
        NyambungPrimaryButton(
            text = stringResource(R.string.home_create_room_button),
            onClick = { onAction(HomeAction.CreateRoomClicked) },
            modifier = Modifier.fillMaxWidth(),
            iconResource = R.drawable.ic_wifi_tethering,
        )
        FilledTonalButton(
            onClick = { onAction(HomeAction.FindRoomClicked) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = NyambungDimensions.buttonMinimumHeight),
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_radar),
                contentDescription = null,
                modifier = Modifier.padding(end = ButtonDefaults.IconSpacing),
            )
            Text(
                text = stringResource(R.string.home_find_room_button),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun HomeBanners(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
) {
    if (uiState.isPermissionMissing) {
        Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
        NyambungInfoBanner(
            iconResource = R.drawable.ic_warning,
            message = stringResource(R.string.home_permission_missing),
            actionLabel = stringResource(R.string.home_permission_button),
            onActionClick = { onAction(HomeAction.GrantPermissionClicked) },
        )
        return
    }
    uiState.disabledRadios.forEach { requirement ->
        Spacer(modifier = Modifier.height(NyambungDimensions.listItemGap))
        NyambungInfoBanner(
            iconResource = requirement.iconResource(),
            message = stringResource(requirement.messageResource()),
            actionLabel = stringResource(requirement.actionResource()),
            onActionClick = { onAction(HomeAction.EnableRadioClicked(requirement)) },
        )
    }
}

@DrawableRes
private fun RadioRequirement.iconResource(): Int =
    when (this) {
        RadioRequirement.BLUETOOTH -> R.drawable.ic_bluetooth
        RadioRequirement.WIFI -> R.drawable.ic_wifi
        RadioRequirement.LOCATION_SERVICE -> R.drawable.ic_location_on
    }

@StringRes
private fun RadioRequirement.messageResource(): Int =
    when (this) {
        RadioRequirement.BLUETOOTH -> R.string.home_bluetooth_off
        RadioRequirement.WIFI -> R.string.home_wifi_off
        RadioRequirement.LOCATION_SERVICE -> R.string.home_location_off
    }

@StringRes
private fun RadioRequirement.actionResource(): Int =
    when (this) {
        RadioRequirement.BLUETOOTH -> R.string.home_bluetooth_button
        RadioRequirement.WIFI -> R.string.home_wifi_button
        RadioRequirement.LOCATION_SERVICE -> R.string.home_location_button
    }

private val previewState =
    HomeUiState(
        displayName = "Budi",
        isPermissionMissing = false,
        disabledRadios = listOf(RadioRequirement.BLUETOOTH),
    )

@Preview(name = "Terang")
@Composable
private fun HomeScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        HomeScreen(uiState = previewState, onAction = {})
    }
}

@Preview(name = "Gelap")
@Composable
private fun HomeScreenDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        HomeScreen(uiState = previewState.copy(disabledRadios = emptyList()), onAction = {})
    }
}

@Preview(name = "Huruf terbesar", fontScale = 2f)
@Composable
private fun HomeScreenLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        HomeScreen(uiState = previewState.copy(isPermissionMissing = true), onAction = {})
    }
}
