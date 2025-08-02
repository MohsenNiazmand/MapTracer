package com.mohsenniazmand.maptracer.data.model

import java.io.Serializable

data class LastLocation(
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long?
) : Serializable
