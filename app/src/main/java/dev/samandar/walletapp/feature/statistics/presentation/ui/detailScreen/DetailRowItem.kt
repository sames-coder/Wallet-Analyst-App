package dev.samandar.walletapp.feature.statistics.presentation.ui.detailScreen

import dev.samandar.walletapp.core.designsystem.theme.walletTypography

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DetailRowItem(
    label: String,
    value: String,
    textColor: Color = Color.DarkGray,
    showArrow: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.walletTypography.body.copy(
                color = MaterialTheme.colorScheme.onTertiary.copy(0.6f),
                fontWeight = FontWeight.Normal
            ),
            fontSize = 13.sp
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ){
                onClick()
            }
        ) {
            Text(
                text = value,
                style = MaterialTheme.walletTypography.body.copy(
                    fontWeight = FontWeight.Medium,
                    color = if (showArrow) MaterialTheme.colorScheme.onTertiary.copy(0.9f) else textColor
                ),
                fontSize = 13.sp
            )
            if (showArrow) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary.copy(0.6f),
                    modifier = Modifier
                        .size(20.dp)
                        .padding(start = 4.dp)
                )
            }
        }
    }
}