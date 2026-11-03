package dev.samandar.walletapp.core.walletapp_about.presentation.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@Composable
fun WalletAboutTopicIcon(
    iconRes: Int,
    color: Color,
    size: Dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(color.copy(alpha = 0.08f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(size / 2),
        )
    }
}

@Composable
fun WalletAboutForwardIcon() {
    Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.32f),
        modifier = Modifier.size(18.dp),
    )
}

@Composable
fun WalletAboutGroupDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f),
    )
}

@Composable
fun walletAboutCompactDescriptionStyle(): TextStyle {
    return MaterialTheme.walletTypography.body.copy(lineHeight = 17.sp)
}
