package com.hackathon.predator.utils

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

object ErrorHandler {
    
    private val gson = Gson()
    
    /**
     * Parses error response from backend and returns a user-friendly message
     */
    fun parseErrorMessage(errorResponse: String): String {
        return try {
            // Try to parse as JSON
            val errorMap = gson.fromJson(errorResponse, Map::class.java) as? Map<*, *>
            
            when {
                // Handle Supabase auth errors
                errorMap?.containsKey("error_description") == true -> {
                    val description = errorMap["error_description"] as? String
                    formatAuthError(description)
                }
                
                errorMap?.containsKey("msg") == true -> {
                    val msg = errorMap["msg"] as? String
                    formatValidationError(msg, errorMap)
                }
                
                errorMap?.containsKey("message") == true -> {
                    val message = errorMap["message"] as? String
                    formatGenericError(message)
                }
                
                errorMap?.containsKey("error") == true -> {
                    val error = errorMap["error"] as? String
                    formatGenericError(error)
                }
                
                else -> "An unexpected error occurred. Please try again."
            }
        } catch (e: JsonSyntaxException) {
            // If not JSON, try to extract meaningful message
            extractErrorFromText(errorResponse)
        } catch (e: Exception) {
            "An unexpected error occurred. Please try again."
        }
    }
    
    /**
     * Formats authentication-related errors
     */
    private fun formatAuthError(description: String?): String {
        return when {
            description == null -> "Authentication failed. Please try again."
            
            description.contains("invalid", ignoreCase = true) && 
            description.contains("credentials", ignoreCase = true) -> 
                "Invalid email or password. Please check your credentials and try again."
            
            description.contains("email", ignoreCase = true) && 
            description.contains("already", ignoreCase = true) -> 
                "This email is already registered. Please login or use a different email."
            
            description.contains("weak", ignoreCase = true) && 
            description.contains("password", ignoreCase = true) -> 
                "Password is too weak. Please use at least 6 characters with a mix of letters and numbers."
            
            description.contains("invalid", ignoreCase = true) && 
            description.contains("email", ignoreCase = true) -> 
                "Invalid email format. Please enter a valid email address."
            
            description.contains("not found", ignoreCase = true) -> 
                "Account not found. Please check your email or register a new account."
            
            description.contains("confirm", ignoreCase = true) && 
            description.contains("email", ignoreCase = true) -> 
                "Please verify your email address before logging in."
            
            else -> description
        }
    }
    
    /**
     * Formats validation errors from backend
     */
    private fun formatValidationError(msg: String?, errorMap: Map<*, *>): String {
        if (msg == null) return "Validation error. Please check your input."
        
        // Check for specific validation issues
        val reasons = errorMap["reasons"] as? List<*>
        
        return when {
            msg.contains("weak_password", ignoreCase = true) || 
            reasons?.any { it.toString().contains("length", ignoreCase = true) } == true -> 
                "Password must be at least 6 characters long."
            
            msg.contains("invalid_email", ignoreCase = true) -> 
                "Please enter a valid email address."
            
            msg.contains("email_exists", ignoreCase = true) -> 
                "This email is already registered. Please login instead."
            
            msg.contains("required", ignoreCase = true) -> 
                "All fields are required. Please fill in all information."
            
            else -> msg
        }
    }
    
    /**
     * Formats generic error messages
     */
    private fun formatGenericError(message: String?): String {
        return when {
            message == null -> "An error occurred. Please try again."
            
            message.contains("network", ignoreCase = true) || 
            message.contains("connection", ignoreCase = true) -> 
                "Network error. Please check your internet connection and try again."
            
            message.contains("timeout", ignoreCase = true) -> 
                "Request timed out. Please try again."
            
            message.contains("server", ignoreCase = true) -> 
                "Server error. Please try again later."
            
            else -> message
        }
    }
    
    /**
     * Extracts error message from plain text response
     */
    private fun extractErrorFromText(text: String): String {
        return when {
            text.contains("weak_password", ignoreCase = true) -> 
                "Password must be at least 6 characters long."
            
            text.contains("invalid_credentials", ignoreCase = true) -> 
                "Invalid email or password. Please try again."
            
            text.contains("email_exists", ignoreCase = true) -> 
                "This email is already registered. Please login instead."
            
            text.contains("network", ignoreCase = true) -> 
                "Network error. Please check your internet connection."
            
            text.contains("400") -> 
                "Invalid request. Please check your input and try again."
            
            text.contains("401") -> 
                "Authentication failed. Please check your credentials."
            
            text.contains("403") -> 
                "Access denied. You don't have permission to perform this action."
            
            text.contains("404") -> 
                "Resource not found. Please try again."
            
            text.contains("500") -> 
                "Server error. Please try again later."
            
            else -> "An unexpected error occurred. Please try again."
        }
    }
    
    /**
     * Formats network-related exceptions
     */
    fun formatException(exception: Exception): String {
        return when (exception) {
            is java.net.UnknownHostException -> 
                "Unable to connect. Please check your internet connection."
            
            is java.net.SocketTimeoutException -> 
                "Connection timed out. Please try again."
            
            is java.net.ConnectException -> 
                "Unable to reach server. Please check your internet connection."
            
            is javax.net.ssl.SSLException -> 
                "Secure connection failed. Please try again."
            
            else -> exception.message?.let { parseErrorMessage(it) } 
                ?: "An unexpected error occurred. Please try again."
        }
    }
}
