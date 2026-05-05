package dev.samandar.walletapp.premium.premium_ui.components.totalBalance.toolTip

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.premium.premium_ui.theme.LocalPremiumColors
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.categories.getTranslatedName

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TopCategoryChip(
    categoryName: String,
    iconRes: Int?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    // Agar ma'lumot bo'lmasa, chipni ko'rsatmaymiz
    if (categoryName.isEmpty() || categoryName == "No Expenses" || iconRes == null) return

    val premiumTheme = LocalPremiumColors.current // Dark/Light holati uchun

    val translatedName = getTranslatedName(categoryName)


    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(CircleShape)
            .background(premiumTheme.onSurface.copy(0.03f))
            .border(
                width = 0.5.dp,
                accentColor.copy(alpha = 0.3f),
                shape = CircleShape
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .widthIn(max = 180.dp) // O'zbekcha matn biroz uzunroq bo'lishi mumkin
    ) {
        // 🎨 BAZADAGI REAL IKONKA
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = accentColor
        )

        Spacer(modifier = Modifier.width(8.dp))

        // 🏎️ MARQUEE COLUMN
        Column(
            modifier = Modifier.basicMarquee(
                iterations = Int.MAX_VALUE,
                spacing = MarqueeSpacing(40.dp),
                velocity = 35.dp
            )
        ) {
            Text(
                text = stringResource(id = Strings.weekly_insight),
                style = TextStyle(
                    fontSize = 6.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.5f),
                    letterSpacing = 1.2.sp
                ),
                maxLines = 1
            )

            // 💎 Eng optimal o'zbekcha gap formati
            Text(
                text = stringResource(id = Strings.mostly_spent_on, translatedName).uppercase(),
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    letterSpacing = 0.3.sp
                ),
                maxLines = 1
            )
        }
    }
}