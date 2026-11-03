package dev.samandar.walletapp.feature.transactions.domain.repository

import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow


interface CategoryRepository {
    fun getCategories(type: TransactionType): Flow<List<Category>>
    suspend fun addCategory(category: Category): Result<Unit>
    suspend fun deleteCategory(categoryId: String): Result<Unit>
    suspend fun getCategoryById(categoryId: String): Result<Category>

    fun getCategoryByNameAndType(name: String, type: TransactionType): Flow<Category?>
}
