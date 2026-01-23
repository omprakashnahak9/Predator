package com.hackathon.predator.data.streaming

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.*
import org.json.JSONObject

/**
 * Socket.IO Viewer Manager
 * Manages receiving frames from camera via Socket.IO
 */
class SocketIOViewerManager(
    private val serverUrl: String,
    private val cameraId: String
) {
    private var socket: Socket? = null
    private var isConnected = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private var frameCallback: ((Bitmap) -> Unit)? = null
    private var frameCount = 0
    
    companion object {
        private const val TAG = "SocketIOViewerManager"
    }
    
    /**
     * Start receiving frames
     */
    fun startViewing(
        onFrameReceived: (Bitmap) -> Unit,
        onConnected: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (isConnected) {
            Log.w(TAG, "Already connected")
            return
        }
        
        frameCallback = onFrameReceived
        
        Log.i(TAG, "=== SOCKET.IO VIEWER MANAGER DEBUG ===")
        Log.i(TAG, "Server URL: $serverUrl")
        Log.i(TAG, "Camera ID: $cameraId")
        
        try {
            // Create Socket.IO client
            val opts = IO.Options().apply {
                reconnection = true
                reconnectionAttempts = 5
                reconnectionDelay = 1000
                timeout = 20000
                transports = arrayOf("websocket", "polling") // Try WebSocket first, fallback to polling
                forceNew = true
            }
            
            socket = IO.socket(serverUrl, opts)
            
            // Connection events
            socket?.on(Socket.EVENT_CONNECT) {
                Log.i(TAG, "✅ Socket.IO connected!")
                isConnected = true
                
                // Join as viewer
                val data = JSONObject().apply {
                    put("camera_id", cameraId)
                }
                socket?.emit("join_viewer", data)
            }
            
            socket?.on(Socket.EVENT_CONNECT_ERROR) { args ->
                val error = args.firstOrNull()
                Log.e(TAG, "❌ Connection error: $error")
                isConnected = false
                onError(error?.toString() ?: "Connection failed")
            }
            
            socket?.on(Socket.EVENT_DISCONNECT) {
                Log.i(TAG, "📴 Socket.IO disconnected")
                isConnected = false
            }
            
            socket?.on("viewer_joined") { args ->
                val data = args.firstOrNull() as? JSONObject
                val cameraName = data?.optString("camera_name") ?: "Unknown"
                Log.i(TAG, "✅ Joined camera: $cameraName")
                onConnected()
            }
            
            socket?.on("video_frame") { args ->
                scope.launch {
                    try {
                        val data = args.firstOrNull() as? JSONObject
                        val frameBase64 = data?.optString("frame")
                        
                        if (frameBase64 != null) {
                            // Decode Base64 to bytes
                            val frameBytes = Base64.decode(frameBase64, Base64.NO_WRAP)
                            
                            // Decode JPEG to Bitmap
                            val bitmap = BitmapFactory.decodeByteArray(frameBytes, 0, frameBytes.size)
                            
                            if (bitmap != null) {
                                frameCount++
                                if (frameCount % 30 == 0) {
                                    Log.d(TAG, "📺 Received $frameCount frames")
                                }
                                
                                // Deliver frame to UI
                                withContext(Dispatchers.Main) {
                                    frameCallback?.invoke(bitmap)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error processing frame: ${e.message}")
                    }
                }
            }
            
            socket?.on("camera_stopped") {
                Log.i(TAG, "📴 Camera stopped streaming")
                onError("Camera stopped streaming")
            }
            
            socket?.on("error") { args ->
                val errorData = args.firstOrNull() as? JSONObject
                val message = errorData?.optString("message") ?: "Unknown error"
                Log.e(TAG, "❌ Server error: $message")
                onError(message)
            }
            
            // Connect
            socket?.connect()
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to initialize Socket.IO: ${e.message}")
            onError(e.message ?: "Initialization failed")
        }
    }
    
    /**
     * Stop viewing
     */
    fun stopViewing() {
        Log.i(TAG, "Stopping viewer")
        
        if (socket != null && socket!!.connected()) {
            val data = JSONObject().apply {
                put("camera_id", cameraId)
            }
            socket?.emit("leave_viewer", data)
        }
        
        isConnected = false
        socket?.disconnect()
        socket = null
        frameCount = 0
        frameCallback = null
    }
    
    /**
     * Cleanup resources
     */
    fun cleanup() {
        stopViewing()
        scope.cancel()
    }
    
    fun isActive(): Boolean = isConnected && socket?.connected() == true
}
