package io.devexpert.andriod_firebase.data.repository

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repositorio de Autenticación encargado de gestionar la comunicación
 * directa con Firebase Authentication y Google Sign-In de forma asíncrona en Dispatchers.IO.
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    /**
     * Propiedad para consultar si hay un usuario logueado en la sesión activa.
     */
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    /**
     * Inicia sesión con correo electrónico y contraseña.
     */
    suspend fun signInWithEmail(email: String, pass: String): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val authResult = auth.signInWithEmailAndPassword(email, pass).await()
            val user = authResult.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Usuario no encontrado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Registra un nuevo usuario en Firebase Auth con correo y contraseña.
     */
    suspend fun signUpWithEmail(email: String, pass: String): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
            val user = authResult.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Error al crear la cuenta"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Envía un correo de recuperación de contraseña al email especificado.
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Inicia sesión de manera anónima en Firebase.
     */
    suspend fun signInAnonymously(): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val authResult = auth.signInAnonymously().await()
            val user = authResult.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Error en inicio de sesión anónimo"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Inicia sesión con Google mediante el idToken devuelto por el diálogo de Google Sign-In.
     */
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Error al autenticar con Google"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cierra la sesión activa del usuario en Firebase y revoca permisos en Google Sign-In.
     */
    fun signOut(context: Context? = null) {
        try {
            auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        if (context != null) {
            try {
                val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                val webClientId = if (resId != 0) context.resources.getString(resId) else ""
                val gsoBuilder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail()
                if (webClientId.isNotBlank()) {
                    gsoBuilder.requestIdToken(webClientId)
                }
                val googleSignInClient = GoogleSignIn.getClient(context, gsoBuilder.build())
                googleSignInClient.signOut()
                googleSignInClient.revokeAccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
