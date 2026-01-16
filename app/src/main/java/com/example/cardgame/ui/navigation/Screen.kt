package com.example.cardgame.ui.navigation
sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Inventory : Screen("inventory")
    object Marketplace : Screen("marketplace")
}