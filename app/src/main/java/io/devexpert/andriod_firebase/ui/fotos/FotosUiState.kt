package io.devexpert.andriod_firebase.ui.fotos

import android.net.Uri

/**
 * Estado que representa la interfaz de usuario de la pantalla de Fotos.
 */
data class FotosUiState(
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val fotosUrls: List<String> = emptyList(),
    val lastCapturedUri: Uri? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
