package cr.ac.utn.rota

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.rota.domain.model.ChatMessage
import cr.ac.utn.rota.util.RequestTimeUtil

class ChatMessageAdapter(private var messages: List<ChatMessage>, private val userId: String): RecyclerView.Adapter<MessageViewHolder>() {
    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == userId) R.layout.view_message_sent
        else R.layout.view_message_received
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        return MessageViewHolder(LayoutInflater.from(parent.context).inflate(viewType, parent, false))
    }

    override fun getItemCount(): Int = messages.size

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    fun updateMessages(values: List<ChatMessage>) {
        messages = values
        notifyDataSetChanged()
    }
}

class MessageViewHolder(view: View): RecyclerView.ViewHolder(view) {
    private val text = view.findViewById<TextView>(R.id.bubbleText)
    private val time = view.findViewById<TextView>(R.id.bubbleTime)

    fun bind(message: ChatMessage) {
        text.text = message.text
        time.text = RequestTimeUtil.chatTime(itemView.context, message.sentAt)
    }
}
