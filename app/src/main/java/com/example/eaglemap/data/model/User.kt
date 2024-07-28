package com.example.eaglemap.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(
    @PrimaryKey
    val id: Int = 0,
    val username: String,
    val email: String,
    val profilePicture: String?,
//    val spaces: List<Space>
)
