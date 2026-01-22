package com.hackathon.predator.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alerts")
data class Alert(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val type: String,
    val cameraName: String,
    val cameraId: Int,
    val threatScore: Int,
    val timestamp: Long,
    val description: String = "",
    val isRead: Boolean = false
)

enum class AlertType {
    INTRUSION,
    MOTION_DETECTED,
    SUSPICIOUS_ACTIVITY,
    UNAUTHORIZED_ACCESS,
    OBJECT_DETECTED
}
