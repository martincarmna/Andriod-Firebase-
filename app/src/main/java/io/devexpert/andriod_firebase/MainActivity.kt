package io.devexpert.andriod_firebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.analytics.FirebaseAnalytics
import io.devexpert.andriod_firebase.screens.MaintenanceScreen
import io.devexpert.andriod_firebase.ui.maintenance.MaintenanceViewModel
import io.devexpert.andriod_firebase.ui.theme.Andriod_firebaseTheme

class MainActivity : ComponentActivity() {
    private lateinit var analytics: FirebaseAnalytics

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        analytics = FirebaseAnalytics.getInstance(this)
        enableEdgeToEdge()
        setContent {
            Andriod_firebaseTheme {
                // ViewModel que expone las Feature Flags y el Modo Mantenimiento
                val maintenanceViewModel: MaintenanceViewModel = viewModel()
                val remoteConfigState by maintenanceViewModel.uiState.collectAsState()
                val flags = remoteConfigState.flags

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
}
