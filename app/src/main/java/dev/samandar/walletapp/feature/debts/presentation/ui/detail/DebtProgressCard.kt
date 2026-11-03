package dev.samandar.walletapp.feature.debts.presentation.ui.detail

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.incomeColor
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.feature.debts.domain.model.Debt
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.components.formatForDisplay

@Composable
fun DebtProgressCard(
    debt: Debt,
    accentColor: Color,
    totalConverted: dev.samandar.walletapp.core.common.money.MoneyAmount,
    remainingConverted: dev.samandar.walletapp.core.common.money.MoneyAmount,
    ) {
    val progress = if (debt.totalAmount.minorUnits > 0L)
        ((debt.totalAmount.minorUnits - debt.remainingAmount.minorUnits).toDouble() / debt.totalAmount.minorUnits).toFloat().coerceIn(0f, 1f)
    else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = accentColor.copy(alpha = 0.04f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        stringResource(R.string.remaining_amount).uppercase(),
                        style = MaterialTheme.walletTypography.label.copy(letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.6f)
                    )
                    AmountText(
                        amount = remainingConverted,
                        style = MaterialTheme.walletTypography.heading.copy(fontWeight = FontWeight.Black),
                        color = accentColor
                    )
                }

                // Progress Circle/Percentage
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier.size(54.dp),
                        color = accentColor.copy(0.1f),
                        strokeWidth = 6.dp,
                        strokeCap = StrokeCap.Round
                    )
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.size(54.dp),
                        color = accentColor,
                        strokeWidth = 6.dp,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        "${(progress * 100).toInt()}%",
                        style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Sub-info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                DetailMiniInfo(
                    stringResource(R.string.total_amount_label),
                    totalConverted.formatForDetail()
                )

                if (debt.isSettled) {
                    StatusBadge(stringResource(R.string.debt_status_settled), incomeColor)
                } else {
                    DetailMiniInfo(stringResource(Strings.detail_status_label), stringResource(Strings.status_pending), isStatus = true)
                }
            }
        }
    }
}

private fun dev.samandar.walletapp.core.common.money.MoneyAmount.formatForDetail(): String =
    formatForDisplay(showFraction = false)
