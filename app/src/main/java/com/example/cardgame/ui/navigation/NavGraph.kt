package com.example.cardgame.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.cardgame.ui.view.MainScreen
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cardgame.CardApp
import com.example.cardgame.ui.ViewModelFactory
import com.example.cardgame.ui.view.DashboardScreen
import com.example.cardgame.ui.view.InventoryScreen
import com.example.cardgame.ui.viewmodel.AuthViewModel
import com.example.cardgame.ui.view.LoginScreen
import com.example.cardgame.ui.view.RegisterScreen
import com.example.cardgame.ui.viewmodel.InventoryViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    //startDestination: String = Screen.Main.route
    startDestination: String = Screen.Dashboard.route
) {
    val context = LocalContext.current
    val app = context.applicationContext as CardApp

    // GANTI NAMA VARIABEL DI SINI (dari viewModelFactory jadi localFactory)
    val localFactory = ViewModelFactory(app.repository)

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
            val authViewModel: AuthViewModel = viewModel(factory = localFactory)
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
                // Tambahkan aksi ini: Pindah ke Register
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // 3. Register Page (Placeholder)
        composable(Screen.Register.route) {
            val authViewModel: AuthViewModel = viewModel(factory = localFactory)
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    // Jika sukses register, auto ke login (atau bisa langsung dashboard kalau mau)
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                // Tambahkan aksi ini: Pindah ke Login (jika user berubah pikiran)
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        // 4. Dashboard Page (Placeholder)
        composable(Screen.Dashboard.route) {
            // Nanti kita bisa ambil username asli dari ViewModel/Database
            DashboardScreen(
                username = "Ksatrio", // Sementara hardcode atau ambil dari UserEntity nanti
                onNavigateToInventory = {
                    navController.navigate(Screen.Inventory.route)
                },
                onNavigateToMarketplace = {
                    navController.navigate(Screen.Marketplace.route)
                },
                onNavigateToSettings = {
                    // navController.navigate("settings") // Jika nanti ada halaman setting
                }
            )
        }

        // 5. Inventory Page (Placeholder)
        composable(Screen.Inventory.route) {
            val inventoryViewModel: InventoryViewModel = viewModel(factory = localFactory)

            InventoryScreen(
                viewModel = inventoryViewModel,
                userId = "user_1", // Hardcode sementara untuk testing
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 6. Marketplace Page (Placeholder)
        composable(Screen.Marketplace.route) {
            Text("Ini Marketplace")
        }
    }
}