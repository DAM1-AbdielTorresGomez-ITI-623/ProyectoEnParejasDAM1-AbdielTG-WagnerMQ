package cr.ac.utn.rota

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.rota.domain.model.Conversation
import cr.ac.utn.rota.util.AvatarUtil
import cr.ac.utn.rota.util.RequestTimeUtil

class ConversationAdapter(private var conversations: List<Conversation>,
                          private val onClick: (String) -> Unit): RecyclerView.Adapter<ConversationViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        return ConversationViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.view_conversation_item, parent, false))
    }

    override fun getItemCount(): Int = conversations.size

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        holder.bind(conversations[position], onClick)
    }

    fun updateConversations(values: List<Conversation>) {
        conversations = values
        notifyDataSetChanged()
    }
}

class ConversationViewHolder(view: View): RecyclerView.ViewHolder(view) {
    private val name = view.findViewById<TextView>(R.id.convName)
    private val avatar = view.findViewById<ImageView>(R.id.convAvatar)
    private val title = view.findViewById<TextView>(R.id.convTitle)
    private val snippet = view.findViewById<TextView>(R.id.convSnippet)
    private val time = view.findViewById<TextView>(R.id.convTime)
    private val image = view.findViewById<ImageView>(R.id.convImage)
    private val unread = view.findViewById<TextView>(R.id.convUnread)

    fun bind(conversation: Conversation, onClick: (String) -> Unit) {
        name.text = RequestTimeUtil.firstName(conversation.details.otherUser)
        AvatarUtil.bind(avatar, conversation.details.otherUser.photoUrl)
        title.text = conversation.details.item.title
        snippet.text = conversation.lastMessage?.text ?: itemView.context.getString(R.string.TextNoMessages)
        time.text = RequestTimeUtil.conversationTime(itemView.context,
            conversation.lastMessage?.sentAt ?: conversation.details.request.createdAt)
        unread.text = conversation.unreadCount.toString()
        unread.visibility = if (conversation.unreadCount > 0) View.VISIBLE else View.GONE
        ItemUi.bindPhoto(image)
        itemView.setOnClickListener { onClick(conversation.details.request.id) }
    }
}
