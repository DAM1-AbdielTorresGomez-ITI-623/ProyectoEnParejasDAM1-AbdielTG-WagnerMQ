package cr.ac.utn.rota

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.rota.domain.model.RequestDetails
import cr.ac.utn.rota.domain.model.RequestStatus
import cr.ac.utn.rota.util.AvatarUtil
import cr.ac.utn.rota.util.RequestTimeUtil

class RequestAdapter(private var requests: List<RequestDetails>,
                     private val onDecision: (String, RequestStatus) -> Unit,
                     private val onChat: (String) -> Unit): RecyclerView.Adapter<RequestViewHolder>() {
    override fun getItemViewType(position: Int): Int {
        val details = requests[position]
        return if (details.received && details.request.status == RequestStatus.PENDING)
            R.layout.view_request_received_item else R.layout.view_request_sent_item
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return RequestViewHolder(view)
    }

    override fun getItemCount(): Int = requests.size

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        holder.bind(requests[position], onDecision, onChat)
    }

    fun updateRequests(values: List<RequestDetails>) {
        requests = values
        notifyDataSetChanged()
    }
}

class RequestViewHolder(view: View): RecyclerView.ViewHolder(view) {
    private val title = view.findViewById<TextView>(R.id.requestTitle)
    private val user = view.findViewById<TextView>(R.id.requestUser)
    private val avatar = view.findViewById<ImageView>(R.id.requestAvatar)
    private val time = view.findViewById<TextView>(R.id.requestTime)
    private val timeIcon: ImageView? = view.findViewById(R.id.requestTimeIcon)
    private val description: TextView? = view.findViewById(R.id.requestDescription)
    private val image = view.findViewById<ImageView>(R.id.requestImage)
    private val actions = view.findViewById<View>(R.id.requestActions)
    private val accept: View? = view.findViewById(R.id.requestAccept)
    private val reject: View = view.findViewById(R.id.requestCancel)
    private val rejectLabel: TextView? = view.findViewById(R.id.requestCancelLabel)
    private val chat: View = view.findViewById(R.id.requestChat)

    fun bind(details: RequestDetails, onDecision: (String, RequestStatus) -> Unit,
             onChat: (String) -> Unit) {
        val request = details.request
        title.text = details.item.title
        user.text = RequestTimeUtil.firstName(details.otherUser)
        AvatarUtil.bind(avatar, details.otherUser.photoUrl)
        time.text = RequestTimeUtil.requestTime(itemView.context, request)
        timeIcon?.apply {
            visibility = View.VISIBLE
            setImageResource(if (request.status.isActive)
                R.drawable.ic_rota_clock else R.drawable.ic_rota_calendar)
        }
        ItemUi.bindPhoto(image)
        description?.apply {
            text = details.firstReceiverMessage.orEmpty()
            visibility = if (details.received && request.status == RequestStatus.PENDING && !text.isNullOrBlank())
                View.VISIBLE else View.GONE
        }
        val canAccept = details.received && request.status == RequestStatus.PENDING
        actions.visibility = View.VISIBLE
        accept?.visibility = if (canAccept) View.VISIBLE else View.GONE
        reject.visibility = if (request.status.isActive) View.VISIBLE else View.GONE
        rejectLabel?.setText(if (details.received) R.string.TextReject else R.string.TextCancel)
        chat.visibility = View.VISIBLE
        if (accept == null) {
            val params = chat.layoutParams as LinearLayout.LayoutParams
            params.width = if (request.status.isActive) 0 else
                (135 * itemView.resources.displayMetrics.density).toInt()
            params.weight = if (request.status.isActive) 1f else 0f
            chat.layoutParams = params
        }
        accept?.setOnClickListener(if (canAccept) View.OnClickListener {
            onDecision(request.id, RequestStatus.ACCEPTED)
        } else null)
        reject.setOnClickListener(if (request.status.isActive) View.OnClickListener {
            onDecision(request.id, if (details.received) RequestStatus.REJECTED else RequestStatus.CANCELLED)
        } else null)
        chat.setOnClickListener { onChat(request.id) }
    }
}
