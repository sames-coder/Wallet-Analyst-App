package dev.samandar.walletapp.premium.premium_ui.components.account

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.wallet.domain.model.account.Account
import dev.samandar.walletapp.wallet.presentation.ui.account.accountScreen.getCurrencySymbol
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.categories.getTranslatedName
import dev.samandar.walletapp.wallet.presentation.utils.FormatAmountAccount


@Composable
fun PremiumAccountItem(
    account: Account,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    accentColor: Color
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow),
        label = "Scale"
    )
    val premiumTheme = LocalPremiumColors.current


    val hexColor = remember(account.colorHex) {
        try { Color(android.graphics.Color.parseColor(account.colorHex ?: "#AAAAAA")) }
        catch (e: Exception) { Color.Gray }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp)) // Biroz yumshoqroq
            .background(premiumTheme.onSurface.copy(0.03f))
            .border(0.5.dp,accentColor.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .clickable(interactionSource = interactionSource, indication = null) { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), // Padding biroz kengaytirildi
            verticalAlignment = Alignment.CenterVertically
        ) {
            // --- ICON WITH DYNAMIC NEON GLOW ---
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .blur(10.dp)
                        .background(hexColor.copy(0.1f), RoundedCornerShape(10.dp))
                )
                Icon(
                    painter = painterResource(id = account.iconResId ?: R.drawable.cash_icon2),
                    contentDescription = null,
                    tint = hexColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.width(6.dp))

            // --- INFO COLUMN ---
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = getTranslatedName(account.name).toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.5f), // Nomi xiraroq, summa dominant
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = 0.5.sp,
                    lineHeight = 10.sp
                )

                Spacer(Modifier.height(2.dp))

                // SUMMA: Agar sig'masa yonga harakatlanadi (Basic Marquee)
                Text(
                    text = "${FormatAmountAccount(account.amountCurrencyKonverter)} ${getCurrencySymbol(account.currencyCode)}",
                    fontSize = 13.sp, // Kattaroq va o'qishga qulay
                    fontWeight = FontWeight.Black,
                    color = if (account.balance < 0) Color(0xFFFF5252) else MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    letterSpacing = (-0.5).sp,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(
                        iterations = Int.MAX_VALUE,
                        repeatDelayMillis = 2000
                    )
                )
            }
        }
    }
}