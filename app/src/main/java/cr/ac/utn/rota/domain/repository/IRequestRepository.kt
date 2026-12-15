package cr.ac.utn.rota.domain.repository

import cr.ac.utn.rota.domain.model.DonationRequest
import kotlinx.coroutines.flow.Flow

interface IRequestRepository {
    fun getRequests(): Flow<List<DonationRequest>>
    suspend fun getRequestById(id: String): DonationRequest?
    suspend fun addRequest(request: DonationRequest)
    suspend fun getRequestsByItem(itemId: String): List<DonationRequest>
    suspend fun updateRequest(request: DonationRequest)
}
