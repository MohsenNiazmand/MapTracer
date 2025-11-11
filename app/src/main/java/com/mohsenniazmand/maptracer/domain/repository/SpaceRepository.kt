package com.mohsenniazmand.maptracer.domain.repository

import com.mohsenniazmand.maptracer.data.model.CommonResponse
import com.mohsenniazmand.maptracer.data.model.GetSessionsResponse
import com.mohsenniazmand.maptracer.data.model.JoinRequest
import com.mohsenniazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsenniazmand.maptracer.data.model.MovementSession
import com.mohsenniazmand.maptracer.data.model.PaginatedResponse
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.data.model.SyncSessionsResponse
import com.mohsenniazmand.maptracer.data.model.UploadSpaceImageResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.util.ResultBody
import okhttp3.MultipartBody

interface SpaceRepository {
    suspend fun createSpace(name:String, password:String): ResultBody<Space>
    suspend fun joinSpace(spaceName:String, password:String): ResultBody<CommonResponse>
    suspend fun leaveSpace(spaceId:Int): ResultBody<CommonResponse>
    suspend fun deleteSpace(spaceId:Int): ResultBody<CommonResponse>
    suspend fun searchSpace(spaceName:String): ResultBody<List<Space>?>
    suspend fun manageSpace(action:String,userId:Int,spaceId:Int): ResultBody<ManageUserSpaceResponse>
    suspend fun viewSpace(spaceId:Int): ResultBody<Space>
    suspend fun listSpaces(page:Int,perPage:Int,sortBy:String,order:String): ResultBody<PaginatedResponse<Space>>
    suspend fun getLastLocations(spaceId: Int): ResultBody<List<User>?>
    suspend fun getPendingJoinRequests(spaceId: Int): ResultBody<List<JoinRequest>>
    suspend fun getMySessions(): ResultBody<GetSessionsResponse>
    suspend fun getUserSessions(userId: Int): ResultBody<GetSessionsResponse>
    suspend fun syncSessions(session: MovementSession): ResultBody<SyncSessionsResponse>
    suspend fun deleteAllSessions()
    suspend fun uploadSpaceImage(spaceId: Int, image: MultipartBody.Part): ResultBody<UploadSpaceImageResponse>
    suspend fun deleteSpaceImage(spaceId: Int): ResultBody<CommonResponse>
}