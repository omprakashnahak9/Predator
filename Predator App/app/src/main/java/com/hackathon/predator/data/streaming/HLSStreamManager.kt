package com.hackathon.predator.data.streaming

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Log
import androidx.camera.core.ImageProxy
import kotlinx.coroutines.*
import okhttp3.*
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

/**
 * HLS Stream Manager
 * Manages WebSocket connection to FastAPI server for frame upload
 * Production-grade streaming with reconnection and error handling
 */
class HLSStreamManager(
    private val serverUrl: String,
    private val cameraId: String
) {
    private var webSocket: WebSocket? = null
    private var isStreaming = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS) // No timeout for streaming
        .writeTimeout(10, TimeUnit.SECONDS)
        .pingInterval(30, TimeUnit.SECONDS) // Keep-alive
        .eventListener(object : okhttp3.EventListener() {
            override fun connectStart(call: okhttp3.Call, inetSocketAddress: java.net.InetSocketAddress, proxy: java.net.Proxy) {
                Log.d(TAG, "🔌 Connecting to: ${inetSocketAddress.address.hostAddress}:${inetSocketAddress.port}")
            }
            
            override fun connectFailed(call: okhttp3.Call, inetSocketAddress: java.net.InetSocketAddress, proxy: java.net.Proxy, protocol: okhttp3.Protocol?, ioe: java.io.IOException) {
                Log.e(TAG, "❌ Connection failed to ${inetSocketAddress.address.hostAddress}:${inetSocketAddress.port}")
                Log.e(TAG, "Error: ${ioe.message}")
                Log.e(TAG, "Stack: ${ioe.stackTraceToString()}")
            }
        })
        .build()
    
    private var frameCount = 0
    private var lastFrameTime = 0L
    private val targetFrameInterval = 66L // ~15 FPS (1000ms / 15)
    
    companion object {
        private const val TAG = "HLSStreamManager"
        private const val JPEG_QUALITY = 80
        private const val MAX_FRAME_WIDTH = 1280
        private const val MAX_FRAME_HEIGHT = 720
    }
    
    /**
     * Start streaming to server
     */
    fun startStreaming(onStreamReady: (String) -> Unit, onError: (String) -> Unit) {
        if (isStreaming) {
            Log.w(TAG, "Already streaming")
            return
        }
        
        val wsUrl = serverUrl.replace("http://", "ws://")
            .replace("https://", "wss://") + "/api/v1/stream/$cameraId/upload"
        
        Log.i(TAG, "=== HLS STREAM MANAGER DEBUG ===")
        Log.i(TAG, "Server URL (HTTP): $serverUrl")
        Log.i(TAG, "WebSocket URL: $wsUrl")
        Log.i(TAG, "Camera ID: $cameraId")
        
        // Test HTTP connection first
        scope.launch {
            try {
                Log.i(TAG, "🧪 Testing HTTP connection to $serverUrl/health")
                val testRequest = Request.Builder()
                    .url("$serverUrl/health")
                    .build()
                
                val response = client.newCall(testRequest).execute()
                Log.i(TAG, "✅ HTTP test successful! Response code: ${response.code}")
                Log.i(TAG, "Response body: ${response.body?.string()}")
                response.close()
            } catch (e: Exception) {
                Log.e(TAG, "❌ HTTP test failed: ${e.message}")
                Log.e(TAG, "Error type: ${e.javaClass.simpleName}")
                Log.e(TAG, "Stack: ${e.stackTraceToString()}")
            }
        }
        
        Log.i(TAG, "Attempting WebSocket connection...")
        
        val request = Request.Builder()
            .url(wsUrl)
            .build()
        
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.i(TAG, "✅ WebSocket connected successfully!")
                Log.i(TAG, "Response code: ${response.code}")
                Log.i(TAG, "Response message: ${response.message}")
                isStreaming = true
            }
            
            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "📨 Server message: $text")
                
                // Parse JSON response
                try {
                    if (text.contains("\"status\":\"ready\"")) {
                        // Extract stream URL from response
                        val streamUrl = text.substringAfter("\"stream_url\":\"")
                            .substringBefore("\"")
                        
                        val fullUrl = serverUrl + streamUrl
                        Log.i(TAG, "Stream ready: $fullUrl")
                        onStreamReady(fullUrl)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing server message: ${e.message}")
                }
            }
            
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "❌ WebSocket connection failed!")
                Log.e(TAG, "Error type: ${t.javaClass.simpleName}")
                Log.e(TAG, "Error message: ${t.message}")
                Log.e(TAG, "Stack trace: ${t.stackTraceToString()}")
                if (response != null) {
                    Log.e(TAG, "Response code: ${response.code}")
                    Log.e(TAG, "Response message: ${response.message}")
                    Log.e(TAG, "Response body: ${response.body?.string()}")
                }
                isStreaming = false
                onError(t.message ?: "Connection failed")
                
                // Attempt reconnection after delay
                scope.launch {
                    delay(5000)
                    if (!isStreaming) {
                        Log.i(TAG, "🔄 Attempting to reconnect...")
                        startStreaming(onStreamReady, onError)
                    }
                }
            }
            
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.i(TAG, "🔌 WebSocket closed")
                Log.i(TAG, "Close code: $code")
                Log.i(TAG, "Close reason: $reason")
                isStreaming = false
            }
        })
    }
    
    /**
     * Send frame to server
     */
    fun sendFrame(imageProxy: ImageProxy) {
        if (!isStreaming || webSocket == null) {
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
                    // Send frame via WebSocket
                    val sent = webSocket?.send(okio.ByteString.of(*jpegData)) ?: false
                    
                    if (sent) {
                        frameCount++
                        if (frameCount % 30 == 0) {
                            Log.d(TAG, "📹 Sent $frameCount frames (${jpegData.size} bytes each)")
                        }
                    } else {
                        Log.w(TAG, "⚠️ Failed to send frame")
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
                // Optionally resize if too large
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
        isStreaming = false
        webSocket?.close(1000, "Stream stopped")
        webSocket = null
        frameCount = 0
    }
    
    /**
     * Cleanup resources
     */
    fun cleanup() {
        stopStreaming()
        scope.cancel()
        client.dispatcher.executorService.shutdown()
    }
    
    fun isActive(): Boolean = isStreaming
}
