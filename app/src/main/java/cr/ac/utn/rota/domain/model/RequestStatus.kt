package cr.ac.utn.rota.domain.model

enum class RequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    COMPLETED,
    CANCELLED;

    val isActive: Boolean
        get() = this == PENDING || this == ACCEPTED
}
