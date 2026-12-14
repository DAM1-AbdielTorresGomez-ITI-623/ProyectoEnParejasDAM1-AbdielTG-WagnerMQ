package cr.ac.utn.rota

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.rota.util.AvatarUtil
import cr.ac.utn.rota.util.DialogUtil
import cr.ac.utn.rota.util.NavigationUtil
import cr.ac.utn.rota.util.NoticeUtil
import cr.ac.utn.rota.viewmodel.SessionViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {
    private val viewModel by viewModels<SessionViewModel> { SessionViewModel.Factory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!NavigationUtil.requireSession(this)) return
        setContentView(R.layout.activity_profile)
        NavigationUtil.applyInsets(this)
        (findViewById<View>(R.id.profileLocation).parent as View).visibility = View.GONE
        lifecycleScope.launch {
            try {
                val user = viewModel.restoreSession()
                AvatarUtil.bind(findViewById<ImageView>(R.id.profileAvatar), user?.photoUrl)
                findViewById<TextView>(R.id.profileName).text = user?.name.orEmpty()
                findViewById<TextView>(R.id.profileHandle).text = user?.username.orEmpty()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                NoticeUtil.show(this@ProfileActivity, R.string.rota_load_error, NoticeUtil.Type.ERROR)
            }
        }
        findViewById<View>(R.id.actionMyItems).setOnClickListener {
            startActivity(Intent(this, MyItemsActivity::class.java))
        }
        findViewById<View>(R.id.actionChangePhoto).setOnClickListener { NoticeUtil.show(this, R.string.TextNotAvailable) }
        findViewById<View>(R.id.actionLogout).setOnClickListener {
            DialogUtil.confirm(this, R.string.rota_logout_question, R.string.rota_logout_message,
                R.string.rota_logout) { logout() }
        }
        NavigationUtil.bind(this)
    }

    private fun logout() {
        val button = findViewById<View>(R.id.actionLogout)
        if (!button.isEnabled) return
        button.isEnabled = false
        lifecycleScope.launch {
            try {
                viewModel.signOut(this@ProfileActivity)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Unit
            } finally {
                if ((application as RotaApp).authService.activeUserId == null) {
                    startActivity(Intent(this@ProfileActivity, LoginActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                    finish()
                } else button.isEnabled = true
            }
        }
    }
}
