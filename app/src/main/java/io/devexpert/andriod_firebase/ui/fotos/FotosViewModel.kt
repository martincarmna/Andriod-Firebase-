package io.devexpert.andriod_firebase.ui.fotos

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import io.devexpert.andriod_firebase.data.storage.CloudStorageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de gestionar la toma, subida y consulta de fotos en Firebase Storage.
 */
class FotosViewModel(
    private val storageManager: CloudStorageManager = CloudStorageManager(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FotosUiState())
    val uiState: StateFlow<FotosUiState> = _uiState.asStateFlow()

    init {
        obtenerFotos()
    }

    /**
     * Limpia los mensajes de error o éxito procesados por la UI.
     */
    fun resetMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    /**
     * Recupera todas las imágenes almacenadas del usuario autenticado desde Firebase Storage.
     */
    fun obtenerFotos() {
        val userId = auth.currentUser?.uid
        if (userId.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Debes estar autenticado para ver tus fotos.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            storageManager.getUserPhotos(userId)
                .onSuccess { urls ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            fotosUrls = urls
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.localizedMessage ?: "Error al cargar las imágenes."
                        )
                    }
                }
        }
    }

    /**
     * Registra la URI de la foto capturada por la cámara y dispara la subida automática.
     */
    fun setCapturedUriAndUpload(uri: Uri) {
        _uiState.update { it.copy(lastCapturedUri = uri) }
        subirFoto(uri)
    }

    /**
     * Sube la foto capturada a Firebase Storage y actualiza la lista de imágenes al completarse.
     */
    fun subirFoto(uri: Uri) {
        val userId = auth.currentUser?.uid
        if (userId.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Usuario no autenticado.") }
            return
        }

        _uiState.update { it.copy(isUploading = true, errorMessage = null) }
        viewModelScope.launch {
            storageManager.uploadPhoto(userId, uri)
                .onSuccess { downloadUrl ->
                    _uiState.update { state ->
                        state.copy(
                            isUploading = false,
                            fotosUrls = listOf(downloadUrl) + state.fotosUrls,
                            successMessage = "Foto subida exitosamente a la nube."
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            errorMessage = exception.localizedMessage ?: "Error al subir la fotografía."
                        )
                    }
                }
        }
    }
}
