package dev.samandar.walletapp.core.walletapp_about.presentation.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.domain.model.WalletAboutArea
import dev.samandar.walletapp.core.walletapp_about.presentation.model.subtitleRes
import dev.samandar.walletapp.core.walletapp_about.presentation.model.titleRes

@Composable
fun AboutFeatureGroup(
    area: WalletAboutArea,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        AboutFeatureGroupHeader(area)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun AboutFeatureGroupHeader(area: WalletAboutArea) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(area.titleRes()),
            style = MaterialTheme.walletTypography.title,
        )
        Text(
            text = stringResource(area.subtitleRes()),
            style = walletAboutCompactDescriptionStyle(),
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.54f),
        )
    }
}
