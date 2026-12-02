package io.devexpert.andriod_firebase

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.analytics.FirebaseAnalytics
import io.devexpert.andriod_firebase.screens.MaintenanceScreen
import io.devexpert.andriod_firebase.ui.fcm.FcmViewModel
import io.devexpert.andriod_firebase.ui.maintenance.MaintenanceViewModel
import io.devexpert.andriod_firebase.ui.theme.Andriod_firebaseTheme
import io.devexpert.andriod_firebase.utils.NotificationHelper

class MainActivity : ComponentActivity() {

    private lateinit var analytics: FirebaseAnalytics

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        analytics = FirebaseAnalytics.getInstance(this)

        // Crear el canal de notificación para Android 8.0+
        NotificationHelper.createNotificationChannel(this)

        enableEdgeToEdge()

        setContent {
            Andriod_firebaseTheme {
                val maintenanceViewModel: MaintenanceViewModel = viewModel()
                val fcmViewModel: FcmViewModel = viewModel()
                val remoteConfigState by maintenanceViewModel.uiState.collectAsState()
                val flags = remoteConfigState.flags

                // Solicitud del permiso POST_NOTIFICATIONS en Android 13+ (API 33, 34, 35)
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    fcmViewModel.updatePermissionState(isGranted)
                    Log.d("MainActivity", "Permiso POST_NOTIFICATIONS otorgado: $isGranted")
                }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val isGranted = ContextCompat.checkSelfPermission(
                            this@MainActivity,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

                        if (!isGranted) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            fcmViewModel.updatePermissionState(true)
                        }
                    } else {
                        fcmViewModel.updatePermissionState(true)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFF18171C)
                ) { innerPadding ->
                    // 1. Si el Modo Mantenimiento está activo, mostramos la pantalla bloqueante
                    if (flags.isMaintenanceMode) {
                        MaintenanceScreen(
                            message = flags.maintenanceMessage,
                            isLoading = remoteConfigState.isLoading,
                            onRetry = { maintenanceViewModel.checkMaintenanceMode() }
                        )
                    } else {
                        // 2. Si la app opera normalmente, pasamos las Feature Flags al flujo de navegación
                        Navigation(
                            analytics = analytics,
                            featureFlags = flags,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val destinationRoute = intent.getStringExtra("destination_route")
        Log.d("MainActivity", "Nueva intención recibida con ruta destino: $destinationRoute")
    }
}
