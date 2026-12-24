package com.disinidev.nyambung.feature.room

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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

private const val DETAIL_SEPARATOR = " · "

@Composable
internal fun RoomMemberRow(
    member: RoomMemberItem,
    showsRoundTrip: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(NyambungDimensions.contentPadding),
            horizontalArrangement = Arrangement.spacedBy(NyambungDimensions.spacingMediumSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_person),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                val details = memberDetails(member = member, showsRoundTrip = showsRoundTrip)
                if (details.isNotEmpty()) {
                    Text(
                        text = details.joinToString(DETAIL_SEPARATOR),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun memberDetails(
    member: RoomMemberItem,
    showsRoundTrip: Boolean,
): List<String> {
    val details = mutableListOf<String>()
    if (member.isHost) details += stringResource(R.string.room_member_host)
    if (member.isSelf) details += stringResource(R.string.room_member_self)
    if (member.isReconnecting) details += stringResource(R.string.room_member_reconnecting)
    if (member.isMicrophoneMuted) details += stringResource(R.string.room_member_muted)
    val roundTripMillis = member.roundTripMillis
    if (showsRoundTrip && roundTripMillis != null) {
        details += stringResource(R.string.room_member_round_trip, roundTripMillis.toInt())
    }
    return details
}

private val previewMember =
    RoomMemberItem(
        memberId = 1,
        displayName = "Sari",
        isHost = false,
        isSelf = false,
        isMicrophoneMuted = true,
        isReconnecting = false,
        roundTripMillis = 42L,
    )

@Preview(name = "Terang")
@Composable
private fun RoomMemberRowLightPreview() {
    NyambungTheme(themePreference = ThemePreference.LIGHT) {
        Surface { RoomMemberRow(member = previewMember, showsRoundTrip = true) }
    }
}

@Preview(name = "Gelap")
@Composable
private fun RoomMemberRowDarkPreview() {
    NyambungTheme(themePreference = ThemePreference.DARK) {
        Surface { RoomMemberRow(member = previewMember, showsRoundTrip = true) }
    }
}
