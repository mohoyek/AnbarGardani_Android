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
import com.mohoyek.anbargardani.ui.menu.MenuScreen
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
                onLoginSuccess = {
                    navController.navigate("select") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("select") {
            SelectScreen(
                onContinue = { navController.navigate("menu") }
            )
        }
        composable("menu") {
            MenuScreen(
                onNewCount = { navController.navigate("products") },
                onOpenPending = { navController.navigate("pending") },
                onOpenSettings = { navController.navigate("settings") }
            )
        }
        composable("products") {
            ProductsScreen(
                onBack = { navController.popBackStack() },
                onProductClick = { idKala ->
                    navController.navigate("count/$idKala")
                }
            )
        }
        composable(
            route = "count/{idKala}?mode={mode}&lineId={lineId}",
            arguments = listOf(
                navArgument("idKala") { type = NavType.StringType },
                navArgument("mode") {
                    type = NavType.StringType
                    defaultValue = "NEW"
                },
                navArgument("lineId") {
                    type = NavType.StringType
                    defaultValue = "-1"
                }
            )
        ) {
            CountScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("pending") {
            PendingScreen(
                onBack = { navController.popBackStack() },
                onEdit = { idKala, lineId ->
                    navController.navigate("count/$idKala?mode=EDIT&lineId=$lineId")
                },
                onCount2 = { idKala, lineId ->
                    navController.navigate("count/$idKala?mode=COUNT2&lineId=$lineId")
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onCleared = {
                    navController.navigate("login") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}
