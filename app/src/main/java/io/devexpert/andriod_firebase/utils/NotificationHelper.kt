package io.devexpert.andriod_firebase.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import io.devexpert.andriod_firebase.MainActivity
import io.devexpert.andriod_firebase.R

/**
 * Helper utilitario para gestionar la creación de canales de notificación
 * y la construcción/visualización de notificaciones personalizadas con navegación.
 */
object NotificationHelper {

    const val CHANNEL_ID = "fcm_high_importance_channel"
    const val CHANNEL_NAME = "Notificaciones FCM"
    const val CHANNEL_DESCRIPTION = "Canal principal para notificaciones de prioridad alta en FCM"
    private const val TAG = "NotificationHelper"

    /**
     * Crea el canal de notificación de alta importancia requerido en Android 8.0 (API 26) o superior.
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }

            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "Canal de notificación creado: $CHANNEL_ID con importancia ALTA")
        }
    }

    /**
     * Muestra una notificación emergente (Heads-Up) a partir del título, cuerpo y payload de datos.
     */
    fun showNotification(
        context: Context,
        title: String?,
        body: String?,
        data: Map<String, String> = emptyMap()
    ) {
        // Verificar permiso POST_NOTIFICATIONS en Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionGranted = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!permissionGranted) {
                Log.w(TAG, "No se puede mostrar la notificación: Permiso POST_NOTIFICATIONS deshabilitado")
                return
            }
        }

        createNotificationChannel(context)

        val destinationRoute = data["destination_route"] ?: data["screen"] ?: ""
        val notificationTitle = title.takeUnless { it.isNullOrBlank() } ?: "Notificación recibida"
        val notificationBody = body.takeUnless { it.isNullOrBlank() } ?: "Tienes un nuevo mensaje"

        Log.d(TAG, "Mostrando notificación -> Título: $notificationTitle | Cuerpo: $notificationBody")

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("destination_route", destinationRoute)
        }

        val pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        val pendingIntent = PendingIntent.getActivity(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            pendingIntentFlags
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(notificationTitle)
            .setContentText(notificationBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notificationBody))
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pendingIntent)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
            Log.d(TAG, "Notificación desplegada correctamente en el sistema")
        } catch (e: Exception) {
            Log.e(TAG, "Error al desplegar notificación", e)
        }
    }
}
