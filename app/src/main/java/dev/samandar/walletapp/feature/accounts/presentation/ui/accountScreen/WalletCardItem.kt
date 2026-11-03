package dev.samandar.walletapp.feature.accounts.presentation.ui.accountScreen

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.expenseColor
import dev.samandar.walletapp.feature.accounts.domain.model.Account
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.getTranslatedName
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper.getSafeIconId
import dev.samandar.walletapp.core.designsystem.components.AmountText
import androidx.core.graphics.toColorInt


private fun parseColor(colorHex: String?): Color {
    return try {
        if (colorHex.isNullOrBlank() || !colorHex.startsWith("#")) {
            Color(0xFF8D6E63)
        } else {
            Color(colorHex.toColorInt())
        }
    } catch (e: IllegalArgumentException) {
        Color(0xFF8D6E63)
    }
}



@Composable
fun WalletCardItem(
    account: Account,
    onClick: (Account) -> Unit,
) {
    val context = LocalContext.current
    val accountName = getTranslatedName(account.name)
    val baseColor = parseColor(account.colorHex)

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    val safeIconId = remember(account.iconResId) {
        val id = account.iconResId ?: 0
        if (id > 0) getSafeIconId(context, id) else R.drawable.ic_card
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                        onClick(account)
                    }
                )
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onPrimaryContainer),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = safeIconId),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    tint = if(account is Account.Card) Color.Unspecified else baseColor
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = accountName.toString(),
                    style = MaterialTheme.walletTypography.title.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // FAQAT KARTA BO'LSA VA RAQAMI BO'LSA KO'RSATAMIZ
                if (account is Account.Card && !account.cardNumber.isNullOrBlank()) {
                    val number = account.cardNumber.replace(" ", "")
                    val maskedNumber = if (number.length >= 8) {
                        "${number.take(4)} **** ${number.takeLast(4)}"
                    } else {
                        account.cardNumber
                    }

                    Text(
                        text = maskedNumber,
                        style = MaterialTheme.walletTypography.body.copy(
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                AmountText(
                    amount = account.accountBalance,
                    showFraction = false,
                    style = MaterialTheme.walletTypography.title.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (account.amountCurrencyKonverter < 0) expenseColor else MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    ),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}


fun getCurrencySymbol(code: String): String {
    return when (code) {
        "UZS" -> "so'm"
        "RUB" -> "₽"
        "USD" -> "$"
        "EUR" -> "€"
        else -> code
    }
}
