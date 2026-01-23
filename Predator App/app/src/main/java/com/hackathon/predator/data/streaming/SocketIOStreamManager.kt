package com.hackathon.predator.data.streaming

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Base64
import android.util.Log
import androidx.camera.core.ImageProxy
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/**
 * Socket.IO Stream Manager
 * Manages real-time frame streaming using Socket.IO
 */
class SocketIOStreamManager(
    private val serverUrl: String,
    private val cameraId: String,
    private val cameraName: String
) {
    private var socket: Socket? = null
    private var isStreaming = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private var frameCount = 0
    private var lastFrameTime = 0L
    private val targetFrameInterval = 66L // ~15 FPS (1000ms / 15)
    
    companion object {
        private const val TAG = "SocketIOStreamManager"
        private const val JPEG_QUALITY = 80
        private const val MAX_FRAME_WIDTH = 640
        private const val MAX_FRAME_HEIGHT = 480
    }
    
    /**
     * Start streaming to server
     */
    fun startStreaming(onStreamReady: () -> Unit, onError: (String) -> Unit) {
        if (isStreaming) {
            Log.w(TAG, "Already streaming")
            return
        }
        
        Log.i(TAG, "=== SOCKET.IO STREAM MANAGER DEBUG ===")
        Log.i(TAG, "Server URL: $serverUrl")
        Log.i(TAG, "Camera ID: $cameraId")
        Log.i(TAG, "Camera Name: $cameraName")
        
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
                isStreaming = true
                
                // Register as camera
                val data = JSONObject().apply {
                    put("camera_id", cameraId)
                    put("camera_name", cameraName)
                }
                socket?.emit("start_camera", data)
            }
            
            socket?.on(Socket.EVENT_CONNECT_ERROR) { args ->
                val error = args.firstOrNull()
                Log.e(TAG, "❌ Connection error: $error")
                isStreaming = false
                onError(error?.toString() ?: "Connection failed")
            }
            
            socket?.on(Socket.EVENT_DISCONNECT) {
                Log.i(TAG, "📴 Socket.IO disconnected")
                isStreaming = false
            }
            
            socket?.on("camera_ready") { args ->
                Log.i(TAG, "✅ Camera ready to stream")
                onStreamReady()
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
     * Send frame to server
     */
    fun sendFrame(imageProxy: ImageProxy) {
        if (!isStreaming || socket == null || !socket!!.connected()) {
            return
        }
        
        // Frame rate limiting
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastFrameTime < targetFrameInterval) {
            return
        }
        lastFrameTime = currentTime
        
        scope.launch {
            try {
                // Convert ImageProxy to JPEG
                val jpegData = imageProxyToJpeg(imageProxy)
                
                if (jpegData != null) {
                    // Encode to Base64
                    val base64Frame = Base64.encodeToString(jpegData, Base64.NO_WRAP)
                    
                    // Send frame via Socket.IO
                    val data = JSONObject().apply {
                        put("camera_id", cameraId)
                        put("frame", base64Frame)
                        put("timestamp", System.currentTimeMillis())
                    }
                    
                    socket?.emit("frame", data)
                    
                    frameCount++
                    if (frameCount % 30 == 0) {
                        Log.d(TAG, "📹 Sent $frameCount frames (${jpegData.size} bytes each)")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending frame: ${e.message}")
            }
        }
    }
    
    /**
     * Convert ImageProxy to JPEG bytes
     */
    private fun imageProxyToJpeg(imageProxy: ImageProxy): ByteArray? {
        return try {
            val buffer = imageProxy.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)
            
            // If already JPEG format, return as-is
            if (imageProxy.format == ImageFormat.JPEG) {
                return resizeJpegIfNeeded(bytes)
            }
            
            // Convert YUV to JPEG
            val yuvImage = YuvImage(
                bytes,
                ImageFormat.NV21,
                imageProxy.width,
                imageProxy.height,
                null
            )
            
            val outputStream = ByteArrayOutputStream()
            yuvImage.compressToJpeg(
                Rect(0, 0, imageProxy.width, imageProxy.height),
                JPEG_QUALITY,
                outputStream
            )
            
            resizeJpegIfNeeded(outputStream.toByteArray())
            
        } catch (e: Exception) {
            Log.e(TAG, "Error converting image: ${e.message}")
            null
        }
    }
    
    /**
     * Resize JPEG if it exceeds max dimensions
     */
    private fun resizeJpegIfNeeded(jpegData: ByteArray): ByteArray {
        return try {
            val bitmap = BitmapFactory.decodeByteArray(jpegData, 0, jpegData.size)
            
            if (bitmap.width <= MAX_FRAME_WIDTH && bitmap.height <= MAX_FRAME_HEIGHT) {
                return jpegData
            }
            
            // Calculate scale factor
            val scale = minOf(
                MAX_FRAME_WIDTH.toFloat() / bitmap.width,
                MAX_FRAME_HEIGHT.toFloat() / bitmap.height
            )
            
            val newWidth = (bitmap.width * scale).toInt()
            val newHeight = (bitmap.height * scale).toInt()
            
            val resized = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
            
            val outputStream = ByteArrayOutputStream()
            resized.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
            
            bitmap.recycle()
            resized.recycle()
            
            outputStream.toByteArray()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error resizing image: ${e.message}")
            jpegData
        }
    }
    
    /**
     * Stop streaming
     */
    fun stopStreaming() {
        Log.i(TAG, "Stopping stream")
        
        if (socket != null && socket!!.connected()) {
            val data = JSONObject().apply {
                put("camera_id", cameraId)
            }
            socket?.emit("stop_camera", data)
        }
        
        isStreaming = false
        socket?.disconnect()
        socket = null
        frameCount = 0
    }
    
    /**
     * Cleanup resources
     */
    fun cleanup() {
        stopStreaming()
        scope.cancel()
    }
    
    fun isActive(): Boolean = isStreaming && socket?.connected() == true
}
