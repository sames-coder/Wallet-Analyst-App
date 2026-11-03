package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType

internal val WalletCardShape = RoundedCornerShape(26.dp)

@Composable
internal fun WalletAccountCard(
    account: WalletAccountUi,
    expansionProgress: Float,
    isSelected: Boolean,
    stackDepth: Int,
    interactionEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember(account.id) { MutableInteractionSource() }
    val backgroundColor = remember(account.colorHex) { parseWalletColor(account.colorHex) }
    val textColor = walletTextColor(backgroundColor)
    val isCash = account.type == AccountType.CASH
    val elevationTarget = when {
        isSelected -> 14.dp
        stackDepth == 1 -> 6.dp
        else -> 3.dp
    }
    val elevation by animateDpAsState(
        targetValue = elevationTarget,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "wallet_card_elevation",
    )
    val dimTarget = if (isSelected) 0f else (0.06f + stackDepth * 0.035f)
    val dimAmount by animateFloatAsState(
        targetValue = dimTarget,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "wallet_card_depth_dim",
    )

    Box(
        modifier = modifier
            .walletPressScale(interactionSource)
            .shadow(
                elevation = elevation,
                shape = WalletCardShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.16f),
                spotColor = Color.Black.copy(alpha = 0.28f),
            )
            .clip(WalletCardShape)
            .background(walletCardBrush(backgroundColor, isCash))
            .border(
                width = 1.dp,
                color = textColor.copy(alpha = if (isSelected) 0.20f else 0.12f),
                shape = WalletCardShape,
            )
            .semantics { selected = isSelected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = interactionEnabled,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        if (dimAmount > 0.001f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAmount)),
            )
        }
        if (expansionProgress < 0.995f) {
            WalletCollapsedCardContent(
                account = account,
                alpha = (1f - expansionProgress).coerceIn(0f, 1f),
                textColor = textColor,
                modifier = Modifier.graphicsLayer {
                    alpha = (1f - expansionProgress * 1.25f).coerceIn(0f, 1f)
                    translationY = -8f * expansionProgress
                },
            )
        }
        if (expansionProgress > 0.005f) {
            WalletExpandedCardContent(
                account = account,
                textColor = textColor,
                expansionProgress = expansionProgress,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 18.dp)
                    .graphicsLayer {
                        alpha = ((expansionProgress - 0.08f) / 0.92f).coerceIn(0f, 1f)
                        translationY = 10f * (1f - expansionProgress)
                        scaleX = 0.985f + 0.015f * expansionProgress
                        scaleY = 0.985f + 0.015f * expansionProgress
                    },
            )
        }
    }
}
