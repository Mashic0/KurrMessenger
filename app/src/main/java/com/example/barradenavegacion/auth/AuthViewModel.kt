package com.example.barradenavegacion.auth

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
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val repository = UserRepository()
    private val storage = FirebaseStorage.getInstance().reference
    private val db = FirebaseFirestore.getInstance()

    private val prefsManager = SharedPreferencesManager(
        application.getSharedPreferences(
            application.getString(R.string.prefs_file),
            MODE_PRIVATE
        )
    )

    private val _registerStatus = MutableLiveData<Boolean>()
    val registerStatus: LiveData<Boolean> get() = _registerStatus

    private val _loginStatus = MutableLiveData<Boolean>()
    val loginStatus: LiveData<Boolean> get() = _loginStatus

    private val _needsPassword = MutableLiveData<GoogleSignInAccount>()
    val needsPassword: LiveData<GoogleSignInAccount> get() = _needsPassword

    private val _passwordChangeStatus = MutableLiveData<Boolean>()
    val passwordChangeStatus: LiveData<Boolean> get() = _passwordChangeStatus

    fun registerUser(
        firstName: String,
        lastName: String,
        mail: String,
        password: String,
        birthday: String,
        imageUri: Uri?
    ) {
        auth.createUserWithEmailAndPassword(mail, password)
            .addOnSuccessListener { result ->
                val uid = result.user!!.uid

                if (imageUri != null) {
                    uploadImage(uid, imageUri) { imageUrl ->
                        saveUser(uid, firstName, lastName, mail, birthday, imageUrl)
                    }
                } else {
                    saveUser(uid, firstName, lastName, mail, birthday, "")
                }
            }
            .addOnFailureListener {
                _registerStatus.value = false
            }
    }

    private fun uploadImage(uid: String, uri: Uri, onComplete: (String) -> Unit) {
        val ref = storage.child("profile_images/$uid.jpg")
        ref.putFile(uri)
            .continueWithTask { ref.downloadUrl }
            .addOnSuccessListener { onComplete(it.toString()) }
            .addOnFailureListener { _registerStatus.value = false }
    }

    private fun saveUser(
        uid: String,
        firstName: String,
        lastName: String,
        mail: String,
        birthday: String,
        imageUrl: String
    ) {
        getFcmToken { fcmToken ->
            val user = User(
                firstName,
                lastName,
                mail,
                birthday,
                imageUrl,
                ProviderType.BASIC.name,
                isOnline = true,
                fcmToken = fcmToken
            )

            repository.saveUser(user, uid) { success ->
                if (success) {
                    prefsManager.saveUser(user)
                    prefsManager.saveUID(uid)
                }
                _registerStatus.value = success
            }
        }
    }

    fun loginWithEmail(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val uid = auth.currentUser!!.uid
                updateUserOnlineStatus(uid, true)
                updateFcmToken(uid)
                loadUserData(uid, ProviderType.BASIC)
            }
            .addOnFailureListener {
                _loginStatus.value = false
            }
    }

    fun firebaseAuthWithGoogle(account: GoogleSignInAccount) {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)

        auth.signInWithCredential(credential)
            .addOnSuccessListener {
                val uid = auth.currentUser!!.uid

                // Verificar si es la primera vez que se conecta
                repository.getUser(uid) { existingUser ->
                    if (existingUser == null) {
                        // Primera vez - solicitar contraseña
                        _needsPassword.value = account
                    } else {
                        // Usuario existente
                        updateUserOnlineStatus(uid, true)
                        updateFcmToken(uid)
                        prefsManager.saveUser(existingUser)
                        prefsManager.saveUID(uid)
                        _loginStatus.value = true
                    }
                }
            }
            .addOnFailureListener {
                _loginStatus.value = false
            }
    }

    fun completeGoogleSignInWithPassword(account: GoogleSignInAccount, password: String) {
        val uid = auth.currentUser?.uid ?: return
        val email = account.email ?: return

        // Vincular email/password con la cuenta de Google
        val credential = EmailAuthProvider.getCredential(email, password)

        auth.currentUser?.linkWithCredential(credential)
            ?.addOnSuccessListener {
                getFcmToken { fcmToken ->
                    val user = User(
                        firstName = account.givenName ?: "",
                        lastName = account.familyName ?: "",
                        mail = email,
                        birthday = "",
                        urlPhoto = account.photoUrl?.toString() ?: "",
                        provider = ProviderType.GOOGLE.name,
                        isOnline = true,
                        fcmToken = fcmToken
                    )

                    repository.saveUser(user, uid) { success ->
                        if (success) {
                            prefsManager.saveUser(user)
                            prefsManager.saveUID(uid)
                        }
                        _loginStatus.value = success
                    }
                }
            }
            ?.addOnFailureListener {
                _loginStatus.value = false
            }
    }

    private fun loadUserData(uid: String, provider: ProviderType) {
        repository.getUser(uid) { user ->
            if (user != null) {
                prefsManager.saveUser(user.copy(provider = provider.name, isOnline = true))
                prefsManager.saveUID(uid)
                _loginStatus.value = true
            } else {
                _loginStatus.value = false
            }
        }
    }

    fun hasActiveSession(): Boolean =
        prefsManager.getUID() != null

    fun logout() {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            updateUserOnlineStatus(uid, false)
        }
        auth.signOut()
        prefsManager.clearAll()
    }

    fun changePassword(oldPassword: String, newPassword: String) {
        val user = auth.currentUser
        val email = user?.email

        if (user == null || email == null) {
            _passwordChangeStatus.value = false
            return
        }

        // Reautenticar usuario
        val credential = EmailAuthProvider.getCredential(email, oldPassword)

        user.reauthenticate(credential)
            .addOnSuccessListener {
                // Cambiar contraseña
                user.updatePassword(newPassword)
                    .addOnSuccessListener {
                        _passwordChangeStatus.value = true
                    }
                    .addOnFailureListener {
                        _passwordChangeStatus.value = false
                    }
            }
            .addOnFailureListener {
                _passwordChangeStatus.value = false
            }
    }

    private fun updateUserOnlineStatus(uid: String, isOnline: Boolean) {
        db.collection("users").document(uid)
            .update("isOnline", isOnline)
    }

    private fun updateFcmToken(uid: String) {
        getFcmToken { token ->
            db.collection("users").document(uid)
                .update("fcmToken", token)
        }
    }

    private fun getFcmToken(onComplete: (String) -> Unit) {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                onComplete(token)
            }
            .addOnFailureListener {
                onComplete("")
            }
    }
}