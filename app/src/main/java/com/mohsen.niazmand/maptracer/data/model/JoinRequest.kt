package com.mohsen.niazmand.maptracer.data.model

import java.io.Serializable

data class JoinRequest(
    val id: Int?,
    
    val userId: Int?,
    
    val spaceId: Int?,
    
    val timestamp: String?,
    
    val createdAt: String?,
    
    val updatedAt: String?,
    
    val user: User?
): Serializable

