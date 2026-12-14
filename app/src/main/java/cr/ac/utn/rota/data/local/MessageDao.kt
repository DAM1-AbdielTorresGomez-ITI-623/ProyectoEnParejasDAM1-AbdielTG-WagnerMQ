package cr.ac.utn.rota.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY localOrder, id")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Query("SELECT COALESCE(MAX(localOrder), 0) + 1 FROM messages")
    suspend fun nextOrder(): Long

    @Insert
    suspend fun insert(value: MessageEntity)

    @Query("UPDATE messages SET isRead = 1 WHERE requestId = :requestId AND senderId != :userId AND isRead = 0 AND id IN (:messageIds)")
    suspend fun markMessagesRead(requestId: String, userId: String, messageIds: List<String>)

    @Query("SELECT * FROM messages WHERE requestId = :requestId ORDER BY localOrder, id")
    fun getMessages(requestId: String): Flow<List<MessageEntity>>
}
