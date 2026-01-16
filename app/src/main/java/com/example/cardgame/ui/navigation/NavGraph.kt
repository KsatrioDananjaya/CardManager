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
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.cardgame.CardApp
import com.example.cardgame.ui.ViewModelFactory
import com.example.cardgame.ui.view.AddEditCardScreen
import com.example.cardgame.ui.view.DashboardScreen
import com.example.cardgame.ui.view.InventoryScreen
import com.example.cardgame.ui.viewmodel.AuthViewModel
import com.example.cardgame.ui.view.LoginScreen
import com.example.cardgame.ui.view.MarketplaceScreen
import com.example.cardgame.ui.view.RegisterScreen
import com.example.cardgame.ui.view.SettingsScreen
import com.example.cardgame.ui.viewmodel.InventoryViewModel
import com.example.cardgame.ui.viewmodel.MarketplaceViewModel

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

        // 4. Dashboard Page
        composable(Screen.Dashboard.route) {
            val inventoryViewModel: InventoryViewModel = viewModel(factory = localFactory)

            DashboardScreen(
                viewModel = inventoryViewModel, // Kirim ViewModel
                userId = "user_1",
                onNavigateToInventory = { navController.navigate(Screen.Inventory.route) },
                onNavigateToMarketplace = { navController.navigate(Screen.Marketplace.route) },
                onNavigateToSettings = {
                    navController.navigate("settings")
                }
            )
        }

        // 5. Inventory Page (Placeholder)
        composable(Screen.Inventory.route) {
            val inventoryViewModel: InventoryViewModel = viewModel(factory = localFactory)
            InventoryScreen(
                viewModel = inventoryViewModel,
                userId = "user_1",
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddEdit = { cardId ->
                    // Navigasi ke screen edit sambil bawa ID
                    navController.navigate("add_edit?cardId=$cardId")
                }
            )
        }

        composable(
            route = "add_edit?cardId={cardId}",
            arguments = listOf(navArgument("cardId") { type = NavType.IntType; defaultValue = 0 })
        ) { backStackEntry ->
            val cardId = backStackEntry.arguments?.getInt("cardId") ?: 0
            val inventoryViewModel: InventoryViewModel = viewModel(factory = localFactory)

            AddEditCardScreen(
                viewModel = inventoryViewModel,
                cardId = cardId,
                userId = "user_1",
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 6. Marketplace Page (Placeholder)
        composable(Screen.Marketplace.route) {
            val marketplaceViewModel: MarketplaceViewModel = viewModel(factory = localFactory)

            MarketplaceScreen(
                viewModel = marketplaceViewModel,
                userId = "user_1", // Ingat ganti ini ke "user_2" jika mau tes beli punya user_1
                onNavigateToDashboard = {
                    // Balik ke Dashboard, hapus stack agar tidak menumpuk
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onNavigateToInventory = {
                    navController.navigate(Screen.Inventory.route)
                },
                onNavigateToSettings = {
                    navController.navigate("settings")
                }
            )
        }
        composable("settings") {
            val authViewModel: AuthViewModel = viewModel(factory = localFactory)

            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    // 1. Reset State Login (Opsional, agar bersih)
                    authViewModel.resetState()

                    // 2. Navigasi ke Main Screen & HAPUS SEMUA HISTORY
                    navController.navigate(Screen.Main.route) {
                        popUpTo(0) { inclusive = true } // Hapus tumpukan layar sampai habis
                    }
                }
            )
        }
    }
}