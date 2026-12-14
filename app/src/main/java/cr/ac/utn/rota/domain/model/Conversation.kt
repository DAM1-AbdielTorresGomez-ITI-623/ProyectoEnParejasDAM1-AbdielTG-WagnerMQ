package cr.ac.utn.rota.domain.model

data class Conversation(
    val details: RequestDetails,
    val lastMessage: ChatMessage?,
    val unreadCount: Int
)
