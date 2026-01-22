package com.hackathon.predator.data.model

data class CameraSession(
    val id: String,
    val cameraId: String,
    val userId: String,
    val deviceName: String,
    val pairingCode: String,
    val status: CameraStatus = CameraStatus.PAIRING,
    val createdAt: Long = System.currentTimeMillis()
)

enum class CameraStatus {
    PAIRING,
    CONNECTING,
    CONNECTED,
    STREAMING,
    DISCONNECTED,
    ERROR
}

data class SignalingMessage(
    val type: String, // offer, answer, ice-candidate
    val from: String,
    val to: String,
    val data: String
)
