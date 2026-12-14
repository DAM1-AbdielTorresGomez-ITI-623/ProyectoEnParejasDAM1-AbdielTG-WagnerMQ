package cr.ac.utn.rota

import android.app.Application
import cr.ac.utn.rota.data.local.AppDatabase
import cr.ac.utn.rota.data.local.RoomDataRepository
import cr.ac.utn.rota.data.remote.AuthService

class RotaApp : Application() {
    private val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { RoomDataRepository(database) }
    val authService by lazy { AuthService() }
}
