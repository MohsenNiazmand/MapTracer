package com.mohsenniazmand.maptracer.data.model

import java.io.Serializable

data class SyncSessionsResponse(
    val message: String,
    val syncedCount: Int,
    val totalSessions: Int
) : Serializable

