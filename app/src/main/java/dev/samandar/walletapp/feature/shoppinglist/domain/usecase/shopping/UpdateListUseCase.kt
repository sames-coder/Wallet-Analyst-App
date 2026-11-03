package dev.samandar.walletapp.feature.shoppinglist.domain.usecase.shopping

import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingList
import dev.samandar.walletapp.feature.shoppinglist.domain.repository.ShoppingRepository
import javax.inject.Inject

class UpdateListUseCase@Inject constructor(
    private val repository: ShoppingRepository
) {
    suspend operator fun invoke(list: ShoppingList) {
        repository.updateList(list)
    }
}
