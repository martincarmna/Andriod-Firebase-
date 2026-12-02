package io.devexpert.andriod_firebase.ui.fcm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.devexpert.andriod_firebase.data.repository.FcmRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado UI para las notificaciones push FCM.
 */
data class FcmUiState(
    val token: String? = null,
    val isPermissionGranted: Boolean = false,
    val isSubscribedToGeneralTopics: Boolean = false
)

/**
 * ViewModel encargado de gestionar el estado del Token FCM, temas (topics) y los permisos de notificación.
 */
class FcmViewModel(
    private val repository: FcmRepository = FcmRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FcmUiState())
    val uiState: StateFlow<FcmUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            loadFcmToken()
            subscribeToGeneralTopics()
        }
    }

    fun loadFcmToken() {
        repository.fetchFcmToken { token ->
            _uiState.update { it.copy(token = token) }
        }
    }

    fun subscribeToGeneralTopics() {
        repository.subscribeToTopic("all") { isSuccess ->
            if (isSuccess) {
                _uiState.update { it.copy(isSubscribedToGeneralTopics = true) }
            }
        }
        repository.subscribeToTopic("general")
    }

    fun updatePermissionState(isGranted: Boolean) {
        _uiState.update { it.copy(isPermissionGranted = isGranted) }
    }
}
