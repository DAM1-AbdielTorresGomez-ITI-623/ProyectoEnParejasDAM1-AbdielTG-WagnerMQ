package cr.ac.utn.rota

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.rota.domain.model.RequestDetails
import cr.ac.utn.rota.domain.model.RequestStatus
import cr.ac.utn.rota.util.DialogUtil
import cr.ac.utn.rota.util.NavigationUtil
import cr.ac.utn.rota.util.NoticeUtil
import cr.ac.utn.rota.viewmodel.RequestValidationException
import cr.ac.utn.rota.viewmodel.RequestViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class RequestsActivity : AppCompatActivity() {
    private val viewModel by viewModels<RequestViewModel> { RequestViewModel.Factory(application) }
    private lateinit var adapter: RequestAdapter
    private var requests = emptyList<RequestDetails>()
    private var received = true
    private var selectedTab = 0
    private var saving = false
    private val directionIds = intArrayOf(R.id.requestDirection0, R.id.requestDirection1)
    private val tabIds = intArrayOf(R.id.requestTab0, R.id.requestTab1, R.id.requestTab2)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!NavigationUtil.requireSession(this)) return
        received = savedInstanceState?.getBoolean("received", true) ?: true
        selectedTab = savedInstanceState?.getInt("selectedTab", 0) ?: 0
        setContentView(R.layout.activity_requests_received_pending)
        NavigationUtil.applyInsets(this)
        adapter = RequestAdapter(emptyList(), ::confirmDecision, ::openChat)
        findViewById<RecyclerView>(R.id.requestsList).apply {
            layoutManager = LinearLayoutManager(this@RequestsActivity)
            adapter = this@RequestsActivity.adapter
        }
        directionIds.forEachIndexed { index, id ->
            findViewById<View>(id).setOnClickListener {
                received = index == 0
                showRequests()
            }
        }
        tabIds.forEachIndexed { index, id ->
            findViewById<View>(id).setOnClickListener {
                selectedTab = index
                showRequests()
            }
        }
        NavigationUtil.bind(this)
        showRequests()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    while (true) {
                        delay(60_000L)
                        showRequests()
                    }
                }
                try {
                    viewModel.getRequests().collect {
                        requests = it
                        showRequests()
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    NoticeUtil.show(this@RequestsActivity, R.string.rota_load_error, NoticeUtil.Type.ERROR)
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("received", received)
        outState.putInt("selectedTab", selectedTab)
        super.onSaveInstanceState(outState)
    }

    private fun showRequests() {
        updateFilters(directionIds, if (received) 0 else 1)
        updateFilters(tabIds, selectedTab)
        val filtered = requests.filter {
            it.received == received && when (selectedTab) {
                0 -> it.request.status == RequestStatus.PENDING
                1 -> it.request.status == RequestStatus.ACCEPTED
                else -> !it.request.status.isActive
            }
        }
        val direction = requests.filter { it.received == received }
        val labels = intArrayOf(R.string.rota_pending, R.string.rota_accepted, R.string.TextFinished)
        val counts = intArrayOf(direction.count { it.request.status == RequestStatus.PENDING },
            direction.count { it.request.status == RequestStatus.ACCEPTED },
            direction.count { !it.request.status.isActive })
        tabIds.forEachIndexed { index, id ->
            findViewById<TextView>(id).text = getString(R.string.rota_request_tab_count,
                getString(labels[index]), counts[index])
        }
        adapter.updateRequests(filtered)
        findViewById<View>(R.id.requestsEmpty).visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun updateFilters(ids: IntArray, selected: Int) {
        ids.forEachIndexed { index, id ->
            val chip = findViewById<View>(id)
            chip.setBackgroundResource(if (index == selected) R.drawable.bg_pill_on else R.drawable.bg_pill)
            val color = ContextCompat.getColor(this, if (index == selected) R.color.rota_white else R.color.rota_gray)
            if (chip is TextView) chip.setTextColor(color)
            else if (chip is android.view.ViewGroup) {
                for (childIndex in 0 until chip.childCount) {
                    when (val child = chip.getChildAt(childIndex)) {
                        is TextView -> child.setTextColor(color)
                        is android.widget.ImageView -> child.setColorFilter(color)
                    }
                }
            }
        }
    }

    private fun confirmDecision(id: String, status: RequestStatus) {
        if (saving) return
        val (title, message, action) = when (status) {
            RequestStatus.ACCEPTED -> Triple(R.string.rota_accept_question, R.string.rota_accept_message, R.string.TextAccept)
            RequestStatus.REJECTED -> Triple(R.string.rota_reject_question, R.string.rota_reject_message, R.string.TextReject)
            RequestStatus.CANCELLED -> Triple(R.string.rota_cancel_question, R.string.rota_cancel_message, R.string.rota_cancel_confirm)
            else -> return
        }
        DialogUtil.confirm(this, title, message, action, destructive = status != RequestStatus.ACCEPTED) {
            if (!saving) saveDecision(id, status)
        }
    }

    private fun saveDecision(id: String, status: RequestStatus) {
        saving = true
        lifecycleScope.launch {
            try {
                viewModel.updateRequest(id, status)
                selectedTab = if (status == RequestStatus.ACCEPTED) 1 else 2
                showRequests()
                NoticeUtil.show(this@RequestsActivity, when (status) {
                    RequestStatus.ACCEPTED -> R.string.TextRequestAccepted
                    RequestStatus.CANCELLED -> R.string.TextRequestCancelled
                    else -> R.string.TextRequestRejected
                }, NoticeUtil.Type.SUCCESS)
            } catch (error: RequestValidationException) {
                NoticeUtil.show(this@RequestsActivity, RequestUi.errorLabel(error.error), NoticeUtil.Type.ERROR)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                NoticeUtil.show(this@RequestsActivity, R.string.TextSaveError, NoticeUtil.Type.ERROR)
            } finally {
                saving = false
            }
        }
    }

    private fun openChat(id: String) {
        startActivity(Intent(this, ChatActivity::class.java).putExtra(ChatActivity.EXTRA_REQUEST_ID, id))
    }
}
