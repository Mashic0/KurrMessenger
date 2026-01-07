package com.example.barradenavegacion.contacts

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.barradenavegacion.data.models.User
import com.example.barradenavegacion.data.remote.repository.ChatRepository
import com.example.barradenavegacion.data.remote.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ContactsViewModel : ViewModel() {

    private val userRepository = UserRepository()
    private val chatRepository = ChatRepository()
    private val db = FirebaseFirestore.getInstance()

    private val _contacts = MutableLiveData<List<User>>()
    val contacts: LiveData<List<User>> get() = _contacts

    private val _contactsUids = MutableLiveData<List<String>>()
    val contactsUids: LiveData<List<String>> get() = _contactsUids

    fun loadContacts() {
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("users")
            .get()
            .addOnSuccessListener { snapshot ->
                val users = mutableListOf<User>()
                val uids = mutableListOf<String>()

                snapshot.documents.forEach { doc ->
                    if (doc.id != myUid) {
                        val user = doc.toObject(User::class.java)
                        if (user != null) {
                            users.add(user)
                            uids.add(doc.id)
                        }
                    }
                }

                _contacts.value = users
                _contactsUids.value = uids
            }
    }

    fun getOrCreateChat(myUid: String, otherUid: String, onComplete: (String) -> Unit) {
        // Primero buscar si ya existe un chat
        db.collection("chats")
            .whereArrayContains("participants", myUid)
            .get()
            .addOnSuccessListener { snapshot ->
                val existingChat = snapshot.documents.firstOrNull { doc ->
                    val participants = doc.get("participants") as? List<*>
                    participants?.contains(otherUid) == true
                }

                if (existingChat != null) {
                    onComplete(existingChat.id)
                } else {
                    // Crear nuevo chat
                    val newChat = hashMapOf(
                        "participants" to listOf(myUid, otherUid),
                        "lastMessage" to "",
                        "lastMessageTime" to System.currentTimeMillis(),
                        "lastMessageSender" to "",
                        "unreadCount_$myUid" to 0,
                        "unreadCount_$otherUid" to 0
                    )

                    db.collection("chats")
                        .add(newChat)
                        .addOnSuccessListener { docRef ->
                            onComplete(docRef.id)
                        }
                }
            }
    }
}