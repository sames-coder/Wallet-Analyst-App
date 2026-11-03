package dev.samandar.walletapp.feature.transactions.domain.usecase.category


import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoriesByType @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(type: TransactionType): Flow<List<Category>> {
        return categoryRepository.getCategories(type)
    }
}