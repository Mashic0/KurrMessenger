package com.example.barradenavegacion.data.remote.repository

import com.example.barradenavegacion.data.models.Chat
import com.example.barradenavegacion.data.models.Message
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatRepository {

    private val db = FirebaseFirestore.getInstance()

    fun getChatsForUser(
        uid: String,
        onResult: (List<Chat>) -> Unit
    ) {
        db.collection("chats")
            .whereArrayContains("participants", uid)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }

                val chats = snapshot.documents.map { doc ->
                    Chat(
                        chatId = doc.id,
                        participants = doc.get("participants") as? List<String> ?: emptyList(),
                        lastMessage = doc.getString("lastMessage") ?: "",
                        lastMessageTime = doc.getTimestamp("lastMessageTime")?.toDate()?.time ?: 0L,
                        lastMessageSender = doc.getString("lastMessageSender") ?: "",
                        unreadCount = doc.getLong("unreadCount_$uid")?.toInt() ?: 0
                    )
                }

                onResult(chats)
            }
    }

    fun getMessages(
        chatId: String,
        onResult: (List<Message>) -> Unit
    ) {
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, _ ->
                val messages = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Message(
                            id = doc.id,
                            senderId = doc.getString("senderId") ?: "",
                            text = doc.getString("text"),
                            imageUrl = doc.getString("imageUrl"),
                            timestamp = doc.getTimestamp("timestamp")?.toDate()?.time ?: 0L
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                onResult(messages)
            }
    }

    fun sendMessage(
        chatId: String,
        senderId: String,
        receiverId: String,
        text: String
    ) {
        // 🔴 AGREGADO receiverId en el mensaje
        val message = hashMapOf(
            "senderId" to senderId,
            "receiverId" to receiverId, // Necesario para la Cloud Function
            "text" to text,
            "timestamp" to FieldValue.serverTimestamp()
        )

        android.util.Log.d("ChatRepo", "📤 Enviando mensaje:")
        android.util.Log.d("ChatRepo", "  Chat ID: $chatId")
        android.util.Log.d("ChatRepo", "  Sender: $senderId")
        android.util.Log.d("ChatRepo", "  Receiver: $receiverId")
        android.util.Log.d("ChatRepo", "  Text: $text")

        val chatRef = db.collection("chats").document(chatId)

        chatRef.collection("messages").add(message)
            .addOnSuccessListener { docRef ->
                android.util.Log.d("ChatRepo", "✅ Mensaje guardado con ID: ${docRef.id}")
            }
            .addOnFailureListener { e ->
                android.util.Log.e("ChatRepo", "❌ Error guardando mensaje", e)
            }

        chatRef.update(
            mapOf(
                "lastMessage" to text,
                "lastMessageTime" to FieldValue.serverTimestamp(),
                "lastMessageSender" to senderId,
                "unreadCount_$receiverId" to FieldValue.increment(1)
            )
        )
            .addOnSuccessListener {
                android.util.Log.d("ChatRepo", "✅ Chat actualizado")
            }
            .addOnFailureListener { e ->
                android.util.Log.e("ChatRepo", "❌ Error actualizando chat", e)
            }
    }
}