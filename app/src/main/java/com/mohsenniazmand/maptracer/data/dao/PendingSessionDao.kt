package com.mohsenniazmand.maptracer.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mohsenniazmand.maptracer.data.model.PendingSession

@Dao
interface PendingSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pendingSession: PendingSession)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pendingSessions: List<PendingSession>)

    @Query("SELECT COUNT(*) FROM pending_sessions WHERE isCurrent = 0")
    suspend fun getPendingSessionsCount(): Int

    @Query("DELETE FROM pending_sessions WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM pending_sessions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM pending_sessions")
    suspend fun deleteAll()

    @Query("DELETE FROM pending_sessions WHERE id IN (SELECT id FROM pending_sessions ORDER BY createdAt ASC LIMIT :count)")
    suspend fun deleteOldest(count: Int)

    @Query("SELECT id FROM pending_sessions ORDER BY createdAt ASC LIMIT :count")
    suspend fun getOldestIds(count: Int): List<String>

    // Current session operations
    @Query("SELECT * FROM pending_sessions WHERE isCurrent = 1 LIMIT 1")
    suspend fun getCurrentSession(): PendingSession?

    @Query("UPDATE pending_sessions SET isCurrent = 0 WHERE isCurrent = 1")
    suspend fun clearCurrentSession()

    @Query("DELETE FROM pending_sessions WHERE isCurrent = 1")
    suspend fun deleteCurrentSession()

    @Query("SELECT * FROM pending_sessions WHERE isCurrent = 0 ORDER BY createdAt ASC")
    suspend fun getAllPendingSessions(): List<PendingSession>
}

