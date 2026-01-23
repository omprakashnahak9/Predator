package com.hackathon.predator.navigation

sealed class Screen(val route: String) {
    object Landing : Screen("landing")
    object Login : Screen("login")
    object Home : Screen("home")
    object AddCamera : Screen("add_camera")
    object LiveView : Screen("live_view/{cameraId}") {
        fun createRoute(cameraId: Int) = "live_view/$cameraId"
    }
    object Alerts : Screen("alerts")
    object AlertDetail : Screen("alert_detail/{alertId}") {
        fun createRoute(alertId: Int) = "alert_detail/$alertId"
    }
    object Profile : Screen("profile")
}
