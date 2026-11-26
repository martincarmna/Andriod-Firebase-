package io.devexpert.andriod_firebase.utils

import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Helper centralizado para administrar logs, registros de excepciones,
 * llaves personalizadas (Custom Keys) e identificación de usuario en Firebase Crashlytics.
 */
object CrashlyticsHelper {

    private val crashlytics: FirebaseCrashlytics
        get() = FirebaseCrashlytics.getInstance()

    /**
     * Registra un log descriptivo que acompañará a cualquier fallo capturado.
     */
    fun log(message: String) {
        crashlytics.log(message)
    }

    /**
     * Define el ID del usuario autenticado para asociar los reportes de error con su cuenta.
     */
    fun setUserId(userId: String) {
        crashlytics.setUserId(userId)
    }

    /**
     * Registra una clave-valor personalizada (Custom Key) para diagnosticar el contexto del fallo.
     */
    fun setCustomKey(key: String, value: String) {
        crashlytics.setCustomKey(key, value)
    }

    /**
     * Registra una excepción capturada manualmente sin forzar un cierre inesperado.
     */
    fun recordException(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }

    /**
     * Genera una excepción de prueba deliberada (Test Crash) para validar el envío a la consola de Firebase.
     */
    fun triggerTestCrash(screenName: String = "HomeScreen", userId: String? = null) {
        log("Botón de prueba Crashlytics presionado")
        setCustomKey("screen", screenName)
        if (!userId.isNullOrBlank()) {
            setUserId(userId)
        }
        recordException(RuntimeException("Error de prueba Crashlytics"))
        throw RuntimeException("Error de prueba Crashlytics")
    }
}
