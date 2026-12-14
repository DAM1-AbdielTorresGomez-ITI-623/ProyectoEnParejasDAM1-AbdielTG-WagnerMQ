package cr.ac.utn.rota

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.rota.util.AvatarUtil
import cr.ac.utn.rota.util.NavigationUtil
import cr.ac.utn.rota.util.NoticeUtil
import cr.ac.utn.rota.util.RequestTimeUtil
import cr.ac.utn.rota.viewmodel.ChatViewModel
import cr.ac.utn.rota.viewmodel.RequestValidationException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {
    private val viewModel by viewModels<ChatViewModel> { ChatViewModel.Factory(application) }
    private lateinit var input: EditText
    private lateinit var send: View
    private var ready = false
    private var sending = false

    companion object {
        const val EXTRA_REQUEST_ID = "request_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!NavigationUtil.requireSession(this)) return
        setContentView(R.layout.activity_chat)
        NavigationUtil.applyInsets(this)
        val requestId = intent.getStringExtra(EXTRA_REQUEST_ID)
        val userId = viewModel.activeUserId
        if (requestId == null || userId == null) {
            finish()
            return
        }
        input = findViewById(R.id.inputChatMessage)
        send = findViewById(R.id.actionSendMessage)
        val list = findViewById<RecyclerView>(R.id.chatMessagesList)
        val adapter = ChatMessageAdapter(emptyList(), userId)
        list.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        list.adapter = adapter
        findViewById<View>(R.id.actionBack).setOnClickListener { finish() }
        send.setOnClickListener { sendMessage(requestId) }
        input.doAfterTextChanged { input.error = null; updateSend() }
        input.isEnabled = false
        updateSend()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    val details = viewModel.getConversation(requestId)
                    AvatarUtil.bind(findViewById<ImageView>(R.id.chatAvatar), details.otherUser.photoUrl)
                    findViewById<TextView>(R.id.chatUser).text = RequestTimeUtil.firstName(details.otherUser)
                    findViewById<TextView>(R.id.chatItem).text = details.item.title
                    ready = details.request.status.isActive
                    updateComposer()
                    updateSend()
                    var previousIds = emptyList<String>()
                    var firstLoad = true
                    viewModel.getMessages(requestId).collect {
                        ready = viewModel.getConversation(requestId).request.status.isActive
                        updateComposer()
                        updateSend()
                        val ids = it.map { message -> message.id }
                        val atBottom = !list.canScrollVertically(1)
                        val newOwnMessage = it.lastOrNull()?.let { message ->
                            message.senderId == userId && message.id !in previousIds
                        } == true
                        adapter.updateMessages(it)
                        findViewById<View>(R.id.chatEmpty).visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
                        if (it.isNotEmpty() && (firstLoad || newOwnMessage || (atBottom && ids != previousIds))) {
                            list.scrollToPosition(it.lastIndex)
                        }
                        previousIds = ids
                        firstLoad = false
                        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                            viewModel.markMessagesRead(requestId, it)
                        }
                    }
                } catch (error: RequestValidationException) {
                    ready = false
                    updateComposer()
                    updateSend()
                    NoticeUtil.show(this@ChatActivity, RequestUi.errorLabel(error.error), NoticeUtil.Type.ERROR)
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    NoticeUtil.show(this@ChatActivity, R.string.rota_load_error, NoticeUtil.Type.ERROR)
                }
            }
        }
    }

    private fun updateComposer() {
        input.isEnabled = ready
        input.setHint(if (ready) R.string.TextTypeMessage else R.string.rota_chat_read_only)
    }

    private fun updateSend() {
        send.isEnabled = ready && !sending && input.text.isNotBlank()
        send.alpha = if (send.isEnabled) 1f else 0.5f
    }

    private fun sendMessage(requestId: String) {
        if (!ready || sending) return
        val text = input.text.toString()
        if (text.isBlank() || text.length > ChatViewModel.MAX_MESSAGE_LENGTH) {
            input.error = getString(R.string.rota_message_invalid)
            return
        }
        sending = true
        updateSend()
        lifecycleScope.launch {
            try {
                viewModel.sendMessage(requestId, text)
                if (input.text.toString() == text) input.setText("")
            } catch (error: RequestValidationException) {
                NoticeUtil.show(this@ChatActivity, RequestUi.errorLabel(error.error), NoticeUtil.Type.ERROR)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                NoticeUtil.show(this@ChatActivity, R.string.rota_message_error, NoticeUtil.Type.ERROR)
            } finally {
                sending = false
                updateSend()
            }
        }
    }
}
