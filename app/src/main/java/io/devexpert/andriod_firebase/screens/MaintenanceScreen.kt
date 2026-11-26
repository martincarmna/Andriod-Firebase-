package io.devexpert.andriod_firebase.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pantalla de mantenimiento bloqueante.
 * Se muestra cuando 'maintenance_mode' es true en Firebase Remote Config.
 * Muestra el mensaje dinámico y deshabilita la navegación a cualquier otra parte de la app.
 *
 * @param message Mensaje obtenido desde Firebase Remote Config (maintenance_message).
 * @param isLoading Indica si se está sincronizando la configuración.
 * @param onRetry Callback para reintentar obtener la configuración.
 */
@Composable
fun MaintenanceScreen(
    message: String,
    isLoading: Boolean = false,
    onRetry: () -> Unit
) {
    val backgroundColor = Color(0xFF18171C)
    val iconColor = Color(0xFFA3B8FF)
    val primaryButtonColor = Color(0xFFA3B8FF)
    val primaryButtonTextColor = Color(0xFF152254)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Ícono representativo de mantenimiento
        Icon(
            imageVector = Icons.Default.Build,
            contentDescription = "Mantenimiento",
            tint = iconColor,
            modifier = Modifier.size(96.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Título de la pantalla
        Text(
            text = "Modo Mantenimiento",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Mensaje dinámico desde Firebase Remote Config
        Text(
            text = message.ifEmpty { "Estamos realizando tareas de mantenimiento para mejorar tu experiencia. Por favor, reintenta más tarde." },
            color = Color(0xFFC7C5D0),
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Indicador de carga o botón de reintento
        if (isLoading) {
            CircularProgressIndicator(
                color = primaryButtonColor,
                modifier = Modifier.size(36.dp)
            )
        } else {
            Button(
                onClick = onRetry,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryButtonColor,
                    contentColor = primaryButtonTextColor
                ),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(50.dp)
            ) {
                Text(
                    text = "REINTENTAR",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
