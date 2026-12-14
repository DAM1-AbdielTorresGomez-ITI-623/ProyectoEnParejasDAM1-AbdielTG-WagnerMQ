package cr.ac.utn.rota.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cr.ac.utn.rota.domain.model.DonationRequest
import cr.ac.utn.rota.domain.model.RequestStatus
import java.time.Instant

@Entity(tableName = "requests",
    foreignKeys = [
        ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["receiverId"], onDelete = ForeignKey.RESTRICT)
    ], indices = [Index("itemId"), Index("receiverId")])
data class RequestEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val receiverId: String,
    val status: RequestStatus,
    val createdAt: Instant,
    val statusChangedAt: Instant?
)

fun RequestEntity.toDonationRequest(): DonationRequest {
    return DonationRequest(
        id = id,
        itemId = itemId,
        receiverId = receiverId,
        status = status,
        createdAt = createdAt,
        statusChangedAt = statusChangedAt
    )
}

fun DonationRequest.toEntity(): RequestEntity {
    return RequestEntity(
        id = id,
        itemId = itemId,
        receiverId = receiverId,
        status = status,
        createdAt = createdAt,
        statusChangedAt = statusChangedAt
    )
}
