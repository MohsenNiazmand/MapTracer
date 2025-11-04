package com.mohsenniazmand.maptracer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "pending_sessions")
data class PendingSession(
    @PrimaryKey
    val id: String, // Same as MovementSession.id (e.g., "12_0")
    val session: MovementSession,
    val createdAt: Long = System.currentTimeMillis(), // For FIFO ordering
    val isCurrent: Boolean = false // true for active session, false for completed/pending sessions
) : Serializable

