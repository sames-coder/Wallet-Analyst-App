package dev.samandar.walletapp.feature.shoppinglist.data.repository


import dev.samandar.walletapp.feature.shoppinglist.data.local.dao.ShoppingDao
import dev.samandar.walletapp.feature.shoppinglist.data.mapper.toDomain
import dev.samandar.walletapp.feature.shoppinglist.data.mapper.toEntity
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingItem
import dev.samandar.walletapp.feature.shoppinglist.domain.model.ShoppingList
import dev.samandar.walletapp.feature.shoppinglist.domain.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ShoppingRepositoryImpl @Inject constructor(
    private val dao: ShoppingDao,
) : ShoppingRepository {

    override fun getAllLists(): Flow<List<ShoppingList>> =
        dao.getAllLists().map { entities -> entities.map { it.toDomain() } }

    override suspend fun createList(list: ShoppingList) {
        dao.insertList(list.toEntity())
    }

    override suspend fun updateList(list: ShoppingList) {
        dao.updateList(list.toEntity())
    }

    override suspend fun deleteList(listId: String) {
        dao.deleteList(listId)
    }

    override suspend fun getListById(listId: String): ShoppingList? = dao.getListById(listId)?.toDomain()

    override fun getItemsByListId(listId: String): Flow<List<ShoppingItem>> =
        dao.getItems(listId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun addItem(item: ShoppingItem) {
        dao.insertItem(item.toEntity())
    }

    override suspend fun updateItem(item: ShoppingItem) {
        dao.updateItem(item.toEntity())
    }

    override suspend fun deleteItem(itemId: String) {
        dao.deleteItem(itemId)
    }
}
