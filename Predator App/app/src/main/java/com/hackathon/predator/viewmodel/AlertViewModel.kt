package com.hackathon.predator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hackathon.predator.data.local.PredatorDatabase
import com.hackathon.predator.data.model.Alert
import com.hackathon.predator.data.model.AlertType
import com.hackathon.predator.data.repository.AlertRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlertViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: AlertRepository
    
    private val _alerts = MutableStateFlow<List<Alert>>(emptyList())
    val alerts: StateFlow<List<Alert>> = _alerts.asStateFlow()

    private val _selectedAlert = MutableStateFlow<Alert?>(null)
    val selectedAlert: StateFlow<Alert?> = _selectedAlert.asStateFlow()

    init {
        val database = PredatorDatabase.getDatabase(application)
        repository = AlertRepository(database.alertDao())
        loadAlerts()
        insertDummyAlerts()
    }

    private fun loadAlerts() {
        viewModelScope.launch {
            repository.getAllAlerts().collect { alertList ->
                _alerts.value = alertList
            }
        }
    }

    private fun insertDummyAlerts() {
        viewModelScope.launch {
            val currentTime = System.currentTimeMillis()
            val dummyAlerts = listOf(
                Alert(
                    type = AlertType.INTRUSION.name,
                    cameraName = "Front Gate",
                    cameraId = 1,
                    threatScore = 85,
                    timestamp = currentTime - 3600000,
                    description = "Unauthorized person detected at front gate"
                ),
                Alert(
                    type = AlertType.MOTION_DETECTED.name,
                    cameraName = "Parking Lot",
                    cameraId = 2,
                    threatScore = 45,
                    timestamp = currentTime - 7200000,
                    description = "Motion detected in restricted area"
                ),
                Alert(
                    type = AlertType.SUSPICIOUS_ACTIVITY.name,
                    cameraName = "Back Entrance",
                    cameraId = 3,
                    threatScore = 72,
                    timestamp = currentTime - 10800000,
                    description = "Suspicious behavior detected"
                ),
                Alert(
                    type = AlertType.OBJECT_DETECTED.name,
                    cameraName = "Main Lobby",
                    cameraId = 4,
                    threatScore = 28,
                    timestamp = currentTime - 14400000,
                    description = "Unattended object detected"
                ),
                Alert(
                    type = AlertType.UNAUTHORIZED_ACCESS.name,
                    cameraName = "Server Room",
                    cameraId = 5,
                    threatScore = 95,
                    timestamp = currentTime - 18000000,
                    description = "Unauthorized access attempt detected"
                )
            )
            repository.insertAlerts(dummyAlerts)
        }
    }

    fun selectAlert(alert: Alert) {
        _selectedAlert.value = alert
        viewModelScope.launch {
            repository.markAsRead(alert.id)
        }
    }

    suspend fun getAlertById(alertId: Int): Alert? {
        return repository.getAlertById(alertId)
    }
}
