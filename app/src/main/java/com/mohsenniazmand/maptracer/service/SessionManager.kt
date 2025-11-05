package com.mohsenniazmand.maptracer.service

import android.location.Location
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.mohsenniazmand.maptracer.data.IS_DEVELOPMENT_MODE
import com.mohsenniazmand.maptracer.data.dao.PendingSessionDao
import com.mohsenniazmand.maptracer.data.model.MovementSession
import com.mohsenniazmand.maptracer.data.model.PendingSession
import com.mohsenniazmand.maptracer.domain.usecase.SyncSessionsUseCase
import com.mohsenniazmand.maptracer.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val syncSessionsUseCase: SyncSessionsUseCase,
    private val pendingSessionDao: PendingSessionDao
) {
    companion object {
        // Development mode: optimized for emulator testing with minimal thresholds
        // Production mode: realistic thresholds for real-world usage
        private val MAX_POINTS_IN_MEMORY = if (IS_DEVELOPMENT_MODE) 50 else 3000
        private val MIN_SPEED_THRESHOLD = if (IS_DEVELOPMENT_MODE) 0.5 else 2.0 // km/h - changed from 0.0 to prevent sessions starting with speed=0
        private val GPS_NOISE_THRESHOLD = if (IS_DEVELOPMENT_MODE) 0.3 else 0.8 // km/h
        private val STOPPED_DURATION_THRESHOLD_MS = if (IS_DEVELOPMENT_MODE) 7_000L else 60_000L // 3 seconds for dev, 60 seconds for prod
        private val FLUSH_POINT_INTERVAL = if (IS_DEVELOPMENT_MODE) 1 else 10
        private val MIN_SYNC_INTERVAL_MS = if (IS_DEVELOPMENT_MODE) 10_000L else 60_000L // 10 seconds for dev, 1 minute for prod
        
        // Validation thresholds for session quality
        private val MIN_SESSION_DURATION_MS =if (IS_DEVELOPMENT_MODE) 30_000L else 60_000L // 1 minute
        private const val MIN_SESSION_POINTS = 4 // Minimum 4 points
        private const val MIN_SESSION_DISTANCE_METERS = 100.0 // Minimum 100 meters
        // If points exceed this threshold, skip distance calculation (session is definitely valid)
        private const val SKIP_DISTANCE_CALCULATION_THRESHOLD = 10 // Skip distance check if points >= 10
    }

    private val mutex = Mutex()
    private val sessionScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val currentPoints = mutableListOf<LatLng>()
    private var stoppedStartTime: Long? = null
    private var currentSession: MovementSession? = null
    private var lastFlushPointCount = 0
    
    // Sync throttling
    private var lastSyncTime: Long = 0
    
    // For calculating speed from location changes
    private var lastLocation: Location? = null
    private var lastLocationTime: Long = 0

    init {
        sessionScope.launch { restoreCurrentSession() }
    }

    private suspend fun restoreCurrentSession() {
        mutex.withLock {
            val pending = pendingSessionDao.getCurrentSession()
            pending?.let {
                currentSession = it.session
                // Decode points from saved session
                if (it.session.points.isNotEmpty()) {
                    try {
                        currentPoints.clear()
                        val decodedPoints = PolyUtil.decode(it.session.points)
                        currentPoints.addAll(decodedPoints)
                    } catch (e: Exception) {
                        Logger.error("SESSION MANAGER", "Failed to decode points from session ${it.session.id}", e)
                        currentPoints.clear()
                    }
                } else {
                    currentPoints.clear()
                }
                lastFlushPointCount = currentPoints.size
                stoppedStartTime = null
            }
        }
    }

    private fun encodePoints(): String {
        return PolyUtil.encode(currentPoints)
    }
    
    private fun calculateSessionDistance(points: List<LatLng>): Float {
        if (points.size < 2) {
            return 0f
        }
        
        var totalDistance = 0f
        for (i in 0 until points.size - 1) {
            val point1 = points[i]
            val point2 = points[i + 1]
            
            // Create Location objects for distance calculation
            val location1 = Location("").apply {
                latitude = point1.latitude
                longitude = point1.longitude
            }
            val location2 = Location("").apply {
                latitude = point2.latitude
                longitude = point2.longitude
            }
            
            totalDistance += location1.distanceTo(location2)
        }
        
        return totalDistance
    }
    
    /**
     * Validates if a session meets quality criteria before syncing
     * @param session The session to validate
     * @param points The points list (for distance calculation)
     * @return true if session is valid, false otherwise
     */
    private fun isValidSessionForSync(session: MovementSession, points: List<LatLng>): Boolean {
        val now = System.currentTimeMillis()
        val endTime = session.endTime ?: now
        val duration = endTime - session.startTime
        val pointCount = points.size
        
        // Must have minimum points
        if (pointCount < MIN_SESSION_POINTS) {
            return false
        }
        
        // Must have minimum duration
        if (duration < MIN_SESSION_DURATION_MS) {
            return false
        }
        
        // For smaller sessions, check distance
        if (pointCount < SKIP_DISTANCE_CALCULATION_THRESHOLD) {
            val distance = calculateSessionDistance(points)
            if (distance < MIN_SESSION_DISTANCE_METERS) {
                return false
            }
        }
        
        return true
    }
    
    private fun calculateSpeed(location: Location, now: Long): Double {
        // First try to use location.speed if available and valid
        if (location.hasSpeed() && location.speed >= 0) {
            return location.speed * 3.6 // Convert m/s to km/h
        }
        
        // Fallback: calculate speed from location changes
        lastLocation?.let { lastLoc ->
            val distance = lastLoc.distanceTo(location) // Distance in meters
            val timeDelta = (now - lastLocationTime) / 1000.0 // Time in seconds
            
            if (timeDelta > 0) {
                val speedMs = distance / timeDelta // Speed in m/s
                val speedKmh = speedMs * 3.6 // Convert to km/h
                
                // Only return calculated speed if it's reasonable (0-150 km/h)
                if (speedKmh >= 0 && speedKmh <= 150) {
                    return speedKmh
                }
            }
        }
        
        // Default to 0 if we can't calculate
        return 0.0
    }

    private suspend fun flushCurrentSessionToDb() {
        currentSession?.let { session ->
            val now = System.currentTimeMillis()
            val endTime = session.endTime ?: now

            if (currentPoints.isNotEmpty()) {
                val updatedSession = session.copy(points = encodePoints(), endTime = endTime)
                val pending = PendingSession(
                    id = updatedSession.id,
                    session = updatedSession,
                    createdAt = updatedSession.startTime,
                    isCurrent = updatedSession.endTime == null
                )
                pendingSessionDao.insert(pending)
                lastFlushPointCount = currentPoints.size
                
                // Only sync if session is valid (prevents syncing invalid sessions)
                // SpaceRepositoryImpl will handle combining with pending sessions
                if (isValidSessionForSync(updatedSession, currentPoints)) {
                    syncCurrentSessionAsync(updatedSession)
                } else {
                    // Session is not valid yet, don't sync (will be validated on close)
                    Logger.error("SESSION MANAGER", "Skipping sync for session ${updatedSession.id}: not valid yet (points=${currentPoints.size}, duration=${endTime - updatedSession.startTime}ms)")
                }
            }
        }
    }
    
    private fun syncCurrentSessionAsync(session: MovementSession) {
        val now = System.currentTimeMillis()
        val timeSinceLastSync = now - lastSyncTime
        
        // If less than minimum interval has passed, skip sync
        if (timeSinceLastSync < MIN_SYNC_INTERVAL_MS) {
            return
        }
        
        // Decode points for validation
        val points = try {
            if (session.points.isNotEmpty()) {
                PolyUtil.decode(session.points)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Logger.error("SESSION MANAGER", "Failed to decode points for validation in session ${session.id}", e)
            emptyList()
        }
        
        // Validate session before syncing (prevents syncing invalid sessions)
        if (!isValidSessionForSync(session, points)) {
            val endTime = session.endTime ?: now
            val duration = endTime - session.startTime
            Logger.error("SESSION MANAGER", "Skipping sync for invalid session ${session.id}: duration=${duration}ms, points=${points.size}")
            return
        }
        
        // Enough time has passed and session is valid, sync now
        sessionScope.launch {
            try {
                Logger.error("SESSION MANAGER", "Syncing session ${session.id} to server")
                syncSessionsUseCase(session)
                lastSyncTime = System.currentTimeMillis()
            } catch (e: Exception) {
                Logger.error("SESSION MANAGER", "Sync failed for session ${session.id}: ${e.message}", e)
                // On error, still update lastSyncTime to prevent rapid retries
                lastSyncTime = System.currentTimeMillis()
            }
        }
    }

    private suspend fun closeCurrentSession() {
        currentSession?.let { session ->
            val now = System.currentTimeMillis()
            val endTime = session.endTime ?: now

            if (currentPoints.isNotEmpty()) {
                val completedSession = session.copy(points = encodePoints(), endTime = endTime)
                
                // Validate session quality
                val duration = endTime - completedSession.startTime
                val pointCount = currentPoints.size
                
                // Skip distance calculation if points exceed threshold (session is definitely valid)
                val isValidSession = if (pointCount >= SKIP_DISTANCE_CALCULATION_THRESHOLD) {
                    // If points are many, skip distance calculation (session is definitely valid)
                    duration >= MIN_SESSION_DURATION_MS && pointCount >= MIN_SESSION_POINTS
                } else {
                    // For smaller sessions, calculate distance
                    val distance = calculateSessionDistance(currentPoints)
                    duration >= MIN_SESSION_DURATION_MS && 
                    pointCount >= MIN_SESSION_POINTS && 
                    distance >= MIN_SESSION_DISTANCE_METERS
                }
                
                if (isValidSession) {
                    // Valid session: save and sync
                    val pending = PendingSession(
                        id = completedSession.id,
                        session = completedSession,
                        createdAt = completedSession.startTime,
                        isCurrent = false
                    )
                    pendingSessionDao.insert(pending)

                    // Sync completed session immediately (no throttle for completed sessions)
                    // SpaceRepositoryImpl will handle combining with pending sessions
                    sessionScope.launch {
                        try {
                            Logger.error("SESSION MANAGER", "Syncing completed session ${completedSession.id} to server")
                            syncSessionsUseCase(completedSession)
                            lastSyncTime = System.currentTimeMillis()
                        } catch (e: Exception) {
                            Logger.error("SESSION MANAGER", "Sync failed for session ${completedSession.id}: ${e.message}", e)
                            lastSyncTime = System.currentTimeMillis()
                        }
                    }
                } else {
                    // Invalid session: delete from database and don't sync
                    val distanceInfo = if (pointCount >= SKIP_DISTANCE_CALCULATION_THRESHOLD) {
                        "skipped (points=$pointCount)"
                    } else {
                        val distance = calculateSessionDistance(currentPoints)
                        "${String.format("%.2f", distance)}m"
                    }
                    Logger.error("SESSION MANAGER", "Invalid session ${completedSession.id}: duration=${duration}ms, points=$pointCount, distance=$distanceInfo - deleting from database")
                    pendingSessionDao.deleteById(completedSession.id)
                    // Don't sync to server
                }
            } else {
                // No points: just delete from database if exists
                Logger.error("SESSION MANAGER", "Session ${session.id} has no points - deleting from database")
                pendingSessionDao.deleteById(session.id)
            }

            currentPoints.clear()
            currentSession = null
            stoppedStartTime = null
            lastFlushPointCount = 0
        }
    }

    suspend fun onLocationUpdate(location: Location, now: Long = System.currentTimeMillis()) {
        mutex.withLock {
            // Calculate speed from location changes (more reliable than location.speed)
            val speed = calculateSpeed(location, now)
            
            val point = LatLng(location.latitude, location.longitude)
            
            // Update last location for next calculation
            lastLocation = location
            lastLocationTime = now

            currentSession?.let { session ->
                // مدیریت توقف کوتاه
                if (speed <= GPS_NOISE_THRESHOLD) {
                    if (stoppedStartTime == null) {
                        stoppedStartTime = now
                    }
                    
                    // Check if stopped duration exceeded threshold
                    val stoppedDuration = now - stoppedStartTime!!
                    if (stoppedDuration >= STOPPED_DURATION_THRESHOLD_MS) {
                        currentSession = session.copy(endTime = stoppedStartTime!!) // Use stoppedStartTime as endTime, not current now
                        closeCurrentSession()
                        // Don't add point or continue - session is closed
                        return
                    }
                } else {
                    stoppedStartTime = null
                }

                currentPoints.add(point)

                // Flush دوره‌ای
                if (currentPoints.size - lastFlushPointCount >= FLUSH_POINT_INTERVAL) {
                    flushCurrentSessionToDb()
                }

                // محدودیت max points
                if (currentPoints.size >= MAX_POINTS_IN_MEMORY) {
                    currentSession = session.copy(endTime = now)
                    closeCurrentSession()
                    startNewSession(now)
                    currentPoints.add(point)
                }
            } ?: run {
                // No current session - only start new one if speed is above threshold
                if (speed >= MIN_SPEED_THRESHOLD) {
                    Logger.error("SESSION MANAGER", "Starting new session: speed=${String.format("%.2f", speed)} km/h")
                    startNewSession(now)
                    currentPoints.add(point)
                }
            }
        }
    }

    private suspend fun startNewSession(startTime: Long) {
        pendingSessionDao.clearCurrentSession()
        val newSession = MovementSession(
            id = UUID.randomUUID().toString(),
            points = "",
            startTime = startTime
        )
        val pending = PendingSession(
            id = newSession.id,
            session = newSession,
            createdAt = startTime,
            isCurrent = true
        )
        pendingSessionDao.insert(pending)

        currentSession = newSession
        currentPoints.clear()
        stoppedStartTime = null
        lastFlushPointCount = 0

        Logger.error("SESSION MANAGER", "Started new session ${newSession.id}")
    }

    suspend fun cleanup() {
        mutex.withLock {
            currentSession?.let { session ->
                currentSession = session.copy(endTime = System.currentTimeMillis())
                closeCurrentSession()
            }
        }
        
        sessionScope.coroutineContext.cancelChildren()
    }
}