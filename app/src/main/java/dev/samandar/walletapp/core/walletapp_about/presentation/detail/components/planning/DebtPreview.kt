package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@Composable
fun DebtPreview(accentColor: Color) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.about_debts_title),
            style = MaterialTheme.walletTypography.title,
        )
        DebtPreviewCard(
            title = stringResource(R.string.about_preview_debt_person),
            amount = stringResource(R.string.about_preview_debt_amount),
            accentColor = accentColor,
        )
        DebtPreviewCard(
            title = stringResource(R.string.about_preview_debt_due_label),
            amount = stringResource(R.string.about_preview_debt_due_date),
            accentColor = accentColor.copy(alpha = 0.70f),
        )
    }
}

@Composable
private fun DebtPreviewCard(
    title: String,
    amount: String,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = accentColor.copy(alpha = 0.10f),
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.walletTypography.body,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = amount,
                style = MaterialTheme.walletTypography.label,
                color = accentColor,
            )
        }
    }
}
