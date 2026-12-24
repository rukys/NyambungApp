package com.disinidev.nyambung.feature.room

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.session.RoomEndReason
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.ui.component.NyambungInfoBanner
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@Composable
fun RoomRoute(
    onRoomClosed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RoomViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState) {
        if (uiState == RoomUiState.Closed) onRoomClosed()
    }
    BackHandler {
        when (val state = uiState) {
            is RoomUiState.Active -> {
                viewModel.onAction(if (state.isHost) RoomAction.CloseRoomClicked else RoomAction.LeaveClicked)
            }

            is RoomUiState.Ended -> {
                viewModel.onAction(RoomAction.BackHomeClicked)
            }

            RoomUiState.Opening,
            RoomUiState.Closed,
            -> {
                Unit
            }
        }
    }
    RoomScreen(uiState = uiState, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
fun RoomScreen(
    uiState: RoomUiState,
    onAction: (RoomAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        is RoomUiState.Active -> RoomActiveContent(uiState = uiState, onAction = onAction, modifier = modifier)

        is RoomUiState.Ended -> RoomEndedContent(uiState = uiState, onAction = onAction, modifier = modifier)

        RoomUiState.Opening,
        RoomUiState.Closed,
        -> RoomOpeningContent(modifier = modifier)
    }
}

@Composable
private fun RoomActiveContent(
    uiState: RoomUiState.Active,
    onAction: (RoomAction) -> Unit,
    modifier: Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { RoomTopAppBar(uiState = uiState, onAction = onAction) },
    ) { contentPadding ->
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            contentPadding = PaddingValues(NyambungDimensions.screenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(NyambungDimensions.listItemGap),
        ) {
            if (uiState.isReconnecting) {
                item {
                    NyambungInfoBanner(
                        iconResource = R.drawable.ic_warning,
                        message = stringResource(R.string.room_reconnecting),
                        actionLabel = stringResource(R.string.room_leave_button),
                        onActionClick = { onAction(RoomAction.LeaveClicked) },
                    )
                }
            }
            items(items = uiState.members, key = { member -> member.memberId }) { member ->
                RoomMemberRow(member = member, showsRoundTrip = uiState.isHost)
            }
            if (uiState.isHost && uiState.members.size <= 1) {
                item { RoomWaitingMembersText() }
            }
        }
    }
    val joinRequest = uiState.joinRequest
    if (uiState.isHost && joinRequest != null) {
        JoinRequestSheet(
            joinRequest = joinRequest,
            waitingJoinRequestCount = uiState.waitingJoinRequestCount,
            onAction = onAction,
        )
    }
    if (uiState.showsCloseDialog) RoomCloseDialog(onAction = onAction)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoomTopAppBar(
    uiState: RoomUiState.Active,
    onAction: (RoomAction) -> Unit,
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = uiState.roomName,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        pluralStringResource(
                            R.plurals.room_member_count,
                            uiState.roomCapacity,
                            uiState.members.size,
                            uiState.roomCapacity,
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        actions = {
            TextButton(
                onClick = {
                    onAction(if (uiState.isHost) RoomAction.CloseRoomClicked else RoomAction.LeaveClicked)
                },
            ) {
                Text(
                    text =
                        stringResource(
                            if (uiState.isHost) R.string.room_close_button else R.string.room_leave_button,
                        ),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun RoomWaitingMembersText() {
    Text(
        text = stringResource(R.string.room_waiting_members),
        modifier = Modifier.padding(vertical = NyambungDimensions.spacingMedium),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun RoomCloseDialog(onAction: (RoomAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(RoomAction.CloseDialogDismissed) },
        title = { Text(text = stringResource(R.string.room_close_dialog_title)) },
        text = { Text(text = stringResource(R.string.room_close_dialog_message)) },
        confirmButton = {
            TextButton(onClick = { onAction(RoomAction.CloseRoomConfirmed) }) {
                Text(text = stringResource(R.string.room_close_button))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(RoomAction.CloseDialogDismissed) }) {
                Text(text = stringResource(R.string.room_close_dialog_cancel))
            }
        },
    )
}

@Composable
private fun RoomEndedContent(
    uiState: RoomUiState.Ended,
    onAction: (RoomAction) -> Unit,
    modifier: Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(NyambungDimensions.screenHorizontalPadding),
        ) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(uiState.reason.messageResource(uiState.wasHost)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(modifier = Modifier.height(NyambungDimensions.sectionGap))
            NyambungPrimaryButton(
                text = stringResource(R.string.room_back_home_button),
                onClick = { onAction(RoomAction.BackHomeClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RoomOpeningContent(modifier: Modifier) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

private val previewMembers =
    listOf(
        RoomMemberItem(
            memberId = 0,
            displayName = "Budi",
            isHost = true,
            isSelf = true,
            isMicrophoneMuted = false,
            isReconnecting = false,
            roundTripMillis = null,
        ),
        RoomMemberItem(
            memberId = 1,
            displayName = "Sari",
            isHost = false,
            isSelf = false,
            isMicrophoneMuted = true,
            isReconnecting = false,
            roundTripMillis = 42L,
        ),
    )

private val previewState =
    RoomUiState.Active(
        roomName = "Touring Bandung",
        roomCapacity = 6,
        isHost = true,
        isReconnecting = false,
        members = previewMembers,
        joinRequest = null,
        waitingJoinRequestCount = 0,
        showsCloseDialog = false,
    )

@Preview(name = "Terang")
@Composable
private fun RoomScreenLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        RoomScreen(uiState = previewState, onAction = {})
    }
}

@Preview(name = "Gelap, lobby kosong")
@Composable
private fun RoomScreenEmptyLobbyDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        RoomScreen(uiState = previewState.copy(members = previewMembers.take(1)), onAction = {})
    }
}

@Preview(name = "Huruf terbesar, room berakhir", fontScale = 2f)
@Composable
private fun RoomScreenEndedLargestFontPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        RoomScreen(uiState = RoomUiState.Ended(RoomEndReason.CLOSED_BY_HOST, wasHost = false), onAction = {})
    }
}
