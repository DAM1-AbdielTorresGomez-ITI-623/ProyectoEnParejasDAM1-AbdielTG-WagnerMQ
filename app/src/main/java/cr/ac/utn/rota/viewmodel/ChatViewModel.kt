package cr.ac.utn.rota.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cr.ac.utn.rota.RotaApp
import cr.ac.utn.rota.domain.model.*
import cr.ac.utn.rota.util.IdUtil
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine


class ChatViewModel(application: Application): AndroidViewModel(application) {
    private val app = application as RotaApp
    private val repository = app.repository
    val activeUserId: String?
        get() = app.authService.activeUserId

    fun getConversations(): Flow<List<Conversation>> {
        return combine(repository.getRequests(), repository.getItems(), repository.getUsers(), repository.getAllMessages()) { requests, items, users, messages ->
            val userId = activeUserId ?: return@combine emptyList<Conversation>()
            val messagesByRequest = messages.groupBy { it.requestId }
            requests.filter { it.status.isActive || messagesByRequest.containsKey(it.id) }.mapNotNull { request ->
                val item = items.find { it.id == request.itemId } ?: return@mapNotNull null
                val received = item.donorId == userId
                if (!received && request.receiverId != userId) return@mapNotNull null
                val other = users.find { it.id == if (received) request.receiverId else item.donorId } ?: return@mapNotNull null
                val conversationMessages = messagesByRequest[request.id].orEmpty()
                Conversation(RequestDetails(request, item, other, received),
                    conversationMessages.lastOrNull(),
                    conversationMessages.count { it.senderId != userId && !it.isRead })
            }.sortedByDescending { it.lastMessage?.sentAt ?: it.details.request.createdAt }
        }
    }

    suspend fun getConversation(requestId: String): RequestDetails {
        val userId = activeUserId ?: throw RequestValidationException(RequestError.NOT_ALLOWED)
        val request = repository.getRequestById(requestId) ?: throw RequestValidationException(RequestError.NOT_FOUND)
        val item = repository.getItemById(request.itemId) ?: throw RequestValidationException(RequestError.NOT_FOUND)
        val received = item.donorId == userId
        if (!received && request.receiverId != userId) throw RequestValidationException(RequestError.NOT_ALLOWED)
        val other = repository.getUserById(if (received) request.receiverId else item.donorId)
            ?: throw RequestValidationException(RequestError.NOT_FOUND)
        return RequestDetails(request, item, other, received)
    }

    fun getMessages(requestId: String): Flow<List<ChatMessage>> {
        return combine(repository.getMessages(requestId), repository.getRequests()) { messages, _ ->
            getConversation(requestId)
            messages
        }
    }

    suspend fun markMessagesRead(requestId: String, messages: List<ChatMessage>) {
        val userId = activeUserId ?: throw RequestValidationException(RequestError.NOT_ALLOWED)
        val messageIds = messages.filter { it.requestId == requestId && it.senderId != userId && !it.isRead }
            .map { it.id }
        if (messageIds.isEmpty()) return
        repository.transaction {
            getConversation(requestId)
            repository.markMessagesRead(requestId, userId, messageIds)
        }
    }

    suspend fun sendMessage(requestId: String, text: String) {
        repository.transaction {
            val details = getConversation(requestId)
            if (!details.request.status.isActive) throw RequestValidationException(RequestError.INVALID_STATUS)
            val userId = activeUserId ?: throw RequestValidationException(RequestError.NOT_ALLOWED)
            if (text.isBlank() || text.length > MAX_MESSAGE_LENGTH) throw IllegalArgumentException()
            repository.addMessage(ChatMessage(IdUtil.generateId(), requestId, userId, text.trim(), Instant.now()))
        }
    }

    companion object {
        const val MAX_MESSAGE_LENGTH = 500
    }

    class Factory(private val application: Application): ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ChatViewModel(application) as T
            }
            throw IllegalArgumentException()
        }
    }
}
