package com.example.barradenavegacion.profile

import android.app.Application
import android.content.Context.MODE_PRIVATE
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.barradenavegacion.ProviderType
import com.example.barradenavegacion.R
import com.example.barradenavegacion.data.local.SharedPreferencesManager
import com.example.barradenavegacion.data.models.User
import com.example.barradenavegacion.data.remote.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage

class UserSharedViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserRepository()
    private val storage = FirebaseStorage.getInstance().reference

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> get() = _user

    private val _updateStatus = MutableLiveData<Boolean>()
    val updateStatus: LiveData<Boolean> get() = _updateStatus

    val uid: LiveData<String?> get() = _uid
    private val _uid = MutableLiveData<String?>()

    private val prefsManager = SharedPreferencesManager(
        application.getSharedPreferences(
            application.getString(R.string.prefs_file),
            MODE_PRIVATE
        )
    )

    init {
        _user.value = prefsManager.getUser()
        _uid.value = FirebaseAuth.getInstance().currentUser?.uid
    }

    private fun saveUser(
        firstName: String,
        lastName: String,
        mail: String,
        birthday: String,
        imageUrl: String,
        uid: String
    ) {
        val provider = _user.value?.provider ?: ProviderType.BASIC.name

        val updatedUser = User(
            firstName,
            lastName,
            mail,
            birthday,
            imageUrl,
            provider
        )

        repository.saveUser(updatedUser, uid) { success ->
            if (success) {
                prefsManager.saveUser(updatedUser)
                _user.value = updatedUser
            }
            _updateStatus.value = success
        }
    }

    fun updateUser(
        firstName: String,
        lastName: String,
        mail: String,
        birthday: String,
        imageUri: Uri?,
        uid: String
    ) {
        if (imageUri != null) {
            uploadImage(uid, imageUri) { imageUrl ->
                saveUser(firstName, lastName, mail, birthday, imageUrl, uid)
            }
        } else {
            saveUser(firstName, lastName, mail, birthday, _user.value?.urlPhoto ?: "", uid)
        }
    }

    private fun uploadImage(uid: String, uri: Uri, onComplete: (String) -> Unit) {
        val ref = storage.child("profile_images/$uid.jpg")
        ref.putFile(uri)
            .continueWithTask { ref.downloadUrl }
            .addOnSuccessListener { onComplete(it.toString()) }
            .addOnFailureListener { _updateStatus.value = false }
    }
}