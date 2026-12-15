package cr.ac.utn.rota.domain.model

data class RequestDetails(
    val request: DonationRequest,
    val item: Item,
    val otherUser: User,
    val received: Boolean,
    val firstReceiverMessage: String? = null
)
