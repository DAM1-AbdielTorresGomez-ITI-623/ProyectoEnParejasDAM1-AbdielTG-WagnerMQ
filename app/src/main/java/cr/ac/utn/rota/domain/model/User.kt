package cr.ac.utn.rota.domain.model

data class User(
    val id: String,
    val name: String,
    val generalLocation: String,
    val username: String? = null,
    val email: String? = null,
    val photoUrl: String? = null
)
