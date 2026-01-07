package com.example.barradenavegacion.contacts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.barradenavegacion.R
import com.example.barradenavegacion.data.models.User
import de.hdodenhof.circleimageview.CircleImageView

class ContactAdapter(
    private val contacts: List<User>,
    private val contactsUids: List<String>,
    private val onContactClick: (User, String) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    inner class ContactViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvNameProfile)
        val ivPhoto: CircleImageView = view.findViewById(R.id.ivProfilePicture)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        val contactUid = contactsUids[position]

        holder.tvName.text = "${contact.firstName} ${contact.lastName}"

        if (contact.urlPhoto.isNotEmpty()) {
            Glide.with(holder.itemView)
                .load(contact.urlPhoto)
                .into(holder.ivPhoto)
        }

        holder.itemView.setOnClickListener {
            onContactClick(contact, contactUid)
        }
    }

    override fun getItemCount(): Int = contacts.size
}