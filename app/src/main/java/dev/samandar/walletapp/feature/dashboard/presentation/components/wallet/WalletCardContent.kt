package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType

@Composable
internal fun WalletCollapsedCardContent(
    account: WalletAccountUi,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = account.name,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, top = 11.dp, end = 20.dp),
        style = MaterialTheme.walletTypography.title,
        textAlign = TextAlign.End,
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun WalletExpandedCardContent(
    account: WalletAccountUi,
    textColor: Color,
    isBalanceHidden: Boolean,
    expansionProgress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    Column(modifier = modifier) {
        WalletExpandedHeader(
            account = account,
            textColor = textColor,
            modifier = Modifier.walletRevealFromBottom(
                progress = { walletRevealProgress(expansionProgress(), start = 0.28f, end = 0.83f) },
                distancePx = with(density) { 8.dp.toPx() },
            ),
        )
        Spacer(modifier = Modifier.height(22.dp))
        WalletSelectedAccountBalance(
            balance = account.balance,
            isBalanceHidden = isBalanceHidden,
            textColor = textColor,
            modifier = Modifier.walletRevealFromBottom(
                progress = { walletRevealProgress(expansionProgress(), start = 0.51f, end = 1f) },
                distancePx = with(density) { 10.dp.toPx() },
            ),
        )
    }
}

@Composable
private fun WalletSelectedAccountBalance(
    balance: MoneyAmount,
    isBalanceHidden: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.wallet_stack_balance_label),
            style = MaterialTheme.walletTypography.label,
            color = textColor.copy(alpha = 0.66f),
        )
        Spacer(modifier = Modifier.height(2.dp))
        if (isBalanceHidden) {
            Text(
                text = "••••••••",
                style = MaterialTheme.walletTypography.heading,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            AmountText(
                amount = balance,
                showFraction = true,
                showCurrency = true,
                style = MaterialTheme.walletTypography.heading,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WalletExpandedHeader(
    account: WalletAccountUi,
    textColor: Color,
    modifier: Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (account.isCard) {
            WalletBrand(
                name = account.bankName ?: stringResource(R.string.wallet_stack_bank_label),
                logoRes = account.bankLogoRes,
                fallbackIcon = Icons.Filled.AccountBalance,
                textColor = textColor,
                modifier = Modifier.weight(1f),
            )
        } else {
            WalletAccountIcon(account = account, tint = textColor)
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = account.name,
                style = MaterialTheme.walletTypography.title,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (account.isCard) {
                WalletMaskedCardNumber(
                    number = account.maskedCardNumber,
                    networkLogoRes = account.paymentNetworkLogoRes,
                    textColor = textColor,
                    compact = true,
                )
            } else {
                Text(
                    text = stringResource(R.string.wallet_stack_cash_label),
                    style = MaterialTheme.walletTypography.label,
                    color = textColor.copy(alpha = 0.64f),
                )
            }
        }
    }
}

@Composable
internal fun WalletMaskedCardNumber(
    number: String?,
    networkLogoRes: Int?,
    textColor: Color,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (networkLogoRes != null) {
            Icon(
                painter = painterResource(networkLogoRes),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(if (compact) 15.dp else 18.dp)
                    .clip(RoundedCornerShape(if (compact) 4.dp else 7.dp)),
            )
        }
        Text(
            text = number ?: "•••• ••••",
            style = MaterialTheme.walletTypography.label,
            color = textColor.copy(alpha = 0.76f),
        )
    }
}

@Composable
internal fun WalletBrand(
    name: String,
    logoRes: Int?,
    fallbackIcon: ImageVector,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (logoRes == null) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(21.dp),
            )
        } else {
            Icon(
                painter = painterResource(logoRes),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(27.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
        }
        Text(
            text = name,
            style = MaterialTheme.walletTypography.title,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun WalletAccountIcon(
    account: WalletAccountUi,
    tint: Color,
) {
    val isCash = account.type == AccountType.CASH
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(if (isCash) CircleShape else RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.11f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(account.iconResId),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}
