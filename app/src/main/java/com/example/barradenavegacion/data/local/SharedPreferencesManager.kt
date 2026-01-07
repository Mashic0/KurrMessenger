package com.example.barradenavegacion.data.local

import android.content.SharedPreferences
import com.example.barradenavegacion.data.models.User

class SharedPreferencesManager(private val prefs: SharedPreferences) {

    //=====================================Session===================================================

    fun saveUID(uid: String) {
        prefs.edit().putString(KEY_UID, uid).apply()
    }

    fun getUID(): String? =
        prefs.getString(KEY_UID, null)

    fun saveProvider(provider: String) {
        prefs.edit().putString(KEY_PROVIDER, provider).apply()
    }

    fun getProvider(): String? =
        prefs.getString(KEY_PROVIDER, null)

    fun clearSession() {
        prefs.edit()
            .remove(KEY_UID)
            .remove(KEY_PROVIDER)
            .apply()
    }

    //============================================User==============================================
    fun getUser(): User {
        return User (
            firstName = prefs.getString("FIRST_NAME", "") ?: "",
            lastName = prefs.getString("LAST_NAME", "") ?: "",
            mail = prefs.getString("EMAIL", "") ?: "",
            birthday = prefs.getString("BIRTHDAY", "") ?: "",
            urlPhoto = prefs.getString("URL_PHOTO", "") ?: "",
            provider = prefs.getString("PROVIDER", "") ?: ""
        )
    }

    fun saveUser(user: User) {
        prefs.edit().apply() {
            putString("FIRST_NAME", user.firstName)
            putString("LAST_NAME", user.lastName)
            putString("EMAIL", user.mail)
            putString("BIRTHDAY", user.birthday)
            putString("URL_PHOTO", user.urlPhoto)
            putString("PROVIDER", user.provider)
            apply()
        }
    }

    fun clearUser() {
        prefs.edit()
            .remove(KEY_FIRST_NAME)
            .remove(KEY_LAST_NAME)
            .remove(KEY_EMAIL)
            .remove(KEY_BIRTHDAY)
            .remove(KEY_URL_PHOTO)
            .apply()
    }

    //==========================================LogOut==============================================

    fun clearAll() {
        clearSession()
        clearUser()
    }

    companion object {
        private const val KEY_UID = "UID"
        private const val KEY_PROVIDER = "PROVIDER"

        private const val KEY_FIRST_NAME = "FIRST_NAME"
        private const val KEY_LAST_NAME = "LAST_NAME"
        private const val KEY_EMAIL = "EMAIL"
        private const val KEY_BIRTHDAY = "BIRTHDAY"
        private const val KEY_URL_PHOTO = "URL_PHOTO"
    }

}