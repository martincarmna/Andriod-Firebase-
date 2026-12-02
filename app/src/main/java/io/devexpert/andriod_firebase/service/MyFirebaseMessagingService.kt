package io.devexpert.andriod_firebase.service

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import io.devexpert.andriod_firebase.utils.NotificationHelper

/**
 * Servicio encargado de recibir mensajes y tokens de Firebase Cloud Messaging (FCM).
 * Procesa notificaciones tanto en primer plano (Foreground) como en segundo plano (Background).
 */
class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCMService"
    }

    /**
     * Se invoca cuando se genera un nuevo token FCM para el dispositivo.
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Nuevo FCM Token generado: $token")
        Log.i("FCM_TOKEN", "🔥 Nuevo FCM Token generado: $token")
    }

    /**
     * Se invoca cuando la aplicación recibe una notificación o mensaje de datos.
     */

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "Mensaje FCM recibido de: ${remoteMessage.from}")
        Log.d("FCMService", "🔥 ENTRÓ A onMessageReceived()")
        // Extraer título y cuerpo comprobando el bloque notification y las llaves del mapa data
        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: remoteMessage.data["header"]
            ?: "Notificación Firebase"

        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: remoteMessage.data["message"]
            ?: remoteMessage.data["text"]
            ?: ""

        val payloadData = remoteMessage.data

        Log.d(TAG, "Título: $title | Cuerpo: $body | Datos: $payloadData")

        // Crear canal y mostrar notificación emergente
        NotificationHelper.createNotificationChannel(this)
        NotificationHelper.showNotification(
            context = this,
            title = title,
            body = body,
            data = payloadData
        )
    }
}
