package dev.samandar.walletapp.core.walletapp_about.presentation.list.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutTopic
import dev.samandar.walletapp.core.walletapp_about.presentation.model.presentation

@Composable
fun MonitoringFeatureRow(
    topic: WalletAboutTopic,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val content = topic.feature.presentation()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WalletAboutTopicIcon(
            iconRes = content.iconRes,
            color = accentColor,
            size = 42.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(content.titleRes),
                style = MaterialTheme.walletTypography.title,
            )
            Text(
                text = stringResource(content.summaryRes),
                style = walletAboutCompactDescriptionStyle(),
                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        WalletAboutForwardIcon()
    }
}

@Composable
fun FeatureListRow(
    topic: WalletAboutTopic,
    accentColor: Color,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    val content = topic.feature.presentation()
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WalletAboutTopicIcon(
                iconRes = content.iconRes,
                color = accentColor,
                size = 38.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(content.titleRes),
                    style = MaterialTheme.walletTypography.title,
                )
                Text(
                    text = stringResource(content.summaryRes),
                    style = walletAboutCompactDescriptionStyle(),
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.54f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            WalletAboutForwardIcon()
        }
        if (showDivider) {
            WalletAboutGroupDivider()
        }
    }
}
