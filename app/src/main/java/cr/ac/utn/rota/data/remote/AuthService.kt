package cr.ac.utn.rota.data.remote

import android.app.Activity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import cr.ac.utn.rota.R
import cr.ac.utn.rota.domain.model.User
import kotlinx.coroutines.tasks.await

class AuthService {
    private val auth = FirebaseAuth.getInstance()

    val activeUserId: String?
        get() = auth.currentUser?.uid

    fun getUser(): User? {
        val user = auth.currentUser ?: return null
        val name = user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore('@').orEmpty()
        return User(user.uid, name, "", email = user.email,
            photoUrl = user.photoUrl?.toString())
    }

    suspend fun signIn(activity: Activity): User {
        val option = GetSignInWithGoogleOption.Builder(activity.getString(R.string.default_web_client_id)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = CredentialManager.create(activity).getCredential(activity, request)
        val credential = result.credential
        if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
            throw IllegalStateException("Unexpected Google credential type")
        val googleUser = GoogleIdTokenCredential.createFrom(credential.data)
        auth.signInWithCredential(GoogleAuthProvider.getCredential(googleUser.idToken, null)).await()
        val user = getUser() ?: throw IllegalStateException("Firebase returned no active user")
        val name = (googleUser.givenName?.takeIf { it.isNotBlank() }
            ?: user.name).trim().takeWhile { !it.isWhitespace() }
        return user.copy(username = name)
    }

    suspend fun signOut(activity: Activity) {
        auth.signOut()
        CredentialManager.create(activity).clearCredentialState(ClearCredentialStateRequest())
    }
}
