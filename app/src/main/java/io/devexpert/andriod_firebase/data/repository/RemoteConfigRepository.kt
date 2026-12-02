package io.devexpert.andriod_firebase.data.repository

import io.devexpert.andriod_firebase.data.config.RemoteConfigManager
import io.devexpert.andriod_firebase.data.model.FeatureFlags
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
 * Ejecuta todas las lecturas de configuración fuera del hilo principal para evitar bloqueos de la UI (Davey!).
 */
class RemoteConfigRepositoryImpl(
    private val remoteConfigManager: RemoteConfigManager = RemoteConfigManager.getInstance()
) : RemoteConfigRepository {

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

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
        repositoryScope.launch {
            val flags = withContext(Dispatchers.IO) {
                remoteConfigManager.getFeatureFlags()
            }
            _featureFlags.value = flags
        }
    }
}
