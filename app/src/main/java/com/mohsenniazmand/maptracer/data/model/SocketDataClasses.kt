package com.mohsenniazmand.maptracer.data.model

data class NewJoinRequest(
    val spaceId: Int?,
    val userId: Int?,
    val username: String?,
    val timestamp: Long?
)

data class LeaveSpaceResponse(
    val userId: Int?,
    val spaceId: Int?,
    val username: String?,
    val message: String?,
    val timestamp: Long?
)

data class DeleteSpaceResponse(
    val spaceId: Int?,
    val message: String?,
    val timestamp: Long?
)

data class ManageSpaceResponse(
    val spaceId: Int?,
    val userId: Int?,
    val spaceName: String?,
    val userName: String?,
    val message: String?,
    val timestamp: Long?
)

data class ReceivedLocationResponse(
    val userId: Int?,
    val userName: String?,
    val profilePicture: String?,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long?,
    val points: String?,
    val averageSpeed: Double?,
)

enum class ConnectionStatus {
    CONNECTED,
    CONNECTING,
    DISCONNECTED
} 