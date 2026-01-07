package com.example.barradenavegacion.chats

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.barradenavegacion.data.models.Chat
import com.example.barradenavegacion.data.remote.repository.ChatRepository
import com.example.barradenavegacion.data.remote.repository.UserRepository

class ChatsViewModel : ViewModel() {

    private val chatRepository = ChatRepository()
    private val userRepository = UserRepository()

    private val _chats = MutableLiveData<List<Chat>>()
    val chats: LiveData<List<Chat>> = _chats

    fun loadChats(uid: String) {
        chatRepository.getChatsForUser(uid) { chatsList ->

            if (chatsList.isEmpty()) {
                _chats.postValue(emptyList())
                return@getChatsForUser
            }

            val updatedChats = mutableListOf<Chat>()
            var processed = 0

            chatsList.forEach { chat ->
                val otherUid = chat.participants.firstOrNull { it != uid }

                if (otherUid == null) {
                    updatedChats.add(chat)
                    processed++
                    checkFinished(processed, chatsList.size, updatedChats)
                    return@forEach
                }

                userRepository.getUser(otherUid) { user ->
                    val updatedChat =
                        if (user != null) {
                            chat.copy(
                                otherUserName = "${user.firstName} ${user.lastName}",
                                otherUserPhoto = user.urlPhoto
                            )
                        } else {
                            chat
                        }

                    updatedChats.add(updatedChat)
                    processed++
                    checkFinished(processed, chatsList.size, updatedChats)
                }
            }
        }
    }

    private fun checkFinished(
        processed: Int,
        total: Int,
        chats: MutableList<Chat>
    ) {
        if (processed == total) {
            _chats.postValue(
                chats.sortedByDescending { it.lastMessageTime }
            )
        }
    }
}
