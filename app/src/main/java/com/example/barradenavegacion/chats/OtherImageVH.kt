package com.example.barradenavegacion.chats

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.barradenavegacion.ExtraFunctions
import com.example.barradenavegacion.R
import com.example.barradenavegacion.data.models.Message

class OtherImageVH(view: View) : RecyclerView.ViewHolder(view) {
    private val ivMessage: ImageView = view.findViewById(R.id.ivMessage)
    private val tvTime: TextView = view.findViewById(R.id.tvMessageTime)

    fun bind(message: Message) {
        message.imageUrl?.let { url ->
            Glide.with(itemView.context)
                .load(url)
                .into(ivMessage)
        }
        tvTime.text = ExtraFunctions().formatTime(message.timestamp)
    }
}