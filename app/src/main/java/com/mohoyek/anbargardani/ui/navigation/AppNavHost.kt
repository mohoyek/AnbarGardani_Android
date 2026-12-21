package com.mohoyek.anbargardani.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mohoyek.anbargardani.ui.count.CountScreen
import com.mohoyek.anbargardani.ui.login.LoginScreen
import com.mohoyek.anbargardani.ui.pending.PendingScreen
import com.mohoyek.anbargardani.ui.products.ProductsScreen
import com.mohoyek.anbargardani.ui.select.SelectScreen
import com.mohoyek.anbargardani.ui.settings.SettingsScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { navController.navigate("select") }
            )
        }
        composable("select") {
            SelectScreen(
                onContinue = { company, year, warehouse ->
                    navController.navigate("products/$company/$year/$warehouse")
                }
            )
        }
        composable(
            route = "products/{company}/{year}/{warehouse}",
            arguments = listOf(
                navArgument("company") { type = NavType.StringType },
                navArgument("year") { type = NavType.StringType },
                navArgument("warehouse") { type = NavType.StringType }
            )
        ) {
            ProductsScreen(
                onProductClick = { idKala ->
                    navController.navigate("count/$idKala")
                },
                onOpenPending = { navController.navigate("pending") },
                onOpenSettings = { navController.navigate("settings") }
            )
        }
        composable(
            route = "count/{idKala}",
            arguments = listOf(
                navArgument("idKala") { type = NavType.StringType }
            )
        ) {
            CountScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("pending") {
            PendingScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
