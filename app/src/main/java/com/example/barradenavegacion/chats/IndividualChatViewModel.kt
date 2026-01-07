package com.example.barradenavegacion.chats

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.barradenavegacion.data.models.Message
import com.example.barradenavegacion.data.models.User
import com.example.barradenavegacion.data.remote.repository.ChatRepository
import com.example.barradenavegacion.data.remote.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage

class IndividualChatViewModel : ViewModel() {

    private val repository = ChatRepository()
    private val userRepository = UserRepository()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private var statusListener: ListenerRegistration? = null

    private val _messages = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> = _messages

    private val _userStatus = MutableLiveData<Boolean>()
    val userStatus: LiveData<Boolean> = _userStatus

    private val _userInfo = MutableLiveData<User>()
    val userInfo: LiveData<User> = _userInfo

    fun loadMessages(chatId: String) {
        repository.getMessages(chatId) {
            _messages.postValue(it)
        }
    }

    fun sendMessage(chatId: String, senderId: String, receiverId: String, text: String) {
        repository.sendMessage(chatId, senderId, receiverId, text)
        // ❌ ELIMINADO - Ya no enviamos notificación manualmente
        // La Cloud Function se encargará de esto automáticamente
    }

    fun sendImageMessage(chatId: String, senderId: String, receiverId: String, imageUri: Uri) {
        val timestamp = System.currentTimeMillis()
        val imageRef = storage.reference.child("chat_images/$chatId/$timestamp.jpg")

        imageRef.putFile(imageUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    task.exception?.let { throw it }
                }
                imageRef.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                val message = hashMapOf(
                    "senderId" to senderId,
                    "receiverId" to receiverId, // 🔴 AGREGADO - Necesario para la Cloud Function
                    "imageUrl" to downloadUri.toString(),
                    "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )

                db.collection("chats").document(chatId)
                    .collection("messages")
                    .add(message)

                db.collection("chats").document(chatId)
                    .update(
                        mapOf(
                            "lastMessage" to "📷 Imagen",
                            "lastMessageTime" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                            "lastMessageSender" to senderId,
                            "unreadCount_$receiverId" to com.google.firebase.firestore.FieldValue.increment(1)
                        )
                    )

                // ❌ ELIMINADO - Ya no enviamos notificación manualmente
            }
    }

    fun loadUserInfo(uid: String) {
        userRepository.getUser(uid) { user ->
            if (user != null) {
                _userInfo.postValue(user)
            }
        }
    }

    fun listenToUserStatus(uid: String) {
        statusListener = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, _ ->
                val isOnline = snapshot?.getBoolean("isOnline") ?: false
                _userStatus.postValue(isOnline)
            }
    }

    fun setUserOnline(isOnline: Boolean) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        db.collection("users").document(uid)
            .update("isOnline", isOnline)
    }

    fun markMessagesAsRead(chatId: String, myUid: String) {
        db.collection("chats").document(chatId)
            .update("unreadCount_$myUid", 0)
    }

    override fun onCleared() {
        super.onCleared()
        statusListener?.remove()
    }
}