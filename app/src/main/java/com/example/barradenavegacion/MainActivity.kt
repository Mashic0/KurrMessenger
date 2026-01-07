package com.example.barradenavegacion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import com.example.barradenavegacion.chats.ChatsFragment
import com.example.barradenavegacion.chats.IndividualChatFragment
import com.example.barradenavegacion.contacts.ContactsFragment
import com.example.barradenavegacion.profile.ProfileFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

enum class ProviderType {
    BASIC,
    GOOGLE
}

class MainActivity : AppCompatActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permiso concedido
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        requestNotificationPermission()

        updateFcmToken()
        setUserOnline(true)

        val bottomNavigationView: BottomNavigationView =
            findViewById(R.id.bottom_navigation)

        setCurrentFragment(ChatsFragment())

        bottomNavigationView.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.algorithm -> setCurrentFragment(ChatsFragment())
                R.id.course -> setCurrentFragment(ContactsFragment())
                R.id.profile -> setCurrentFragment(ProfileFragment())
            }
            true
        }

        handleNotificationIntent()
    }


    private fun setCurrentFragment(fragment: Fragment) =
        supportFragmentManager.beginTransaction().apply {
            replace(R.id.fragment_container, fragment)
            commit()
        }

    private fun setup(email: String, provider: String) {
        title = "Home"
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Ya tiene permiso
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    private fun updateFcmToken() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .update("fcmToken", token)
        }
    }

    private fun setUserOnline(isOnline: Boolean) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .update("isOnline", isOnline)
    }

    /*
    private fun handleNotificationIntent() {

        val chatId = intent.getStringExtra("chatId")
        val otherUid = intent.getStringExtra("otherUid")
        val otherUserName = intent.getStringExtra("otherUserName")
        if (chatId != null) {
            // Abrir el chat específico
            val fragment = IndividualChatFragment().apply {
                arguments = Bundle().apply {
                    putString("chatId", chatId)
                    putString("otherUid", otherUid)
                    putString("otherUserName", otherUserName)
                }
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        }
    }
     */

    private fun handleNotificationIntent() {
        val chatId = intent.getStringExtra("chatId") ?: return

        val fragment = IndividualChatFragment().apply {
            arguments = Bundle().apply {
                putString("chatId", chatId)
            }
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    override fun onResume() {
        super.onResume()
        setUserOnline(true)
    }

    override fun onPause() {
        super.onPause()
        setUserOnline(false)
    }

}