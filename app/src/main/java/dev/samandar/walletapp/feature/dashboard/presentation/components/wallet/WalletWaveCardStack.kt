package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import kotlinx.coroutines.delay

private val WalletTopInset = 14.dp
private val WalletCardHorizontalInset = 14.dp
private val WalletCollapsedCardHeight = 112.dp
private val WalletExpandedCardHeight = 174.dp
private val WalletWaveHeight = 44.dp
private val WalletBalancePanelHeight = 166.dp
private val WalletBasePeekOffset = 42.dp

/**
 * Wallet accountlar uchun stack. Tanlov index bilan emas [WalletAccountUi.id] bilan saqlanadi;
 * shu sabab balans yoki valuta oqimi yangilanganda foydalanuvchi tanlagan account yo'qolmaydi.
 */
@Composable
fun WalletWaveCardStack(
    cards: List<WalletAccountUi>,
    totalBalance: dev.samandar.walletapp.core.common.money.MoneyAmount,
    accentColor: Color,
    isBalanceHidden: Boolean,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    onAddAccount: ((AccountType) -> Unit)? = null,
    onToggleBalanceVisibility: (() -> Unit)? = null,
    onSelectedAccountChange: ((String) -> Unit)? = null,
    onHeightChanged: ((Dp) -> Unit)? = null,
) {
    if (isLoading) {
        LaunchedEffect(Unit) { onHeightChanged?.invoke(WalletEmptyHeight) }
        WalletLoadingState(modifier)
        return
    }
    if (cards.isEmpty()) {
        LaunchedEffect(Unit) { onHeightChanged?.invoke(WalletEmptyHeight) }
        WalletEmptyState(
            modifier = modifier,
            accentColor = accentColor,
            onAddAccount = onAddAccount,
        )
        return
    }

    val density = LocalDensity.current
    val cardIds = remember(cards) { cards.map(WalletAccountUi::id) }
    var selectedAccountId by rememberSaveable { mutableStateOf<String?>(null) }
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var pendingAccountId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(cardIds) {
        if (selectedAccountId !in cardIds) {
            selectedAccountId = cards.first().id
            isExpanded = false
        }
    }

    val selectedIndex = cards.indexOfFirst { it.id == selectedAccountId }
        .takeIf { it >= 0 }
        ?: 0
    val selectedCard = cards[selectedIndex]
    val isSwitchingCard = pendingAccountId != null
    val expandProgress by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = if (isSwitchingCard) {
            tween(WalletCardSwitchCollapseDurationMs, easing = FastOutSlowInEasing)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        },
        label = "wallet_expand_progress",
    )

    LaunchedEffect(pendingAccountId) {
        val nextId = pendingAccountId ?: return@LaunchedEffect
        delay(WalletCardSwitchCollapseDurationMs.toLong())
        if (cards.any { it.id == nextId }) {
            selectedAccountId = nextId
            isExpanded = true
            onSelectedAccountChange?.invoke(nextId)
        }
        pendingAccountId = null
    }

    val totalCount = cards.size
    // Bir vaqtning o'zida faqat tanlangan karta va uning ortidagi ikkita karta chiziladi.
    // Bu katta account ro'yxatida ham wallet ko'rinishini sokin va ixcham saqlaydi.
    val visibleBackCardCount = (totalCount - 1).coerceAtMost(2)
    val peekOffset = when {
        totalCount <= 2 -> WalletBasePeekOffset
        totalCount == 3 -> 36.dp
        else -> 32.dp
    }
    val activeCardHeight = lerpDp(WalletCollapsedCardHeight, WalletExpandedCardHeight, expandProgress)
    val collapsedCardsHeight = WalletTopInset + WalletCollapsedCardHeight + peekOffset * visibleBackCardCount
    val expandedCardsHeight = WalletTopInset + WalletExpandedCardHeight
    val cardsHeight = lerpDp(collapsedCardsHeight, expandedCardsHeight, expandProgress)
    val panelTop = cardsHeight - WalletWaveHeight
    val walletHeight = panelTop + WalletBalancePanelHeight
    // Parent sheet only receives stable endpoints, so expansion does not recompose Dashboard every frame.
    val targetWalletHeight = if (isExpanded) {
        expandedCardsHeight - WalletWaveHeight + WalletBalancePanelHeight
    } else {
        collapsedCardsHeight - WalletWaveHeight + WalletBalancePanelHeight
    }

    LaunchedEffect(targetWalletHeight) { onHeightChanged?.invoke(targetWalletHeight) }

    fun onAccountClick(account: WalletAccountUi) {
        if (pendingAccountId != null) return
        if (account.id == selectedCard.id) {
            isExpanded = !isExpanded
        } else if (isExpanded) {
            pendingAccountId = account.id
            isExpanded = false
        } else {
            selectedAccountId = account.id
            isExpanded = true
            onSelectedAccountChange?.invoke(account.id)
        }
    }

    val orderedIndices = remember(totalCount, selectedIndex, visibleBackCardCount) {
        buildList {
            // Yuqoridagi karta avval, pastdagi karta keyin chiziladi. Shunda pastdagi
            // karta yuqoridagini tabiiy qoplaydi va 1/2/3 ta accountning barchasi ko'rinadi.
            for (offset in 1..visibleBackCardCount) {
                add((selectedIndex + offset) % totalCount)
            }
            add(selectedIndex)
        }
    }
    val waveShape = remember(density, walletHeight) {
        walletWaveShape(with(density) { WalletWaveHeight.toPx() })
    }
    val selectedAccent = remember(selectedCard.colorHex) { parseWalletColor(selectedCard.colorHex) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(walletHeight)
            // Background radius must clip the whole wallet surface, not only the balance panel.
            // Otherwise the black parent Box remains visually rectangular behind the panel.
            .clip(RoundedCornerShape(WalletCornerRadius))
            .background(WalletSurfaceColor),
    ) {
        orderedIndices.forEach { index ->
            val account = cards[index]
            val isSelected = index == selectedIndex
            val relativeIndex = (index - selectedIndex + totalCount) % totalCount
            val depth = if (isSelected) 0 else relativeIndex.coerceIn(1, visibleBackCardCount)
            val collapsedOffset = WalletTopInset + peekOffset * (
                if (isSelected) visibleBackCardCount else depth - 1
            )
            val cardTop = lerpDp(collapsedOffset, WalletTopInset, if (isSelected) expandProgress else 0f)
            val cardHeight = if (isSelected) activeCardHeight else WalletCollapsedCardHeight

            WalletAccountCard(
                account = account,
                expansionProgress = if (isSelected) expandProgress else 0f,
                isSelected = isSelected,
                stackDepth = depth,
                interactionEnabled = !isSwitchingCard,
                onClick = { onAccountClick(account) },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = cardTop)
                    .fillMaxWidth()
                    .padding(horizontal = WalletCardHorizontalInset)
                    // Har bir karta bir xil o'lchamda qoladi. Depth faqat vertikal
                    // joylashuv bilan beriladi, scale esa o'rtadagi kartani ichkariga
                    // kirib qolgandek ko'rsatib yuborardi.
                    .height(cardHeight),
            )
        }

        WalletBalancePanel(
            balance = totalBalance,
            accentColor = selectedAccent.takeIf { cards.size > 1 } ?: accentColor,
            isBalanceHidden = isBalanceHidden,
            // The panel keeps its wave; the parent above supplies the outer 32.dp corners.
            waveShape = waveShape,
            onToggleVisibility = onToggleBalanceVisibility,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = panelTop)
                .fillMaxWidth()
                .height(WalletBalancePanelHeight),
        )
    }
}

private fun walletWaveShape(waveHeightPx: Float): Shape = GenericShape { size, _ ->
    val wave = waveHeightPx.coerceAtMost(size.height)
    moveTo(0f, wave * 0.62f)
    cubicTo(size.width * 0.14f, wave * 0.18f, size.width * 0.24f, wave * 0.22f, size.width * 0.35f, wave * 0.02f)
    cubicTo(size.width * 0.47f, -wave * 0.42f, size.width * 0.62f, -wave * 0.05f, size.width * 0.73f, wave * 0.24f)
    cubicTo(size.width * 0.83f, wave * 0.48f, size.width * 0.90f, wave * 0.45f, size.width, wave * 0.62f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}
