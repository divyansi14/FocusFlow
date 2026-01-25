package com.focusflow.focusflow.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.focusflow.focusflow.ui.screens.auth.LoginScreen
import com.focusflow.focusflow.ui.screens.auth.SignUpScreen
import com.focusflow.focusflow.viewmodel.AuthViewModel

fun NavGraphBuilder.authNavGraph(navController: NavController, authViewModel: AuthViewModel) {
    navigation(startDestination = "login", route = "auth") {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToSignUp = { navController.navigate("signup") }
            )
        }
        composable("signup") {
            SignUpScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = { navController.navigate("login") }
            )
        }
    }
}
