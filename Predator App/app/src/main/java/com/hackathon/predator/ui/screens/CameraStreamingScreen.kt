package com.hackathon.predator.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import android.util.Log
import com.hackathon.predator.BuildConfig
import com.hackathon.predator.data.streaming.HLSStreamManager
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

private const val TAG = "CameraStreamingScreen"

@Composable
fun CameraStreamingScreen(
    navController: NavController,
    sessionId: String,
    cameraName: String
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    
    var hasCameraPermission by remember { mutableStateOf(false) }
    var isStreaming by remember { mutableStateOf(false) }
    var streamStatus by remember { mutableStateOf("Initializing...") }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var streamManager by remember { mutableStateOf<HLSStreamManager?>(null) }
    var streamUrl by remember { mutableStateOf<String?>(null) }
    
    // Use camera name as consistent session ID (remove spaces and special chars)
    val consistentSessionId = remember { cameraName.replace(Regex("[^A-Za-z0-9]"), "") }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }
    
    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    
    LaunchedEffect(hasCameraPermission) {
        if (hasCameraPermission) {
            Log.d(TAG, "=== CAMERA STREAMING SCREEN DEBUG ===")
            Log.d(TAG, "Camera permission granted")
            Log.d(TAG, "Session ID: $sessionId")
            Log.d(TAG, "Camera Name: $cameraName")
            Log.d(TAG, "Server URL from BuildConfig: ${BuildConfig.STREAMING_SERVER_URL}")
            
            cameraProvider = context.getCameraProvider()
            
            // Initialize HLS stream manager
            val serverUrl = BuildConfig.STREAMING_SERVER_URL
            Log.d(TAG, "Creating HLSStreamManager with URL: $serverUrl")
            Log.d(TAG, "Using consistent session ID: $consistentSessionId")
            streamManager = HLSStreamManager(serverUrl, consistentSessionId)
            
            // Start streaming
            streamStatus = "Connecting to server..."
            Log.d(TAG, "Starting stream...")
            streamManager?.startStreaming(
                onStreamReady = { url ->
                    scope.launch {
                        Log.i(TAG, "✅ Stream ready! URL: $url")
                        streamUrl = url
                        isStreaming = true
                        streamStatus = "Streaming Active"
                        
                        // TODO: Save stream URL to database so viewer can access it
                        // For now, the viewer will construct the URL using the session ID
                        Log.i(TAG, "Session ID for viewing: $consistentSessionId")
                        Log.i(TAG, "Full stream URL: $url")
                    }
                },
                onError = { error ->
                    scope.launch {
                        Log.e(TAG, "❌ Stream error: $error")
                        streamStatus = "Error: $error"
                    }
                }
            )
        } else {
            Log.w(TAG, "Camera permission not granted")
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            streamManager?.cleanup()
            cameraProvider?.unbindAll()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (!hasCameraPermission) {
            // Permission required screen
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        Icons.Default.Videocam,
                        contentDescription = "Camera",
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Camera Permission Required",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please grant camera permission to start streaming",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                    ) {
                        Text("Grant Permission")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Go Back", color = Color.White)
                    }
                }
            }
        } else if (cameraProvider != null && streamManager != null) {
            // Camera Preview with Frame Capture
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        val preview = Preview.Builder()
                            .setTargetResolution(android.util.Size(1280, 720))
                            .build()
                        
                        val imageAnalysis = ImageAnalysis.Builder()
                            .setTargetResolution(android.util.Size(1280, 720))
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                        
                        imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                            // Send frame to HLS stream
                            streamManager?.sendFrame(imageProxy)
                            imageProxy.close()
                        }
                        
                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                        
                        try {
                            cameraProvider?.unbindAll()
                            cameraProvider?.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalysis
                            )
                            preview.setSurfaceProvider(surfaceProvider)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // Overlay UI
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Top Bar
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
                            text = cameraName,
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
                                        if (isStreaming) Color.Green else Color.Yellow,
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = streamStatus,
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
                            contentDescription = "Stop",
                            tint = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Bottom Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.Black.copy(alpha = 0.6f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Flip Camera Button
                    IconButton(
                        onClick = { /* TODO: Flip camera */ },
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.FlipCameraAndroid,
                            contentDescription = "Flip Camera",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    
                    // Info
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Camera Active",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Monitoring your space",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    
                    // Settings
                    IconButton(
                        onClick = { /* TODO: Settings */ },
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        } else {
            // Loading
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }
}

suspend fun android.content.Context.getCameraProvider(): ProcessCameraProvider = suspendCoroutine { continuation ->
    ProcessCameraProvider.getInstance(this).also { future ->
        future.addListener({
            continuation.resume(future.get())
        }, ContextCompat.getMainExecutor(this))
    }
}

// Data classes for compatibility (not used in simple version)
data class SessionDescriptionData(
    val type: String,
    val sdp: String
)

data class IceCandidateData(
    val candidate: String,
    val sdpMid: String,
    val sdpMLineIndex: Int
)
