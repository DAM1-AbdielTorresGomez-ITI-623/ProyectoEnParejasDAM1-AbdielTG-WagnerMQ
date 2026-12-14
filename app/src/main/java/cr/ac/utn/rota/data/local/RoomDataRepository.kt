package cr.ac.utn.rota.data.local

import androidx.room.withTransaction
import cr.ac.utn.rota.domain.model.*
import cr.ac.utn.rota.domain.repository.IRotaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomDataRepository(private val database: AppDatabase): IRotaRepository {
    private val userDao = database.userDao()
    private val itemDao = database.itemDao()

    override suspend fun <T> transaction(block: suspend () -> T): T {
        return database.withTransaction { block() }
    }

    override fun getUsers(): Flow<List<User>> {
        return userDao.getAllUsers().map { entities -> entities.map { it.toUser() } }
    }

    override suspend fun getUserById(id: String): User? {
        return userDao.getById(id)?.toUser()
    }

    override suspend fun addUser(user: User) {
        userDao.insert(user.toEntity())
    }

    override suspend fun updateUser(user: User) {
        userDao.update(user.toEntity())
    }

    override fun getItems(): Flow<List<Item>> {
        return itemDao.getAllItems().map { entities -> entities.map { it.toItem() } }
    }

    override suspend fun getItemById(id: String): Item? {
        return itemDao.getById(id)?.toItem()
    }

    override suspend fun addItem(item: Item) {
        itemDao.insert(item.toEntity())
    }

    override suspend fun updateItem(item: Item) {
        itemDao.update(item.toEntity())
    }

    override suspend fun deleteItem(id: String) {
        itemDao.deleteById(id)
    }
}
