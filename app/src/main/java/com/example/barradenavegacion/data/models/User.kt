package com.example.barradenavegacion.data.models

data class User(
    val firstName: String = "",
    val lastName: String = "",
    val mail: String = "",
    val birthday: String = "",
    val urlPhoto: String = "",
    val provider: String = "",
    val isOnline: Boolean = false,
    val fcmToken: String = ""
)