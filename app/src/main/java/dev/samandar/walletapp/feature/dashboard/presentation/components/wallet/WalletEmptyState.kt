package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType

internal val WalletSurfaceColor = Color(0xFF050505)
internal val WalletCornerRadius = 32.dp
internal val WalletEmptyHeight = 224.dp

@Composable
internal fun WalletEmptyState(
    accentColor: Color,
    onAddAccount: ((AccountType) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WalletCornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(WalletEmptyHeight)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        lerpColor(WalletSurfaceColor, accentColor, 0.20f),
                        WalletSurfaceColor,
                    ),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.10f), shape)
            .padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Wallet,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.wallet_stack_empty_title),
                    style = MaterialTheme.walletTypography.title,
                    color = Color.White,
                )
                Text(
                    text = stringResource(R.string.wallet_stack_empty_description),
                    style = MaterialTheme.walletTypography.body,
                    color = Color.White.copy(alpha = 0.62f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onAddAccount?.invoke(AccountType.CARD) },
                enabled = onAddAccount != null,
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                ),
            ) {
                Icon(Icons.Filled.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.wallet_stack_add_card), style = MaterialTheme.walletTypography.label)
            }
            Button(
                onClick = { onAddAccount?.invoke(AccountType.CASH) },
                enabled = onAddAccount != null,
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.10f),
                    contentColor = Color.White,
                ),
            ) {
                Icon(Icons.Filled.Wallet, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.wallet_stack_add_cash), style = MaterialTheme.walletTypography.label)
            }
        }
    }
}
