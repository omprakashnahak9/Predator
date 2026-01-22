package com.hackathon.predator.data.repository

import com.google.gson.Gson
import com.hackathon.predator.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class CameraSessionData(
    val id: String,
    val session_id: String,
    val pairing_code: String,
    val camera_name: String,
    val status: String,
    val created_at: String? = null
)

class CameraSessionRepository {
    
    private val gson = Gson()
    private val supabaseUrl = BuildConfig.SUPABASE_URL
    private val supabaseKey = BuildConfig.SUPABASE_KEY
    
    suspend fun createSession(sessionId: String, pairingCode: String, cameraName: String): Result<CameraSessionData> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$supabaseUrl/rest/v1/camera_sessions")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "POST"
                setRequestProperty("apikey", supabaseKey)
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=representation")
                doOutput = true
            }
            
            val requestBody = mapOf(
                "session_id" to sessionId,
                "pairing_code" to pairingCode,
                "camera_name" to cameraName,
                "status" to "waiting"
            )
            
            val writer = OutputStreamWriter(connection.outputStream)
            writer.write(gson.toJson(requestBody))
            writer.flush()
            writer.close()
            
            if (connection.responseCode == HttpURLConnection.HTTP_CREATED || 
                connection.responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()
                
                val sessions = gson.fromJson(response, Array<CameraSessionData>::class.java)
                Result.success(sessions.first())
            } else {
                Result.failure(Exception("Failed to create session"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getSessionByCode(pairingCode: String): Result<CameraSessionData> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$supabaseUrl/rest/v1/camera_sessions?pairing_code=eq.$pairingCode&select=*")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "GET"
                setRequestProperty("apikey", supabaseKey)
                setRequestProperty("Content-Type", "application/json")
            }
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()
                
                val sessions = gson.fromJson(response, Array<CameraSessionData>::class.java)
                if (sessions.isNotEmpty()) {
                    Result.success(sessions.first())
                } else {
                    Result.failure(Exception("Session not found"))
                }
            } else {
                Result.failure(Exception("Failed to get session"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateSessionStatus(sessionId: String, status: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$supabaseUrl/rest/v1/camera_sessions?session_id=eq.$sessionId")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "PATCH"
                setRequestProperty("apikey", supabaseKey)
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
                doOutput = true
            }
            
            val requestBody = mapOf("status" to status)
            
            val writer = OutputStreamWriter(connection.outputStream)
            writer.write(gson.toJson(requestBody))
            writer.flush()
            writer.close()
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK || 
                connection.responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to update session"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
