package cr.ac.utn.rota.domain.model

import java.time.Instant

data class ChatMessage(
    val id: String,
    val requestId: String,
    val senderId: String,
    val text: String,
    val sentAt: Instant,
    val isRead: Boolean = false
)
