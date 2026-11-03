package dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallMade
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.expenseColor
import dev.samandar.walletapp.core.designsystem.theme.incomeColor
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@Composable
internal fun StatisticsSummaryCards(
    income: Double,
    expense: Double,
    currency: String,
    isBalanceHidden: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StatisticsSummaryCard(
            modifier = Modifier.weight(1f),
            title = stringResource(Strings.total_income),
            amount = income,
            currency = currency,
            icon = Icons.Rounded.CallReceived,
            tint = incomeColor,
            isBalanceHidden = isBalanceHidden,
        )
        StatisticsSummaryCard(
            modifier = Modifier.weight(1f),
            title = stringResource(Strings.total_expense),
            amount = expense,
            currency = currency,
            icon = Icons.Rounded.CallMade,
            tint = expenseColor,
            isBalanceHidden = isBalanceHidden,
        )
    }
}

@Composable
private fun StatisticsSummaryCard(
    title: String,
    amount: Double,
    currency: String,
    icon: ImageVector,
    tint: Color,
    isBalanceHidden: Boolean,
    modifier: Modifier = Modifier,
) {
    val animatedAmount by animateFloatAsState(
        targetValue = amount.toFloat(),
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "statistics_summary_amount",
    )

    Surface(
        modifier = modifier.height(112.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    color = tint.copy(alpha = 0.14f),
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                            tint = tint,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (isBalanceHidden) {
                Text(
                    text = "••••••",
                    style = MaterialTheme.walletTypography.title,
                    color = MaterialTheme.colorScheme.onTertiary,
                )
            } else {
                AmountText(
                    amount = animatedAmount.toDouble(),
                    currencyCode = currency,
                    showFraction = false,
                    style = MaterialTheme.walletTypography.title,
                    color = MaterialTheme.colorScheme.onTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
