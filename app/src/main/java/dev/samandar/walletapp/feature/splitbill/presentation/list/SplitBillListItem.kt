package dev.samandar.walletapp.feature.splitbill.presentation.list

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.components.topbar.topbars.topbarScreen.PremiumButton
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.splitbill.domain.model.SplitBill
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun SplitBillListItem(
    bill: SplitBill,
    accentColor: Color,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val elevation by animateDpAsState(
        targetValue = if (pressed) 1.dp else 3.dp,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "split_bill_list_item_elevation",
    )
    val date = remember(bill.date) { DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(bill.date)) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        shadowElevation = elevation,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = CircleShape, color = accentColor.copy(alpha = 0.1f)) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Icon(painter = painterResource(R.drawable.ic_splitbill),
                        null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = bill.title.ifBlank { "Split bill" },
                    style = MaterialTheme.walletTypography.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onTertiary,
                )
                Text(
                    text = "$date · ${bill.participants.size} people",
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.56f),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                PremiumButton(
                    onClick = onDelete,
                    icon = R.drawable.ic_delete,
                    color = Color.Red,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = formatSplitBillAmount(bill.totalAmount, bill.currency),
                    style = MaterialTheme.walletTypography.label,
                    color = accentColor,
                )
            }
        }
    }
}

private fun formatSplitBillAmount(amount: Double, currency: String): String {
    val safeAmount = amount.takeIf(Double::isFinite) ?: 0.0
    return "${NumberFormat.getNumberInstance(Locale.getDefault()).apply { maximumFractionDigits = 0 }.format(safeAmount)} $currency"
}
