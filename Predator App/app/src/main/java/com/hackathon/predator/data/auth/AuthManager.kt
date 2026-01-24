package com.hackathon.predator.data.auth

import android.content.Context
import com.google.gson.Gson
import com.hackathon.predator.BuildConfig
import com.hackathon.predator.data.local.SecureStorage
import com.hackathon.predator.data.model.*
import com.hackathon.predator.utils.ErrorHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class AuthManager private constructor(context: Context) {
    
    private val secureStorage = SecureStorage(context)
    private val gson = Gson()
    
    companion object {
        @Volatile
        private var INSTANCE: AuthManager? = null
        
        fun getInstance(context: Context): AuthManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AuthManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    private val supabaseUrl = BuildConfig.SUPABASE_URL
    private val supabaseKey = BuildConfig.SUPABASE_KEY
    
    suspend fun register(name: String, email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$supabaseUrl/auth/v1/signup")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "POST"
                setRequestProperty("apikey", supabaseKey)
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            
            // Supabase expects data in user_metadata
            val requestBody = mapOf(
                "email" to email,
                "password" to password,
                "data" to mapOf("name" to name)
            )
            
            val writer = OutputStreamWriter(connection.outputStream)
            writer.write(gson.toJson(requestBody))
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()
                
                val responseMap = gson.fromJson(response, Map::class.java) as Map<*, *>
                
                // Check if this is a user object (no session) or a session response
                val hasAccessToken = responseMap.containsKey("access_token") || 
                                    responseMap.containsKey("session")
                
                if (!hasAccessToken) {
                    // Email confirmation is enabled - user created but not logged in
                    val userId = responseMap["id"] as? String
                        ?: return@withContext Result.failure(Exception("No user ID in response"))
                    
                    val userEmail = responseMap["email"] as? String ?: email
                    
                    // Return success but indicate email confirmation is needed
                    return@withContext Result.failure(
                        Exception("Registration successful! Please check your email ($userEmail) to confirm your account, then login.")
                    )
                }
                
                // Has access token - auto-login after registration
                val accessToken = (responseMap["access_token"] 
                    ?: responseMap["session"]?.let { (it as? Map<*, *>)?.get("access_token") }) as? String
                    ?: return@withContext Result.failure(Exception("No access token in response"))
                
                val refreshToken = (responseMap["refresh_token"] 
                    ?: responseMap["session"]?.let { (it as? Map<*, *>)?.get("refresh_token") }) as? String ?: ""
                
                val userMap = (responseMap["user"] as? Map<*, *>) ?: responseMap
                
                val userId = userMap["id"] as? String
                    ?: return@withContext Result.failure(Exception("No user ID in response"))
                
                val userEmail = userMap["email"] as? String ?: email
                
                // Save auth data
                secureStorage.saveAuthData(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    userId = userId,
                    email = userEmail,
                    name = name,
                    role = "owner"
                )
                
                val user = User(
                    id = userId,
                    email = userEmail,
                    name = name,
                    role = "owner"
                )
                
                Result.success(user)
            } else {
                val errorReader = BufferedReader(InputStreamReader(connection.errorStream ?: connection.inputStream))
                val errorResponse = errorReader.readText()
                errorReader.close()
                
                val errorMessage = ErrorHandler.parseErrorMessage(errorResponse)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.formatException(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$supabaseUrl/auth/v1/token?grant_type=password")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "POST"
                setRequestProperty("apikey", supabaseKey)
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            
            val requestBody = mapOf(
                "email" to email,
                "password" to password
            )
            
            val writer = OutputStreamWriter(connection.outputStream)
            writer.write(gson.toJson(requestBody))
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()
                
                // Parse response as a generic map
                val responseMap = gson.fromJson(response, Map::class.java) as Map<*, *>
                
                val accessToken = responseMap["access_token"] as? String
                    ?: return@withContext Result.failure(Exception("No access token in response"))
                
                val refreshToken = responseMap["refresh_token"] as? String ?: ""
                
                val userMap = responseMap["user"] as? Map<*, *>
                    ?: return@withContext Result.failure(Exception("No user data in response"))
                
                val userId = userMap["id"] as? String
                    ?: return@withContext Result.failure(Exception("No user ID in response"))
                
                val userEmail = userMap["email"] as? String ?: email
                
                // Try to get name from user_metadata
                val userMetadata = userMap["user_metadata"] as? Map<*, *>
                val userName = userMetadata?.get("name") as? String ?: "User"
                
                // Fetch user profile from profiles table
                val profile = fetchUserProfile(userId, accessToken)
                
                // Save auth data
                secureStorage.saveAuthData(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    userId = userId,
                    email = userEmail,
                    name = profile?.name ?: userName,
                    role = profile?.role ?: "owner"
                )
                
                val user = User(
                    id = userId,
                    email = userEmail,
                    name = profile?.name ?: userName,
                    role = profile?.role ?: "owner"
                )
                
                Result.success(user)
            } else {
                val errorReader = BufferedReader(InputStreamReader(connection.errorStream ?: connection.inputStream))
                val errorResponse = errorReader.readText()
                errorReader.close()
                
                val errorMessage = ErrorHandler.parseErrorMessage(errorResponse)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.formatException(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    private fun fetchUserProfile(userId: String, token: String): User? {
        return try {
            val url = URL("$supabaseUrl/rest/v1/profiles?id=eq.$userId&select=*")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "GET"
                setRequestProperty("apikey", supabaseKey)
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", "application/json")
            }
            
            val responseCode = connection.responseCode
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()
                
                val profiles = gson.fromJson(response, Array<User>::class.java)
                profiles.firstOrNull()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val token = secureStorage.getAccessToken()
            
            if (token != null) {
                val url = URL("$supabaseUrl/auth/v1/logout")
                val connection = url.openConnection() as HttpURLConnection
                
                connection.apply {
                    requestMethod = "POST"
                    setRequestProperty("apikey", supabaseKey)
                    setRequestProperty("Authorization", "Bearer $token")
                }
                
                connection.responseCode // Execute request
            }
            
            // Clear local storage regardless of API response
            secureStorage.clearAuthData()
            
            Result.success(Unit)
        } catch (e: Exception) {
            // Still clear local storage even if API call fails
            secureStorage.clearAuthData()
            Result.success(Unit)
        }
    }
    
    fun isLoggedIn(): Boolean {
        return secureStorage.isLoggedIn()
    }
    
    fun getCurrentUser(): User? {
        val userId = secureStorage.getUserId() ?: return null
        val email = secureStorage.getUserEmail() ?: return null
        val name = secureStorage.getUserName() ?: return null
        val role = secureStorage.getUserRole() ?: return null
        
        return User(
            id = userId,
            email = email,
            name = name,
            role = role
        )
    }
    
    fun getAccessToken(): String? {
        return secureStorage.getAccessToken()
    }
}
