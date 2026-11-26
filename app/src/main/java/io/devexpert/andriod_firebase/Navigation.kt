package io.devexpert.andriod_firebase

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.analytics.FirebaseAnalytics
import io.devexpert.andriod_firebase.data.model.FeatureFlags
import io.devexpert.andriod_firebase.screens.ForgotPasswordScreen
import io.devexpert.andriod_firebase.screens.Home
import io.devexpert.andriod_firebase.screens.Login
import io.devexpert.andriod_firebase.screens.RegisterScreen
import io.devexpert.andriod_firebase.ui.auth.AuthViewModel

@Composable
fun Navigation(
    analytics: FirebaseAnalytics,
    featureFlags: FeatureFlags = FeatureFlags(),
    authViewModel: AuthViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    // Protección de rutas: comprobar si existe sesión iniciada al arrancar
    val startDestination = if (authViewModel.currentUser != null) {
        Routes.Home.route
    } else {
        Routes.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize()
    ) {
        composable(Routes.Login.route) {
            Login(
                analytics = analytics,
                viewModel = authViewModel,
                isGoogleLoginEnabled = featureFlags.isLoginGoogleEnabled,
                navigateToHome = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                navigateToRegister = {
                    navController.navigate(Routes.Register.route)
                },
                navigateToForgotPassword = {
                    navController.navigate(Routes.ForgotPassword.route)
                }
            )
        }

        composable(Routes.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                navigateToHome = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                navigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.ForgotPassword.route) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                navigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.Home.route) {
            Home(
                analytics = analytics,
                viewModel = authViewModel,
                featureFlags = featureFlags,
                navigateToLogin = {
                    navController.navigate(Routes.Login.route) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
