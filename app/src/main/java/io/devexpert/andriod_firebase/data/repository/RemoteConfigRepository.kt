package io.devexpert.andriod_firebase.data.repository

import io.devexpert.andriod_firebase.data.config.RemoteConfigManager
import io.devexpert.andriod_firebase.data.model.FeatureFlags
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Interfaz del repositorio para acceder a las Feature Flags de la aplicación.
 */
interface RemoteConfigRepository {
    val featureFlags: StateFlow<FeatureFlags>
    fun initialize()
    fun refreshFlags(onComplete: ((Boolean) -> Unit)? = null)
}

/**
 * Implementación del repositorio de Remote Config basada en [RemoteConfigManager].
 */
class RemoteConfigRepositoryImpl(
    private val remoteConfigManager: RemoteConfigManager = RemoteConfigManager.getInstance()
) : RemoteConfigRepository {

    private val _featureFlags = MutableStateFlow(remoteConfigManager.getFeatureFlags())
    override val featureFlags: StateFlow<FeatureFlags> = _featureFlags.asStateFlow()

    override fun initialize() {
        remoteConfigManager.initialize {
            updateFlags()
        }
        updateFlags()
    }

    override fun refreshFlags(onComplete: ((Boolean) -> Unit)?) {
        remoteConfigManager.fetchAndActivateConfig { success ->
            updateFlags()
            onComplete?.invoke(success)
        }
    }

    private fun updateFlags() {
        _featureFlags.update { remoteConfigManager.getFeatureFlags() }
    }
}
