package cr.ac.utn.rota.domain.repository

import cr.ac.utn.rota.domain.model.Item
import kotlinx.coroutines.flow.Flow

interface IItemRepository {
    fun getItems(): Flow<List<Item>>
    suspend fun getItemById(id: String): Item?
    suspend fun addItem(item: Item)
    suspend fun updateItem(item: Item)
    suspend fun deleteItem(id: String)
}
