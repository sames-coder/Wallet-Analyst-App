package dev.samandar.walletapp.wallet.presentation.ui.home.totalBalanceCardPremium

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment as UiAlignment


private val WalletCornerRadius = 32.dp
private val WalletTopInset = 16.dp
private val CardHorizontalInset = 14.dp
private val CardCornerRadius = 26.dp

private val CardFullHeight = 100.dp
private val ExpandedCardHeight = 180.dp

private val BasePeekOffset = 48.dp

private val WaveHeight = 40.dp
private val BalanceContentHeight = 120.dp
private val TotalBalanceHeight = WaveHeight + BalanceContentHeight

private val WalletBackgroundColor = Color(0xFF050505)
private val BalancePanelColor = Color(0xFF090909)

private val DefaultAccountColor = Color(0xFF5969E8)


@Composable
fun WalletWaveCardStack(
    cards: List<AccountCardUi>,
    isBalanceHidden: Boolean,
    modifier: Modifier = Modifier,
    onCardTap: (() -> Unit)? = null,
    onToggleBalanceVisibility: (() -> Unit)? = null,
    onHeightChanged: ((Dp) -> Unit)? = null
) {
    if (cards.isEmpty()) return

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    var selectedIndex by remember(cards) { mutableIntStateOf(0) }
    var isExpanded by remember(cards) { mutableStateOf(false) }

    val expandProgress by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "expandProgress"
    )

    val totalCount = cards.size
    val dynamicPeekOffset = remember(totalCount) {
        when {
            totalCount <= 2 -> BasePeekOffset
            totalCount == 3 -> 38.dp
            else -> 32.dp
        }
    }

    val activeCardHeight = lerpDp(CardFullHeight, ExpandedCardHeight, expandProgress)

    val peekSlots = (totalCount - 1).coerceAtMost(3)
    val collapsedZoneHeight = WalletTopInset + CardFullHeight + (dynamicPeekOffset * peekSlots)
    val expandedZoneHeight = WalletTopInset + ExpandedCardHeight
    val cardsZoneHeight = lerpDp(collapsedZoneHeight, expandedZoneHeight, expandProgress)

    val panelTopY = cardsZoneHeight - WaveHeight
    val walletHeight = panelTopY + TotalBalanceHeight

    LaunchedEffect(walletHeight) {
        onHeightChanged?.invoke(walletHeight)
    }

    val waveHeightPx = with(density) { WaveHeight.toPx() }
    val waveShape = remember(waveHeightPx) { waveTopShape(waveHeightPx) }

    fun handleTap(index: Int) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (index == selectedIndex) {
            isExpanded = !isExpanded
        } else {
            selectedIndex = index
            isExpanded = true
        }
        onCardTap?.invoke()
    }

    val orderedIndices = remember(cards.size, selectedIndex) {
        val list = mutableListOf<Int>()
        for (i in cards.indices) {
            if (i != selectedIndex) list.add(i)
        }
        list.add(selectedIndex)
        list
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(walletHeight)
            .clip(RoundedCornerShape(WalletCornerRadius))
            .background(WalletBackgroundColor)
    ) {
        orderedIndices.forEachIndexed { renderOrder, cardIndex ->
            val card = cards[cardIndex]
            val isSelected = cardIndex == selectedIndex

            val stackPosition = if (isSelected) {
                peekSlots
            } else {
                val relativeIndex = (cardIndex - selectedIndex + totalCount) % totalCount
                (relativeIndex - 1).coerceIn(0, peekSlots - 1)
            }

            val collapsedOffset = WalletTopInset + (dynamicPeekOffset * stackPosition)
            val currentTopOffset = lerpDp(collapsedOffset, WalletTopInset, expandProgress)
            val currentHeight = if (isSelected) activeCardHeight else CardFullHeight

            val depthScale = if (isSelected) 1f else (1f - (peekSlots - stackPosition) * 0.02f)

            SelectedAccountCard(
                card = card,
                progress = if (isSelected) expandProgress else 0f,
                isBalanceHidden = isBalanceHidden,
                modifier = Modifier
                    .align(UiAlignment.TopCenter)
                    .offset(y = currentTopOffset)
                    .fillMaxWidth()
                    .padding(horizontal = CardHorizontalInset)
                    .height(currentHeight)
                    .graphicsLayer {
                        scaleX = lerp(depthScale, 1f, expandProgress)
                    }
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        handleTap(cardIndex)
                    }
            )
        }

        TotalBalanceCard(
            balance = cards.sumOf { it.balance },
            currencySymbol = cards[selectedIndex.coerceIn(0, cards.lastIndex)].currencySymbol,
            isBalanceHidden = isBalanceHidden,
            waveShape = waveShape,
            onToggleVisibility = onToggleBalanceVisibility,
            modifier = Modifier
                .align(UiAlignment.TopCenter)
                .offset(y = panelTopY)
                .fillMaxWidth()
                .height(TotalBalanceHeight)
        )
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + fraction * (stop - start)


