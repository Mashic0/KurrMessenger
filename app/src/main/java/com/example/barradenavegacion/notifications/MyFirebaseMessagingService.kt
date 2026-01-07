package com.example.barradenavegacion.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.barradenavegacion.MainActivity
import com.example.barradenavegacion.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val CHANNEL_ID = "chat_messages_channel"
        private const val TAG = "FCMService"
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(TAG, "🔔 Mensaje recibido de: ${message.from}")
        Log.d(TAG, "Data: ${message.data}")
        Log.d(TAG, "Notification: ${message.notification?.title} - ${message.notification?.body}")

        // 🔴 VALIDACIÓN 1: Verificar si hay datos
        val data = message.data
        if (data.isEmpty() && message.notification == null) {
            Log.d(TAG, "Mensaje sin datos ni notificación, ignorando")
            return
        }

        val senderId = data["senderId"]
        val chatId = data["chatId"]
        val senderName = data["senderName"]

        // 🔴 VALIDACIÓN 2: Verificar que no sea un mensaje propio
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUid != null && senderId == currentUid) {
            Log.d(TAG, "Mensaje propio, no mostrar notificación")
            return
        }

        // 🔴 VALIDACIÓN 3: Usar notification o data
        val title = message.notification?.title ?: senderName ?: "Nuevo mensaje"
        val body = message.notification?.body ?: data["body"] ?: "Tienes un nuevo mensaje"

        Log.d(TAG, "Mostrando notificación: $title - $body")
        showNotification(title, body, chatId)
    }

    private fun showNotification(title: String, body: String, chatId: String?) {
        createNotificationChannel()

        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("chatId", chatId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_baseline_chat)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setGroup(chatId)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)

        Log.d(TAG, "Notificación mostrada correctamente")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Mensajes de Chat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de mensajes"
                enableVibration(true)
                enableLights(true)
            }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Nuevo token FCM: $token")

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .update("fcmToken", token)
            .addOnSuccessListener {
                Log.d(TAG, "Token FCM actualizado en Firestore")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error al actualizar token FCM", e)
            }
    }
}