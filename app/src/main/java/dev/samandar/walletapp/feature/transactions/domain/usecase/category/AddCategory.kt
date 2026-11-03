package dev.samandar.walletapp.feature.transactions.domain.usecase.category


import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import java.util.UUID
import javax.inject.Inject

class AddCategory @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(category: Category): Result<Unit> {
        if (category.name.isBlank()) {
            return Result.failure(IllegalArgumentException("Kategoriya nomi bo'sh bo'lishi mumkin emas."))
        }
        val categoryToSave = if (category.id.isBlank()) {
            category.copy(id = UUID.randomUUID().toString())
        } else {
            category
        }
        return categoryRepository.addCategory(categoryToSave)
    }
}