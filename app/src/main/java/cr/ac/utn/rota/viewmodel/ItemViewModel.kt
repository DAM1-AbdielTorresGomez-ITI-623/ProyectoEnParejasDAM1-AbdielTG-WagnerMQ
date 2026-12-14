package cr.ac.utn.rota.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cr.ac.utn.rota.RotaApp
import cr.ac.utn.rota.domain.model.Item
import cr.ac.utn.rota.domain.model.ItemStatus
import cr.ac.utn.rota.domain.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

enum class ItemError {
    DUPLICATE, NOT_FOUND, NOT_OWNER, INVALID_DATA, INVALID_STATUS, RESERVED
}

class ItemValidationException(val error: ItemError): Exception()

class ItemViewModel(application: Application): AndroidViewModel(application) {
    private val app = application as RotaApp
    private val repository = app.repository
    val items = repository.getItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getItemById(id: String): Item? {
        if (app.authService.activeUserId == null) return null
        return repository.getItemById(id)
    }

    suspend fun getDonor(id: String): User? {
        if (app.authService.activeUserId == null) return null
        return repository.getUserById(id)
    }

    fun getMyItems(): List<Item> {
        val userId = app.authService.activeUserId ?: return emptyList()
        return items.value.filter { it.donorId == userId }
    }

    private fun validateUser(userId: String) {
        if (userId.isBlank() || app.authService.activeUserId != userId)
            throw ItemValidationException(ItemError.NOT_OWNER)
    }

    suspend fun getMyItemById(id: String, userId: String): Item {
        validateUser(userId)
        val item = repository.getItemById(id)
            ?: throw ItemValidationException(ItemError.NOT_FOUND)
        if (item.donorId != userId)
            throw ItemValidationException(ItemError.NOT_OWNER)
        return item
    }

    suspend fun getEditableItemById(id: String, userId: String): Item {
        val item = getMyItemById(id, userId)
        if (item.status == ItemStatus.RESERVED)
            throw ItemValidationException(ItemError.RESERVED)
        if (item.status != ItemStatus.AVAILABLE)
            throw ItemValidationException(ItemError.INVALID_STATUS)
        return item
    }

    suspend fun createItem(item: Item, userId: String) {
        repository.transaction {
            validateUser(userId)
            validateItem(item)
            if (item.donorId != userId)
                throw ItemValidationException(ItemError.NOT_OWNER)
            if (item.status != ItemStatus.AVAILABLE)
                throw ItemValidationException(ItemError.INVALID_STATUS)
            if (repository.getItemById(item.id) != null)
                throw ItemValidationException(ItemError.DUPLICATE)
            repository.addItem(item)
        }
    }

    suspend fun updateItem(item: Item, userId: String) {
        repository.transaction {
            validateUser(userId)
            val saved = getEditableItemById(item.id, userId)
            if (item.donorId != saved.donorId)
                throw ItemValidationException(ItemError.NOT_OWNER)
            if (item.status != saved.status)
                throw ItemValidationException(ItemError.INVALID_STATUS)
            if (item.imageUris != saved.imageUris)
                throw ItemValidationException(ItemError.INVALID_DATA)
            validateItem(item)
            repository.updateItem(item)
        }
    }

    suspend fun removeItem(id: String, userId: String) {
        repository.transaction {
            validateUser(userId)
            getEditableItemById(id, userId)
            repository.deleteItem(id)
        }
    }

    suspend fun restoreItem(item: Item, userId: String) {
        repository.transaction {
            validateUser(userId)
            if (item.donorId != userId)
                throw ItemValidationException(ItemError.NOT_OWNER)
            if (item.status != ItemStatus.AVAILABLE)
                throw ItemValidationException(ItemError.INVALID_STATUS)
            if (repository.getItemById(item.id) != null)
                throw ItemValidationException(ItemError.DUPLICATE)
            validateItem(item)
            repository.addItem(item)
        }
    }

    private fun validateItem(item: Item) {
        if (item.id.isBlank() || item.donorId.isBlank() || item.title.isBlank() ||
            item.description.isBlank() || item.condition !in listOf("NEW", "USED", "GOOD") ||
            item.description.length > 500)
            throw ItemValidationException(ItemError.INVALID_DATA)
    }

    class Factory(private val application: Application): ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ItemViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ItemViewModel(application) as T
            }
            throw IllegalArgumentException()
        }
    }
}
