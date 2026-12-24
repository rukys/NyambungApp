package com.disinidev.nyambung.feature.room

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.disinidev.nyambung.R
import com.disinidev.nyambung.core.session.JoinRequest
import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.ui.component.NyambungPrimaryButton
import com.disinidev.nyambung.core.ui.component.VerificationCodeCard
import com.disinidev.nyambung.core.ui.theme.NyambungDimensions
import com.disinidev.nyambung.core.ui.theme.NyambungTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun JoinRequestSheet(
    joinRequest: JoinRequest,
    waitingJoinRequestCount: Int,
    onAction: (RoomAction) -> Unit,
) {
    key(joinRequest.endpointId) {
        val sheetState =
            rememberModalBottomSheetState(
                skipPartiallyExpanded = true,
                confirmValueChange = { sheetValue -> sheetValue != SheetValue.Hidden },
            )
        ModalBottomSheet(
            onDismissRequest = {},
            sheetState = sheetState,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            JoinRequestContent(
                joinRequest = joinRequest,
                waitingJoinRequestCount = waitingJoinRequestCount,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun JoinRequestContent(
    joinRequest: JoinRequest,
    waitingJoinRequestCount: Int,
    onAction: (RoomAction) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(NyambungDimensions.screenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingMedium),
    ) {
        Text(
            text = stringResource(R.string.room_join_request_title, joinRequest.displayName),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (waitingJoinRequestCount > 0) {
            Text(
                text =
                    pluralStringResource(
                        R.plurals.room_join_request_waiting,
                        waitingJoinRequestCount,
                        waitingJoinRequestCount,
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        VerificationCodeCard(verificationCode = joinRequest.verificationCode)
        Text(
            text = stringResource(R.string.room_join_request_instruction, joinRequest.displayName),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        JoinRequestButtons(endpointId = joinRequest.endpointId, onAction = onAction)
    }
}

@Composable
private fun JoinRequestButtons(
    endpointId: EndpointId,
    onAction: (RoomAction) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingMediumSmall)) {
        OutlinedButton(
            onClick = { onAction(RoomAction.RejectJoinRequestClicked(endpointId)) },
            modifier =
                Modifier
                    .weight(1f)
                    .heightIn(min = NyambungDimensions.buttonMinimumHeight),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = stringResource(R.string.room_join_request_reject),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        NyambungPrimaryButton(
            text = stringResource(R.string.room_join_request_accept),
            onClick = { onAction(RoomAction.AcceptJoinRequestClicked(endpointId)) },
            modifier = Modifier.weight(1f),
        )
    }
}

private val previewJoinRequest =
    JoinRequest(endpointId = EndpointId("A1"), displayName = "Sari", verificationCode = "4821")

@Preview(name = "Terang")
@Composable
private fun JoinRequestContentLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        Surface {
            JoinRequestContent(joinRequest = previewJoinRequest, waitingJoinRequestCount = 2, onAction = {})
        }
    }
}

@Preview(name = "Gelap, huruf terbesar", fontScale = 2f)
@Composable
private fun JoinRequestContentDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        Surface {
            JoinRequestContent(joinRequest = previewJoinRequest, waitingJoinRequestCount = 0, onAction = {})
        }
    }
}
