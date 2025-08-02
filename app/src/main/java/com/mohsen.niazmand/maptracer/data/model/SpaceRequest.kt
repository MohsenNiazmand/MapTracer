package com.mohsen.niazmand.maptracer.data.model
data class CreateSpaceRequest(
    val name: String,
    val password: String
)

data class JoinSpaceRequest(
    val spaceName: String,
    val password: String
)

