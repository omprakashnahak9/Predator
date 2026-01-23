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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.hackathon.predator.data.streaming.MjpegStreamViewer
import com.hackathon.predator.viewmodel.CameraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveViewScreen(
    navController: NavController,
    cameraId: Int,
    cameraViewModel: CameraViewModel
) {
    val scope = rememberCoroutineScope()
    
    var camera by remember { mutableStateOf<com.hackathon.predator.data.model.Camera?>(null) }
    var streamViewer by remember { mutableStateOf<MjpegStreamViewer?>(null) }
    var currentFrame by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var frameCount by remember { mutableStateOf(0) }
    
    LaunchedEffect(cameraId) {
        try {
            isLoading = true
            errorMessage = null
            
            val loadedCamera = cameraViewModel.getCameraById(cameraId)
            camera = loadedCamera
            
            if (loadedCamera == null) {
                errorMessage = "Camera not found (ID: $cameraId)"
                isLoading = false
                return@LaunchedEffect
            }
            
            val streamUrl = loadedCamera.streamUrl
            
            if (streamUrl.isBlank()) {
                errorMessage = "Stream URL is empty. Please edit camera and add URL."
                isLoading = false
                return@LaunchedEffect
            }
            
            scope.launch(Dispatchers.IO) {
                try {
                    streamViewer = MjpegStreamViewer(streamUrl)
                    
                    streamViewer?.startViewing(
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
                            errorMessage = "Connection failed: $error\n\nTroubleshooting:\n• Check both devices on same WiFi\n• Verify IP Webcam is running\n• Test URL in browser first"
                            isLoading = false
                            isPlaying = false
                        }
                    )
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        errorMessage = "Stream error: ${e.message}"
                        isLoading = false
                    }
                }
            }
        } catch (e: Exception) {
            errorMessage = "Failed to load camera: ${e.message}"
            isLoading = false
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            streamViewer?.cleanup()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            camera?.name ?: "Camera",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (isPlaying) Color(0xFF4CAF50) else Color.Gray,
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isPlaying) "Live ($frameCount frames)" else "Connecting...",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Settings */ }) {
                        Icon(Icons.Default.Settings, "Settings")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                            "Connecting to camera...",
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
                            errorMessage!!,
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
                                streamViewer?.cleanup()
                                
                                scope.launch {
                                    val streamUrl = camera?.streamUrl ?: ""
                                    streamViewer = MjpegStreamViewer(streamUrl)
                                    streamViewer?.startViewing(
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
            
            // Bottom controls
            if (isPlaying) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(16.dp)
                ) {
                    // AI Detection Status
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.1f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "AI Detection",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                Text(
                                    "Active",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "Threat Level",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                Text(
                                    "Low",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4CAF50)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = { /* TODO: Snapshot */ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f)
                            )
                        ) {
                            Icon(Icons.Default.CameraAlt, "Snapshot")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Snapshot")
                        }
                        
                        Button(
                            onClick = { /* TODO: Record */ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red.copy(alpha = 0.8f)
                            )
                        ) {
                            Icon(Icons.Default.FiberManualRecord, "Record")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Record")
                        }
                    }
                }
            }
        }
    }
}
