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
 */
class MjpegStreamViewer(
    private val streamUrl: String
) {
    private val client = OkHttpClient()
    private var isStreaming = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var streamJob: Job? = null
    
    private var frameCallback: ((Bitmap) -> Unit)? = null
    private var frameCount = 0
    
    companion object {
        private const val TAG = "MjpegStreamViewer"
        private const val BOUNDARY = "--"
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
        
        Log.i(TAG, "=== MJPEG STREAM VIEWER ===")
        Log.i(TAG, "Stream URL: $streamUrl")
        
        streamJob = scope.launch {
            try {
                val request = Request.Builder()
                    .url(streamUrl)
                    .get()
                    .build()
                
                val response = client.newCall(request).execute()
                
                if (!response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        onError("Failed to connect: ${response.code}")
                    }
                    return@launch
                }
                
                Log.i(TAG, "✅ Connected to stream")
                isStreaming = true
                
                withContext(Dispatchers.Main) {
                    onConnected()
                }
                
                // Read MJPEG stream
                val inputStream = response.body?.byteStream()
                val buffer = ByteArrayOutputStream()
                var inFrame = false
                
                inputStream?.use { stream ->
                    val byteBuffer = ByteArray(1024)
                    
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
                                        val frameData = buffer.toByteArray()
                                        val bitmap = BitmapFactory.decodeByteArray(frameData, 0, frameData.size)
                                        
                                        if (bitmap != null) {
                                            frameCount++
                                            if (frameCount % 30 == 0) {
                                                Log.d(TAG, "📺 Received $frameCount frames")
                                            }
                                            
                                            withContext(Dispatchers.Main) {
                                                frameCallback?.invoke(bitmap)
                                            }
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
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Connection failed")
                }
            }
        }
    }
    
    fun stopViewing() {
        Log.i(TAG, "Stopping viewer")
        isStreaming = false
        streamJob?.cancel()
        streamJob = null
        frameCount = 0
        frameCallback = null
    }
    
    fun cleanup() {
        stopViewing()
        scope.cancel()
    }
    
    fun isActive(): Boolean = isStreaming
}
