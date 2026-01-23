package com.hackathon.predator.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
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
    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    
    // Load camera details
    LaunchedEffect(cameraId) {
        scope.launch {
            camera = cameraViewModel.getCameraById(cameraId)
            
            // Initialize ExoPlayer
            exoPlayer = ExoPlayer.Builder(context).build().apply {
                // Construct stream URL using camera name as session ID
                // Remove spaces and special characters from camera name to match streaming session
                val sessionId = camera?.name?.replace(Regex("[^A-Za-z0-9]"), "") ?: ""
                val serverUrl = com.hackathon.predator.BuildConfig.STREAMING_SERVER_URL
                val streamUrl = "$serverUrl/api/v1/stream/$sessionId/playlist.m3u8"
                
                android.util.Log.d("LiveViewScreen", "=== LIVE VIEW DEBUG ===")
                android.util.Log.d("LiveViewScreen", "Server URL: $serverUrl")
                android.util.Log.d("LiveViewScreen", "Camera Name: ${camera?.name}")
                android.util.Log.d("LiveViewScreen", "Session ID: $sessionId")
                android.util.Log.d("LiveViewScreen", "Stream URL: $streamUrl")
                
                if (sessionId.isEmpty()) {
                    errorMessage = "Invalid camera configuration"
                    isLoading = false
                    return@launch
                }
                
                val mediaItem = MediaItem.fromUri(streamUrl)
                setMediaItem(mediaItem)
                
                // Add listener for playback state
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        when (playbackState) {
                            Player.STATE_READY -> {
                                isLoading = false
                                isPlaying = true
                                errorMessage = null
                                android.util.Log.i("LiveViewScreen", "✅ Stream playing successfully!")
                            }
                            Player.STATE_BUFFERING -> {
                                isLoading = true
                                android.util.Log.d("LiveViewScreen", "⏳ Buffering...")
                            }
                            Player.STATE_ENDED -> {
                                isPlaying = false
                                android.util.Log.d("LiveViewScreen", "Stream ended")
                            }
                            Player.STATE_IDLE -> {
                                isLoading = false
                                android.util.Log.d("LiveViewScreen", "Player idle")
                            }
                        }
                    }
                    
                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        val errorMsg = when (error.errorCode) {
                            androidx.media3.common.PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> {
                                "Stream not ready. Make sure camera is streaming."
                            }
                            androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> {
                                "Network error. Check your connection."
                            }
                            androidx.media3.common.PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> {
                                "Stream not found. Camera may not be streaming yet."
                            }
                            else -> {
                                "Stream unavailable. Error: ${error.errorCodeName}"
                            }
                        }
                        android.util.Log.e("LiveViewScreen", "❌ Playback error: ${error.errorCodeName}")
                        android.util.Log.e("LiveViewScreen", "Error message: ${error.message}")
                        errorMessage = errorMsg
                        isLoading = false
                        isPlaying = false
                    }
                })
                
                prepare()
                playWhenReady = true
            }
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer?.release()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Video Player
        if (exoPlayer != null && !errorMessage.isNullOrEmpty().not()) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false // We'll use custom controls
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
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
                            exoPlayer?.prepare()
                            exoPlayer?.playWhenReady = true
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
                            text = if (isPlaying) "Live" else "Connecting...",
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

@Composable
fun InfoItem(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color(0xFF4CAF50), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.weight(1f)
        )
    }
}
