package com.hackathon.predator.data.streaming

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Base64
import android.util.Log
import androidx.camera.core.ImageProxy
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/**
 * HTTP Stream Manager
 * Simple HTTP-based frame streaming (no WebSocket)
 */
class HttpStreamManager(
    private val serverUrl: String,
    private val cameraId: String,
    private val cameraName: String
) {
    private val client = OkHttpClient()
    private var isStreaming = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private var frameCount = 0
    private var lastFrameTime = 0L
    private val targetFrameInterval = 100L // ~10 FPS
    
    companion object {
        private const val TAG = "HttpStreamManager"
        private const val JPEG_QUALITY = 75
        private const val MAX_FRAME_WIDTH = 640
        private const val MAX_FRAME_HEIGHT = 480
    }
    
    fun startStreaming(onStreamReady: () -> Unit, onError: (String) -> Unit) {
        if (isStreaming) {
            Log.w(TAG, "Already streaming")
            return
        }
        
        Log.i(TAG, "=== HTTP STREAM MANAGER DEBUG ===")
        Log.i(TAG, "Server URL: $serverUrl")
        Log.i(TAG, "Camera ID: $cameraId")
        Log.i(TAG, "Camera Name: $cameraName")
        
        scope.launch {
            try {
                // Start camera on server
                val json = JSONObject().apply {
                    put("camera_name", cameraName)
                }
                
                val request = Request.Builder()
                    .url("$serverUrl/api/v1/camera/$cameraId/start")
                    .post(json.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                
                val response = client.newCall(request).execute()
                
                if (response.isSuccessful) {
                    Log.i(TAG, "✅ Camera registered successfully")
                    isStreaming = true
                    withContext(Dispatchers.Main) {
                        onStreamReady()
                    }
                } else {
                    val error = "Failed to start camera: ${response.code}"
                    Log.e(TAG, error)
                    withContext(Dispatchers.Main) {
                        onError(error)
                    }
                }
                
                response.close()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error starting stream: ${e.message}")
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Connection failed")
                }
            }
        }
    }
    
    fun sendFrame(imageProxy: ImageProxy) {
        if (!isStreaming) {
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
                // Convert to JPEG
                val jpegData = imageProxyToJpeg(imageProxy)
                
                if (jpegData != null) {
                    // Encode to Base64
                    val base64Frame = Base64.encodeToString(jpegData, Base64.NO_WRAP)
                    
                    // Upload frame
                    val json = JSONObject().apply {
                        put("frame", base64Frame)
                    }
                    
                    val request = Request.Builder()
                        .url("$serverUrl/api/v1/camera/$cameraId/frame")
                        .post(json.toString().toRequestBody("application/json".toMediaType()))
                        .build()
                    
                    val response = client.newCall(request).execute()
                    
                    if (response.isSuccessful) {
                        frameCount++
                        if (frameCount % 30 == 0) {
                            Log.d(TAG, "📹 Sent $frameCount frames")
                        }
                    }
                    
                    response.close()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending frame: ${e.message}")
            }
        }
    }
    
    private fun imageProxyToJpeg(imageProxy: ImageProxy): ByteArray? {
        return try {
            val buffer = imageProxy.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)
            
            if (imageProxy.format == ImageFormat.JPEG) {
                return resizeJpegIfNeeded(bytes)
            }
            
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
    
    private fun resizeJpegIfNeeded(jpegData: ByteArray): ByteArray {
        return try {
            val bitmap = BitmapFactory.decodeByteArray(jpegData, 0, jpegData.size)
            
            if (bitmap.width <= MAX_FRAME_WIDTH && bitmap.height <= MAX_FRAME_HEIGHT) {
                return jpegData
            }
            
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
    
    fun stopStreaming() {
        Log.i(TAG, "Stopping stream")
        isStreaming = false
        
        scope.launch {
            try {
                val request = Request.Builder()
                    .url("$serverUrl/api/v1/camera/$cameraId/stop")
                    .post("{}".toRequestBody("application/json".toMediaType()))
                    .build()
                
                client.newCall(request).execute().close()
            } catch (e: Exception) {
                Log.e(TAG, "Error stopping stream: ${e.message}")
            }
        }
        
        frameCount = 0
    }
    
    fun cleanup() {
        stopStreaming()
        scope.cancel()
    }
    
    fun isActive(): Boolean = isStreaming
}
