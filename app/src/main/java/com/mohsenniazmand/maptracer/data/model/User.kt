package com.mohsenniazmand.maptracer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "user")
data class User(
    @PrimaryKey
    val id: Int = 0,
    val spaceId: Int?,
    val username: String?,
    val role: String?,
    val email: String?,
    val profilePicture: String?,
    val lastLocation: LastLocation?,
    val points: String? = null,
    val averageSpeed: Double?,
) : Serializable
