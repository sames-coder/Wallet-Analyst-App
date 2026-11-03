package dev.samandar.walletapp.feature.shoppinglist.data.mapper

import dev.samandar.walletapp.feature.shoppinglist.data.local.entity.ShoppingListEntity
import dev.samandar.walletapp.feature.shoppinglist.data.local.entity.ShoppingItemEntity
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingList
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem
import dev.samandar.walletapp.core.database.money.toColumns
import dev.samandar.walletapp.core.database.money.toMoneyAmount

fun ShoppingListEntity.toDomain(): ShoppingList {
    return ShoppingList(
        id = id,
        title = title,
        createdAt = createdAt
    )
}

fun ShoppingList.toEntity(): ShoppingListEntity {
    return ShoppingListEntity(
        id = id,
        title = title,
        createdAt = createdAt
    )
}

fun ShoppingItemEntity.toDomain(): ShoppingItem {
    return ShoppingItem(
        id = id,
        listId = listId,
        name = name,
        price = price.toMoneyAmount(),
        isChecked = isChecked
    )
}

fun ShoppingItem.toEntity(): ShoppingItemEntity {
    return ShoppingItemEntity(
        id = id,
        listId = listId,
        name = name,
        price = price.toColumns(),
        isChecked = isChecked
    )
}
