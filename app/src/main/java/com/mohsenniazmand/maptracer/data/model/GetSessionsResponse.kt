package com.mohsenniazmand.maptracer.data.model

import java.io.Serializable

data class GetSessionsResponse(
    val userId: Int,
    val sessions: List<MovementSession>,
    val totalCount: Int
) : Serializable

