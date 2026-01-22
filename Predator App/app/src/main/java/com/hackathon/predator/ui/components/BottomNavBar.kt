package com.hackathon.predator.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.hackathon.predator.navigation.Screen

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Cameras : BottomNavItem(Screen.Home.route, Icons.Default.Videocam, "Cameras")
    object Alerts : BottomNavItem(Screen.Alerts.route, Icons.Default.Warning, "Alerts")
    object Profile : BottomNavItem(Screen.Profile.route, Icons.Default.Person, "Profile")
}

@Composable
fun BottomNavBar(navController: NavController) {
    val items = listOf(
        BottomNavItem.Cameras,
        BottomNavItem.Alerts,
        BottomNavItem.Profile
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.1f),
        contentColor = androidx.compose.ui.graphics.Color.White
    ) {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label, tint = androidx.compose.ui.graphics.Color.White) },
                label = { Text(item.label, color = androidx.compose.ui.graphics.Color.White) },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = androidx.compose.ui.graphics.Color.White,
                    selectedTextColor = androidx.compose.ui.graphics.Color.White,
                    unselectedIconColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                    unselectedTextColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                    indicatorColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)
                )
            )
        }
    }
}
