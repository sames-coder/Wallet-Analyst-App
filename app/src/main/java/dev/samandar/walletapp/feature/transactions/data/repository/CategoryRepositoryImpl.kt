package dev.samandar.walletapp.feature.transactions.data.repository

import dev.samandar.walletapp.feature.transactions.data.local.dao.CategoryDao
import dev.samandar.walletapp.feature.transactions.data.mapper.toCategory
import dev.samandar.walletapp.feature.transactions.data.mapper.toCategoryEntity
import dev.samandar.walletapp.feature.transactions.data.mapper.toCategory
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.domain.model.TransactionType
import dev.samandar.walletapp.feature.transactions.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
) : CategoryRepository {

    override fun getCategories(type: TransactionType): Flow<List<Category>> {
        val typeString = type.name
        return categoryDao.getCategoriesByType(typeString).map { entities ->
            entities.map { it.toCategory() }
        }
    }

    override suspend fun addCategory(category: Category): Result<Unit> = runCatching {
        val entity = category.toCategoryEntity()
        categoryDao.insertCategory(entity)
    }

    override suspend fun deleteCategory(categoryId: String): Result<Unit> = runCatching {
        categoryDao.deleteCategoryById(categoryId)
    }

    override suspend fun getCategoryById(categoryId: String): Result<Category> = runCatching {
        val entity = categoryDao.getCategoryEntityById(categoryId)

        if (entity != null) {
            entity.toCategory()
        } else {
            // Agar kategoriya topilmasa, crash o'rniga "Other" qaytaramiz
            Category(
                id = "cat_other", // Biz Callback'da bergan statik ID
                name = "Other",
                type = TransactionType.EXPENSE,
                iconResId = dev.samandar.walletapp.R.drawable.other_ic2,
                colorArgb = 0xFF566E7D
            )
        }
    }

    override fun getCategoryByNameAndType(name: String, type: TransactionType): Flow<Category?> {
        return categoryDao.getCategoryByNameAndType(name, type)
            .map { entity ->
                entity?.toCategory()
            }
    }
}
