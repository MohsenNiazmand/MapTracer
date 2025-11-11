package com.mohsenniazmand.maptracer.data.repository

import com.mohsenniazmand.maptracer.data.dao.PendingSessionDao
import com.mohsenniazmand.maptracer.data.model.CommonResponse
import com.mohsenniazmand.maptracer.data.model.CreateSpaceRequest
import com.mohsenniazmand.maptracer.data.model.GetSessionsResponse
import com.mohsenniazmand.maptracer.data.model.JoinRequest
import com.mohsenniazmand.maptracer.data.model.JoinSpaceRequest
import com.mohsenniazmand.maptracer.data.model.ManageMembersBody
import com.mohsenniazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsenniazmand.maptracer.data.model.MovementSession
import com.mohsenniazmand.maptracer.data.model.PaginatedResponse
import com.mohsenniazmand.maptracer.data.model.PendingSession
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.data.model.SyncSessionsRequest
import com.mohsenniazmand.maptracer.data.model.SyncSessionsResponse
import com.mohsenniazmand.maptracer.data.model.UploadSpaceImageResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.data.remote.ApiService
import com.mohsenniazmand.maptracer.domain.repository.SpaceRepository
import com.mohsenniazmand.maptracer.util.ErrorHandler
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.SecureStorage
import okhttp3.MultipartBody
import javax.inject.Inject

class SpaceRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val secureStorage: SecureStorage,
    private val pendingSessionDao: PendingSessionDao
) : SpaceRepository {
    override suspend fun createSpace(name: String, password: String): ResultBody<Space> {
        return try {
            val response = apiService.createSpace(CreateSpaceRequest(name, password))
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun joinSpace(
        spaceName: String,
        password: String
    ): ResultBody<CommonResponse> {
        return try {
            val response = apiService.joinSpace(JoinSpaceRequest(spaceName, password))
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun leaveSpace(spaceId: Int): ResultBody<CommonResponse> {
        return try {
            val response = apiService.leaveSpace(spaceId)
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun deleteSpace(spaceId: Int): ResultBody<CommonResponse> {
        return try {
            val response = apiService.deleteSpace(spaceId)
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun searchSpace(spaceName: String): ResultBody<List<Space>?> {
        return try {
            val response = apiService.searchSpace(spaceName)
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun manageSpace(
        action: String,
        userId: Int,
        spaceId: Int
    ): ResultBody<ManageUserSpaceResponse> {
        return try {
            val response = apiService.manageSpace(
                spaceId = spaceId,
                body = ManageMembersBody(userId = userId, action = action)
            )
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun viewSpace(spaceId: Int): ResultBody<Space> {
        return try {
            val response = apiService.viewSpace(spaceId)
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                if (response.code() == 404) {
                    secureStorage.saveSpaceId(-1)
                }
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun listSpaces(
        page: Int,
        perPage: Int,
        sortBy: String,
        order: String
    ): ResultBody<PaginatedResponse<Space>> {
        return try {
            val response = apiService.getSpaces(page, perPage, sortBy, order)
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun getLastLocations(spaceId: Int): ResultBody<List<User>?> {
        return try {
            val response = apiService.getLastLocations(spaceId)
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun getPendingJoinRequests(spaceId: Int): ResultBody<List<JoinRequest>> {
        return try {
            val response = apiService.getPendingJoinRequests(spaceId)
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun getMySessions(): ResultBody<GetSessionsResponse> {
        return try {
            val response = apiService.getMySessions()
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun getUserSessions(userId: Int): ResultBody<GetSessionsResponse> {
        return try {
            val response = apiService.getUserSessions(userId)
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun syncSessions(session: MovementSession): ResultBody<SyncSessionsResponse> {
        return try {
            // 1. Load pending sessions from DB (only completed sessions, not current)
            val pendingSessions = pendingSessionDao.getAllPendingSessions()
            
            // 2. Check if this session is already in DB
            val isSessionInDb = pendingSessions.any { it.id == session.id }
            
            // 3. Combine current session with pending sessions
            val sessionMap = mutableMapOf<String, Pair<MovementSession, Long>>()

            // Add existing pending sessions with their original createdAt
            pendingSessions.forEach { pending ->
                sessionMap[pending.id] = Pair(pending.session, pending.createdAt)
            }

            // Add current session (only if not already in DB)
            if (!isSessionInDb) {
                val currentTime = System.currentTimeMillis()
                sessionMap[session.id] = Pair(session, currentTime)
            }

            // 4. Sort by createdAt ascending (FIFO)
            val combinedSessions = sessionMap.values.sortedBy { it.second }.map { it.first }

            // 5. Keep only last 100 for sending to server
            val sessionsToSend = combinedSessions.takeLast(100)

            // 6. Send to server
            val response = apiService.syncSessions(SyncSessionsRequest(sessionsToSend))

            if (response.isSuccessful && response.body() != null) {
                // 7. On success, delete only completed sessions (not current active session)
                // Only delete sessions that have endTime (completed), not active ones
                val completedSessionIds = sessionsToSend
                    .filter { it.endTime != null } // Only completed sessions
                    .map { it.id }
                if (completedSessionIds.isNotEmpty()) {
                    pendingSessionDao.deleteByIds(completedSessionIds)
                }
                ResultBody.Success(response.body()!!)
            } else {
                // 8. On failure, save current session to DB with FIFO limit (if not already in DB)
                if (!isSessionInDb) {
                    savePendingSessionsWithFIFO(listOf(session), pendingSessionDao)
                }
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            // Exception -> save current session with FIFO (if not already in DB)
            try {
                val pendingSessions = pendingSessionDao.getAllPendingSessions()
                val isSessionInDb = pendingSessions.any { it.id == session.id }
                if (!isSessionInDb) {
                    savePendingSessionsWithFIFO(listOf(session), pendingSessionDao)
                }
            } catch (_: Exception) {
            }
            ErrorHandler.handle(e)
        }
    }

    override suspend fun deleteAllSessions() {
        try {
            pendingSessionDao.deleteAll()
        }catch (e: Exception){
            ErrorHandler.handle(e)
        }
    }

    private suspend fun savePendingSessionsWithFIFO(
        sessions: List<MovementSession>,
        dao: PendingSessionDao
    ) {
        if (sessions.isEmpty()) return

        val currentCount = dao.getPendingSessionsCount()
        val maxSessions = 100

        // Remove oldest if total exceeds maxSessions
        val totalAfterAdd = currentCount + sessions.size
        if (totalAfterAdd > maxSessions) {
            val toRemove = totalAfterAdd - maxSessions
            val oldestIds = dao.getOldestIds(toRemove)
            if (oldestIds.isNotEmpty()) {
                dao.deleteByIds(oldestIds)
            }
        }

        // Use current time for new sessions (they don't have existing createdAt)
        val currentTime = System.currentTimeMillis()
        val pendingSessions = sessions.map { session ->
            PendingSession(
                id = session.id,
                session = session,
                createdAt = currentTime,
                isCurrent = session.endTime == null // Active sessions are current
            )
        }
        dao.insertAll(pendingSessions)
    }

    override suspend fun uploadSpaceImage(spaceId: Int, image: MultipartBody.Part): ResultBody<UploadSpaceImageResponse> {
        return try {
            val response = apiService.uploadSpaceImage(spaceId, image)
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun deleteSpaceImage(spaceId: Int): ResultBody<CommonResponse> {
        return try {
            val response = apiService.deleteSpaceImage(spaceId)
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

}