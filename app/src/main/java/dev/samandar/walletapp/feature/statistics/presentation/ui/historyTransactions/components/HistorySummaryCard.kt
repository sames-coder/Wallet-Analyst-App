package dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.components

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.expenseColor
import dev.samandar.walletapp.core.designsystem.theme.incomeColor
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.statistics.presentation.ui.historyTransactions.model.HistorySummary

/** Original wide summary composition, pinned above the scrolling timeline. */
@Composable
fun HistorySummaryCard(
    title: String,
    summary: HistorySummary,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val textColor = MaterialTheme.colorScheme.onTertiary
    val netChangeColor = when {
        summary.netChange.minorUnits > 0L -> incomeColor
        summary.netChange.minorUnits < 0L -> expenseColor
        else -> textColor
    }

    Surface(
        modifier = modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    ),
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(accentColor.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.balance_ic),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = accentColor,
                        )
                    }
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.walletTypography.title,
                        color = textColor,
                    )
                }
                AmountText(
                    amount = summary.netChange,
                    showFraction = false,
                    style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.Bold),
                    color = netChangeColor,
                    maxLines = 1,
                )
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = textColor.copy(alpha = 0.08f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SummaryAmount(
                    label = stringResource(Strings.tab_expense),
                    amount = summary.expense,
                    prefix = "−",
                    icon = R.drawable.up_right_expense,
                    amountColor = expenseColor,
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(textColor.copy(alpha = 0.08f)),
                )
                SummaryAmount(
                    label = stringResource(Strings.tab_income),
                    amount = summary.income,
                    prefix = "+",
                    icon = R.drawable.up_down_income,
                    amountColor = incomeColor,
                    alignEnd = true,
                )
            }

            if (!summary.isAccountScoped && summary.transferFee.minorUnits > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Strings.transfer_fee),
                        style = MaterialTheme.walletTypography.label,
                        color = textColor.copy(alpha = 0.65f),
                    )
                    AmountText(
                        amount = summary.transferFee,
                        showFraction = false,
                        prefix = "−",
                        style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
                        color = textColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryAmount(
    label: String,
    amount: MoneyAmount,
    prefix: String,
    icon: Int,
    amountColor: Color,
    alignEnd: Boolean = false,
) {
    val textColor = MaterialTheme.colorScheme.onTertiary
    Column(
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!alignEnd) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = amountColor,
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.walletTypography.label,
                color = textColor.copy(alpha = 0.65f),
            )
            if (alignEnd) {
                Spacer(Modifier.width(5.dp))
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = amountColor,
                )
            }
        }
        AmountText(
            amount = amount,
            showFraction = false,
            prefix = prefix,
            style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Bold),
            color = amountColor,
            maxLines = 1,
        )
    }
}
