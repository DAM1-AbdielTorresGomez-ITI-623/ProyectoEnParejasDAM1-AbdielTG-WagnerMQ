package cr.ac.utn.rota.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cr.ac.utn.rota.RotaApp
import cr.ac.utn.rota.domain.model.*
import cr.ac.utn.rota.util.IdUtil
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

enum class RequestError {
    NOT_FOUND, NOT_ALLOWED, UNAVAILABLE, DUPLICATE, INVALID_STATUS
}

class RequestValidationException(val error: RequestError): Exception()

class RequestViewModel(application: Application): AndroidViewModel(application) {
    private val app = application as RotaApp
    private val repository = app.repository

    fun getRequests(): Flow<List<RequestDetails>> {
        return combine(repository.getRequests(), repository.getItems(), repository.getUsers(), repository.getAllMessages()) { requests, items, users, messages ->
            val userId = app.authService.activeUserId
            requests.mapNotNull { request ->
                val item = items.find { it.id == request.itemId } ?: return@mapNotNull null
                val received = item.donorId == userId
                if (!received && request.receiverId != userId) return@mapNotNull null
                val other = users.find { it.id == if (received) request.receiverId else item.donorId }
                    ?: return@mapNotNull null
                RequestDetails(request, item, other, received,
                    messages.filter { it.requestId == request.id && it.senderId == request.receiverId }
                        .firstOrNull()?.text)
            }.sortedByDescending { it.request.createdAt }
        }
    }

    suspend fun createRequest(itemId: String) {
        repository.transaction {
            val userId = app.authService.activeUserId ?: throw RequestValidationException(RequestError.NOT_ALLOWED)
            val item = repository.getItemById(itemId) ?: throw RequestValidationException(RequestError.NOT_FOUND)
            if (item.donorId == userId) throw RequestValidationException(RequestError.NOT_ALLOWED)
            if (item.status != ItemStatus.AVAILABLE) throw RequestValidationException(RequestError.UNAVAILABLE)
            if (repository.getRequestsByItem(itemId).any { it.receiverId == userId && it.status == RequestStatus.PENDING })
                throw RequestValidationException(RequestError.DUPLICATE)
            repository.addRequest(DonationRequest(IdUtil.generateId(), itemId, userId, RequestStatus.PENDING))
        }
    }

    suspend fun updateRequest(id: String, status: RequestStatus) {
        repository.transaction {
            val userId = app.authService.activeUserId ?: throw RequestValidationException(RequestError.NOT_ALLOWED)
            val request = repository.getRequestById(id) ?: throw RequestValidationException(RequestError.NOT_FOUND)
            val item = repository.getItemById(request.itemId) ?: throw RequestValidationException(RequestError.NOT_FOUND)
            val isDonor = item.donorId == userId
            val isReceiver = request.receiverId == userId
            when (status) {
                RequestStatus.ACCEPTED, RequestStatus.REJECTED -> {
                    if (!isDonor) throw RequestValidationException(RequestError.NOT_ALLOWED)
                }
                RequestStatus.CANCELLED -> {
                    if (!isReceiver) throw RequestValidationException(RequestError.NOT_ALLOWED)
                }
                else -> throw RequestValidationException(RequestError.INVALID_STATUS)
            }
            if (!request.status.isActive ||
                (status == RequestStatus.ACCEPTED && request.status != RequestStatus.PENDING))
                throw RequestValidationException(RequestError.INVALID_STATUS)
            val expectedItemStatus = if (request.status == RequestStatus.ACCEPTED)
                ItemStatus.RESERVED else ItemStatus.AVAILABLE
            if (item.status != expectedItemStatus)
                throw RequestValidationException(RequestError.UNAVAILABLE)

            val now = Instant.now()
            repository.updateRequest(request.copy(status = status, statusChangedAt = now))
            if (status == RequestStatus.ACCEPTED) {
                repository.updateItem(item.copy(status = ItemStatus.RESERVED))
                repository.getRequestsByItem(item.id).filter { it.id != id && it.status == RequestStatus.PENDING }.forEach {
                    repository.updateRequest(it.copy(status = RequestStatus.REJECTED, statusChangedAt = now))
                }
            } else if (request.status == RequestStatus.ACCEPTED) {
                repository.updateItem(item.copy(status = ItemStatus.AVAILABLE))
            }
        }
    }

    class Factory(private val application: Application): ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(RequestViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return RequestViewModel(application) as T
            }
            throw IllegalArgumentException()
        }
    }
}
