package dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping

import dev.samandar.walletapp.feature.shoppinglist.domain.repository.ShoppingRepository
import javax.inject.Inject

class GetItemsUseCase@Inject constructor(
    private val repository: ShoppingRepository
) {
    operator fun invoke(listId: String) = repository.getItemsByListId(listId)
}
