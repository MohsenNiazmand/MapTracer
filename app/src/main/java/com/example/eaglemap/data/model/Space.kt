package com.example.eaglemap.data.model

data class Space(
    val id: Int?,
    val name: String?,
    val ownerId: Int?,
    val userSpace: UserSpace?,
    val owner: Owner?,
    val updatedAt: String?,
    val createdAt: String?,
)