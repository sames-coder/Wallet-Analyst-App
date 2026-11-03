package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.components.AmountText
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

internal val WalletPanelColor = Color(0xFF090909)

@Composable
internal fun WalletBalancePanel(
    balance: MoneyAmount,
    accentColor: Color,
    isBalanceHidden: Boolean,
    waveShape: Shape,
    onToggleVisibility: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val reflectionEndY = with(LocalDensity.current) { 88.dp.toPx() }
    Box(
        modifier = modifier
            .clip(waveShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF111111), WalletPanelColor, Color(0xFF030303)),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.12f),
                        Color.White.copy(alpha = 0.04f),
                        Color.Transparent,
                    ),
                ),
                shape = waveShape,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.06f), Color.Transparent),
                        endY = reflectionEndY,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 20.dp, top = 54.dp, bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Strings.total_balance),
                    style = MaterialTheme.walletTypography.body,
                    color = Color.White.copy(alpha = 0.58f),
                )
                WalletVisibilityButton(
                    isBalanceHidden = isBalanceHidden,
                    onClick = onToggleVisibility,
                )
            }
            Spacer(Modifier.height(6.dp))
            WalletTotalAmount(balance = balance, isBalanceHidden = isBalanceHidden)
        }
    }
}

@Composable
private fun WalletTotalAmount(
    balance: MoneyAmount,
    isBalanceHidden: Boolean,
) {
    AnimatedContent(
        targetState = isBalanceHidden,
        transitionSpec = {
            (fadeIn(tween(150, delayMillis = 20)) +
                slideInVertically(tween(180, easing = FastOutSlowInEasing)) { it / 4 }) togetherWith
                (fadeOut(tween(90)) + slideOutVertically(tween(110)) { -it / 5 })
        },
        label = "wallet_total_visibility",
    ) { hidden ->
        if (hidden) {
            Text(
                text = "••••••••",
                style = MaterialTheme.walletTypography.display,
                color = Color.White,
            )
        } else {
            AmountText(
                amount = balance,
                showFraction = true,
                showCurrency = true,
                style = MaterialTheme.walletTypography.display,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WalletVisibilityButton(
    isBalanceHidden: Boolean,
    onClick: (() -> Unit)?,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(44.dp)
            .walletPressScale(interactionSource, pressedScale = 0.92f)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.07f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = onClick != null,
                role = Role.Button,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick?.invoke()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isBalanceHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            contentDescription = if (isBalanceHidden) {
                stringResource(R.string.wallet_stack_show_balance)
            } else {
                stringResource(R.string.wallet_stack_hide_balance)
            },
            tint = Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(22.dp),
        )
    }
}
