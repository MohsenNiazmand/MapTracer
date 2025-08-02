package com.mohsen.niazmand.maptracer.domain.repository

import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.JoinRequest
import com.mohsen.niazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsen.niazmand.maptracer.data.model.PaginatedResponse
import com.mohsen.niazmand.maptracer.data.model.Space
import com.mohsen.niazmand.maptracer.data.model.User
import com.mohsen.niazmand.maptracer.util.ResultBody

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
}