package com.mohsenniazmand.maptracer.data.model

import java.io.Serializable

data class SyncSessionsRequest(
    val sessions: List<MovementSession>
) : Serializable

