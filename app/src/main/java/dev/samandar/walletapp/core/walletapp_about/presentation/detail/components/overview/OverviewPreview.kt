package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.WalletAboutPreviewDot
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.walletAboutDetailBodyStyle

@Composable
fun OverviewPreview(accentColor: Color) {
    Column(
        modifier = androidx.compose.ui.Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.about_version_title),
            style = MaterialTheme.walletTypography.title,
            color = accentColor,
        )
        listOf(
            R.string.about_area_core_title,
            R.string.about_area_monitoring_title,
            R.string.about_area_tools_title,
            R.string.about_area_security_title,
        ).forEach { titleRes ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                WalletAboutPreviewDot(color = accentColor)
                Spacer(modifier = androidx.compose.ui.Modifier.width(10.dp))
                Text(
                    text = stringResource(titleRes),
                    style = walletAboutDetailBodyStyle(),
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.74f),
                )
            }
        }
    }
}
