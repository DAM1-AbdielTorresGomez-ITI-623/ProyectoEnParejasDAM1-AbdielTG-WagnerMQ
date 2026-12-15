package cr.ac.utn.rota.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cr.ac.utn.rota.domain.model.ChatMessage
import java.time.Instant

@Entity(tableName = "messages",
    foreignKeys = [
        ForeignKey(entity = RequestEntity::class, parentColumns = ["id"], childColumns = ["requestId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["senderId"], onDelete = ForeignKey.RESTRICT)
    ], indices = [Index("requestId"), Index("senderId")])
data class MessageEntity(
    @PrimaryKey val id: String,
    val requestId: String,
    val senderId: String,
    val text: String,
    val sentAt: Instant,
    @ColumnInfo(defaultValue = "0") val localOrder: Long = 0,
    @ColumnInfo(defaultValue = "0") val isRead: Boolean = false
)

fun MessageEntity.toChatMessage(): ChatMessage {
    return ChatMessage(
        id = id,
        requestId = requestId,
        senderId = senderId,
        text = text,
        sentAt = sentAt,
        isRead = isRead
    )
}

fun ChatMessage.toEntity(localOrder: Long): MessageEntity {
    return MessageEntity(
        id = id,
        requestId = requestId,
        senderId = senderId,
        text = text,
        sentAt = sentAt,
        localOrder = localOrder,
        isRead = isRead
    )
}
