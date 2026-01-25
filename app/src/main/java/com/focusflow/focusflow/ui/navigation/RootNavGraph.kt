package com.focusflow.focusflow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.focusflow.focusflow.ui.screens.MainScreen

@Composable
fun RootNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "main"
    ) {
        // authNavGraph(navController = navController, authViewModel = authViewModel)
        composable("main") {
            MainScreen()
        }
    }
}
