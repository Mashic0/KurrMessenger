const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { onRequest } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");

admin.initializeApp();

/**
 * 🔔 Notificación cuando se crea un mensaje
 */
exports.sendChatNotification = onDocumentCreated(
  "chats/{chatId}/messages/{messageId}",
  async (event) => {

    console.log("🔔 Cloud Function INICIADA");

    const snap = event.data;
    if (!snap) {
      console.log("❌ No hay snapshot");
      return;
    }

    const message = snap.data();
    if (!message) {
      console.log("❌ No hay mensaje");
      return;
    }

    const { senderId, receiverId, text } = message;

    if (!receiverId) {
      console.log("❌ Mensaje sin receiverId");
      return;
    }

    try {
      // 📤 Remitente
      const senderSnap = await admin
        .firestore()
        .collection("users")
        .doc(senderId)
        .get();

      if (!senderSnap.exists) {
        console.log("❌ Remitente no existe:", senderId);
        return;
      }

      const senderData = senderSnap.data();
      const senderName = `${senderData.firstName} ${senderData.lastName}`;

      // 📥 Receptor
      const receiverSnap = await admin
        .firestore()
        .collection("users")
        .doc(receiverId)
        .get();

      if (!receiverSnap.exists) {
        console.log("❌ Receptor no existe:", receiverId);
        return;
      }

      const token = receiverSnap.data().fcmToken;

      console.log("Token FCM:", token ? "Existe ✓" : "No existe ✗");

      if (!token) return;

      console.log("🚀 Enviando notificación...");

      await admin.messaging().send({
        token,
        notification: {
          title: senderName,
          body: text || "📷 Imagen"
        },
        data: {
          chatId: event.params.chatId,
          senderId: senderId,
          senderName: senderName
        },
        android: {
          priority: "high",
          notification: {
            sound: "default"
          }
        }
      });

      console.log("✅ Notificación enviada");

    } catch (error) {
      console.error("❌ Error enviando notificación:", error);
    }
  }
);

/**
 * 🧪 Endpoint HTTP para probar FCM
 */
exports.testNotification = onRequest(async (req, res) => {
  try {
    const receiverUid = req.body.receiverUid || req.query.receiverUid;
    const message = req.body.message || req.query.message || "Prueba";

    if (!receiverUid) {
      res.status(400).send("❌ Falta receiverUid");
      return;
    }

    const userSnap = await admin
      .firestore()
      .collection("users")
      .doc(receiverUid)
      .get();

    if (!userSnap.exists) {
      res.status(404).send("❌ Usuario no encontrado");
      return;
    }

    const token = userSnap.data().fcmToken;
    if (!token) {
      res.status(400).send("❌ Usuario sin token FCM");
      return;
    }

    await admin.messaging().send({
      token,
      notification: {
        title: "Prueba de notificación",
        body: message
      },
      android: {
        priority: "high"
      }
    });

    res.send("✅ Notificación enviada correctamente");

  } catch (error) {
    console.error("❌ Error:", error);
    res.status(500).send("❌ Error enviando notificación");
  }
});
