package io.devexpert.andriod_firebase.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import io.devexpert.andriod_firebase.R
import io.devexpert.andriod_firebase.ui.auth.AuthUiState
import io.devexpert.andriod_firebase.ui.auth.AuthViewModel

@Composable
fun Login(
    analytics: FirebaseAnalytics,
    viewModel: AuthViewModel,
    isGoogleLoginEnabled: Boolean = true,
    navigateToHome: () -> Unit,
    navigateToRegister: () -> Unit,
    navigateToForgotPassword: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    val backgroundColor = Color(0xFF18171C)
    val inputBackgroundColor = Color(0xFF2B2930)
    val primaryButtonColor = Color(0xFFA3B8FF)
    val primaryButtonTextColor = Color(0xFF152254)
    val guestButtonColor = Color(0xFF323038)
    val linkTextColor = Color(0xFF8C82FE)
    val placeholderColor = Color(0xFF8E8C96)

    // Launcher para abrir el selector de cuentas de Google (Google Sign-In)
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (!idToken.isNullOrBlank()) {
                    viewModel.loginWithGoogle(idToken)
                } else {
                    Toast.makeText(
                        context,
                        "Para autenticar con Firebase se requiere configurar la huella SHA-1 / Web Client ID en Firebase Console.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: ApiException) {
                Toast.makeText(
                    context,
                    "Error de inicio de sesión con Google (Código: ${e.statusCode})",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.Success -> {
                viewModel.resetState()
                navigateToHome()
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Firebase Logo
        Image(
            painter = painterResource(id = R.drawable.ic_firebase),
            contentDescription = "Firebase Logo",
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Title
        Text(
            text = "Firebase Android",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Campo 1: Correo electrónico
        TextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("Correo electrónico", color = placeholderColor, fontSize = 15.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = inputBackgroundColor,
                unfocusedContainerColor = inputBackgroundColor,
                disabledContainerColor = inputBackgroundColor,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Campo 2: Contraseña
        TextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("Contraseña", color = placeholderColor, fontSize = 15.sp) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = inputBackgroundColor,
                unfocusedContainerColor = inputBackgroundColor,
                disabledContainerColor = inputBackgroundColor,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (uiState is AuthUiState.Loading) {
            CircularProgressIndicator(color = primaryButtonColor)
        } else {
            // Botón: INICIAR SESIÓN
            Button(
                onClick = {
                    analytics.logEvent(FirebaseAnalytics.Event.LOGIN) {
                        param("metodo", "email_password")
                    }
                    viewModel.login(email, password)
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryButtonColor,
                    contentColor = primaryButtonTextColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "INICIAR SESIÓN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Link 1: ¿Olvidaste tu contraseña?
        Text(
            text = "¿Olvidaste tu contraseña?",
            color = linkTextColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable {
                analytics.logEvent("OlvidoContrasena") {
                    param("accion", "Recuperar contraseña")
                }
                navigateToForgotPassword()
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Separador: ── o ──
        Row(
            modifier = Modifier.width(120.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFF38363F),
                thickness = 1.dp
            )
            Text(
                text = "o",
                color = Color(0xFF787680),
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFF38363F),
                thickness = 1.dp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Botón: Continuar como invitado
        Button(
            onClick = {
                analytics.logEvent("Login_Invitado") {
                    param("tipo", "guest")
                }
                viewModel.loginAnonymously()
            },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = guestButtonColor,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_guest),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Continuar como invitado",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Feature Flag: Botón Continuar con Google controlado por Remote Config
        if (isGoogleLoginEnabled) {
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    analytics.logEvent("Login_Google") {
                        param("tipo", "google")
                    }

                    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                    val webClientId = if (resId != 0) context.resources.getString(resId) else ""

                    val gsoBuilder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestEmail()

                    if (webClientId.isNotBlank()) {
                        gsoBuilder.requestIdToken(webClientId)
                    }

                    val googleSignInClient = GoogleSignIn.getClient(context, gsoBuilder.build())

                    // Forzar limpieza de sesión previa de forma asíncrona y lanzar el diálogo de cuentas inmediatamente
                    try {
                        googleSignInClient.signOut()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    googleSignInLauncher.launch(googleSignInClient.signInIntent)
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF1F1F1F)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Continuar con Google",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Link 2: ¿No tienes una cuenta? Regístrate
        Text(
            text = "¿No tienes una cuenta? Regístrate",
            color = linkTextColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable {
                analytics.logEvent("Configuracion") {
                    param("valor1", "No tiene cuenta")
                    param("valor2", "Registro de nuevo usuario")
                }
                navigateToRegister()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
