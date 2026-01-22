package com.hackathon.predator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hackathon.predator.data.auth.AuthManager
import com.hackathon.predator.data.model.AuthState
import com.hackathon.predator.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    
    private val authManager = AuthManager.getInstance(application)
    
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        checkAuthStatus()
    }
    
    private fun checkAuthStatus() {
        val isLoggedIn = authManager.isLoggedIn()
        val user = authManager.getCurrentUser()
        
        _authState.value = AuthState(
            isAuthenticated = isLoggedIn,
            user = user,
            token = authManager.getAccessToken()
        )
    }
    
    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authState.value = _authState.value.copy(error = null)
            
            val result = authManager.register(name, email, password)
            
            result.onSuccess { user ->
                _authState.value = AuthState(
                    isAuthenticated = true,
                    user = user,
                    token = authManager.getAccessToken()
                )
            }.onFailure { error ->
                _authState.value = _authState.value.copy(
                    error = error.message ?: "Registration failed"
                )
            }
            
            _isLoading.value = false
        }
    }
    
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authState.value = _authState.value.copy(error = null)
            
            val result = authManager.login(email, password)
            
            result.onSuccess { user ->
                _authState.value = AuthState(
                    isAuthenticated = true,
                    user = user,
                    token = authManager.getAccessToken()
                )
            }.onFailure { error ->
                _authState.value = _authState.value.copy(
                    error = error.message ?: "Login failed"
                )
            }
            
            _isLoading.value = false
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            
            authManager.logout()
            
            _authState.value = AuthState(
                isAuthenticated = false,
                user = null,
                token = null
            )
            
            _isLoading.value = false
        }
    }
    
    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}
