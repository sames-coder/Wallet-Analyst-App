package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.planning

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.WalletAboutPreviewProgress

@Composable
fun SplitBillPreview(accentColor: Color) {
    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ParticipantAvatars(accentColor = accentColor)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.about_split_bill_title),
                    style = MaterialTheme.walletTypography.title,
                )
                Text(
                    text = stringResource(R.string.about_preview_split_summary),
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.58f),
                )
            }
        }
        WalletAboutPreviewProgress(
            progress = 0.66f,
            accentColor = accentColor,
        )
    }
}

@Composable
private fun ParticipantAvatars(accentColor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = accentColor.copy(alpha = 0.14f + index * 0.10f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
