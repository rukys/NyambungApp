package com.disinidev.nyambung.feature.onboarding.permission

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.permission.PermissionGroup
import com.disinidev.nyambung.core.permission.SystemSettingsIntents
import com.disinidev.nyambung.core.permission.openSystemScreen
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

private val permissionIconSize = NyambungDimensions.spacingHuge

@Composable
fun PermissionRoute(
    onPermissionsGranted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PermissionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            viewModel.onRequestFinished()
        }
    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenResumed()
        onPauseOrDispose {}
    }
    LaunchedEffect(uiState) {
        if (uiState == PermissionUiState.Granted) onPermissionsGranted()
    }
    PermissionScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                PermissionAction.GrantClicked -> {
                    viewModel.onRequestStarted()
                    permissionLauncher.launch(uiState.requestedPermissions().toTypedArray())
                }

                PermissionAction.OpenSettingsClicked -> {
                    context.openSystemScreen(SystemSettingsIntents.appDetails(context))
                }
            }
        },
        modifier = modifier,
    )
}

@Composable
fun PermissionScreen(
    uiState: PermissionUiState,
    onAction: (PermissionAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (uiState) {
            is PermissionUiState.Explaining -> {
                PermissionStepContent(
                    group = uiState.group,
                    message = stringResource(uiState.group.reasonResource()),
                    isDenied = false,
                    onAction = onAction,
                )
            }

            is PermissionUiState.Denied -> {
                PermissionStepContent(
                    group = uiState.group,
                    message = stringResource(uiState.group.deniedResource()),
                    isDenied = true,
                    onAction = onAction,
                )
            }

            PermissionUiState.Granted -> {
                Unit
            }
        }
    }
}

@Composable
private fun PermissionStepContent(
    group: PermissionGroup,
    message: String,
    isDenied: Boolean,
    onAction: (PermissionAction) -> Unit,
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
            Icon(
                painter = painterResource(group.iconResource()),
                contentDescription = null,
                modifier = Modifier.size(permissionIconSize),
                tint = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
            Text(
                text = stringResource(group.titleResource()),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(NyambungDimensions.spacingSmall))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
        PermissionButtons(isDenied = isDenied, onAction = onAction)
    }
}

@Composable
private fun PermissionButtons(
    isDenied: Boolean,
    onAction: (PermissionAction) -> Unit,
) {
    if (!isDenied) {
        NyambungPrimaryButton(
            text = stringResource(R.string.permission_grant_button),
            onClick = { onAction(PermissionAction.GrantClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingSmall)) {
        NyambungPrimaryButton(
            text = stringResource(R.string.permission_open_settings_button),
            onClick = { onAction(PermissionAction.OpenSettingsClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(
            onClick = { onAction(PermissionAction.GrantClicked) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = NyambungDimensions.buttonMinimumHeight),
        ) {
            Text(
                text = stringResource(R.string.permission_retry_button),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

private fun PermissionUiState.requestedPermissions(): List<String> =
    when (this) {
        is PermissionUiState.Explaining -> requestedPermissions
        is PermissionUiState.Denied -> requestedPermissions
        PermissionUiState.Granted -> emptyList()
    }

@DrawableRes
private fun PermissionGroup.iconResource(): Int =
    when (this) {
        PermissionGroup.MICROPHONE -> R.drawable.ic_mic
        PermissionGroup.NEARBY_DEVICES -> R.drawable.ic_radar
        PermissionGroup.LOCATION -> R.drawable.ic_location_on
        PermissionGroup.NOTIFICATIONS -> R.drawable.ic_notifications
    }

@StringRes
private fun PermissionGroup.titleResource(): Int =
    when (this) {
        PermissionGroup.MICROPHONE -> R.string.permission_microphone_title
        PermissionGroup.NEARBY_DEVICES -> R.string.permission_nearby_title
        PermissionGroup.LOCATION -> R.string.permission_location_title
        PermissionGroup.NOTIFICATIONS -> R.string.permission_notifications_title
    }

@StringRes
private fun PermissionGroup.reasonResource(): Int =
    when (this) {
        PermissionGroup.MICROPHONE -> R.string.permission_microphone_reason
        PermissionGroup.NEARBY_DEVICES -> R.string.permission_nearby_reason
        PermissionGroup.LOCATION -> R.string.permission_location_reason
        PermissionGroup.NOTIFICATIONS -> R.string.permission_notifications_reason
    }

@StringRes
private fun PermissionGroup.deniedResource(): Int =
    when (this) {
        PermissionGroup.MICROPHONE -> R.string.permission_microphone_denied
        PermissionGroup.NEARBY_DEVICES -> R.string.permission_nearby_denied
        PermissionGroup.LOCATION -> R.string.permission_location_denied
        PermissionGroup.NOTIFICATIONS -> R.string.permission_notifications_denied
    }

@Preview(name = "Terang")
@Composable
private fun PermissionScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        PermissionScreen(
            uiState = PermissionUiState.Explaining(PermissionGroup.MICROPHONE, emptyList()),
            onAction = {},
        )
    }
}

@Preview(name = "Gelap, ditolak")
@Composable
private fun PermissionScreenDeniedDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        PermissionScreen(
            uiState = PermissionUiState.Denied(PermissionGroup.MICROPHONE, emptyList()),
            onAction = {},
        )
    }
}

@Preview(name = "Huruf terbesar", fontScale = 2f)
@Composable
private fun PermissionScreenLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        PermissionScreen(
            uiState = PermissionUiState.Explaining(PermissionGroup.LOCATION, emptyList()),
            onAction = {},
        )
    }
}
