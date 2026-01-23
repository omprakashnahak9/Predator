package com.hackathon.predator.data.streaming

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.*
import okhttp3.*
import org.json.JSONObject

/**
 * HTTP Viewer Manager
 * Polls server for latest frames
 */
class HttpViewerManager(
    private val serverUrl: String,
    private val cameraId: String
) {
    private val client = OkHttpClient()
    private var isViewing = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var pollingJob: Job? = null
    
    private var frameCallback: ((Bitmap) -> Unit)? = null
    private var frameCount = 0
    
    companion object {
        private const val TAG = "HttpViewerManager"
        private const val POLL_INTERVAL = 100L // Poll every 100ms (~10 FPS)
    }
    
    fun startViewing(
        onFrameReceived: (Bitmap) -> Unit,
        onConnected: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (isViewing) {
            Log.w(TAG, "Already viewing")
            return
        }
        
        frameCallback = onFrameReceived
        
        Log.i(TAG, "=== HTTP VIEWER MANAGER DEBUG ===")
        Log.i(TAG, "Server URL: $serverUrl")
        Log.i(TAG, "Camera ID: $cameraId")
        
        scope.launch {
            try {
                // Check if camera is streaming
                val statusRequest = Request.Builder()
                    .url("$serverUrl/api/v1/camera/$cameraId/status")
                    .get()
                    .build()
                
                val statusResponse = client.newCall(statusRequest).execute()
                val statusJson = JSONObject(statusResponse.body?.string() ?: "{}")
                statusResponse.close()
                
                val status = statusJson.optString("status")
                
                if (status != "active") {
                    withContext(Dispatchers.Main) {
                        onError("Camera is not streaming")
                    }
                    return@launch
                }
                
                Log.i(TAG, "✅ Camera is streaming")
                isViewing = true
                
                withContext(Dispatchers.Main) {
                    onConnected()
                }
                
                // Start polling for frames
                startPolling(onError)
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error connecting: ${e.message}")
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Connection failed")
                }
            }
        }
    }
    
    private fun startPolling(onError: (String) -> Unit) {
        pollingJob = scope.launch {
            while (isViewing && isActive) {
                try {
                    // Get latest frame
                    val request = Request.Builder()
                        .url("$serverUrl/api/v1/camera/$cameraId/frame")
                        .get()
                        .build()
                    
                    val response = client.newCall(request).execute()
                    
                    if (response.isSuccessful) {
                        val json = JSONObject(response.body?.string() ?: "{}")
                        val frameBase64 = json.optString("frame")
                        
                        if (frameBase64.isNotEmpty()) {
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
                    }
                    
                    response.close()
                    
                } catch (e: Exception) {
                    Log.e(TAG, "Error fetching frame: ${e.message}")
                }
                
                // Wait before next poll
                delay(POLL_INTERVAL)
            }
        }
    }
    
    fun stopViewing() {
        Log.i(TAG, "Stopping viewer")
        isViewing = false
        pollingJob?.cancel()
        pollingJob = null
        frameCount = 0
        frameCallback = null
    }
    
    fun cleanup() {
        stopViewing()
        scope.cancel()
    }
    
    fun isActive(): Boolean = isViewing
}
