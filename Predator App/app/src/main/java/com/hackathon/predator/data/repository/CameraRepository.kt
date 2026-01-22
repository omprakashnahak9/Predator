package com.hackathon.predator.data.repository

import com.hackathon.predator.data.local.CameraDao
import com.hackathon.predator.data.model.Camera
import kotlinx.coroutines.flow.Flow

class CameraRepository(private val cameraDao: CameraDao) {
    
    fun getAllCameras(): Flow<List<Camera>> = cameraDao.getAllCameras()

    suspend fun getCameraById(cameraId: Int): Camera? = cameraDao.getCameraById(cameraId)

    suspend fun insertCamera(camera: Camera): Long = cameraDao.insertCamera(camera)

    suspend fun updateCamera(camera: Camera) = cameraDao.updateCamera(camera)

    suspend fun deleteCamera(camera: Camera) = cameraDao.deleteCamera(camera)

    suspend fun deleteCameraById(cameraId: Int) = cameraDao.deleteCameraById(cameraId)
}
