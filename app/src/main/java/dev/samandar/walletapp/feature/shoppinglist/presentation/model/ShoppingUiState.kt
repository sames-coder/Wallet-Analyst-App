package dev.samandar.walletapp.feature.shoppinglist.presentation.model

import dev.samandar.walletapp.core.common.money.MoneyAmount
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingList

data class ShoppingListStats(
    val totalItems: Int = 0,
    val totalAmount: MoneyAmount = MoneyAmount.zero("UZS"),
    val boughtItems: Int = 0,
)

data class ShoppingListWithStats(
    val list: ShoppingList,
    val stats: ShoppingListStats,
    val items: List<ShoppingItem>,
)

data class ShoppingUiState(
    val items: List<ShoppingItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentCurrency: String = "UZS",
)

/** State consumed by the dashboard overview without detail-screen fields. */
data class ShoppingOverviewState(
    val isLoading: Boolean = true,
    val listsWithStats: List<ShoppingListWithStats> = emptyList(),
    val currentCurrency: String = "UZS",
    val error: String? = null,
)
