package com.example.barradenavegacion.data.models

data class Chat(
    val chatId: String = "",
    val participants: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L,
    val lastMessageSender: String = "",
    val unreadCount: Int = 0,
    val otherUserName: String = "",
    val otherUserPhoto: String = ""
)
