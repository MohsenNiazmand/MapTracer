package com.mohsenniazmand.maptracer.data.model

import java.io.Serializable
data class MovementSession(
    val id: String, // Format: uuid
    val points: String, // Encoded polyline
    val startTime: Long,
    val endTime: Long? = null, // Can be null if session is still ongoing
) : Serializable
