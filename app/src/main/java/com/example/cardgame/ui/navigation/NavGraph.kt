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
    startDestination: String = Screen.Main.route
) {
    val context = LocalContext.current
    val app = context.applicationContext as CardApp
    val myAppFactory = ViewModelFactory(app.repository)

    NavHost(navController = navController, startDestination = startDestination) {

        // 1. Main Page
        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // 2. Login Page
        composable(Screen.Login.route) {
            val authViewModel: AuthViewModel = viewModel(factory = myAppFactory)
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { userId, username ->
                    navController.navigate("dashboard/$userId/$username") {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // 3. Register Page
        composable(Screen.Register.route) {
            val authViewModel: AuthViewModel = viewModel(factory = myAppFactory)
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        // 4. Dashboard Page
        composable(
            route = "dashboard/{userId}/{username}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: "0"
            val username = backStackEntry.arguments?.getString("username") ?: "Duelist"
            val inventoryViewModel: InventoryViewModel = viewModel(factory = myAppFactory)

            DashboardScreen(
                viewModel = inventoryViewModel,
                username = username,
                userId = userId,
                onNavigateToInventory = {
                    navController.navigate("inventory/$userId/$username") {
                        launchSingleTop = true
                    }
                },
                onNavigateToMarketplace = {
                    navController.navigate("marketplace/$userId/$username") {
                        launchSingleTop = true
                    }
                },
                onNavigateToSettings = { navController.navigate("settings") },
            )
        }

        // 5. Inventory Page
        composable(
            route = "inventory/{userId}/{username}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: "0"
            val username = backStackEntry.arguments?.getString("username") ?: "Duelist"
            val inventoryViewModel: InventoryViewModel = viewModel(factory = myAppFactory)

            InventoryScreen(
                viewModel = inventoryViewModel,
                userId = userId,
                // PERBAIKAN: Jangan popBackStack, tapi Navigasi ke Dashboard
                onNavigateBack = {
                    navController.navigate("dashboard/$userId/$username") {
                        popUpTo("dashboard/$userId/$username") { inclusive = true }
                    }
                },
                onNavigateToAddEdit = { cardId ->
                    navController.navigate("add_edit/$userId?cardId=$cardId")
                },
                onNavigateToDashboard = {
                    navController.navigate("dashboard/$userId/$username") {
                        popUpTo("dashboard/$userId/$username") { inclusive = true }
                    }
                },
                onNavigateToMarketplace = {
                    navController.navigate("marketplace/$userId/$username") {
                        launchSingleTop = true
                        popUpTo("dashboard/$userId/$username") { inclusive = false }
                    }
                },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }

        // 6. Marketplace Page
        composable(
            route = "marketplace/{userId}/{username}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: "0"
            val username = backStackEntry.arguments?.getString("username") ?: "Duelist"
            val marketplaceViewModel: MarketplaceViewModel = viewModel(factory = myAppFactory)

            MarketplaceScreen(
                viewModel = marketplaceViewModel,
                userId = userId,
                // PERBAIKAN: Jangan popBackStack, tapi Navigasi ke Dashboard
                onNavigateBack = {
                    navController.navigate("dashboard/$userId/$username") {
                        popUpTo("dashboard/$userId/$username") { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate("dashboard/$userId/$username") {
                        popUpTo("dashboard/$userId/$username") { inclusive = true }
                    }
                },
                onNavigateToInventory = {
                    navController.navigate("inventory/$userId/$username") {
                        launchSingleTop = true
                        popUpTo("dashboard/$userId/$username") { inclusive = false }
                    }
                },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }

        // 7. Add/Edit Card Screen
        composable(
            route = "add_edit/{userId}?cardId={cardId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("cardId") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: "0"
            val cardId = backStackEntry.arguments?.getInt("cardId") ?: 0
            val inventoryViewModel: InventoryViewModel = viewModel(factory = myAppFactory)

            AddEditCardScreen(
                viewModel = inventoryViewModel,
                cardId = cardId,
                userId = userId,
                // Kalau di sini boleh popBackStack karena form pasti numpuk di atas Inventory
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 8. Settings
        composable("settings") {
            val authViewModel: AuthViewModel = viewModel(factory = myAppFactory)
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.resetState()
                    navController.navigate(Screen.Main.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}