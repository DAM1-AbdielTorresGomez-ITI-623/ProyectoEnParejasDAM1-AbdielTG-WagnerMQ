package cr.ac.utn.rota.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.rota.domain.model.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val generalLocation: String,
    val username: String?,
    val email: String?,
    val photoUrl: String? = null
)

fun UserEntity.toUser(): User {
    return User(
        id = id,
        name = name,
        generalLocation = generalLocation,
        username = username,
        email = email,
        photoUrl = photoUrl
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        generalLocation = generalLocation,
        username = username,
        email = email,
        photoUrl = photoUrl
    )
}
