package com.example.barradenavegacion.chats

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.barradenavegacion.ExtraFunctions
import com.example.barradenavegacion.R
import com.example.barradenavegacion.data.models.Message

class OtherTextVH(view: View) : RecyclerView.ViewHolder(view) {
    private val tvMessage: TextView = view.findViewById(R.id.tvMessage)
    private val tvTime: TextView = view.findViewById(R.id.tvMessageTime)

    fun bind(message: Message) {
        tvMessage.text = message.text
        tvTime.text = ExtraFunctions().formatTime(message.timestamp)
    }
}