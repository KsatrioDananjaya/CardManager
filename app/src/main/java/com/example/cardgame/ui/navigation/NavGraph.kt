package com.example.cardgame.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.cardgame.ui.view.MainScreen
import androidx.compose.material3.Text
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cardgame.ui.auth.AuthViewModel
import com.example.cardgame.ui.view.LoginScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Main.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Main Page
        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // 2. Login Page
        composable(Screen.Login.route) {
            // Membuat AuthViewModel menggunakan Factory
            val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory)

            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    // Pindah ke Dashboard & Hapus history login agar tidak bisa 'Back' ke login
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }

        // 3. Register Page (Placeholder)
        composable(Screen.Register.route) {
            Text("Ini Halaman Register")
        }

        // 4. Dashboard Page (Placeholder)
        composable(Screen.Dashboard.route) {
            Text("Ini Dashboard")
        }

        // 5. Inventory Page (Placeholder)
        composable(Screen.Inventory.route) {
            Text("Ini Inventory")
        }

        // 6. Marketplace Page (Placeholder)
        composable(Screen.Marketplace.route) {
            Text("Ini Marketplace")
        }
    }
}