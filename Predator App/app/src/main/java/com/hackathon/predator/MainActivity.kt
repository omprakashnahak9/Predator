package com.hackathon.predator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.hackathon.predator.data.update.UpdateManager
import com.hackathon.predator.navigation.NavGraph
import com.hackathon.predator.ui.components.UpdateDialog
import com.hackathon.predator.ui.screens.SplashScreen
import com.hackathon.predator.ui.theme.AppGradientBrush
import com.hackathon.predator.ui.theme.PredatorTheme
import com.hackathon.predator.viewmodel.AlertViewModel
import com.hackathon.predator.viewmodel.AuthViewModel
import com.hackathon.predator.viewmodel.CameraViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    
    private lateinit var updateManager: UpdateManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        updateManager = UpdateManager(this)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            PredatorTheme {
                var showSplash by remember { mutableStateOf(true) }
                var showUpdateDialog by remember { mutableStateOf(false) }
                var updateInfo by remember { mutableStateOf<com.hackathon.predator.data.model.UpdateInfo?>(null) }
                
                LaunchedEffect(Unit) {
                    lifecycleScope.launch {
                        val update = updateManager.checkForUpdates()
                        if (update != null) {
                            updateInfo = update
                            showUpdateDialog = true
                        }
                    }
                }
                
                if (showSplash) {
                    SplashScreen(
                        onSplashComplete = {
                            showSplash = false
                        }
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AppGradientBrush),
                        color = androidx.compose.ui.graphics.Color.Transparent
                    ) {
                        val navController = rememberNavController()
                        val cameraViewModel: CameraViewModel = viewModel()
                        val alertViewModel: AlertViewModel = viewModel()
                        val authViewModel: AuthViewModel = viewModel()
                        
                        val authState by authViewModel.authState.collectAsState()

                        NavGraph(
                            navController = navController,
                            cameraViewModel = cameraViewModel,
                            alertViewModel = alertViewModel,
                            authViewModel = authViewModel,
                            isAuthenticated = authState.isAuthenticated
                        )
                        
                        if (showUpdateDialog && updateInfo != null) {
                            UpdateDialog(
                                updateInfo = updateInfo!!,
                                onUpdate = {
                                    showUpdateDialog = false
                                    lifecycleScope.launch {
                                        updateManager.trackUpdateStart(updateInfo!!.versionCode)
                                        updateManager.downloadUpdate(updateInfo!!) { file ->
                                            updateManager.installUpdate(file)
                                        }
                                    }
                                },
                                onLater = {
                                    showUpdateDialog = false
                                },
                                onDismiss = {
                                    if (!updateInfo!!.isForceUpdate) {
                                        showUpdateDialog = false
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        updateManager.cleanup()
    }
}
