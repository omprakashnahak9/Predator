package com.hackathon.predator.data.model

data class User(
    val id: String,
    val email: String,
    val name: String,
    val role: String = "owner"
)

data class AuthResponse(
    val access_token: String,
    val refresh_token: String? = null,
    val user: UserData? = null
)

data class UserData(
    val id: String,
    val email: String,
    val user_metadata: UserMetadata? = null
)

data class UserMetadata(
    val name: String? = null
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val data: Map<String, String>
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthState(
    val isAuthenticated: Boolean = false,
    val user: User? = null,
    val token: String? = null,
    val error: String? = null
)