@Composable
private fun SelectedAccountCard(
    card: AccountCardUi,
    progress: Float,
    isBalanceHidden: Boolean,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = remember(card.colorHex) { parseAccountColor(card.colorHex) }
    val textColor = textColorFor(backgroundColor)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(CardCornerRadius))
            .background(backgroundColor)
    ) {
        if (progress < 0.99f) {
            Text(
                text = card.name,
                style = TextStyle(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp,
                    color = textColor
                ),
                modifier = Modifier
                    .align(UiAlignment.TopEnd)
                    .graphicsLayer { alpha = 1f - progress }
                    .padding(horizontal = 22.dp, vertical = 16.dp)
            )
        }
        if (progress > 0.01f) {
            ExpandedCardContent(
                card = card,
                textColor = textColor,
                isBalanceHidden = isBalanceHidden,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = progress }
                    .padding(horizontal = 22.dp, vertical = 18.dp)
            )
        }
    }
}

@Composable
private fun ExpandedCardContent(
    card: AccountCardUi,
    textColor: Color,
    isBalanceHidden: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = UiAlignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(textColor.copy(alpha = 0.09f)),
                contentAlignment = UiAlignment.Center
            ) {
                // MUHIM O'ZGARISH: agar hisob uchun ikonka saqlangan bo'lsa
                // (account.iconResId), aynan o'shani ko'rsatamiz; aks holda
                // eski hisoblar uchun turga asoslangan zaxira ikonkaga
                // qaytamiz.
                if (card.iconRes != null) {
                    Icon(
                        painter = painterResource(id = card.iconRes),
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = accountIcon(card.accountType),
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = card.name,
                style = TextStyle(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp,
                    color = textColor
                ),
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Balance",
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = textColor.copy(alpha = 0.5f)
            )
        )
        Spacer(Modifier.height(3.dp))

        if (isBalanceHidden) {
            Text(
                text = "••••••••",
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor
                )
            )
        } else {
            Row(verticalAlignment = UiAlignment.Bottom) {
                Text(
                    text = card.currencySymbol,
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    ),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = formatMoney(card.balance),
                    style = TextStyle(
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor
                    )
                )
            }
        }
    }
}

@Composable
private fun TotalBalanceCard(
    balance: Double,
    currencySymbol: String,
    isBalanceHidden: Boolean,
    waveShape: Shape,
    onToggleVisibility: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .clip(waveShape)
            .background(BalancePanelColor)
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = WaveHeight + 14.dp,
                bottom = 16.dp
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = UiAlignment.CenterVertically
            ) {
                Text(
                    text = "Umumiy Balans",
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                )

                Icon(
                    imageVector = if (isBalanceHidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (isBalanceHidden) "Balansni ko'rsatish" else "Balansni yashirish",
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleVisibility?.invoke()
                        }
                )
            }

            Spacer(Modifier.height(6.dp))

            if (isBalanceHidden) {
                Text(
                    text = "••••••••",
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                )
            } else {
                Row(verticalAlignment = UiAlignment.Bottom) {
                    Text(
                        text = currencySymbol,
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = formatMoney(balance),
                        style = TextStyle(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}



private fun textColorFor(background: Color): Color =
    if (background.luminance() > 0.55f) Color(0xFF151515) else Color.White

private fun formatMoney(amount: Double): String =
    "%,.2f".format(java.util.Locale.US, amount)

private fun accountIcon(accountType: String) = when (accountType.lowercase()) {
    "card" -> Icons.Filled.CreditCard
    "bank" -> Icons.Filled.AccountBalance
    "cash" -> Icons.Filled.Wallet
    else -> Icons.Filled.Wallet
}

private fun parseAccountColor(colorHex: String?): Color {
    if (colorHex.isNullOrBlank()) return DefaultAccountColor
    return try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: IllegalArgumentException) {
        DefaultAccountColor
    }
}

private fun waveTopShape(waveHeightPx: Float): Shape = GenericShape { size, _ ->
    val width = size.width
    val boxHeight = size.height
    val wave = waveHeightPx.coerceAtMost(boxHeight)

    moveTo(0f, wave * 0.62f)
    cubicTo(
        width * 0.14f, wave * 0.18f,
        width * 0.24f, wave * 0.22f,
        width * 0.35f, wave * 0.02f
    )
    cubicTo(
        width * 0.47f, -wave * 0.42f,
        width * 0.62f, -wave * 0.05f,
        width * 0.73f, wave * 0.24f
    )
    cubicTo(
        width * 0.83f, wave * 0.48f,
        width * 0.90f, wave * 0.45f,
        width, wave * 0.62f
    )
    lineTo(width, boxHeight)
    lineTo(0f, boxHeight)
    close()
}