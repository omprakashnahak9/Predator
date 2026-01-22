package com.hackathon.predator.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cameras")
data class Camera(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val location: String,
    val streamUrl: String,
    val isActive: Boolean = true,
    val addedTimestamp: Long = System.currentTimeMillis()
)
