package cr.ac.utn.rota.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cr.ac.utn.rota.domain.model.Item
import cr.ac.utn.rota.domain.model.ItemCategory
import cr.ac.utn.rota.domain.model.ItemStatus

@Entity(tableName = "items",
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["donorId"], onDelete = ForeignKey.RESTRICT)
    ], indices = [Index("donorId")])
data class ItemEntity(
    @PrimaryKey val id: String,
    val donorId: String,
    val title: String,
    val description: String,
    val category: ItemCategory,
    val status: ItemStatus,
    val condition: String,
    val generalLocation: String,
    val imageUris: List<String>
)

fun ItemEntity.toItem(): Item {
    return Item(
        id = id,
        donorId = donorId,
        title = title,
        description = description,
        category = category,
        status = status,
        condition = condition,
        generalLocation = generalLocation,
        imageUris = imageUris
    )
}

fun Item.toEntity(): ItemEntity {
    return ItemEntity(
        id = id,
        donorId = donorId,
        title = title,
        description = description,
        category = category,
        status = status,
        condition = condition,
        generalLocation = generalLocation,
        imageUris = imageUris
    )
}
