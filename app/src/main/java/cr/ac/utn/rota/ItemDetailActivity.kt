package cr.ac.utn.rota

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.rota.domain.model.Item
import cr.ac.utn.rota.domain.model.ItemStatus
import cr.ac.utn.rota.util.DialogUtil
import cr.ac.utn.rota.util.NavigationUtil
import cr.ac.utn.rota.util.NoticeUtil
import cr.ac.utn.rota.util.RequestTimeUtil
import cr.ac.utn.rota.viewmodel.ItemViewModel
import cr.ac.utn.rota.viewmodel.RequestError
import cr.ac.utn.rota.viewmodel.RequestValidationException
import cr.ac.utn.rota.viewmodel.RequestViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ItemDetailActivity : AppCompatActivity() {
    private val viewModel by viewModels<ItemViewModel> { ItemViewModel.Factory(application) }
    private val requestViewModel by viewModels<RequestViewModel> { RequestViewModel.Factory(application) }
    private lateinit var requestButton: View
    private var requestSent = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!NavigationUtil.requireSession(this)) return
        setContentView(R.layout.activity_item_detail)
        NavigationUtil.applyInsets(this)
        requestButton = findViewById(R.id.actionRequestItem)
        requestButton.isEnabled = false
        requestButton.visibility = View.GONE
        findViewById<View>(R.id.actionBack).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        if (!::requestButton.isInitialized || requestSent) return
        lifecycleScope.launch {
            try {
                val id = intent.getStringExtra(PublishItemActivity.EXTRA_ITEM_ID)
                val item = id?.let { viewModel.getItemById(it) }
                if (item == null) {
                    NoticeUtil.show(this@ItemDetailActivity, R.string.rota_item_not_found, NoticeUtil.Type.ERROR)
                    findViewById<View>(R.id.actionBack).postDelayed({ finish() }, 1400)
                } else showItem(item)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                NoticeUtil.show(this@ItemDetailActivity, R.string.rota_load_error, NoticeUtil.Type.ERROR)
            }
        }
    }

    private suspend fun showItem(item: Item) {
        val donor = viewModel.getDonor(item.donorId)
        findViewById<TextView>(R.id.detailOwner).text = donor?.let { RequestTimeUtil.firstName(it) }.orEmpty()
        findViewById<TextView>(R.id.detailTitle).text = item.title
        ItemUi.bindStatus(findViewById(R.id.detailStatus), item.status)
        findViewById<TextView>(R.id.detailDescription).text = item.description
        findViewById<TextView>(R.id.detailCategory).text = ItemUi.categoryLabel(this, item.category)
        findViewById<TextView>(R.id.detailCondition).text = ItemUi.conditionLabel(this, item.condition)
        findViewById<View>(R.id.detailLocation).visibility = View.GONE
        ItemUi.bindPhoto(findViewById<ImageView>(R.id.detailImage))
        val userId = (application as RotaApp).authService.activeUserId
        requestButton.visibility = if (userId != null && userId != item.donorId && item.status == ItemStatus.AVAILABLE) View.VISIBLE else View.GONE
        requestButton.isEnabled = true
        requestButton.setOnClickListener {
            DialogUtil.confirm(this, R.string.rota_request_question, R.string.rota_request_message,
                R.string.TextRequestItem) { requestItem(item.id) }
        }
    }

    private fun requestItem(id: String) {
        if (!requestButton.isEnabled) return
        requestButton.isEnabled = false
        lifecycleScope.launch {
            try {
                requestViewModel.createRequest(id)
                finishRequest(R.string.TextRequestSent, NoticeUtil.Type.SUCCESS)
            } catch (error: RequestValidationException) {
                if (error.error == RequestError.DUPLICATE) {
                    finishRequest(RequestUi.errorLabel(error.error), NoticeUtil.Type.ERROR)
                } else {
                    NoticeUtil.show(this@ItemDetailActivity, RequestUi.errorLabel(error.error), NoticeUtil.Type.ERROR)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                NoticeUtil.show(this@ItemDetailActivity, R.string.TextSaveError, NoticeUtil.Type.ERROR)
            } finally {
                if (!requestSent) requestButton.isEnabled = true
            }
        }
    }

    private fun finishRequest(message: Int, type: NoticeUtil.Type) {
        requestSent = true
        NoticeUtil.show(this, message, type,
            hiddenView = requestButton, keepHiddenOnDismiss = true,
            onDismiss = {
                startActivity(Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                finish()
            }, durationMillis = 1200L)
    }
}
