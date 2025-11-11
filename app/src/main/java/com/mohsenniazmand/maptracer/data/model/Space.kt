package com.mohsenniazmand.maptracer.data.model

data class Space(
    val id: Int?,
    val name: String?,
    val imageUrl: String?,
    val password: String?,
    val membersCount: Int?,
    val ownerId: Int?,
    val members : List<User>?,
    val updatedAt: String?,
    val createdAt: String?,
)
