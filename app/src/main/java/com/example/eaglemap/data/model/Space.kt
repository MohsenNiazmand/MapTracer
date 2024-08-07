package com.example.eaglemap.data.model

import java.time.Instant

data class Space(
    val id: Int?,
    val name: String?,
    val ownerId: Int?,
    val membersCount: Int?,
    val members: List<User>?,
    val updatedAt: Instant?,
    val createdAt: Instant?,
)