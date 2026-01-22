package com.hackathon.predator.data.local

import androidx.room.*
import com.hackathon.predator.data.model.Camera
import kotlinx.coroutines.flow.Flow

@Dao
interface CameraDao {
    @Query("SELECT * FROM cameras ORDER BY addedTimestamp DESC")
    fun getAllCameras(): Flow<List<Camera>>

    @Query("SELECT * FROM cameras WHERE id = :cameraId")
    suspend fun getCameraById(cameraId: Int): Camera?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCamera(camera: Camera): Long

    @Update
    suspend fun updateCamera(camera: Camera)

    @Delete
    suspend fun deleteCamera(camera: Camera)

    @Query("DELETE FROM cameras WHERE id = :cameraId")
    suspend fun deleteCameraById(cameraId: Int)
}
