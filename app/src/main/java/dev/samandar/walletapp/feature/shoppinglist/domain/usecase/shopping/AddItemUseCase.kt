package dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping

import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem
import dev.samandar.walletapp.feature.shoppinglist.domain.repository.ShoppingRepository
import javax.inject.Inject

class AddItemUseCase @Inject constructor(
    private val repository: ShoppingRepository
) {
    suspend operator fun invoke(item: ShoppingItem) {
        repository.addItem(item)
    }
}
