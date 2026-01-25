package com.focusflow.focusflow.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun BottomNavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = BottomBarScreen.Task.route,
        modifier = modifier
    ) {
        composable(route = BottomBarScreen.Task.route) {
            TaskScreen()
        }
        composable(route = BottomBarScreen.Habit.route) {
            HabitScreen()
        }
        composable(route = BottomBarScreen.Team.route) {
            ProjectScreen(navController = navController)
        }
        composable(
            route = "project_detail/{projectId}",
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")
            if (projectId != null) {
                ProjectDetailScreen(projectId = projectId)
            }
        }
    }
}
