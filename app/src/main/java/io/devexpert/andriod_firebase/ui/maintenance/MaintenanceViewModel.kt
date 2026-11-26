package io.devexpert.andriod_firebase.ui.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.devexpert.andriod_firebase.data.model.FeatureFlags
import io.devexpert.andriod_firebase.data.repository.RemoteConfigRepository
import io.devexpert.andriod_firebase.data.repository.RemoteConfigRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado de la UI que contiene las Feature Flags y el estado de carga.
 */
data class RemoteConfigUiState(
    val flags: FeatureFlags = FeatureFlags(),
    val isLoading: Boolean = true
)

/**
 * ViewModel encargado de observar y exponer las Feature Flags y el Modo Mantenimiento.
 */
class MaintenanceViewModel(
    private val repository: RemoteConfigRepository = RemoteConfigRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemoteConfigUiState())
    val uiState: StateFlow<RemoteConfigUiState> = _uiState.asStateFlow()

    init {
        repository.initialize()
        observeFeatureFlags()
    }

    /**
     * Reintenta o refresca manualmente las Feature Flags desde Remote Config.
     */
    fun checkMaintenanceMode() {
        _uiState.update { it.copy(isLoading = true) }
        repository.refreshFlags {
            _uiState.update { state -> state.copy(isLoading = false) }
        }
    }

    private fun observeFeatureFlags() {
        viewModelScope.launch {
            repository.featureFlags.collect { updatedFlags ->
                _uiState.update {
                    it.copy(
                        flags = updatedFlags,
                        isLoading = false
                    )
                }
            }
        }
    }
}
