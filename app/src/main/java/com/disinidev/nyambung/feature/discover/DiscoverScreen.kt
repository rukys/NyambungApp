package com.disinidev.nyambung.feature.discover

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.permission.RadioRequirement
import com.disinidev.nyambung.core.permission.SystemSettingsIntents
import com.disinidev.nyambung.core.permission.openSystemScreen
import com.disinidev.nyambung.core.protocol.RoomId
import com.disinidev.nyambung.core.protocol.RoomInfo
import com.disinidev.nyambung.core.session.DiscoveredRoom
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.ui.component.NyambungBackTopAppBar
import com.disinidev.nyambung.core.ui.component.NyambungInfoBanner
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun DiscoverRoute(
    onJoinRequested: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscoverViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(uiState.isAwaitingApproval) {
        if (uiState.isAwaitingApproval) onJoinRequested()
    }
    DiscoverScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                DiscoverAction.BackClicked -> {
                    onBackClick()
                }

                DiscoverAction.EnableBluetoothClicked -> {
                    context.openSystemScreen(SystemSettingsIntents.enableRadio(RadioRequirement.BLUETOOTH))
                }

                is DiscoverAction.RoomClicked,
                DiscoverAction.SearchAgainClicked,
                -> {
                    viewModel.onAction(action)
                }
            }
        },
        modifier = modifier,
    )
}

@Composable
fun DiscoverScreen(
    uiState: DiscoverUiState,
    onAction: (DiscoverAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NyambungBackTopAppBar(
                title = stringResource(R.string.discover_title),
                onBackClick = { onAction(DiscoverAction.BackClicked) },
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            contentPadding = PaddingValues(NyambungDimensions.screenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(NyambungDimensions.listItemGap),
        ) {
            item { DiscoverStatus(uiState = uiState, onAction = onAction) }
            items(items = uiState.rooms, key = { room -> room.endpointId.value }) { room ->
                DiscoveredRoomRow(
                    room = room,
                    onClick = { onAction(DiscoverAction.RoomClicked(room.endpointId)) },
                )
            }
        }
    }
}

@Composable
private fun DiscoverStatus(
    uiState: DiscoverUiState,
    onAction: (DiscoverAction) -> Unit,
) {
    when {
        uiState.isBluetoothOff -> {
            NyambungInfoBanner(
                iconResource = R.drawable.ic_bluetooth,
                message = stringResource(R.string.discover_bluetooth_off),
                actionLabel = stringResource(R.string.discover_bluetooth_button),
                onActionClick = { onAction(DiscoverAction.EnableBluetoothClicked) },
            )
        }

        uiState.hasFailed -> {
            NyambungInfoBanner(
                iconResource = R.drawable.ic_warning,
                message = stringResource(R.string.error_discover_failed),
                actionLabel = stringResource(R.string.discover_search_again_button),
                onActionClick = { onAction(DiscoverAction.SearchAgainClicked) },
            )
        }

        else -> {
            DiscoverSearchingStatus(showsNoRoomsHint = uiState.showsNoRoomsHint, onAction = onAction)
        }
    }
}

@Composable
private fun DiscoverSearchingStatus(
    showsNoRoomsHint: Boolean,
    onAction: (DiscoverAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingMedium)) {
        Text(
            text = stringResource(R.string.discover_searching),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (showsNoRoomsHint) {
            NyambungInfoBanner(
                iconResource = R.drawable.ic_info,
                message = stringResource(R.string.discover_no_rooms),
                actionLabel = stringResource(R.string.discover_search_again_button),
                onActionClick = { onAction(DiscoverAction.SearchAgainClicked) },
            )
        }
    }
}

@Composable
private fun DiscoveredRoomRow(
    room: DiscoveredRoom,
    onClick: () -> Unit,
) {
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = NyambungDimensions.minimumTouchTarget)
                .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(NyambungDimensions.contentPadding),
            horizontalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingMediumSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_wifi_tethering),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room.roomInfo.roomName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text =
                        pluralStringResource(
                            R.plurals.room_member_count,
                            room.roomInfo.roomCapacity,
                            room.roomInfo.memberCount,
                            room.roomInfo.roomCapacity,
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private val previewState =
    DiscoverUiState(
        rooms =
            listOf(
                DiscoveredRoom(
                    EndpointId("A1"),
                    RoomInfo(roomId = RoomId(1), roomName = "Touring Bandung", memberCount = 3, roomCapacity = 6),
                ),
                DiscoveredRoom(
                    EndpointId("B2"),
                    RoomInfo(roomId = RoomId(2), roomName = "Kru panggung", memberCount = 1, roomCapacity = 6),
                ),
            ),
        showsNoRoomsHint = false,
        isBluetoothOff = false,
        hasFailed = false,
        isAwaitingApproval = false,
    )

@Preview(name = "Terang")
@Composable
private fun DiscoverScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        DiscoverScreen(uiState = previewState, onAction = {})
    }
}

@Preview(name = "Gelap, kosong")
@Composable
private fun DiscoverScreenEmptyDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        DiscoverScreen(uiState = previewState.copy(rooms = emptyList(), showsNoRoomsHint = true), onAction = {})
    }
}

@Preview(name = "Huruf terbesar", fontScale = 2f)
@Composable
private fun DiscoverScreenLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        DiscoverScreen(uiState = previewState, onAction = {})
    }
}
