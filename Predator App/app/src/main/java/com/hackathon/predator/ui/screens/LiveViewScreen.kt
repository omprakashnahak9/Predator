package com.hackathon.predator.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.hackathon.predator.BuildConfig
import com.hackathon.predator.data.streaming.SocketIOViewerManager
import com.hackathon.predator.viewmodel.CameraViewModel
import kotlinx.coroutines.launch

@Composable
fun LiveViewScreen(
    navController: NavController,
    cameraId: Int,
    cameraViewModel: CameraViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var camera by remember { mutableStateOf<com.hackathon.predator.data.model.Camera?>(null) }
    var viewerManager by remember { mutableStateOf<SocketIOViewerManager?>(null) }
    var currentFrame by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var frameCount by remember { mutableStateOf(0) }
    
    // Load camera details and start viewing
    LaunchedEffect(cameraId) {
        scope.launch {
            camera = cameraViewModel.getCameraById(cameraId)
            
            // Construct session ID from camera name
            val sessionId = camera?.name?.replace(Regex("[^A-Za-z0-9]"), "") ?: ""
            val serverUrl = BuildConfig.STREAMING_SERVER_URL
            
            android.util.Log.d("LiveViewScreen", "=== LIVE VIEW DEBUG ===")
            android.util.Log.d("LiveViewScreen", "Server URL: $serverUrl")
            android.util.Log.d("LiveViewScreen", "Camera Name: ${camera?.name}")
            android.util.Log.d("LiveViewScreen", "Session ID: $sessionId")
            
            if (sessionId.isEmpty()) {
                errorMessage = "Invalid camera configuration"
                isLoading = false
                return@launch
            }
            
            // Initialize viewer manager
            viewerManager = SocketIOViewerManager(serverUrl, sessionId)
            
            // Start viewing
            viewerManager?.startViewing(
                onFrameReceived = { bitmap ->
                    currentFrame = bitmap
                    frameCount++
                    if (!isPlaying) {
                        isPlaying = true
                        isLoading = false
                    }
                },
                onConnected = {
                    android.util.Log.i("LiveViewScreen", "✅ Connected to camera stream")
                    isLoading = false
                },
                onError = { error ->
                    android.util.Log.e("LiveViewScreen", "❌ Error: $error")
                    errorMessage = error
                    isLoading = false
                    isPlaying = false
                }
            )
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            viewerManager?.cleanup()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Video Frame Display
        if (currentFrame != null) {
            Image(
                bitmap = currentFrame!!.asImageBitmap(),
                contentDescription = "Live Stream",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        
        // Loading indicator
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Connecting to stream...",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            }
        }
        
        // Error message
        if (errorMessage != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        Icons.Default.ErrorOutline,
                        contentDescription = "Error",
                        tint = Color.Red,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = errorMessage!!,
                        color = Color.White,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            // Retry
                            errorMessage = null
                            isLoading = true
                            viewerManager?.cleanup()
                            
                            // Restart viewing
                            scope.launch {
                                val sessionId = camera?.name?.replace(Regex("[^A-Za-z0-9]"), "") ?: ""
                                val serverUrl = BuildConfig.STREAMING_SERVER_URL
                                viewerManager = SocketIOViewerManager(serverUrl, sessionId)
                                viewerManager?.startViewing(
                                    onFrameReceived = { bitmap ->
                                        currentFrame = bitmap
                                        frameCount++
                                        if (!isPlaying) {
                                            isPlaying = true
                                            isLoading = false
                                        }
                                    },
                                    onConnected = {
                                        isLoading = false
                                    },
                                    onError = { error ->
                                        errorMessage = error
                                        isLoading = false
                                        isPlaying = false
                                    }
                                )
                            }
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Retry")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Retry")
                    }
                }
            }
        }
        
        // Top bar with camera info
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.Black.copy(alpha = 0.6f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = camera?.name ?: "Camera",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (isPlaying) Color.Green else Color.Gray,
                                    CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPlaying) "Live ($frameCount frames)" else "Connecting...",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.Red.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
