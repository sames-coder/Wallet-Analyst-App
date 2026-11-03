package dev.samandar.walletapp.feature.dashboard.presentation.overview.budgets.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.components.formatForDisplay
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.budgets.presentation.ui.BudgetCardState

@Composable
internal fun BudgetHealthCard(
    cardState: BudgetCardState,
    activeBudgetCount: Int,
    accentColor: Color,
) {
    val rawProgress = if (cardState.totalBudgetLimit.minorUnits > 0L) {
        cardState.totalSpentAmount.minorUnits.toFloat() / cardState.totalBudgetLimit.minorUnits.toFloat()
    } else {
        0f
    }
    val progress = rawProgress.coerceIn(0f, 1f)
    val remaining = (cardState.totalBudgetLimit - cardState.totalSpentAmount).coerceAtLeastZero()
    val isOverBudget = rawProgress > 1f
    val progressColor = if (isOverBudget) MaterialTheme.colorScheme.error else accentColor
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "budget_health_progress"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = accentColor.copy(alpha = 0.10f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.general_control),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(3.dp))
                    AmountText(
                        amount = remaining,
                        style = MaterialTheme.walletTypography.heading,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                }
                BudgetUsageBadge(
                    progress = rawProgress,
                    isOverBudget = isOverBudget,
                    color = progressColor
                )
            }

            Spacer(Modifier.height(14.dp))
            BudgetProgressTrack(
                progress = animatedProgress,
                progressColor = progressColor,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BudgetAmountPair(
                    spent = cardState.totalSpentAmount,
                    limit = cardState.totalBudgetLimit,
                )
                Text(
                    text = stringResource(
                        R.string.active_budgets_daily_limit,
                        activeBudgetCount,
                        cardState.totalDailyLimit.formatForDisplay(showFraction = false),
                    ),
                    style = MaterialTheme.walletTypography.label,
                    color = accentColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun BudgetAmountPair(
    spent: dev.samandar.walletapp.core.common.money.MoneyAmount,
    limit: dev.samandar.walletapp.core.common.money.MoneyAmount,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AmountText(
            amount = spent,
            style = MaterialTheme.walletTypography.body,
            color = MaterialTheme.colorScheme.onTertiary,
        )
        Text(
            text = " / ",
            style = MaterialTheme.walletTypography.body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AmountText(
            amount = limit,
            style = MaterialTheme.walletTypography.body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BudgetUsageBadge(
    progress: Float,
    isOverBudget: Boolean,
    color: Color,
) {
    val label = when {
        isOverBudget -> stringResource(R.string.budget_label_limit_exceeded)
        progress >= 0.85f -> stringResource(R.string.budget_label_warning)
        else -> stringResource(R.string.percentage_format, (progress * 100).toInt())
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}

@Composable
internal fun BudgetProgressTrack(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
    ) {
        val centerY = size.height / 2f
        drawLine(
            color = trackColor,
            start = Offset.Zero.copy(y = centerY),
            end = Offset(size.width, centerY),
            strokeWidth = size.height,
            cap = StrokeCap.Round
        )
        if (progress > 0f) {
            drawLine(
                color = progressColor,
                start = Offset.Zero.copy(y = centerY),
                end = Offset(size.width * progress.coerceIn(0f, 1f), centerY),
                strokeWidth = size.height,
                cap = StrokeCap.Round
            )
        }
    }
}
