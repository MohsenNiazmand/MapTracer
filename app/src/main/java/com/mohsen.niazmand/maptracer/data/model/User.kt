package com.mohsen.niazmand.maptracer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "user")
data class User(
    @PrimaryKey
    val id: Int = 0,
    val spaceId: Int?,
    val username: String?,
    val email: String?,
    val profilePicture: String?,
    val role: String?,
    val lastLocation: LastLocation?,
) : Serializable
