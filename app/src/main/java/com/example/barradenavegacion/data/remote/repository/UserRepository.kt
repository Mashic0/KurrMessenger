package com.example.barradenavegacion.data.remote.repository

import com.example.barradenavegacion.data.models.User
import com.google.firebase.firestore.FirebaseFirestore

class UserRepository {

    private val db = FirebaseFirestore.getInstance()

    public fun saveUser(user: User, uid: String, onComplete: (Boolean) -> Unit) {
        db.collection("users").document(uid)
            .set(user)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun getUser(uid: String, onComplete: (User?) -> Unit) {
        db.collection("users").document(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val user = snapshot.toObject(User::class.java)
                    onComplete(user)
                } else {
                    onComplete(null)
                }
            }
            .addOnFailureListener { onComplete(null) }
    }

    fun getAllUsers(onComplete: (List<User>) -> Unit) {
        db.collection("users")
            .get().addOnSuccessListener { querySnapshot ->
                val users = querySnapshot.documents.mapNotNull { it.toObject(User::class.java) }
                onComplete(users)
            }.addOnFailureListener { onComplete(emptyList()) }
    }

}