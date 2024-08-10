package com.example.eaglemap.data.model

data class UserState(
    val id: Int = 0,
    val username: String,
    val email: String,
    val profilePicture: String?,
    val spaces: List<Space>?
)
