package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.inputSelector

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import androidx.compose.material3.ripple
import androidx.compose.ui.res.stringResource
import dev.samandar.walletapp.premium.billing.presentation.GoldPrimary
import dev.samandar.walletapp.premium.billing.uicomponents.PremiumProBadge
import dev.samandar.walletapp.premium.billing.uicomponents.PremiumTrailingIcon
import dev.samandar.walletapp.utils.Strings

@Composable
fun SmartInputActions(
    accentColor: Color,
    isPremium: Boolean,
    onQrScannerClick: () -> Unit,
    onOcrScannerClick: () -> Unit,
    onNavigateToPaywall: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- QR SCANNER (Active) ---
        SmartActionButton(
            icon = R.drawable.qr_code_icon,
            label = stringResource(Strings.scan_qr_code),
            accentColor = accentColor,
            isPremium = isPremium,
            onClick = {
                if (isPremium) {
                    onQrScannerClick()
                } else {
                    onNavigateToPaywall()
                }
            }
        )

        // --- OCR SCANNER (Coming Soon) ---
        /*SmartActionButton(
            icon = R.drawable.ic_receipt_long,
            label = stringResource(Strings.scan_receipt_ocr),
            accentColor = accentColor,
            onClick = onOcrScannerClick,
            isEnabled = false, // Bosib bo'lmaydi
            isComingSoon = true
        )*/
    }
}


@Composable
private fun SmartActionButton(
    icon: Int,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    isPremium: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val isLocked = !isPremium
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // 1. Scale animatsiyasi (Professional "bounce" effekti)
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "scale"
    )

    // 2. Asosiy Surface (Card o'rniga Surface tezroq ishlaydi)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            ),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Container
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            // Label & Badge
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.8f)
                    )
                )
            }
            if (!isPremium) {
                Icon(
                    painter = painterResource(id = R.drawable.premium_ic4),
                    contentDescription = "Premium Feature",
                    modifier = Modifier.size(24.dp),
                    tint = GoldPrimary
                )
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary.copy(0.4f)
                )
            }
        }
    }
}