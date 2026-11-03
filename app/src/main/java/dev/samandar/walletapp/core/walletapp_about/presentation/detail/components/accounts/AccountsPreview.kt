package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.accounts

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.WalletAboutPreviewLine

@Composable
fun AccountsPreview(accentColor: Color) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AccountPreviewCard(
            iconRes = R.drawable.ic_card,
            title = stringResource(R.string.about_transaction_preview_account_value),
            amount = stringResource(R.string.about_preview_card_amount),
            accentColor = accentColor,
        )
        AccountPreviewCard(
            iconRes = R.drawable.wallet_cash,
            title = stringResource(R.string.about_accounts_title),
            amount = stringResource(R.string.about_preview_cash_amount),
            accentColor = accentColor.copy(alpha = 0.72f),
        )
    }
}

@Composable
private fun AccountPreviewCard(
    iconRes: Int,
    title: String,
    amount: String,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.11f),
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(accentColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.walletTypography.label,
                )
                WalletAboutPreviewLine(
                    accentColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.16f),
                    widthFraction = 0.48f,
                )
            }
            Text(
                text = amount,
                style = MaterialTheme.walletTypography.label,
                color = accentColor,
            )
        }
    }
}
