package io.devexpert.andriod_firebase.data.repository

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

/**
 * Repositorio para gestionar la obtención y sincronización del token de Firebase Cloud Messaging,
 * así como la suscripción a temas (topics) generales.
 */
class FcmRepository(
    private val firebaseMessaging: FirebaseMessaging = FirebaseMessaging.getInstance()
) {
    companion object {
        private const val TAG = "FcmRepository"
    }

    /**
     * Obtiene el token FCM actual del dispositivo.
     */
    fun fetchFcmToken(onComplete: (String?) -> Unit) {
        firebaseMessaging.token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d(TAG, "FCM Token obtenido exitosamente: $token")
                Log.i("FCM_TOKEN", "🔥 FCM Token para enviar notificaciones de prueba: $token")
                onComplete(token)
            } else {
                Log.e(TAG, "Error al obtener FCM Token", task.exception)
                onComplete(null)
            }
        }
    }

    /**
     * Suscribe el dispositivo a un tema (topic) de FCM para recibir notificaciones generales o masivas.
     */
    fun subscribeToTopic(topicName: String = "all", onComplete: ((Boolean) -> Unit)? = null) {
        firebaseMessaging.subscribeToTopic(topicName)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Suscripción exitosa al tema FCM: $topicName")
                    onComplete?.invoke(true)
                } else {
                    Log.e(TAG, "Error al suscribirse al tema FCM: $topicName", task.exception)
                    onComplete?.invoke(false)
                }
            }
    }

    /**
     * Desuscribe el dispositivo de un tema (topic) de FCM.
     */
    fun unsubscribeFromTopic(topicName: String = "all", onComplete: ((Boolean) -> Unit)? = null) {
        firebaseMessaging.unsubscribeFromTopic(topicName)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Cancelación de suscripción exitosa al tema FCM: $topicName")
                    onComplete?.invoke(true)
                } else {
                    Log.e(TAG, "Error al cancelar la suscripción al tema FCM: $topicName", task.exception)
                    onComplete?.invoke(false)
                }
            }
    }
}
