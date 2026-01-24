package com.hackathon.predator.data.streaming

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import kotlinx.coroutines.*
import okhttp3.*
import java.io.ByteArrayOutputStream

/**
 * MJPEG Stream Viewer
 * Connects to IP Webcam and displays MJPEG stream
 * Optimized for low latency
 */
class MjpegStreamViewer(
    private val streamUrl: String
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    private var isStreaming = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var streamJob: Job? = null
    
    private var frameCallback: ((Bitmap) -> Unit)? = null
    private var frameCount = 0
    private var lastFrameTime = 0L
    private var onConnectedCallback: (() -> Unit)? = null
    private var onErrorCallback: ((String) -> Unit)? = null
    private var shouldReconnect = true
    private var reconnectAttempts = 0
    
    companion object {
        private const val TAG = "MjpegStreamViewer"
        private const val BOUNDARY = "--"
        private const val MAX_FRAME_SKIP = 2 // Skip frames if processing is slow
        private const val TARGET_FPS = 15 // Target 15 FPS for smooth playback
        private const val FRAME_INTERVAL_MS = 1000L / TARGET_FPS
        private const val MAX_RECONNECT_ATTEMPTS = 5
        private const val RECONNECT_DELAY_MS = 2000L
    }
    
    fun startViewing(
        onFrameReceived: (Bitmap) -> Unit,
        onConnected: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (isStreaming) {
            Log.w(TAG, "Already streaming")
            return
        }
        
        frameCallback = onFrameReceived
        onConnectedCallback = onConnected
        onErrorCallback = onError
        shouldReconnect = true
        reconnectAttempts = 0
        
        startStreamingInternal()
    }
    
    private fun startStreamingInternal() {
        Log.i(TAG, "=== MJPEG STREAM VIEWER ===")
        Log.i(TAG, "Stream URL: $streamUrl")
        Log.i(TAG, "Reconnect attempt: $reconnectAttempts")
        
        streamJob = scope.launch {
            try {
                val request = Request.Builder()
                    .url(streamUrl)
                    .get()
                    .build()
                
                val response = client.newCall(request).execute()
                
                if (!response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        onErrorCallback?.invoke("Failed to connect: ${response.code}")
                    }
                    
                    // Attempt reconnection
                    if (shouldReconnect && reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
                        reconnectAttempts++
                        Log.w(TAG, "Connection failed, retrying in ${RECONNECT_DELAY_MS}ms...")
                        delay(RECONNECT_DELAY_MS)
                        startStreamingInternal()
                    }
                    return@launch
                }
                
                Log.i(TAG, "✅ Connected to stream")
                isStreaming = true
                reconnectAttempts = 0 // Reset on successful connection
                
                withContext(Dispatchers.Main) {
                    onConnectedCallback?.invoke()
                }
                
                // Read MJPEG stream
                val inputStream = response.body?.byteStream()
                val buffer = ByteArrayOutputStream()
                var inFrame = false
                var skippedFrames = 0
                
                inputStream?.use { stream ->
                    val byteBuffer = ByteArray(4096) // Increased buffer size for better performance
                    
                    while (isStreaming && isActive) {
                        val bytesRead = stream.read(byteBuffer)
                        if (bytesRead == -1) break
                        
                        for (i in 0 until bytesRead) {
                            val byte = byteBuffer[i]
                            
                            // Look for JPEG start marker (0xFF 0xD8)
                            if (!inFrame && byte == 0xFF.toByte()) {
                                val nextByte = if (i + 1 < bytesRead) byteBuffer[i + 1] else 0
                                if (nextByte == 0xD8.toByte()) {
                                    inFrame = true
                                    buffer.reset()
                                    buffer.write(byte.toInt())
                                }
                            } else if (inFrame) {
                                buffer.write(byte.toInt())
                                
                                // Look for JPEG end marker (0xFF 0xD9)
                                if (byte == 0xD9.toByte() && buffer.size() > 2) {
                                    val prevByte = buffer.toByteArray()[buffer.size() - 2]
                                    if (prevByte == 0xFF.toByte()) {
                                        // Complete JPEG frame
                                        val currentTime = System.currentTimeMillis()
                                        val timeSinceLastFrame = currentTime - lastFrameTime
                                        
                                        // Frame rate limiting and skip logic
                                        if (timeSinceLastFrame >= FRAME_INTERVAL_MS || skippedFrames >= MAX_FRAME_SKIP) {
                                            val frameData = buffer.toByteArray()
                                            
                                            // Decode bitmap with optimized options
                                            val options = BitmapFactory.Options().apply {
                                                inPreferredConfig = Bitmap.Config.RGB_565 // Use less memory
                                                inSampleSize = 1 // No downsampling for better quality
                                            }
                                            val bitmap = BitmapFactory.decodeByteArray(frameData, 0, frameData.size, options)
                                            
                                            if (bitmap != null) {
                                                frameCount++
                                                lastFrameTime = currentTime
                                                skippedFrames = 0
                                                
                                                if (frameCount % 30 == 0) {
                                                    val fps = 1000f / timeSinceLastFrame
                                                    Log.d(TAG, "📺 Frame $frameCount | FPS: %.1f".format(fps))
                                                }
                                                
                                                withContext(Dispatchers.Main) {
                                                    frameCallback?.invoke(bitmap)
                                                }
                                            }
                                        } else {
                                            skippedFrames++
                                        }
                                        
                                        inFrame = false
                                        buffer.reset()
                                    }
                                }
                            }
                        }
                    }
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error: ${e.message}")
                isStreaming = false
                
                withContext(Dispatchers.Main) {
                    onErrorCallback?.invoke(e.message ?: "Connection failed")
                }
                
                // Attempt reconnection on error
                if (shouldReconnect && reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
                    reconnectAttempts++
                    Log.w(TAG, "Stream error, attempting reconnect ${reconnectAttempts}/${MAX_RECONNECT_ATTEMPTS}...")
                    delay(RECONNECT_DELAY_MS)
                    startStreamingInternal()
                } else if (reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
                    Log.e(TAG, "Max reconnection attempts reached")
                    withContext(Dispatchers.Main) {
                        onErrorCallback?.invoke("Unable to reconnect after $MAX_RECONNECT_ATTEMPTS attempts")
                    }
                }
            }
        }
    }
    
    fun stopViewing() {
        Log.i(TAG, "Stopping viewer")
        shouldReconnect = false // Disable reconnection when manually stopped
        isStreaming = false
        streamJob?.cancel()
        streamJob = null
        frameCount = 0
        lastFrameTime = 0L
        reconnectAttempts = 0
        frameCallback = null
        onConnectedCallback = null
        onErrorCallback = null
    }
    
    fun cleanup() {
        stopViewing()
        scope.cancel()
    }
    
    fun isActive(): Boolean = isStreaming
}
