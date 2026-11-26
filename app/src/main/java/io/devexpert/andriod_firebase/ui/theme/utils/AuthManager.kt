package io.devexpert.andriod_firebase.ui.theme.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

sealed class AuthResult {
    data class Success(val user: FirebaseUser?) : AuthResult()
    data class Error(val errorMessage: String) : AuthResult()
}

class AuthManager(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {

    // Función para obtener el usuario de la sesión iniciada
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    // Función asíncrona para iniciar sesión anónima en Firebase
    suspend fun signInAnonymously(): AuthResult {
        return try {
            val result = auth.signInAnonymously().await()
            AuthResult.Success(result.user)
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Error en la autenticación anónima")
        }
    }

    // Función para cerrar sesión
    fun signOut() {
        auth.signOut()
    }
}
