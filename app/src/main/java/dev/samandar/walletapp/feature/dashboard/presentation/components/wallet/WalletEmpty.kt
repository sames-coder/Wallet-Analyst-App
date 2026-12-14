package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType

private val EmptyCardHeaderTop = 66.dp
private val EmptyHorizontalPadding = 20.dp
private val EmptyBottomPadding = 16.dp
private val EmptyIconBoxSize = 42.dp
private val EmptyIconSize = 22.dp
private val EmptyActionMinHeight = 48.dp
private val EmptyActionShape = RoundedCornerShape(14.dp)
private val EmptyIconBoxShape = RoundedCornerShape(14.dp)
private val SubtleWhite = Color.White.copy(alpha = 0.10f)

/**
 * Bo'sh hamyon holati. Loading bilan bir xil sirt va balandlikda chiziladi,
 * shuning uchun account qo'shilganda yoki yuklash tugaganda layout sakramaydi.
 */
@Composable
internal fun WalletEmptyState(
    palette: WalletPalette,
    accentColor: Color,
    onAddAccount: ((AccountType) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(WalletEmptyHeight)
            .clip(WalletFrameShape)
            .background(palette.backingBrush)
            .walletEmptyGlassSurface(palette = palette),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = EmptyHorizontalPadding,
                    top = EmptyBottomPadding,
                    end = EmptyHorizontalPadding,
                    bottom = EmptyBottomPadding,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            EmptyHeader()
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WalletEmptyAction(
                    labelRes = R.string.wallet_stack_add_card,
                    icon = Icons.Outlined.CreditCard,
                    containerColor = accentColor,
                    contentColor = walletTextColor(accentColor),
                    onClick = onAddAccount?.let { add -> { add(AccountType.CARD) } },
                )
                WalletEmptyAction(
                    labelRes = R.string.wallet_stack_add_cash,
                    icon = Icons.Outlined.Wallet,
                    containerColor = SubtleWhite,
                    contentColor = Color.White,
                    onClick = onAddAccount?.let { add -> { add(AccountType.CASH) } },
                )
            }
        }
    }
}

@Composable
private fun EmptyHeader() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(EmptyIconBoxSize)
                .background(SubtleWhite, EmptyIconBoxShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Wallet,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(EmptyIconSize),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = stringResource(R.string.wallet_stack_empty_title),
                style = MaterialTheme.walletTypography.title,
                color = Color.White,
            )
            Text(
                text = stringResource(R.string.wallet_stack_empty_description),
                style = MaterialTheme.walletTypography.body,
                color = Color.White.copy(alpha = 0.76f),
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun WalletEmptyAction(
    @StringRes labelRes: Int,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: (() -> Unit)?,
) {
    Button(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = EmptyActionMinHeight),
        shape = EmptyActionShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = Color.White.copy(alpha = 0.06f),
            disabledContentColor = Color.White.copy(alpha = 0.46f),
        ),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.walletTypography.label,
            )
        }
    }
}


private fun Modifier.walletEmptyGlassSurface(palette: WalletPalette): Modifier =
    drawWithCache {
        val outline = WalletFrameShape.createOutline(size, layoutDirection, this)

        val glassLayer = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.14f),
                palette.surfaceBrush.let { Color.White.copy(alpha = 0.06f) },
                Color.Black.copy(alpha = 0.14f),
            )
        )
        val topHighlight = Brush.radialGradient(
            colors = listOf(palette.glow.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(size.width * 0.2f, 0f),
            radius = size.width * 0.85f,
        )
        val diagonalSheen = Brush.linearGradient(
            0f to Color.Transparent,
            0.5f to Color.White.copy(alpha = 0.09f),
            1f to Color.Transparent,
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )
        val rimBrush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.36f),
            0.45f to Color.White.copy(alpha = 0.06f),
            1f to Color.Black.copy(alpha = 0.18f),
        )
        val rimStroke = Stroke(width = 1.dp.toPx())

        onDrawBehind {
            drawOutline(outline, brush = glassLayer)
            drawOutline(outline, brush = topHighlight)
            drawOutline(outline, brush = diagonalSheen)
            drawOutline(outline, brush = rimBrush, style = rimStroke)
        }
    }