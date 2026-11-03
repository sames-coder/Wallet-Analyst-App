package dev.samandar.walletapp.feature.dashboard.presentation.overview.splitbill.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitBill
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun SplitBillSummaryCard(
    bills: List<SplitBill>,
    totalAmount: Double,
    accentColor: Color,
) {
    val totalBills = bills.size
    val completedBills = bills.count { bill ->
        bill.participants.isNotEmpty() && bill.items.isNotEmpty() &&
            bill.items.all { item -> item.assignments.isNotEmpty() }
    }
    val progress = if (totalBills == 0) 0f else completedBills.toFloat() / totalBills
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420),
        label = "split_bill_overview_progress",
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
                        text = stringResource(R.string.split_bill_dashboard_summary_title),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.size(3.dp))
                    Text(
                        text = stringResource(
                            R.string.split_bill_dashboard_amount,
                            formatSplitBillMoney(totalAmount),
                        ),
                        style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                SplitBillCountBadge(count = totalBills, color = accentColor)
            }

            Spacer(Modifier.size(14.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.size(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = stringResource(R.string.split_bill_dashboard_progress_label),
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.split_bill_dashboard_progress_value, completedBills, totalBills),
                    style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor,
                )
            }
        }
    }
}

@Composable
private fun SplitBillCountBadge(count: Int, color: Color) {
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
            text = stringResource(R.string.split_bill_dashboard_count, count),
            style = MaterialTheme.walletTypography.label.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}

@Composable
internal fun SplitBillSectionHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.split_bill_dashboard_section_title),
            style = MaterialTheme.walletTypography.title.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onTertiary,
        )
    }
}

@Composable
internal fun SplitBillCard(
    bill: SplitBill,
    onClick: () -> Unit,
    accentColor: Color,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(100),
        label = "split_bill_card_press",
    )
    val dateText = remember(bill.date) {
        runCatching {
            SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(bill.date))
        }.getOrDefault("")
    }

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
                SplitBillIcon(accentColor)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bill.title.ifBlank {
                            stringResource(R.string.split_bill_dashboard_untitled)
                        },
                        style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(
                            R.string.split_bill_dashboard_bill_meta,
                            dateText,
                            bill.participants.size,
                        ),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.80f),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatSplitBillMoney(bill.totalAmount),
                        style = MaterialTheme.walletTypography.body.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiary,
                    )
                    Text(
                        text = stringResource(R.string.split_bill_dashboard_currency),
                        style = MaterialTheme.walletTypography.label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (bill.participants.isNotEmpty()) {
                Spacer(Modifier.size(10.dp))
                ParticipantAvatars(
                    names = bill.participants.map { it.name },
                    accentColor = accentColor,
                )
            }
        }
    }
}

@Composable
private fun SplitBillIcon(accentColor: Color) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_splitbill),
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ParticipantAvatars(
    names: List<String>,
    accentColor: Color,
) {
    val visibleNames = names.take(5)
    Row {
        visibleNames.forEachIndexed { index, name ->
            Box(
                modifier = Modifier
                    .padding(start = if (index == 0) 0.dp else 22.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = name.take(1).uppercase(),
                    style = MaterialTheme.walletTypography.label,
                    color = accentColor,
                )
            }
        }
        if (names.size > visibleNames.size) {
            Box(
                modifier = Modifier
                    .padding(start = 22.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+${names.size - visibleNames.size}",
                    style = MaterialTheme.walletTypography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

internal fun formatSplitBillMoney(value: Double): String {
    return value.toLong()
        .toString()
        .reversed()
        .chunked(3)
        .joinToString(" ")
        .reversed()
}
