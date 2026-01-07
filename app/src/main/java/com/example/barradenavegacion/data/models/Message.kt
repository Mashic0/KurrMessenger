package com.example.barradenavegacion.data.models

data class Message(
    val id: String = "",
    val senderId: String = "",
    val text: String? = null,
    val imageUrl: String? = null,
    val timestamp: Long = 0L
)

