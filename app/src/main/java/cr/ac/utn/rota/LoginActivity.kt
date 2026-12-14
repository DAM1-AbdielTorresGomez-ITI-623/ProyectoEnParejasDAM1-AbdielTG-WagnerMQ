package cr.ac.utn.rota

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.rota.util.NavigationUtil
import cr.ac.utn.rota.util.NoticeUtil
import cr.ac.utn.rota.viewmodel.SessionViewModel
import cr.ac.utn.rota.viewmodel.SessionStorageException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private val viewModel by viewModels<SessionViewModel> { SessionViewModel.Factory(application) }
    private lateinit var loginButton: View
    private lateinit var progress: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoreSession()
    }

    private fun restoreSession() {
        lifecycleScope.launch {
            try {
                val user = viewModel.restoreSession()
                if (user != null) {
                    openHome()
                } else {
                    showLogin()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                showLogin()
                loginButton.post {
                    showError("Session restore", error)
                }
            }
        }
    }

    private fun showLogin() {
        setContentView(R.layout.activity_login)
        NavigationUtil.applyInsets(this)
        loginButton = findViewById(R.id.actionGoogleSignIn)
        progress = findViewById(R.id.loginProgress)
        loginButton.setOnClickListener { signIn() }
    }

    private fun signIn() {
        if (!loginButton.isEnabled) return
        loginButton.isEnabled = false
        loginButton.alpha = 0.6f
        progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                viewModel.signIn(this@LoginActivity)
                openHome()
            } catch (_: GetCredentialCancellationException) {
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                showError("Google sign-in", error)
            } finally {
                loginButton.isEnabled = true
                loginButton.alpha = 1f
                progress.visibility = View.INVISIBLE
            }
        }
    }

    private fun openHome() {
        startActivity(Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        finish()
    }

    private fun showError(operation: String, error: Exception) {
        val message = when (error) {
            is SessionStorageException -> R.string.rota_session_storage_error
            is FirebaseNetworkException -> R.string.rota_login_network_error
            is NoCredentialException -> R.string.rota_login_no_credential
            else -> R.string.rota_login_error
        }
        val code = if (error is FirebaseAuthException) error.errorCode
            else error.javaClass.simpleName
        Log.e("RotaAuth", "$operation failed: $code", error)
        NoticeUtil.show(this, message, NoticeUtil.Type.ERROR)
    }
}
