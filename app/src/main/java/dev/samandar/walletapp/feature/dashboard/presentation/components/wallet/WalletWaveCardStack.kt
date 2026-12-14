package dev.samandar.walletapp.feature.dashboard.presentation.components.wallet

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import dev.samandar.walletapp.feature.accounts.data.local.entity.AccountType
import dev.samandar.walletapp.feature.dashboard.presentation.motion.DashboardMotion
import kotlinx.coroutines.flow.first

private val WalletCardHorizontalInset = 14.dp
private val WalletExpandedCardHeight = 174.dp
private const val WalletVisibleCardCount = 3

/**
 * Wallet accountlar uchun stack. Tanlov index bilan emas [WalletAccountUi.id] bilan saqlanadi;
 * shu sabab balans yoki valuta oqimi yangilanganda foydalanuvchi tanlagan account yo'qolmaydi.
 */
@Composable
fun WalletWaveCardStack(
    cards: List<WalletAccountUi>,
    totalBalance: MoneyAmount,
    accentColor: Color,
    isBalanceHidden: Boolean,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    onAddAccount: ((AccountType) -> Unit)? = null,
    onToggleBalanceVisibility: (() -> Unit)? = null,
    onSelectedAccountChange: ((String) -> Unit)? = null,
    onHeightChanged: ((Dp) -> Unit)? = null,
) {
    val palette = rememberWalletPalette(accentColor)
    val density = LocalDensity.current
    var selectedAccountId by rememberSaveable { mutableStateOf<String?>(null) }
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    if (cards.isEmpty()) {
        val emptyOrPlaceholderHeight = if (isLoading) WalletPlaceholderHeight else WalletEmptyHeight
        LaunchedEffect(emptyOrPlaceholderHeight) {
            onHeightChanged?.invoke(emptyOrPlaceholderHeight)
        }
        if (isLoading) {
            WalletLoadingState(palette = palette, modifier = modifier)
        } else {
            WalletEmptyState(
                palette = palette,
                modifier = modifier,
                accentColor = accentColor,
                onAddAccount = onAddAccount,
            )
        }
        return
    }

    val cardIds = remember(cards) { cards.map(WalletAccountUi::id) }
    var pendingAccountId by remember { mutableStateOf<String?>(null) }
    val latestSelectionCallback by rememberUpdatedState(onSelectedAccountChange)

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
    val expansion = animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = if (pendingAccountId == null) {
            DashboardMotion.walletExpansionSpec
        } else {
            DashboardMotion.walletSwitchSpec
        },
        label = "wallet_card_expansion",
    )
    val isAtRest by remember(expansion) { derivedStateOf { expansion.value == 0f } }

    LaunchedEffect(pendingAccountId, cardIds) {
        val nextId = pendingAccountId ?: return@LaunchedEffect
        snapshotFlow { expansion.value }.first { it == 0f }
        pendingAccountId = null
        if (nextId in cardIds) {
            selectedAccountId = nextId
            isExpanded = true
            latestSelectionCallback?.invoke(nextId)
        }
    }

    val visibleIndices = remember(cardIds, selectedIndex) {
        if (cards.size <= WalletVisibleCardCount) {
            cards.indices.reversed().toList()
        } else {
            // Opening another account rotates larger stacks so every account stays reachable.
            (1 until WalletVisibleCardCount).map { (selectedIndex + it) % cards.size } + selectedIndex
        }
    }
    val titleLineHeight = MaterialTheme.walletTypography.title.lineHeight
    val peekHeight = maxOf(WalletCardPeekHeight, with(density) { titleLineHeight.toDp() } + 20.dp)
    val extraHeight = peekHeight - WalletCardPeekHeight
    val collapsedCardHeight = WalletCollapsedCardHeight + extraHeight
    val expandedCardHeight = WalletExpandedCardHeight + extraHeight * 2
    val balancePanelHeight = WalletBalancePanelHeight + extraHeight
    val collapsedPanelTop = WalletTopInset + collapsedCardHeight +
            peekHeight * visibleIndices.lastIndex - WalletWaveHeight
    val expandedPanelTop = WalletTopInset + expandedCardHeight - WalletWaveHeight
    val selectedSlot = visibleIndices.indexOf(selectedIndex)
    val targetPanelTop = if (isExpanded) expandedPanelTop else collapsedPanelTop
    val targetWalletHeight = targetPanelTop + balancePanelHeight

    LaunchedEffect(targetWalletHeight) { onHeightChanged?.invoke(targetWalletHeight) }

    fun onAccountClick(account: WalletAccountUi) {
        if (pendingAccountId != null) return
        if (account.id == selectedCard.id) {
            isExpanded = !isExpanded
        } else if (isExpanded || expansion.value > 0f) {
            pendingAccountId = account.id
            isExpanded = false
        } else {
            selectedAccountId = account.id
            isExpanded = true
            latestSelectionCallback?.invoke(account.id)
        }
    }

    val waveShape = rememberWalletWaveShape()

    Layout(
        modifier = modifier
            .fillMaxWidth()
            .clip(WalletFrameShape)
            .background(palette.backingBrush),
        content = {
            visibleIndices.forEachIndexed { slot, index ->
                val account = cards[index]
                key(account.id) {
                    WalletAccountCard(
                        account = account,
                        expansionProgress = if (slot == selectedSlot) ({ expansion.value }) else ({ 0f }),
                        hasDetails = slot == selectedSlot,
                        isSelected = slot == selectedSlot && isExpanded,
                        isBalanceHidden = isBalanceHidden,
                        stackDepth = visibleIndices.lastIndex - slot,
                        interactionEnabled = pendingAccountId == null &&
                                (slot == selectedSlot || (!isExpanded && isAtRest)),
                        onClick = { onAccountClick(account) },
                    )
                }
            }
            WalletBalancePanel(
                balance = totalBalance,
                palette = palette,
                isBalanceHidden = isBalanceHidden,
                waveShape = waveShape,
                onToggleVisibility = onToggleBalanceVisibility,
            )
        },
    ) { measurables, constraints ->
        val progress = expansion.value.coerceIn(0f, 1f)
        val panelTop = lerp(collapsedPanelTop, expandedPanelTop, progress)
        val panelTopPx = panelTop.roundToPx()
        val panelHeightPx = balancePanelHeight.roundToPx()
        val inset = WalletCardHorizontalInset.roundToPx().coerceAtMost(constraints.maxWidth / 2)
        val cardWidth = constraints.maxWidth - inset * 2
        val panel =
            measurables.last().measure(Constraints.fixed(constraints.maxWidth, panelHeightPx))
        val collapsedConstraints = Constraints.fixed(cardWidth, collapsedCardHeight.roundToPx())
        val cardsToPlace = List(measurables.lastIndex) { slot ->
            val cardConstraints = if (slot == selectedSlot) {
                Constraints.fixed(
                    cardWidth,
                    lerp(collapsedCardHeight, expandedCardHeight, progress).roundToPx(),
                )
            } else {
                collapsedConstraints
            }
            measurables[slot].measure(cardConstraints)
        }
        val height =
            (panelTopPx + panelHeightPx).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(constraints.maxWidth, height) {
            cardsToPlace.forEachIndexed { slot, card ->
                val restingTop = WalletTopInset + peekHeight * slot
                val cardTop = when {
                    slot == selectedSlot -> lerp(restingTop, WalletTopInset, progress)
                    // Front cards slide inside the pocket as the selected card rises.
                    slot > selectedSlot -> lerp(
                        restingTop,
                        expandedPanelTop + WalletWaveHeight,
                        progress,
                    )

                    else -> restingTop
                }
                card.placeRelative(inset, cardTop.roundToPx())
            }
            panel.placeRelative(0, panelTopPx)
        }
    }
}