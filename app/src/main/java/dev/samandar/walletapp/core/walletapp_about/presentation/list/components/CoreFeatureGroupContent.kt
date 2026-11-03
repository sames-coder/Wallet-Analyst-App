package dev.samandar.walletapp.core.walletapp_about.presentation.list.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutFeature
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutTopic
import dev.samandar.walletapp.core.walletapp_about.presentation.model.presentation

@Composable
fun CoreFeatureGroupContent(
    topics: List<WalletAboutTopic>,
    accentColor: androidx.compose.ui.graphics.Color,
    onTopicClick: (WalletAboutTopic) -> Unit,
) {
    val transaction = remember(topics) {
        topics.firstOrNull { it.feature == WalletAboutFeature.TRANSACTIONS }
    }
    val foundations = remember(topics) {
        topics.filterNot { it.feature == WalletAboutFeature.TRANSACTIONS }
    }

    transaction?.let { topic ->
        PrimaryTransactionRow(
            topic = topic,
            accentColor = accentColor,
            onClick = { onTopicClick(topic) },
        )
    }

    if (foundations.isNotEmpty()) {
        WalletAboutGroupDivider()
        FoundationFeatureTiles(
            topics = foundations,
            accentColor = accentColor,
            onTopicClick = onTopicClick,
        )
    }
}

@Composable
private fun PrimaryTransactionRow(
    topic: WalletAboutTopic,
    accentColor: androidx.compose.ui.graphics.Color,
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
            size = 44.dp,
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
        WalletAboutForwardIcon()
    }
}

@Composable
private fun FoundationFeatureTiles(
    topics: List<WalletAboutTopic>,
    accentColor: androidx.compose.ui.graphics.Color,
    onTopicClick: (WalletAboutTopic) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        topics.take(2).forEach { topic ->
            FoundationFeatureTile(
                topic = topic,
                accentColor = accentColor,
                modifier = Modifier.weight(1f),
                onClick = { onTopicClick(topic) },
            )
        }
    }
}

@Composable
private fun FoundationFeatureTile(
    topic: WalletAboutTopic,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val content = topic.feature.presentation()
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        WalletAboutTopicIcon(
            iconRes = content.iconRes,
            color = accentColor,
            size = 36.dp,
        )
        Text(
            text = stringResource(content.titleRes),
            style = MaterialTheme.walletTypography.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(content.summaryRes),
            style = walletAboutCompactDescriptionStyle(),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.50f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
