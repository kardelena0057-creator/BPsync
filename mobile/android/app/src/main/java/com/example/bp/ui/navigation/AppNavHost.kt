package com.example.bp.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bp.data.local.TokenManager
import com.example.bp.ui.screen.DashboardScreen
import com.example.bp.ui.screen.LoginScreen
import com.example.bp.ui.screen.ReadingsScreen
import com.example.bp.ui.viewmodel.AuthViewModel
import com.example.bp.ui.viewmodel.AuthViewModelFactory
import com.example.bp.ui.viewmodel.DashboardViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }

    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(tokenManager))
    val dashboardViewModel: DashboardViewModel = viewModel()

    // Check persisted token to determine start destination
    val savedToken by tokenManager.accessToken.collectAsState(initial = null)
    val startDestination = if (savedToken != null) Routes.DASHBOARD else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { /* handled inline in LoginScreen */ }
            )
        }
        composable(Routes.DASHBOARD) {
            val token by tokenManager.accessToken.collectAsState(initial = "")
            DashboardScreen(
                token = token ?: "",
                viewModel = dashboardViewModel,
                onNavigateToReadings = { navController.navigate(Routes.READINGS) },
                onNavigateToTrends = { /* TODO: TrendsScreen */ },
                onNavigateToProfile = { /* TODO: ProfileScreen */ },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.READINGS) {
            val token by tokenManager.accessToken.collectAsState(initial = "")
            ReadingsScreen(
                token = token ?: "",
                viewModel = dashboardViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
