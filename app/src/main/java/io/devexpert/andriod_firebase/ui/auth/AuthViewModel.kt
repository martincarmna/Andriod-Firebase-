package io.devexpert.andriod_firebase.ui.auth

import android.content.Context
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.devexpert.andriod_firebase.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel que conecta la interfaz de usuario (Compose) con la capa de datos (AuthRepository).
 * Expone un StateFlow para reflejar de forma reactiva los cambios en el estado de la UI.
 */
class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser get() = repository.currentUser

    /**
     * Reinicia el estado de la UI al estado inactivo.
     */
    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    /**
     * Procesa el inicio de sesión con validación de campos.
     */
    fun login(email: String, pass: String) {
        if (!validateEmail(email)) {
            _uiState.value = AuthUiState.Error("Ingresa un correo electrónico válido.")
            return
        }
        if (pass.isBlank()) {
            _uiState.value = AuthUiState.Error("La contraseña no puede estar vacía.")
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.signInWithEmail(email, pass)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Success(user = user)
                }
                .onFailure { exception ->
                    _uiState.value = AuthUiState.Error(mapFirebaseError(exception))
                }
        }
    }

    /**
     * Procesa el registro de usuario con validación de campos y contraseñas coincidentes.
     */
    fun register(email: String, pass: String, confirmPass: String) {
        if (!validateEmail(email)) {
            _uiState.value = AuthUiState.Error("Ingresa un correo electrónico válido.")
            return
        }
        if (pass.length < 6) {
            _uiState.value = AuthUiState.Error("La contraseña debe tener al menos 6 caracteres.")
            return
        }
        if (pass != confirmPass) {
            _uiState.value = AuthUiState.Error("Las contraseñas no coinciden.")
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.signUpWithEmail(email, pass)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Success(user = user)
                }
                .onFailure { exception ->
                    _uiState.value = AuthUiState.Error(mapFirebaseError(exception))
                }
        }
    }

    /**
     * Solicita a Firebase el envío de correo de restablecimiento de contraseña.
     */
    fun resetPassword(email: String) {
        if (!validateEmail(email)) {
            _uiState.value = AuthUiState.Error("Ingresa un correo electrónico válido.")
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.sendPasswordResetEmail(email)
                .onSuccess {
                    _uiState.value = AuthUiState.Success(message = "Se ha enviado un correo para restablecer tu contraseña.")
                }
                .onFailure { exception ->
                    _uiState.value = AuthUiState.Error(mapFirebaseError(exception))
                }
        }
    }

    /**
     * Inicia sesión de forma anónima.
     */
    fun loginAnonymously() {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.signInAnonymously()
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Success(user = user)
                }
                .onFailure { exception ->
                    _uiState.value = AuthUiState.Error(mapFirebaseError(exception))
                }
        }
    }

    /**
     * Inicia sesión con el token devuelto por el selector de cuentas de Google.
     */
    fun loginWithGoogle(idToken: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.signInWithGoogle(idToken)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Success(user = user)
                }
                .onFailure { exception ->
                    _uiState.value = AuthUiState.Error(mapFirebaseError(exception))
                }
        }
    }

    /**
     * Cierra la sesión activa en Firebase y descarta las credenciales de Google Sign-In.
     */
    fun logout(context: Context? = null) {
        repository.signOut(context)
        _uiState.value = AuthUiState.Idle
    }

    private fun validateEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }

    private fun mapFirebaseError(exception: Throwable): String {
        val msg = exception.localizedMessage ?: ""
        return when {
            msg.contains("badly formatted", ignoreCase = true) ->
                "El formato del correo electrónico es inválido."
            msg.contains("invalid-credential", ignoreCase = true) || msg.contains("wrong-password", ignoreCase = true) ->
                "Correo electrónico o contraseña incorrectos."
            msg.contains("already in use", ignoreCase = true) || msg.contains("email-already-in-use", ignoreCase = true) ->
                "El correo electrónico ya se encuentra registrado."
            msg.contains("user-not-found", ignoreCase = true) ->
                "No existe una cuenta registrada con este correo."
            else -> msg.ifBlank { "Ha ocurrido un error inesperado." }
        }
    }
}
