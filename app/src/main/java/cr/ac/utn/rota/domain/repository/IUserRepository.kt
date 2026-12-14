package cr.ac.utn.rota.domain.repository

import cr.ac.utn.rota.domain.model.User
import kotlinx.coroutines.flow.Flow

interface IUserRepository {
    fun getUsers(): Flow<List<User>>
    suspend fun getUserById(id: String): User?
    suspend fun addUser(user: User)
    suspend fun updateUser(user: User)
}
