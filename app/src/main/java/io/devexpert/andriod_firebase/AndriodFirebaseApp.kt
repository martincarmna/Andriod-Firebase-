package io.devexpert.andriod_firebase

import android.app.Application
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import io.devexpert.andriod_firebase.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Clase Application principal.
 * Se ejecuta al iniciar el proceso de la app, asegurando la inicialización del canal de notificaciones FCM
 * y la suscripción a los temas (topics) generales de difusión sin bloquear el hilo principal.
 */
class AndriodFirebaseApp : Application() {

    private val applicationScope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        // Inicializar canal de notificaciones
        NotificationHelper.createNotificationChannel(this)

        // Mover la inicialización de FCM y la suscripción a temas a segundo plano (Dispatchers.IO)
        // para evitar el bloqueo del hilo principal (HWUI Davey! duration=3972ms) durante el arranque.
        applicationScope.launch {
            try {
                FirebaseMessaging.getInstance().subscribeToTopic("all")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d("AndriodFirebaseApp", "Suscrito exitosamente al tema general 'all'")
                        }
                    }
                FirebaseMessaging.getInstance().subscribeToTopic("general")
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d("AndriodFirebaseApp", "Suscrito exitosamente al tema general 'general'")
                        }
                    }
                FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.i("FCM_TOKEN", "🔥 FCM Token al iniciar app: ${task.result}")
                    }
                }
            } catch (e: Exception) {
                Log.e("AndriodFirebaseApp", "Error al inicializar suscripciones FCM en segundo plano", e)
            }
        }
    }
}
