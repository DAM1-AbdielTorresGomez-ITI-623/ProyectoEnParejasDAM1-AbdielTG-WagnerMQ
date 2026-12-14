package cr.ac.utn.rota.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestDao {
    @Query("SELECT * FROM requests")
    fun getAllRequests(): Flow<List<RequestEntity>>

    @Query("SELECT * FROM requests WHERE id = :id")
    suspend fun getById(id: String): RequestEntity?

    @Insert
    suspend fun insert(value: RequestEntity)

    @Update
    suspend fun update(value: RequestEntity)

    @Query("SELECT * FROM requests WHERE itemId = :itemId")
    suspend fun getByItem(itemId: String): List<RequestEntity>
}
