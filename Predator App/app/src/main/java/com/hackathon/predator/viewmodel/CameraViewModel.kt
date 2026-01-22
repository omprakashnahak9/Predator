package com.hackathon.predator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hackathon.predator.data.local.PredatorDatabase
import com.hackathon.predator.data.model.Camera
import com.hackathon.predator.data.repository.CameraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CameraViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: CameraRepository
    
    private val _cameras = MutableStateFlow<List<Camera>>(emptyList())
    val cameras: StateFlow<List<Camera>> = _cameras.asStateFlow()

    private val _selectedCamera = MutableStateFlow<Camera?>(null)
    val selectedCamera: StateFlow<Camera?> = _selectedCamera.asStateFlow()

    init {
        val database = PredatorDatabase.getDatabase(application)
        repository = CameraRepository(database.cameraDao())
        loadCameras()
    }

    private fun loadCameras() {
        viewModelScope.launch {
            repository.getAllCameras().collect { cameraList ->
                _cameras.value = cameraList
            }
        }
    }

    fun addCamera(name: String, location: String, streamUrl: String) {
        viewModelScope.launch {
            val camera = Camera(
                name = name,
                location = location,
                streamUrl = streamUrl
            )
            repository.insertCamera(camera)
        }
    }

    fun selectCamera(camera: Camera) {
        _selectedCamera.value = camera
    }

    fun deleteCamera(camera: Camera) {
        viewModelScope.launch {
            repository.deleteCamera(camera)
        }
    }

    suspend fun getCameraById(cameraId: Int): Camera? {
        return repository.getCameraById(cameraId)
    }
}
