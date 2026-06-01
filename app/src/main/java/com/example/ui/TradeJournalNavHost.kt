package com.example.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun TradeJournalNavHost(
    tradeViewModel: TradeViewModel,
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(
                viewModel = tradeViewModel,
                onAddTrade = { navController.navigate("add_edit/-1") },
                onEditTrade = { id -> navController.navigate("add_edit/$id") },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        composable(
            route = "add_edit/{tradeId}",
            arguments = listOf(navArgument("tradeId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tradeId = backStackEntry.arguments?.getInt("tradeId") ?: -1
            AddEditTradeScreen(
                tradeId = tradeId,
                viewModel = tradeViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
