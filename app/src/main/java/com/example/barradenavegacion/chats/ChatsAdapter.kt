package com.example.barradenavegacion.chats

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.barradenavegacion.ExtraFunctions
import com.example.barradenavegacion.R
import com.example.barradenavegacion.data.models.Chat
import de.hdodenhof.circleimageview.CircleImageView

class ChatsAdapter(
    private val chats: List<Chat>,
    private val onChatClick: (Chat) -> Unit
) : RecyclerView.Adapter<ChatsAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvNameProfile)
        val tvLastMessage: TextView = view.findViewById(R.id.tvLastMessage)
        val tvLastMessageTime: TextView = view.findViewById(R.id.tvLastMessageTime)
        val tvBadge: TextView = view.findViewById(R.id.tvBadge)
        val ivPhoto: CircleImageView = view.findViewById(R.id.ivProfilePicture)
        val badgeContainer: FrameLayout = view.findViewById(R.id.badgeContainer)

        fun bind(chat: Chat) {
            tvName.text = chat.otherUserName
            tvLastMessage.text = chat.lastMessage
            tvLastMessageTime.text = ExtraFunctions().formatTime(chat.lastMessageTime)

            if (chat.unreadCount > 0) {
                badgeContainer.visibility = View.VISIBLE
                tvBadge.text = chat.unreadCount.toString()
            } else {
                badgeContainer.visibility = View.GONE
            }

            if (chat.otherUserPhoto.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(chat.otherUserPhoto)
                    .into(ivPhoto)
            }

            itemView.setOnClickListener {
                onChatClick(chat)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_chat, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(chats[position])
    }

    override fun getItemCount() = chats.size
}