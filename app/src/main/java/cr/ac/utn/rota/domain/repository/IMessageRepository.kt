package cr.ac.utn.rota.domain.repository

import cr.ac.utn.rota.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface IMessageRepository {
    fun getMessages(requestId: String): Flow<List<ChatMessage>>
    fun getAllMessages(): Flow<List<ChatMessage>>
    suspend fun addMessage(message: ChatMessage)
    suspend fun markMessagesRead(requestId: String, userId: String, messageIds: List<String>)
}
