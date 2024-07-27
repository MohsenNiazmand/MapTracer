package com.example.eaglemap.data.model

data class Space(
    val id: Int,
    val name: String,
    val ownerId: Int,
    val membersCount: Int,
    val members: User
)