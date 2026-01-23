package com.hackathon.predator.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hackathon.predator.ui.screens.*
import com.hackathon.predator.viewmodel.AlertViewModel
import com.hackathon.predator.viewmodel.AuthViewModel
import com.hackathon.predator.viewmodel.CameraViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    cameraViewModel: CameraViewModel = viewModel(),
    alertViewModel: AlertViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    isAuthenticated: Boolean = false
) {
    // Determine start destination based on auth state
    val startDestination = if (isAuthenticated) Screen.Home.route else Screen.Landing.route
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = Screen.Landing.route) {
            LandingScreen(onGetStarted = {
                navController.navigate(Screen.Login.route)
            })
        }
        
        composable(route = Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Landing.route) { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                },
                authViewModel = authViewModel
            )
        }

        composable(route = Screen.Home.route) {
            HomeScreen(
                navController = navController,
                cameraViewModel = cameraViewModel
            )
        }

        composable(route = Screen.AddCamera.route) {
            AddCameraScreen(
                navController = navController,
                cameraViewModel = cameraViewModel
            )
        }

        composable(
            route = "live_view/{cameraId}",
            arguments = listOf(navArgument("cameraId") { 
                type = NavType.IntType
                defaultValue = 0
            })
        ) { backStackEntry ->
            val cameraId = backStackEntry.arguments?.getInt("cameraId") ?: 0
            LiveViewScreen(
                navController = navController,
                cameraId = cameraId,
                cameraViewModel = cameraViewModel
            )
        }

        composable(route = Screen.Alerts.route) {
            AlertsScreen(
                navController = navController,
                alertViewModel = alertViewModel
            )
        }

        composable(
            route = "alert_detail/{alertId}",
            arguments = listOf(navArgument("alertId") { 
                type = NavType.IntType
                defaultValue = 0
            })
        ) { backStackEntry ->
            val alertId = backStackEntry.arguments?.getInt("alertId") ?: 0
            AlertDetailScreen(
                navController = navController,
                alertId = alertId,
                alertViewModel = alertViewModel
            )
        }

        composable(route = Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }
    }
}
