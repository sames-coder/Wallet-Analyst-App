package dev.samandar.walletapp.feature.dashboard.presentation.overview.shoppinglist.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.shoppinglist.presentation.model.ShoppingListWithStats

@Composable
internal fun ShoppingSummaryCard(
    totalLists: Int,
    totalItems: Int,
    totalBought: Int,
    totalAmount: MoneyAmount,
    accentColor: Color,
) {
    val rawProgress = if (totalItems > 0) totalBought.toFloat() / totalItems else 0f
    val progress = rawProgress.coerceIn(0f, 1f)
    val isComplete = totalItems > 0 && totalBought == totalItems

    // To'liq bajarilganda ham endi accentColor ishlatiladi
    val progressColor = accentColor

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "shopping_summary_progress",
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.10f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.shopping_dashboard_summary_title),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = stringResource(
                            R.string.shopping_dashboard_items_bought,
                            totalBought,
                            totalItems,
                        ),
                        style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ShoppingProgressBadge(
                    progress = progress,
                    isComplete = isComplete,
                    color = progressColor,
                )
            }

            Spacer(Modifier.height(14.dp))
            ShoppingProgressTrack(
                progress = animatedProgress,
                progressColor = progressColor,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AmountText(
                    amount = totalAmount,
                    showFraction = false,
                    showCurrency = true,
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.shopping_dashboard_lists_count, totalLists),
                    style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Medium),
                    color = accentColor,
                )
            }
        }
    }
}

@Composable
private fun ShoppingProgressBadge(
    progress: Float,
    isComplete: Boolean,
    color: Color,
) {
    val label = if (isComplete) {
        stringResource(R.string.shopping_dashboard_status_ready)
    } else {
        "${(progress * 100).toInt()}%"
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}

@Composable
internal fun ShoppingSectionHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.shopping_dashboard_section_title),
            style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onTertiary,
        )
    }
}

@Composable
internal fun ShoppingListCard(
    item: ShoppingListWithStats,
    onClick: () -> Unit,
    accentColor: Color,
) {
    val rawProgress = if (item.stats.totalItems > 0) {
        item.stats.boughtItems.toFloat() / item.stats.totalItems
    } else {
        0f
    }
    val progress = rawProgress.coerceIn(0f, 1f)
    val isComplete = item.stats.totalItems > 0 && item.stats.boughtItems == item.stats.totalItems

    // Hamisha accentColor ishlatiladi
    val stateColor = accentColor

    val stateLabel = if (isComplete) {
        stringResource(R.string.shopping_dashboard_status_completed)
    } else {
        stringResource(
            R.string.shopping_dashboard_items_bought,
            item.stats.boughtItems,
            item.stats.totalItems,
        )
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "shopping_list_progress",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(100),
        label = "shopping_list_press",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShoppingListIcon(isComplete = isComplete, tint = stateColor)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.list.title,
                        style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stateLabel,
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.80f),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    AmountText(
                        amount = item.stats.totalAmount,
                        showFraction = false,
                        showCurrency = true,
                        style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            ShoppingProgressTrack(
                progress = animatedProgress,
                progressColor = stateColor,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(7.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val remainingItems = item.stats.totalItems - item.stats.boughtItems
                Text(
                    text = if (isComplete) {
                        stringResource(R.string.shopping_dashboard_all_items_bought)
                    } else {
                        stringResource(
                            R.string.shopping_dashboard_items_remaining,
                            remainingItems,
                        )
                    },
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${(rawProgress * 100).toInt()}%",
                    style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
                    color = stateColor,
                )
            }
        }
    }
}

@Composable
private fun ShoppingListIcon(
    isComplete: Boolean,
    tint: Color,
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isComplete) Icons.Filled.Check else Icons.Filled.ShoppingCart,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
internal fun ShoppingProgressTrack(
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
    ) {
        val centerY = size.height / 2f
        drawLine(
            color = trackColor,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = size.height,
            cap = StrokeCap.Round,
        )
        if (progress > 0f) {
            drawLine(
                color = progressColor,
                start = Offset(0f, centerY),
                end = Offset(size.width * progress.coerceIn(0f, 1f), centerY),
                strokeWidth = size.height,
                cap = StrokeCap.Round,
            )
        }
    }
}