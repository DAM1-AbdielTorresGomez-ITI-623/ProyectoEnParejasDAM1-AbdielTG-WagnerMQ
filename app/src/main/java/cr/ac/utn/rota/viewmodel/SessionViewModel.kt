package cr.ac.utn.rota.viewmodel

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cr.ac.utn.rota.RotaApp
import cr.ac.utn.rota.domain.model.User
import kotlinx.coroutines.CancellationException

class SessionStorageException(cause: Throwable): Exception(cause)

class SessionViewModel(application: Application): AndroidViewModel(application) {
    private val app = application as RotaApp
    private val repository = app.repository
    private val authService = app.authService

    suspend fun restoreSession(): User? {
        val user = authService.getUser() ?: return null
        return saveUser(user)
    }

    suspend fun signIn(activity: Activity): User {
        return saveUser(authService.signIn(activity))
    }

    suspend fun signOut(activity: Activity) {
        authService.signOut(activity)
    }

    private suspend fun saveUser(user: User): User {
        try {
            val savedUser = repository.transaction {
                val saved = repository.getUserById(user.id)
                val username = (user.username?.takeIf { it.isNotBlank() }
                    ?: saved?.username?.takeIf { it.isNotBlank() }
                    ?: user.name).trim().takeWhile { !it.isWhitespace() }
                val updated = saved?.copy(name = user.name, username = username, email = user.email,
                    photoUrl = user.photoUrl)
                    ?: user.copy(username = username)
                if (saved == null) repository.addUser(updated)
                else if (updated != saved) repository.updateUser(updated)
                updated
            }
            return savedUser
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            throw SessionStorageException(error)
        }
    }

    class Factory(private val application: Application): ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SessionViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return SessionViewModel(application) as T
            }
            throw IllegalArgumentException()
        }
    }
}
