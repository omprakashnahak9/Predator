package com.hackathon.predator.navigation

sealed class Screen(val route: String) {
    object Landing : Screen("landing")
    object Login : Screen("login")
    object Home : Screen("home")
    object AddCamera : Screen("add_camera")
    object LiveView : Screen("live_view")
    object Alerts : Screen("alerts")
    object AlertDetail : Screen("alert_detail")
    object Profile : Screen("profile")
    object CameraMode : Screen("camera_mode")
    object CameraPairing : Screen("camera_pairing")
    object CameraStreaming : Screen("camera_streaming")
}
