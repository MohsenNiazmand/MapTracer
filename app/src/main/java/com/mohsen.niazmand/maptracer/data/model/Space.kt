package com.mohsen.niazmand.maptracer.data.model

data class Space(
    val id: Int?,
    val name: String?,
    val password: String?,
    val membersCount: Int?,
    val ownerId: Int?,
    val members : List<User>?,
    val updatedAt: String?,
    val createdAt: String?,
)
