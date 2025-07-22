package com.mnz.maptracer.data.model


data class ManageUserSpaceResponse(
    val message: String?,
    val userId: Int?,
    val action: String,
    val error: String?
)
