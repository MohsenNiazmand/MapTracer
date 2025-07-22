package com.mnz.maptracer.data.model


data class RefreshTokenResponse (
    val message: String?,
    val accessToken: String?,
    val refreshToken: String?,
)