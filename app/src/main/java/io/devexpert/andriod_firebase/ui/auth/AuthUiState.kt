package io.devexpert.andriod_firebase.ui.auth

import com.google.firebase.auth.FirebaseUser

/**
 * Representa los diferentes estados de la interfaz de usuario en los flujos de autenticación.
 */
sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val user: FirebaseUser? = null, val message: String? = null) : AuthUiState
    data class Error(val message: String) : AuthUiState
}
