package dev.samandar.walletapp.feature.shoppinglist.domain.model

import dev.samandar.walletapp.core.common.money.MoneyAmount

data class ShoppingList(
    val id: String,
    val title: String,
    val createdAt: Long
)

data class ShoppingItem(
    val id: String,
    val listId: String,
    val name: String,
    val price: MoneyAmount,
    val isChecked: Boolean
)
