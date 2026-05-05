package dev.samandar.walletapp.premium.premium_ui.components.totalBalance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import dev.samandar.walletapp.wallet.presentation.utils.FormatAmount
import kotlin.math.abs


// FormatAmount.kt faylida
fun FormatAmount(amount: Double): String { // @Composable olib tashlandi
    return String.format("%.2f", amount) // yoki sizning formatting mantiqingiz
}


@Composable
fun AnimatedBalanceText(
    amount: Double,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    // 1. BU YERDA @Composable KONTEKSTI BOR. Shuning uchun remember ishlaydi.
    val amountString = FormatAmount(amount)


    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Raqamlar animatsiyasi
        amountString.forEachIndexed { index, char ->
            if (char.isDigit()) {
                DigitAnimatedContent(
                    targetDigit = char,
                    style = style,
                    index = index
                )
            } else {
                Text(text = char.toString(), style = style)
            }
        }
    }
}


@Composable
private fun DigitAnimatedContent(
    targetDigit: Char,
    style: TextStyle,
    index: Int
) {
    AnimatedContent(
        targetState = targetDigit,
        transitionSpec = {
            // Premium effekt uchun vaqt va kechikish
            val duration = 450
            val delay = index * 35

            if (targetState > initialState) {
                (slideInVertically(animationSpec = tween(duration, delay)) { it } +
                        fadeIn(animationSpec = tween(duration, delay))) togetherWith
                        (slideOutVertically(animationSpec = tween(duration, delay)) { -it } +
                                fadeOut(animationSpec = tween(duration, delay)))
            } else {
                (slideInVertically(animationSpec = tween(duration, delay)) { -it } +
                        fadeIn(animationSpec = tween(duration, delay))) togetherWith
                        (slideOutVertically(animationSpec = tween(duration, delay)) { it } +
                                fadeOut(animationSpec = tween(duration, delay)))
            }.using(SizeTransform(clip = false))
        },
        label = "DigitAnim"
    ) { digit ->
        Text(
            text = digit.toString(),
            style = style,
            softWrap = false,
            maxLines = 1
        )
    }
}
