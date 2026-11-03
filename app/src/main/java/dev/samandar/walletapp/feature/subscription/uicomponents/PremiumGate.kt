package dev.samandar.walletapp.feature.subscription.uicomponents


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Umumiy oltin rangli gradient
val PremiumGoldGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFD4A843), Color(0xFFE8C878))
)

@Composable
fun PremiumProBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(PremiumGoldGradient, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "PRO",
            color = Color(0xFF0A0A0F),
            style = MaterialTheme.walletTypography.label.copy(
                fontWeight = FontWeight.Black,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp
            )
        )
    }
}

@Composable
fun PremiumTrailingIcon(isLocked: Boolean) {
    if (isLocked) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = Color(0xFFD4A843).copy(alpha = 0.8f),
            modifier = Modifier.size(16.dp)
        )
    } else {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            modifier = Modifier.size(20.dp)
        )
    }
}