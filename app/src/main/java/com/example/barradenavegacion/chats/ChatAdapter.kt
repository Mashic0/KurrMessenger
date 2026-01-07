package com.example.barradenavegacion.chats

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.barradenavegacion.R
import com.example.barradenavegacion.data.models.Message

class ChatAdapter(
    private val myUid: String
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val messages = mutableListOf<Message>()

    companion object {
        const val OWN_TEXT = 1
        const val OTHER_TEXT = 2
        const val OWN_IMAGE = 3
        const val OTHER_IMAGE = 4
    }

    fun submitList(list: List<Message>) {
        messages.clear()
        messages.addAll(list)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        val msg = messages[position]
        return when {
            msg.senderId == myUid && msg.imageUrl != null -> OWN_IMAGE
            msg.senderId == myUid -> OWN_TEXT
            msg.imageUrl != null -> OTHER_IMAGE
            else -> OTHER_TEXT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            OWN_TEXT -> OwnTextVH(inflater.inflate(R.layout.item_own_text, parent, false))
            OTHER_TEXT -> OtherTextVH(inflater.inflate(R.layout.item_received_text, parent, false))
            OWN_IMAGE -> OwnImageVH(inflater.inflate(R.layout.item_own_image, parent, false))
            else -> OtherImageVH(inflater.inflate(R.layout.item_received_image, parent, false))
        }
    }

    override fun getItemCount() = messages.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        when (holder) {
            is OwnTextVH -> holder.bind(msg)
            is OtherTextVH -> holder.bind(msg)
            is OwnImageVH -> holder.bind(msg)
            is OtherImageVH -> holder.bind(msg)
        }
    }
}