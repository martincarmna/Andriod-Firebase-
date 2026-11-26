package io.devexpert.andriod_firebase.data.model

/**
 * Modelo de datos que agrupa todas las Feature Flags y configuraciones de la aplicación
 * obtenidas remotamente desde Firebase Remote Config.
 */
data class FeatureFlags(
    val isMaintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val welcomeMessage: String = "Hola Remote config",
    val isButtonVisible: Boolean = true,
    val isLoginGoogleEnabled: Boolean = true,
    val isStorageEnabled: Boolean = true,
    val isCrashlyticsTestEnabled: Boolean = false,
    val isPremiumFeaturesEnabled: Boolean = false
)
