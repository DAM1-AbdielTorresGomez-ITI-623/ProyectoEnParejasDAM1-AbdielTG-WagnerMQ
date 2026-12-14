package cr.ac.utn.rota.util

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import cr.ac.utn.rota.*

object NavigationUtil {
    fun requireSession(activity: AppCompatActivity): Boolean {
        if ((activity.application as RotaApp).authService.activeUserId != null) return true
        activity.startActivity(Intent(activity, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        activity.finish()
        return false
    }

    fun applyInsets(activity: AppCompatActivity) {
        activity.enableEdgeToEdge()
        val root = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val left = root.paddingLeft
        val top = root.paddingTop
        val right = root.paddingRight
        val bottom = root.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(root)
    }

    fun bind(activity: AppCompatActivity) {
        val destinations = mapOf(R.id.navExplore to MainActivity::class.java,
            R.id.navPublish to PublishItemActivity::class.java,
            R.id.navMessages to MessagesActivity::class.java,
            R.id.navRequests to RequestsActivity::class.java,
            R.id.navProfile to ProfileActivity::class.java)
        destinations.forEach { (id, destination) ->
            activity.findViewById<View>(id).setOnClickListener {
                if (destination == MessagesActivity::class.java || destination == RequestsActivity::class.java) {
                    NoticeUtil.show(activity, R.string.TextNotAvailable)
                } else if (activity.javaClass != destination) {
                    val intent = Intent(activity, destination)
                    if (destination != PublishItemActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    activity.startActivity(intent)
                }
            }
        }
    }
}
