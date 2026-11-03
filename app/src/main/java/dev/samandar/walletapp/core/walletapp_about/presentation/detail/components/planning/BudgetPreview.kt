package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.WalletAboutPreviewProgress

@Composable
fun BudgetPreview(accentColor: Color) {
    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.about_budgets_title),
                style = MaterialTheme.walletTypography.title,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "74%",
                style = MaterialTheme.walletTypography.label,
                color = accentColor,
            )
        }
        Text(
            text = stringResource(R.string.about_preview_budget_amount),
            style = MaterialTheme.walletTypography.body,
            color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.62f),
        )
        WalletAboutPreviewProgress(
            progress = 0.74f,
            accentColor = accentColor,
        )
    }
}
