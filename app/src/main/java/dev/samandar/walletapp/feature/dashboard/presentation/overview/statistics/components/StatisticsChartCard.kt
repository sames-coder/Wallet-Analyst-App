package dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.ChartPointUi
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.model.StatisticsPeriod
import dev.samandar.walletapp.feature.dashboard.presentation.overview.statistics.chart.PremiumLineChart

@Composable
internal fun StatisticsChartCard(
    chartPoints: List<ChartPointUi>,
    periodLabel: String,
    selectedPeriod: StatisticsPeriod,
    currency: String,
    isBalanceHidden: Boolean,
    accentColor: Color,
    onPeriodSelected: (StatisticsPeriod) -> Unit,
) {
    var selectedIndex by remember(chartPoints) { mutableStateOf<Int?>(null) }
    val activeIndex = remember(chartPoints, selectedIndex) {
        chartPoints.indices.lastOrNull()?.let { selectedIndex?.coerceIn(0, it) ?: it } ?: 0
    }
    val activePoint = chartPoints.getOrNull(activeIndex)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Strings.general_analysis),
                        style = MaterialTheme.walletTypography.heading,
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                    Text(
                        text = periodLabel.ifEmpty { stringResource(Strings.balance_dynamics) },
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatisticsPeriodFilter(
                    selectedPeriod = selectedPeriod,
                    accentColor = accentColor,
                    onPeriodSelected = {
                        selectedIndex = null
                        onPeriodSelected(it)
                    },
                )
            }

            Spacer(Modifier.height(18.dp))

            if (activePoint != null) {
                Text(
                    text = activePoint.label,
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AnimatedContent(
                    targetState = activePoint.value,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 3 }) togetherWith
                            (fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 3 })
                    },
                    label = "statistics_chart_amount",
                ) { amount ->
                    if (isBalanceHidden) {
                        Text(
                            text = "••••••••",
                            style = MaterialTheme.walletTypography.display,
                            color = MaterialTheme.colorScheme.onTertiary,
                        )
                    } else {
                        AmountText(
                            amount = amount,
                            currencyCode = currency,
                            showFraction = false,
                            style = MaterialTheme.walletTypography.heading,
                            color = MaterialTheme.colorScheme.onTertiary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            PremiumLineChart(
                points = chartPoints,
                accentColor = accentColor,
                selectedIndex = activeIndex,
                currency = currency,
                isBalanceHidden = isBalanceHidden,
                onPointSelected = { selectedIndex = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(154.dp),
            )
        }
    }
}

@Composable
private fun StatisticsPeriodFilter(
    selectedPeriod: StatisticsPeriod,
    accentColor: Color,
    onPeriodSelected: (StatisticsPeriod) -> Unit,
) {
    val periods = StatisticsPeriod.entries
    val selectedIndex = periods.indexOf(selectedPeriod).coerceAtLeast(0)
    val containerShape = RoundedCornerShape(15.dp)
    val selectedTextColor = remember(accentColor) {
        if (accentColor.luminance() > 0.55f) Color(0xFF151515) else Color.White
    }

    BoxWithConstraints(
        modifier = Modifier
            .width(156.dp)
            .height(34.dp)
            .clip(containerShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.56f))
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f), containerShape)
            .padding(horizontal = 3.dp),
    ) {
        val itemWidth = maxWidth / periods.size
        val offset by animateDpAsState(
            targetValue = itemWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "statistics_period_indicator",
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = offset)
                .width(itemWidth)
                .height(26.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor),
        )
        Row(Modifier.fillMaxWidth()) {
            periods.forEachIndexed { index, period ->
                val selected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (selected) selectedTextColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(140, easing = FastOutSlowInEasing),
                    label = "statistics_period_text",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable(
                            interactionSource = remember(period) { MutableInteractionSource() },
                            indication = null,
                        ) { if (!selected) onPeriodSelected(period) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = when (period) {
                            StatisticsPeriod.Week -> stringResource(Strings.filter_week)
                            StatisticsPeriod.Month -> stringResource(Strings.filter_month)
                            StatisticsPeriod.Year -> stringResource(Strings.filter_year)
                        },
                        style = MaterialTheme.walletTypography.label,
                        fontSize = 10.sp,
                        color = textColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
