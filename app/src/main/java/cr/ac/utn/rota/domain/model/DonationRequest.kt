package cr.ac.utn.rota.domain.model

import java.time.Instant

data class DonationRequest(
    val id: String,
    val itemId: String,
    val receiverId: String,
    val status: RequestStatus,
    val meetingPoint: MeetingPoint? = null,
    val createdAt: Instant = Instant.now(),
    val statusChangedAt: Instant? = null
)
