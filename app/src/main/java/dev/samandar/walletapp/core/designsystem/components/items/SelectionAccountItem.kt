package dev.samandar.walletapp.core.designsystem.components.items

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography


/** Shared selectable row for Settings bottom sheets such as language, theme and number format. */
@Composable
fun SelectionAccountItem(
    title: String,
    amount: MoneyAmount,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Int,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.08f) else Color.Transparent,
        label = "settings_selection_background",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            accentColor.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.10f)
        },
        label = "settings_selection_border",
    )

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
                    .clip(RoundedCornerShape(6.dp)),
                tint = Color.Unspecified,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.walletTypography.title,
                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.8f),
                )
                AmountText(
                    amount = amount,
                    showFraction = false,
                    style = MaterialTheme.walletTypography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SettingsSelectionIndicator(
                selected = selected,
                accentColor = accentColor,
                enabled = enabled,
            )
        }
    }
}


@Composable
private fun SettingsSelectionIndicator(
    selected: Boolean,
    accentColor: Color,
    enabled: Boolean,
) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(if (selected) accentColor else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (selected) {
                    accentColor
                } else {
                    MaterialTheme.colorScheme.onTertiary.copy(alpha = if (enabled) 0.16f else 0.08f)
                },
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = Color.White,
            )
        }
    }
}