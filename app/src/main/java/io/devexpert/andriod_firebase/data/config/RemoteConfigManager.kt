package io.devexpert.andriod_firebase.data.config

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import io.devexpert.andriod_firebase.BuildConfig
import io.devexpert.andriod_firebase.R
import io.devexpert.andriod_firebase.data.model.FeatureFlags

/**
 * Gestor centralizado para Firebase Remote Config.
 * Administra la inicialización, sincronización en tiempo real y lectura de Feature Flags.
 */
class RemoteConfigManager private constructor() {

    private val remoteConfig = Firebase.remoteConfig

    companion object {
        private const val TAG = "RemoteConfigManager"

        // Claves de los parámetros en Firebase Console
        const val KEY_MAINTENANCE_MODE = "maintenance_mode"
        const val KEY_MAINTENANCE_MESSAGE = "maintenance_message"
        const val KEY_WELCOME_MESSAGE = "welcome_message"
        const val KEY_IS_BUTTOM_VISIBLE = "is_buttom_visible"
        const val KEY_LOGIN_GOOGLE_ENABLED = "login_google_enabled"
        const val KEY_STORAGE_ENABLED = "storage_enabled"
        const val KEY_CRASHLYTICS_TEST_ENABLED = "crashlytics_test_enabled"
        const val KEY_PREMIUM_FEATURES_ENABLED = "premium_features_enabled"

        @Volatile
        private var INSTANCE: RemoteConfigManager? = null

        fun getInstance(): RemoteConfigManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: RemoteConfigManager().also { INSTANCE = it }
            }
        }
    }

    /**
     * Configura Remote Config con valores por defecto y obtiene la última configuración desde el servidor.
     * @param onConfigUpdated Callback ejecutado cada vez que se actualicen las Feature Flags.
     */
    fun initialize(onConfigUpdated: (() -> Unit)? = null) {
        val fetchInterval = if (BuildConfig.DEBUG) 0L else 3600L

        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = fetchInterval
        }

        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)

        fetchAndActivateConfig { _ ->
            onConfigUpdated?.invoke()
        }

        setupRealtimeListener(onConfigUpdated)
    }

    /**
     * Obtiene y activa los valores más recientes de Firebase Remote Config.
     */
    fun fetchAndActivateConfig(onComplete: ((Boolean) -> Unit)? = null) {
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val updated = task.result
                    Log.d(TAG, "Fetch y activación exitosa. ¿Hubo cambios nuevos?: $updated")
                    onComplete?.invoke(true)
                } else {
                    Log.e(TAG, "Error al obtener Remote Config: ${task.exception?.message}", task.exception)
                    onComplete?.invoke(false)
                }
            }
    }

    /**
     * Listener para recibir actualizaciones en tiempo real cuando se publican cambios en Firebase Console.
     */
    private fun setupRealtimeListener(onConfigUpdated: (() -> Unit)?) {
        remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                Log.d(TAG, "Claves actualizadas en tiempo real: ${configUpdate.updatedKeys}")
                remoteConfig.activate().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "Nuevos valores activados correctamente en tiempo real.")
                        onConfigUpdated?.invoke()
                    }
                }
            }

            override fun onError(error: FirebaseRemoteConfigException) {
                Log.e(TAG, "Error en el listener de tiempo real de Remote Config", error)
            }
        })
    }

    /**
     * Construye un objeto [FeatureFlags] con todas las configuraciones actuales.
     */
    fun getFeatureFlags(): FeatureFlags {
        return FeatureFlags(
            isMaintenanceMode = isMaintenanceModeEnabled(),
            maintenanceMessage = getMaintenanceMessage(),
            welcomeMessage = getWelcomeMessage(),
            isButtonVisible = isButtonVisible(),
            isLoginGoogleEnabled = isLoginGoogleEnabled(),
            isStorageEnabled = isStorageEnabled(),
            isCrashlyticsTestEnabled = isCrashlyticsTestEnabled(),
            isPremiumFeaturesEnabled = isPremiumFeaturesEnabled()
        )
    }

    fun isMaintenanceModeEnabled(): Boolean = remoteConfig.getBoolean(KEY_MAINTENANCE_MODE)
    fun getMaintenanceMessage(): String = remoteConfig.getString(KEY_MAINTENANCE_MESSAGE)

    fun getWelcomeMessage(): String {
        val value1 = remoteConfig.getString(KEY_WELCOME_MESSAGE)
        if (value1.isNotBlank()) return value1
        val value2 = remoteConfig.getString("welcome_messages")
        if (value2.isNotBlank()) return value2
        return "Hola Remote config"
    }

    fun isButtonVisible(): Boolean {
        val all = remoteConfig.all
        if (all.containsKey(KEY_IS_BUTTOM_VISIBLE)) {
            return remoteConfig.getBoolean(KEY_IS_BUTTOM_VISIBLE)
        }
        if (all.containsKey("is_button_visible")) {
            return remoteConfig.getBoolean("is_button_visible")
        }
        return remoteConfig.getBoolean(KEY_IS_BUTTOM_VISIBLE)
    }

    fun isLoginGoogleEnabled(): Boolean {
        val all = remoteConfig.all
        return if (all.containsKey(KEY_LOGIN_GOOGLE_ENABLED)) {
            remoteConfig.getBoolean(KEY_LOGIN_GOOGLE_ENABLED)
        } else {
            true
        }
    }

    fun isStorageEnabled(): Boolean {
        val all = remoteConfig.all
        return if (all.containsKey(KEY_STORAGE_ENABLED)) {
            remoteConfig.getBoolean(KEY_STORAGE_ENABLED)
        } else {
            true
        }
    }

    fun isCrashlyticsTestEnabled(): Boolean = remoteConfig.getBoolean(KEY_CRASHLYTICS_TEST_ENABLED)
    fun isPremiumFeaturesEnabled(): Boolean = remoteConfig.getBoolean(KEY_PREMIUM_FEATURES_ENABLED)
}
