package cr.ac.utn.rota

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.rota.domain.model.Conversation
import cr.ac.utn.rota.util.NavigationUtil
import cr.ac.utn.rota.util.NoticeUtil
import cr.ac.utn.rota.util.RequestTimeUtil
import cr.ac.utn.rota.viewmodel.ChatViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MessagesActivity : AppCompatActivity() {
    private val viewModel by viewModels<ChatViewModel> { ChatViewModel.Factory(application) }
    private lateinit var adapter: ConversationAdapter
    private lateinit var search: EditText
    private var conversations = emptyList<Conversation>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!NavigationUtil.requireSession(this)) return
        setContentView(R.layout.activity_messages)
        NavigationUtil.applyInsets(this)
        search = findViewById(R.id.inputSearchMessages)
        adapter = ConversationAdapter(emptyList()) { id ->
            startActivity(Intent(this, ChatActivity::class.java).putExtra(ChatActivity.EXTRA_REQUEST_ID, id))
        }
        findViewById<RecyclerView>(R.id.conversationsList).apply {
            layoutManager = LinearLayoutManager(this@MessagesActivity)
            adapter = this@MessagesActivity.adapter
        }
        search.doAfterTextChanged { showConversations() }
        NavigationUtil.bind(this)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    viewModel.getConversations().collect {
                        conversations = it
                        showConversations()
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    NoticeUtil.show(this@MessagesActivity, R.string.rota_load_error, NoticeUtil.Type.ERROR)
                }
            }
        }
    }

    private fun showConversations() {
        val query = search.text.toString().trim()
        val filtered = conversations.filter {
            RequestTimeUtil.firstName(it.details.otherUser).contains(query, true) || it.details.item.title.contains(query, true)
        }
        adapter.updateConversations(filtered)
        findViewById<android.widget.TextView>(R.id.conversationsEmpty).apply {
            setText(if (query.isEmpty()) R.string.TextNoConversations else R.string.TextNoResults)
            visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}
